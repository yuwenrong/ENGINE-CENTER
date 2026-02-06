# MVEL 在规则引擎中的使用示例

## 一、当前项目中的 MVEL 使用

### 1.1 代码位置

```java
// 文件: src/main/java/com/example/engine_center/service/engine/impl/RuleEngineServiceImpl.java

private Object executeAction(RuleAction action, Map<String, Object> context) {
    String config = action.getActionConfig();
    
    if (config == null || config.isEmpty()) {
        return null;
    }
    
    try {
        // 编译 MVEL 表达式
        Serializable compiled = MVEL.compileExpression(config);
        // 执行表达式，传入上下文
        return MVEL.executeExpression(compiled, context);
    } catch (Exception e) {
        log.error("动作执行失败: actionName={}, error={}", action.getActionName(), e.getMessage());
        return null;
    }
}
```

### 1.2 数据流向

```
┌─────────────────┐     ┌─────────────────┐     ┌─────────────────┐     ┌─────────────────┐
│   数据库配置     │────▶│   MVEL 编译      │────▶│   MVEL 执行      │────▶│   业务解析       │
│                 │     │                 │     │                 │     │                 │
│ action_config   │     │ compileExpression│    │ executeExpression│    │ parseExecuteResults│
│                 │     │                 │     │                 │     │                 │
│ {"points":100}  │     │ 生成字节码       │     │ 传入 context    │     │ 提取奖励数据      │
└─────────────────┘     └─────────────────┘     └─────────────────┘     └─────────────────┘
       │                       │                       │                       │
       │                       │                       │                       │
       ▼                       ▼                       ▼                       ▼
   字符串配置              Serializable            Object 结果           转换为业务对象
                         可缓存复用               Map/字符串等            CouponInfo/Points
```

## 二、实际配置案例

### 案例1: 基础配置（静态值）

**数据库中的配置:**
```sql
INSERT INTO rule_action (id, rule_id, action_type, action_name, action_config, sort_order) 
VALUES (1001, 1001, 'GIVE_POINTS', '赠送注册积分', '{"points": 100, "reason": "新用户注册奖励"}', 1);
```

**实际执行的 MVEL:**
```java
String config = "{\"points\": 100, \"reason\": \"新用户注册奖励\"}";

// 编译
Serializable compiled = MVEL.compileExpression(config);

// 执行
Object result = MVEL.executeExpression(compiled, context);
// result = {"points": 100, "reason": "新用户注册奖励"}
```

### 案例2: 动态配置（使用变量）

**数据库中的配置:**
```sql
INSERT INTO rule_action (id, rule_id, action_type, action_name, action_config, sort_order) 
VALUES (1004, 1002, 'GIVE_POINTS', 'APP渠道额外积分', 
        '{"points": 50, "reason": "APP渠道新用户额外奖励"}', 1);
```

**动态版本（进阶）:**
```sql
-- 根据渠道发放不同积分
INSERT INTO rule_action (...) VALUES (...,
    '{"points": channel == "APP" ? 50 : 20, "reason": "渠道奖励"}');
```

**实际执行的 MVEL:**
```java
// 场景1: APP 渠道用户
Map<String, Object> context = new HashMap<>();
context.put("channel", "APP");

String config = "{\"points\": channel == \"APP\" ? 50 : 20, \"reason\": \"渠道奖励\"}";
Serializable compiled = MVEL.compileExpression(config);
Object result = MVEL.executeExpression(compiled, context);
// result = {"points": 50, "reason": "渠道奖励"}

// 场景2: WEB 渠道用户
context.put("channel", "WEB");
Object result2 = MVEL.executeExpression(compiled, context);
// result2 = {"points": 20, "reason": "渠道奖励"}
```

### 案例3: 复杂条件配置

**数据库中的配置:**
```sql
-- 邀请注册双倍积分
INSERT INTO rule_action (...) VALUES (...,
    '{"points": inviterId != null ? 200 : 100, 
      "reason": inviterId != null ? "邀请注册双倍奖励" : "普通注册奖励"}');
```

**实际执行的 MVEL:**
```java
// 场景1: 有邀请人
Map<String, Object> context = new HashMap<>();
context.put("inviterId", "INVITER_123");

String config = "{\"points\": inviterId != null ? 200 : 100, ...}";
Serializable compiled = MVEL.compileExpression(config);
Object result = MVEL.executeExpression(compiled, context);
// result = {"points": 200, "reason": "邀请注册双倍奖励"}

// 场景2: 无邀请人
context.put("inviterId", null);
Object result2 = MVEL.executeExpression(compiled, context);
// result2 = {"points": 100, "reason": "普通注册奖励"}
```

## 三、解析结果的处理

### 3.1 在 NewUserRewardService 中解析 MVEL 结果

```java
private NewUserRewardResponse parseExecuteResults(String userId, List<RuleExecuteResult> results) {
    int totalPoints = 0;
    List<CouponInfo> coupons = new ArrayList<>();
    
    for (RuleExecuteResult result : results) {
        Map<String, Object> actionResults = result.getActionResults();
        
        for (Map.Entry<String, Object> entry : actionResults.entrySet()) {
            Object actionResult = entry.getValue();
            
            // MVEL 返回的是 Map 对象
            if (actionResult instanceof Map) {
                @SuppressWarnings("unchecked")
                Map<String, Object> resultMap = (Map<String, Object>) actionResult;
                
                // 解析积分
                if (resultMap.containsKey("points")) {
                    Integer points = Integer.valueOf(resultMap.get("points").toString());
                    totalPoints += points;
                }
                
                // 解析优惠券
                if (resultMap.containsKey("couponId")) {
                    CouponInfo coupon = CouponInfo.builder()
                        .couponId((String) resultMap.get("couponId"))
                        .couponName((String) resultMap.get("couponName"))
                        .build();
                    coupons.add(coupon);
                }
            }
        }
    }
    
    // 组装响应
    return NewUserRewardResponse.builder()
        .pointsGranted(totalPoints)
        .couponsGranted(coupons)
        .build();
}
```

