<template>
  <div class="portal-container">
    <div class="portal-bg-yinyang">
      <div class="yin-half"></div>
      <div class="yang-half"></div>
    </div>

    <div class="portal-bg-decoration">
      <div class="floating-shape shape-1"></div>
      <div class="floating-shape shape-2"></div>
      <div class="floating-shape shape-3"></div>
      <div class="floating-shape shape-4"></div>
      <div class="floating-shape shape-5"></div>
      <div class="floating-shape shape-6"></div>
      <div class="floating-shape shape-7"></div>
      <div class="floating-shape shape-8"></div>
      <div class="grid-overlay"></div>
      <div class="gradient-orb orb-1"></div>
      <div class="gradient-orb orb-2"></div>
      <div class="gradient-orb orb-3"></div>
      <div class="gradient-orb orb-4"></div>
    </div>

    <div class="portal-wrapper">
      <div class="portal-header">
        <div class="brand-logo">
          <svg viewBox="0 0 24 24" fill="none" xmlns="http://www.w3.org/2000/svg" class="logo-icon">
            <path d="M12 2L2 7L12 12L22 7L12 2Z" fill="currentColor"/>
            <path d="M2 17L12 22L22 17" stroke="currentColor" stroke-width="2" stroke-linecap="round" stroke-linejoin="round"/>
            <path d="M2 12L12 17L22 12" stroke="currentColor" stroke-width="2" stroke-linecap="round" stroke-linejoin="round"/>
          </svg>
          <span class="logo-text">SSO 门户</span>
        </div>
        <h1 class="portal-title">欢迎使用统一身份认证</h1>
        <p class="portal-subtitle">选择您要访问的业务系统，安全快捷地进入您的工作空间</p>
      </div>

      <div class="portal-grid">
        <div
          v-for="system in appSystems"
          :key="system.id"
          class="portal-card"
          @click="handleSystemClick(system)"
        >
          <div class="card-glow"></div>
          <div class="card-badge" v-if="system.badge">
            <span class="badge-dot"></span>
            {{ system.badge }}
          </div>
          <div class="card-icon" :style="{ background: system.iconBg }">
            <i :class="system.icon" :style="{ color: system.iconColor }"></i>
          </div>
          <h3 class="card-title">{{ system.name }}</h3>
          <p class="card-desc">{{ system.description }}</p>
          <div class="card-footer">
            <span class="card-status">
              <span class="status-dot"></span>
              可用
            </span>
            <span class="card-arrow">
              <i class="fa-solid fa-arrow-right"></i>
            </span>
          </div>
        </div>
      </div>

      <div class="portal-footer">
        <div class="footer-info">
          <span class="footer-version">SSO Portal v2.0</span>
          <span class="footer-divider">|</span>
          <span class="footer-copyright">© 2026 统一身份认证中心</span>
        </div>
      </div>
    </div>
  </div>
</template>

<script setup>
import { ref } from 'vue'
import { ElMessage } from 'element-plus'
import request from '../services/axios'

const appSystems = ref([
  {
    id: 1,
    name: '后台管理系统',
    description: '系统配置、用户管理、权限控制与日志审计',
    url: 'http://localhost:8023/admin.html#/',
    icon: 'fa-solid fa-gear',
    iconColor: '#7c3aed',
    iconBg: 'rgba(124, 58, 237, 0.1)',
    badge: '常用'
  },
  {
    id: 2,
    name: '地图应用系统',
    description: '地图展示、数据可视化与空间分析',
    url: 'http://localhost:8023/mapbox.html#/',
    icon: 'fa-solid fa-map-location-dot',
    iconColor: '#10b981',
    iconBg: 'rgba(16, 185, 129, 0.1)'
  },
  {
    id: 3,
    name: '数据分析平台',
    description: '业务数据统计、报表生成与趋势分析',
    url: 'http://localhost:8023/analytics.html#/',
    icon: 'fa-solid fa-chart-line',
    iconColor: '#f59e0b',
    iconBg: 'rgba(245, 158, 11, 0.1)',
    badge: '新'
  },
  {
    id: 4,
    name: '系统配置中心',
    description: '应用配置、参数管理与环境设置',
    url: 'http://localhost:8023/config.html#/',
    icon: 'fa-solid fa-sliders',
    iconColor: '#5b21b6',
    iconBg: 'rgba(91, 33, 182, 0.1)'
  },
  {
    id: 5,
    name: '文档管理中心',
    description: '文档存储、版本管理与协作共享',
    url: 'http://localhost:8023/docs.html#/',
    icon: 'fa-solid fa-file-lines',
    iconColor: '#3b82f6',
    iconBg: 'rgba(59, 130, 246, 0.1)'
  },
  {
    id: 6,
    name: '消息通知中心',
    description: '站内消息、邮件通知与消息订阅',
    url: 'http://localhost:8023/message.html#/',
    icon: 'fa-solid fa-bell',
    iconColor: '#ef4444',
    iconBg: 'rgba(239, 68, 68, 0.1)'
  }
])

