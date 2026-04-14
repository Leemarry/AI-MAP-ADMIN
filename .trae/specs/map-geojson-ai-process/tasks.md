# 地图对话系统 - 文件上传 AI 辅助功能 Task List

## [ ] Task 1: 创建后端 GeoJSON 处理请求/响应模型
- **Priority**: P0
- **Depends On**: None
- **Description**:
  - 创建 `GeoJsonProcessRequest.java`（data, mode 字段）
  - 创建 `GeoJsonProcessResponse.java`（valid, processed, message 字段）
- **Acceptance Criteria Addressed**: 接口数据模型
- **Test Requirements**:
  - `programmatic` TR-1.1: 验证模型类编译通过

## [ ] Task 2: 创建 GeoJSON 校验处理智能体
- **Priority**: P0
- **Depends On**: [Task 1]
- **Description**:
  - 在 `MapAgentConfig.java` 中创建 `geoJsonProcessAgent`
  - 支持 validate_only 和 process 两种模式
  - 输出 GeoJsonProcessResponse 格式
- **Acceptance Criteria Addressed**: 数据校验智能体
- **Test Requirements**:
  - `programmatic` TR-2.1: 验证智能体 Bean 创建成功

## [ ] Task 3: 后端新增 /map/geojson/process 接口
- **Priority**: P0
- **Depends On**: [Task 1, Task 2]
- **Description**:
  - 在 `MapController.java` 新增 `POST /geojson/process` 接口
  - 接收 `GeoJsonProcessRequest`
  - 调用智能体处理返回 `Result<GeoJsonProcessResponse>`
- **Acceptance Criteria Addressed**: 接口功能
- **Test Requirements**:
  - `programmatic` TR-3.1: 验证接口返回正确格式
  - `human-judgment` TR-3.2: 测试不同数据格式处理

## [x] Task 4: 前端增强文件上传交互
- **Priority**: P0
- **Depends On**: [Task 3]
- **Description**:
  - 修改 `ChatPanel.vue` 的 `handleFileUpload` 函数
  - 解析成功时显示预览信息，询问是否上图
  - 解析失败时显示纠正确认
  - 新增 `processGeoJson` 函数调用后端接口
- **Acceptance Criteria Addressed**: 前端交互
- **Test Requirements**:
  - `human-judgment` TR-4.1: 验证有效数据上传流程
  - `human-judgment` TR-4.2: 验证无效数据纠正流程

## Task Dependencies
```
Task 1 ──▶ Task 2 ──┬──▶ Task 3 ──▶ Task 4
                    │         │
                    └─────────┘
```
