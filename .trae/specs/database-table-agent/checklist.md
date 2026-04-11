# 数据库表管理智能体系统 - 验证清单

## 后端验证
- [ ] common-module 中新增了 TableGenerateRequest 和 TableGenerateResponse 实体类
- [ ] TableGenerateResponse 包含 canCreate、aiSuggestions、tableStructure、createSql 等字段
- [ ] ai-service 中配置了信息校验智能体和 SQL 生成智能体
- [ ] 智能体使用了结构化输出（outputType 或 outputSchema）
- [ ] 实现了 TableAgentService 整合两个智能体
- [ ] 实现了 REST API 接口，路径和格式正确
- [ ] 接口对 userDescription 进行了必填校验
- [ ] 接口返回 Result&lt;TableGenerateResponse&gt; 格式
- [ ] 代码符合项目编码规范
- [ ] 使用了 Lombok 注解简化代码

## 前端验证
- [ ] DatabaseTableView.vue 中移除了备注字段
- [ ] 表单验证规则已相应调整
- [ ] 详情抽屉中也移除了备注显示
- [ ] databaseTable.js API 已更新，传递正确的参数
- [ ] 预览功能根据 canCreate 判断显示内容
- [ ] canCreate=false 时显示 aiSuggestions 文本
- [ ] canCreate=true 时显示表结构和创建 SQL
- [ ] 前端样式美观，符合现有风格
- [ ] 前端代码符合项目规范

## 功能验证
- [ ] 用户描述为空时接口返回错误提示
- [ ] 信息不足时返回 aiSuggestions 并在前端显示
- [ ] 信息充足时生成表结构和 SQL 并在前端显示
- [ ] 生成的 MySQL 建表语句格式正确
- [ ] 表结构数据完整正确
- [ ] 整个流程响应时间在可接受范围内（&lt; 30秒）

## 兼容性验证
- [ ] 不影响现有数据库表管理的其他功能
- [ ] 实体类更新保持向后兼容
- [ ] 不修改 ai-mcp-service 模块的原有代码
