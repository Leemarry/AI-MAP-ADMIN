# Vue 3 + Vite 多页面应用开发指南

## 📋 项目概述

这是一个基于 Vue 3 + Vite 的现代多页面应用（MPA）架构项目，包含四个独立的单页面应用：

- **首页 (index.html)**: 项目介绍和功能展示
- **关于页面 (about.html)**: 关于我们、团队、联系方式等
- **后台管理 (admin.html)**: 完整的后台管理系统
- **地图页面 (mapbox.html)**: Mapbox 地图 AI 工具

## 🛠️ 技术栈

### 核心框架

- **Vue 3.5.30** - 前端框架
- **Vite 6.0.0** - 构建工具
- **Vue Router 4.4.5** - 路由管理（Hash 模式）
- **Pinia 2.3.0** - 状态管理

### UI 组件库

- **Element Plus 2.6.0** - UI 组件库

### 第三方库

- **Mapbox GL JS 3.20.0** - 地图库
- **Turf.js 7.3.4** - 地理空间分析
- **CodeMirror 5.65.16** - 代码编辑器
- **Marked 12.0.2** - Markdown 解析
- **Axios 1.6.2** - HTTP 客户端

### 开发工具

- **SASS/SCSS** - CSS 预处理器
- **Unplugin Auto Import** - 自动导入
- **Vite Plugin Compression** - Gzip 压缩

## 📁 项目结构

```
vue3.0-vite-multiple-page3/
├── index.html              # 首页入口
├── admin.html              # 后台管理入口
├── about.html              # 关于页面入口
├── mapbox.html             # 地图页面入口
├── vite.config.js          # Vite 配置
├── package.json            # 项目依赖
│
├── config/
│   └── index.js            # 环境配置
│
├── pages/
│   ├── index/              # 首页模块
│   │   ├── main.js         # 入口文件
│   │   ├── App.vue         # 根组件
│   │   ├── router/
│   │   │   └── index.js    # 路由配置
│   │   ├── stores/
│   │   │   └── counter.js  # Pinia Store
│   │   └── views/
│   │       ├── HomeView.vue
│   │       ├── FeaturesView.vue
│   │       └── DemoView.vue
│   │
│   ├── about/              # 关于页面模块
│   │   ├── main.js
│   │   ├── App.vue
│   │   ├── router/
│   │   │   └── index.js
│   │   └── views/
│   │       ├── AboutView.vue
│   │       ├── TeamView.vue
│   │       ├── ContactView.vue
│   │       └── FaqView.vue
│   │
│   ├── admin/              # 后台管理模块
│   │   ├── main.js
│   │   ├── App.vue
│   │   ├── router/
│   │   │   └── index.js
│   │   └── views/
│   │       ├── DashboardView.vue
│   │       ├── UsersView.vue
│   │       ├── AddUserView.vue
│   │       ├── ArticlesView.vue
│   │       ├── CategoriesView.vue
│   │       ├── EditorView.vue
│   │       ├── AnalysisView.vue
│   │       └── SettingsView.vue
│   │
│   └── mapbox/             # 地图模块
│       ├── main.js
│       ├── App.vue
│       ├── router/
│       │   └── index.js
│       └── views/
│           ├── MapView.vue
│           ├── MarkersView.vue
│           ├── DrawView.vue
│           └── EditorView.vue
│
├── services/
│   └── axios.js            # Axios 实例
│
├── utils/
│   ├── cache.js            # 缓存工具
│   ├── dateformatter.js    # 日期格式化
│   ├── stringformatter.js  # 字符串格式化
│   └── navigation.js       # 导航工具
│
└── styles/
    └── main.scss           # 全局样式
```

## 🎨 设计风格规范

### 整体风格

- **简约设计**: 参考苹果公司及海外公司设计理念
- **配色方案**: 以白色、浅灰为主，蓝色作为主色调
- **圆角**: 18px 卡片圆角，980px 按钮圆角
- **间距**: 统一的间距规范（8px、16px、24px、32px、48px）

### 首页风格

- 渐变背景：`linear-gradient(180deg, #f5f5f7 0%, #ffffff 100%)`
- 卡片阴影：`0 4px 20px rgba(0, 0, 0, 0.08)`
- 按钮样式：圆角 980px，主色 #0071e3

### 后台管理风格

- 侧边栏：深色背景 #001529
- 主内容区：浅灰背景 #f0f2f5
- Element Plus 组件标准风格

## 🔌 路由规范

### 重要：使用 Hash 模式！

所有路由必须使用 `createWebHashHistory()`，**不能**使用 `createWebHistory()`！

