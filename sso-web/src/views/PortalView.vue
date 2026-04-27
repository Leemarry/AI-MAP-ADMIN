<template>
  <div class="portal-container">
    <div class="portal-bg-decoration">
      <div class="bg-circle bg-circle-1"></div>
      <div class="bg-circle bg-circle-2"></div>
      <div class="bg-circle bg-circle-3"></div>
    </div>

    <div class="portal-wrapper">
      <div class="portal-header">
        <div class="brand-logo">
          <svg viewBox="0 0 24 24" fill="none" xmlns="http://www.w3.org/2000/svg" class="logo-icon">
            <path d="M12 2L2 7L12 12L22 7L12 2Z" fill="#0071e3"/>
            <path d="M2 17L12 22L22 17" stroke="#0071e3" stroke-width="2" stroke-linecap="round" stroke-linejoin="round"/>
            <path d="M2 12L12 17L22 12" stroke="#0071e3" stroke-width="2" stroke-linecap="round" stroke-linejoin="round"/>
          </svg>
          <span class="logo-text">SSO</span>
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
          <div class="card-badge" v-if="system.badge">{{ system.badge }}</div>
          <div class="card-icon" :style="{ backgroundColor: system.iconBg }">
            <el-icon :size="32" :color="system.iconColor">
              <component :is="system.icon" />
            </el-icon>
          </div>
          <h3 class="card-title">{{ system.name }}</h3>
          <p class="card-desc">{{ system.description }}</p>
          <div class="card-footer">
            <span class="card-status">
              <span class="status-dot"></span>
              可用
            </span>
            <span class="card-arrow">
              <el-icon :size="18">
                <ArrowRight />
              </el-icon>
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
import { OfficeBuilding, Location, Setting, DataAnalysis, ChatDotRound, Document, ArrowRight } from '@element-plus/icons-vue'
import request from '../services/axios'

