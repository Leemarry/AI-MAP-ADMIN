<template>
  <div class="theme-toggle" @click="toggleTheme" :title="isDark ? '切换到亮色主题' : '切换到深色主题'">
    <i class="fa-solid" :class="isDark ? 'fa-sun' : 'fa-moon'"></i>
  </div>
</template>

<script setup>
import { computed } from 'vue'
import { useThemeStore } from '@/stores'

const themeStore = useThemeStore()
const isDark = computed(() => themeStore.theme === 'dark')

const toggleTheme = () => {
  themeStore.toggleTheme()
}
</script>

<style scoped>
.theme-toggle {
  width: 36px;
  height: 36px;
  display: flex;
  align-items: center;
  justify-content: center;
  border-radius: 8px;
  cursor: pointer;
  color: var(--text-secondary);
  transition: all 0.2s ease;
  font-size: 16px;
}

.theme-toggle:hover {
  background: var(--bg-hover);
  color: var(--text-primary);
}
</style>
