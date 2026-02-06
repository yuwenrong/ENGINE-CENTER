# MVEL 执行机制详解 - 规则引擎奖励发放

## 一、什么是 MVEL

**MVEL (MVFLEX Expression Language)** 是一个基于 Java 的高性能表达式语言，特点：
- 语法类似 Java，但更加简洁
- 支持动态表达式解析和执行
- 性能优异，支持表达式预编译
- 可直接访问 Java 对象和 Map 属性

```xml
<!-- pom.xml 依赖 -->
<dependency>
    <groupId>org.mvel</groupId>
    <artifactId>mvel2</artifactId>
    <version>2.4.14.Final</version>
</dependency>
```

## 二、核心执行流程

```
┌─────────────────────────────────────────────────────────────────────────┐
│                         MVEL 执行流程图                                  │
└─────────────────────────────────────────────────────────────────────────┘

1. 配置阶段 (数据库配置)
   ┌─────────────────────────────────────────────────────────────────┐
   │  rule_action 表                                                 │
   │  ├─ action_name: "赠送注册积分"                                   │
   │  ├─ action_type: "GIVE_POINTS"                                  │
   │  └─ action_config: "{'points': 100, 'reason': '新用户注册奖励'}"   │
   └─────────────────────────────────────────────────────────────────┘
                              │
                              ▼
2. 规则引擎执行阶段
   ┌─────────────────────────────────────────────────────────────────┐
   │ RuleEngineService.execute(sceneCode, context)                   │
   │                          │                                      │
   │                          ▼                                      │
   │              matchRules(sceneCode, context)                     │
   │              返回匹配的规则列表                                  │
   │                          │                                      │
   │                          ▼                                      │
   │              for each rule:                                     │
   │                  executeRule(rule, context)                     │
   │                          │                                      │
   │                          ▼                                      │
   │                  for each action:                               │
   │                      executeAction(action, context) ◄───────────┼── 核心方法
   └─────────────────────────────────────────────────────────────────┘
                              │
                              ▼
3. MVEL 执行阶段
   ┌─────────────────────────────────────────────────────────────────┐
   │ private Object executeAction(RuleAction action,                 │
   │                             Map<String, Object> context) {      │
   │     String config = action.getActionConfig();  // 获取配置        │
   │                                                                  │
   │     // 步骤1: 编译表达式 (只编译一次，可缓存)                      │
   │     Serializable compiled = MVEL.compileExpression(config);     │
   │                                                                  │
   │     // 步骤2: 执行表达式，传入上下文变量                          │
   │     return MVEL.executeExpression(compiled, context);           │
   │ }                                                                │
   └─────────────────────────────────────────────────────────────────┘
                              │
                              ▼
4. 结果解析阶段
   ┌─────────────────────────────────────────────────────────────────┐
   │ Map<String, Object> result =                                    │
   │     (Map<String, Object>) MVEL.executeExpression(...);          │
   │                                                                  │
   │ result.get("points");   // 100                                  │
   │ result.get("reason");   // "新用户注册奖励"                        │
   └─────────────────────────────────────────────────────────────────┘
```

## 三、代码逐行解析

### 3.1 核心执行方法

```java
private Object executeAction(RuleAction action, Map<String, Object> context) {
    // 1. 获取动作配置 (JSON 格式字符串)
    String config = action.getActionConfig();
    // 示例: config = "{'points': 100, 'reason': '新用户注册奖励'}"
    
    if (config == null || config.isEmpty()) {
        return null;
    }
    
    try {
        // 2. 编译表达式
        // MVEL.compileExpression() 将字符串解析为可执行的字节码
        // 返回的 compiled 对象可以被序列化，用于缓存
        Serializable compiled = MVEL.compileExpression(config);
        
        // 3. 执行表达式
        // 第一个参数: 编译后的表达式
        // 第二个参数: 上下文变量 (Map)，MVEL 可以直接访问其中的值
        // 返回值: 表达式执行结果
        return MVEL.executeExpression(compiled, context);
        
    } catch (Exception e) {
        log.error("动作执行失败: actionName={}, error={}", action.getActionName(), e.getMessage());
        return null;
    }
}
```

