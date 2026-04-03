# 筛选功能组件开发计划

## [x] 任务 1：创建可复用的筛选组件 ListFilter.vue
- **Priority**: P0
- **Depends On**: None
- **Description**: 
  - 创建一个通用的筛选组件，支持多种筛选类型（输入框、下拉选择、日期选择等）
  - 组件接受筛选配置和当前筛选值作为 props
  - 提供查询和重置功能
  - 风格符合项目统一规范
- **Success Criteria**:
  - 组件可以在多个页面中复用
  - 筛选功能正常工作
  - 样式符合项目设计规范
- **Test Requirements**:
  - `programmatic` TR-1.1: 组件可以正常渲染并接受配置
  - `programmatic` TR-1.2: 查询和重置按钮可以正常触发事件
  - `human-judgement` TR-1.3: 样式简洁美观，符合苹果简约风格
- **Notes**: 组件位置：`pages/admin/components/ListFilter.vue`

## [ ] 任务 2：为 UsersView.vue 添加筛选功能
- **Priority**: P0
- **Depends On**: Task 1
- **Description**: 
  - 在用户管理页面添加筛选功能
  - 支持按姓名、邮箱、角色、状态筛选
  - 应用 ListFilter 组件
- **Success Criteria**:
  - 用户管理页面有完整的筛选功能
  - 筛选后数据正常更新
  - 重置功能正常工作
- **Test Requirements**:
  - `programmatic` TR-2.1: 筛选组件正常显示
  - `programmatic` TR-2.2: 筛选条件可以正常输入/选择
  - `programmatic` TR-2.3: 查询按钮点击后数据更新
  - `human-judgement` TR-2.4: 整体布局美观协调

## [x] 任务 3：为 ArticlesView.vue 添加筛选功能
- **Priority**: P0
- **Depends On**: Task 1
- **Description**: 
  - 在文章管理页面添加筛选功能
  - 支持按标题、作者、分类、状态筛选
  - 应用 ListFilter 组件
- **Success Criteria**:
  - 文章管理页面有完整的筛选功能
  - 筛选后数据正常更新
  - 重置功能正常工作
- **Test Requirements**:
  - `programmatic` TR-3.1: 筛选组件正常显示
  - `programmatic` TR-3.2: 筛选条件可以正常输入/选择
  - `programmatic` TR-3.3: 查询按钮点击后数据更新
  - `human-judgement` TR-3.4: 整体布局美观协调

## [ ] 任务 4：为 CategoriesView.vue 添加筛选功能（可选）
- **Priority**: P2
- **Depends On**: Task 1
- **Description**: 
  - 在分类管理页面添加筛选功能（如需要）
  - 支持按分类名称、状态筛选
- **Success Criteria**:
  - 筛选功能完整可用
- **Test Requirements**:
  - `programmatic` TR-4.1: 筛选功能正常工作

## 设计规范参考

### 颜色系统
- 主色调：#1890ff（蓝色）
- 背景色：#fff（白色）、#f0f2f5（浅灰）
- 文字色：#1d1d1f（深色）、#555（灰色）

### 间距规范
- 8px、16px、24px、32px、48px

### 圆角规范
- 卡片：18px（可选，参考首页）
- 按钮：980px（可选，参考首页）
- 后台管理：Element Plus 默认圆角

### 组件风格
- 使用 Element Plus 组件
- 保持后台管理页面的标准风格
