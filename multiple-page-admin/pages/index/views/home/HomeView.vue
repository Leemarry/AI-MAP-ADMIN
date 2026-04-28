<template>
  <div class="home-view">
    <header class="navbar">
      <div class="nav-container">
        <div class="logo">MPA Demo</div>
        <nav class="nav-links">
          <router-link to="/" class="nav-link active">首页</router-link>
          <router-link to="/features" class="nav-link">功能</router-link>
          <router-link to="/chat" class="nav-link">对话</router-link>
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
          <div class="feature-icon">
            <i class="fa-solid fa-rocket"></i>
          </div>
          <h3>快速开发</h3>
          <p>基于 Vite 构建，享受极速的开发体验</p>
        </div>
        <div class="feature-card">
          <div class="feature-icon">
            <i class="fa-solid fa-bullseye"></i>
          </div>
          <h3>模块化设计</h3>
          <p>独立的页面模块，便于维护和扩展</p>
        </div>
        <div class="feature-card">
          <div class="feature-icon">
            <i class="fa-solid fa-screwdriver-wrench"></i>
          </div>
          <h3>完整工具链</h3>
          <p>Vue Router + Pinia + Element Plus 完美集成</p>
        </div>
      </div>
    </section>
  </div>
</template>

<script setup>
const tokenKey = import.meta.env.VITE_USER_TOKEN_KEY
const ssoLoginUrl = import.meta.env.VITE_SSO_LOGIN_URL

const navigateToAdmin = () => {
  const token = localStorage.getItem(tokenKey)
  if (!token) {
    const redirect = encodeURIComponent(window.location.origin + '/admin.html')
    const hashIndex = ssoLoginUrl.indexOf('#')
    let redirectUrl
    if (hashIndex !== -1) {
      const base = ssoLoginUrl.substring(0, hashIndex)
      const hash = ssoLoginUrl.substring(hashIndex)
      const separator = base.includes('?') ? '&' : '?'
      redirectUrl = `${base}${separator}redirect=${redirect}${hash}`
    } else {
      const separator = ssoLoginUrl.includes('?') ? '&' : '?'
      redirectUrl = `${ssoLoginUrl}${separator}redirect=${redirect}`
    }
    window.location.href = redirectUrl
    return
  }
  window.location.href = '/admin.html'
}

const navigateToMapbox = () => {
  const token = localStorage.getItem(tokenKey)
  if (!token) {
    const redirect = encodeURIComponent(window.location.origin + '/mapbox.html')
    const hashIndex = ssoLoginUrl.indexOf('#')
    let redirectUrl
    if (hashIndex !== -1) {
      const base = ssoLoginUrl.substring(0, hashIndex)
      const hash = ssoLoginUrl.substring(hashIndex)
      const separator = base.includes('?') ? '&' : '?'
      redirectUrl = `${base}${separator}redirect=${redirect}${hash}`
    } else {
      const separator = ssoLoginUrl.includes('?') ? '&' : '?'
      redirectUrl = `${ssoLoginUrl}${separator}redirect=${redirect}`
    }
    window.location.href = redirectUrl
    return
  }
  window.location.href = '/mapbox.html'
}
</script>

<style scoped>
.home-view {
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

.hero {
  padding: 160px 24px 100px;
  text-align: center;
}

.hero-content {
  max-width: 800px;
  margin: 0 auto;
}

.hero-title {
  font-size: 56px;
  font-weight: 600;
  letter-spacing: -0.02em;
  margin-bottom: 16px;
  color: #1d1d1f;
  line-height: 1.1;
}

.hero-subtitle {
  font-size: 24px;
  color: #86868b;
  margin-bottom: 48px;
  line-height: 1.5;
  font-weight: 400;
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
  font-weight: 500;
  text-decoration: none;
  transition: all 0.25s cubic-bezier(0.25, 0.1, 0.25, 1);
  cursor: pointer;
  border: none;
  letter-spacing: -0.01em;
}

.btn-primary {
  background: #0066cc;
  color: #fff;
  box-shadow: 0 4px 12px rgba(0, 102, 204, 0.25);
}

.btn-primary:hover {
  background: #0077ed;
  transform: scale(1.02);
  box-shadow: 0 6px 16px rgba(0, 102, 204, 0.3);
}

.btn-primary:active {
  transform: scale(0.98);
}

.btn-secondary {
  background: #1d1d1f;
  color: #fff;
  box-shadow: 0 4px 12px rgba(0, 0, 0, 0.15);
}

.btn-secondary:hover {
  background: #424245;
  transform: scale(1.02);
  box-shadow: 0 6px 16px rgba(0, 0, 0, 0.2);
}

.btn-secondary:active {
  transform: scale(0.98);
}

.btn-outline {
  border: 1.5px solid #0066cc;
  color: #0066cc;
  background: transparent;
}

.btn-outline:hover {
  background: #0066cc;
  color: #fff;
  transform: scale(1.02);
}

.btn-outline:active {
  transform: scale(0.98);
}

.features {
  padding: 80px 24px;
}

.features-container {
  max-width: 1200px;
  margin: 0 auto;
  display: grid;
  grid-template-columns: repeat(auto-fit, minmax(280px, 1fr));
  gap: 24px;
}

.feature-card {
  background: rgba(255, 255, 255, 0.8);
  backdrop-filter: saturate(180%) blur(20px);
  -webkit-backdrop-filter: saturate(180%) blur(20px);
  padding: 40px 32px;
  border-radius: 24px;
  box-shadow: 
    0 4px 24px rgba(0, 0, 0, 0.04),
    0 1px 2px rgba(0, 0, 0, 0.02);
  text-align: center;
  transition: all 0.3s cubic-bezier(0.25, 0.1, 0.25, 1);
  border: 1px solid rgba(0, 0, 0, 0.04);
}

.feature-card:hover {
  transform: translateY(-4px);
  box-shadow: 
    0 12px 40px rgba(0, 0, 0, 0.08),
    0 4px 12px rgba(0, 0, 0, 0.04);
}

.feature-icon {
  font-size: 48px;
  margin-bottom: 20px;
  display: block;
}

.feature-card h3 {
  font-size: 21px;
  font-weight: 600;
  margin-bottom: 8px;
  color: #1d1d1f;
  letter-spacing: -0.01em;
}

.feature-card p {
  font-size: 15px;
  color: #86868b;
  line-height: 1.5;
  font-weight: 400;
}
</style>
