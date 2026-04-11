# 数据库表管理模块前后端开发 - Verification Checklist

## common-module 相关检查
- [ ] DatabaseTable 实体类创建完成，包含所有必需字段
- [ ] DatabaseTable 实体类使用 MyBatis-Plus 注解（@TableName, @TableId, @TableLogic 等）
- [ ] DatabaseTable 实体类包含审计字段（createdAt, updatedAt）
- [ ] TableField 内部类创建完成
- [ ] DatabaseTablePageRequest DTO 创建完成
- [ ] DatabaseTableCreateRequest DTO 创建完成
- [ ] DatabaseTableVO VO 创建完成
- [ ] 数据库表 SQL 文件创建完成，符合 MySQL 规范

## sys-service 相关检查
- [ ] DatabaseTableMapper 接口创建完成，继承 BaseMapper
- [ ] DatabaseTableService 接口创建完成
- [ ] DatabaseTableServiceImpl 实现类创建完成
- [ ] DatabaseTableController 控制器创建完成
- [ ] 分页查询接口实现完成，支持筛选
- [ ] 详情查询接口实现完成
- [ ] 新增接口实现完成
- [ ] 删除接口实现完成，使用逻辑删除
- [ ] IP 列表查询接口实现完成，返回固定列表
- [ ] 所有接口使用 Result 统一返回格式
- [ ] 使用 LogUtils 记录日志
- [ ] 异常处理完善

## ai-service 相关检查
- [ ] TableField 模型类创建完成
- [ ] GenerateTableRequest 模型类创建完成
- [ ] GenerateTableResponse 模型类创建完成
- [ ] SqlGenerationService 服务类创建完成
- [ ] SqlController 完善，实现 /sql/generate 接口
- [ ] AI 调用逻辑正确实现（参考 StructuredOutputService）
- [ ] 返回的 tableStructure 为 List 格式
- [ ] 返回的 createSql 为完整的 CREATE TABLE 语句
- [ ] 异常处理和日志记录完善

## 前端相关检查
- [ ] databaseTable.js 修改完成，对接真实接口
- [ ] getPage 方法对接 sys-service 分页查询接口
- [ ] getById 方法对接 sys-service 详情查询接口
- [ ] create 方法对接 sys-service 新增接口
- [ ] delete 方法对接 sys-service 删除接口
- [ ] getIpList 等下拉选项方法对接真实接口
- [ ] 请求通过网关发送
- [ ] DatabaseTableView.vue 适配真实接口响应格式
- [ ] 列表页面能正确显示数据
- [ ] 搜索功能正常工作
- [ ] 分页功能正常
- [ ] 详情抽屉能正确显示
- [ ] 删除功能正常
- [ ] generateTableStructure 方法直接请求 ai-service（不走网关）
- [ ] 预览按钮能正确调用 ai-service
- [ ] 生成的表结构能正确显示
- [ ] 生成的 SQL 能正确显示和复制
- [ ] 跨域配置正确

## 集成测试检查
- [ ] 整个流程可以正常运行（新增 → 预览 → 提交 → 列表显示 → 详情查看 → 删除）
- [ ] AI 生成功能正常工作
