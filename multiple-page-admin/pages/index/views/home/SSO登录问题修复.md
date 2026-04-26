# SSO登录问题修复

## 问题描述

### 问题1：URL拼接错误
**问题现象**：
- 用户点击"后台管理"/"地图功能"按钮时，跳转URL格式不正确
- 错误格式：`http://localhost:8025?redirect=http%3A%2F%2Flocalhost%3A8024%2Fadmin.html#/login`
- 正确格式应该保持`#/login`在hash部分

**问题原因**：
- 直接拼接URL时没有正确处理hash路由格式
- 将查询参数放在了hash后面，导致路由匹配错误

### 问题2：SSO登录页无法获取redirect参数
**问题现象**：
- 即使URL格式正确，SSO登录页也无法正确获取到`redirect`参数
- 导致登录成功后无法正确跳转回目标页面

**问题原因**：
- 原实现只从`route.query`中获取参数
- 当参数在hash部分时（`#/login?redirect=...`），`route.query`无法获取到
- 需要支持从两种位置提取参数

## 解决方案

### 方案1：修复HomeView.vue中的URL拼接

**位置**：`pages/index/views/home/HomeView.vue`

**修改内容**：
- 正确处理hash格式的SSO登录URL
- 将查询参数放在base URL和hash之间
- 保持正确的URL结构：`base?redirect=...#/login`

**关键代码**：
```javascript
const navigateToAdmin = () => {
  const token = localStorage.getItem(tokenKey)
  if (!token) {
    const redirect = encodeURIComponent(window.location.origin + '/admin.html')
    const hashIndex = ssoLoginUrl.indexOf('#')
    let redirectUrl
    if (hashIndex !== -1) {
      const base = ssoLoginUrl.substring(0, hashIndex)
      const hash = ssoLoginUrl.substring(hashIndex)
      const separator = base.includes('?') ? '&' : '?'
      redirectUrl = `${base}${separator}redirect=${redirect}${hash}`
    } else {
      const separator = ssoLoginUrl.includes('?') ? '&' : '?'
      redirectUrl = `${ssoLoginUrl}${separator}redirect=${redirect}`
    }
    window.location.href = redirectUrl
    return
  }
  window.location.href = '/admin.html'
}
```

### 方案2：修复LoginView.vue中的参数提取

**位置**：`sso-web/src/views/LoginView.vue`

**修改内容**：
- 添加`getQueryParamFromUrl`函数，支持从URL的hash部分和查询参数部分提取参数
- 修改`onMounted`中的提取逻辑，先尝试从`route.query`获取，再通过`getQueryParamFromUrl`获取

**关键代码**：
```javascript
const getQueryParamFromUrl = (url, key) => {
  let searchString = ''

  // 先尝试从hash部分提取
  const hashIndex = url.indexOf('#')
  if (hashIndex !== -1) {
    const hashPart = url.substring(hashIndex + 1)
    const queryIndex = hashPart.indexOf('?')
    if (queryIndex !== -1) {
      searchString = hashPart.substring(queryIndex + 1)
    }
  }

  // 如果hash部分没有，尝试从正常查询参数提取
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

onMounted(async () => {
  let redirect = route.query.redirect || getQueryParamFromUrl(window.location.href, 'redirect')
  if (redirect) {
    redirectUrl.value = decodeURIComponent(redirect)
  }
  console.log("重定向", redirectUrl.value)
  // ...
})
```

### 方案3：添加环境变量

**位置**：`.env`

**修改内容**：
```env
VITE_USER_TOKEN_KEY=BUSINESS_TOKEN
VITE_SSO_LOGIN_URL=http://localhost:8025/#/login
```

## 修复后的完整流程

1. 用户点击"后台管理"/"地图功能"
2. 检查token，无token则生成正确格式的SSO跳转URL
3. SSO登录页正确提取`redirect`参数
4. 用户登录成功
5. 重定向到对应的页面（admin.html或mapbox.html）

## 相关文件

- 修改文件：
  - `pages/index/views/home/HomeView.vue`
  - `sso-web/src/views/LoginView.vue`
  - `.env`
