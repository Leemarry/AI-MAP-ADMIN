# 地图对话系统 AI 智能体集成 - Task List

## [/] Task 1: 分析现有代码依赖，创建 MapAgentCheckResult 模型类
- **Priority**: P0
- **Depends On**: None
- **Description**:
  - 检查 `MapAgentConfig.java` 中引用的 `MapAgentCheckResult` 是否存在
  - 创建缺失的 `MapAgentCheckResult` 模型类（isMapRelated, suggestion 字段）
  - 确保与 mapCheckAgent 的 outputType 一致
- **Acceptance Criteria Addressed**: AC-1, AC-2
- **Test Requirements**:
  - `programmatic` TR-1.1: 验证 MapAgentCheckResult 类存在且字段正确
  - `programmatic` TR-1.2: 验证 MapController 能成功注入 mapChatWorkflow
- **Notes**: 之前创建的 MapAgentCheckResult 可能被删除了，需要重建

## [x] Task 2: 修改 MapController.chat() 调用智能体
- **Priority**: P0
- **Depends On**: [Task 1]
- **Description**:
  - 注入 `SequentialAgent mapChatWorkflow`
  - 修改 `chat()` 方法，调用 workflow
  - 将 workflow 返回的 MapAgentCheckResult 和 ChatMapResponse 组合返回
  - 保持 Result<T> 包装格式
- **Acceptance Criteria Addressed**: AC-1, AC-2, AC-3
- **Test Requirements**:
  - `programmatic` TR-2.1: 验证 POST /ai/map/chat 返回真实 AI 响应
  - `programmatic` TR-2.2: 验证非地图查询返回友好提示
  - `human-judgment` TR-2.3: 验证返回格式与 ChatMapResponse 一致
- **Notes**: 需要处理好智能体返回的数据转换

## [ ] Task 3: 优化 mapCheckAgent prompt（可选）
- **Priority**: P1
- **Depends On**: None
- **Description**:
  - 优化 mapCheckAgent 的 instruction
  - 确保非地图相关查询能给出友好建议
  - 地图相关查询正确标记
- **Acceptance Criteria Addressed**: AC-2
- **Test Requirements**:
  - `human-judgment` TR-3.1: 测试非地图查询返回建议内容
- **Notes**: 如果 Task 2 验证通过，可能不需要修改

## [ ] Task 4: 验证完整流程
- **Priority**: P0
- **Depends On**: [Task 2]
- **Description**:
  - 测试地点查询（黄鹤楼、武汉）
  - 测试路线查询（北京到武汉）
  - 测试区域查询（北京面积）
  - 测试非地图查询处理
- **Acceptance Criteria Addressed**: AC-1, AC-2, AC-3, AC-4
- **Test Requirements**:
  - `programmatic` TR-4.1: 验证各种查询返回正确响应
  - `human-judgment` TR-4.2: 地图正确显示对应元素

## Task Dependencies
```
Task 1 ──▶ Task 2 ──▶ Task 4
                  │
                  ▼
              Task 3 (可选)
```
