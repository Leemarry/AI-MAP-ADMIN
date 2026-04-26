<template>
  <div class="portal-container">
    <div class="portal-wrapper">
      <div class="portal-header">
        <h1 class="portal-title">欢迎使用SSO门户</h1>
        <p class="portal-subtitle">选择您要访问的业务系统</p>
      </div>

      <div class="portal-grid">
        <div
          v-for="system in appSystems"
          :key="system.id"
          class="portal-card"
          @click="handleSystemClick(system)"
        >
          <div class="card-icon">
            <el-icon :size="48" :color="system.iconColor">
              <component :is="system.icon" />
            </el-icon>
          </div>
          <h3 class="card-title">{{ system.name }}</h3>
          <p class="card-desc">{{ system.description }}</p>
          <div class="card-arrow">
            <el-icon :size="20">
              <ArrowRight />
            </el-icon>
          </div>
        </div>
      </div>
    </div>
  </div>
</template>

<script setup>
import { ref } from 'vue'
import { ElMessage } from 'element-plus'
import { OfficeBuilding, Location, ArrowRight } from '@element-plus/icons-vue'
import request from '../services/axios'
// http://localhost:8024/index.html#/
const appSystems = ref([
  {
    id: 1,
    name: '后台管理系统',
    description: '系统配置、用户管理、权限控制',
    url: 'http://localhost:8024/admin.html#/',
    icon: OfficeBuilding,
    iconColor: '#0071e3'
  },
  {
    id: 2,
    name: '地图应用系统',
    description: '地图展示、数据可视化、空间分析',
    url: 'http://localhost:8024/mapbox.html#/',
    icon: Location,
    iconColor: '#34c759'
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

.portal-container::before {
  content: '';
  position: absolute;
  top: -50%;
  left: -50%;
  width: 200%;
  height: 200%;
  background: radial-gradient(circle, rgba(0, 113, 227, 0.05) 0%, transparent 50%);
  pointer-events: none;
}

.portal-wrapper {
  position: relative;
  z-index: 1;
  width: 100%;
  max-width: 960px;
  padding: 48px 24px;
}

.portal-header {
  text-align: center;
  margin-bottom: 48px;
}

.portal-title {
  font-size: 40px;
  font-weight: 600;
  color: #1d1d1f;
  margin: 0 0 12px 0;
  letter-spacing: -0.5px;
}

.portal-subtitle {
  font-size: 18px;
  color: #86868b;
  font-weight: 400;
  margin: 0;
}

.portal-grid {
  display: grid;
  grid-template-columns: repeat(auto-fit, minmax(280px, 1fr));
  gap: 24px;
}

.portal-card {
  background: #ffffff;
  border-radius: 18px;
  box-shadow: 0 4px 20px rgba(0, 0, 0, 0.08);
  padding: 40px 32px;
  cursor: pointer;
  transition: all 0.3s cubic-bezier(0.25, 0.8, 0.25, 1);
  position: relative;
  overflow: hidden;
}

.portal-card:hover {
  transform: translateY(-6px);
  box-shadow: 0 12px 32px rgba(0, 0, 0, 0.12);
}

.portal-card:active {
  transform: translateY(-2px);
}

.card-icon {
  width: 64px;
  height: 64px;
  display: flex;
  align-items: center;
  justify-content: center;
  margin-bottom: 20px;
}

.card-title {
  font-size: 22px;
  font-weight: 600;
  color: #1d1d1f;
  margin: 0 0 12px 0;
  letter-spacing: -0.3px;
}

.card-desc {
  font-size: 15px;
  color: #86868b;
  line-height: 1.6;
  margin: 0;
}

.card-arrow {
  position: absolute;
  top: 32px;
  right: 32px;
  color: #0071e3;
  opacity: 0;
  transform: translateX(-8px);
  transition: all 0.3s;
}

.portal-card:hover .card-arrow {
  opacity: 1;
  transform: translateX(0);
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
    padding: 32px 24px;
  }
}

@media (max-width: 480px) {
  .portal-title {
    font-size: 28px;
  }

  .portal-subtitle {
    font-size: 14px;
  }

  .card-title {
    font-size: 18px;
  }

  .card-desc {
    font-size: 14px;
  }
}
</style>
