# 航线管理模块 - Product Requirement Document

## Overview
- **Summary**: 开发航线管理模块，包含 GeoJSON 航线和 KMZ 航线两个子页面，提供文件管理、地图预览和上传功能
- **Purpose**: 统一管理航线数据文件，支持文件列表展示、搜索、预览和上传，通过 Mapbox 地图实时预览航线数据
- **Target Users**: 地图数据管理员、航线数据维护人员

## Goals
- 实现航线管理二级菜单，包含 GeoJSON 航线和 KMZ 航线两个子页面
- 左侧 320px 宽度区域：搜索框、文件列表、分页、上传按钮和待上传列表
- 右侧地图区域：基于 Mapbox 展示和预览航线数据
- 支持文件下载、预览、删除等操作
- 支持多文件上传（单个文件 ≤10MB）

## Non-Goals (Out of Scope)
- 不实现航线数据编辑功能
- 不实现 KMZ 文件解析预览（仅实现与 GeoJSON 相同的 UI 结构）
- 不实现文件服务器端存储逻辑（前端模拟）

## Background & Context
- 项目已集成 mapbox-gl@^3.20.0
- 参考 ai-mab-web 的 MAP_CONFIG 配置
- 遵循 multiple-page-admin 项目风格和命名规范
- 使用 Element Plus UI 组件库

## Functional Requirements
- **FR-1**: 实现航线管理二级菜单，包含「GeoJSON 航线」和「KMZ 航线」两个子菜单
- **FR-2**: 左侧 320px 区域包含：
  - 顶部模糊搜索框，支持按文件名查询
  - 已上传文件列表，卡片高 90px，显示文件名、文件大小、创建时间，右侧有下载/预览/删除图标
  - 分页控件，支持页码切换
  - 上传操作区：「上传文件」（支持多选，GeoJSON ≤10MB）、「确定上传」、「清空」
  - 待上传文件列表，布局同已上传列表，显示文件名、文件大小，右侧有预览/清除预览/移除图标
- **FR-3**: 右侧地图区域，占剩余宽度和 100% 高度
- **FR-4**: 地图默认显示基础地图，点击预览时加载 GeoJSON 数据到图层显示，点击清除预览时隐藏对应图层
- **FR-5**: KMZ 航线页面与 GeoJSON 保持相同的 UI 结构和交互

## Non-Functional Requirements
- **NFR-1**: 左侧区域固定宽度 320px
- **NFR-2**: 文件列表卡片高度固定 90px
- **NFR-3**: 单个上传文件大小限制 10MB
- **NFR-4**: 地图使用 Mapbox，配置参考现有项目

## Constraints
- **Technical**: Vue 3 + Vite + Element Plus + Mapbox GL
- **Dependencies**: mapbox-gl@^3.20.0, @element-plus/icons-vue
- **Naming**: 文件夹 kebab-case，组件 PascalCase

## Assumptions
- KMZ 文件预览功能暂不实现，仅实现 UI 框架
- 服务器端上传接口暂不实现，使用前端模拟
- 地图配置使用与 ai-mab-web 相同的 accessToken

## Acceptance Criteria

### AC-1: 二级菜单展示
- **Given**: 用户访问 mapbox 页面
- **When**: 查看左侧菜单栏
- **Then**: 应显示「航线管理」二级菜单，展开后包含「GeoJSON 航线」和「KMZ 航线」两个子菜单
- **Verification**: `human-judgment`

### AC-2: 左侧 320px 布局
- **Given**: 进入「GeoJSON 航线」或「KMZ 航线」页面
- **When**: 查看页面布局
- **Then**: 左侧区域宽度应为 320px，包含搜索框、文件列表、分页、上传区、待上传列表
- **Verification**: `human-judgment`

### AC-3: 文件列表卡片样式
- **Given**: 文件列表有数据
- **When**: 查看已上传或待上传文件列表
- **Then**: 每个文件卡片高度应为 90px，显示文件名、文件大小、创建时间（已上传），右侧有相应操作图标
- **Verification**: `human-judgment`

### AC-4: 地图预览功能
- **Given**: 文件列表中有可预览的 GeoJSON 文件
- **When**: 点击文件的「预览」图标
- **Then**: 右侧地图应加载并显示该 GeoJSON 数据的图层
- **Verification**: `human-judgment`

### AC-5: 清除预览功能
- **Given**: 地图上已显示某文件的预览
- **When**: 点击「清除预览」图标
- **Then**: 对应图层应从地图上隐藏
- **Verification**: `human-judgment`

### AC-6: 文件上传功能
- **Given**: 用户点击「上传文件」按钮
- **When**: 选择多个 GeoJSON 文件，单个不超过 10MB
- **Then**: 文件应添加到待上传列表，文件名和大小正确显示
- **Verification**: `human-judgment`

### AC-7: 路由配置正确
- **Given**: 访问相应路由
- **When**: 点击菜单或直接输入路由
- **Then**: 应正确跳转并渲染对应页面
- **Verification**: `programmatic`

## Open Questions
- [ ] KMZ 文件预览是否需要后续实现解析功能？
- [ ] 服务器端上传接口何时提供？
