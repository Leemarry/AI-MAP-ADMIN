<template>
  <div v-if="appStore.appLoading" class="loading-container">
    <i class="fa-solid fa-spinner fa-spin fa-2x" style="color: var(--color-primary)"></i>
    <p class="loading-text">加载中...</p>
  </div>
  <el-container v-else class="admin-app">
    <el-aside :width="isCollapse ? '64px' : '240px'" class="sidebar">
      <div class="logo">
        <i class="fa-solid fa-cube" style="color: var(--color-primary); font-size: 20px"></i>
        <span v-if="!isCollapse" class="logo-text">AI Platform</span>
      </div>
      <el-menu
        :default-active="activeMenu"
        :collapse="isCollapse"
        :collapse-transition="false"
        router
        class="sidebar-menu"
      >
        <el-menu-item index="/">
          <i class="fa-solid fa-gauge-high"></i>
          <template #title>仪表盘</template>
        </el-menu-item>

        <el-menu-item index="/agents">
          <i class="fa-solid fa-robot"></i>
          <template #title>智能体管理</template>
        </el-menu-item>

        <el-menu-item index="/projects">
          <i class="fa-solid fa-diagram-project"></i>
          <template #title>项目管理</template>
        </el-menu-item>

        <el-sub-menu index="content">
          <template #title>
            <i class="fa-solid fa-file-lines"></i>
            <span>内容管理</span>
          </template>
          <el-menu-item index="/articles">文章管理</el-menu-item>
          <el-menu-item index="/categories">分类管理</el-menu-item>
        </el-sub-menu>

        <el-sub-menu index="users">
          <template #title>
            <i class="fa-solid fa-users"></i>
            <span>用户管理</span>
          </template>
          <el-menu-item index="/users">用户列表</el-menu-item>
          <el-menu-item index="/users/add">添加用户</el-menu-item>
        </el-sub-menu>

        <el-menu-item index="/team">
          <i class="fa-solid fa-user-group"></i>
          <template #title>团队管理</template>
        </el-menu-item>

        <el-menu-item index="/files">
          <i class="fa-solid fa-folder-open"></i>
          <template #title>文件管理</template>
        </el-menu-item>

        <el-sub-menu index="media">
          <template #title>
            <i class="fa-solid fa-photo-film"></i>
            <span>媒体管理</span>
          </template>
          <el-menu-item index="/media/video">视频管理</el-menu-item>
          <el-menu-item index="/media/image">图片管理</el-menu-item>
        </el-sub-menu>

        <el-sub-menu index="tools">
          <template #title>
            <i class="fa-solid fa-screwdriver-wrench"></i>
            <span>开发工具</span>
          </template>
          <el-menu-item index="/editor">代码编辑器</el-menu-item>
          <el-menu-item index="/analysis">数据分析</el-menu-item>
        </el-sub-menu>

        <el-sub-menu index="settings">
          <template #title>
            <i class="fa-solid fa-gear"></i>
            <span>系统设置</span>
          </template>
          <el-menu-item index="/settings">基本设置</el-menu-item>
          <el-menu-item index="/database-table">数据库表管理</el-menu-item>
        </el-sub-menu>
      </el-menu>
    </el-aside>
    <el-container class="main-container">
      <AdminHeader :is-collapse="isCollapse" @toggle-collapse="toggleCollapse" />
      <TabBar />
      <el-main class="main-content">
        <router-view />
      </el-main>
    </el-container>
  </el-container>
</template>

<script setup>
import { ref, computed } from 'vue'
import { useRoute } from 'vue-router'
import { useAppStore } from '../../stores'
import AdminHeader from './components/AdminHeader.vue'

const route = useRoute()
const appStore = useAppStore()
const isCollapse = ref(false)
const activeMenu = computed(() => route.path)

const toggleCollapse = () => {
  isCollapse.value = !isCollapse.value
}
</script>

<style scoped lang="scss">
.loading-container {
  width: 100%;
  height: 100vh;
  display: flex;
  flex-direction: column;
  align-items: center;
  justify-content: center;
  background: var(--bg-background);
  gap: 16px;
}

.loading-text {
  color: var(--text-secondary);
  font-size: 14px;
}

.admin-app {
  height: 100vh;
}

.sidebar {
  background: var(--bg-sidebar);
  border-right: 1px solid var(--border-card);
  overflow: hidden;
  transition: width 0.3s cubic-bezier(0.4, 0, 0.2, 1);
}

.logo {
  height: $header-height;
  display: flex;
  align-items: center;
  padding: 0 20px;
  gap: 12px;
  border-bottom: 1px solid var(--border-card);
  transition: all 0.3s ease;
}

.logo-text {
  font-size: 16px;
  font-weight: 600;
  color: var(--text-primary);
  white-space: nowrap;
  letter-spacing: -0.01em;
}

.sidebar-menu {
  border-right: none;
  padding: 8px;
}

.sidebar-menu :deep(.el-menu-item) {
  border-radius: 8px;
  margin-bottom: 2px;
  color: var(--text-secondary);
  transition: all 0.2s ease;
}

.sidebar-menu :deep(.el-menu-item:hover) {
  background: var(--bg-hover);
  color: var(--text-primary);
}

.sidebar-menu :deep(.el-menu-item.is-active) {
  background: var(--color-primary);
  color: #ffffff;
}

.sidebar-menu :deep(.el-menu-item i) {
  font-size: 16px;
  width: 24px;
  text-align: center;
}

.sidebar-menu :deep(.el-sub-menu__title) {
  border-radius: 8px;
  margin-bottom: 2px;
  color: var(--text-secondary);
  transition: all 0.2s ease;
}

.sidebar-menu :deep(.el-sub-menu__title:hover) {
  background: var(--bg-hover);
  color: var(--text-primary);
}

.sidebar-menu :deep(.el-sub-menu__title i) {
  font-size: 16px;
  width: 24px;
  text-align: center;
}

.sidebar-menu :deep(.el-sub-menu .el-menu-item) {
  padding-left: 48px !important;
}

.main-container {
  display: flex;
  flex-direction: column;
}

.main-content {
  background: var(--bg-background);
  padding: 24px;
  overflow-y: auto;
}

:deep(.el-menu) {
  border-right: none;
}
</style>
