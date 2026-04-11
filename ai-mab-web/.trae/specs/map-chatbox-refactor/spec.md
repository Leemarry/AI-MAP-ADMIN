# AI Map ChatBox 重构 - 产品需求文档

## Overview
- **Summary**: 重构 ai-map-chatbox 项目，建立统一的标准数据结构，实现动作处理器模式，确保前端先开发好功能，后期能快速对接后端 AI 大模型，只需换接口地址，业务代码 0 改动。
- **Purpose**: 解决当前数据格式不统一、前后端耦合、难以扩展的问题，建立一套前端与 AI 大模型共用的标准协议。
- **Target Users**: 前端开发者、AI 大模型训练人员、后端开发者

## Goals
- ✅ 建立统一的 MapAction 数据结构规范
- ✅ 实现动作处理器模式，易扩展新地图能力
- ✅ 完善点/线/面/弹窗/标签/热力图等所有地图元素的字段
- ✅ 定义 AI 大模型输出格式规范
- ✅ 前端先用 Mock 数据开发，后期快速对接后端

## Non-Goals (Out of Scope)
- ❌ 不实现真实后端 API（仅定义接口规范）
- ❌ 不实现用户认证系统
- ❌ 不实现数据持久化（数据库）
- ❌ 不重新设计 UI 风格（保持现有风格）

## Background & Context
当前项目存在以下问题：
1. 数据格式零散、不统一，点/线/面/弹窗/标签缺少通用配置
2. 后期对接 AI 大模型如果格式乱，前端需要重构
3. 地图操作逻辑硬编码，难以扩展新功能
4. 缺少默认值处理，容易报错

结合两份设计文档：
- `前端地图对话系统：可扩展数据结构设计 + 对接AI方案.md`
- `refactoring_design.md`

## Functional Requirements
- **FR-1**: 统一 MapAction 数据结构，包含 id、type、data、popup、label、metadata 字段
- **FR-2**: 动作处理器注册制，扩展新地图能力只需加一个处理器
- **FR-3**: MARKER 支持三种模式：dom、icon、image
- **FR-4**: POLYLINE 支持颜色、宽度、透明度、虚线样式、标签
- **FR-5**: POLYGON 支持填充色、边框色、透明度、标签
- **FR-6**: POPUP 支持标题、描述、图片、按钮操作
- **FR-7**: LABEL 支持文本、颜色、字号、字重、背景色
- **FR-8**: HEATMAP 支持半径、强度、色阶
- **FR-9**: FLY_TO 支持中心点、缩放、倾斜角、旋转角
- **FR-10**: 所有数据属性有默认值，避免报错
- **FR-11**: 定义 AI 大模型输出格式规范
- **FR-12**: 重构 mockData.js 为标准数据格式

## Non-Functional Requirements
- **NFR-1**: 代码结构清晰，易维护、易扩展
- **NFR-2**: 性能优化，地图动画流畅
- **NFR-3**: 错误处理完善，不崩溃
- **NFR-4**: 类型安全（使用 TypeScript 或 JSDoc）

## Constraints
- **Technical**: Vue 3 + Vite + Mapbox GL JS
- **Business**: 前端先用 Mock 开发，后期快速对接后端
- **Dependencies**: mapbox-gl、vue、vue-router

## Assumptions
- AI 大模型能按照定义的格式输出 JSON
- 后端 API 返回的数据结构与 Mock 数据一致
- Mapbox GL JS 版本保持稳定

## Acceptance Criteria

### AC-1: 统一 MapAction 数据结构
- **Given**: 前端需要处理地图操作
- **When**: 接收到 MapAction 对象
- **Then**: 必须包含 id、type、data、metadata 字段，popup 和 label 可选
- **Verification**: `programmatic`
- **Notes**: 参考两份设计文档的结构

### AC-2: 动作处理器注册制
- **Given**: 需要添加新的地图操作类型
- **When**: 新增 actionHandlers 注册项
- **Then**: 无需修改 executeMapActions 主逻辑
- **Verification**: `human-judgment`

### AC-3: MARKER 三种模式支持
- **Given**: MARKER 操作数据
- **When**: markerType 为 dom/icon/image
- **Then**: 正确渲染对应类型的标记点
- **Verification**: `programmatic`

### AC-4: 所有属性有默认值
- **Given**: 地图操作数据缺少某些字段
- **When**: 执行地图操作
- **Then**: 使用默认值，不报错
- **Verification**: `programmatic`

### AC-5: AI 大模型输出格式规范
- **Given**: AI 大模型返回响应
- **When**: 解析响应
- **Then**: 符合定义的 JSON 格式，包含 reply 和 actions
- **Verification**: `programmatic`

### AC-6: 后期快速对接后端
- **Given**: 前端功能已开发完成
- **When**: 切换到真实后端 API
- **Then**: 只需修改接口地址，业务代码 0 改动
- **Verification**: `human-judgment`

## Open Questions
- [ ] 是否需要 TypeScript 类型定义？
- [ ] 是否需要新增更多地图操作类型？
- [ ] AI 大模型输出是否需要 requestId 字段？
