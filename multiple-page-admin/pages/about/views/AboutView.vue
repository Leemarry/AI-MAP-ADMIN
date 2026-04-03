<template>
  <div class="about-view">
    <header class="navbar">
      <div class="nav-container">
        <a href="/index.html" class="logo" target="_self">MPA Demo</a>
        <nav class="nav-links">
          <router-link to="/" class="nav-link active">关于我们</router-link>
          <router-link to="/team" class="nav-link">团队</router-link>
          <router-link to="/contact" class="nav-link">联系我们</router-link>
          <router-link to="/faq" class="nav-link">常见问题</router-link>
        </nav>
        <a href="/index.html" class="btn btn-outline" target="_self">返回首页</a>
      </div>
    </header>

    <section class="hero">
      <div class="hero-content">
        <h1>关于我们</h1>
        <p>致力于构建优秀的多页面应用解决方案</p>
      </div>
    </section>

    <section class="story">
      <div class="story-container">
        <div class="story-content">
          <h2>我们的故事</h2>
          <p>我们是一群热爱前端技术的开发者，致力于为开发者提供简单、高效的多页面应用架构方案。</p>
          <p>基于 Vue 3 和 Vite，我们的方案既保留了多页面应用的优势，又融合了单页面应用的开发体验。</p>
        </div>
      </div>
    </section>
  </div>
</template>

<script setup>
</script>

<style scoped>
.about-view {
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
  text-decoration: none;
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

.btn {
  padding: 8px 20px;
  border-radius: 980px;
  font-size: 14px;
  font-weight: 400;
  border: 1px solid #0071e3;
  color: #0071e3;
  background: transparent;
  text-decoration: none;
  transition: all 0.2s;
}

.btn:hover {
  background: #0071e3;
  color: #fff;
}

.hero {
  padding: 120px 24px 80px;
  text-align: center;
}

.hero h1 {
  font-size: 56px;
  font-weight: 600;
  margin-bottom: 16px;
  color: #1d1d1f;
}

.hero p {
  font-size: 24px;
  color: #86868b;
}

.story {
  padding: 80px 24px;
}

.story-container {
  max-width: 800px;
  margin: 0 auto;
}

.story-content h2 {
  font-size: 32px;
  font-weight: 600;
  margin-bottom: 24px;
  color: #1d1d1f;
}

.story-content p {
  font-size: 17px;
  line-height: 1.7;
  color: #1d1d1f;
  margin-bottom: 16px;
}
</style>
