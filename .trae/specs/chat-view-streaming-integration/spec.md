# ChatView 流式聊天集成 - Product Requirement Document

## Overview
- **Summary**: 集成前端 ChatView 组件与后端流式聊天接口，实现完整的 AI 对话功能
- **Purpose**: 让用户可以通过 ChatView 组件与 AI 智能体进行实时流式对话
- **Target Users**: 前端用户

## Goals
- 创建聊天 API 封装文件
- 在 ChatView 中集成流式请求
- 实现 threadId 管理
- 实现 AI 回复的流式显示

## Non-Goals (Out of Scope)
- 不修改后端接口
- 不修改聊天界面样式
- 不实现额外的聊天功能（如图片上传等）

## Background & Context
- 后端接口已就绪：`GET /ai/chat/stream`，接受 `message` 和 `threadId` 参数
- 前端已有 `aiAxios.js` 服务文件
- ChatView 组件已有基本的聊天界面和模拟回复功能

## Functional Requirements
- **FR-1**: 创建聊天 API 文件，封装流式请求
- **FR-2**: 在 ChatView 中管理 threadId（首次生成，后续复用）
- **FR-3**: 发送用户消息时调用后端流式接口
- **FR-4**: 流式显示 AI 回复内容

## Non-Functional Requirements
- **NFR-1**: 流式响应需实时显示，无明显延迟
- **NFR-2**: threadId 需在会话期间保持一致

## Constraints
- **Technical**: 使用 Vue 3 + axios + EventSource 或 Fetch API 处理流式响应
- **Dependencies**: 后端服务必须运行

## Assumptions
- 后端接口返回文本流格式
- 已有 aiAxios.js 可以复用或扩展

## Acceptance Criteria

### AC-1: 创建聊天 API 文件
- **Given**: 项目已有 api 文件夹结构
- **When**: 创建聊天 API 文件
- **Then**: API 文件应封装流式聊天请求，接受 message 和 threadId 参数
- **Verification**: `human-judgment`

### AC-2: 管理 threadId
- **Given**: 用户首次进入聊天页面
- **When**: 用户发送第一条消息
- **Then**: 自动生成一个新的 threadId 并保存
- **Verification**: `programmatic`

### AC-3: 调用后端接口
- **Given**: 用户输入消息并点击发送
- **When**: 发送消息
- **Then**: 调用后端 /ai/chat/stream 接口，传递 message 和 threadId
- **Verification**: `programmatic`

### AC-4: 流式显示回复
- **Given**: 后端返回流式响应
- **When**: 接收响应数据
- **Then**: 逐字/逐块显示 AI 回复内容
- **Verification**: `human-judgment`

## Open Questions
- [ ] 后端流式响应的具体格式是什么？
