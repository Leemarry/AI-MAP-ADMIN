<template>
  <div class="tab-bar">
    <div class="tabs-wrapper">
      <div
        v-for="tab in tabs"
        :key="tab.path"
        class="tab-item"
        :class="{ active: tab.path === activePath }"
        @click="switchTab(tab)"
      >
        <i :class="tab.icon" class="tab-icon"></i>
        <span class="tab-title">{{ tab.title }}</span>
        <i
          v-if="tab.path !== '/'"
          class="fa-solid fa-xmark tab-close"
          @click.stop="closeTab(tab)"
        ></i>
      </div>
    </div>
  </div>
</template>

<script setup>
import { ref, computed, watch } from 'vue'
import { useRoute, useRouter } from 'vue-router'

const route = useRoute()
const router = useRouter()
const activePath = computed(() => route.path)

const tabs = ref([
  { path: '/', title: '仪表盘', icon: 'fa-solid fa-gauge-high', closable: false }
])

const routeMetaMap = {
  '/': { title: '仪表盘', icon: 'fa-solid fa-gauge-high' },
  '/agents': { title: '智能体管理', icon: 'fa-solid fa-robot' },
  '/projects': { title: '项目管理', icon: 'fa-solid fa-diagram-project' },
  '/users': { title: '用户列表', icon: 'fa-solid fa-users' },
  '/users/add': { title: '添加用户', icon: 'fa-solid fa-user-plus' },
  '/articles': { title: '文章管理', icon: 'fa-solid fa-file-lines' },
  '/categories': { title: '分类管理', icon: 'fa-solid fa-tags' },
  '/team': { title: '团队管理', icon: 'fa-solid fa-user-group' },
  '/files': { title: '文件管理', icon: 'fa-solid fa-folder-open' },
  '/media/video': { title: '视频管理', icon: 'fa-solid fa-video' },
  '/media/image': { title: '图片管理', icon: 'fa-solid fa-image' },
  '/editor': { title: '代码编辑器', icon: 'fa-solid fa-code' },
  '/analysis': { title: '数据分析', icon: 'fa-solid fa-chart-line' },
  '/settings': { title: '基本设置', icon: 'fa-solid fa-gear' },
  '/database-table': { title: '数据库表管理', icon: 'fa-solid fa-table' }
}

watch(
  () => route.path,
  (newPath) => {
    const meta = routeMetaMap[newPath] || { title: '未知页面', icon: 'fa-solid fa-file' }
    const exists = tabs.value.find((t) => t.path === newPath)
    if (!exists) {
      tabs.value.push({
        path: newPath,
        title: meta.title,
        icon: meta.icon,
        closable: newPath !== '/'
      })
    }
  },
  { immediate: true }
)

const switchTab = (tab) => {
  router.push(tab.path)
}

const closeTab = (tab) => {
  const index = tabs.value.findIndex((t) => t.path === tab.path)
  if (index > -1) {
    tabs.value.splice(index, 1)
    if (activePath.value === tab.path && tabs.value.length > 0) {
      const newIndex = Math.min(index, tabs.value.length - 1)
      router.push(tabs.value[newIndex].path)
    }
  }
}
</script>

<style scoped lang="scss">
.tab-bar {
  background: var(--bg-sidebar);
  border-bottom: 1px solid var(--border-card);
  padding: 0 16px;
}

.tabs-wrapper {
  display: flex;
  gap: 4px;
  overflow-x: auto;

  &::-webkit-scrollbar {
    display: none;
  }
}

.tab-item {
  display: flex;
  align-items: center;
  gap: 8px;
  padding: 8px 14px;
  font-size: 13px;
  color: var(--text-secondary);
  cursor: pointer;
  border-radius: $radius-sm $radius-sm 0 0;
  white-space: nowrap;
  transition: all 0.2s ease;
  position: relative;

  &:hover {
    background: var(--bg-hover);
    color: var(--text-primary);
  }

  &.active {
    color: var(--color-primary);
    background: var(--bg-background);
    font-weight: 500;

    &::after {
      content: '';
      position: absolute;
      bottom: 0;
      left: 0;
      right: 0;
      height: 2px;
      background: var(--color-primary);
      border-radius: 2px 2px 0 0;
    }
  }
}

.tab-icon {
  font-size: 12px;
}

.tab-close {
  font-size: 10px;
  opacity: 0;
  transition: opacity 0.2s;
  padding: 2px;
  border-radius: 4px;

  &:hover {
    background: var(--color-danger);
    color: #ffffff;
    opacity: 1;
  }
}

.tab-item:hover .tab-close {
  opacity: 0.6;
}
</style>
