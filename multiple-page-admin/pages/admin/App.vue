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
      <div class="menu-scroll-wrapper">
        <el-menu
          :default-active="activeMenu"
          :collapse="isCollapse"
          :collapse-transition="false"
          router
          class="sidebar-menu"
        >
          <template v-for="menu in menuList" :key="menu.id">
            <el-menu-item v-if="menu.menuType === 2 && (!menu.children || menu.children.length === 0)" :index="menu.path || '/'">
              <i class="fa-solid" :class="getMenuIcon(menu)"></i>
              <template #title>{{ menu.menuName }}</template>
            </el-menu-item>
            <el-sub-menu v-else-if="menu.menuType === 1 && menu.children && menu.children.length > 0" :index="String(menu.id)">
              <template #title>
                <i class="fa-solid" :class="getMenuIcon(menu)"></i>
                <span>{{ menu.menuName }}</span>
              </template>
              <el-menu-item v-for="child in menu.children" :key="child.id" :index="child.path || '/'">
                <template v-if="child.icon"><i class="fa-solid" :class="getMenuIcon(child)" style="margin-right: 6px"></i></template>
                {{ child.menuName }}
              </el-menu-item>
            </el-sub-menu>
          </template>
        </el-menu>
      </div>
      <div class="sidebar-footer">
        <a :href="chatUrl" target="_blank" class="ai-assist-card" :class="{ 'is-collapsed': isCollapse }">
          <template v-if="!isCollapse">
            <div class="card-icon-wrap">
              <i class="fa-solid fa-robot"></i>
            </div>
            <div class="card-body">
              <p class="card-title">AI 智能助手</p>
              <p class="card-desc">有问题尽管问我</p>
            </div>
            <div class="card-action">
              <span>去聊聊</span>
              <i class="fa-solid fa-arrow-up-right-from-square"></i>
            </div>
          </template>
          <template v-else>
            <i class="fa-solid fa-robot card-icon-only"></i>
            <span class="card-tooltip">AI 助手</span>
          </template>
        </a>
      </div>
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
import TabBar from './components/TabBar.vue'
import { menuApi } from '@admin/api/menu'

const route = useRoute()
const appStore = useAppStore()
const isCollapse = ref(false)
const activeMenu = computed(() => route.path)
const chatUrl = computed(() => {
  const origin = window.location.origin
  return `${origin}/index.html#/chat`
})

const menuList = ref([])
const iconMap = {
  'DASHBOARD': 'fa-gauge-high',
  'SYSTEM': 'fa-gear',
  'USER_MANAGE': 'fa-users',
  'ROLE_MANAGE': 'fa-user-shield',
  'COMPANY_MANAGE': 'fa-building',
  'MENU_MANAGE': 'fa-bars',
  'CONTENT': 'fa-file-lines',
  'ARTICLE_MANAGE': 'fa-newspaper',
  'CATEGORY_MANAGE': 'fa-tags',
  'MEDIA': 'fa-photo-film',
  'VIDEO_MANAGE': 'fa-video',
  'IMAGE_MANAGE': 'fa-image',
  'TOOLS': 'fa-screwdriver-wrench',
  'EDITOR': 'fa-code',
  'ANALYSIS': 'fa-chart-line',
  'DATABASE_TABLE': 'fa-database',
  'FILES': 'fa-folder-open',
  'AGENTS': 'fa-robot',
  'PROJECTS': 'fa-diagram-project',
  'TEAM': 'fa-user-group'
}

const fetchUserMenus = async () => {
  try {
    const res = await menuApi.getUserMenus()
    menuList.value = res.data || []
  } catch (e) {
    console.error('获取用户菜单失败', e)
    menuList.value = getDefaultMenus()
  }
}

const getDefaultMenus = () => {
  return [
    { id: 1, menuName: '仪表盘', menuCode: 'DASHBOARD', path: '/', menuType: 2, icon: 'fa-gauge-high', children: [] }
  ]
}

