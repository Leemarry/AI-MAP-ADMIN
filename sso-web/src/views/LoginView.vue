<template>
  <div class="login-container">
    <div class="login-bg-decoration">
      <div class="bg-circle bg-circle-1"></div>
      <div class="bg-circle bg-circle-2"></div>
      <div class="bg-circle bg-circle-3"></div>
    </div>

    <div class="login-wrapper">
      <div class="login-card" v-if="!checking">
        <div class="login-header">
          <div class="brand-logo">
            <svg viewBox="0 0 24 24" fill="none" xmlns="http://www.w3.org/2000/svg" class="logo-icon">
              <path d="M12 2L2 7L12 12L22 7L12 2Z" fill="#0071e3"/>
              <path d="M2 17L12 22L22 17" stroke="#0071e3" stroke-width="2" stroke-linecap="round" stroke-linejoin="round"/>
              <path d="M2 12L12 17L22 12" stroke="#0071e3" stroke-width="2" stroke-linecap="round" stroke-linejoin="round"/>
            </svg>
            <span class="logo-text">统一身份认证</span>
          </div>
          <h1 class="login-title">单点登录</h1>
          <p class="login-subtitle">安全、便捷的企业身份管理服务</p>
        </div>

        <el-form ref="loginFormRef" :model="loginForm" :rules="loginRules" class="login-form"
          @keyup.enter="handleLogin">
          <el-form-item prop="username">
            <el-input v-model="loginForm.username" placeholder="请输入用户名" size="large" prefix-icon="User" clearable />
          </el-form-item>

          <el-form-item prop="password">
            <el-input v-model="loginForm.password" type="password" placeholder="请输入密码" size="large" prefix-icon="Lock"
              show-password clearable />
          </el-form-item>

          <el-form-item>
            <div class="form-options">
              <el-checkbox v-model="loginForm.remember">记住我</el-checkbox>
              <a href="#" class="forgot-link">忘记密码？</a>
            </div>
          </el-form-item>

          <el-form-item>
            <el-button type="primary" size="large" :loading="loading" class="login-button" @click="handleLogin">
              {{ loading ? '登录中...' : '登 录' }}
            </el-button>
          </el-form-item>
        </el-form>

        <div class="login-footer">
          <p class="footer-text">
            登录即表示您同意我们的
            <a href="#" class="footer-link">服务条款</a>
            和
            <a href="#" class="footer-link">隐私政策</a>
          </p>
        </div>
      </div>

      <div class="login-card checking-card" v-else>
        <div class="checking-content">
          <div class="loading-spinner"></div>
          <p class="checking-text">正在验证登录状态...</p>
        </div>
      </div>
    </div>
  </div>
</template>

<script setup>
import { ref, reactive, onMounted } from 'vue'
import { useRouter, useRoute } from 'vue-router'
import { ElMessage } from 'element-plus'
import { User, Lock } from '@element-plus/icons-vue'
import request from '../services/axios'

const router = useRouter()
const route = useRoute()
const loginFormRef = ref(null)

const loginForm = reactive({
  username: '',
  password: '',
  remember: false
})

const loginRules = {
  username: [
    { required: true, message: '请输入用户名', trigger: 'blur' },
    { min: 3, max: 20, message: '用户名长度在 3 到 20 个字符', trigger: 'blur' }
  ],
  password: [
    { required: true, message: '请输入密码', trigger: 'blur' },
    { min: 6, max: 20, message: '密码长度在 6 到 20 个字符', trigger: 'blur' }
  ]
}

const loading = ref(false)
const checking = ref(false)
const redirectUrl = ref('')

