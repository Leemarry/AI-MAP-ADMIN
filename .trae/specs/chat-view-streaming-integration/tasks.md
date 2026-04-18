# ChatView 流式聊天集成 - The Implementation Plan (Decomposed and Prioritized Task List)

## [ ] Task 1: 创建聊天 API 文件
- **Priority**: P0
- **Depends On**: None
- **Description**: 
  - 在 pages/index/api/ 目录下创建 chat.js
  - 封装流式聊天请求函数
  - 使用 Fetch API 或 EventSource 处理 SSE 流
- **Acceptance Criteria Addressed**: [AC-1]
- **Test Requirements**:
  - `human-judgement` TR-1.1: 检查 API 文件结构是否符合项目规范
  - `programmatic` TR-1.2: API 函数应正确接受 message 和 threadId 参数
- **Notes**: 参考现有 API 文件的写法

## [ ] Task 2: 集成 threadId 管理到 ChatView
- **Priority**: P0
- **Depends On**: [Task 1]
- **Description**: 
  - 在 ChatView 中添加 threadId ref
  - 首次发送消息时生成 threadId（UUID）
  - 后续消息复用同一个 threadId
- **Acceptance Criteria Addressed**: [AC-2]
- **Test Requirements**:
  - `programmatic` TR-2.1: 检查 threadId 是否在首次发送时生成
  - `programmatic` TR-2.2: 检查后续消息是否使用同一个 threadId
- **Notes**: 使用 crypto.randomUUID() 或类似方法生成 UUID

## [ ] Task 3: 修改 ChatView 调用后端接口
- **Priority**: P0
- **Depends On**: [Task 2]
- **Description**: 
  - 替换 ChatView 中的模拟回复逻辑
  - 调用新创建的聊天 API
  - 传递 message 和 threadId
- **Acceptance Criteria Addressed**: [AC-3]
- **Test Requirements**:
  - `programmatic` TR-3.1: 检查网络请求是否正确发送到 /ai/chat/stream
  - `programmatic` TR-3.2: 检查请求参数是否包含 message 和 threadId
- **Notes**: 保持现有 UI 交互逻辑不变

## [ ] Task 4: 实现流式显示 AI 回复
- **Priority**: P0
- **Depends On**: [Task 3]
- **Description**: 
  - 处理流式响应数据
  - 逐块更新 AI 回复内容
  - 保持打字机效果或直接追加
- **Acceptance Criteria Addressed**: [AC-4]
- **Test Requirements**:
  - `human-judgement` TR-4.1: 检查 AI 回复是否逐字/逐块显示
  - `programmatic` TR-4.2: 检查聊天区域是否自动滚动到底部
- **Notes**: 根据后端流式响应格式调整解析逻辑
