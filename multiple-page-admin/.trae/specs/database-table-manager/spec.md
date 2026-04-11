# 数据库表创建管理功能 Spec

## Why

需要在系统设置页面中添加数据库表创建管理功能，实现对数据库表的配置、搜索、查看详情和删除操作，使用 Mock 数据模拟接口。

## What Changes

* 在 SettingsView\.vue 中新增"数据库表管理"Tab 页

* 创建 `databaseTable/DatabaseTableView.vue` 视图组件

* 创建 `databaseTable/DatabaseTableApi.js` API 模块

* 参考 ArticlesView\.vue 的列表设计风格

* 实现完整的搜索、列表、新增、详情、删除功能

## Impact

* Affected specs: 无

* Affected code:

  * `pages/admin/views/settings/SettingsView.vue` - 添加新 Tab

  * `pages/admin/views/settings/databaseTable/DatabaseTableView.vue` - 新增

  * `pages/admin/api/databaseTable.js` - 新增

  * `pages/admin/router/index.js` - 调整路径问题

## ADDED Requirements

### Requirement: 数据库表管理列表页

系统应提供数据库表配置的管理界面

#### Scenario: 访问数据库表管理Tab

* **WHEN** 用户点击"数据库表管理"Tab

* **THEN** 显示数据库表配置列表

#### Scenario: 搜索筛选

* **WHEN** 用户输入筛选条件并点击查询

* **THEN** 根据 IP、描述、表名、库名进行筛选显示

#### Scenario: 查看详情

* **WHEN** 用户点击列表中的详情按钮

* **THEN** 打开抽屉显示用户描述、表结构、SQL 语句

#### Scenario: 删除确认

* **WHEN** 用户点击删除按钮

* **THEN** 弹出确认对话框，确认后删除并刷新列表

#### Scenario: 新增表配置

* **WHEN** 用户点击新增按钮并填写表单

* **THEN** 调用 Mock 接口生成表结构和SQL，保存配置

### Requirement: 数据库表管理搜索栏

搜索栏包含以下筛选项：

* IP：下拉选择

* 描述：输入框，模糊搜索

* 表名：下拉选择

* 库名：下拉选择（数据库名）

* 搜索按钮 + 重置按钮

### Requirement: 数据库表管理列表字段

列表展示列：

1. ID
2. IP:端口
3. 运营商（文本）
4. 数据库（库名）
5. 表名
6. 关联表（以 Tag 标签形式展示）
7. 本表描述
8. 备注
9. 操作列：删除按钮、详情按钮

### Requirement: 详情抽屉

展示三部分内容：

1. 用户设计表文本描述
2. 系统生成的表结构（字段、类型、长度、主键、索引等）
3. 执行创建时的真实 SQL 语句（代码块高亮，可复制）

### Requirement: 新增表单

表单字段：

* IP:端口

* 运营商

* 数据库（库名）

* 表名

* 关联表（可多选/逗号分隔）

* 本表描述

* 备注

* 用户描述输入框（大文本域，右下角有预览图标）

#### Scenario: 预览表结构和SQL

* **WHEN** 用户在用户描述框输入内容后点击预览图标

* **THEN** 调用接口生成表结构和SQL，实时展示给用户

### Requirement: Mock 数据接口

前端使用 Mock 数据模拟所有接口：

* 查询列表

* 搜索

* 新增

* 删除

* 获取详情

* 根据描述生成表结构与SQL

## UI与交互要求

* 列表支持分页

* 标签样式展示关联表

* SQL 代码高亮

* 表单校验必填项

* 删除二次确认

* 加载状态、成功/失败提示

* 响应式布局

## MODIFIED Requirements

### Requirement: SettingsView\.vue 改造

将现有 SettingsView\.vue 改造为包含 Tab 切换的结构：

* 基本设置

* 安全设置

* 通知设置

* **数据库表管理**（新增）