```javascript
// ✅ 正确写法
import { createRouter, createWebHashHistory } from 'vue-router'

const router = createRouter({
  history: createWebHashHistory(),
  routes: [...]
})

// ❌ 错误写法
import { createRouter, createWebHistory } from 'vue-router'

const router = createRouter({
  history: createWebHistory(),  // ❌
  routes: [...]
})
```

### 路由访问方式

| 页面 | 访问地址          | 内部路由示例                 |
| -- | ------------- | ---------------------- |
| 首页 | `index.html`  | `index.html#/features` |
| 关于 | `about.html`  | `about.html#/team`     |
| 后台 | `admin.html`  | `admin.html#/users`    |
| 地图 | `mapbox.html` | `mapbox.html#/markers` |

### 页面间跳转规范

#### 单页内部路由（router-link）

```vue
<!-- 同一页面内的路由跳转 -->
<router-link to="/features">功能</router-link>
```

#### 跨页面跳转（a 标签 + target="\_self"）

```vue
<!-- 跳转到其他 HTML 页面 -->
<a href="/about.html" target="_self">关于页面</a>
<a href="/admin.html" target="_self">后台管理</a>
<a href="/index.html" target="_self">返回首页</a>
```

## 🏗️ 新增页面/功能指南

### 1. 新增 HTML 入口文件

在项目根目录创建新的 `.html` 文件，例如 `newpage.html`：

```html
<!DOCTYPE html>
<html lang="zh-CN">
  <head>
    <meta charset="UTF-8">
    <link rel="icon" href="/favicon.ico">
    <meta name="viewport" content="width=device-width, initial-scale=1.0">
    <title>新页面</title>
  </head>
  <body>
    <div id="app"></div>
    <script type="module" src="/pages/newpage/main.js"></script>
  </body>
</html>
```

### 2. 更新 vite.config.js

在 `build.rollupOptions.input` 中添加入口：

```javascript
input: {
  index: path.resolve(__dirname, 'index.html'),
  admin: path.resolve(__dirname, 'admin.html'),
  about: path.resolve(__dirname, 'about.html'),
  mapbox: path.resolve(__dirname, 'mapbox.html'),
  newpage: path.resolve(__dirname, 'newpage.html')  // 新增
}
```

### 3. 创建页面目录结构

```
pages/newpage/
├── main.js
├── App.vue
├── router/
│   └── index.js
└── views/
    └── HomeView.vue
```

### 4. main.js 模板

```javascript
import { createApp } from 'vue'
import { createPinia } from 'pinia'
import App from './App.vue'
import router from './router'
import '../../styles/main.scss'
import ElementPlus from 'element-plus'
import 'element-plus/dist/index.css'

const app = createApp(App)
app.use(createPinia())
app.use(router)
app.use(ElementPlus, { size: 'default', zIndex: 3000 })
app.mount('#app')
```

### 5. router/index.js 模板

```javascript
import { createRouter, createWebHashHistory } from 'vue-router'
import HomeView from '../views/HomeView.vue'

const router = createRouter({
  history: createWebHashHistory(),  // 必须使用 Hash！
  routes: [
    {
      path: '/',
      name: 'home',
      component: HomeView
    }
  ]
})

export default router
```

## 📦 组件开发规范

### 命名规范

- **组件文件**: PascalCase，如 `UserProfile.vue`
- **组件名**: PascalCase，如 `UserProfile`
- **Props**: camelCase，如 `userName`
- **事件**: kebab-case，如 `user-updated`

### 组件模板

```vue
<template>
  <div class="component-name">
    <!-- 内容 -->
  </div>
</template>

<script setup>
import { ref, computed } from 'vue'

// 代码
</script>

<style scoped>
.component-name {
  /* 样式 */
}
</style>
```

## 🏪 Pinia Store 使用规范

### Store 位置

Store 文件放在对应页面的 `stores/` 目录下

### Store 模板

```javascript
import { defineStore } from 'pinia'
import { ref, computed } from 'vue'

export const useCounterStore = defineStore('counter', () => {
  // State
  const count = ref(0)
  
  // Getters (computed)
  const doubleCount = computed(() => count.value * 2)
  
  // Actions
  function increment() {
    count.value++
  }
  
  function decrement() {
    count.value--
  }
  
  return { 
    count, 
    doubleCount,
    increment, 
    decrement 
  }
})
```

### 在组件中使用

