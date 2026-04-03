<template>
  <div class="contact-view">
    <header class="navbar">
      <div class="nav-container">
        <a href="/index.html" class="logo" target="_self">MPA Demo</a>
        <nav class="nav-links">
          <router-link to="/" class="nav-link">关于我们</router-link>
          <router-link to="/team" class="nav-link">团队</router-link>
          <router-link to="/contact" class="nav-link active">联系我们</router-link>
          <router-link to="/faq" class="nav-link">常见问题</router-link>
        </nav>
        <a href="/index.html" class="btn btn-outline" target="_self">返回首页</a>
      </div>
    </header>

    <section class="content">
      <h1>联系我们</h1>
      <div class="contact-container">
        <div class="contact-info">
          <h2>联系方式</h2>
          <div class="info-item">
            <span class="icon">📧</span>
            <p>contact@mpa-demo.com</p>
          </div>
          <div class="info-item">
            <span class="icon">📞</span>
            <p>+86 400-123-4567</p>
          </div>
          <div class="info-item">
            <span class="icon">📍</span>
            <p>中国 · 北京</p>
          </div>
        </div>
        <div class="contact-form">
          <el-form :model="form" label-width="80px">
            <el-form-item label="姓名">
              <el-input v-model="form.name" placeholder="请输入您的姓名" />
            </el-form-item>
            <el-form-item label="邮箱">
              <el-input v-model="form.email" placeholder="请输入您的邮箱" />
            </el-form-item>
            <el-form-item label="消息">
              <el-input
                v-model="form.message"
                type="textarea"
                :rows="4"
                placeholder="请输入您的消息"
              />
            </el-form-item>
            <el-form-item>
              <el-button type="primary" @click="handleSubmit">提交</el-button>
            </el-form-item>
          </el-form>
        </div>
      </div>
    </section>
  </div>
</template>

<script setup>
import { reactive } from 'vue'
import { ElMessage } from 'element-plus'

const form = reactive({
  name: '',
  email: '',
  message: ''
})

const handleSubmit = () => {
  ElMessage.success('消息已发送！')
  Object.assign(form, { name: '', email: '', message: '' })
}
</script>

<style scoped>
.contact-view {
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

.contact-container {
  display: grid;
  grid-template-columns: 1fr 1fr;
  gap: 48px;
  background: #fff;
  padding: 48px;
  border-radius: 18px;
  box-shadow: 0 4px 20px rgba(0, 0, 0, 0.08);
}

.contact-info h2 {
  font-size: 24px;
  font-weight: 600;
  margin-bottom: 24px;
  color: #1d1d1f;
}

.info-item {
  display: flex;
  align-items: center;
  gap: 12px;
  margin-bottom: 16px;
}

.info-item .icon {
  font-size: 24px;
}

.info-item p {
  font-size: 16px;
  color: #1d1d1f;
}

@media (max-width: 768px) {
  .contact-container {
    grid-template-columns: 1fr;
  }
}
</style>
