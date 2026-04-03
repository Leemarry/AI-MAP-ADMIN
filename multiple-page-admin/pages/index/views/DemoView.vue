<template>
  <div class="demo-view">
    <header class="navbar">
      <div class="nav-container">
        <div class="logo">MPA Demo</div>
        <nav class="nav-links">
          <router-link to="/" class="nav-link">首页</router-link>
          <router-link to="/features" class="nav-link">功能</router-link>
          <router-link to="/demo" class="nav-link active">演示</router-link>
        </nav>
      </div>
    </header>

    <section class="content">
      <h1>代码演示</h1>
      
      <div class="demo-card">
        <h2>Pinia 状态管理</h2>
        <div class="counter-demo">
          <p>计数: {{ counterStore.count }}</p>
          <div class="counter-buttons">
            <button class="btn btn-outline" @click="counterStore.decrement">-</button>
            <button class="btn btn-primary" @click="counterStore.increment">+</button>
          </div>
        </div>
      </div>

      <div class="demo-card">
        <h2>页面跳转</h2>
        <div class="link-buttons">
          <a href="/about.html" class="btn btn-secondary" target="_self">关于页面</a>
          <a href="/admin.html" class="btn btn-secondary" target="_self">后台管理</a>
          <a href="/mapbox.html" class="btn btn-secondary" target="_self">地图页面</a>
        </div>
      </div>
    </section>
  </div>
</template>

<script setup>
import { useCounterStore } from '../stores/counter'

const counterStore = useCounterStore()
</script>

<style scoped>
.demo-view {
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

.demo-card {
  background: #fff;
  padding: 32px;
  border-radius: 18px;
  box-shadow: 0 4px 20px rgba(0, 0, 0, 0.08);
  margin-bottom: 24px;
}

.demo-card h2 {
  font-size: 24px;
  font-weight: 600;
  margin-bottom: 24px;
  color: #1d1d1f;
}

.counter-demo {
  text-align: center;
}

.counter-demo p {
  font-size: 32px;
  font-weight: 600;
  margin-bottom: 24px;
  color: #1d1d1f;
}

.counter-buttons {
  display: flex;
  gap: 16px;
  justify-content: center;
}

.link-buttons {
  display: flex;
  gap: 16px;
  flex-wrap: wrap;
  justify-content: center;
}

.btn {
  padding: 12px 24px;
  border-radius: 980px;
  font-size: 15px;
  font-weight: 400;
  border: none;
  cursor: pointer;
  transition: all 0.2s;
  text-decoration: none;
  display: inline-block;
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
</style>
