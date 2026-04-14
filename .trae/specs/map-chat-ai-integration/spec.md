# 地图对话系统 AI 智能体集成 - Product Requirement Document

## Overview
- **Summary**: 将 Mock 数据替换为真实的 AI 大模型驱动，实现智能的地图对话交互
- **Purpose**: 通过 Spring AI Alibaba 多智能体架构，实现自然语言理解、地图数据查询、标准化响应生成
- **Target Users**: 地图对话系统终端用户

## Goals
- 地图对话接口 `/ai/map/chat` 真正调用 AI 大模型
- 使用多智能体架构处理不同类型的用户输入
- 支持 MCP 高德工具调用（地理编码、POI搜索、路径规划等）
- 正确返回 `ChatMapResponse` 格式数据
- 智能判断用户意图，非地图相关查询给出友好引导

## Non-Goals (Out of Scope)
- 不修改前端代码
- 不修改现有地图渲染逻辑
- 不添加新的地图动作类型

## Background & Context

### 现有架构
- **前端**: Vue3 + Mapbox GL，发送 `{ query: string }` 到 `/ai/map/chat`
- **后端**: Spring AI Alibaba + 火山引擎模型
- **模型类**: `ChatMapResponse`, `MapAction`, `ActionTypeEnum` 等已定义
- **现有智能体**:
  - `GaodeMcpAgent` - MCP工具智能体（天气、地理编码、路径规划等）
  - `mapCheckAgent` - 地图信息校验（判断是否地图相关）
  - `mapResponseAgent` - 响应生成（输出 ChatMapResponse）
  - `mapChatWorkflow` - 串行工作流

### 问题
- `MapController.chat()` 方法目前返回 Mock 数据，未调用智能体

### Spring AI Alibaba 多智能体模式
参考: https://java2ai.com/docs/frameworks/agent-framework/advanced/multi-agent

1. **Tool Calling 模式**: Supervisor Agent 将其他 Agent 作为工具调用
2. **Handoffs 模式**: Agent 决定将控制权转移给另一个 Agent

## Functional Requirements

### FR-1: 集成 mapChatWorkflow 到 MapController
- `MapController.chat()` 调用 `mapChatWorkflow` 执行
- 传递用户 query 作为 workflow 输入
- 返回 `ChatMapResponse` 格式

### FR-2: 优化 mapCheckAgent 校验逻辑
- 判断用户输入是否与地图相关
- 非地图相关：返回 `isMapRelated=false` + 友好建议
- 地图相关：返回 `isMapRelated=true`

### FR-3: 优化 mapResponseAgent 生成逻辑
- 根据用户输入生成标准 `ChatMapResponse`
- 需要获取真实数据时，调用 MCP 工具
- reply 字段：友好的自然语言回复
- actions 字段：地图操作指令列表

### FR-4: 支持 MCP 工具调用
- 地理编码：将地址转换为坐标
- POI搜索：搜索地点信息
- 路径规划：计算两点间路线
- 距离计算：计算两点间距离

## Multi-Agent 架构设计

### 方案：Handoffs 模式 + Tool Calling

```
用户输入
    │
    ▼
┌─────────────────────┐
│   mapChatWorkflow   │ (SequentialAgent)
└─────────────────────┘
    │
    ├──────────────────┐
    ▼                  ▼
┌──────────┐     ┌──────────────┐
│mapCheck  │────▶│mapResponse   │
│  Agent   │     │   Agent      │
└──────────┘     └──────────────┘
                       │
                       ▼
              ┌────────────────┐
              │ GaodeMcpAgent │
              │   (MCP Tools) │
              └────────────────┘
```

### 智能体职责

| 智能体 | 职责 | 输出 |
|--------|------|------|
| mapCheckAgent | 判断是否地图相关 | MapAgentCheckResult |
| mapResponseAgent | 生成响应/调用工具 | ChatMapResponse |
| GaodeMcpAgent | 提供地理工具能力 | 工具调用结果 |

## 数据流

```
1. 用户: "黄鹤楼在哪里"
2. mapCheckAgent 判断: isMapRelated=true
3. mapResponseAgent:
   - 调用 GaodeMcpAgent 获取坐标
   - 生成 ChatMapResponse:
     {
       reply: "已定位到黄鹤楼",
       actions: [
         { type: FLY_TO, data: { center: [114.305393, 30.593099], zoom: 15 } },
         { type: MARKER, data: { coordinates: [...], popup: {...} } }
       ]
     }
```

## Acceptance Criteria

### AC-1: 接口调用真实 AI
- **Given**: 用户发送 "黄鹤楼在哪里"
- **When**: POST `/ai/map/chat` 被调用
- **Then**: 返回真实的 AI 生成响应，包含黄鹤楼位置信息
- **Verification**: `programmatic` - 响应包含实际坐标数据

### AC-2: 非地图查询友好处理
- **Given**: 用户发送 "今天吃什么"
- **When**: POST `/ai/map/chat` 被调用
- **Then**: 返回友好的引导消息，提示可查询的内容
- **Verification**: `programmatic` - 回复中包含建议内容

### AC-3: 路线规划功能
- **Given**: 用户发送 "从北京到武汉怎么走"
- **When**: POST `/ai/map/chat` 被调用
- **Then**: 返回路线规划结果，包含途经点坐标
- **Verification**: `programmatic` - actions 包含 POLYLINE 类型

### AC-4: 响应格式正确
- **Given**: 任意有效地图查询
- **When**: AI 生成响应
- **Then**: 返回标准 `ChatMapResponse` 格式
- **Verification**: `programmatic` - JSON 结构正确

## Technical Constraints

- 使用 `@Qualifier` 注入智能体
- 使用 `RedisSaver` 保持对话记忆
- 返回类型必须匹配 `outputType`
- 使用 `outputKey` 在智能体间传递数据
