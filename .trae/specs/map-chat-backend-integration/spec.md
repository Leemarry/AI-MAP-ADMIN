# 地图对话系统前后端对接 - Product Requirement Document

## Overview
- **Summary**: 实现地图对话系统前端从 Mock 数据切换到真实后端 AI 服务，提供完整的自然语言地图交互功能
- **Purpose**: 解决前端目前使用 Mock 数据的局限性，实现真正的 AI 驱动地图对话，包括地点查询、路线规划、区域显示、热力图等功能
- **Target Users**: 地图对话系统的最终用户和开发维护人员

## Goals
- 前端能正常调用后端 `/ai/map/chat` 接口获取真实 AI 响应
- 后端正确返回 `ChatMapResponse` 格式数据，包装在统一 `Result<T>` 中
- 前后端数据格式完全兼容，无需修改前端业务逻辑
- Vite 代理正确配置，解决跨域问题
- 支持从 Mock 模式和真实模式切换

## Non-Goals (Out of Scope)
- 不修改现有的地图渲染逻辑 (MapPanel.vue)
- 不修改现有的 AI 智能体配置 (MapAgentConfig.java)
- 不添加新的地图功能类型（仅对接已有类型）
- 不修改 common-module 的 Result 类

## Background & Context
- 前端：Vue3 + Vite + Mapbox GL，目前使用 `apiAdapter.js` 中的 Mock 模式，通过 `ruleMatcher.js` 匹配规则返回数据
- 后端：Spring Cloud Alibaba + Spring AI，已有完整的 `ChatMapResponse`、`MapAction` 等模型类，运行在 7799 端口，context-path 为 `/ai`
- 统一响应：后端使用 `common-module` 中的 `Result<T>` 包装所有响应
- 现有接口：`/map/syncmcp` 是流式接口，不符合前端需求

## Functional Requirements
- **FR-1**: 前端配置 Vite 代理，将 `/api` 请求转发到后端 `http://localhost:7799/ai`
- **FR-2**: 前端 `apiAdapter.js` 支持真实 API 模式，可通过 `useMock: false` 切换
- **FR-3**: 前端真实 API 调用正确解析后端 `Result<ChatMapResponse>` 格式
- **FR-4**: 后端新增 `/map/chat` POST 接口，接收前端请求并返回标准格式响应
- **FR-5**: 后端接口使用 `Result<ChatMapResponse>` 包装返回数据

## Non-Functional Requirements
- **NFR-1**: 接口响应时间 < 10秒（包含 AI 调用）
- **NFR-2**: 前端切换模式无需重启开发服务器
- **NFR-3**: 代码遵循现有项目编码规范

## Constraints
- **Technical**: 后端必须使用现有模型类 (`ChatMapRequest`, `ChatMapResponse`)，使用统一 `Result<T>` 包装
- **Business**: 保持前端现有 Mock 功能作为备选方案
- **Dependencies**: 依赖后端已有的 AI 模型和智能体配置

## Assumptions
- 后端 AI 服务和火山引擎 API 配置正常
- 前端 Vite 开发服务器运行在默认 5174 端口
- 后端服务运行在 localhost:7799

## Acceptance Criteria

### AC-1: Vite 代理配置正确
- **Given**: Vite 开发服务器已启动
- **When**: 前端发起 `/api/chat` 请求
- **Then**: 请求被正确转发到 `http://localhost:7799/ai/map/chat`
- **Verification**: `programmatic`

### AC-2: 前端可切换 Mock/真实模式
- **Given**: 前端已加载
- **When**: 在 `apiAdapter.js` 中设置 `useMock: false`
- **Then**: 前端调用真实后端接口而不是 Mock
- **Verification**: `programmatic`

### AC-3: 前端正确解析 Result 包装
- **Given**: 后端返回 `Result<ChatMapResponse>`
- **When**: 前端接收响应
- **Then**: 正确提取 `result.data.reply` 和 `result.data.actions`，逻辑与 Mock 模式一致
- **Verification**: `programmatic`

### AC-4: 后端新增 /map/chat 接口
- **Given**: 后端服务已启动
- **When**: 发送 POST 请求到 `/ai/map/chat`，body: `{ "message": "黄鹤楼在哪里" }`
- **Then**: 返回 `Result<ChatMapResponse>` 格式，包含 reply 和 actions
- **Verification**: `programmatic`

### AC-5: 数据格式兼容性
- **Given**: 后端返回完整的 ChatMapResponse
- **When**: 前端接收并执行 actions
- **Then**: 地图正确显示标记、路线、区域等，与 Mock 模式行为一致
- **Verification**: `human-judgment`

## Open Questions
- [ ] 后端 AI 智能体是否需要专门调整以返回 ChatMapResponse 格式？
- [ ] 是否需要保留 Mock 模式作为长期功能？