```vue
<script setup>
import { useCounterStore } from '../stores/counter'

const store = useCounterStore()
</script>

<template>
  <div>
    <p>{{ store.count }}</p>
    <button @click="store.increment">+</button>
  </div>
</template>
```

## 🎨 Element Plus 组件使用

### 自动导入配置

项目已配置 `unplugin-auto-import` 和 `unplugin-vue-components`，Element Plus 组件和 API 自动导入，无需手动 import！

### 常用组件

```vue
<!-- 按钮 -->
<el-button type="primary">主要按钮</el-button>

<!-- 表单 -->
<el-form :model="form">
  <el-form-item label="姓名">
    <el-input v-model="form.name" />
  </el-form-item>
</el-form>

<!-- 表格 -->
<el-table :data="tableData">
  <el-table-column prop="name" label="姓名" />
</el-table>

<!-- 消息提示 -->
<el-button @click="ElMessage.success('成功！')">提示</el-button>
```

## 📝 代码示例展示

### Mapbox 地图使用

```javascript
import mapboxgl from 'mapbox-gl'

mapboxgl.accessToken = 'YOUR_ACCESS_TOKEN'
const map = new mapboxgl.Map({
  container: 'map',
  style: 'mapbox://styles/mapbox/streets-v12',
  center: [116.4074, 39.9042],
  zoom: 12
})
```

### Turf.js 使用

```javascript
import * as turf from '@turf/turf'

const from = turf.point([-75.343, 39.984])
const to = turf.point([-75.534, 39.123])
const distance = turf.distance(from, to, { units: 'miles' })
```

## 🔧 常用命令

### 开发

```bash
npm run dev
```

访问 <http://localhost:8023/（或自动分配的端口）>

### 构建

```bash
npm run build
```

### 预览构建结果

```bash
npm run preview
```

## ⚠️ 重要注意事项

### 1. 路由必须使用 Hash 模式

- 所有 `router/index.js` 必须使用 `createWebHashHistory()`
- **不要**使用 `createWebHistory()`

### 2. 跨页面跳转必须使用 target="\_self"

```vue
<!-- ✅ 正确 -->
<a href="/about.html" target="_self">关于页面</a>

<!-- ❌ 错误 -->
<a href="/about.html">关于页面</a>  <!-- 可能导致路由问题 -->
<router-link to="/about.html">关于页面</router-link>  <!-- 错误，router-link 只用于单页内 -->
```

### 3. 不要修改 vite.config.js 的基本配置

- 保持现有的多入口配置
- 保持现有的 alias 配置
- 新增页面只需在 `input` 中添加入口

### 4. 保持代码风格统一

- 遵循现有的设计风格
- 使用相同的间距、配色、圆角规范
- 组件结构保持一致

### 5. 新功能优先考虑现有组件

- 使用 Element Plus 组件
- 复用现有的工具函数
- 遵循项目架构模式

## 📚 参考文件

### 现有页面参考

- **首页**: `pages/index/views/HomeView.vue`
- **关于页面**: `pages/about/views/AboutView.vue`
- **后台管理**: `pages/admin/App.vue`
- **地图页面**: `pages/mapbox/App.vue`

### 路由配置参考

- `pages/index/router/index.js` - 简单路由
- `pages/admin/router/index.js` - 复杂路由

## 🎯 下一步开发建议

### 优先级高

1. 完善各页面的真实数据逻辑
2. 接入真实的 API 接口
3. 实现用户认证和权限管理

### 优先级中

1. 完善错误处理
2. 添加加载状态
3. 优化移动端适配

### 优先级低

1. 添加单元测试
2. 性能优化
3. SEO 优化

***

## 💡 如何使用这份 Skill

### 在 Trae 中使用

1. **将此文档放在项目根目录**
   - 文件名：`SKILL_GUIDE.md`
   - 位置：项目根目录
2. **告诉 Trae 使用这份 Skill**
   ```
   请参考项目根目录的 SKILL_GUIDE.md 来开发
   ```
3. **后续开发时的提示词示例**
   ```
   请根据 SKILL_GUIDE.md 的规范，在 admin 页面新增一个数据统计页面
   ```
   ```
   参考 SKILL_GUIDE.md，修复路由问题（记得使用 Hash 模式）
   ```

### 关键检查点

每次开发前/后，请检查：

- [ ] 路由使用的是 `createWebHashHistory()` 吗？
- [ ] 跨页面链接是否添加了 `target="_self"`？
- [ ] 设计风格是否符合规范？
- [ ] 代码结构是否与现有页面保持一致？

***

**最后更新**: 2026-04-01\
**维护者**: 项目团队\
**版本**: 1.0.0