const getMenuIcon = (menu) => {
  if (menu.icon) return menu.icon
  return iconMap[menu.menuCode] || 'fa-circle'
}

const toggleCollapse = () => {
  isCollapse.value = !isCollapse.value
}

fetchUserMenus()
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
  display: flex;
  flex-direction: column;
}

.logo {
  height: $header-height;
  display: flex;
  align-items: center;
  padding: 0 20px;
  gap: 12px;
  border-bottom: 1px solid var(--border-card);
  transition: all 0.3s ease;
  flex-shrink: 0;
}

.logo-text {
  font-size: 16px;
  font-weight: 600;
  color: var(--text-primary);
  white-space: nowrap;
  letter-spacing: -0.01em;
}

.menu-scroll-wrapper {
  flex: 1;
  overflow-y: auto;
  overflow-x: hidden;
  padding: 8px;

  &::-webkit-scrollbar {
    width: 6px;
  }

  &::-webkit-scrollbar-track {
    background: transparent;
  }

  &::-webkit-scrollbar-thumb {
    background: var(--text-muted);
    border-radius: 9999px;
    opacity: 0.5;
    transition: background 0.2s ease;

    &:hover {
      background: var(--text-secondary);
    }
  }
}

.sidebar-menu {
  border-right: none;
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

.sidebar-footer {
  padding: 12px;
  flex-shrink: 0;
  border-top: 1px solid var(--border-card);
}

.ai-assist-card {
  display: block;
  background: linear-gradient(135deg, var(--color-primary) 0%, #a78bfa 100%);
  border-radius: 12px;
  padding: 14px 16px;
  text-decoration: none;
  color: #ffffff;
  transition: all 0.25s ease;
  position: relative;
  overflow: hidden;

  &::before {
    content: '';
    position: absolute;
    top: -50%;
    right: -50%;
    width: 100%;
    height: 100%;
    background: radial-gradient(circle, rgba(255,255,255,0.15) 0%, transparent 70%);
    pointer-events: none;
  }

  &:hover {
    transform: translateY(-2px);
    box-shadow: 0 8px 20px rgba(124, 58, 237, 0.35);

    .card-action i {
      transform: translateX(4px);
    }
  }

  &.is-collapsed {
    display: flex;
    flex-direction: column;
    align-items: center;
    padding: 12px 8px;
    border-radius: 10px;
    position: relative;

    .card-icon-only {
      font-size: 18px;
      color: #ffffff;
    }

    .card-tooltip {
      display: none;
      position: absolute;
      left: calc(100% + 12px);
      top: 50%;
      transform: translateY(-50%);
      background: var(--bg-card);
      color: var(--text-primary);
      font-size: 12px;
      padding: 6px 10px;
      border-radius: 6px;
      white-space: nowrap;
      box-shadow: var(--shadow-md);
      border: 1px solid var(--border-card);
      z-index: 100;
    }

    &:hover .card-tooltip {
      display: block;
    }
  }
}

.card-icon-wrap {
  width: 32px;
  height: 32px;
  background: rgba(255, 255, 255, 0.2);
  border-radius: 8px;
  display: flex;
  align-items: center;
  justify-content: center;
  margin-bottom: 10px;

  i {
    font-size: 16px;
    color: #ffffff;
  }
}

.card-body {
  margin-bottom: 10px;
}

.card-title {
  font-size: 13px;
  font-weight: 600;
  margin-bottom: 2px;
  line-height: 1.3;
}

.card-desc {
  font-size: 11px;
  opacity: 0.85;
  line-height: 1.3;
}

.card-action {
  display: flex;
  align-items: center;
  gap: 4px;
  font-size: 12px;
  font-weight: 500;
  background: rgba(255, 255, 255, 0.2);
  border-radius: 6px;
  padding: 5px 10px;
  width: fit-content;

  i {
    font-size: 10px;
    transition: transform 0.2s ease;
  }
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
