import { defineStore } from 'pinia'
import { ref, computed } from 'vue'

const TOKEN_KEY = import.meta.env.VITE_USER_TOKEN_KEY
export const useUserStore = defineStore('user', () => {
  const token = ref(localStorage.getItem(TOKEN_KEY) || '')
  const userInfo = ref(null)
  const isLoggingOut = ref(false)

  const isLoggedIn = computed(() => !!token.value)

  const setToken = (newToken) => {
    token.value = newToken
    if (newToken) {
      localStorage.setItem(TOKEN_KEY, newToken)
    } else {
      localStorage.removeItem(TOKEN_KEY)
    }
  }

  const setUserInfo = (info) => {
    userInfo.value = info
  }

  const logout = () => {
    isLoggingOut.value = true
    token.value = ''
    userInfo.value = null
    localStorage.removeItem(TOKEN_KEY)
  }

  const resetLogoutState = () => {
    isLoggingOut.value = false
  }

  return {
    token,
    userInfo,
    isLoggingOut,
    isLoggedIn,
    setToken,
    setUserInfo,
    logout,
    resetLogoutState
  }
}, {
  persist: {
    key: 'user-store',
    paths: ['userInfo']
  }
})
