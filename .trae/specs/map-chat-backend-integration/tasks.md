# 地图对话系统前后端对接 - The Implementation Plan

## [x] Task 1: 配置 Vite 代理
- **Priority**: P0
- **Depends On**: None
- **Description**: 
  - 修改 `vite.config.js`，配置代理将 `/api` 请求转发到 `http://localhost:7799/ai`
  - 确保代理正确处理 context-path
- **Acceptance Criteria Addressed**: [AC-1]
- **Test Requirements**:
  - `programmatic` TR-1.1: 检查 vite.config.js 包含正确的 proxy 配置
  - `human-judgement` TR-1.2: 验证代理配置不会影响其他功能
- **Notes**: 前端请求路径是 `/api/chat`，需要映射到后端 `/ai/map/chat`

## [x] Task 2: 修改前端 apiAdapter.js 支持真实 API
- **Priority**: P0
- **Depends On**: [Task 1]
- **Description**: 
  - 修改 `realChatApi` 函数，适配后端 Result 包装格式
  - 确保从 `result.data` 中提取 reply 和 actions
  - 更新请求/响应的字段名匹配（message -> query）
- **Acceptance Criteria Addressed**: [AC-2, AC-3]
- **Test Requirements**:
  - `programmatic` TR-2.1: 验证 realChatApi 正确解析 Result 格式
  - `human-judgement` TR-2.2: 检查 Mock 模式仍正常工作
- **Notes**: 当前前端发送 { message }, 后端模型是 ChatMapRequest { query }，需要统一

## [x] Task 3: 后端新增 /map/chat 接口
- **Priority**: P0
- **Depends On**: None
- **Description**: 
  - 在 `MapController.java` 中新增 POST `/chat` 接口
  - 接口路径为 `/map/chat` (全路径: `/ai/map/chat`)
  - 使用 Result&lt;ChatMapResponse&gt; 包装返回
  - 暂时先用 Mock 数据返回（模拟 AI 响应）
- **Acceptance Criteria Addressed**: [AC-4]
- **Test Requirements**:
  - `programmatic` TR-3.1: 验证接口能接收 POST 请求并返回 Result&lt;ChatMapResponse&gt;
  - `programmatic` TR-3.2: 验证响应包含 code=200, message="操作成功"
- **Notes**: 先实现基本接口，后续再对接真实 AI 智能体

## [x] Task 4: 验证数据格式兼容性
- **Priority**: P1
- **Depends On**: [Task 2, Task 3]
- **Description**: 
  - 测试完整流程：前端发送查询 -&gt; 后端返回响应 -&gt; 前端执行地图动作
  - 验证 FLY_TO, MARKER, POLYLINE, POLYGON, HEATMAP 等动作类型
  - 验证弹窗和标签配置正确传递
- **Acceptance Criteria Addressed**: [AC-5]
- **Test Requirements**:
  - `human-judgement` TR-4.1: 验证地图能正确显示各种元素
  - `human-judgement` TR-4.2: 验证弹窗和标签显示正常
- **Notes**: 使用 Mock 数据测试各种场景
