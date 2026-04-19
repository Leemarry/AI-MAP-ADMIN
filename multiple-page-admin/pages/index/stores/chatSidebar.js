import { defineStore } from 'pinia'
import { ref, watch } from 'vue'

export const useChatSidebarStore = defineStore('chatSidebar', () => {
  // 从 localStorage 读取初始状态，默认关闭（false）
  const savedState = localStorage.getItem('chatSidebarOpen')
  const sidebarOpen = ref(savedState !== null ? JSON.parse(savedState) : false)

  // 切换侧边栏
  function toggle() {
    sidebarOpen.value = !sidebarOpen.value
  }

  // 打开侧边栏
  function open() {
    sidebarOpen.value = true
  }

  // 关闭侧边栏
  function close() {
    sidebarOpen.value = false
  }

  // 监听变化，自动保存到 localStorage
  watch(sidebarOpen, (newValue) => {
    localStorage.setItem('chatSidebarOpen', JSON.stringify(newValue))
  })

  return {
    sidebarOpen,
    toggle,
    open,
    close
  }
})