const appSystems = ref([
  {
    id: 1,
    name: '后台管理系统',
    description: '系统配置、用户管理、权限控制与日志审计',
    url: 'http://localhost:8023/admin.html#/',
    icon: OfficeBuilding,
    iconColor: '#0071e3',
    iconBg: 'rgba(0, 113, 227, 0.1)',
    badge: '常用'
  },
  {
    id: 2,
    name: '地图应用系统',
    description: '地图展示、数据可视化与空间分析',
    url: 'http://localhost:8023/mapbox.html#/',
    icon: Location,
    iconColor: '#34c759',
    iconBg: 'rgba(52, 199, 89, 0.1)'
  },
  {
    id: 3,
    name: '数据分析平台',
    description: '业务数据统计、报表生成与趋势分析',
    url: 'http://localhost:8023/analytics.html#/',
    icon: DataAnalysis,
    iconColor: '#ff9500',
    iconBg: 'rgba(255, 149, 0, 0.1)',
    badge: '新'
  },
  {
    id: 4,
    name: '系统配置中心',
    description: '应用配置、参数管理与环境设置',
    url: 'http://localhost:8023/config.html#/',
    icon: Setting,
    iconColor: '#5856d6',
    iconBg: 'rgba(88, 86, 214, 0.1)'
  },
  {
    id: 5,
    name: '文档管理中心',
    description: '文档存储、版本管理与协作共享',
    url: 'http://localhost:8023/docs.html#/',
    icon: Document,
    iconColor: '#007aff',
    iconBg: 'rgba(0, 122, 255, 0.1)'
  },
  {
    id: 6,
    name: '消息通知中心',
    description: '站内消息、邮件通知与消息订阅',
    url: 'http://localhost:8023/message.html#/',
    icon: ChatDotRound,
    iconColor: '#ff2d55',
    iconBg: 'rgba(255, 45, 85, 0.1)'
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
  background: linear-gradient(180deg, #f5f5f7 0%, #ffffff 100%);
  position: relative;
  overflow: hidden;
}

.portal-bg-decoration {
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
  right: -100px;
}

.bg-circle-2 {
  width: 500px;
  height: 500px;
  background: radial-gradient(circle, rgba(52, 199, 89, 0.06) 0%, transparent 70%);
  bottom: -150px;
  left: -100px;
}

.bg-circle-3 {
  width: 300px;
  height: 300px;
  background: radial-gradient(circle, rgba(255, 149, 0, 0.05) 0%, transparent 70%);
  top: 50%;
  left: 50%;
  transform: translate(-50%, -50%);
}

.portal-wrapper {
  position: relative;
  z-index: 1;
  width: 100%;
  max-width: 1200px;
  padding: 48px 24px;
}

.portal-header {
  text-align: center;
  margin-bottom: 56px;
}

.brand-logo {
  display: inline-flex;
  align-items: center;
  gap: 10px;
  margin-bottom: 24px;
  padding: 12px 24px;
  background: rgba(0, 113, 227, 0.05);
  border-radius: 100px;
}

.logo-icon {
  width: 32px;
  height: 32px;
}

.logo-text {
  font-size: 18px;
  font-weight: 600;
  color: #0071e3;
  letter-spacing: 2px;
}

.portal-title {
  font-size: 42px;
  font-weight: 700;
  color: #1d1d1f;
  margin: 0 0 16px 0;
  letter-spacing: -1px;
}

.portal-subtitle {
  font-size: 18px;
  color: #86868b;
  font-weight: 400;
  margin: 0;
  max-width: 500px;
  margin: 0 auto;
}

.portal-grid {
  display: grid;
  grid-template-columns: repeat(3, 1fr);
  gap: 24px;
  margin-bottom: 48px;
}

.portal-card {
  background: #ffffff;
  border-radius: 20px;
  box-shadow: 0 4px 20px rgba(0, 0, 0, 0.06);
  padding: 32px 28px;
  cursor: pointer;
  transition: all 0.3s cubic-bezier(0.25, 0.8, 0.25, 1);
  position: relative;
  overflow: hidden;
  border: 1px solid rgba(0, 0, 0, 0.04);
}

.portal-card:hover {
  transform: translateY(-6px);
  box-shadow: 0 16px 40px rgba(0, 0, 0, 0.12);
  border-color: rgba(0, 113, 227, 0.2);
}

.portal-card:active {
  transform: translateY(-2px);
}

.card-badge {
  position: absolute;
  top: 20px;
  right: 20px;
  padding: 4px 12px;
  background: linear-gradient(135deg, #0071e3 0%, #0077ed 100%);
  color: #ffffff;
  font-size: 12px;
  font-weight: 600;
  border-radius: 100px;
}

.card-icon {
  width: 56px;
  height: 56px;
  display: flex;
  align-items: center;
  justify-content: center;
  border-radius: 14px;
  margin-bottom: 20px;
}

.card-title {
  font-size: 20px;
  font-weight: 600;
  color: #1d1d1f;
  margin: 0 0 10px 0;
  letter-spacing: -0.3px;
}

.card-desc {
  font-size: 14px;
  color: #86868b;
  line-height: 1.6;
  margin: 0 0 20px 0;
}

.card-footer {
  display: flex;
  justify-content: space-between;
  align-items: center;
  padding-top: 16px;
  border-top: 1px solid #f5f5f7;
}

.card-status {
  display: flex;
  align-items: center;
  gap: 6px;
  font-size: 13px;
  color: #34c759;
  font-weight: 500;
}

.status-dot {
  width: 8px;
  height: 8px;
  background: #34c759;
  border-radius: 50%;
  animation: pulse 2s infinite;
}

@keyframes pulse {
  0%, 100% { opacity: 1; }
  50% { opacity: 0.5; }
}

.card-arrow {
  color: #0071e3;
  opacity: 0;
  transform: translateX(-8px);
  transition: all 0.3s;
}

.portal-card:hover .card-arrow {
  opacity: 1;
  transform: translateX(0);
}

.portal-footer {
  text-align: center;
  padding-top: 32px;
  border-top: 1px solid #f5f5f7;
}

.footer-info {
  display: flex;
  justify-content: center;
  align-items: center;
  gap: 12px;
  font-size: 13px;
  color: #86868b;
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
  .portal-wrapper {
    padding: 32px 16px;
  }

  .portal-title {
    font-size: 32px;
  }

  .portal-subtitle {
    font-size: 16px;
  }

  .portal-grid {
    grid-template-columns: 1fr;
    gap: 16px;
  }

  .portal-card {
    padding: 28px 24px;
  }
}

@media (max-width: 480px) {
  .portal-title {
    font-size: 26px;
  }

  .portal-subtitle {
    font-size: 14px;
  }

  .card-title {
    font-size: 18px;
  }

  .card-desc {
    font-size: 13px;
  }

  .brand-logo {
    padding: 10px 18px;
  }

  .logo-icon {
    width: 26px;
    height: 26px;
  }

  .logo-text {
    font-size: 16px;
  }
}
</style>
