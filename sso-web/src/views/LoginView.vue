<template>
  <div class="login-container">
    <div class="login-bg-yinyang">
      <div class="yin-half"></div>
      <div class="yang-half"></div>
      <div class="yin-circle"></div>
      <div class="yang-circle"></div>
    </div>

    <div class="login-bg-decoration">
      <div class="floating-shape shape-1"></div>
      <div class="floating-shape shape-2"></div>
      <div class="floating-shape shape-3"></div>
      <div class="floating-shape shape-4"></div>
      <div class="floating-shape shape-5"></div>
      <div class="floating-shape shape-6"></div>
      <div class="grid-overlay"></div>
      <div class="gradient-orb orb-1"></div>
      <div class="gradient-orb orb-2"></div>
      <div class="gradient-orb orb-3"></div>
    </div>

    <div class="login-wrapper">
      <div class="login-card" v-if="!checking">
        <div class="card-glow"></div>
        <div class="login-header">
          <div class="brand-logo">
            <svg viewBox="0 0 24 24" fill="none" xmlns="http://www.w3.org/2000/svg" class="logo-icon">
              <path d="M12 2L2 7L12 12L22 7L12 2Z" fill="currentColor"/>
              <path d="M2 17L12 22L22 17" stroke="currentColor" stroke-width="2" stroke-linecap="round" stroke-linejoin="round"/>
              <path d="M2 12L12 17L22 12" stroke="currentColor" stroke-width="2" stroke-linecap="round" stroke-linejoin="round"/>
            </svg>
            <span class="logo-text">统一身份认证</span>
          </div>
          <h1 class="login-title">单点登录</h1>
          <p class="login-subtitle">安全、便捷的企业身份管理服务</p>
        </div>

        <el-form ref="loginFormRef" :model="loginForm" :rules="loginRules" class="login-form"
          @keyup.enter="handleLogin">
          <el-form-item prop="username">
            <div class="input-wrapper">
              <i class="fa-solid fa-user input-icon"></i>
              <el-input v-model="loginForm.username" placeholder="请输入用户名" size="large" clearable />
            </div>
          </el-form-item>

          <el-form-item prop="password">
            <div class="input-wrapper">
              <i class="fa-solid fa-lock input-icon"></i>
              <el-input v-model="loginForm.password" type="password" placeholder="请输入密码" size="large"
                show-password clearable />
            </div>
          </el-form-item>

          <el-form-item>
            <div class="form-options">
              <el-checkbox v-model="loginForm.remember">记住我</el-checkbox>
              <a href="#" class="forgot-link">忘记密码？</a>
            </div>
          </el-form-item>

          <el-form-item>
            <el-button type="primary" size="large" :loading="loading" class="login-button" @click="handleLogin">
              <i class="fa-solid fa-right-to-bracket" style="margin-right: 8px"></i>
              {{ loading ? '登录中...' : '登 录' }}
            </el-button>
          </el-form-item>
        </el-form>

        <div class="login-divider">
          <span>或</span>
        </div>

        <div class="social-login">
          <button class="social-btn" title="企业微信登录">
            <i class="fa-solid fa-comments"></i>
          </button>
          <button class="social-btn" title="钉钉登录">
            <i class="fa-solid fa-dingding"></i>
          </button>
          <button class="social-btn" title="飞书登录">
            <i class="fa-solid fa-paper-plane"></i>
          </button>
        </div>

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
          <div class="checking-spinner">
            <i class="fa-solid fa-spinner fa-spin fa-2x"></i>
          </div>
          <p class="checking-text">正在验证登录状态...</p>
        </div>
      </div>
    </div>

    <div class="login-side-info">
      <div class="info-content">
        <div class="info-icon">
          <i class="fa-solid fa-shield-halved"></i>
        </div>
        <h2 class="info-title">企业级安全防护</h2>
        <p class="info-desc">基于 OAuth 2.0 协议，提供安全的单点登录解决方案</p>
        <ul class="info-features">
          <li>
            <i class="fa-solid fa-circle-check"></i>
            <span>多因素身份验证</span>
          </li>
          <li>
            <i class="fa-solid fa-circle-check"></i>
            <span>跨平台无缝切换</span>
          </li>
          <li>
            <i class="fa-solid fa-circle-check"></i>
            <span>统一权限管理</span>
          </li>
        </ul>
      </div>
    </div>
  </div>
</template>

