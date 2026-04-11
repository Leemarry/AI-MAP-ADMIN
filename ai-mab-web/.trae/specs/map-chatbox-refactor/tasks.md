# AI Map ChatBox 重构 - 实现计划

## [ ] 任务 1: 创建类型定义文件 types.js
- **Priority**: P0
- **Depends On**: None
- **Description**: 
  - 创建 `src/data/types.js` 文件
  - 定义所有数据结构的 JSDoc 类型
  - 包含 MapAction、ActionType、各类型 data 结构
  - 包含 ChatMessage、PopupConfig、LabelConfig 等
- **Acceptance Criteria Addressed**: [AC-1, AC-4]
- **Test Requirements**:
  - `programmatic` TR-1.1: 所有类型定义正确
  - `programmatic` TR-1.2: JSDoc 注释完整
- **Notes**: 使用 JSDoc 而非 TypeScript，保持项目现有技术栈

---

## [ ] 任务 2: 重构 mapActionHandler.js 支持新标准
- **Priority**: P0
- **Depends On**: [任务 1]
- **Description**: 
  - 更新 `mapActionHandler.js` 支持 popup 和 label 字段
  - 完善 MARKER 三种模式：dom、icon、image
  - 完善 POLYLINE 字段：opacity、dashArray
  - 完善 POLYGON 字段：strokeOpacity
  - 完善 HEATMAP 字段：minIntensity、maxIntensity、colorScale
  - 完善 FLY_TO 字段：pitch、bearing
  - 添加默认值处理，避免报错
  - 添加 popup 组件渲染逻辑
  - 添加 label 组件渲染逻辑
- **Acceptance Criteria Addressed**: [AC-2, AC-3, AC-4]
- **Test Requirements**:
  - `programmatic` TR-2.1: 所有 action 类型都有处理器
  - `programmatic` TR-2.2: 缺少字段时使用默认值不报错
  - `programmatic` TR-2.3: MARKER 三种模式都能正确渲染
  - `human-judgement` TR-2.4: 代码结构清晰，易扩展
- **Notes**: 保持现有 activeLayers 和 activeMarkers 管理逻辑

---

## [ ] 任务 3: 重构 mockData.js 为标准格式
- **Priority**: P0
- **Depends On**: [任务 1]
- **Description**: 
  - 更新 RULE_DEFINITIONS 中的所有 mapActions
  - 添加 popup 字段到 MARKER 操作
  - 将 MARKER 的 title/description/imageUrl 移到 popup
  - 添加 label 字段（可选）
  - 完善各类型 data 的字段
  - 保持现有规则不变，只改数据结构
- **Acceptance Criteria Addressed**: [AC-1, AC-12]
- **Test Requirements**:
  - `programmatic` TR-3.1: 所有规则数据符合新格式
  - `programmatic` TR-3.2: popup 字段正确配置
  - `programmatic` TR-3.3: 现有功能测试通过
- **Notes**: 参考两份设计文档的黄鹤楼示例

---

## [ ] 任务 4: 更新 MapPanel.vue 支持新格式
- **Priority**: P0
- **Depends On**: [任务 2, 任务 3]
- **Description**: 
  - 保持现有 isMapLoaded 和 pendingActions 逻辑
  - 保持 executeActions 逻辑
  - 确保与新的 mapActionHandler 兼容
  - 添加 Popup 组件引用（可选）
- **Acceptance Criteria Addressed**: [AC-1]
- **Test Requirements**:
  - `programmatic` TR-4.1: 地图初始化正常
  - `programmatic` TR-4.2: executeActions 正常工作
  - `programmatic` TR-4.3: 待处理操作队列正常工作
- **Notes**: 最小改动，保持现有功能

---

## [ ] 任务 5: 更新 ChatPanel.vue 支持新格式
- **Priority**: P0
- **Depends On**: [任务 3]
- **Description**: 
  - 更新 addMessage 函数的数据结构
  - 确保 ChatMessage 包含完整字段
  - 保持现有聊天逻辑不变
- **Acceptance Criteria Addressed**: [AC-1]
- **Test Requirements**:
  - `programmatic` TR-5.1: 消息发送正常
  - `programmatic` TR-5.2: 消息显示正常
  - `programmatic` TR-5.3: mapActions 正确传递
- **Notes**: 最小改动，保持现有功能

---

## [ ] 任务 6: 创建 AI 大模型输出格式规范文档
- **Priority**: P1
- **Depends On**: [任务 1]
- **Description**: 
  - 创建 `src/data/ai-prompt-spec.md` 文件
  - 定义 AI 大模型必须严格输出的 JSON 格式
  - 包含 reply 和 actions 字段
  - 包含各 action 类型的示例
  - 包含规则说明
- **Acceptance Criteria Addressed**: [AC-5]
- **Test Requirements**:
  - `human-judgement` TR-6.1: 格式规范清晰完整
  - `human-judgement` TR-6.2: 示例代码正确
  - `human-judgement` TR-6.3: 规则说明明确
- **Notes**: 参考两份设计文档的 Prompt 格式

---

## [ ] 任务 7: 创建 API 接口适配器层
- **Priority**: P1
- **Depends On**: [任务 1, 任务 6]
- **Description**: 
  - 创建 `src/api/chatApi.js` 文件
  - 定义 sendMessage 函数接口
  - Mock 版本使用 ruleMatcher
  - 真实版本调用后端 API
  - 统一返回格式：{ reply, actions }
- **Acceptance Criteria Addressed**: [AC-6]
- **Test Requirements**:
  - `programmatic` TR-7.1: 接口定义清晰
  - `programmatic` TR-7.2: Mock 版本正常工作
  - `human-judgement` TR-7.3: 易于切换到真实 API
- **Notes**: 为后期对接后端做准备

---

## [ ] 任务 8: 功能测试与验证
- **Priority**: P0
- **Depends On**: [任务 2, 任务 3, 任务 4, 任务 5]
- **Description**: 
  - 测试黄鹤楼标记点（带 popup）
  - 测试武汉定位（FLY_TO）
  - 测试北京面积（POLYGON）
  - 测试北京到武汉路线（POLYLINE）
  - 测试热力图（HEATMAP）
  - 测试重置地图（RESET_MAP）
  - 测试所有默认值情况
- **Acceptance Criteria Addressed**: [AC-1, AC-3, AC-4]
- **Test Requirements**:
  - `programmatic` TR-8.1: 所有现有功能正常工作
  - `programmatic` TR-8.2: popup 正确显示
  - `programmatic` TR-8.3: 缺少字段时不报错
  - `human-judgement` TR-8.4: 用户体验流畅
- **Notes**: 确保重构不破坏现有功能

---

## [ ] 任务 9: 代码清理与优化
- **Priority**: P2
- **Depends On**: [任务 8]
- **Description**: 
  - 清理未使用的代码
  - 添加必要的注释
  - 优化代码结构
  - 确保代码风格一致
- **Acceptance Criteria Addressed**: [NFR-1]
- **Test Requirements**:
  - `human-judgement` TR-9.1: 代码结构清晰
  - `human-judgement` TR-9.2: 注释完整
  - `human-judgement` TR-9.3: 代码风格一致
- **Notes**: 最后一步，确保代码质量
