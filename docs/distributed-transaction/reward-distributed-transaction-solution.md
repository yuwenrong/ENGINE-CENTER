# 奖励发放分布式事务解决方案

## 1. 问题背景

### 1.1 业务场景

新用户注册奖励发放涉及多个下游系统的 RPC 调用：
- **积分系统**：发放注册积分
- **优惠券系统**：发放新人优惠券
- **用户等级系统**：升级用户等级

### 1.2 一致性问题

```java
// 原始代码的问题
doGrantRewards() {
    grantPoints();     // ① 成功
    grantCoupon();     // ② 失败 → 积分已发但券没发，无法回滚
    upgradeLevel();    // ③ 不会执行
}
```

| 问题类型 | 说明 | 影响 |
|---------|------|------|
| 部分成功 | 部分 RPC 成功，部分失败 | 用户感知不一致，引发客诉 |
| 无法回滚 | RPC 调用一旦成功，无法撤销 | 数据不一致难以修复 |
| 重复发放 | 接口超时重试 | 资损风险 |
| 无法追踪 | 缺少发放记录 | 无法排查问题和补偿 |

---

## 2. 解决方案架构

### 2.1 核心思路

采用 **本地事务表 + 异步补偿 + 幂等控制** 实现最终一致性：

```
┌─────────────────────────────────────────────────────────────────┐
│                    NewUserRewardService                          │
│  ┌──────────────────────────────────────────────────────────┐  │
│  │  1. 执行规则引擎 → 解析奖励列表                            │  │
│  │  2. 每个奖励独立创建记录（幂等性保障）                      │  │
│  │  3. 循环发放：每个奖励独立事务 + RPC调用                    │  │
│  └──────────────────────────────────────────────────────────┘  │
└─────────────────────────────────────────────────────────────────┘
                              │
        ┌─────────────────────┼─────────────────────┐
        ▼                     ▼                     ▼
┌───────────────┐    ┌───────────────┐    ┌───────────────┐
│  RewardGrant  │    │  RewardGrant  │    │  RewardGrant  │
│  Record       │    │  Record       │    │  Record       │
│  (POINTS)     │    │  (COUPON)     │    │  (LEVEL)      │
└───────────────┘    └───────────────┘    └───────────────┘
        │                     │                     │
        ▼                     ▼                     ▼
┌───────────────┐    ┌───────────────┐    ┌───────────────┐
│  Points RPC   │    │  Coupon RPC   │    │  Level RPC    │
└───────────────┘    └───────────────┘    └───────────────┘
```

### 2.2 架构组件

| 组件 | 职责 | 位置 |
|-----|------|------|
| `RewardGrantRecord` | 发放记录实体，存储发放状态和重试信息 | `entity/` |
| `RewardGrantRecordRepository` | 数据访问层，支持幂等查询和补偿查询 | `repository/` |
| `RewardGrantService` | 核心服务，提供幂等发放和重试能力 | `service/` |
| `RewardRetryHandler` | 重试处理器，封装不同类型奖励的重试逻辑 | `service/` |
| `RewardCompensationJob` | 定时补偿任务，自动重试失败记录 | `job/` |
| `NewUserRewardService` | 业务服务，编排奖励发放流程 | 原有位置 |

---

## 3. 核心设计

### 3.1 幂等性控制

**数据库层面**：
```sql
-- 唯一约束防止重复记录
UNIQUE KEY uk_biz_reward (biz_type, biz_id, reward_type)
```

**代码层面**：
```java
@Transactional
public RewardGrantRecord createOrGetRecord(...) {
    // 先查询是否已存在
    Optional<RewardGrantRecord> existing = recordRepository
        .findByBizTypeAndBizIdAndRewardType(bizType, bizId, rewardType);
    
    if (existing.isPresent()) {
        // 已存在则直接返回，保证幂等
        return existing.get();
    }
    // 不存在则创建新记录
    return recordRepository.save(record);
}
```

**业务单号生成规则**：
```java
private String generateBizId(String userId) {
    return userId + "_" + System.currentTimeMillis();
    // 示例：12345_1704700800000
}
```

### 3.2 本地事务表

**核心原则**：先写本地事务表，再执行 RPC 调用。

