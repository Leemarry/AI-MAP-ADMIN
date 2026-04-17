<template>
  <div v-if="appStore.appLoading" class="loading-container">
    <el-icon class="loading-icon" :size="48">
      <Loading />
    </el-icon>
    <p class="loading-text">加载中...</p>
  </div>
  <el-container v-else class="mapbox-app">
    <el-aside :width="isCollapse ? '64px' : '240px'" class="sidebar">
      <div class="logo">
        <span v-if="!isCollapse">Mapbox AI Tools</span>
        <span v-else>M</span>
      </div>
      <el-menu
        :default-active="activeMenu"
        :collapse="isCollapse"
        :collapse-transition="false"
        router
        background-color="#001529"
        text-color="#fff"
        active-text-color="#1890ff"
      >
        <el-menu-item index="/">
          <el-icon><Picture /></el-icon>
          <template #title>AI 问图</template>
        </el-menu-item>
        <el-sub-menu index="dataManagement">
          <template #title>
            <el-icon><Folder /></el-icon>
            <span>数据管理</span>
          </template>
          <el-menu-item index="/data-annotation">
            <el-icon><Edit /></el-icon>
            <template #title>数据标注</template>
          </el-menu-item>
          <el-menu-item index="/data-management">
            <el-icon><MapLocation /></el-icon>
            <template #title>数据管理</template>
          </el-menu-item>
        </el-sub-menu>
        <el-sub-menu index="routeManagement">
          <template #title>
            <el-icon><Compass /></el-icon>
            <span>航线管理</span>
          </template>
          <el-menu-item index="/geojson-route">
            <el-icon><Position /></el-icon>
            <template #title>GeoJSON 航线</template>
          </el-menu-item>
          <el-menu-item index="/kmz-route">
            <el-icon><Position /></el-icon>
            <template #title>KMZ 航线</template>
          </el-menu-item>
        </el-sub-menu>
        <el-menu-item index="/markers">
          <el-icon><Location /></el-icon>
          <template #title>沙盒模拟</template>
        </el-menu-item>
        <el-menu-item index="/draw">
          <el-icon><Document /></el-icon>
          <template #title>文档预览</template>
        </el-menu-item>
        <el-menu-item index="/editor">
          <el-icon><Tools /></el-icon>
          <template #title>地图工具</template>
        </el-menu-item>
      </el-menu>
    </el-aside>
    <el-container class="main-container">
      <el-header class="header">
        <div class="header-left">
          <div class="collapse-btn" @click="toggleCollapse">
            <el-icon v-if="isCollapse"><Expand /></el-icon>
            <el-icon v-else><Fold /></el-icon>
          </div>
          <a href="/index.html" class="back-link" target="_self">← 返回首页</a>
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
import { ref, computed } from 'vue'
import { useRoute } from 'vue-router'
import { Picture, Location, Document, Tools, Fold, Expand, Loading, MapLocation, Edit, Folder, Compass, Position } from '@element-plus/icons-vue'
import { useAppStore } from '../../stores'

const route = useRoute()
const appStore = useAppStore()
const isCollapse = ref(false)
const activeMenu = computed(() => route.path)

const toggleCollapse = () => {
  isCollapse.value = !isCollapse.value
}
</script>

<style scoped>
.loading-container {
  width: 100%;
  height: 100vh;
  display: flex;
  flex-direction: column;
  align-items: center;
  justify-content: center;
  background: #f0f2f5;
}

.loading-icon {
  color: #1890ff;
  animation: spin 1s linear infinite;
}

.loading-text {
  margin-top: 16px;
  color: #606266;
  font-size: 14px;
}

@keyframes spin {
  from {
    transform: rotate(0deg);
  }
  to {
    transform: rotate(360deg);
  }
}

.mapbox-app {
  height: 100vh;
}

.sidebar {
  background: #001529;
  overflow: hidden;
  transition: width 0.3s ease;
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
  transition: all 0.3s ease;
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

.header-left {
  display: flex;
  align-items: center;
  gap: 16px;
}

.collapse-btn {
  cursor: pointer;
  font-size: 20px;
  color: #1d1d1f;
  display: flex;
  align-items: center;
  justify-content: center;
  width: 32px;
  height: 32px;
  border-radius: 4px;
  transition: all 0.2s;
}

.collapse-btn:hover {
  background: #f5f5f7;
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
