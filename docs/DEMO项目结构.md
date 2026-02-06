# 新用户奖励发放 Demo 项目结构

```
engine-center/
├── docs/
│   ├── 新用户奖励发放接入指南.md      # 详细接入步骤和概念说明
│   ├── 快速开始.md                   # 快速上手教程
│   ├── DEMO项目结构.md               # 本文档
│   └── new-user-reward-init.sql      # 数据初始化SQL脚本
│
├── src/main/java/com/example/engine_center/demo/reward/
│   ├── NewUserRewardRequest.java     # 奖励发放请求DTO
│   ├── NewUserRewardResponse.java    # 奖励发放响应DTO
│   ├── NewUserRewardService.java     # 奖励发放服务类
│   └── RewardController.java         # REST API控制器
│
└── src/test/java/com/example/engine_center/demo/reward/
    └── NewUserRewardServiceTest.java  # 单元测试
```

## 核心文件说明

### 1. DTO 类

#### NewUserRewardRequest.java
- 封装奖励发放请求参数
- 字段: userId, isNewUser, registerTime, channel, inviterId 等
- 支持扩展字段 extraParams

#### NewUserRewardResponse.java
- 封装奖励发放结果
- 包含积分、优惠券、等级变更信息
- 提供匹配规则的详细信息

### 2. 服务类

#### NewUserRewardService.java
- **grantReward()**: 核心发放方法
- **previewReward()**: 预览匹配规则（不实际发放）
- **buildContext()**: 构建规则引擎上下文
- **parseExecuteResults()**: 解析规则执行结果
- **doGrantRewards()**: 实际发放奖励（需对接业务服务）

### 3. 控制器

#### RewardController.java
- **POST /api/reward/new-user/grant**: 发放奖励
- **POST /api/reward/new-user/preview**: 预览奖励
- **POST /api/reward/new-user/test**: 场景测试
- **POST /api/reward/new-user/quick-test**: 快速测试

## 规则配置示例

### 已配置的规则列表

| 规则编码 | 规则名称 | 优先级 | 条件 | 动作 |
|---------|---------|-------|------|------|
| NEW_USER_REWARD_BASIC | 基础新用户奖励 | 100 | isNewUser == true | +100积分, 新手优惠券, 升V1 |
| NEW_USER_REWARD_APP | APP渠道额外奖励 | 200 | isNewUser == true && channel == APP | +50积分 |
| NEW_USER_REWARD_INVITE | 邀请注册双倍奖励 | 300 | isNewUser == true && inviterId != null | +200积分, 邀请专属券 |

### 奖励叠加说明

- **基础新用户**: 100积分 + 新手券 + V1等级
- **APP渠道**: 基础奖励 + 50额外积分 = 150积分
- **邀请注册**: 基础奖励(100) + 邀请奖励(200) = 300积分 + 两张券
- **APP+邀请**: 基础(100) + APP(50) + 邀请(200) = 350积分 + 两张券

## API 调用流程

```
用户注册
    │
    ▼
构建 NewUserRewardRequest
    │
    ▼
调用 NewUserRewardService.grantReward()
    │
    ├── 1. buildContext() - 构建规则上下文
    │
    ├── 2. ruleEngineService.execute("NEW_USER_REWARD", context)
    │      ├── 匹配已发布的规则
    │      ├── 按优先级排序执行
    │      └── 返回执行结果列表
    │
    ├── 3. parseExecuteResults() - 解析结果
    │      ├── 计算总积分
    │      ├── 收集优惠券
    │      └── 提取等级变更
    │
    └── 4. doGrantRewards() - 实际发放
           ├── 调用积分服务
           ├── 调用优惠券服务
           └── 调用用户服务
    │
    ▼
返回 NewUserRewardResponse
```

## 扩展指南

### 添加新条件维度

1. **创建元数据**
```sql
INSERT INTO metadata (name, code, category, data_type) 
VALUES ('用户设备', 'deviceType', 'USER', 'STRING');
```

2. **添加条件到规则**
```sql
INSERT INTO rule_condition (rule_id, metadata_id, operator, value)
VALUES (rule_id, metadata_id, 'EQ', 'iOS');
```

3. **更新请求DTO**
```java
public class NewUserRewardRequest {
    private String deviceType;  // 新增字段
}
```

4. **更新上下文构建**
```java
context.put("deviceType", request.getDeviceType());
```

### 添加新奖励类型

1. **添加 ActionType 枚举值** (如已存在则跳过)
```java
public enum ActionType {
    GIVE_VIP("赠送VIP"),
    ...
}
```

2. **配置规则动作**
```sql
INSERT INTO rule_action (rule_id, action_type, action_name, action_config)
VALUES (rule_id, 'GIVE_VIP', '赠送7天VIP', '{"days": 7, "vipLevel": 1}');
```

3. **扩展响应DTO**
```java
@Data
@Builder
public static class VipInfo {
    private Integer days;
    private Integer vipLevel;
}
```

4. **添加解析逻辑**
```java
// 在 parseExecuteResults() 中添加
if (resultMap.containsKey("days")) {
    VipInfo vipInfo = VipInfo.builder()
        .days(Integer.valueOf(resultMap.get("days").toString()))
        .build();
    // ...
}
```

5. **添加发放逻辑**
```java
// 在 doGrantRewards() 中添加
private void grantVip(String userId, VipInfo vipInfo) {
    log.info("[模拟] 赠送VIP: userId={}, days={}", userId, vipInfo.getDays());
    // TODO: 调用VIP服务
}
```

## 测试覆盖

### 单元测试 (NewUserRewardServiceTest)

| 测试方法 | 测试场景 | 预期结果 |
|---------|---------|---------|
| testBasicNewUserReward | 基础新用户 | 获得基础奖励 |
| testAppChannelNewUserReward | APP渠道新用户 | 基础+APP奖励 |
| testInviteNewUserReward | 邀请注册新用户 | 基础+邀请奖励 |
| testNotNewUserNoReward | 非新用户 | 无奖励 |
| testPreviewReward | 奖励预览 | 返回可匹配规则 |

### 集成测试 (通过API)

```bash
# 运行所有测试场景
for scene in basic app invite app_invite not_new; do
    curl -X POST "http://localhost:8080/api/reward/new-user/test?scene=$scene"
done
```
