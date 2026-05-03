import { defineStore } from 'pinia'
import { ref } from 'vue'
import { menuApi } from '../api/menu'

export const useMenuStore = defineStore('admin-menu', () => {
  const menuList = ref([])

  const fetchUserMenus = async () => {
    try {
      const res = await menuApi.getUserMenus()
      menuList.value = res.data || []
    } catch (e) {
      console.error('获取用户菜单失败', e)
    }
  }

  const setMenuList = (menus) => {
    menuList.value = menus
  }

  return {
    menuList,
    fetchUserMenus,
    setMenuList
  }
})
