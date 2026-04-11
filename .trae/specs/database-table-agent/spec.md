# 数据库表管理智能体系统 - 产品需求文档

## Overview
- **Summary**: 基于 Spring AI Alibaba 多智能体架构，开发一个能够根据用户自然语言描述智能生成 MySQL 建表语句和表结构的系统。系统包含两个核心智能体：信息校验智能体和 SQL 生成智能体，支持信息不足时给出 AI 建议。
- **Purpose**: 简化数据库表设计流程，通过自然语言交互快速生成标准建表语句，提高开发效率。
- **Target Users**: 数据库管理员、后端开发人员、系统架构师

## Goals
- 实现信息校验智能体，判断用户输入是否足够生成表结构
- 实现 SQL 生成智能体，根据充足信息生成标准 MySQL 建表语句
- 支持信息不足时返回 AI 建议（aiSuggestions 字段）
- 整合到现有数据库表管理功能中
- 保持前端和后端代码风格一致性

## Non-Goals (Out of Scope)
- 不修改数据库表结构（仅生成语句）
- 不执行 SQL 语句
- 不支持除 MySQL 外的其他数据库
- 不修改 ai-mcp-service 模块的原有代码（在 ai-service 实现）

## Background & Context
- 现有系统已有数据库表管理功能（DatabaseTableView.vue）
- 参考项目 SAA-Agent11-Structured 和 SAA-Agent12-Multi01 提供了完整的智能体实现示例
- 使用 Spring AI Alibaba Agent Framework 实现多智能体协作
- 结构化输出使用 BeanOutputConverter 或 outputType 实现类型安全

## Functional Requirements
- **FR-1**: 前端移除备注字段，调整表单结构
- **FR-2**: 实现信息校验智能体，接收表名、表描述、用户描述
- **FR-3**: 信息校验智能体判断能否生成表结构，不能则返回 aiSuggestions
- **FR-4**: 实现 SQL 生成智能体，生成 MySQL 建表语句和表结构
- **FR-5**: 创建统一的请求/响应实体类（放在 common-module）
- **FR-6**: 实现后端 API 接口，整合两个智能体
- **FR-7**: 前端调整预览功能，显示 AI 建议或生成的表结构/SQL

## Non-Functional Requirements
- **NFR-1**: API 响应时间 &lt; 30 秒（考虑 AI 处理时间）
- **NFR-2**: 代码符合项目现有规范
- **NFR-3**: 结构化输出必须类型安全
- **NFR-4**: 用户描述必填，表名和表描述可为空

## Constraints
- **Technical**: Java 21, Spring Boot 3.x, Spring AI Alibaba, Vue 3, Element Plus
- **Business**: 保持与现有系统风格一致，不破坏现有功能
- **Dependencies**: 依赖 common-module 共享实体，依赖 ai-service 现有配置

## Assumptions
- AI 服务（火山引擎/阿里云百炼）配置正常
- Redis 服务可用（用于智能体状态保存）
- 前端和后端可以正常通信

## Acceptance Criteria

### AC-1: 前端表单调整
- **Given**: 用户打开新增数据库表配置对话框
- **When**: 查看表单字段
- **Then**: 备注字段已移除，显示表名、表描述、用户描述等字段
- **Verification**: `human-judgment`

### AC-2: 接口输入校验
- **Given**: 用户点击预览按钮
- **When**: 用户描述为空
- **Then**: 接口返回错误提示"用户描述不能为空"
- **Verification**: `programmatic`

### AC-3: 信息不足返回 AI 建议
- **Given**: 用户输入信息不足以生成表结构
- **When**: 点击预览按钮
- **Then**: 返回结果包含 aiSuggestions 字段，前端显示 AI 建议文本，不显示表结构和 SQL
- **Verification**: `programmatic`

### AC-4: 信息充足生成表结构和 SQL
- **Given**: 用户输入信息充足
- **When**: 点击预览按钮
- **Then**: 返回结果包含表结构（tableStructure）和创建 SQL（createSql），前端正确显示
- **Verification**: `programmatic`

### AC-5: 实体类完整性
- **Given**: 查看 common-module 代码
- **When**: 检查新增的实体类
- **Then**: 包含请求和响应实体，响应实体包含 canCreate、aiSuggestions、tableStructure、createSql 等字段
- **Verification**: `human-judgment`

### AC-6: 多智能体实现
- **Given**: 查看 ai-service 代码
- **When**: 检查智能体配置和服务
- **Then**: 实现了信息校验智能体和 SQL 生成智能体，使用结构化输出
- **Verification**: `human-judgment`

## Open Questions
- [ ] 是否需要支持其他数据库类型？
- [ ] 是否需要保存生成历史记录？
