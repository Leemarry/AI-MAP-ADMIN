<template>
  <div class="home-view">
    <header class="navbar">
      <div class="nav-container">
        <div class="logo">MPA Demo</div>
        <nav class="nav-links">
          <router-link to="/" class="nav-link active">首页</router-link>
          <router-link to="/features" class="nav-link">功能</router-link>
          <router-link to="/demo" class="nav-link">演示</router-link>
        </nav>
      </div>
    </header>

    <section class="hero">
      <div class="hero-content">
        <h1 class="hero-title">多页面应用架构</h1>
        <p class="hero-subtitle">基于 Vue 3 + Vite 的现代多页面应用解决方案</p>
        <div class="hero-buttons">
          <a href="/about.html" class="btn btn-primary" target="_self">了解更多</a>
          <button class="btn btn-secondary" @click="navigateToAdmin">后台管理</button>
          <button class="btn btn-outline" @click="navigateToMapbox">地图功能</button>
        </div>
      </div>
    </section>

    <section class="features">
      <div class="features-container">
        <div class="feature-card">
          <div class="feature-icon">🚀</div>
          <h3>快速开发</h3>
          <p>基于 Vite 构建，享受极速的开发体验</p>
        </div>
        <div class="feature-card">
          <div class="feature-icon">🎯</div>
          <h3>模块化设计</h3>
          <p>独立的页面模块，便于维护和扩展</p>
        </div>
        <div class="feature-card">
          <div class="feature-icon">🔧</div>
          <h3>完整工具链</h3>
          <p>Vue Router + Pinia + Element Plus 完美集成</p>
        </div>
      </div>
    </section>
  </div>
</template>

<script setup>
const navigateToAdmin = () => {
  window.location.href = '/admin.html'
}

const navigateToMapbox = () => {
  window.location.href = '/mapbox.html'
}
</script>

<style scoped>
.home-view {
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

.hero {
  padding: 120px 24px 80px;
  text-align: center;
}

.hero-content {
  max-width: 800px;
  margin: 0 auto;
}

.hero-title {
  font-size: 56px;
  font-weight: 600;
  letter-spacing: -0.01em;
  margin-bottom: 16px;
  color: #1d1d1f;
}

.hero-subtitle {
  font-size: 24px;
  color: #86868b;
  margin-bottom: 48px;
  line-height: 1.5;
}

.hero-buttons {
  display: flex;
  gap: 16px;
  justify-content: center;
  flex-wrap: wrap;
}

.btn {
  padding: 12px 24px;
  border-radius: 980px;
  font-size: 15px;
  font-weight: 400;
  text-decoration: none;
  transition: all 0.2s;
  cursor: pointer;
}

.btn-primary {
  background: #0071e3;
  color: #fff;
}

.btn-primary:hover {
  background: #0077ed;
}

.btn-secondary {
  background: #1d1d1f;
  color: #fff;
}

.btn-secondary:hover {
  background: #424245;
}

.btn-outline {
  border: 1px solid #0071e3;
  color: #0071e3;
  background: transparent;
}

.btn-outline:hover {
  background: #0071e3;
  color: #fff;
}

.features {
  padding: 80px 24px;
}

.features-container {
  max-width: 1200px;
  margin: 0 auto;
  display: grid;
  grid-template-columns: repeat(auto-fit, minmax(280px, 1fr));
  gap: 32px;
}

.feature-card {
  background: #fff;
  padding: 40px 32px;
  border-radius: 18px;
  box-shadow: 0 4px 20px rgba(0, 0, 0, 0.08);
  text-align: center;
  transition: transform 0.3s;
}

.feature-card:hover {
  transform: translateY(-4px);
}

.feature-icon {
  font-size: 48px;
  margin-bottom: 16px;
}

.feature-card h3 {
  font-size: 22px;
  font-weight: 600;
  margin-bottom: 8px;
  color: #1d1d1f;
}

.feature-card p {
  font-size: 15px;
  color: #86868b;
  line-height: 1.6;
}
</style>