const getQueryParamFromUrl = (url, key) => {
  let searchString = ''

  const hashIndex = url.indexOf('#')
  if (hashIndex !== -1) {
    const hashPart = url.substring(hashIndex + 1)
    const queryIndex = hashPart.indexOf('?')
    if (queryIndex !== -1) {
      searchString = hashPart.substring(queryIndex + 1)
    }
  }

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

const getCookie = (name) => {
  const value = `; ${document.cookie}`
  const parts = value.split(`; ${name}=`)
  if (parts.length === 2) {
    return parts.pop().split(';').shift()
  }
  return null
}

const tryGetTicketByCookie = async () => {
  try {
    // const ticketCookie = getCookie('sso_ticket')
    // if (!ticketCookie) {
    //   console.log('未找到 sso_ticket cookie')
    //   return false
    // }

    console.log('找到 ticket，尝试获取 ticket')
    const ticket = await request.get('/sso/auth/getTicket')
    console.log('获取到 ticket:', ticket)

    if (redirectUrl.value) {
      const separator = redirectUrl.value.includes('?') ? '&' : '?'
      window.location.href = `${redirectUrl.value}${separator}ticket=${ticket}`
      return true
    }
    return false
  } catch (error) {
    console.log('通过 cookie 获取 ticket 失败:', error)
    return false
  }
}

const handleLogin = async () => {
  if (!loginFormRef.value) return

  try {
    await loginFormRef.value.validate()
    loading.value = true

    const response = await request.post('/sso/auth/login', {
      username: loginForm.username,
      password: loginForm.password
    })
    console.log('response', response)
    const { ticket } = response

    if (loginForm.remember) {
      localStorage.setItem('rememberUsername', loginForm.username)
    } else {
      localStorage.removeItem('rememberUsername')
    }

    ElMessage.success('登录成功')

    if (redirectUrl.value) {
      const separator = redirectUrl.value.includes('?') ? '&' : '?'
      console.log('redirectUrl', redirectUrl.value, ticket)
      setTimeout(() => {
        window.location.href = `${redirectUrl.value}${separator}ticket=${ticket}`
      }, 3223);

    } else {
      setTimeout(() => {
        router.push('/portal')
      }, 2222);

    }

  } catch (error) {
    console.error('登录失败:', error)
    if (error !== false) {
      ElMessage.error(error?.message || '登录失败，请检查用户名和密码')
    }
  } finally {
    loading.value = false
  }
}

const initRememberUsername = () => {
  const rememberedUsername = localStorage.getItem('rememberUsername')
  if (rememberedUsername) {
    loginForm.username = rememberedUsername
    loginForm.remember = true
  }
}

onMounted(async () => {
  let redirect = route.query.redirect || getQueryParamFromUrl(window.location.href, 'redirect')
  if (redirect) {
    redirectUrl.value = decodeURIComponent(redirect)
  }
  console.log("重定向",redirectUrl.value);
  
  initRememberUsername()

  // if (redirectUrl.value) { 
  //   checking.value = true
  //   const success = await tryGetTicketByCookie()
  //   if (!success) {
  //     checking.value = false
  //   }
  // }
})
</script>

<style scoped>
.login-container {
  width: 100%;
  height: 100vh;
  display: flex;
  align-items: center;
  justify-content: center;
  background: linear-gradient(180deg, #f5f5f7 0%, #ffffff 100%);
  position: relative;
  overflow: hidden;
}

.login-bg-decoration {
  position: absolute;
  inset: 0;
  pointer-events: none;
  overflow: hidden;
}

.bg-circle {
  position: absolute;
  border-radius: 50%;
  opacity: 0.5;
}

.bg-circle-1 {
  width: 600px;
  height: 600px;
  background: radial-gradient(circle, rgba(0, 113, 227, 0.08) 0%, transparent 70%);
  top: -200px;
  left: -100px;
}

.bg-circle-2 {
  width: 500px;
  height: 500px;
  background: radial-gradient(circle, rgba(52, 199, 89, 0.06) 0%, transparent 70%);
  bottom: -150px;
  right: -100px;
}

.bg-circle-3 {
  width: 400px;
  height: 400px;
  background: radial-gradient(circle, rgba(255, 149, 0, 0.05) 0%, transparent 70%);
  top: 50%;
  right: 20%;
  transform: translateY(-50%);
}

.login-wrapper {
  position: relative;
  z-index: 1;
  width: 100%;
  max-width: 440px;
  padding: 0 24px;
}

.login-card {
  background: #ffffff;
  border-radius: 24px;
  box-shadow: 0 8px 40px rgba(0, 0, 0, 0.08);
  padding: 52px 44px;
  border: 1px solid rgba(0, 0, 0, 0.04);
}

.login-header {
  text-align: center;
  margin-bottom: 40px;
}

.brand-logo {
  display: inline-flex;
  align-items: center;
  gap: 10px;
  margin-bottom: 28px;
  padding: 10px 20px;
  background: rgba(0, 113, 227, 0.06);
  border-radius: 100px;
}

.logo-icon {
  width: 28px;
  height: 28px;
}

.logo-text {
  font-size: 14px;
  font-weight: 500;
  color: #0071e3;
  letter-spacing: 1px;
}

.login-title {
  font-size: 34px;
  font-weight: 700;
  color: #1d1d1f;
  margin-bottom: 10px;
  letter-spacing: -0.5px;
}

.login-subtitle {
  font-size: 15px;
  color: #86868b;
  font-weight: 400;
  margin: 0;
}

.login-form {
  margin-bottom: 0;
}

.login-form :deep(.el-form-item) {
  margin-bottom: 24px;
}

.login-form :deep(.el-input__wrapper) {
  border-radius: 12px;
  box-shadow: 0 0 0 1px #d2d2d7;
  transition: all 0.2s;
}

.login-form :deep(.el-input__wrapper:hover) {
  box-shadow: 0 0 0 1px #0071e3;
}

.login-form :deep(.el-input__wrapper.is-focus) {
  box-shadow: 0 0 0 2px #0071e3;
}

.login-form :deep(.el-checkbox__input.is-checked .el-checkbox__inner) {
  background-color: #0071e3;
  border-color: #0071e3;
}

.login-form :deep(.el-checkbox__input.is-checked + .el-checkbox__label) {
  color: #1d1d1f;
}

.form-options {
  display: flex;
  justify-content: space-between;
  align-items: center;
  width: 100%;
}

.forgot-link {
  color: #0071e3;
  text-decoration: none;
  font-size: 14px;
  font-weight: 500;
  transition: opacity 0.2s;
}

.forgot-link:hover {
  opacity: 0.7;
}

.login-button {
  width: 100%;
  height: 52px;
  font-size: 16px;
  font-weight: 600;
  border-radius: 12px;
  background: linear-gradient(180deg, #0077ed 0%, #0071e3 100%);
  border: none;
  box-shadow: 0 4px 14px rgba(0, 113, 227, 0.25);
  transition: all 0.3s;
}

.login-button:hover {
  transform: translateY(-2px);
  box-shadow: 0 6px 20px rgba(0, 113, 227, 0.35);
  background: linear-gradient(180deg, #0077ed 0%, #005bb5 100%);
}

.login-button:active {
  transform: translateY(0);
}

.login-footer {
  margin-top: 36px;
  text-align: center;
  padding-top: 28px;
  border-top: 1px solid #f5f5f7;
}

.footer-text {
  font-size: 13px;
  color: #86868b;
  line-height: 1.6;
  margin: 0;
}

.footer-link {
  color: #0071e3;
  text-decoration: none;
  font-weight: 500;
  transition: opacity 0.2s;
}

.footer-link:hover {
  opacity: 0.7;
}

@media (max-width: 480px) {
  .login-card {
    padding: 36px 28px;
    border-radius: 20px;
  }

  .login-title {
    font-size: 28px;
  }

  .brand-logo {
    padding: 8px 16px;
    margin-bottom: 24px;
  }

  .logo-text {
    font-size: 13px;
  }

  .login-header {
    margin-bottom: 32px;
  }
}

.checking-card {
  display: flex;
  align-items: center;
  justify-content: center;
  min-height: 420px;
}

.checking-content {
  text-align: center;
}

.loading-spinner {
  width: 50px;
  height: 50px;
  border: 4px solid #f3f3f3;
  border-top: 4px solid #0071e3;
  border-radius: 50%;
  animation: spin 1s linear infinite;
  margin: 0 auto 20px;
}

@keyframes spin {
  0% {
    transform: rotate(0deg);
  }

  100% {
    transform: rotate(360deg);
  }
}

.checking-text {
  font-size: 16px;
  color: #86868b;
  margin: 0;
}
</style>
