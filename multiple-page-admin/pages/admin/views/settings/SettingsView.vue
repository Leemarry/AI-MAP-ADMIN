<template>
  <div class="settings-view">
    <h1>系统设置</h1>
    <el-card>
      <el-form :model="basicForm" label-width="120px" style="max-width: 600px;">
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
          <el-button type="primary">保存设置</el-button>
        </el-form-item>
      </el-form>
    </el-card>
    <el-card style="margin-top: 16px;">
      <el-form :model="securityForm" label-width="120px" style="max-width: 600px;">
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
          <el-button type="primary">保存设置</el-button>
        </el-form-item>
      </el-form>
    </el-card>
    <el-card style="margin-top: 16px;">
      <el-form :model="notificationForm" label-width="120px" style="max-width: 600px;">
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
          <el-button type="primary">保存设置</el-button>
        </el-form-item>
      </el-form>
    </el-card>
  </div>
</template>

<script setup>
import { reactive } from 'vue'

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

<style scoped>
.settings-view h1 {
  font-size: 24px;
  font-weight: 600;
  margin-bottom: 20px;
  color: #1d1d1f;
}
</style>