### 3.2 MVEL 执行的两个核心步骤

| 步骤 | 方法 | 作用 | 执行次数 |
|-----|------|------|---------|
| 编译 | `MVEL.compileExpression()` | 将表达式字符串编译为可执行的字节码 | 每次配置变更时 |
| 执行 | `MVEL.executeExpression()` | 在指定上下文中执行编译后的表达式 | 每次规则触发时 |

**为什么分开编译和执行？**
- 编译是耗时操作，应该只做一次
- 编译后的表达式可以被缓存和复用
- 执行时只需传入不同的上下文变量

## 四、实际执行示例

### 4.1 简单配置执行

**数据库配置:**
```sql
INSERT INTO rule_action (action_type, action_name, action_config) 
VALUES ('GIVE_POINTS', '赠送积分', '{"points": 100, "reason": "新用户奖励"}');
```

**执行过程:**
```java
// 1. 获取配置
String config = "{\"points\": 100, \"reason\": \"新用户奖励\"}";

// 2. 编译 (将 JSON 字符串解析为 Map)
Serializable compiled = MVEL.compileExpression(config);
// compiled 是一个内部的 CompiledAccExpression 对象

// 3. 执行 (传入上下文)
Map<String, Object> context = new HashMap<>();
context.put("userId", "12345");
context.put("channel", "APP");

Object result = MVEL.executeExpression(compiled, context);
// result 是一个 Map: {"points": 100, "reason": "新用户奖励"}
```

### 4.2 动态表达式执行

**数据库配置 (使用变量):**
```sql
-- 根据渠道不同发放不同积分
INSERT INTO rule_action (action_type, action_name, action_config) 
VALUES ('GIVE_POINTS', '动态积分', 
    '{"points": channel == "APP" ? 100 : 50, "reason": "渠道奖励"}');
```

**执行过程:**
```java
// 配置包含 MVEL 表达式语法
String config = "{\"points\": channel == \"APP\" ? 100 : 50, \"reason\": \"渠道奖励\"}";

Serializable compiled = MVEL.compileExpression(config);

// 场景1: APP 渠道用户
Map<String, Object> context1 = new HashMap<>();
context1.put("channel", "APP");
Object result1 = MVEL.executeExpression(compiled, context1);
// result1: {"points": 100, "reason": "渠道奖励"}

// 场景2: WEB 渠道用户
Map<String, Object> context2 = new HashMap<>();
context2.put("channel", "WEB");
Object result2 = MVEL.executeExpression(compiled, context2);
// result2: {"points": 50, "reason": "渠道奖励"}
```

## 五、MVEL 表达式语法

### 5.1 基础语法

```java
// 1. 字面量
"hello"          // 字符串
123              // 整数
12.34            // 小数
true/false       // 布尔值
null             // null

// 2. Map 定义 (JSON 风格)
{"key": "value", "num": 100}

// 3. 访问变量 (从 context 中取值)
userId           // 直接访问 context 中的 userId
channel          // 直接访问 context 中的 channel

// 4. 条件表达式
channel == "APP" ? 100 : 50
age >= 18 ? "成年" : "未成年"

// 5. 数学运算
points * 2       // 乘法
amount + 10      // 加法
total / 2        // 除法

// 6. 逻辑运算
channel == "APP" && isNewUser == true
isVip || orderAmount > 1000
```

### 5.2 高级用法

```java
// 1. 调用 Java 方法
System.currentTimeMillis()           // 获取当前时间
"hello".toUpperCase()                // 字符串操作
new java.util.Date()                 // 创建对象

// 2. 集合操作
{"items": [1, 2, 3], "count": 3}     // List
{"data": {"a": 1, "b": 2}}           // 嵌套 Map

// 3. 复杂条件
(isNewUser == true && channel == "APP") ? 200 : 
    (isNewUser == true ? 100 : 0)

// 4. 字符串拼接
{"msg": "欢迎" + userName + "注册"}

// 5. 类型转换
(Integer.parseInt(age) >= 18)
```

