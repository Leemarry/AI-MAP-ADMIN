<template>
  <div class="features-view">
    <header class="navbar">
      <div class="nav-container">
        <div class="logo">MPA Demo</div>
        <nav class="nav-links">
          <router-link to="/" class="nav-link">首页</router-link>
          <router-link to="/features" class="nav-link active">功能</router-link>
          <router-link to="/chat" class="nav-link">对话</router-link>
        </nav>
      </div>
    </header>

    <section class="content">
      <h1>核心功能</h1>
      <div class="feature-list">
        <div class="feature-item">
          <h2>多页面架构</h2>
          <p>支持独立的 HTML 入口文件，每个页面完全独立构建和部署</p>
        </div>
        <div class="feature-item">
          <h2>路由管理</h2>
          <p>使用 Vue Router 实现每个页面内部的单页面路由导航</p>
        </div>
        <div class="feature-item">
          <h2>状态管理</h2>
          <p>集成 Pinia 进行全局状态管理，支持模块化状态</p>
        </div>
        <div class="feature-item">
          <h2>UI 组件库</h2>
          <p>使用 Element Plus 提供丰富的组件支持</p>
        </div>
      </div>
    </section>
  </div>
</template>

<script setup>
</script>

<style scoped>
.features-view {
  min-height: 100vh;
  background: linear-gradient(180deg, #f5f5f7 0%, #ffffff 100%);
}

.navbar {
  position: sticky;
  top: 0;
  background: rgba(255, 255, 255, 0.8);
  backdrop-filter: blur(20px);
  border-bottom: 1px solid #d2d2d7;
  z-index: 100;
}

.nav-container {
  max-width: 1200px;
  margin: 0 auto;
  padding: 0 24px;
  height: 64px;
  display: flex;
  align-items: center;
  justify-content: space-between;
}

.logo {
  font-size: 22px;
  font-weight: 600;
  color: #1d1d1f;
}

.nav-links {
  display: flex;
  gap: 32px;
}

.nav-link {
  font-size: 14px;
  color: #1d1d1f;
  text-decoration: none;
  transition: opacity 0.2s;
}

.nav-link:hover,
.nav-link.active {
  opacity: 0.6;
}

.content {
  max-width: 900px;
  margin: 0 auto;
  padding: 80px 24px;
}

.content h1 {
  font-size: 48px;
  font-weight: 600;
  margin-bottom: 48px;
  text-align: center;
  color: #1d1d1f;
}

.feature-list {
  display: flex;
  flex-direction: column;
  gap: 32px;
}

.feature-item {
  background: #fff;
  padding: 32px;
  border-radius: 18px;
  box-shadow: 0 4px 20px rgba(0, 0, 0, 0.08);
}

.feature-item h2 {
  font-size: 24px;
  font-weight: 600;
  margin-bottom: 12px;
  color: #1d1d1f;
}

.feature-item p {
  font-size: 16px;
  color: #86868b;
  line-height: 1.6;
}
</style>
