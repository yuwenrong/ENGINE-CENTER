# 规则中心系统 (Engine Center)

规则中心系统是一个覆盖「规则配置-解析-匹配-执行-监控」全生命周期的规则管理平台。

## 八大核心模块

### 1. 元数据管理模块
- **核心作用**: 定义规则的基础维度、数据类型、枚举值，是所有规则配置的「基础字典」
- **管理端可配置**: 支持业务人员新增/编辑元数据
  - 用户维度: 等级、积分、地域
  - 商品维度: 类型、价格、品类
  - 订单维度: 金额、数量、支付方式
- **核心能力**: 元数据分类管理、数据类型校验、关联规则场景

### 2. 规则模板管理模块
- **核心作用**: 封装通用规则场景的模板，降低业务人员的配置成本
- **模板类型**:
  - 基础模板: 固定逻辑，仅需填写参数（如满100减20）
  - 自定义模板: 支持拖拽配置条件和动作
- **核心能力**: 模板新增/编辑/下线、模板关联元数据、模板版本管理

### 3. 规则配置模块
- **核心作用**: 业务人员基于「元数据+规则模板」配置具体的业务规则
- **配置方式**: 可视化拖拽配置 + 简单脚本配置
- **配置要素**:
  - 规则基本信息: 名称、编码、描述、生效业务域
  - 规则条件: 多维度组合，支持与/或/非
  - 规则动作: 满足条件后执行的操作
  - 规则属性: 生效时间、优先级、适用范围

### 4. 版本管理模块
- **核心作用**: 记录规则的所有变更记录，支持版本回滚、版本对比
- **版本状态**: 草稿、待发布、已发布、已下线、已回滚
- **核心能力**: 
  - 新增版本
  - 版本预览
  - 版本对比
  - 版本回滚

### 5. 灰度发布模块
- **核心作用**: 支持规则的分批次灰度执行，降低全量发布的风险
- **灰度维度**:
  - 用户维度: 用户ID、用户等级、地域、标签
  - 流量维度: 随机百分比（10%/30%/50%）
  - 设备维度: APP、小程序、H5
- **核心能力**: 灰度规则配置、灰度比例调整、灰度暂停/继续、全量发布

### 6. 规则引擎模块
- **核心作用**: 规则中心的底层执行核心，负责规则解析、规则匹配、规则执行
- **核心能力**:
  - 规则解析: 将可视化规则转化为可执行的逻辑表达式
  - 规则匹配: 提取请求中的维度数据，与规则条件进行匹配
  - 规则执行: 按规则优先级执行匹配成功的规则动作
  - 降级策略: 规则引擎异常时快速降级

### 7. 权限管理模块
- **核心作用**: 管控管理端的操作权限，避免未授权人员修改/发布规则
- **权限模型**: 采用「角色-权限-资源」三级模型
  - 资源: 规则模板、规则配置、版本、灰度、日志等
  - 权限: 查看、编辑、发布、下线、回滚、灰度配置、日志查看等
  - 角色: 超级管理员、规则管理员、业务运营、查看人员

### 8. 监控日志模块
- **核心作用**: 覆盖规则全生命周期的监控和日志记录
- **监控维度**:
  - 规则状态监控: 已发布/灰度/下线规则的数量
  - 规则执行监控: 匹配成功率、执行成功率、执行耗时、异常数量
  - 业务效果监控: 规则执行后的业务数据
- **日志维度**:
  - 操作日志: 管理端所有操作记录
  - 执行日志: C端每一次规则执行的详细记录
  - 异常日志: 规则执行过程中的所有异常

## 技术栈

- **框架**: Spring Boot 2.7
- **数据访问**: Spring Data JPA
- **数据库**: H2 (开发) / MySQL (生产)
- **缓存**: Caffeine
- **规则表达式**: MVEL
- **构建工具**: Maven

## 项目结构

```
com.example.engine_center/
├── config/              # 配置类
├── common/              # 公共类和工具
├── enums/               # 枚举类
├── exception/           # 异常处理
├── aop/                 # AOP切面
├── entity/              # 实体类
│   ├── metadata/        # 元数据管理
│   ├── template/        # 规则模板管理
│   ├── rule/            # 规则配置
│   ├── version/         # 版本管理
│   ├── gray/            # 灰度发布
│   ├── permission/      # 权限管理
│   └── monitor/         # 监控日志
├── repository/          # 数据访问层
├── service/             # 业务逻辑层
│   ├── metadata/        # 元数据管理服务
│   ├── template/        # 规则模板服务
│   ├── rule/            # 规则配置服务
│   ├── version/         # 版本管理服务
│   ├── gray/            # 灰度发布服务
│   ├── engine/          # 规则引擎服务
│   ├── permission/      # 权限管理服务
│   └── monitor/         # 监控日志服务
├── controller/          # REST API控制器
└── EngineCenterApplication.java
```

## API 接口

### 元数据管理
- `POST /api/metadata` - 创建元数据
- `PUT /api/metadata/{id}` - 更新元数据
- `DELETE /api/metadata/{id}` - 删除元数据
- `GET /api/metadata` - 查询所有元数据
- `GET /api/metadata/{id}` - 根据ID查询
- `GET /api/metadata/category/{category}` - 根据分类查询
- `GET /api/metadata/scene/{sceneCode}` - 根据场景查询