## 六、配置示例大全

### 6.1 基础奖励配置

```sql
-- 赠送固定积分
INSERT INTO rule_action (...) VALUES ('GIVE_POINTS', '固定积分', 
    '{"points": 100, "reason": "新用户注册"}');

-- 赠送固定优惠券
INSERT INTO rule_action (...) VALUES ('GIVE_COUPON', '新手券', 
    '{"couponId": "NEW_001", "couponName": "新手礼包", "discount": 20}');

-- 升级等级
INSERT INTO rule_action (...) VALUES ('UPGRADE_LEVEL', '升级V1', 
    '{"targetLevel": "V1", "reason": "新用户自动升级"}');
```

### 6.2 动态奖励配置

```sql
-- 根据渠道不同发放不同积分
INSERT INTO rule_action (...) VALUES ('GIVE_POINTS', '渠道积分', 
    '{"points": channel == "APP" ? 100 : (channel == "MP" ? 80 : 50), "reason": "渠道:" + channel}');

-- 根据是否邀请人发放不同积分
INSERT INTO rule_action (...) VALUES ('GIVE_POINTS', '邀请积分', 
    '{"points": inviterId != null ? 200 : 100, "reason": inviterId != null ? "邀请注册" : "普通注册"}');

-- 随机积分 (100-200之间)
INSERT INTO rule_action (...) VALUES ('GIVE_POINTS', '随机积分', 
    '{"points": 100 + (int)(Math.random() * 100), "reason": "幸运奖励"}');
```

### 6.3 复杂奖励配置

```sql
-- 组合奖励 (返回多个动作)
INSERT INTO rule_action (...) VALUES ('CUSTOM', '组合奖励', '
    {
        "points": channel == "APP" ? 100 : 50,
        "couponId": isNewUser ? "NEWBIE_001" : "NORMAL_001",
        "upgrade": userLevel == "V0" ? true : false,
        "targetLevel": userLevel == "V0" ? "V1" : userLevel,
        "sendMsg": true,
        "msgTemplate": "WELCOME_NEW_USER"
    }
');
```

## 七、执行时序图

```
用户注册                                   规则引擎                                    MVEL                                      数据库
    │                                        │                                         │                                         │
    │  触发奖励发放                             │                                         │                                         │
    │───────────────────────────────────────>│                                         │                                         │
    │                                        │                                         │                                         │
    │                                        │  查询规则                                 │                                         │
    │                                        │──────────────────────────────────────────────────────────────────────────────────>│
    │                                        │<───────────────────────────────────────────────────────────────────────────────────│
    │                                        │                                         │                                         │
    │                                        │  遍历规则的动作列表                         │                                         │
    │                                        │  for each action:                        │                                         │
    │                                        │      │                                   │                                         │
    │                                        │      ▼                                   │                                         │
    │                                        │  executeAction(action, context)          │                                         │
    │                                        │      │                                   │                                         │
    │                                        │      ├──> 获取 action.getActionConfig()  │                                         │
    │                                        │      │   (如: '{"points": 100}')          │                                         │
    │                                        │      │                                   │                                         │
    │                                        │      ├──> MVEL.compileExpression(config) │                                         │
    │                                        │      │   返回 compiled 对象               │                                         │
    │                                        │      │<──────────────────────────────────│                                         │
    │                                        │      │                                   │                                         │
    │                                        │      ├──> MVEL.executeExpression(compiled, context)
    │                                        │      │   传入上下文: {userId, channel...}  │                                         │
    │                                        │      │<──────────────────────────────────│                                         │
    │                                        │      │   返回: {"points": 100}            │                                         │
    │                                        │      │                                   │                                         │
    │                                        │<─────┘  返回执行结果                        │                                         │
    │                                        │                                         │                                         │
    │                                        │  收集所有动作结果                           │                                         │
    │                                        │  返回 RuleExecuteResult                  │                                         │
    │<───────────────────────────────────────│                                         │                                         │
    │                                        │                                         │                                         │
    │  解析结果，实际发放积分/优惠券              │                                         │                                         │
    │  给用户端返回结果                          │                                         │                                         │
```

