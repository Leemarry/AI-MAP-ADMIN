<template>
  <el-container class="mapbox-app">
    <el-aside width="240px" class="sidebar">
      <div class="logo">Mapbox AI Tools</div>
      <el-menu
        :default-active="activeMenu"
        router
        background-color="#001529"
        text-color="#fff"
        active-text-color="#1890ff"
      >
        <el-menu-item index="/">
          <el-icon><Picture /></el-icon>
          <span>AI 问图</span>
        </el-menu-item>
        <el-menu-item index="/markers">
          <el-icon><Location /></el-icon>
          <span>沙盒模拟</span>
        </el-menu-item>
        <el-menu-item index="/draw">
          <el-icon><Document /></el-icon>
          <span>文档预览</span>
        </el-menu-item>
        <el-menu-item index="/editor">
          <el-icon><Tools /></el-icon>
          <span>地图工具</span>
        </el-menu-item>
      </el-menu>
    </el-aside>
    <el-container class="main-container">
      <el-header class="header">
        <div class="header-left">
          <a href="/index.html" class="back-link">← 返回首页</a>
        </div>
        <div class="header-right">
          <span class="title">Mapbox 地图 AI 工具</span>
        </div>
      </el-header>
      <el-main class="main-content">
        <router-view />
      </el-main>
    </el-container>
  </el-container>
</template>

<script setup>
import { computed } from 'vue'
import { useRoute } from 'vue-router'
import { Picture, Location, Document, Tools } from '@element-plus/icons-vue'

const route = useRoute()
const activeMenu = computed(() => route.path)
</script>

<style scoped>
.mapbox-app {
  height: 100vh;
}

.sidebar {
  background: #001529;
  overflow: hidden;
}

.logo {
  height: 64px;
  line-height: 64px;
  text-align: center;
  font-size: 16px;
  font-weight: 600;
  color: #fff;
  background: #002140;
  padding: 0 12px;
}

.main-container {
  display: flex;
  flex-direction: column;
}

.header {
  background: #fff;
  border-bottom: 1px solid #e8e8e8;
  display: flex;
  justify-content: space-between;
  align-items: center;
  padding: 0 24px;
}

.back-link {
  color: #1890ff;
  text-decoration: none;
  font-size: 14px;
}

.back-link:hover {
  text-decoration: underline;
}

.title {
  font-size: 18px;
  font-weight: 600;
  color: #1d1d1f;
}

.main-content {
  background: #f0f2f5;
  padding: 24px;
  overflow-y: auto;
}

:deep(.el-menu) {
  border-right: none;
}
</style>
