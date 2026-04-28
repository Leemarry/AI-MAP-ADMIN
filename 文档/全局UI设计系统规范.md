# MPA 全局 UI 设计系统规范

> **版本**: 1.0 | **更新日期**: 2026-04-27 | **适用项目**: multiple-page-admin

---

## 目录
1. [设计原则](#1-设计原则)
2. [设计令牌 (Design Tokens)](#2-设计令牌)
3. [组件规范](#3-组件规范)
4. [页面布局规范](#4-页面布局规范)
5. [图标使用规范](#5-图标使用规范)
6. [主题切换](#6-主题切换)
7. [开发规范告诫](#7-开发规范告诫)

---

## 1. 设计原则

本系统基于 **Apple 苹果设计语言**，遵循 **Sass 极简克制美学**，专为 **AI 智能体 SaaS 平台** 设计。

### 1.1 核心理念
- **极简克制**：去除多余装饰，用最少的视觉元素传达信息
- **商务专业**：轻量化、整洁通透、专业理性
- **高还原度**：严格遵循 Apple B 端设计语言

### 1.2 视觉特征
- 统一 12px 圆角
- 细描边边框
- 低对比度配色
- 微磨砂毛玻璃效果
- 弱投影
- 低饱和紫/蓝点缀色

### 1.3 避雷降噪（严格禁止）
- ❌ 拒绝渐变艳色（禁止使用大面积渐变背景）
- ❌ 拒绝厚重立体（禁止使用深阴影、3D效果）
- ❌ 拒绝卡通元素（禁止使用emoji作为UI图标）
- ❌ 拒绝复杂装饰（禁止使用多余插画、花纹）
- ❌ 无冗余插画（保持界面纯净）

---

## 2. 设计令牌

### 2.1 颜色系统

所有页面必须通过 CSS 自定义属性引用颜色，**禁止硬编码色值**。

#### 深色主题 (`data-theme="dark"`)

| 变量名 | 色值 | 用途 |
|--------|------|------|
| `--bg-background` | `#0f0f11` | 页面背景 |
| `--bg-sidebar` | `#16161a` | 侧边栏/面板背景 |
| `--bg-card` | `#1c1c21` | 卡片背景 |
| `--bg-hover` | `#27272a` | 悬停背景 |
| `--bg-input` | `#27272a` | 输入框背景 |
| `--border-card` | `#2a2a30` | 卡片边框 |
| `--border-input` | `#3f3f46` | 输入框边框 |
| `--text-primary` | `#e4e4e7` | 主文字 |
| `--text-secondary` | `#a1a1aa` | 次要文字 |
| `--text-muted` | `#71717a` | 弱化文字 |
| `--color-primary` | `#7c3aed` | 主色（紫） |
| `--color-secondary` | `#3b82f6` | 次色（蓝） |
| `--color-success` | `#10b981` | 成功（绿） |
| `--color-warning` | `#f59e0b` | 警告（琥珀） |
| `--color-danger` | `#ef4444` | 危险（红） |
| `--color-info` | `#06b6d4` | 信息（青） |

#### 浅色主题 (`:root` 默认)

| 变量名 | 色值 | 用途 |
|--------|------|------|
| `--bg-background` | `#f5f5f7` | 页面背景 |
| `--bg-sidebar` | `#ffffff` | 侧边栏/面板背景 |
| `--bg-card` | `#ffffff` | 卡片背景 |
| `--bg-hover` | `#f5f5f7` | 悬停背景 |
| `--bg-input` | `#ffffff` | 输入框背景 |
| `--border-card` | `#e5e5e7` | 卡片边框 |
| `--border-input` | `#d2d2d7` | 输入框边框 |
| `--text-primary` | `#1d1d1f` | 主文字 |
| `--text-secondary` | `#6e6e73` | 次要文字 |
| `--text-muted` | `#86868b` | 弱化文字 |
| `--color-primary` | `#7c3aed` | 主色（紫） |
| `--color-secondary` | `#3b82f6` | 次色（蓝） |
| `--color-success` | `#10b981` | 成功（绿） |
| `--color-warning` | `#f59e0b` | 警告（琥珀） |
| `--color-danger` | `#ef4444` | 危险（红） |
| `--color-info` | `#06b6d4` | 信息（青） |

### 2.2 圆角系统

| 变量名 | SCSS 值 | 用途 |
|--------|---------|------|
| `$radius-sm` | `8px` | 小按钮、标签、图标容器 |
| `$radius-md` | `12px` | 卡片、输入框、对话框（默认） |
| `$radius-lg` | `16px` | 页面卡片、大容器 |
| `$radius-xl` | `20px` | 大型卡片、模态框 |
| `$radius-full` | `9999px` | 胶囊按钮、标签、头像 |

### 2.3 阴影系统

| 变量名 | 用途 |
|--------|------|
| `var(--shadow-sm)` | 卡片默认阴影 |
| `var(--shadow-md)` | 卡片悬停阴影 |
| `var(--shadow-lg)` | 模态框/下拉菜单阴影 |

### 2.4 间距系统

| 变量名 | SCSS 值 | 用途 |
|--------|---------|------|
| `$spacing-xs` | `4px` | 极小间距 |
| `$spacing-sm` | `8px` | 小组件间距 |
| `$spacing-md` | `16px` | 默认间距 |
| `$spacing-lg` | `24px` | 区块间距 |
| `$spacing-xl` | `32px` | 大区块间距 |
| `$spacing-2xl` | `48px` | 超大间距 |

### 2.5 字体系统

```scss
$font-family: -apple-system, BlinkMacSystemFont, 'SF Pro Display', 'Segoe UI', sans-serif;
```

- 标题：`font-weight: 600`，`letter-spacing: -0.01em`
- 正文：`font-weight: 400`，`line-height: 1.5`
- 小文字：`font-size: 13px`，`color: var(--text-muted)`

### 2.6 布局尺寸

| 变量名 | SCSS 值 | 用途 |
|--------|---------|------|
| `$sidebar-collapsed` | `64px` | 侧边栏折叠宽度 |
| `$sidebar-expanded` | `240px` | 侧边栏展开宽度 |
| `$header-height` | `56px` | 顶部导航栏高度 |

### 2.7 Mixins

```scss
// 毛玻璃效果
@include glass-effect;

// 卡片基础样式
@include card-base;

// 文本截断
@include text-truncate;

// 自定义滚动条
@include scrollbar-custom;
```

---

## 3. 组件规范

### 3.1 按钮

```html
<!-- 主按钮 -->
<el-button type="primary">
  <i class="fa-solid fa-plus" style="margin-right: 6px"></i>
  新建
</el-button>

<!-- 文字按钮 -->
<el-button text size="small">
  <i class="fa-solid fa-pen" style="margin-right: 4px"></i>
  编辑
</el-button>

<!-- 危险按钮 -->
<el-button type="danger" text size="small">
  <i class="fa-solid fa-trash"></i>
</el-button>
```

**规范**：
- 图标与文字间距：`margin-right: 6px`（默认）/ `4px`（small）
- 所有操作按钮使用 Font Awesome 图标
- 禁止使用 emoji

### 3.2 卡片

```html
<div class="page-card">
  <!-- 内容 -->
</div>
```

```scss
.page-card {
  background: var(--bg-card);
  border: 1px solid var(--border-card);
  border-radius: $radius-lg;
  padding: 24px;
}
```

### 3.3 表格

- 使用 Element Plus `<el-table>` 组件
- 表头使用 `$font-size: 13px`，`font-weight: 500`
- 行高舒适，单元格内边距适中
- 操作列按钮使用 `size="small"`

### 3.4 表单

- 标签左对齐，`label-width` 根据内容调整
- 输入框使用 `size="default"`（默认40px高度）
- 必填项使用红色星号标识

### 3.5 标签 (Tag)

```html
<el-tag :type="'success'" round size="small">状态文本</el-tag>
```

- 状态标签统一使用 `round` + `size="small"`
- 类型映射：成功→success(绿)、警告→warning(琥珀)、危险→danger(红)、信息→info(青)

### 3.6 弹窗 (Dialog)

```html
<el-dialog v-model="visible" title="标题" width="520px">
  <!-- 表单内容 -->
  <template #footer>
    <el-button @click="visible = false">取消</el-button>
    <el-button type="primary">确认</el-button>
  </template>
</el-dialog>
```

- 常用宽度：`400px`（小表单）、`480px`（中表单）、`520px`（大表单）、`560px`（超大表单）

### 3.7 搜索框

```html
<div class="search-box">
  <i class="fa-solid fa-magnifying-glass search-icon"></i>
  <input v-model="query" type="text" class="search-input" placeholder="搜索..." />
</div>
```

```scss
.search-box {
  position: relative;
  width: 300px;
}

.search-icon {
  position: absolute;
  left: 12px;
  top: 50%;
  transform: translateY(-50%);
  color: var(--text-muted);
  font-size: 14px;
}

.search-input {
  width: 100%;
  height: 40px;
  padding: 0 16px 0 36px;
  border: 1px solid var(--border-input);
  border-radius: $radius-md;
  background: var(--bg-input);
  color: var(--text-primary);
  font-size: 14px;
  outline: none;

  &:focus {
    border-color: var(--color-primary);
    box-shadow: 0 0 0 3px rgba(124, 58, 237, 0.1);
  }
}
```

---

## 4. 页面布局规范

### 4.1 标准页面结构

```html
<template>
  <div class="page-name">
    <BreadcrumbNav />
    <div class="page-header">
      <h1 class="page-title">
        <i class="fa-solid fa-icon-name"></i>
        页面标题
      </h1>
      <p class="page-desc">页面描述文字</p>
    </div>
    <div class="page-card">
      <!-- 页面内容 -->
    </div>
  </div>
</template>
```

### 4.2 列表页

标准列表页结构：
1. 面包屑导航
2. 页面标题 + 描述
3. 工具栏（搜索框 + 操作按钮）
4. 数据表格
5. 分页器（右对齐）

### 4.3 数据大屏（仪表盘）

- 顶部统计卡片（4列网格）
- 中间主内容区（左宽右窄布局）
- 底部辅助信息

### 4.4 表单页

- 弹窗表单：使用 `<el-dialog>` 包裹 `<el-form>`
- 全屏表单：使用 `<div class="page-card">` 包裹表单

---

## 5. 图标使用规范

### 5.1 图标库

- **唯一允许的图标库**：Font Awesome 7.2.0 免费版本
- 引用方式：`<i class="fa-solid fa-xxx"></i>` 或 `<i class="fa-regular fa-xxx"></i>`
- **禁止使用**：Element Plus 内置图标、emoji、自定义 SVG 图标

### 5.2 常用图标映射表

| 场景 | 图标类名 | 示例 |
|------|----------|------|
| 仪表盘 | `fa-solid fa-gauge-high` | 首页 |
| 用户 | `fa-solid fa-users` | 用户管理 |
| 文章 | `fa-solid fa-file-lines` | 文章管理 |
| 分类 | `fa-solid fa-tags` | 分类管理 |
| 设置 | `fa-solid fa-gear` | 系统设置 |
| 数据库 | `fa-solid fa-database` | 数据库管理 |
| 搜索 | `fa-solid fa-magnifying-glass` | 搜索框 |
| 编辑 | `fa-solid fa-pen` | 编辑按钮 |
| 删除 | `fa-solid fa-trash` | 删除按钮 |
| 添加 | `fa-solid fa-plus` | 添加按钮 |
| 关闭 | `fa-solid fa-xmark` | 关闭按钮 |
| 返回 | `fa-solid fa-arrow-left` | 返回按钮 |
| 上传 | `fa-solid fa-upload` | 上传 |
| 下载 | `fa-solid fa-download` | 下载 |
| 文件夹 | `fa-solid fa-folder` | 文件夹 |
| 文件 | `fa-solid fa-file` | 文件 |
| PDF | `fa-solid fa-file-pdf` | PDF文件 |
| 图片 | `fa-solid fa-file-image` | 图片文件 |
| 代码 | `fa-solid fa-file-code` | 代码文件 |
| 视频 | `fa-solid fa-video` | 视频管理 |
| 机器人 | `fa-solid fa-robot` | AI智能体 |
| 项目 | `fa-solid fa-diagram-project` | 项目管理 |
| 团队 | `fa-solid fa-user-group` | 团队管理 |
| 分析 | `fa-solid fa-chart-line` | 数据分析 |
| 代码编辑器 | `fa-solid fa-code` | 代码编辑器 |
| 日历 | `fa-regular fa-calendar` | 日期 |
| 邮件 | `fa-solid fa-envelope` | 邮箱 |
| 通知 | `fa-regular fa-bell` | 通知 |
| 太阳（亮色） | `fa-solid fa-sun` | 主题切换 |
| 月亮（深色） | `fa-solid fa-moon` | 主题切换 |

### 5.3 图标大小规范

| 场景 | 大小 |
|------|------|
| 侧边栏菜单 | `16px` |
| 按钮内 | `14px`（默认）/ `12px`（small） |
| 卡片图标 | `20px` |
| 页面标题图标 | `24px` |
| 空状态图标 | `48px` |
| 统计卡片图标 | `20px` |

---

## 6. 主题切换

### 6.1 实现方式

主题通过 `data-theme` 属性在 `<body>` 标签上切换：

```javascript
// 深色主题
document.body.setAttribute('data-theme', 'dark')

// 浅色主题
document.body.removeAttribute('data-theme')
```

### 6.2 主题 Store

```javascript
// stores/theme.js
import { defineStore } from 'pinia'

export const useThemeStore = defineStore('theme', {
  state: () => ({
    theme: localStorage.getItem('app-theme') || 'light'
  }),
  actions: {
    toggleTheme() {
      this.theme = this.theme === 'light' ? 'dark' : 'light'
      this.setTheme(this.theme)
    },
    setTheme(theme) {
      this.theme = theme
      localStorage.setItem('app-theme', theme)
      if (theme === 'dark') {
        document.body.setAttribute('data-theme', 'dark')
      } else {
        document.body.removeAttribute('data-theme')
      }
    }
  }
})
```

### 6.3 切换组件

使用 `ThemeToggle.vue` 组件，放置在 AdminHeader 中。

## 7. Element Plus 主题重写

### 7.1 概述

我们完全重写了 Element Plus 的主题系统，不再使用 Element Plus 默认的 `index.css` 和 `dark/css-vars.css`，而是使用我们自己定义的主题文件。

### 7.2 文件结构

- `styles/design-tokens.scss` - 设计令牌定义（颜色、圆角、间距等）
- `styles/element-theme.scss` - Element Plus 主题覆盖文件（CSS 变量和组件样式）
- `styles/main.scss` - 全局样式入口，引入设计令牌和 Element Plus 主题

### 7.3 实现原理

#### 7.3.1 CSS 变量覆盖

我们在 `element-theme.scss` 中完全重新定义了 Element Plus 的所有 CSS 变量：

**浅色主题（`:root`）：**
- 颜色系统：紫色主色、绿色成功、琥珀色警告、红色危险、青色信息
- 背景色：`--el-bg-color` 映射到 `var(--bg-card)`
- 文字色：完全使用我们的设计令牌
- 边框色、填充色、阴影均映射到我们的设计系统

**深色主题（`[data-theme="dark"]`）：**
- 保持与浅色主题一致的主题色（紫色等）
- 背景色使用深色设计令牌
- 文字色使用反向对比
- 阴影使用深色增强效果

#### 7.3.2 组件样式覆盖

除了 CSS 变量，我们还直接覆盖了 Element Plus 组件的具体样式：

- 按钮：统一圆角、悬停效果
- 输入框：自定义边框样式、聚焦状态
- 表格：自定义表头、悬停行
- 对话框：统一圆角、阴影
- 等等...

### 7.4 引入方式

```javascript
// main.js
import ElementPlus from 'element-plus'
// 不再引入 element-plus/dist/index.css
// 不再引入 element-plus/theme-chalk/dark/css-vars.css
// 我们完全使用自己定义的主题

// styles/main.scss 中引入：
@import './element-theme.scss';
```

### 7.5 主题切换流程

1. 用户点击主题切换按钮
2. `useThemeStore.toggleTheme()` 被调用
3. Store 更新状态并保存到 localStorage
4. 在 `<body>` 标签上添加/移除 `data-theme="dark"` 属性
5. CSS 根据选择器自动应用对应主题的变量
6. Element Plus 组件使用新的 CSS 变量渲染

### 7.6 颜色系统详解

#### 主色调（紫色）

| 变量 | 浅色 | 深色 | 用途 |
|------|------|------|------|
| `--el-color-primary` | `#7c3aed` | `#7c3aed` | 主按钮、激活状态 |
| `--el-color-primary-light-*` | 渐变浅色调 | 半透明覆盖 | 悬停、浅色背景 |
| `--el-color-primary-dark-*` | 渐变深色调 | 更亮色调 | 激活、深色模式 |

#### 其他颜色

- 成功：绿色 `#10b981`
- 警告：琥珀色 `#f59e0b`
- 危险：红色 `#ef4444`
- 信息：青色 `#06b6d4`

### 7.7 圆角系统

| 变量 | 值 | 用途 |
|------|-----|------|
| `--el-border-radius-small` | `8px` | 小按钮、标签 |
| `--el-border-radius-base` | `12px` | 默认组件 |
| `--el-border-radius-large` | `16px` | 对话框、大卡片 |
| `--el-border-radius-extra-large` | `20px` | 超大组件 |

### 7.8 注意事项

1. **不要修改 Element Plus 源文件**：所有自定义都在我们的 SCSS 文件中
2. **保持设计令牌同步**：任何颜色/圆角变更先在 `design-tokens.scss` 中修改
3. **双主题测试**：每次修改后都要测试深色和浅色主题
4. **新增组件覆盖**：如果使用了新的 Element Plus 组件，需要在 `element-theme.scss` 中添加相应的覆盖样式

---

## 8. 开发规范告诫

### 8.1 强制要求（必须遵守）

#### ✅ 必须做的事

1. **使用设计令牌**：所有样式必须通过 CSS 自定义属性（`var(--xxx)`）或 SCSS 变量（`$xxx`）引用
2. **使用 Font Awesome 图标**：所有图标必须从 Font Awesome 7.2.0 获取
3. **Scoped 样式**：单文件组件必须使用 `scoped` 样式，使用 SCSS 时加 `lang="scss"`
4. **遵循命名规范**：文件夹用 kebab-case，组件用 PascalCase
5. **保持样式统一**：新增页面必须参考已有页面风格，不得随意创新

#### ✅ 页面模板结构

每个 Admin 页面必须包含：
```html
<BreadcrumbNav />
<div class="page-header">
  <h1 class="page-title"><i class="fa-solid fa-xxx"></i> 标题</h1>
  <p class="page-desc">描述</p>
</div>
<div class="page-card">内容</div>
```

### 8.2 禁止事项（严格禁止）

#### ❌ 绝对禁止

1. **禁止使用 emoji 作为 UI 图标**
   - ❌ `🚀` `🎯` `` `👤` `🎨`
   - ✅ `<i class="fa-solid fa-rocket"></i>`

2. **禁止硬编码颜色值**
   - ❌ `color: #1d1d1f`
   - ✅ `color: var(--text-primary)`

3. **禁止使用 Element Plus 内置图标**
   - ❌ `<el-icon><OfficeBuilding /></el-icon>`
   - ✅ `<i class="fa-solid fa-building"></i>`

4. **禁止使用渐变艳色背景**
   - ❌ `background: linear-gradient(135deg, #667eea 0%, #764ba2 100%)`
   - ✅ `background: var(--bg-card)`

5. **禁止使用厚重阴影**
   - ❌ `box-shadow: 0 20px 60px rgba(0,0,0,0.3)`
   - ✅ `box-shadow: var(--shadow-sm)`

6. **禁止随意引入不统一的样式**
   - ❌ 在组件中直接写 `style="color: red"`
   - ✅ 使用 `var(--color-danger)`

7. **禁止修改 Chat 页面样式**
   - `pages/index/views/chat` 目录下的所有文件样式禁止修改

8. **禁止使用 !important**
   - 除非万不得已，不得滥用 `!important`

9. **禁止引入 Element Plus 默认主题**
   - ❌ `import 'element-plus/dist/index.css'`
   - ❌ `import 'element-plus/theme-chalk/dark/css-vars.css'`
   - ✅ 完全使用我们自己的 `element-theme.scss`

### 8.3 样式开发流程

1. **查看设计令牌**：先在 `styles/design-tokens.scss` 中查找是否有合适的变量
2. **参考已有页面**：查看同类页面的实现方式
3. **使用标准组件**：优先使用 Element Plus 组件 + 设计令牌覆盖
4. **测试双主题**：开发完成后在深色和浅色主题下分别测试

### 7.4 代码审查清单

开发完成后自查：

- [ ] 所有颜色使用 CSS 变量或 SCSS 变量
- [ ] 所有图标使用 Font Awesome
- [ ] 无 emoji 残留
- [ ] 无 Element Plus 内置图标（除必要交互组件）
- [ ] 样式使用 `scoped lang="scss"`
- [ ] 页面包含 BreadcrumbNav
- [ ] 圆角使用 `$radius-*` 变量
- [ ] 在深色和浅色主题下均正常显示
- [ ] Chat 页面样式未被修改
- [ ] 未引入 Element Plus 默认主题 CSS
- [ ] 使用了我们自己的 `element-theme.scss`

### 8.5 文件位置索引

| 文件 | 路径 | 用途 |
|------|------|------|
| 设计令牌 | `styles/design-tokens.scss` | 全局设计变量 |
| Element Plus 主题 | `styles/element-theme.scss` | Element Plus 完整主题覆盖 |
| 全局样式 | `styles/main.scss` | 全局基础样式入口 |
| 主题 Store | `stores/theme.js` | 主题状态管理 |
| 主题切换 | `pages/admin/components/ThemeToggle.vue` | 切换组件 |
| 面包屑 | `pages/admin/components/BreadcrumbNav.vue` | 导航组件 |
| 多标签页 | `pages/admin/components/TabBar.vue` | TabBar组件 |
| 顶部导航 | `pages/admin/components/AdminHeader.vue` | 头部导航 |
| 布局框架 | `pages/admin/App.vue` | Admin主布局 |
| Vite配置 | `vite.config.js` | SCSS全局注入配置 |

---

## 附录：快速参考

### SCSS 变量速查

```scss
// 圆角
$radius-sm   // 8px
$radius-md   // 12px
$radius-lg   // 16px
$radius-xl   // 20px
$radius-full // 9999px

// 间距
$spacing-xs  // 4px
$spacing-sm  // 8px
$spacing-md  // 16px
$spacing-lg  // 24px
$spacing-xl  // 32px
$spacing-2xl // 48px

// 布局
$sidebar-collapsed // 64px
$sidebar-expanded  // 240px
$header-height     // 56px
```

### CSS 变量速查

```css
/* 背景 */
var(--bg-background)
var(--bg-sidebar)
var(--bg-card)
var(--bg-hover)
var(--bg-input)

/* 边框 */
var(--border-card)
var(--border-input)

/* 文字 */
var(--text-primary)
var(--text-secondary)
var(--text-muted)

/* 主题色 */
var(--color-primary)    /* 紫 #7c3aed */
var(--color-secondary)  /* 蓝 #3b82f6 */
var(--color-success)    /* 绿 #10b981 */
var(--color-warning)    /* 琥珀 #f59e0b */
var(--color-danger)     /* 红 #ef4444 */
var(--color-info)       /* 青 #06b6d4 */

/* 阴影 */
var(--shadow-sm)
var(--shadow-md)
var(--shadow-lg)
```

---

## 附录：完整样式架构说明

### 文件结构

```
styles/
├── design-tokens.scss          # 设计令牌定义（核心）
├── element-theme.scss          # Element Plus 主题覆盖
├── custom-components.scss      # 自定义组件样式
└── main.scss                   # 全局样式入口
```

### 设计令牌说明（design-tokens.scss）

**这个文件是整个系统的核心，定义了所有样式变量：**

- **CSS 自定义属性**：`:root`（浅色）和 `[data-theme="dark"]`（深色）
- **SCSS 变量**：圆角、间距、布局尺寸、字体、过渡动画
- **Mixins**：毛玻璃效果、卡片基础、文本省略、自定义滚动条

**重要：** 这个文件通过 `vite.config.js` 的 `additionalData` 自动注入到所有 SCSS 文件中，无需手动引入！

```javascript
// vite.config.js
css: {
  preprocessorOptions: {
    scss: {
      additionalData: `@use "@/styles/design-tokens.scss" as *;`
    }
  }
}
```

### Element Plus 主题重写（element-theme.scss）

我们完全重写了 Element Plus 的主题系统：

**不再使用的文件：**
- ❌ `element-plus/dist/index.css`
- ❌ `element-plus/theme-chalk/dark/css-vars.css`

**使用我们自己的主题：**
- ✅ 完全重新定义所有 Element Plus CSS 变量
- ✅ 覆盖所有主要组件的具体样式
- ✅ 完美适配浅色/深色双主题

### 自定义组件样式（custom-components.scss）

为非 Element Plus 组件提供的样式规范，包含：

- `custom-card` - 自定义卡片
- `custom-btn` - 自定义按钮
- `custom-input` - 自定义输入框
- `custom-badge` - 自定义徽章
- `custom-alert` - 自定义提示框
- `custom-stat-card` - 自定义统计卡片
- 等等...

这些组件完全使用我们的设计令牌，确保与 Element Plus 风格一致。

### 全局样式入口（main.scss）

引入顺序：
1. 全局重置
2. 基础样式
3. Element Plus 主题
4. 自定义组件样式

### Sass 语法说明

**使用现代 @use 语法，不再使用 @import：**

```scss
// ✅ 推荐
@use './element-theme.scss' as *;

// ❌ 已弃用
@import './element-theme.scss';
```

### 如何在自己的组件中使用设计令牌

在你的 Vue 组件中，无需额外引入设计令牌，直接使用即可：

```vue
<template>
  <div class="my-component">
    <div class="my-card">
      <h3 class="my-title">标题</h3>
      <p class="my-content">内容</p>
      <button class="my-btn">按钮</button>
    </div>
  </div>
</template>

<style scoped lang="scss">
.my-component {
  padding: $spacing-lg;  // 使用 SCSS 变量
  background: var(--bg-background);  // 使用 CSS 变量
}

.my-card {
  @include card-base;  // 使用 Mixin
  padding: $spacing-xl;
}

.my-title {
  color: var(--text-primary);
  font-size: 18px;
  font-weight: 600;
  margin-bottom: $spacing-md;
}

.my-content {
  color: var(--text-secondary);
  margin-bottom: $spacing-lg;
}

.my-btn {
  background: var(--color-primary);
  color: #ffffff;
  border: none;
  padding: $spacing-sm $spacing-lg;
  border-radius: $radius-md;
  cursor: pointer;
  transition: all $transition-default;

  &:hover {
    background: #6d28d9;
  }
}
</style>
```

### 双主题自动适配

由于我们使用 CSS 变量，主题切换时样式会自动变化：

```scss
// 无需写两套样式！
.my-component {
  background: var(--bg-card);  // 浅色时是白色，深色时是深色
  color: var(--text-primary);   // 浅色时是深灰，深色时是浅灰
  border: 1px solid var(--border-card);  // 自动适配
}
```

---

**文档结束** | 如有疑问，请参考 `styles/design-tokens.scss` 源文件
