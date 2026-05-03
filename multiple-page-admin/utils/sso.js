import axios from 'axios'
import { useAppStore, useUserStore } from '../stores'
import { useMenuStore } from '../pages/admin/stores/menu'

/**
 * 从 URL 中解析查询参数，兼容 Hash 模式
 * @param {string} url - 完整的 URL
 * @param {string} key - 要获取的参数名
 * @returns {string|null} 参数值
 */
function getQueryParamFromUrl(url, key) {
  let searchString = ''

  // 处理 Hash 模式：如果有 #，查询参数可能在 # 后面
  const hashIndex = url.indexOf('#')
  if (hashIndex !== -1) {
    const hashPart = url.substring(hashIndex + 1)
    const queryIndex = hashPart.indexOf('?')
    if (queryIndex !== -1) {
      searchString = hashPart.substring(queryIndex + 1)
    }
  }

  // 如果 Hash 模式中没找到，尝试从正常查询参数中找
  if (!searchString) {
    const queryIndex = url.indexOf('?')
    if (queryIndex !== -1) {
      const hashIndex2 = url.indexOf('#', queryIndex)
      searchString = hashIndex2 !== -1
        ? url.substring(queryIndex + 1, hashIndex2)
        : url.substring(queryIndex + 1)
    }
  }

  if (!searchString) return null

  const params = new URLSearchParams(searchString)
  return params.get(key)
}

export function createSSOGuard(config = {}) {
  const {
    ssoLoginUrl,
    appLoginUrl = '/sso/auth/verifyTicket',
    tokenKey = import.meta.env.VITE_USER_TOKEN_KEY
  } = config

  return async (to, from) => {
    const appStore = useAppStore()
    const userStore = useUserStore()
    const menuStore = useMenuStore()
    const token = localStorage.getItem(tokenKey)

    if (token) {
      if (menuStore.menuList.length === 0) {
        await menuStore.fetchUserMenus()
      }
      appStore.setAppLoading(false)
      return true
    }

    // 拿 # 前面的 ticket（你的场景必须用这个）
    const searchParams = new URLSearchParams(window.location.search)
    let ticket = searchParams.get('ticket')

    // 兜底：拿不到再从路由取
    if (!ticket) {
      ticket = to.query.ticket
    }

    console.log('✅ 最终获取到 ticket:', ticket)
    console.log('URL:', window.location.href)

    if (ticket) {
      try {
        // 在这里立即清除 URL（不刷新、不跳转）
        const cleanUrl = window.location.origin + window.location.pathname + window.location.hash
        window.history.replaceState(null, null, cleanUrl)

        const response = await axios.post(appLoginUrl, { ticket })
        const data = response.data
        console.log('verifyTicket 响应:', data)

        if (data.code === 200 && data.data) {
          localStorage.setItem(tokenKey, data.data.token)
          userStore.setUserInfo({
            userId: data.data.userId,
            username: data.data.username,
            nickname: data.data.nickname,
            avatarUrl: data.data.avatarUrl,
            companyId: data.data.companyId
          })
          try {
            await menuStore.fetchUserMenus()
          } catch (e) {
            console.error('获取用户菜单失败', e)
          }
          appStore.setAppLoading(false)
          return {
            path: to.path,
            query: {}
          }
        } else {
          console.error('ticket 登录失败', data.message)
        }
      } catch (e) {
        console.error('ticket 登录失败', e)
      }
    }

    // 3. 未登录 → 关闭 loading 并重定向到登录页
    let redirect = encodeURIComponent(window.location.href)
    // 乱码处理
    redirect = decodeURIComponent(redirect)

    console.log('重定向到登录页, redirect:', redirect)

    appStore.setAppLoading(false)
    window.location.href = `${ssoLoginUrl}?redirect=${redirect}`

    // 中断路由
    return false
  }
}