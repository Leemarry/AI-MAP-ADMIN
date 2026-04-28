<template>
  <el-header class="admin-header">
    <div class="header-left">
      <div class="collapse-btn" @click="$emit('toggle-collapse')">
        <i class="fa-solid" :class="isCollapse ? 'fa-indent' : 'fa-outdent'"></i>
      </div>
      <div class="search-box">
        <i class="fa-solid fa-magnifying-glass search-icon"></i>
        <input
          v-model="searchQuery"
          type="text"
          class="search-input"
          placeholder="搜索项目、文件、设置..."
          @keyup.enter="handleSearch"
        />
        <kbd class="search-shortcut">⌘K</kbd>
      </div>
    </div>
    <div class="header-right">
      <ThemeToggle />
      <div class="header-action">
        <i class="fa-regular fa-bell"></i>
        <span class="action-badge">3</span>
      </div>
      <el-dropdown trigger="click" @command="handleCommand">
        <div class="user-info">
          <el-avatar v-if="userStore.userInfo?.avatarUrl" :size="32" :src="userStore.userInfo.avatarUrl" />
          <el-avatar v-else :size="32">{{ displayAvatar }}</el-avatar>
          <span class="user-name">{{ displayName }}</span>
          <i class="fa-solid fa-chevron-down dropdown-icon"></i>
        </div>
        <template #dropdown>
          <el-dropdown-menu>
            <el-dropdown-item command="profile">
              <i class="fa-regular fa-user"></i>
              <span>个人中心</span>
            </el-dropdown-item>
            <el-dropdown-item command="settings">
              <i class="fa-solid fa-gear"></i>
              <span>系统设置</span>
            </el-dropdown-item>
            <el-dropdown-item divided command="logout">
              <i class="fa-solid fa-right-from-bracket"></i>
              <span>退出登录</span>
            </el-dropdown-item>
          </el-dropdown-menu>
        </template>
      </el-dropdown>
    </div>
  </el-header>
</template>

<script setup>
import { ref, computed } from 'vue'
import { useRouter } from 'vue-router'
import { ElMessage } from 'element-plus'
import { useUserStore } from '@/stores'
import ThemeToggle from './ThemeToggle.vue'

defineProps({
  isCollapse: {
    type: Boolean,
    default: false
  }
})

defineEmits(['toggle-collapse'])

const router = useRouter()
const userStore = useUserStore()
const searchQuery = ref('')

const displayName = computed(() => {
  return userStore.userInfo?.nickname || userStore.userInfo?.username || '未登录'
})

const displayAvatar = computed(() => {
  const name = userStore.userInfo?.nickname || userStore.userInfo?.username || ''
  return name.charAt(0).toUpperCase()
})

const handleSearch = () => {
  if (searchQuery.value.trim()) {
    ElMessage.info(`搜索: ${searchQuery.value}`)
  }
}

const handleCommand = (command) => {
  if (command === 'logout') {
    userStore.logout()
    ElMessage.success('已退出登录')
    window.location.href = '/index.html'
  } else if (command === 'settings') {
    router.push('/settings')
  } else if (command === 'profile') {
    ElMessage.info('个人中心功能开发中')
  }
}
</script>

<style scoped>
.admin-header {
  background: var(--bg-sidebar);
  border-bottom: 1px solid var(--border-card);
  display: flex;
  justify-content: space-between;
  align-items: center;
  padding: 0 24px;
  height: 56px;
  transition: all 0.2s ease;
}

.header-left {
  display: flex;
  align-items: center;
  gap: 16px;
  flex: 1;
}

.collapse-btn {
  cursor: pointer;
  font-size: 18px;
  color: var(--text-secondary);
  display: flex;
  align-items: center;
  justify-content: center;
  width: 32px;
  height: 32px;
  border-radius: 8px;
  transition: all 0.2s;
}

.collapse-btn:hover {
  background: var(--bg-hover);
  color: var(--text-primary);
}

.search-box {
  position: relative;
  display: flex;
  align-items: center;
  max-width: 400px;
  flex: 1;
}

.search-icon {
  position: absolute;
  left: 12px;
  color: var(--text-muted);
  font-size: 14px;
  pointer-events: none;
}

.search-input {
  width: 100%;
  height: 36px;
  padding: 0 60px 0 36px;
  border: 1px solid var(--border-input);
  border-radius: 8px;
  background: var(--bg-input);
  color: var(--text-primary);
  font-size: 14px;
  outline: none;
  transition: all 0.2s;
}

.search-input::placeholder {
  color: var(--text-muted);
}

.search-input:focus {
  border-color: var(--color-primary);
  box-shadow: 0 0 0 3px rgba(124, 58, 237, 0.1);
}

.search-shortcut {
  position: absolute;
  right: 12px;
  padding: 2px 6px;
  font-size: 12px;
  color: var(--text-muted);
  background: var(--bg-hover);
  border-radius: 4px;
  border: 1px solid var(--border-input);
}

.header-right {
  display: flex;
  align-items: center;
  gap: 12px;
}

.header-action {
  position: relative;
  width: 36px;
  height: 36px;
  display: flex;
  align-items: center;
  justify-content: center;
  border-radius: 8px;
  cursor: pointer;
  color: var(--text-secondary);
  transition: all 0.2s;
  font-size: 16px;
}

.header-action:hover {
  background: var(--bg-hover);
  color: var(--text-primary);
}

.action-badge {
  position: absolute;
  top: 4px;
  right: 4px;
  min-width: 16px;
  height: 16px;
  padding: 0 4px;
  font-size: 10px;
  font-weight: 600;
  color: #ffffff;
  background: var(--color-danger);
  border-radius: 8px;
  display: flex;
  align-items: center;
  justify-content: center;
}

.user-info {
  display: flex;
  align-items: center;
  gap: 10px;
  cursor: pointer;
  padding: 4px 8px;
  border-radius: 8px;
  transition: all 0.2s;
  outline: none;
}

.user-info:hover {
  background: var(--bg-hover);
}

.user-name {
  font-size: 14px;
  font-weight: 500;
  color: var(--text-primary);
}

.dropdown-icon {
  font-size: 12px;
  color: var(--text-muted);
  transition: transform 0.2s;
}

:deep(.el-dropdown-menu__item) {
  display: flex;
  align-items: center;
  gap: 8px;
}

:deep(.el-dropdown-menu__item i) {
  width: 16px;
  text-align: center;
  color: var(--text-secondary);
}
</style>