```java
@Transactional
public RewardGrantRecord executeGrant(RewardGrantRecord record, 
                                       BiFunction<RewardGrantRecord, String, String> grantFunction) {
    // 1. 检查状态
    if (record.getStatus() == SUCCESS) {
        return record; // 已成功，直接返回
    }
    
    // 2. 标记为处理中（防止并发）
    record.markProcessing();
    recordRepository.save(record);
    
    // 3. 执行RPC调用（在本地事务中）
    String externalSerialNo = grantFunction.apply(record, record.getBizId());
    
    // 4. 标记成功
    record.markSuccess(externalSerialNo);
    recordRepository.save(record);
    
    return record;
}
```

### 3.3 状态机设计

```
                    ┌─────────────┐
                    │   PENDING   │ ← 初始状态
                    └──────┬──────┘
                           │ 开始处理
                           ▼
                    ┌─────────────┐
         ┌─────────│  PROCESSING │ ← 处理中（防并发）
         │         └──────┬──────┘
         │                │
    失败重试              │ RPC调用结果
    (retryCount < max)    │
         │           ┌────┴────┐
         │           ▼         ▼
         │    ┌─────────┐ ┌─────────┐
         └────┤  FAILED │ │ SUCCESS │ ← 终态
              └─────────┘ └─────────┘
              （可重试）   （不可重试）
                  │
                  ▼
            超过最大重试次数
                  │
                  ▼
            ┌─────────────┐
            │ FAILED_FINAL│ ← 终态（需人工介入）
            └─────────────┘
```

**状态说明**：

| 状态 | 说明 | 是否可重试 |
|-----|------|-----------|
| PENDING | 待发放 | ✅ |
| PROCESSING | 处理中（防止并发） | ✅ |
| SUCCESS | 发放成功 | ❌ |
| FAILED | 发放失败（未超最大重试） | ✅ |

### 3.4 失败隔离机制

```java
private GrantResult doGrantRewardsWithConsistency(...) {
    GrantResult result = new GrantResult();
    
    // 积分发放 - 独立 try-catch
    try {
        grantPoints(...);
        result.addPointsResult(true);
    } catch (Exception e) {
        result.addPointsResult(false);  // 失败不影响其他
    }
    
    // 优惠券发放 - 独立 try-catch
    for (CouponInfo coupon : coupons) {
        try {
            grantCoupon(...);
            result.addCouponResult(couponId, true);
        } catch (Exception e) {
            result.addCouponResult(couponId, false);
        }
    }
    
    // 等级升级 - 独立 try-catch
    try {
        upgradeLevel(...);
        result.addLevelResult(true);
    } catch (Exception e) {
        result.addLevelResult(false);
    }
    
    return result;
}
```

---

## 4. 实现细节

### 4.1 数据表设计

```sql
CREATE TABLE reward_grant_record (
    id BIGINT AUTO_INCREMENT PRIMARY KEY,
    biz_type VARCHAR(32) NOT NULL COMMENT '业务类型',
    biz_id VARCHAR(64) NOT NULL COMMENT '业务单号',
    user_id VARCHAR(64) NOT NULL COMMENT '用户ID',
    reward_type VARCHAR(32) NOT NULL COMMENT 'POINTS/COUPON/LEVEL',
    reward_config TEXT NOT NULL COMMENT '奖励配置JSON',
    status VARCHAR(32) NOT NULL DEFAULT 'PENDING',
    retry_count INT NOT NULL DEFAULT 0,
    max_retry_count INT NOT NULL DEFAULT 3,
    error_msg VARCHAR(512),
    external_serial_no VARCHAR(128) COMMENT '下游系统流水号',
    created_at TIMESTAMP NOT NULL DEFAULT CURRENT_TIMESTAMP,
    updated_at TIMESTAMP NOT NULL DEFAULT CURRENT_TIMESTAMP ON UPDATE CURRENT_TIMESTAMP,
    deleted BOOLEAN NOT NULL DEFAULT FALSE,
    
    -- 幂等性唯一约束
    UNIQUE KEY uk_biz_reward (biz_type, biz_id, reward_type),
    
    -- 查询索引
    KEY idx_biz_user (biz_type, biz_id, user_id),
    KEY idx_status_retry (status, retry_count)
) ENGINE=InnoDB COMMENT='奖励发放记录表';
```

### 4.2 核心接口

#### 4.2.1 发放接口

