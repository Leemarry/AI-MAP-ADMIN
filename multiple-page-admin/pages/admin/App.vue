<template>
  <div v-if="appStore.appLoading" class="loading-container">
    <el-icon class="loading-icon" :size="48">
      <Loading />
    </el-icon>
    <p class="loading-text">加载中...</p>
  </div>
  <el-container v-else class="admin-app">
    <el-aside :width="isCollapse ? '64px' : '240px'" class="sidebar">
      <div class="logo">
        <span v-if="!isCollapse">Admin Panel</span>
        <span v-else>A</span>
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
          <el-icon><House /></el-icon>
          <template #title>仪表盘</template>
        </el-menu-item>
        <el-sub-menu index="users">
          <template #title>
            <el-icon><User /></el-icon>
            <span>用户管理</span>
          </template>
          <el-menu-item index="/users">用户列表</el-menu-item>
          <el-menu-item index="/users/add">添加用户</el-menu-item>
        </el-sub-menu>
        <el-sub-menu index="content">
          <template #title>
            <el-icon><Document /></el-icon>
            <span>内容管理</span>
          </template>
          <el-menu-item index="/articles">文章管理</el-menu-item>
          <el-menu-item index="/categories">分类管理</el-menu-item>
        </el-sub-menu>
        <el-sub-menu index="tools">
          <template #title>
            <el-icon><Tools /></el-icon>
            <span>开发工具</span>
          </template>
          <el-menu-item index="/editor">代码编辑器</el-menu-item>
          <el-menu-item index="/analysis">数据分析</el-menu-item>
        </el-sub-menu>
        <el-sub-menu index="media">
          <template #title>
            <el-icon><Picture /></el-icon>
            <span>媒体管理</span>
          </template>
          <el-menu-item index="/media/video">视频管理</el-menu-item>
          <el-menu-item index="/media/image">图片管理</el-menu-item>
        </el-sub-menu>
        <el-sub-menu index="settings">
          <template #title>
            <el-icon><Setting /></el-icon>
            <span>系统设置</span>
          </template>
          <el-menu-item index="/settings">基本设置</el-menu-item>
          <el-menu-item index="/database-table">数据库表管理</el-menu-item>
        </el-sub-menu>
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
          <el-dropdown>
            <span class="user-info">
              <el-avatar v-if="userStore.userInfo?.avatarUrl" :size="32" :src="userStore.userInfo.avatarUrl" />
              <el-avatar v-else :size="32">{{ displayAvatar }}</el-avatar>
              <span>{{ displayName }}</span>
            </span>
            <template #dropdown>
              <el-dropdown-menu>
                <el-dropdown-item>个人中心</el-dropdown-item>
                <el-dropdown-item @click="handleLogout">退出登录</el-dropdown-item>
              </el-dropdown-menu>
            </template>
          </el-dropdown>
        </div>
      </el-header>
      <el-main class="main-content">
        <router-view />
      </el-main>
    </el-container>
  </el-container>
</template>

<script setup>
import { ref, computed, onMounted, watch } from 'vue'
import { useRoute, useRouter } from 'vue-router'
import { House, User, Document, Tools, Setting, Fold, Expand, Loading, Picture, VideoPlay } from '@element-plus/icons-vue'
import { ElMessage } from 'element-plus'
import { useAppStore, useUserStore } from '../../stores'

const route = useRoute()
const router = useRouter()
const appStore = useAppStore()
const userStore = useUserStore()
const isCollapse = ref(false)
const activeMenu = computed(() => route.path)

const displayName = computed(() => {
  return userStore.userInfo?.nickname || userStore.userInfo?.username || '未登录'
})

const displayAvatar = computed(() => {
  const name = userStore.userInfo?.nickname || userStore.userInfo?.username || ''
  return name.charAt(0).toUpperCase()
})

watch(() => userStore.isLoggingOut, (loggingOut) => {
  if (loggingOut) {
    userStore.resetLogoutState()
  }
})

const toggleCollapse = () => {
  isCollapse.value = !isCollapse.value
}

const handleLogout = () => {
  userStore.logout()
  ElMessage.success('已退出登录')
  window.location.href = '/index.html'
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

.admin-app {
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
  font-size: 18px;
  font-weight: 600;
  color: #fff;
  background: #002140;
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

.user-info {
  display: flex;
  align-items: center;
  gap: 12px;
  cursor: pointer;
  outline: none;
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
