<template>
  <div class="dashboard-view">
    <BreadcrumbNav />

    <div class="page-header">
      <h1 class="page-title">仪表盘</h1>
      <p class="page-desc">欢迎回来，{{ displayName }}。以下是您的工作概览。</p>
    </div>

    <div class="stats-grid">
      <div class="stat-card">
        <div class="stat-icon" style="background: rgba(124, 58, 237, 0.1); color: var(--color-primary);">
          <i class="fa-solid fa-users"></i>
        </div>
        <div class="stat-info">
          <div class="stat-value">1,234</div>
          <div class="stat-label">总用户数</div>
        </div>
        <div class="stat-change positive">
          <i class="fa-solid fa-arrow-up"></i>
          12.5%
        </div>
      </div>

      <div class="stat-card">
        <div class="stat-icon" style="background: rgba(59, 130, 246, 0.1); color: var(--color-secondary);">
          <i class="fa-solid fa-file-lines"></i>
        </div>
        <div class="stat-info">
          <div class="stat-value">567</div>
          <div class="stat-label">文章数量</div>
        </div>
        <div class="stat-change positive">
          <i class="fa-solid fa-arrow-up"></i>
          8.2%
        </div>
      </div>

      <div class="stat-card">
        <div class="stat-icon" style="background: rgba(16, 185, 129, 0.1); color: var(--color-success);">
          <i class="fa-solid fa-eye"></i>
        </div>
        <div class="stat-info">
          <div class="stat-value">89,012</div>
          <div class="stat-label">总访问量</div>
        </div>
        <div class="stat-change positive">
          <i class="fa-solid fa-arrow-up"></i>
          23.1%
        </div>
      </div>

      <div class="stat-card">
        <div class="stat-icon" style="background: rgba(245, 158, 11, 0.1); color: var(--color-warning);">
          <i class="fa-solid fa-sack-dollar"></i>
        </div>
        <div class="stat-info">
          <div class="stat-value">¥45,678</div>
          <div class="stat-label">总收入</div>
        </div>
        <div class="stat-change negative">
          <i class="fa-solid fa-arrow-down"></i>
          3.4%
        </div>
      </div>
    </div>

    <div class="dashboard-grid">
      <div class="dashboard-card activities-card">
        <div class="card-header">
          <h3 class="card-title">
            <i class="fa-solid fa-clock-rotate-left"></i>
            最近活动
          </h3>
          <el-button text size="small" class="view-all-btn">查看全部</el-button>
        </div>
        <div class="activity-list">
          <div
            v-for="(activity, index) in activities"
            :key="index"
            class="activity-item"
          >
            <div class="activity-avatar">
              <i :class="activity.icon"></i>
            </div>
            <div class="activity-content">
              <p class="activity-text">
                <strong>{{ activity.user }}</strong>
                {{ activity.action }}
              </p>
              <span class="activity-time">{{ activity.time }}</span>
            </div>
          </div>
        </div>
      </div>

      <div class="dashboard-card quick-actions-card">
        <div class="card-header">
          <h3 class="card-title">
            <i class="fa-solid fa-bolt"></i>
            快捷操作
          </h3>
        </div>
        <div class="quick-actions">
          <div class="action-btn" @click="$router.push('/users/add')">
            <div class="action-icon" style="background: rgba(124, 58, 237, 0.1); color: var(--color-primary);">
              <i class="fa-solid fa-user-plus"></i>
            </div>
            <span class="action-text">添加用户</span>
          </div>
          <div class="action-btn" @click="$router.push('/articles')">
            <div class="action-icon" style="background: rgba(59, 130, 246, 0.1); color: var(--color-secondary);">
              <i class="fa-solid fa-pen-to-square"></i>
            </div>
            <span class="action-text">发布文章</span>
          </div>
          <div class="action-btn" @click="$router.push('/analysis')">
            <div class="action-icon" style="background: rgba(16, 185, 129, 0.1); color: var(--color-success);">
              <i class="fa-solid fa-chart-pie"></i>
            </div>
            <span class="action-text">查看报告</span>
          </div>
          <div class="action-btn" @click="$router.push('/settings')">
            <div class="action-icon" style="background: rgba(245, 158, 11, 0.1); color: var(--color-warning);">
              <i class="fa-solid fa-sliders"></i>
            </div>
            <span class="action-text">系统设置</span>
          </div>
        </div>
      </div>
    </div>
  </div>
</template>

<script setup>
import { ref, computed } from 'vue'
import { useUserStore } from '@/stores'
import BreadcrumbNav from '@admin/components/BreadcrumbNav.vue'

const userStore = useUserStore()

const displayName = computed(() => {
  return userStore.userInfo?.nickname || userStore.userInfo?.username || '管理员'
})