```java
@Service
public class RewardGrantService {
    
    /**
     * 带幂等保护的积分发放
     * 
     * @param bizType 业务类型（如 NEW_USER_REWARD）
     * @param bizId 业务单号（幂等键）
     * @param userId 用户ID
     * @param points 积分数量
     * @param pointsService 积分服务调用函数
     * @return 发放记录
     */
    @Transactional
    public RewardGrantRecord grantPoints(String bizType, String bizId, String userId, 
                                          int points, 
                                          BiFunction<String, Integer, String> pointsService);
    
    /**
     * 带幂等保护的优惠券发放
     */
    @Transactional
    public RewardGrantRecord grantCoupon(String bizType, String bizId, String userId,
                                          String couponId, String couponName, Integer discount,
                                          BiFunction<String, String, String> couponService);
    
    /**
     * 带幂等保护的等级升级
     */
    @Transactional
    public RewardGrantRecord upgradeLevel(String bizType, String bizId, String userId,
                                           String targetLevel,
                                           BiFunction<String, String, String> levelService);
}
```

#### 4.2.2 补偿任务

```java
@Component
public class RewardCompensationJob {
    
    /**
     * 失败重试任务 - 每分钟执行
     * 自动重试 PENDING 和 FAILED 状态的记录
     */
    @Scheduled(fixedDelay = 60000)
    public void retryFailedGrants();
    
    /**
     * 超时处理任务 - 每5分钟执行
     * 处理 PROCESSING 状态超过10分钟的记录
     */
    @Scheduled(fixedDelay = 300000)
    public void handleTimeoutRecords();
    
    /**
     * 告警通知 - 每小时执行
     * 统计即将耗尽重试次数的记录
     */
    @Scheduled(cron = "0 0 * * * ?")
    public void alertFailedGrants();
}
```

---

## 5. 使用说明

### 5.1 初始化配置

**1. 执行建表 SQL**：
```bash
mysql -u root -p < src/main/resources/db/reward_grant_record.sql
```

**2. 确保开启定时任务**：
```java
@Configuration
@EnableScheduling  // 确保有此注解
public class AsyncConfig {
}
```

### 5.2 基础使用

```java
@Service
@RequiredArgsConstructor
public class SomeBusinessService {
    
    private final NewUserRewardService rewardService;
    
    public void onUserRegister(String userId) {
        // 构建请求
        NewUserRewardRequest request = NewUserRewardRequest.builder()
            .userId(userId)
            .isNewUser(true)
            .channel("APP")
            .registerTime(System.currentTimeMillis())
            .build();
        
        // 执行发放（自动幂等）
        NewUserRewardResponse response = rewardService.grantReward(request);
        
        // 处理结果
        if (response.isSuccess()) {
            System.out.println("发放完成，业务单号: " + response.getBizId());
        } else {
            System.err.println("发放失败: " + response.getErrorMessage());
        }
    }
}
```

### 5.3 查询发放状态

```java
// 查询某次发放的整体状态
GrantStatistics stats = rewardService.queryGrantStatus(bizId);
System.out.println("总计: " + stats.total() 
    + ", 成功: " + stats.successCount() 
    + ", 失败: " + stats.failCount());

if (stats.isAllSuccess()) {
    // 全部成功
} else if (stats.hasFailure()) {
    // 存在失败，可以手动重试或等待定时任务
}
```

### 5.4 手动重试

```java
// 手动触发重试（适用于客服补偿场景）
GrantResult result = rewardService.retryFailedGrants(bizId, userId);
if (result.isAllSuccess()) {
    // 重试成功
}
```

---

## 6. 接入下游服务

### 6.1 积分服务接入示例

```java
// 在实际业务中替换模拟实现
private String grantPoints(String userId, Integer points, String bizId) {
    // 调用积分服务，传入幂等键
    PointsGrantRequest request = PointsGrantRequest.builder()
        .userId(userId)
        .points(points)
        .source("NEW_USER_REWARD")
        .bizId(bizId)  // 幂等键
        .build();
    
    PointsGrantResponse response = pointsServiceClient.grant(request);
    
    if (!response.isSuccess()) {
        throw new RuntimeException("积分发放失败: " + response.getErrorMsg());
    }
    
    return response.getSerialNo();  // 返回下游系统流水号
}
```

### 6.2 下游服务幂等性要求

下游服务需要支持**业务单号幂等**：