const handleSystemClick = async (system) => {
  try {
    const ticket = await request.get('/sso/auth/getTicket')
    const separator = system.url.includes('?') ? '&' : '?'
    window.location.href = `${system.url}${separator}ticket=${ticket}`
  } catch (error) {
    console.error('获取 ticket 失败:', error)
    ElMessage.error('获取登录凭证失败，请稍后重试')
  }
}
</script>

<style scoped>
.portal-container {
  width: 100%;
  min-height: 100vh;
  display: flex;
  align-items: center;
  justify-content: center;
  position: relative;
  overflow: hidden;
  background: linear-gradient(135deg, #f5f5f7 0%, #e8e8ed 50%, #1a1a2e 50%, #0f0f1a 100%);
}

.portal-bg-yinyang {
  position: absolute;
  inset: 0;
  pointer-events: none;
  overflow: hidden;
}

.yin-half {
  position: absolute;
  width: 100%;
  height: 100%;
  background: linear-gradient(135deg, #f5f5f7 0%, #e8e8ed 100%);
  clip-path: polygon(0 0, 100% 0, 0 100%);
}

.yang-half {
  position: absolute;
  width: 100%;
  height: 100%;
  background: linear-gradient(135deg, #1a1a2e 0%, #0f0f1a 100%);
  clip-path: polygon(100% 0, 100% 100%, 0 100%);
}

.portal-bg-decoration {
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

.shape-7 {
  width: 90px;
  height: 90px;
  background: rgba(124, 58, 237, 0.06);
  bottom: 30%;
  right: 20%;
  animation: float 12s ease-in-out infinite;
}

.shape-8 {
  width: 45px;
  height: 45px;
  background: rgba(59, 130, 246, 0.07);
  top: 45%;
  left: 25%;
  animation: float 8s ease-in-out infinite reverse;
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

.orb-4 {
  width: 200px;
  height: 200px;
  background: rgba(245, 158, 11, 0.08);
  bottom: 20%;
  left: 20%;
  animation: orbMove 14s ease-in-out infinite reverse;
}

@keyframes orbMove {
  0%, 100% { transform: translate(0, 0) scale(1); }
  25% { transform: translate(30px, -20px) scale(1.1); }
  50% { transform: translate(-20px, 30px) scale(0.9); }
  75% { transform: translate(20px, 20px) scale(1.05); }
}

.portal-wrapper {
  position: relative;
  z-index: 10;
  width: 100%;
  max-width: 1200px;
  padding: 48px 24px;
}

.portal-header {
  text-align: center;
  margin-bottom: 48px;
  animation: fadeInUp 0.6s ease-out;
}

@keyframes fadeInUp {
  from {
    opacity: 0;
    transform: translateY(20px);
  }
  to {
    opacity: 1;
    transform: translateY(0);
  }
}

.brand-logo {
  display: inline-flex;
  align-items: center;
  gap: 10px;
  margin-bottom: 20px;
  padding: 10px 20px;
  background: rgba(255, 255, 255, 0.1);
  backdrop-filter: blur(10px);
  -webkit-backdrop-filter: blur(10px);
  border: 1px solid rgba(255, 255, 255, 0.15);
  border-radius: 100px;
  color: #7c3aed;
}

.logo-icon {
  width: 28px;
  height: 28px;
}

.logo-text {
  font-size: 16px;
  font-weight: 600;
  color: #7c3aed;
  letter-spacing: 2px;
}

.portal-title {
  font-size: 40px;
  font-weight: 700;
  color: #1d1d1f;
  margin: 0 0 12px 0;
  letter-spacing: -1px;
}

.portal-subtitle {
  font-size: 16px;
  color: #6e6e73;
  font-weight: 400;
  margin: 0 auto;
  max-width: 500px;
}

.portal-grid {
  display: grid;
  grid-template-columns: repeat(3, 1fr);
  gap: 20px;
  margin-bottom: 40px;
}

.portal-card {
  position: relative;
  background: rgba(255, 255, 255, 0.85);
  backdrop-filter: blur(16px);
  -webkit-backdrop-filter: blur(16px);
  border-radius: 20px;
  box-shadow:
    0 4px 20px rgba(0, 0, 0, 0.06),
    0 0 0 1px rgba(255, 255, 255, 0.4);
  padding: 28px 24px;
  cursor: pointer;
  transition: all 0.3s cubic-bezier(0.25, 0.8, 0.25, 1);
  overflow: hidden;
  border: 1px solid rgba(255, 255, 255, 0.3);
  animation: fadeInUp 0.6s ease-out backwards;
}

.portal-card:nth-child(1) { animation-delay: 0.1s; }
.portal-card:nth-child(2) { animation-delay: 0.15s; }
.portal-card:nth-child(3) { animation-delay: 0.2s; }
.portal-card:nth-child(4) { animation-delay: 0.25s; }
.portal-card:nth-child(5) { animation-delay: 0.3s; }
.portal-card:nth-child(6) { animation-delay: 0.35s; }

.portal-card:hover {
  transform: translateY(-6px);
  box-shadow:
    0 16px 40px rgba(0, 0, 0, 0.12),
    0 0 0 1px rgba(124, 58, 237, 0.2);
}

.portal-card:active {
  transform: translateY(-2px);
}

.card-glow {
  position: absolute;
  top: -50%;
  left: -50%;
  width: 200%;
  height: 200%;
  background: radial-gradient(circle at 30% 30%, rgba(124, 58, 237, 0.04) 0%, transparent 50%);
  pointer-events: none;
  opacity: 0;
  transition: opacity 0.3s;
}

.portal-card:hover .card-glow {
  opacity: 1;
}

.card-badge {
  position: absolute;
  top: 16px;
  right: 16px;
  padding: 4px 10px;
  background: linear-gradient(135deg, #7c3aed 0%, #5b21b6 100%);
  color: #ffffff;
  font-size: 11px;
  font-weight: 600;
  border-radius: 100px;
  display: flex;
  align-items: center;
  gap: 4px;
}

.badge-dot {
  width: 6px;
  height: 6px;
  background: #ffffff;
  border-radius: 50%;
}

.card-icon {
  width: 52px;
  height: 52px;
  display: flex;
  align-items: center;
  justify-content: center;
  border-radius: 14px;
  margin-bottom: 16px;
  font-size: 22px;
}

.card-title {
  font-size: 18px;
  font-weight: 600;
  color: #1d1d1f;
  margin: 0 0 8px 0;
  letter-spacing: -0.3px;
}

.card-desc {
  font-size: 13px;
  color: #6e6e73;
  line-height: 1.5;
  margin: 0 0 16px 0;
}

.card-footer {
  display: flex;
  justify-content: space-between;
  align-items: center;
  padding-top: 16px;
  border-top: 1px solid rgba(0, 0, 0, 0.06);
}

.card-status {
  display: flex;
  align-items: center;
  gap: 6px;
  font-size: 12px;
  color: #10b981;
  font-weight: 500;
}

.status-dot {
  width: 8px;
  height: 8px;
  background: #10b981;
  border-radius: 50%;
  animation: pulse 2s infinite;
}

@keyframes pulse {
  0%, 100% { opacity: 1; }
  50% { opacity: 0.5; }
}

.card-arrow {
  color: #7c3aed;
  opacity: 0;
  transform: translateX(-8px);
  transition: all 0.3s;
  font-size: 14px;
}

.portal-card:hover .card-arrow {
  opacity: 1;
  transform: translateX(0);
}

.portal-footer {
  text-align: center;
  padding-top: 24px;
  border-top: 1px solid rgba(255, 255, 255, 0.1);
}

.footer-info {
  display: flex;
  justify-content: center;
  align-items: center;
  gap: 12px;
  font-size: 13px;
  color: #6e6e73;
}

.footer-divider {
  color: #d2d2d7;
}

@media (max-width: 1024px) {
  .portal-grid {
    grid-template-columns: repeat(2, 1fr);
  }
}

@media (max-width: 768px) {
  .portal-container {
    background: linear-gradient(180deg, #f5f5f7 0%, #e8e8ed 100%);
  }

  .yin-half {
    clip-path: polygon(0 0, 100% 0, 100% 50%, 0 50%);
  }

  .yang-half {
    clip-path: polygon(0 50%, 100% 50%, 100% 100%, 0 100%);
  }

  .portal-wrapper {
    padding: 32px 16px;
  }

  .portal-title {
    font-size: 28px;
  }

  .portal-subtitle {
    font-size: 14px;
  }

  .portal-grid {
    grid-template-columns: 1fr;
    gap: 16px;
  }

  .portal-card {
    padding: 24px 20px;
  }

  .grid-overlay,
  .gradient-orb {
    display: none;
  }
}

@media (max-width: 480px) {
  .portal-title {
    font-size: 24px;
  }

  .portal-subtitle {
    font-size: 13px;
  }

  .card-title {
    font-size: 16px;
  }

  .card-desc {
    font-size: 12px;
  }

  .brand-logo {
    padding: 8px 16px;
  }

  .logo-icon {
    width: 24px;
    height: 24px;
  }

  .logo-text {
    font-size: 14px;
  }
}
</style>