<script setup>
import { ref, reactive, onMounted } from 'vue'
import { useRouter, useRoute } from 'vue-router'
import { ElMessage } from 'element-plus'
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
    { min: 3, max: 20, message: '密码长度在 3 到 20 个字符', trigger: 'blur' }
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
     router.push('/portal')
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
    const decodedRedirect = decodeURIComponent(redirect)
    const apiPathPattern = /^\/(sso|sys|ai)\//
    const urlPathPattern = /\/(sso|sys|ai)\//
    const isApiPath = apiPathPattern.test(decodedRedirect) || (urlPathPattern.test(decodedRedirect) && !decodedRedirect.includes('.html'))
    if (!isApiPath) {
      redirectUrl.value = decodedRedirect
    }
  }
  console.log("重定向", redirectUrl.value);
  
  initRememberUsername()
})
</script>

<style scoped>
.login-container {
  width: 100%;
  min-height: 100vh;
  display: flex;
  align-items: center;
  position: relative;
  overflow: hidden;
  background: linear-gradient(135deg, #f5f5f7 0%, #e8e8ed 50%, #1a1a2e 50%, #0f0f1a 100%);
}

.login-bg-yinyang {
  position: absolute;
  inset: 0;
  pointer-events: none;
  overflow: hidden;
}

.yin-half,
.yang-half {
  position: absolute;
  width: 100%;
  height: 100%;
}

.yin-half {
  background: linear-gradient(135deg, #f5f5f7 0%, #e8e8ed 100%);
  clip-path: polygon(0 0, 100% 0, 0 100%);
}

.yang-half {
  background: linear-gradient(135deg, #1a1a2e 0%, #0f0f1a 100%);
  clip-path: polygon(100% 0, 100% 100%, 0 100%);
}

.yin-circle {
  position: absolute;
  width: 200px;
  height: 200px;
  background: radial-gradient(circle, rgba(124, 58, 237, 0.08) 0%, transparent 70%);
  top: 20%;
  left: 15%;
  border-radius: 50%;
}

.yang-circle {
  position: absolute;
  width: 300px;
  height: 300px;
  background: radial-gradient(circle, rgba(59, 130, 246, 0.1) 0%, transparent 70%);
  bottom: 10%;
  right: 10%;
  border-radius: 50%;
}

.login-bg-decoration {
  position: absolute;
  inset: 0;
  pointer-events: none;
  overflow: hidden;
}

.floating-shape {
  position: absolute;
  border-radius: 50%;
  opacity: 0.6;
}

.shape-1 {
  width: 80px;
  height: 80px;
  background: rgba(124, 58, 237, 0.08);
  top: 10%;
  left: 20%;
  animation: float 8s ease-in-out infinite;
}

.shape-2 {
  width: 60px;
  height: 60px;
  background: rgba(59, 130, 246, 0.06);
  top: 30%;
  right: 15%;
  animation: float 6s ease-in-out infinite reverse;
}

.shape-3 {
  width: 100px;
  height: 100px;
  background: rgba(16, 185, 129, 0.05);
  bottom: 20%;
  left: 10%;
  animation: float 10s ease-in-out infinite;
}

.shape-4 {
  width: 40px;
  height: 40px;
  background: rgba(245, 158, 11, 0.07);
  top: 60%;
  right: 25%;
  animation: float 7s ease-in-out infinite reverse;
}

.shape-5 {
  width: 50px;
  height: 50px;
  background: rgba(239, 68, 68, 0.05);
  top: 80%;
  left: 40%;
  animation: float 9s ease-in-out infinite;
}

.shape-6 {
  width: 70px;
  height: 70px;
  background: rgba(6, 182, 212, 0.06);
  top: 15%;
  right: 35%;
  animation: float 11s ease-in-out infinite reverse;
}

@keyframes float {
  0%, 100% { transform: translateY(0) rotate(0deg); }
  33% { transform: translateY(-20px) rotate(5deg); }
  66% { transform: translateY(10px) rotate(-3deg); }
}

.grid-overlay {
  position: absolute;
  inset: 0;
  background-image:
    linear-gradient(rgba(124, 58, 237, 0.03) 1px, transparent 1px),
    linear-gradient(90deg, rgba(124, 58, 237, 0.03) 1px, transparent 1px);
  background-size: 60px 60px;
  mask-image: radial-gradient(ellipse at center, black 30%, transparent 70%);
  -webkit-mask-image: radial-gradient(ellipse at center, black 30%, transparent 70%);
}

.gradient-orb {
  position: absolute;
  border-radius: 50%;
  filter: blur(60px);
  opacity: 0.4;
}

.orb-1 {
  width: 400px;
  height: 400px;
  background: rgba(124, 58, 237, 0.15);
  top: -100px;
  left: -100px;
  animation: orbMove 15s ease-in-out infinite;
}

.orb-2 {
  width: 300px;
  height: 300px;
  background: rgba(59, 130, 246, 0.12);
  bottom: -50px;
  right: -50px;
  animation: orbMove 12s ease-in-out infinite reverse;
}

.orb-3 {
  width: 250px;
  height: 250px;
  background: rgba(16, 185, 129, 0.1);
  top: 40%;
  left: 60%;
  animation: orbMove 18s ease-in-out infinite;
}

@keyframes orbMove {
  0%, 100% { transform: translate(0, 0) scale(1); }
  25% { transform: translate(30px, -20px) scale(1.1); }
  50% { transform: translate(-20px, 30px) scale(0.9); }
  75% { transform: translate(20px, 20px) scale(1.05); }
}

.login-wrapper {
  position: relative;
  z-index: 10;
  width: 100%;
  max-width: 440px;
  padding: 0 24px;
  margin-left: 8%;
  margin-right: 35%;
}

.login-card {
  position: relative;
  background: rgba(255, 255, 255, 0.9);
  backdrop-filter: blur(20px);
  -webkit-backdrop-filter: blur(20px);
  border-radius: 24px;
  box-shadow:
    0 8px 32px rgba(0, 0, 0, 0.08),
    0 0 0 1px rgba(255, 255, 255, 0.5);
  padding: 48px 40px;
  overflow: hidden;
  animation: cardEntry 0.6s ease-out;
}

@keyframes cardEntry {
  from {
    opacity: 0;
    transform: translateY(20px);
  }
  to {
    opacity: 1;
    transform: translateY(0);
  }
}

.card-glow {
  position: absolute;
  top: -50%;
  left: -50%;
  width: 200%;
  height: 200%;
  background: radial-gradient(circle at 30% 30%, rgba(124, 58, 237, 0.05) 0%, transparent 50%);
  pointer-events: none;
}

.login-header {
  text-align: center;
  margin-bottom: 36px;
}

.brand-logo {
  display: inline-flex;
  align-items: center;
  gap: 10px;
  margin-bottom: 24px;
  padding: 10px 20px;
  background: linear-gradient(135deg, rgba(124, 58, 237, 0.1) 0%, rgba(59, 130, 246, 0.1) 100%);
  border-radius: 100px;
  color: var(--color-primary, #7c3aed);
}

.logo-icon {
  width: 28px;
  height: 28px;
}

.logo-text {
  font-size: 14px;
  font-weight: 600;
  color: #7c3aed;
  letter-spacing: 1px;
}

.login-title {
  font-size: 32px;
  font-weight: 700;
  color: #1d1d1f;
  margin-bottom: 8px;
  letter-spacing: -0.5px;
}

.login-subtitle {
  font-size: 14px;
  color: #6e6e73;
  font-weight: 400;
  margin: 0;
}

.login-form {
  margin-bottom: 0;
}

.login-form :deep(.el-form-item) {
  margin-bottom: 20px;
}

.input-wrapper {
  position: relative;
}

.input-icon {
  position: absolute;
  left: 16px;
  top: 50%;
  transform: translateY(-50%);
  color: #86868b;
  font-size: 14px;
  z-index: 1;
  pointer-events: none;
}

.login-form :deep(.el-input__wrapper) {
  border-radius: 12px;
  box-shadow: 0 0 0 1px #e5e5e7;
  padding-left: 40px;
  transition: all 0.2s;
  background: rgba(255, 255, 255, 0.8);
}

.login-form :deep(.el-input__wrapper:hover) {
  box-shadow: 0 0 0 1px #7c3aed;
}

.login-form :deep(.el-input__wrapper.is-focus) {
  box-shadow: 0 0 0 2px #7c3aed;
}

.login-form :deep(.el-checkbox__input.is-checked .el-checkbox__inner) {
  background-color: #7c3aed;
  border-color: #7c3aed;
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
  color: #7c3aed;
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
  height: 48px;
  font-size: 16px;
  font-weight: 600;
  border-radius: 12px;
  background: linear-gradient(135deg, #7c3aed 0%, #5b21b6 100%);
  border: none;
  box-shadow: 0 4px 14px rgba(124, 58, 237, 0.3);
  transition: all 0.3s;
  letter-spacing: 2px;
}

.login-button:hover {
  transform: translateY(-2px);
  box-shadow: 0 6px 20px rgba(124, 58, 237, 0.4);
}

.login-button:active {
  transform: translateY(0);
}

.login-divider {
  display: flex;
  align-items: center;
  gap: 16px;
  margin: 24px 0;
}

.login-divider::before,
.login-divider::after {
  content: '';
  flex: 1;
  height: 1px;
  background: #e5e5e7;
}

.login-divider span {
  font-size: 13px;
  color: #86868b;
}

.social-login {
  display: flex;
  justify-content: center;
  gap: 16px;
  margin-bottom: 24px;
}

.social-btn {
  width: 48px;
  height: 48px;
  border-radius: 12px;
  border: 1px solid #e5e5e7;
  background: rgba(255, 255, 255, 0.8);
  cursor: pointer;
  display: flex;
  align-items: center;
  justify-content: center;
  font-size: 18px;
  color: #6e6e73;
  transition: all 0.2s;
}

.social-btn:hover {
  border-color: #7c3aed;
  color: #7c3aed;
  background: rgba(124, 58, 237, 0.05);
  transform: translateY(-2px);
}

.login-footer {
  margin-top: 24px;
  text-align: center;
  padding-top: 24px;
  border-top: 1px solid #e5e5e7;
}

.footer-text {
  font-size: 13px;
  color: #86868b;
  line-height: 1.6;
  margin: 0;
}

.footer-link {
  color: #7c3aed;
  text-decoration: none;
  font-weight: 500;
  transition: opacity 0.2s;
}

.footer-link:hover {
  opacity: 0.7;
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

.checking-spinner {
  margin-bottom: 20px;
  color: #7c3aed;
}

.checking-text {
  font-size: 16px;
  color: #6e6e73;
  margin: 0;
}

.login-side-info {
  position: absolute;
  right: 8%;
  top: 50%;
  transform: translateY(-50%);
  z-index: 10;
  max-width: 320px;
  animation: sideInfoEntry 0.8s ease-out 0.3s both;
}

@keyframes sideInfoEntry {
  from {
    opacity: 0;
    transform: translateY(-50%) translateX(30px);
  }
  to {
    opacity: 1;
    transform: translateY(-50%) translateX(0);
  }
}

.info-content {
  color: #ffffff;
  text-align: center;
}

.info-icon {
  width: 64px;
  height: 64px;
  margin: 0 auto 24px;
  background: rgba(255, 255, 255, 0.1);
  border-radius: 16px;
  display: flex;
  align-items: center;
  justify-content: center;
  font-size: 28px;
  color: #a78bfa;
  backdrop-filter: blur(10px);
  -webkit-backdrop-filter: blur(10px);
  border: 1px solid rgba(255, 255, 255, 0.1);
}

.info-title {
  font-size: 24px;
  font-weight: 600;
  margin: 0 0 12px 0;
  color: #ffffff;
}

.info-desc {
  font-size: 14px;
  color: rgba(255, 255, 255, 0.7);
  margin: 0 0 32px 0;
  line-height: 1.6;
}

.info-features {
  list-style: none;
  padding: 0;
  margin: 0;
  text-align: left;
}

.info-features li {
  display: flex;
  align-items: center;
  gap: 12px;
  padding: 12px 0;
  font-size: 14px;
  color: rgba(255, 255, 255, 0.8);
}

.info-features li i {
  color: #34c759;
  font-size: 16px;
}

@media (max-width: 1200px) {
  .login-side-info {
    display: none;
  }

  .login-wrapper {
    margin: 0 auto;
  }
}

@media (max-width: 768px) {
  .login-container {
    background: linear-gradient(180deg, #f5f5f7 0%, #e8e8ed 100%);
  }

  .yin-half {
    clip-path: polygon(0 0, 100% 0, 100% 50%, 0 50%);
  }

  .yang-half {
    clip-path: polygon(0 50%, 100% 50%, 100% 100%, 0 100%);
  }

  .login-wrapper {
    max-width: 100%;
    padding: 0 16px;
    margin: 0;
  }

  .login-card {
    padding: 36px 24px;
    border-radius: 20px;
  }

  .login-title {
    font-size: 26px;
  }

  .brand-logo {
    padding: 8px 16px;
    margin-bottom: 20px;
  }

  .logo-text {
    font-size: 13px;
  }

  .login-header {
    margin-bottom: 28px;
  }

  .grid-overlay,
  .gradient-orb {
    display: none;
  }
}

@media (max-width: 480px) {
  .login-card {
    padding: 28px 20px;
  }

  .login-title {
    font-size: 24px;
  }

  .social-btn {
    width: 44px;
    height: 44px;
  }
}
</style>
