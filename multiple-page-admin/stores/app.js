import { defineStore } from 'pinia'
import { ref } from 'vue'

export const useAppStore = defineStore('app', () => {
  const appLoading = ref(true)

  const setAppLoading = (loading) => {
    appLoading.value = loading
  }

  return {
    appLoading,
    setAppLoading
  }
})