```java
// 积分服务内部实现示例
@Service
public class PointsService {
    
    @Transactional
    public PointsGrantResponse grant(PointsGrantRequest request) {
        // 1. 幂等性检查
        Optional<PointsRecord> existing = pointsRecordRepository
            .findByBizId(request.getBizId());
        
        if (existing.isPresent()) {
            // 已处理过，直接返回之前的流水号
            return PointsGrantResponse.builder()
                .success(true)
                .serialNo(existing.get().getSerialNo())
                .build();
        }
        
        // 2. 执行加积分
        addPoints(request.getUserId(), request.getPoints());
        
        // 3. 记录流水
        String serialNo = generateSerialNo();
        pointsRecordRepository.save(PointsRecord.builder()
            .bizId(request.getBizId())
            .serialNo(serialNo)
            // ...
            .build());
        
        return PointsGrantResponse.builder()
            .success(true)
            .serialNo(serialNo)
            .build();
    }
}
```

---

## 7. 一致性保证

### 7.1 各种场景处理

| 场景 | 解决方案 | 一致性级别 |
|-----|---------|-----------|
| 重复调用 | 数据库唯一约束拦截 | 强一致 |
| 部分成功 | 每个奖励独立记录状态，失败可单独重试 | 最终一致 |
| RPC 超时 | 重试机制 + 幂等性保证不会重复发放 | 最终一致 |
| 服务宕机 | 定时补偿任务自动恢复 | 最终一致 |
| 全部失败 | 告警通知人工介入 | 人工处理 |

### 7.2 最终一致性时序

```
时间点    操作                           状态
─────────────────────────────────────────────────────────
T0       调用 grantReward()              
T1       创建发放记录 (PENDING)           DB: PENDING
T2       调用积分 RPC                    积分服务处理中
T3       积分 RPC 成功                   积分: 已发放
T4       更新记录为 SUCCESS               DB: SUCCESS
T5       调用优惠券 RPC                  优惠券服务处理中
T6       优惠券 RPC 失败                 优惠券: 未发放
T7       更新记录为 FAILED               DB: FAILED
T8       定时任务触发重试                
T9       再次调用优惠券 RPC              优惠券服务处理中
T10      优惠券 RPC 成功                 优惠券: 已发放
T11      更新记录为 SUCCESS               DB: SUCCESS
─────────────────────────────────────────────────────────
最终状态: 积分 ✓  优惠券 ✓  等级 ✓   一致性达成
```

---

## 8. 监控与告警

### 8.1 关键指标

| 指标 | 采集方式 | 告警阈值 |
|-----|---------|---------|
| 发放成功率 | 统计 SUCCESS / TOTAL | < 95% |
| 重试次数 | 统计 retry_count | 单记录 > 3 |
| 处理耗时 | 记录 executionTimeMs | > 5s |
| 待处理积压 | 统计 PENDING 数量 | > 100 |

### 8.2 日志追踪

所有关键操作都有结构化日志：

```
[开始] 新用户奖励发放: userId=12345, channel=APP, bizId=12345_1704700800000
[创建] 奖励发放记录: id=1001, bizId=12345_1704700800000, rewardType=POINTS
[RPC] 发放积分: userId=12345, points=100, bizId=12345_1704700800000
[成功] 奖励发放完成: recordId=1001, bizId=12345_1704700800000, externalSerialNo=POINTS_1704700801000
[完成] 新用户奖励发放完成(全部成功): userId=12345, bizId=12345_1704700800000, time=150ms
```

通过 `bizId` 可以串联整个发放链路。

---

## 9. 扩展建议

### 9.1 高并发场景优化

当并发量较高时，建议：

1. **异步化发放**：将奖励发送到 MQ，由消费者异步处理
2. **批量处理**：定时任务批量查询、批量重试
3. **分库分表**：按 `user_id` 或 `biz_id` 分片

### 9.2 接入 Saga 框架

对于更复杂的分布式事务场景，可考虑接入 **Seata** 等 Saga 框架。

---

## 10. 总结

本方案通过 **本地事务表 + 异步补偿 + 幂等控制** 实现了奖励发放的分布式一致性：

1. **数据一致性**：通过本地事务表保证状态可追溯
2. **幂等性**：通过数据库唯一约束防止重复发放
3. **可用性**：部分失败不影响整体流程
4. **可恢复性**：定时任务自动补偿失败记录
5. **可观测性**：详细的日志和状态追踪

适用于对最终一致性有要求的奖励发放场景。
