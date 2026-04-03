// 所有系统共用 同一个登录页   http://localhost:8025/#/login

permission.js / 路由守卫


import router from './router'

// SSO 登录地址（后端给你）
const SSO_LOGIN_URL = 'http://localhost:8025/#/login'

router.beforeEach((to, from, next) => {
  const token = localStorage.getItem('TOKEN')

  // 1. 已有 token → 直接进
  if (token) {
    next()
    return
  }

  // 2. 看地址栏有没有 ticket
  const ticket = to.query.ticket
  if (ticket) {
    // 拿 ticket 换本系统 token
    loginByTicket(ticket).then(res => {
      localStorage.setItem('TOKEN', res.token)
      next({ path: to.path, query: {} }) // 去掉 ticket 参数
    })
    return
  }

  // 3. 都没有 → 跳去统一登录
  const redirect = encodeURIComponent(window.location.href)
  window.location.href = `${SSO_LOGIN_URL}?redirect=${redirect}`
})

// 调用后端接口：ticket 登录
function loginByTicket(ticket) {
  return fetch('/api/sso/login-by-ticket', {
    method: 'POST',
    headers: { 'Content-Type': 'application/json' },
    body: JSON.stringify({ ticket })
  }).then(res => res.json())
}