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
        <div class="feature-card">
          <div class="feature-icon">📄</div>
          <div class="feature-content">
            <h2>多页面架构</h2>
            <p>支持独立的 HTML 入口文件，每个页面完全独立构建和部署，实现真正的模块化开发。</p>
          </div>
        </div>
        <div class="feature-card">
          <div class="feature-icon">🧭</div>
          <div class="feature-content">
            <h2>路由管理</h2>
            <p>使用 Vue Router 实现每个页面内部的单页面路由导航，提供流畅的用户体验。</p>
          </div>
        </div>
        <div class="feature-card">
          <div class="feature-icon">📊</div>
          <div class="feature-content">
            <h2>状态管理</h2>
            <p>集成 Pinia 进行全局状态管理，支持模块化状态，便于复杂应用的数据流控制。</p>
          </div>
        </div>
        <div class="feature-card">
          <div class="feature-icon">🎨</div>
          <div class="feature-content">
            <h2>UI 组件库</h2>
            <p>使用 Element Plus 提供丰富的组件支持，快速构建美观的用户界面。</p>
          </div>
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
  position: fixed;
  top: 0;
  left: 0;
  right: 0;
  background: rgba(255, 255, 255, 0.72);
  backdrop-filter: saturate(180%) blur(20px);
  -webkit-backdrop-filter: saturate(180%) blur(20px);
  border-bottom: 1px solid rgba(0, 0, 0, 0.04);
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
  letter-spacing: -0.01em;
}

.nav-links {
  display: flex;
  gap: 32px;
}

.nav-link {
  font-size: 14px;
  font-weight: 400;
  color: #1d1d1f;
  text-decoration: none;
  transition: all 0.2s ease;
  opacity: 0.8;
}

.nav-link:hover,
.nav-link.active {
  opacity: 1;
  color: #0066cc;
}

.content {
  max-width: 900px;
  margin: 0 auto;
  padding: 140px 24px 80px;
}

.content h1 {
  font-size: 48px;
  font-weight: 600;
  margin-bottom: 48px;
  text-align: center;
  color: #1d1d1f;
  letter-spacing: -0.02em;
  line-height: 1.1;
}

.feature-list {
  display: flex;
  flex-direction: column;
  gap: 20px;
}

.feature-card {
  display: flex;
  align-items: flex-start;
  gap: 24px;
  background: rgba(255, 255, 255, 0.8);
  backdrop-filter: saturate(180%) blur(20px);
  -webkit-backdrop-filter: saturate(180%) blur(20px);
  padding: 32px;
  border-radius: 24px;
  box-shadow: 
    0 4px 24px rgba(0, 0, 0, 0.04),
    0 1px 2px rgba(0, 0, 0, 0.02);
  transition: all 0.3s cubic-bezier(0.25, 0.1, 0.25, 1);
  border: 1px solid rgba(0, 0, 0, 0.04);
}

.feature-card:hover {
  transform: translateY(-2px);
  box-shadow: 
    0 12px 40px rgba(0, 0, 0, 0.08),
    0 4px 12px rgba(0, 0, 0, 0.04);
}

.feature-icon {
  font-size: 40px;
  flex-shrink: 0;
  width: 56px;
  height: 56px;
  display: flex;
  align-items: center;
  justify-content: center;
  background: rgba(0, 102, 204, 0.06);
  border-radius: 16px;
}

.feature-content {
  flex: 1;
}

.feature-content h2 {
  font-size: 21px;
  font-weight: 600;
  margin-bottom: 8px;
  color: #1d1d1f;
  letter-spacing: -0.01em;
}

.feature-content p {
  font-size: 15px;
  color: #86868b;
  line-height: 1.6;
  font-weight: 400;
}
</style>