## 八、性能优化建议

### 8.1 表达式缓存

```java
// 当前实现每次执行都编译，可以优化为缓存编译结果
private final Map<String, Serializable> expressionCache = new ConcurrentHashMap<>();

private Object executeAction(RuleAction action, Map<String, Object> context) {
    String config = action.getActionConfig();
    
    // 从缓存获取编译后的表达式
    Serializable compiled = expressionCache.computeIfAbsent(
        config, 
        k -> MVEL.compileExpression(k)
    );
    
    return MVEL.executeExpression(compiled, context);
}
```

### 8.2 预编译策略

```java
// 应用启动时预编译所有规则动作
@PostConstruct
public void precompileExpressions() {
    List<RuleAction> actions = ruleActionRepository.findAll();
    for (RuleAction action : actions) {
        try {
            Serializable compiled = MVEL.compileExpression(action.getActionConfig());
            expressionCache.put(action.getActionConfig(), compiled);
        } catch (Exception e) {
            log.error("预编译失败: actionId={}, error={}", action.getId(), e.getMessage());
        }
    }
}
```

## 九、调试技巧

### 9.1 查看编译后的表达式

```java
Serializable compiled = MVEL.compileExpression(config);
System.out.println("编译结果类型: " + compiled.getClass().getName());
// 输出: org.mvel2.compiler.CompiledAccExpression
```

### 9.2 测试表达式

```java
// 在单元测试中验证表达式
@Test
public void testMvelExpression() {
    String expression = "{\"points\": channel == \"APP\" ? 100 : 50}";
    
    Serializable compiled = MVEL.compileExpression(expression);
    
    Map<String, Object> context = new HashMap<>();
    context.put("channel", "APP");
    
    @SuppressWarnings("unchecked")
    Map<String, Object> result = (Map<String, Object>) MVEL.executeExpression(compiled, context);
    
    assertEquals(100, result.get("points"));
}
```

### 9.3 日志输出

```java
// 开启 MVEL 调试日志
System.setProperty("mvel.debug", "true");

// 或在代码中
MVEL.setDebug(true);
```

## 十、常见问题

### Q1: 表达式执行报错 "unable to resolve variable"
- **原因**: context 中缺少表达式中使用的变量
- **解决**: 确保 `context.put("variableName", value)` 已设置

### Q2: JSON 格式解析失败
- **原因**: action_config 中的 JSON 使用了单引号
- **解决**: MVEL 支持单引号字符串，但标准 JSON 应使用双引号

### Q3: 数字类型转换异常
- **原因**: MVEL 默认返回的是 Integer/Long/Double 等包装类型
- **解决**: 使用 `Integer.valueOf(result.get("points").toString())` 统一转换

### Q4: 如何返回 null 值
- **解决**: 在配置中使用 `null` 关键字
```json
{"couponId": channel == "APP" ? "APP_001" : null}
```

## 十一、总结

MVEL 在规则引擎中的作用：
1. **配置即代码**: 将奖励逻辑配置在数据库中，无需修改代码
2. **动态执行**: 根据上下文变量动态计算奖励值
3. **高性能**: 支持预编译，执行效率高
4. **易扩展**: 支持复杂表达式和业务逻辑

关键理解点：
- `compileExpression()` 只执行一次，生成可复用的字节码
- `executeExpression()` 每次调用都执行，传入不同的上下文
- 返回结果是 Object，需要根据业务场景进行类型转换
