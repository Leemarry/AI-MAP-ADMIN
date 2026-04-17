# 航线管理模块 - The Implementation Plan (Decomposed and Prioritized Task List)

## [x] Task 1: 更新 App.vue 添加航线管理二级菜单
- **Priority**: P0
- **Depends On**: None
- **Description**: 
  - 在 mapbox/App.vue 中添加「航线管理」el-sub-menu
  - 子菜单：「GeoJSON 航线」(/geojson-route)、「KMZ 航线」(/kmz-route)
- **Acceptance Criteria Addressed**: AC-1, AC-7
- **Test Requirements**:
  - `human-judgement` TR-1.1: 菜单正确显示在侧边栏，包含两个子菜单
  - `programmatic` TR-1.2: 点击菜单后路由正确跳转
- **Notes**: 参考数据管理菜单结构

## [x] Task 2: 创建文件夹结构和基础视图组件
- **Priority**: P0
- **Depends On**: Task 1
- **Description**:
  - 创建 views/route-management/ 目录
  - 创建 views/route-management/geojson/GeojsonRouteView.vue
  - 创建 views/route-management/kmz/KmzRouteView.vue
- **Acceptance Criteria Addressed**: AC-2
- **Test Requirements**:
  - `human-judgement` TR-2.1: 文件夹结构符合项目规范
  - `human-judgement` TR-2.2: 两个基础视图组件创建完成
- **Notes**: 使用 PascalCase 命名组件

## [x] Task 3: 创建可复用的 FileListPanel 组件
- **Priority**: P0
- **Depends On**: Task 2
- **Description**:
  - 创建 components/FileListPanel.vue
  - 包含搜索框（320px 宽度，带搜索图标）
  - 文件列表（卡片高 90px）
  - 分页控件
  - 支持已上传和待上传两种模式
- **Acceptance Criteria Addressed**: AC-2, AC-3
- **Test Requirements**:
  - `human-judgement` TR-3.1: 搜索框样式正确，宽度 320px
  - `human-judgement` TR-3.2: 文件卡片高度 90px，显示内容正确
  - `human-judgement` TR-3.3: 分页控件正常显示
- **Notes**: 已上传文件显示：文件名、文件大小、创建时间、下载/预览/删除图标；待上传文件显示：文件名、文件大小、预览/清除预览/移除图标

## [x] Task 4: 实现 GeojsonRouteView.vue 完整布局
- **Priority**: P0
- **Depends On**: Task 3
- **Description**:
  - 左侧 320px：FileListPanel（已上传） + 上传按钮区 + FileListPanel（待上传）
  - 上传按钮：「上传文件」（多选，仅 GeoJSON，≤10MB）、「确定上传」、「清空」
  - 右侧：地图区域（Mapbox）
- **Acceptance Criteria Addressed**: AC-2, AC-3, AC-6
- **Test Requirements**:
  - `human-judgement` TR-4.1: 左右分栏布局正确
  - `human-judgement` TR-4.2: 上传按钮区三个按钮显示正确
  - `human-judgement` TR-4.3: 文件选择限制 GeoJSON 格式，单个 ≤10MB
- **Notes**: 左侧总宽度固定 320px

## [x] Task 5: 集成 Mapbox 地图到 GeojsonRouteView
- **Priority**: P0
- **Depends On**: Task 4
- **Description**:
  - 右侧集成 Mapbox 地图
  - 默认显示基础地图
  - 点击预览时加载 GeoJSON 到图层
  - 点击清除预览时隐藏对应图层
  - 使用 ai-mab-web 的 MAP_CONFIG
- **Acceptance Criteria Addressed**: AC-4, AC-5
- **Test Requirements**:
  - `human-judgement` TR-5.1: 地图正确加载并显示
  - `human-judgement` TR-5.2: 点击预览后 GeoJSON 正确渲染
  - `human-judgement` TR-5.3: 点击清除预览后图层正确隐藏
- **Notes**: 地图区域占剩余宽度和 100% 高度

## [x] Task 6: 创建 KmzRouteView.vue（与 GeoJSON 相同 UI）
- **Priority**: P1
- **Depends On**: Task 5
- **Description**:
  - 复制 GeojsonRouteView 为 KmzRouteView
  - 调整页面标题和上传文件类型限制（KMZ）
  - 地图预览功能暂不实现（仅 UI）
- **Acceptance Criteria Addressed**: AC-2, AC-3
- **Test Requirements**:
  - `human-judgement` TR-6.1: 页面与 GeoJSON 保持相同 UI 结构
  - `human-judgement` TR-6.2: 上传文件类型限制为 KMZ
- **Notes**: KMZ 预览功能后续可扩展

## [x] Task 7: 更新路由配置
- **Priority**: P0
- **Depends On**: Task 2
- **Description**:
  - 在 mapbox/router/index.js 中添加 /geojson-route 和 /kmz-route 路由
- **Acceptance Criteria Addressed**: AC-7
- **Test Requirements**:
  - `programmatic` TR-7.1: 路由配置正确，组件引用正确
  - `programmatic` TR-7.2: 访问路由时页面正常渲染
- **Notes**: 使用相对路径引用组件

## [x] Task 8: 验证并测试完整功能
- **Priority**: P0
- **Depends On**: Task 6, Task 7
- **Description**:
  - 手动验证所有功能点
  - 检查布局、交互、地图渲染
  - 确保符合所有 AC 要求
- **Acceptance Criteria Addressed**: AC-1 至 AC-7
- **Test Requirements**:
  - `human-judgement` TR-8.1: 完整走查所有功能
  - `human-judgement` TR-8.2: 确认所有验证点通过
- **Notes**: 最终验收
