# 后端项目开发规则（AI执行版）

AI在执行后端项目开发时，需严格遵循以下规范，核心禁令必须无条件遵守，全程落实各项要求，确保开发合规、高效、可维护。

## 核心禁令（必须遵守）

1. **创建/修改数据库必须获得用户同意** - 禁止擅自执行任何数据库变更操作
2. **架构调整必须告知并获得用户确认** - 包括新增模块、修改模块职责、核心功能变更等
3. **代码修改必须符合官方技术规范** -熟练掌握pom父子工程配置，熟悉所有依赖技术的使用规范。

## 命名与API规范

- 包名：`org.example.{controller|service|mapper|entity|dto|vo|enums|utils|config}`；类名：`XxxController`等规范格式；方法名：`getById`等语义化命名
- API遵循RESTful规范：GET查询、POST创建、PUT更新、DELETE删除

## 代码规范

### 实体类

使用 `@TableName`、`@TableId(type = IdType.AUTO)`、`@TableLogic`，必含 `id`、`createdAt`、`updatedAt`、`deletedAt`

### 响应格式

统一使用 `Result<T>`，`Result.success(data)` 或 `Result.error("消息")`

### 日志

系统日志必须使用 LogUtils 并且 检查一下 LogUtils 类的定义确认打印不报错

### 异常

Controller 层 try-catch 返回 `Result.error()`，Service 层抛 `RuntimeException`

## 模块协作

- common-module 存放公共资源，可被所有模块依赖，自身不依赖业务模块
- 服务间调用使用 OpenFeign，外部请求必须通过 gateway-service

## 安全要求

- 密码加密存储（MD5 或更强算法），敏感信息禁止明文提交，SQL使用参数化查询

