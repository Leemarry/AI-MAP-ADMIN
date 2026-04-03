<template>
  <div class="team-view">
    <header class="navbar">
      <div class="nav-container">
        <a href="/index.html" class="logo" target="_self">MPA Demo</a>
        <nav class="nav-links">
          <router-link to="/" class="nav-link">关于我们</router-link>
          <router-link to="/team" class="nav-link active">团队</router-link>
          <router-link to="/contact" class="nav-link">联系我们</router-link>
          <router-link to="/faq" class="nav-link">常见问题</router-link>
        </nav>
        <a href="/index.html" class="btn btn-outline" target="_self">返回首页</a>
      </div>
    </header>

    <section class="content">
      <h1>我们的团队</h1>
      <div class="team-grid">
        <div class="team-card">
          <div class="avatar">👨‍💻</div>
          <h3>张三</h3>
          <p class="role">前端架构师</p>
          <p class="desc">10年前端开发经验，专注于 Vue 生态</p>
        </div>
        <div class="team-card">
          <div class="avatar">👩‍💻</div>
          <h3>李四</h3>
          <p class="role">全栈开发</p>
          <p class="desc">Node.js 专家，热爱开源</p>
        </div>
        <div class="team-card">
          <div class="avatar">👨‍🎨</div>
          <h3>王五</h3>
          <p class="role">UI/UX 设计师</p>
          <p class="desc">追求极致用户体验的设计师</p>
        </div>
        <div class="team-card">
          <div class="avatar">👩‍🔬</div>
          <h3>赵六</h3>
          <p class="role">测试工程师</p>
          <p class="desc">注重细节，保证产品质量</p>
        </div>
      </div>
    </section>
  </div>
</template>

<script setup>
</script>

<style scoped>
.team-view {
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

.content {
  max-width: 1000px;
  margin: 0 auto;
  padding: 80px 24px;
}

.content h1 {
  font-size: 48px;
  font-weight: 600;
  text-align: center;
  margin-bottom: 48px;
  color: #1d1d1f;
}

.team-grid {
  display: grid;
  grid-template-columns: repeat(auto-fit, minmax(220px, 1fr));
  gap: 24px;
}

.team-card {
  background: #fff;
  padding: 32px 24px;
  border-radius: 18px;
  box-shadow: 0 4px 20px rgba(0, 0, 0, 0.08);
  text-align: center;
  transition: transform 0.3s;
}

.team-card:hover {
  transform: translateY(-4px);
}

.avatar {
  font-size: 64px;
  margin-bottom: 16px;
}

.team-card h3 {
  font-size: 20px;
  font-weight: 600;
  margin-bottom: 4px;
  color: #1d1d1f;
}

.role {
  font-size: 14px;
  color: #86868b;
  margin-bottom: 12px;
}

.desc {
  font-size: 14px;
  color: #1d1d1f;
  line-height: 1.5;
}
</style>
