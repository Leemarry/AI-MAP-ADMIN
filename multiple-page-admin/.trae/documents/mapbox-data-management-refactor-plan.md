# Mapbox 数据管理页面重构计划

## 任务目标
1. 整理 mapbox 页面的文件夹结构，参考 admin/views 风格
2. 使用公共 ListFilter 组件重构数据管理页面
3. 布局参考 UsersView.vue 和 ArticlesView.vue

## 实施步骤

### 1. 创建合理的文件夹结构
创建以下目录：
- `pages/mapbox/views/data-annotation/` - 数据标注
- `pages/mapbox/views/data-management/` - 数据管理

### 2. 移动并重写文件
| 原路径 | 目标路径 |
|--------|----------|
| `views/data/DataAnnotationView.vue` | `views/data-annotation/DataAnnotationView.vue` |
| `views/data/DataManagementView.vue` | `views/data-management/DataManagementView.vue` |

### 3. 重写 DataManagementView.vue
- 使用 `@admin/components/ListFilter.vue` 公共组件
- 布局参考 UsersView.vue：
  - 顶部：ListFilter 筛选器
  - 中部：el-card 包含表格和操作按钮
  - 底部：分页组件
- 筛选配置：按名称搜索、按类型筛选（点/线/面）

### 4. 更新路由配置
更新 `router/index.js` 中的引用路径

### 5. 更新菜单路径
更新 `App.vue` 中的菜单 index 路径：
- `/data-annotation` → `/data-annotation`
- `/data-list` → `/data-management`

## 涉及文件
- `pages/mapbox/views/data-annotation/DataAnnotationView.vue` (移动)
- `pages/mapbox/views/data-management/DataManagementView.vue` (重写)
- `pages/mapbox/router/index.js` (更新引用)
- `pages/mapbox/App.vue` (更新菜单路径)
- `pages/mapbox/views/data/` (删除空目录)
