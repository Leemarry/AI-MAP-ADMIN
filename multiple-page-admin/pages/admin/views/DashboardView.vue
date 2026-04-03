<template>
  <div class="dashboard-view">
    <h1>仪表盘</h1>
    <el-row :gutter="20">
      <el-col :span="6">
        <el-card class="stat-card">
          <div class="stat-content">
            <div class="stat-icon users">👥</div>
            <div class="stat-info">
              <div class="stat-value">1,234</div>
              <div class="stat-label">总用户数</div>
            </div>
          </div>
        </el-card>
      </el-col>
      <el-col :span="6">
        <el-card class="stat-card">
          <div class="stat-content">
            <div class="stat-icon articles">📄</div>
            <div class="stat-info">
              <div class="stat-value">567</div>
              <div class="stat-label">文章数量</div>
            </div>
          </div>
        </el-card>
      </el-col>
      <el-col :span="6">
        <el-card class="stat-card">
          <div class="stat-content">
            <div class="stat-icon views">👁️</div>
            <div class="stat-info">
              <div class="stat-value">89,012</div>
              <div class="stat-label">总访问量</div>
            </div>
          </div>
        </el-card>
      </el-col>
      <el-col :span="6">
        <el-card class="stat-card">
          <div class="stat-content">
            <div class="stat-icon revenue">💰</div>
            <div class="stat-info">
              <div class="stat-value">¥45,678</div>
              <div class="stat-label">总收入</div>
            </div>
          </div>
        </el-card>
      </el-col>
    </el-row>

    <el-row :gutter="20" style="margin-top: 20px;">
      <el-col :span="16">
        <el-card>
          <template #header>
            <div class="card-header">
              <span>最近活动</span>
            </div>
          </template>
          <el-table :data="activities" style="width: 100%">
            <el-table-column prop="user" label="用户" width="120" />
            <el-table-column prop="action" label="操作" />
            <el-table-column prop="time" label="时间" width="180" />
          </el-table>
        </el-card>
      </el-col>
      <el-col :span="8">
        <el-card>
          <template #header>
            <div class="card-header">
              <span>快捷操作</span>
            </div>
          </template>
          <div class="quick-actions">
            <el-button type="primary" style="width: 100%; margin-bottom: 12px;">添加新用户</el-button>
            <el-button style="width: 100%; margin-bottom: 12px;">发布文章</el-button>
            <el-button style="width: 100%;">查看报告</el-button>
          </div>
        </el-card>
      </el-col>
    </el-row>
  </div>
</template>

<script setup>
import { ref } from 'vue'

const activities = ref([
  { user: '张三', action: '发布了新文章', time: '2024-01-15 10:30' },
  { user: '李四', action: '注册了新账号', time: '2024-01-15 09:45' },
  { user: '王五', action: '更新了个人资料', time: '2024-01-15 09:20' },
  { user: '赵六', action: '评论了文章', time: '2024-01-15 08:55' },
  { user: '钱七', action: '收藏了文章', time: '2024-01-15 08:30' }
])
</script>

<style scoped>
.dashboard-view h1 {
  font-size: 24px;
  font-weight: 600;
  margin-bottom: 20px;
  color: #1d1d1f;
}

.stat-card {
  border: none;
  border-radius: 8px;
}

.stat-content {
  display: flex;
  align-items: center;
  gap: 16px;
}

.stat-icon {
  width: 56px;
  height: 56px;
  border-radius: 12px;
  display: flex;
  align-items: center;
  justify-content: center;
  font-size: 28px;
}

.stat-icon.users {
  background: #e6f7ff;
}

.stat-icon.articles {
  background: #f6ffed;
}

.stat-icon.views {
  background: #fff7e6;
}

.stat-icon.revenue {
  background: #fff1f0;
}

.stat-info {
  flex: 1;
}

.stat-value {
  font-size: 24px;
  font-weight: 600;
  color: #1d1d1f;
}

.stat-label {
  font-size: 14px;
  color: #8c8c8c;
}

.card-header {
  font-weight: 600;
}

.quick-actions {
  padding: 8px 0;
}
</style>
