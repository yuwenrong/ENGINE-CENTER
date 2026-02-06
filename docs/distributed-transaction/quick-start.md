# 奖励发放分布式事务 - 快速接入指南

## 1. 一分钟了解

本方案解决**多个 RPC 奖励发放**的一致性问题，核心机制：

```
业务请求 → 创建本地记录(PENDING) → 执行RPC → 更新状态(SUCCESS/FAILED)
                                              ↓
                                    定时任务自动重试FAILED记录
```

## 2. 三步接入

### Step 1: 执行建表 SQL

```bash
mysql -u root -p < src/main/resources/db/reward_grant_record.sql
```

### Step 2: 替换 RPC 调用

找到 `NewUserRewardService` 中的三个 TODO 方法，接入真实服务：

```java
// 原代码（模拟）
private String grantPoints(String userId, Integer points, String bizId) {
    log.info("[RPC] 发放积分: userId={}, points={}, bizId={}", userId, points, bizId);
    return "POINTS_" + System.currentTimeMillis();  // 模拟返回
}

// 接入真实服务
private String grantPoints(String userId, Integer points, String bizId) {
    PointsGrantRequest request = PointsGrantRequest.builder()
        .userId(userId)
        .points(points)
        .bizId(bizId)  // 幂等键
        .build();
    
    return pointsServiceClient.grant(request).getSerialNo();
}
```

### Step 3: 配置告警（可选）

在 `RewardCompensationJob` 中配置告警渠道：

```java
private void sendAlert(RewardGrantRecord record) {
    // 接入企业微信/钉钉
    dingTalkService.sendAlert("奖励发放失败",
        "recordId=" + record.getId() + ", userId=" + record.getUserId());
}
```

## 3. 使用示例

```java
@Service
@RequiredArgsConstructor
public class RegisterService {
    
    private final NewUserRewardService rewardService;
    
    public void onUserRegister(String userId) {
        // 构建请求
        NewUserRewardRequest request = NewUserRewardRequest.builder()
            .userId(userId)
            .isNewUser(true)
            .channel("APP")
            .build();
        
        // 执行发放（自动幂等）
        NewUserRewardResponse response = rewardService.grantReward(request);
        
        // 响应结果
        if (response.isSuccess()) {
            log.info("发放完成，bizId={}", response.getBizId());
        } else {
            log.error("发放失败: {}", response.getErrorMessage());
        }
    }
}
```

## 4. 查询与重试

```java
// 查询发放状态
GrantStatistics stats = rewardService.queryGrantStatus(bizId);
System.out.println("成功: " + stats.successCount() + ", 失败: " + stats.failCount());

// 手动重试（客服补偿场景）
GrantResult result = rewardService.retryFailedGrants(bizId, userId);
```

## 5. 关键配置项

| 配置 | 位置 | 默认值 | 说明 |
|-----|------|-------|------|
| 最大重试次数 | `RewardGrantRecord.maxRetryCount` | 3 | 单条记录最大重试次数 |
| 重试间隔 | `RewardCompensationJob` | 60秒 | 定时任务执行间隔 |
| 超时时间 | `findTimeoutRecords()` | 10分钟 | 处理中超时判定 |

## 6. 注意事项

1. **下游服务必须支持幂等**：通过 `bizId` 去重
2. **业务单号唯一性**：使用 `userId + timestamp` 生成
3. **监控告警**：关注 `reward_grant_record` 表中 `FAILED` 状态的记录

## 7. 问题排查

### 问题1: 重复发放
- **原因**: 下游服务未正确实现幂等
- **解决**: 检查下游服务是否使用 `bizId` 去重

### 问题2: 发放卡住
- **现象**: 记录一直处于 `PROCESSING` 状态
- **解决**: 定时任务会自动处理（10分钟后重置为 PENDING）

### 问题3: 全部失败
- **排查**: 查看日志中的 `[失败]` 关键字
- **解决**: 检查下游服务是否可用，或手动重试
