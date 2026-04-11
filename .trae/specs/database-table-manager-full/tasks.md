# 数据库表管理模块前后端开发 - The Implementation Plan (Decomposed and Prioritized Task List)

## [ ] Task 1: 创建 common-module 实体类和相关 DTO/VO
- **Priority**: P0
- **Depends On**: None
- **Description**: 
  - 在 common-module 中创建 DatabaseTable 实体类（包含 id, ipPort, operator, database, tableName, relatedTables, description, remark, userDescription, tableStructure, createSql, deleted, createdAt, updatedAt）
  - 创建 TableField 内部类（用于表结构字段）
  - 创建 DatabaseTablePageRequest DTO（分页查询请求）
  - 创建 DatabaseTableCreateRequest DTO（新增请求）
  - 创建 DatabaseTableVO VO（返回视图对象）
  - 在 sql 目录中创建数据库表 SQL 文件
- **Acceptance Criteria Addressed**: [AC-1]
- **Test Requirements**:
  - `programmatic` TR-1.1: 实体类包含所有必需字段，使用 MyBatis-Plus 注解
  - `programmatic` TR-1.2: 实体类包含审计字段（createdAt, updatedAt）和逻辑删除字段（deleted）
  - `programmatic` TR-1.3: DTO 和 VO 类创建完整
  - `programmatic` TR-1.4: SQL 文件包含建表语句，符合 MySQL 规范
- **Notes**: 参考 common-module 中现有实体类（如 File.java）的风格

## [ ] Task 2: 创建 sys-service 数据库表配置 CRUD 接口
- **Priority**: P0
- **Depends On**: [Task 1]
- **Description**: 
  - 创建 DatabaseTableMapper 接口
  - 创建 DatabaseTableService 接口和实现类
  - 创建 DatabaseTableController 控制器
  - 实现分页查询接口（GET /database-table/page）
  - 实现详情查询接口（GET /database-table/{id}）
  - 实现新增接口（POST /database-table）
  - 实现删除接口（DELETE /database-table/{id}）
  - 实现 IP 列表查询接口（GET /database-table/ip-list）
- **Acceptance Criteria Addressed**: [AC-2, AC-3, AC-4, AC-5, AC-6]
- **Test Requirements**:
  - `programmatic` TR-2.1: Mapper、Service、Controller 层代码完整
  - `programmatic` TR-2.2: 分页查询支持按 IP、描述、表名、库名筛选
  - `programmatic` TR-2.3: 删除使用逻辑删除（@TableLogic）
  - `programmatic` TR-2.4: IP 列表接口返回固定列表（包含 localhost:3306）
  - `programmatic` TR-2.5: 所有接口返回统一的 Result 格式
  - `programmatic` TR-2.6: 使用 LogUtils 记录日志
- **Notes**: 参考 auth-service 中 UserController 的实现风格

## [ ] Task 3: 创建 ai-service 智能生成表结构和 SQL 接口
- **Priority**: P0
- **Depends On**: None
- **Description**: 
  - 创建 TableField 模型类（field, type, length, isPrimaryKey, isAutoIncrement, comment）
  - 创建 GenerateTableRequest 模型类（userDescription）
  - 创建 GenerateTableResponse 模型类（tableStructure, createSql）
  - 创建 SqlGenerationService 服务类
  - 完善 SqlController，实现生成接口（POST /sql/generate）
  - 配置 AI Agent 或使用 ChatClient 实现
- **Acceptance Criteria Addressed**: [AC-7]
- **Test Requirements**:
  - `programmatic` TR-3.1: 模型类创建完整
  - `programmatic` TR-3.2: Service 层能正确调用 AI
  - `programmatic` TR-3.3: 返回的 tableStructure 为 List<TableField> 格式
  - `programmatic` TR-3.4: 返回的 createSql 为完整的 CREATE TABLE 语句
  - `programmatic` TR-3.5: 接口能正确处理异常和日志
- **Notes**: 参考 SAA-Agent11-Structured 项目中 StructuredOutputService 的实现

## [ ] Task 4: 前端对接 sys-service 接口
- **Priority**: P1
- **Depends On**: [Task 2]
- **Description**: 
  - 修改 databaseTable.js，将 mock 接口改为真实接口请求
  - 配置 axios 请求走网关
  - 更新 getPage 方法对接分页查询接口
  - 更新 getById 方法对接详情查询接口
  - 更新 create 方法对接新增接口
  - 更新 delete 方法对接删除接口
  - 更新 getIpList、getTableList、getDatabaseList、getOperatorList 方法
  - 修改 DatabaseTableView.vue 适配真实接口响应格式
- **Acceptance Criteria Addressed**: [AC-8]
- **Test Requirements**:
  - `human-judgement` TR-4.1: 列表页面能正确显示数据
  - `human-judgement` TR-4.2: 搜索功能正常工作
  - `human-judgement` TR-4.3: 分页功能正常
  - `human-judgement` TR-4.4: 详情抽屉能正确显示
  - `human-judgement` TR-4.5: 删除功能正常
- **Notes**: 确保请求通过网关，网关路由配置需同步

## [ ] Task 5: 前端预览按钮直接调用 ai-service
- **Priority**: P1
- **Depends On**: [Task 3]
- **Description**: 
  - 在 databaseTable.js 中添加 generateTableStructure 方法
  - 该方法直接请求 ai-service，不走网关
  - 修改 DatabaseTableView.vue，更新预览按钮的调用逻辑
  - 适配 ai-service 返回的数据格式
- **Acceptance Criteria Addressed**: [AC-9]
- **Test Requirements**:
  - `human-judgement` TR-5.1: 点击预览按钮能正确调用 ai-service
  - `human-judgement` TR-5.2: 生成的表结构能正确显示
  - `human-judgement` TR-5.3: 生成的 SQL 能正确显示和复制
- **Notes**: 确保 ai-service 的跨域配置正确

# Task Dependencies
- [Task 2] depends on [Task 1]
- [Task 4] depends on [Task 2]
- [Task 5] depends on [Task 3]
- [Task 3] 和 [Task 1] 可并行
- [Task 4] 和 [Task 5] 可并行（在各自依赖完成后）
