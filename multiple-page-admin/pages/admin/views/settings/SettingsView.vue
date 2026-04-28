<template>
  <div class="settings-view">
    <BreadcrumbNav />

    <div class="page-header">
      <h1 class="page-title"><i class="fa-solid fa-gear"></i>系统设置</h1>
      <p class="page-desc">配置系统基本参数、安全选项和通知偏好。</p>
    </div>

    <div class="settings-grid">
      <div class="page-card settings-card">
        <div class="card-title">
          <i class="fa-solid fa-globe"></i>
          基本设置
        </div>
        <el-form :model="basicForm" label-width="120px">
          <el-form-item label="网站名称">
            <el-input v-model="basicForm.siteName" />
          </el-form-item>
          <el-form-item label="网站描述">
            <el-input v-model="basicForm.siteDesc" type="textarea" :rows="3" />
          </el-form-item>
          <el-form-item label="网站Logo">
            <el-input v-model="basicForm.logo" placeholder="请输入Logo URL" />
          </el-form-item>
          <el-form-item>
            <el-button type="primary">
              <i class="fa-solid fa-check"></i>
              保存设置
            </el-button>
          </el-form-item>
        </el-form>
      </div>

      <div class="page-card settings-card">
        <div class="card-title">
          <i class="fa-solid fa-shield-halved"></i>
          安全设置
        </div>
        <el-form :model="securityForm" label-width="120px">
          <el-form-item label="登录验证码">
            <el-switch v-model="securityForm.captcha" />
          </el-form-item>
          <el-form-item label="两步验证">
            <el-switch v-model="securityForm.twoFactor" />
          </el-form-item>
          <el-form-item label="密码最小长度">
            <el-input-number v-model="securityForm.minPasswordLength" :min="6" :max="20" />
          </el-form-item>
          <el-form-item>
            <el-button type="primary">
              <i class="fa-solid fa-check"></i>
              保存设置
            </el-button>
          </el-form-item>
        </el-form>
      </div>

      <div class="page-card settings-card">
        <div class="card-title">
          <i class="fa-solid fa-bell"></i>
          通知设置
        </div>
        <el-form :model="notificationForm" label-width="120px">
          <el-form-item label="邮件通知">
            <el-switch v-model="notificationForm.email" />
          </el-form-item>
          <el-form-item label="短信通知">
            <el-switch v-model="notificationForm.sms" />
          </el-form-item>
          <el-form-item label="站内通知">
            <el-switch v-model="notificationForm.internal" />
          </el-form-item>
          <el-form-item>
            <el-button type="primary">
              <i class="fa-solid fa-check"></i>
              保存设置
            </el-button>
          </el-form-item>
        </el-form>
      </div>
    </div>
  </div>
</template>

<script setup>
import { reactive } from 'vue'
import BreadcrumbNav from '@admin/components/BreadcrumbNav.vue'

const basicForm = reactive({
  siteName: 'MPA Demo',
  siteDesc: '多页面应用演示',
  logo: ''
})

const securityForm = reactive({
  captcha: true,
  twoFactor: false,
  minPasswordLength: 8
})

const notificationForm = reactive({
  email: true,
  sms: false,
  internal: true
})
</script>

<style scoped lang="scss">
.settings-view {
  animation: fadeIn 0.3s ease;
}

@keyframes fadeIn {
  from { opacity: 0; transform: translateY(8px); }
  to { opacity: 1; transform: translateY(0); }
}

.page-header {
  margin-bottom: 24px;
}

.page-title {
  font-size: 24px;
  font-weight: 600;
  color: var(--text-primary);
  margin: 0 0 8px 0;
  letter-spacing: -0.01em;
  display: flex;
  align-items: center;
  gap: 10px;

  i {
    color: var(--color-primary);
    font-size: 20px;
  }
}

.page-desc {
  font-size: 14px;
  color: var(--text-secondary);
  margin: 0;
}

.settings-grid {
  display: grid;
  grid-template-columns: repeat(2, 1fr);
  gap: 16px;
}

.page-card {
  background: var(--bg-card);
  border: 1px solid var(--border-card);
  border-radius: $radius-lg;
  padding: 24px;
  box-shadow: var(--shadow-sm);
  transition: box-shadow 0.2s ease;

  &:hover {
    box-shadow: var(--shadow-md);
  }
}

.card-title {
  font-size: 16px;
  font-weight: 600;
  color: var(--text-primary);
  margin-bottom: 20px;
  display: flex;
  align-items: center;
  gap: 8px;

  i {
    color: var(--color-primary);
    font-size: 14px;
  }
}

.el-button {
  display: inline-flex;
  align-items: center;
  gap: 6px;
}

@media (max-width: 1024px) {
  .settings-grid {
    grid-template-columns: 1fr;
  }
}
</style>