### 规则模板管理
- `POST /api/template` - 创建模板
- `PUT /api/template/{id}` - 更新模板
- `DELETE /api/template/{id}` - 删除模板
- `GET /api/template` - 查询所有模板
- `POST /api/template/{id}/offline` - 下线模板

### 规则配置管理
- `POST /api/rule` - 创建规则
- `PUT /api/rule/{id}` - 更新规则
- `DELETE /api/rule/{id}` - 删除规则
- `GET /api/rule` - 查询所有规则
- `POST /api/rule/{id}/publish` - 发布规则
- `POST /api/rule/{id}/offline` - 下线规则

### 版本管理
- `GET /api/version/rule/{ruleId}` - 查询规则的所有版本
- `POST /api/version/rule/{ruleId}/rollback` - 版本回滚
- `GET /api/version/rule/{ruleId}/compare` - 版本对比

### 灰度发布
- `POST /api/gray` - 创建灰度发布
- `POST /api/gray/{id}/start` - 开始灰度
- `POST /api/gray/{id}/pause` - 暂停灰度
- `POST /api/gray/{id}/resume` - 继续灰度
- `POST /api/gray/{id}/full-release` - 全量发布
- `POST /api/gray/{id}/adjust-percentage` - 调整灰度比例

### 规则引擎
- `POST /api/engine/match/{sceneCode}` - 规则匹配
- `POST /api/engine/execute/{sceneCode}` - 规则执行

### 权限管理
- `POST /api/permission/role` - 创建角色
- `POST /api/permission/role/{id}/assign-permissions` - 分配权限
- `POST /api/permission/user/{userId}/assign-role` - 分配角色
- `GET /api/permission/user/{userId}/check-permission` - 权限校验

### 监控日志
- `GET /api/monitor/statistics/rule` - 规则统计
- `GET /api/monitor/statistics/execution` - 执行统计
- `GET /api/monitor/logs/operation` - 操作日志查询
- `GET /api/monitor/logs/execution` - 执行日志查询
- `GET /api/monitor/logs/exception/unhandled` - 未处理异常查询

## 快速开始

### 编译
```bash
mvn clean compile
```

### 运行
```bash
mvn spring-boot:run
```

### 访问
- **管理端测试页面**: http://localhost:8080 (8大模块管理功能)
- **C端测试页面**: http://localhost:8080/c-client.html (规则引擎调用测试)
- **H2控制台**: http://localhost:8080/h2-console
  - JDBC URL: `jdbc:h2:mem:enginecenter`
  - 用户名: `sa`
  - 密码: (空)

## 测试页面功能

### 🎯 C端测试页面 (`/c-client.html`)
模拟真实业务场景，测试规则匹配与执行：

| 功能 | 说明 |
|------|------|
| **场景选择** | 订单优惠 / 活动营销 / 会员权益 |
| **快捷预设** | 新用户 / VIP用户 / 大额订单 / 普通用户 |
| **规则匹配** | 查看哪些规则匹配成功 |
| **规则执行** | 执行规则并获取动作结果 |
| **执行指标** | 匹配数/成功数/耗时实时展示 |
| **测试历史** | 保存最近10次测试记录 |

### 🔧 管理端测试页面 (`/`)

项目提供了一个可视化的测试页面 (`http://localhost:8080`)，包含以下功能：

| 模块 | 功能 |
|------|------|
| **元数据管理** | 创建元数据、查询所有元数据 |
| **规则模板管理** | 创建模板、查询所有模板 |
| **规则配置管理** | 创建规则、查询所有规则 |
| **规则引擎** | 规则匹配测试、规则执行测试 |
| **版本管理** | 查询版本历史、版本回滚 |
| **灰度发布** | 创建灰度、查询灰度状态 |
| **权限管理** | 查询角色/权限、查询用户权限 |
| **监控日志** | 查看统计、查看各类日志 |

### 使用步骤

1. **启动应用**: `mvn spring-boot:run`
2. **访问首页**: 打开浏览器访问 `http://localhost:8080`
3. **测试功能**: 点击各模块按钮进行测试
4. **查看结果**: 响应结果以JSON格式展示在结果框中

## 示例请求

### 创建元数据
```bash
curl -X POST http://localhost:8080/api/metadata \
  -H "Content-Type: application/json" \
  -d '{
    "name": "用户等级",
    "code": "userLevel",
    "description": "用户等级",
    "category": "USER",
    "dataType": "STRING",
    "required": true
  }'
```

### 规则匹配
```bash
curl -X POST http://localhost:8080/api/engine/match/order \
  -H "Content-Type: application/json" \
  -d '{
    "userId": "12345",
    "userLevel": "V2",
    "orderAmount": 300,
    "productType": "course"
  }'
```

### 规则执行
```bash
curl -X POST http://localhost:8080/api/engine/execute/order \
  -H "Content-Type: application/json" \
  -d '{
    "userId": "12345",
    "userLevel": "V2",
    "orderAmount": 300,
    "productType": "course",
    "sceneCode": "order"
  }'
```