### 3.2 数据转换流程

```
MVEL 执行返回的原始数据
        │
        ▼
{"points": 100, "couponId": "NEW_001", "couponName": "新手券"}
        │
        ├──> resultMap.get("points") ──▶ Integer 100 ──▶ totalPoints += 100
        │
        ├──> resultMap.get("couponId") ──▶ String "NEW_001" ──▶ CouponInfo.couponId
        │
        └──> resultMap.get("couponName") ──▶ String "新手券" ──▶ CouponInfo.couponName
```

## 四、调试 MVEL 表达式

### 4.1 单元测试验证

```java
import org.junit.jupiter.api.Test;
import org.mvel2.MVEL;
import java.io.Serializable;
import java.util.HashMap;
import java.util.Map;
import static org.junit.jupiter.api.Assertions.*;

public class MvelExpressionTest {

    @Test
    public void testStaticConfig() {
        // 测试静态配置
        String config = "{\"points\": 100, \"reason\": \"测试\"}";
        
        Serializable compiled = MVEL.compileExpression(config);
        Map<String, Object> result = (Map<String, Object>) MVEL.executeExpression(compiled, new HashMap<>());
        
        assertEquals(100, result.get("points"));
        assertEquals("测试", result.get("reason"));
    }

    @Test
    public void testDynamicConfig() {
        // 测试动态配置
        String config = "{\"points\": channel == \"APP\" ? 100 : 50}";
        
        Serializable compiled = MVEL.compileExpression(config);
        
        // 测试 APP 渠道
        Map<String, Object> context1 = new HashMap<>();
        context1.put("channel", "APP");
        Map<String, Object> result1 = (Map<String, Object>) MVEL.executeExpression(compiled, context1);
        assertEquals(100, result1.get("points"));
        
        // 测试 WEB 渠道
        Map<String, Object> context2 = new HashMap<>();
        context2.put("channel", "WEB");
        Map<String, Object> result2 = (Map<String, Object>) MVEL.executeExpression(compiled, context2);
        assertEquals(50, result2.get("points"));
    }

    @Test
    public void testComplexCondition() {
        // 测试复杂条件
        String config = "{\"points\": (isNewUser == true && channel == \"APP\") ? 200 : 100}";
        
        Serializable compiled = MVEL.compileExpression(config);
        
        Map<String, Object> context = new HashMap<>();
        context.put("isNewUser", "true");
        context.put("channel", "APP");
        
        Map<String, Object> result = (Map<String, Object>) MVEL.executeExpression(compiled, context);
        assertEquals(200, result.get("points"));
    }
}
```

### 4.2 实际调试日志

```java
private Object executeAction(RuleAction action, Map<String, Object> context) {
    String config = action.getActionConfig();
    
    log.debug("准备执行 MVEL 表达式: actionName={}, config={}", action.getActionName(), config);
    log.debug("上下文变量: {}", context);
    
    try {
        Serializable compiled = MVEL.compileExpression(config);
        log.debug("表达式编译成功: {}", compiled.getClass().getName());
        
        Object result = MVEL.executeExpression(compiled, context);
        log.debug("表达式执行成功: result={}", result);
        
        return result;
    } catch (Exception e) {
        log.error("表达式执行失败: actionName={}, error={}", action.getActionName(), e.getMessage());
        log.error("配置内容: {}", config);
        log.error("上下文: {}", context);
        return null;
    }
}
```

## 五、高级用法

### 5.1 调用 Java 方法

```sql
-- 使用当前时间
INSERT INTO rule_action (...) VALUES (...,
    '{
        "points": 100,
        "grantTime": System.currentTimeMillis(),
        "expireTime": System.currentTimeMillis() + 7 * 24 * 60 * 60 * 1000
    }');
```

### 5.2 字符串操作

```sql
-- 动态生成描述
INSERT INTO rule_action (...) VALUES (...,
    '{
        "points": 100,
        "description": "用户" + userId + "获得" + 100 + "积分"
    }');
```

### 5.3 数学运算

```sql
-- 随机积分
INSERT INTO rule_action (...) VALUES (...,
    '{
        "points": 50 + (int)(Math.random() * 50),
        "reason": "随机积分奖励"
    }');
```

## 六、配置建议

### 6.1 简单静态配置
适合固定不变的奖励:
```json
{"points": 100, "couponId": "NEW_001"}
```

### 6.2 动态条件配置
适合根据条件变化的奖励:
```json
{"points": channel == "APP" ? 100 : 50}
```

### 6.3 复杂组合配置
适合复杂业务场景:
```json
{
    "points": (isNewUser ? 100 : 0) + (channel == "APP" ? 50 : 0),
    "couponId": isNewUser ? "NEW_001" : null,
    "upgrade": userLevel == "V0"
}
```

## 七、总结

| 场景 | MVEL 配置示例 | 说明 |
|-----|-------------|------|
| 固定积分 | `{"points": 100}` | 最简单，直接返回 Map |
| 渠道不同 | `{"points": channel == "APP" ? 100 : 50}` | 使用三元运算符 |
| 条件判断 | `{"points": isNewUser ? 200 : 0}` | 布尔条件 |
| 多条件 | `{"points": (a && b) ? 100 : 50}` | 组合条件 |
| 数学运算 | `{"points": base * 2}` | 支持加减乘除 |
| 方法调用 | `{"time": System.currentTimeMillis()}` | 调用 Java 方法 |
