# 数据库表管理模块前后端开发 - Product Requirement Document

## Overview
- **Summary**: 开发一个完整的数据库表管理模块，包含前后端功能。后端提供数据库表配置的增删查改接口，前端提供可视化配置界面，并集成AI智能生成表结构和SQL的功能。
- **Purpose**: 让用户可以通过可视化界面管理数据库表配置，支持AI辅助自动生成表结构和SQL，提升开发效率。
- **Target Users**: 系统管理员、开发人员

## Goals
- 在 common-module 中创建数据库表管理相关实体类
- 在 sys-service 中实现数据库表配置的增删查改接口
- 在 ai-service 中实现智能生成表结构和SQL的功能
- 前端对接后端真实接口，请求走网关
- 前端预览按钮直接调用 ai-service

## Non-Goals (Out of Scope)
- 不实现真实的数据库连接和建表执行
- 不实现表结构的修改功能
- 不实现用户权限控制

## Background & Context
- 前端已有 mock 数据的实现，参考 `databaseTable.js`
- 后端项目结构为 Spring Cloud Alibaba 微服务架构
- common-module 存放公共实体和工具
- sys-service 提供系统管理接口
- ai-service 提供AI相关服务，已有 StructuredOutputService 可以参考
- ai-service 已配置火山引擎AI（VolcEngine）
- 网关服务统一转发请求

## Functional Requirements
- **FR-1**: 创建数据库表配置实体类和数据库表SQL
- **FR-2**: 实现数据库表配置的分页查询接口
- **FR-3**: 实现数据库表配置的详情查询接口
- **FR-4**: 实现数据库表配置的新增接口
- **FR-5**: 实现数据库表配置的删除接口
- **FR-6**: 实现IP列表查询接口（用于前端下拉菜单）
- **FR-7**: 实现根据描述生成表结构和SQL的AI接口
- **FR-8**: 前端对接 sys-service 接口，请求走网关
- **FR-9**: 前端预览按钮直接调用 ai-service 接口

## Non-Functional Requirements
- **NFR-1**: 接口响应时间 < 500ms（AI接口除外）
- **NFR-2**: AI接口响应时间 < 10s
- **NFR-3**: 所有接口使用统一的 Result 响应格式
- **NFR-4**: 实体类包含审计字段（created_at, updated_at）
- **NFR-5**: 使用 MyBatis-Plus 进行数据库操作

## Constraints
- **Technical**: Java 17+, Spring Boot 3.x, MyBatis-Plus, Vue3 + Element Plus
- **Business**: IP列表默认写死返回：localhost:3306
- **Dependencies**: 
  - common-module 已有的 Result、LogUtils 等
  - ai-service 已有的 Agent 配置和 ChatClient

## Assumptions
- 数据库使用 MySQL
- 网关服务已正确配置路由
- ai-service 的火山引擎AI配置正常
- 前端已有 axios 配置可以请求网关

## Acceptance Criteria

### AC-1: 实体类和数据库表创建
- **Given**: common-module 项目
- **When**: 创建 DatabaseTable 实体类和相关 DTO、VO
- **Then**: 实体类包含所有必需字段和审计字段，数据库表 SQL 符合规范
- **Verification**: `programmatic`
- **Notes**: 参考 mock 数据结构创建字段

### AC-2: sys-service 分页查询接口
- **Given**: sys-service 项目
- **When**: 调用分页查询接口
- **Then**: 返回分页数据，支持按 IP、描述、表名、库名筛选
- **Verification**: `programmatic`
- **Notes**: 使用 MyBatis-Plus Page 分页

### AC-3: sys-service 详情查询接口
- **Given**: sys-service 项目
- **When**: 根据 ID 查询详情
- **Then**: 返回完整的配置信息，包含表结构和 SQL
- **Verification**: `programmatic`

### AC-4: sys-service 新增接口
- **Given**: sys-service 项目
- **When**: 提交新增请求
- **Then**: 数据保存成功，返回新增记录的 ID
- **Verification**: `programmatic`

### AC-5: sys-service 删除接口
- **Given**: sys-service 项目
- **When**: 根据 ID 删除记录
- **Then**: 记录被软删除（使用 @TableLogic）
- **Verification**: `programmatic`

### AC-6: IP列表查询接口
- **Given**: sys-service 项目
- **When**: 调用 IP 列表接口
- **Then**: 返回固定的 IP 列表，包含 localhost:3306
- **Verification**: `programmatic`

### AC-7: ai-service 智能生成接口
- **Given**: ai-service 项目
- **When**: 提交用户描述
- **Then**: AI 返回格式化的表结构和 SQL，可直接用于前端显示
- **Verification**: `programmatic`
- **Notes**: 参考 StructuredOutputService 的实现方式

### AC-8: 前端对接 sys-service
- **Given**: 前端项目
- **When**: 访问数据库表管理页面
- **Then**: 通过网关请求 sys-service 接口，数据正确显示
- **Verification**: `human-judgment`

### AC-9: 前端预览按钮调用 ai-service
- **Given**: 前端项目
- **When**: 点击新增表单的预览按钮
- **Then**: 直接请求 ai-service 接口，不走网关，正确显示生成结果
- **Verification**: `human-judgment`

## Open Questions
- [ ] 数据库表应该放在哪个库？（建议 sys_db）
- [ ] IP 列表除了 localhost:3306 还需要哪些？