const activities = ref([
  { user: '张三', action: '发布了新文章', time: '10:30', icon: 'fa-solid fa-file-lines' },
  { user: '李四', action: '注册了新账号', time: '09:45', icon: 'fa-solid fa-user-plus' },
  { user: '王五', action: '更新了个人资料', time: '09:20', icon: 'fa-solid fa-pen' },
  { user: '赵六', action: '评论了文章', time: '08:55', icon: 'fa-solid fa-comment' },
  { user: '钱七', action: '收藏了文章', time: '08:30', icon: 'fa-solid fa-bookmark' }
])
</script>

<style scoped lang="scss">
.dashboard-view {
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
}

.page-desc {
  font-size: 14px;
  color: var(--text-secondary);
  margin: 0;
}

.stats-grid {
  display: grid;
  grid-template-columns: repeat(4, 1fr);
  gap: 16px;
  margin-bottom: 24px;
}

.stat-card {
  background: var(--bg-card);
  border: 1px solid var(--border-card);
  border-radius: $radius-lg;
  padding: 24px;
  display: flex;
  align-items: flex-start;
  gap: 16px;
  transition: all 0.2s ease;

  &:hover {
    box-shadow: var(--shadow-md);
    transform: translateY(-2px);
  }
}

.stat-icon {
  width: 48px;
  height: 48px;
  border-radius: $radius-md;
  display: flex;
  align-items: center;
  justify-content: center;
  font-size: 20px;
  flex-shrink: 0;
}

.stat-info {
  flex: 1;
  min-width: 0;
}

.stat-value {
  font-size: 24px;
  font-weight: 600;
  color: var(--text-primary);
  line-height: 1.2;
}

.stat-label {
  font-size: 13px;
  color: var(--text-muted);
  margin-top: 4px;
}

.stat-change {
  font-size: 12px;
  font-weight: 500;
  display: flex;
  align-items: center;
  gap: 4px;
  padding: 2px 8px;
  border-radius: $radius-full;
  white-space: nowrap;

  &.positive {
    color: var(--color-success);
    background: rgba(16, 185, 129, 0.1);
  }

  &.negative {
    color: var(--color-danger);
    background: rgba(239, 68, 68, 0.1);
  }
}

.dashboard-grid {
  display: grid;
  grid-template-columns: 1fr 360px;
  gap: 16px;
}

.dashboard-card {
  background: var(--bg-card);
  border: 1px solid var(--border-card);
  border-radius: $radius-lg;
  padding: 24px;
}

.card-header {
  display: flex;
  justify-content: space-between;
  align-items: center;
  margin-bottom: 20px;
}

.card-title {
  font-size: 16px;
  font-weight: 600;
  color: var(--text-primary);
  margin: 0;
  display: flex;
  align-items: center;
  gap: 8px;

  i {
    color: var(--color-primary);
    font-size: 14px;
  }
}

.view-all-btn {
  color: var(--text-muted);
  font-size: 13px;
}

.activity-list {
  display: flex;
  flex-direction: column;
  gap: 16px;
}

.activity-item {
  display: flex;
  gap: 12px;
  padding-bottom: 16px;
  border-bottom: 1px solid var(--border-card);

  &:last-child {
    border-bottom: none;
    padding-bottom: 0;
  }
}

.activity-avatar {
  width: 36px;
  height: 36px;
  border-radius: $radius-sm;
  background: var(--bg-hover);
  display: flex;
  align-items: center;
  justify-content: center;
  color: var(--color-primary);
  font-size: 14px;
  flex-shrink: 0;
}

.activity-content {
  flex: 1;
  min-width: 0;
}

.activity-text {
  font-size: 14px;
  color: var(--text-primary);
  margin: 0 0 4px 0;
  line-height: 1.4;

  strong {
    font-weight: 600;
  }
}

.activity-time {
  font-size: 12px;
  color: var(--text-muted);
}

.quick-actions {
  display: grid;
  grid-template-columns: repeat(2, 1fr);
  gap: 12px;
}

.action-btn {
  display: flex;
  flex-direction: column;
  align-items: center;
  gap: 10px;
  padding: 20px 12px;
  border-radius: $radius-md;
  cursor: pointer;
  transition: all 0.2s ease;
  border: 1px solid transparent;

  &:hover {
    background: var(--bg-hover);
    border-color: var(--border-card);
  }
}

.action-icon {
  width: 44px;
  height: 44px;
  border-radius: $radius-md;
  display: flex;
  align-items: center;
  justify-content: center;
  font-size: 18px;
}

.action-text {
  font-size: 13px;
  font-weight: 500;
  color: var(--text-primary);
}

@media (max-width: 1200px) {
  .stats-grid {
    grid-template-columns: repeat(2, 1fr);
  }

  .dashboard-grid {
    grid-template-columns: 1fr;
  }
}

@media (max-width: 768px) {
  .stats-grid {
    grid-template-columns: 1fr;
  }

  .quick-actions {
    grid-template-columns: 1fr;
  }
}
</style>
