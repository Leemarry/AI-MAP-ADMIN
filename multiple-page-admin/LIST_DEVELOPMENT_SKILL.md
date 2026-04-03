# 列表功能开发规范 (List Development Skill)

## 📋 概述

本规范用于确保项目中所有列表页面的风格一致性、代码可维护性和开发效率。通过标准化的组件、模板和规范，实现快速开发。

---

## 🎨 设计规范

### 颜色系统
| 用途 | 颜色值 |
|------|--------|
| 主色调 | #1890ff |
| 成功色 | #52c41a |
| 警告色 | #faad14 |
| 危险色 | #ff4d4f |
| 主文本 | #1d1d1f |
| 次要文本 | #555555 |
| 边框 | #e8e8e8 |
| 背景 | #f0f2f5 |

### 间距规范
- 8px - 微小间距
- 16px - 标准间距
- 24px - 大间距
- 32px - 特大间距

### 圆角规范
- 卡片：18px（可选，首页风格）或 Element Plus 默认
- 按钮：980px（可选，首页风格）或 Element Plus 默认

---

## 📦 列表类型定义

### 类型 1：基础纯列表 (Basic List)
**特点**: 只有数据表格，无筛选，无操作按钮

**适用场景**: 简单数据展示，如日志、历史记录等

**模板文件**: `templates/basic-list.vue`

---

### 类型 2：弹窗式列表 (Modal List)
**特点**: 操作通过弹窗完成，表格内无操作列

**适用场景**: 添加、编辑操作较复杂的列表

**模板文件**: `templates/modal-list.vue`

---

### 类型 3：带筛选和上传按钮的列表 (List with Filter & Upload)
**特点**: 包含筛选组件 + 卡片头部有上传按钮

**适用场景**: 需要批量导入数据的列表，如用户导入、文章批量上传等

**模板文件**: `templates/list-with-upload.vue`

---

### 类型 4：带筛选和操作按钮的列表 (List with Filter & Actions)
**特点**: 包含筛选组件 + 每列都有操作按钮（编辑/删除等）

**适用场景**: 标准的管理列表，如用户管理、文章管理、分类管理等

**模板文件**: `templates/list-with-actions.vue`

---

## 🏗️ 标准布局结构

```
┌─────────────────────────────────────────────────────────┐
│  [ListFilter 筛选组件]                                  │
├─────────────────────────────────────────────────────────┤
│  ┌───────────────────────────────────────────────────┐  │
│  │ 页面标题          [操作按钮/上传按钮]            │  │  ← Card Header
│  ├───────────────────────────────────────────────────┤  │
│  │                                                   │  │
│  │               数据表格 (el-table)                │  │
│  │                                                   │  │
│  │  [ID] [名称] [状态] ... [操作]                  │  │
│  │                                                   │  │
│  └───────────────────────────────────────────────────┘  │
└─────────────────────────────────────────────────────────┘
```

---

## 📝 快速开发指南

### 步骤 1：选择合适的模板
根据需求从以下 4 种类型中选择：
- 基础纯列表 → `basic-list.vue`
- 弹窗式列表 → `modal-list.vue`
- 带筛选和上传 → `list-with-upload.vue`
- 带筛选和操作 → `list-with-actions.vue`

### 步骤 2：复制并修改
1. 复制对应的模板文件到 `pages/admin/views/` 目录
2. 重命名为你的页面名称，如 `ProductView.vue`
3. 修改以下内容：
   - 页面标题
   - 筛选配置
   - 表格列配置
   - 模拟数据
   - 操作按钮逻辑

### 步骤 3：添加路由
在 `pages/admin/router/index.js` 中添加路由配置

---

## 🎯 模板说明

### 模板 4：带筛选和操作按钮的列表 (推荐)

**文件位置**: `templates/list-with-actions.vue`

**组件结构**:
```vue
<template>
  <div class="list-view">
    <!-- 筛选组件 -->
    <ListFilter
      v-model="filterValues"
      :filter-config="filterConfig"
      @search="handleSearch"
      @reset="handleReset"
    />
    
    <!-- 数据卡片 -->
    <el-card>
      <!-- 卡片头部：标题 + 操作按钮 -->
      <template #header>
        <div class="card-header">
          <span class="card-title">页面标题</span>
          <el-button type="primary">添加按钮</el-button>
        </div>
      </template>
      
      <!-- 数据表格 -->
      <el-table :data="filteredData" style="width: 100%">
        <el-table-column prop="id" label="ID" width="80" />
        <el-table-column prop="name" label="名称" />
        <el-table-column label="操作" width="200">
          <template #default="{ row }">
            <el-button size="small">编辑</el-button>
            <el-button size="small" type="danger">删除</el-button>
          </template>
        </el-table-column>
      </el-table>
    </el-card>
  </div>
</template>
```

---

## 📐 样式规范

### 卡片头部样式
```css
.card-header {
  display: flex;
  justify-content: space-between;
  align-items: center;
}

.card-title {
  font-size: 16px;
  font-weight: 600;
  color: #1d1d1f;
}
```

### 表格样式
使用 Element Plus 默认样式，无需额外修改

---

## 🔧 筛选配置说明

### 筛选配置对象结构
```javascript
const filterConfig = ref([
  {
    key: 'field_name',      // 字段名
    label: '字段标签',       // 显示标签
    type: 'input' | 'select', // 类型：输入框或下拉选择
    placeholder: '请输入...', // 占位符（可选）
    options: [               // 下拉选择的选项（type=select 时需要）
      { label: '选项1', value: 'value1' },
      { label: '选项2', value: 'value2' }
    ]
  }
])
```

---

## 📊 数据过滤逻辑

```javascript
const filteredData = computed(() => {
  return data.value.filter((item) => {
    // 输入框筛选：包含关系
    const matchName = !filterValues.value.name || 
      item.name.includes(filterValues.value.name)
    
    // 下拉选择筛选：精确匹配
    const matchStatus = !filterValues.value.status || 
      item.status === filterValues.value.status
    
    return matchName && matchStatus
  })
})
```

---

## 📁 现有页面参考

| 页面 | 类型 | 文件路径 |
|------|------|---------|
| 用户管理 | 带筛选和操作 | `pages/admin/views/UsersView.vue` |
| 文章管理 | 带筛选和操作 | `pages/admin/views/ArticlesView.vue` |
| 分类管理 | 带筛选和操作 | `pages/admin/views/CategoriesView.vue` |

---

## ✅ 检查清单

开发完成后，请检查以下项目：

- [ ] 使用了正确的模板类型
- [ ] 筛选配置正确
- [ ] 表格列完整
- [ ] 操作按钮功能正常
- [ ] 样式符合规范
- [ ] 已添加路由配置
- [ ] 数据过滤逻辑正确

---

## 🎨 现有页面示例优化

### 当前已优化的页面
- UsersView.vue - 用户管理
- ArticlesView.vue - 文章管理
- CategoriesView.vue - 分类管理

**共同特点**:
- ✅ 筛选组件在最上方
- ✅ 卡片头部：左侧标题，右侧操作按钮
- ✅ 数据表格居中
- ✅ 统一的样式和间距
- ✅ 分页组件在表格下方右对齐
- ✅ 筛选/重置后自动重置到第一页

---

**最后更新**: 2026-04-01
**维护者**: 项目团队
**版本**: 1.1.0 (已添加分页功能)
