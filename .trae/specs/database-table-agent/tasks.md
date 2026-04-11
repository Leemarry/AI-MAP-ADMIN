# 数据库表管理智能体系统 - 实现计划

## [ ] Task 1: 在 common-module 中新增请求和响应实体类
- **Priority**: P0
- **Depends On**: None
- **Description**:
  - 创建 TableGenerateRequest 类：包含 tableName、tableDescription、userDescription 字段
  - 创建 TableGenerateResponse 类：包含 canCreate（boolean）、aiSuggestions（String）、tableName（String）、tableDescription（String）、tableStructure（List&lt;TableField&gt;）、createSql（String）
  - 复用已有的 TableField 实体类
- **Acceptance Criteria Addressed**: [AC-5]
- **Test Requirements**:
  - `programmatic` TR-1.1: 实体类包含所有必需字段
  - `human-judgement` TR-1.2: 使用 Lombok 注解，符合项目编码规范
- **Notes**: 放在 org.example.dto 或 org.example.vo 包下

## [ ] Task 2: 在 ai-service 中配置智能体（AgentConfig）
- **Priority**: P0
- **Depends On**: Task 1
- **Description**:
  - 创建信息校验智能体（tableCheckAgent）：判断用户输入是否足够生成表结构
  - 创建 SQL 生成智能体（sqlGenerateAgent）：生成 MySQL 建表语句和表结构
  - 配置 SequentialAgent 工作流整合两个智能体
  - 参考 SAA-Agent12-Multi01 的 AgentConfig.java
- **Acceptance Criteria Addressed**: [AC-6]
- **Test Requirements**:
  - `human-judgement` TR-2.1: 智能体使用结构化输出（outputType/outputSchema）
  - `human-judgement` TR-2.2: 智能体 instruction 清晰明确
- **Notes**: 复用 ai-service 已有的 ChatModel 和 Redisson 配置

## [ ] Task 3: 在 ai-service 中实现智能体服务
- **Priority**: P0
- **Depends On**: Task 2
- **Description**:
  - 创建 TableAgentService 类，整合两个智能体
  - 实现处理逻辑：先调用校验智能体，根据结果决定是否调用生成智能体
  - 解析智能体输出，组装成 TableGenerateResponse
  - 参考 SAA-Agent12-Multi01 的 TableCreateService.java
- **Acceptance Criteria Addressed**: [AC-3, AC-4, AC-6]
- **Test Requirements**:
  - `programmatic` TR-3.1: 服务正确处理 canCreate=true/false 两种情况
  - `programmatic` TR-3.2: 返回结果包含所有必需字段
- **Notes**: 使用 ObjectMapper 解析 JSON 输出

## [ ] Task 4: 在 ai-service 中实现 REST API 接口
- **Priority**: P0
- **Depends On**: Task 3
- **Description**:
  - 修改或新增 Controller，提供 /api/table/generate 接口
  - 实现输入校验：userDescription 不能为空
  - 返回 Result&lt;TableGenerateResponse&gt; 格式
- **Acceptance Criteria Addressed**: [AC-2, AC-3, AC-4]
- **Test Requirements**:
  - `programmatic` TR-4.1: userDescription 为空时返回错误
  - `programmatic` TR-4.2: 接口路径和请求/响应格式正确
- **Notes**: 可以修改现有的 SqlController

## [ ] Task 5: 前端调整 - 移除备注字段
- **Priority**: P1
- **Depends On**: None
- **Description**:
  - 修改 DatabaseTableView.vue，移除表单中的备注字段
  - 调整相关的表单验证规则
  - 调整详情抽屉中的显示
- **Acceptance Criteria Addressed**: [AC-1]
- **Test Requirements**:
  - `human-judgement` TR-5.1: 新增和详情中备注字段已移除
  - `human-judgement` TR-5.2: 表单布局美观，符合现有风格
- **Notes**: 同时移除相关的 addForm 和 addFormRules 中的备注配置

## [ ] Task 6: 前端调整 - 更新 API 调用
- **Priority**: P1
- **Depends On**: Task 4
- **Description**:
  - 更新 databaseTable.js API 文件，调整 generateTableStructure 接口调用
  - 传递 tableName、tableDescription、userDescription 三个参数
- **Acceptance Criteria Addressed**: [AC-2, AC-3, AC-4]
- **Test Requirements**:
  - `programmatic` TR-6.1: API 调用传递正确的参数
- **Notes**: 确保与后端接口保持一致

## [ ] Task 7: 前端调整 - 更新预览功能显示
- **Priority**: P1
- **Depends On**: Task 6
- **Description**:
  - 修改 DatabaseTableView.vue 的预览部分
  - 根据 canCreate 判断显示内容：
    - canCreate=false：显示 aiSuggestions 文本
    - canCreate=true：显示表结构和创建 SQL
  - 调整样式确保美观
- **Acceptance Criteria Addressed**: [AC-3, AC-4]
- **Test Requirements**:
  - `human-judgement` TR-7.1: 信息不足时正确显示 AI 建议
  - `human-judgement` TR-7.2: 信息充足时正确显示表结构和 SQL
- **Notes**: 保持与现有预览区域风格一致

## [ ] Task 8: 更新相关实体类（DatabaseTable 等）
- **Priority**: P2
- **Depends On**: Task 1
- **Description**:
  - 检查并更新 DatabaseTable、DatabaseTableVO、DatabaseTableCreateRequest 等实体类
  - 确保与新的功能兼容（如移除 remark 相关逻辑）
- **Acceptance Criteria Addressed**: [AC-1, AC-5]
- **Test Requirements**:
  - `human-judgement` TR-8.1: 实体类更新合理，不破坏现有功能
- **Notes**: 谨慎修改，确保向后兼容
