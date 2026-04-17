# Tasks

- [x] Task 1: 创建媒体文件夹结构
  - [x] SubTask 1.1: 创建 `views/media/video` 文件夹
  - [x] SubTask 1.2: 创建 `views/media/image` 文件夹（预留）
  - [x] SubTask 1.3: 创建 `api/video.js` API 模块

- [x] Task 2: 创建视频管理 API 模块
  - [x] SubTask 2.1: 定义 videoApi 对象，包含 getPage、delete、batchDelete、batchDownload 方法

- [x] Task 3: 创建视频管理页面 VideoManageView.vue
  - [x] SubTask 3.1: 实现顶部筛选区（文件名搜索、上传时间范围、搜索/重置按钮）
  - [x] SubTask 3.2: 实现列表工具栏（全选复选框、批量删除/下载按钮）
  - [x] SubTask 3.3: 实现视频卡片网格布局
  - [x] SubTask 3.4: 实现视频卡片功能（封面图/播放切换、复选框、下载/删除按钮）
  - [x] SubTask 3.5: 实现分页控件

- [x] Task 4: 配置路由
  - [x] SubTask 4.1: 在 router/index.js 中添加视频管理路由

- [x] Task 5: 验证实现
  - [x] SubTask 5.1: 检查页面布局和功能是否符合规格
  - [x] SubTask 5.2: 检查批量操作按钮状态逻辑
  - [x] SubTask 5.3: 检查视频播放切换功能

# Task Dependencies
- Task 3 依赖 Task 1 和 Task 2
- Task 4 依赖 Task 3
- Task 5 在 Task 4 完成后执行
