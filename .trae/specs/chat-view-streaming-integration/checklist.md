# ChatView 流式聊天集成 - Verification Checklist

- [x] 已创建聊天 API 文件 pages/index/api/chat.js
- [x] API 文件正确封装了流式聊天请求
- [x] ChatView 组件中已添加 threadId 状态管理
- [x] 首次发送消息时能正确生成 threadId
- [x] 后续消息能复用同一个 threadId
- [x] 发送消息时正确调用 /ai/chat/stream 接口
- [x] 请求参数包含 message 和 threadId
- [x] 能正确处理流式响应
- [x] AI 回复能逐字/逐块显示
- [x] 聊天区域能自动滚动到底部
- [x] 整体功能测试通过
