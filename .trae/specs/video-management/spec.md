# 视频管理页面 Spec

## Why
需要创建一个视频管理模块，用于管理 MinIO 存储的视频文件，支持视频的模糊搜索、时间范围筛选、批量操作（删除/下载）和视频播放功能。

## What Changes
- 创建 `media` 文件夹，包含视频管理和图片管理两个子模块
- 创建视频管理页面 `VideoManageView.vue`，实现完整的视频管理功能
- 创建视频管理 API 模块 `video.js`
- 在路由中注册视频管理页面
- 数据库表设计：`video_management`

## Impact
- 新增页面：视频管理
- 新增 API：视频管理相关接口
- 路由变更：新增 `/media/video` 路由
- 数据库：需要创建 `video_management` 表

## ADDED Requirements

### Requirement: 顶部筛选区
系统 SHALL 提供视频筛选功能，包括：
- 文件名模糊搜索输入框
- 上传时间范围选择器
- "搜索" 按钮
- "重置" 按钮

#### Scenario: 搜索视频
- **WHEN** 用户输入文件名关键字并选择时间范围后点击"搜索"
- **THEN** 系统返回符合条件的视频列表

#### Scenario: 重置筛选
- **WHEN** 用户点击"重置"按钮
- **THEN** 所有筛选条件清空，列表恢复初始状态

### Requirement: 列表工具栏
系统 SHALL 提供批量操作功能：
- 左侧："全选"复选框
- 右侧："批量删除"和"批量下载"按钮
- 批量操作按钮默认禁用，勾选任意项后激活

#### Scenario: 全选操作
- **WHEN** 用户勾选"全选"复选框
- **THEN** 所有视频卡片被选中，批量操作按钮激活

#### Scenario: 单选操作
- **WHEN** 用户勾选任意视频卡片的复选框
- **THEN** 批量操作按钮立即激活

### Requirement: 视频卡片展示
系统 SHALL 以网格布局展示视频卡片，每个卡片包含：
- 右上角独立复选框
- 视频封面图（未播放时）
- 点击封面图后切换为视频播放窗口

#### Scenario: 播放视频
- **WHEN** 用户点击视频封面图
- **THEN** 卡片内直接切换为视频播放窗口

#### Scenario: 单卡片选中
- **WHEN** 用户勾选单个视频卡片的复选框
- **THEN** 卡片底部显示"下载"和"删除"图标按钮

### Requirement: 分页控件
系统 SHALL 提供分页功能：
- 当前页码显示
- 总页数显示
- "上一页""下一页"按钮
- 每页显示条数下拉选择器

### Requirement: 数据模型
视频管理表 `video_management` 字段：
| 字段 | 类型 | 说明 |
|------|------|------|
| id | bigint | 主键，自增 |
| video_id | varchar | MinIO 视频文件唯一 ID |
| video_url | varchar | 视频播放 URL |
| cover_id | varchar | MinIO 封面图文件 ID |
| cover_url | varchar | 封面图 URL |
| file_name | varchar | 视频文件名（用于模糊搜索） |
| upload_time | datetime | 上传时间（用于时间范围筛选） |
| file_size | bigint | 文件大小（字节） |
| duration | int | 视频时长（秒） |
| is_deleted | tinyint | 逻辑删除标记（0-未删除，1-已删除） |

## MODIFIED Requirements
无

## REMOVED Requirements
无
