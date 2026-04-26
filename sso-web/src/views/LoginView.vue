<template>
  <div class="login-container">
    <div class="login-wrapper">
      <div class="login-card" v-if="!checking">
        <div class="login-header">
          <h1 class="login-title">单点登录</h1>
          <p class="login-subtitle">统一身份认证系统</p>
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

.login-container::before {
  content: '';
  position: absolute;
  top: -50%;
  left: -50%;
  width: 200%;
  height: 200%;
  background: radial-gradient(circle, rgba(0, 113, 227, 0.05) 0%, transparent 50%);
  pointer-events: none;
}

.login-wrapper {
  position: relative;
  z-index: 1;
  width: 100%;
  max-width: 420px;
  padding: 0 24px;
}

.login-card {
  background: #ffffff;
  border-radius: 18px;
  box-shadow: 0 4px 20px rgba(0, 0, 0, 0.08);
  padding: 48px 40px;
}

.login-header {
  text-align: center;
  margin-bottom: 40px;
}

.login-title {
  font-size: 32px;
  font-weight: 600;
  color: #1d1d1f;
  margin-bottom: 8px;
  letter-spacing: -0.5px;
}

.login-subtitle {
  font-size: 16px;
  color: #86868b;
  font-weight: 400;
}

.login-form {
  margin-bottom: 0;
}

.login-form :deep(.el-form-item) {
  margin-bottom: 24px;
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
  transition: opacity 0.2s;
}

.forgot-link:hover {
  opacity: 0.7;
}

.login-button {
  width: 100%;
  height: 48px;
  font-size: 16px;
  font-weight: 500;
  border-radius: 980px;
  background: linear-gradient(180deg, #0077ed 0%, #0071e3 100%);
  border: none;
  box-shadow: 0 4px 12px rgba(0, 113, 227, 0.2);
  transition: all 0.3s;
}

.login-button:hover {
  transform: translateY(-2px);
  box-shadow: 0 6px 16px rgba(0, 113, 227, 0.3);
}

.login-button:active {
  transform: translateY(0);
}

.login-footer {
  margin-top: 32px;
  text-align: center;
}

.footer-text {
  font-size: 13px;
  color: #86868b;
  line-height: 1.6;
}

.footer-link {
  color: #0071e3;
  text-decoration: none;
  transition: opacity 0.2s;
}

.footer-link:hover {
  opacity: 0.7;
}

@media (max-width: 480px) {
  .login-card {
    padding: 32px 24px;
  }

  .login-title {
    font-size: 28px;
  }
}

.checking-card {
  display: flex;
  align-items: center;
  justify-content: center;
  min-height: 400px;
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
