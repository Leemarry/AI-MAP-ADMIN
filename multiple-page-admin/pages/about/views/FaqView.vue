<template>
  <div class="faq-view">
    <header class="navbar">
      <div class="nav-container">
        <a href="/index.html" class="logo" target="_self">MPA Demo</a>
        <nav class="nav-links">
          <router-link to="/" class="nav-link">关于我们</router-link>
          <router-link to="/team" class="nav-link">团队</router-link>
          <router-link to="/contact" class="nav-link">联系我们</router-link>
          <router-link to="/faq" class="nav-link active">常见问题</router-link>
        </nav>
        <a href="/index.html" class="btn btn-outline" target="_self">返回首页</a>
      </div>
    </header>

    <section class="content">
      <h1>常见问题</h1>
      <div class="faq-list">
        <el-collapse v-model="activeNames" accordion>
          <el-collapse-item title="什么是多页面应用？" name="1">
            <p>多页面应用（MPA）是指应用包含多个独立的 HTML 页面，每个页面都有自己的入口文件。</p>
          </el-collapse-item>
          <el-collapse-item title="与单页面应用相比有什么优势？" name="2">
            <p>多页面应用可以更好地进行 SEO，首次加载速度更快，并且各个页面之间完全隔离。</p>
          </el-collapse-item>
          <el-collapse-item title="如何部署多页面应用？" name="3">
            <p>部署方式与普通静态网站相同，只需要将构建后的文件部署到服务器即可。</p>
          </el-collapse-item>
          <el-collapse-item title="可以使用 TypeScript 吗？" name="4">
            <p>当然可以！Vite 原生支持 TypeScript，只需要按照标准方式配置即可。</p>
          </el-collapse-item>
        </el-collapse>
      </div>
    </section>
  </div>
</template>

<script setup>
import { ref } from 'vue'

const activeNames = ref(['1'])
</script>

<style scoped>
.faq-view {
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
  max-width: 800px;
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

.faq-list {
  background: #fff;
  padding: 32px;
  border-radius: 18px;
  box-shadow: 0 4px 20px rgba(0, 0, 0, 0.08);
}

.faq-list :deep(.el-collapse-item__header) {
  font-size: 16px;
  font-weight: 500;
  color: #1d1d1f;
}

.faq-list :deep(.el-collapse-item__content) {
  font-size: 15px;
  color: #86868b;
  line-height: 1.6;
}
</style>
