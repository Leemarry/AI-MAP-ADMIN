<template>
  <div class="projects-view">
    <BreadcrumbNav />
    <div class="page-header">
      <h1 class="page-title">
        <i class="fa-solid fa-diagram-project"></i>
        项目管理
      </h1>
      <p class="page-desc">管理项目进度、团队协作和资源分配</p>
    </div>

    <div class="page-card">
      <div class="page-toolbar">
        <div class="view-tabs">
          <button
            v-for="tab in viewTabs"
            :key="tab.key"
            class="view-tab"
            :class="{ active: currentView === tab.key }"
            @click="currentView = tab.key"
          >
            <i :class="tab.icon"></i>
            {{ tab.label }}
          </button>
        </div>
        <el-button type="primary" @click="showCreateDialog = true">
          <i class="fa-solid fa-plus" style="margin-right: 6px"></i>
          新建项目
        </el-button>
      </div>

      <div class="stats-row">
        <div class="stat-item" v-for="stat in stats" :key="stat.label">
          <div class="stat-number" :style="{ color: stat.color }">{{ stat.value }}</div>
          <div class="stat-label">{{ stat.label }}</div>
        </div>
      </div>

      <div v-if="currentView === 'cards'" class="projects-grid">
        <div v-for="project in projects" :key="project.id" class="project-card">
          <div class="project-status" :style="{ background: project.statusColor }"></div>
          <div class="project-body">
            <div class="project-tags">
              <span class="project-tag" v-for="tag in project.tags" :key="tag">{{ tag }}</span>
            </div>
            <h3 class="project-name">{{ project.name }}</h3>
            <p class="project-desc">{{ project.description }}</p>
            <div class="project-progress">
              <div class="progress-label">
                <span>进度</span>
                <span>{{ project.progress }}%</span>
              </div>
              <div class="progress-bar">
                <div class="progress-fill" :style="{ width: project.progress + '%', background: project.statusColor }"></div>
              </div>
            </div>
            <div class="project-footer">
              <div class="project-dates">
                <i class="fa-regular fa-calendar"></i>
                <span>{{ project.startDate }} ~ {{ project.endDate }}</span>
              </div>
              <div class="project-members">
                <div
                  v-for="(member, idx) in project.members"
                  :key="idx"
                  class="member-avatar"
                  :style="{ backgroundColor: memberColor(idx) }"
                >
                  {{ member.charAt(0) }}
                </div>
              </div>
            </div>
          </div>
        </div>
      </div>

      <div v-if="currentView === 'timeline'" class="timeline-view">
        <div class="timeline-header">
          <div class="timeline-month" v-for="m in timelineMonths" :key="m">{{ m }}</div>
        </div>
        <div class="timeline-row" v-for="project in projects" :key="project.id">
          <div class="timeline-project-name">{{ project.name }}</div>
          <div class="timeline-track">
            <div
              class="timeline-bar"
              :style="{
                left: project.startOffset + '%',
                width: project.duration + '%',
                background: project.statusColor
              }"
            >
              <span class="timeline-bar-label">{{ project.name }}</span>
            </div>
          </div>
        </div>
      </div>
    </div>

    <el-dialog v-model="showCreateDialog" title="新建项目" width="560px">
      <el-form label-width="80px" label-position="left">
        <el-form-item label="名称">
          <el-input placeholder="输入项目名称" />
        </el-form-item>
        <el-form-item label="描述">
          <el-input type="textarea" :rows="3" placeholder="项目描述" />
        </el-form-item>
        <el-form-item label="日期">
          <el-date-picker type="daterange" start-placeholder="开始日期" end-placeholder="结束日期" />
        </el-form-item>
      </el-form>
      <template #footer>
        <el-button @click="showCreateDialog = false">取消</el-button>
        <el-button type="primary">创建</el-button>
      </template>
    </el-dialog>
  </div>
</template>

<script setup>
import { ref } from 'vue'
import BreadcrumbNav from '@admin/components/BreadcrumbNav.vue'

const currentView = ref('cards')
const showCreateDialog = ref(false)

const viewTabs = [
  { key: 'cards', label: '卡片视图', icon: 'fa-solid fa-grip' },
  { key: 'timeline', label: '时间线', icon: 'fa-solid fa-bars-progress' }
]

const stats = [
  { label: '进行中', value: '3', color: 'var(--color-secondary)' },
  { label: '已完成', value: '12', color: 'var(--color-success)' },
  { label: '待启动', value: '2', color: 'var(--color-warning)' },
  { label: '已延期', value: '1', color: 'var(--color-danger)' }
]

const projects = ref([
  { id: 1, name: 'AI对话平台升级', description: '升级AI对话系统，支持多模态输入和流式输出', progress: 80, status: '进行中', statusColor: 'var(--color-secondary)', tags: ['前端', 'AI'], startDate: '2026-03-01', endDate: '2026-05-31', members: ['张', '李', '王'], startOffset: 5, duration: 40 },
  { id: 2, name: '用户管理系统', description: '构建统一的用户管理和权限控制系统', progress: 100, status: '已完成', statusColor: 'var(--color-success)', tags: ['后端', '安全'], startDate: '2026-01-15', endDate: '2026-03-30', members: ['赵', '钱'], startOffset: 0, duration: 25 },
  { id: 3, name: '数据可视化大屏', description: '开发实时数据监控和可视化大屏展示', progress: 45, status: '进行中', statusColor: 'var(--color-primary)', tags: ['前端', '数据'], startDate: '2026-04-01', endDate: '2026-07-15', members: ['孙', '周', '吴'], startOffset: 20, duration: 35 },
  { id: 4, name: '移动端适配', description: '将管理后台适配移动端和平板设备', progress: 10, status: '进行中', statusColor: 'var(--color-info)', tags: ['前端', '移动端'], startDate: '2026-05-01', endDate: '2026-08-31', members: ['郑'], startOffset: 30, duration: 30 },
  { id: 5, name: '智能体 marketplace', description: '建设AI智能体交易和共享平台', progress: 0, status: '待启动', statusColor: 'var(--color-warning)', tags: ['全栈'], startDate: '2026-06-01', endDate: '2026-10-31', members: ['陈', '林'], startOffset: 45, duration: 35 },
  { id: 6, name: '旧系统迁移', description: '将历史系统迁移到新的微服务架构', progress: 60, status: '已延期', statusColor: 'var(--color-danger)', tags: ['后端', '架构'], startDate: '2026-02-01', endDate: '2026-04-30', members: ['黄', '刘', '杨'], startOffset: 10, duration: 20 }
])

const timelineMonths = ['1月', '2月', '3月', '4月', '5月', '6月', '7月', '8月', '9月', '10月', '11月', '12月']

const memberColors = ['#7c3aed', '#3b82f6', '#10b981', '#f59e0b', '#ef4444', '#06b6d4']
const memberColor = (idx) => memberColors[idx % memberColors.length]
</script>

<style scoped lang="scss">
.page-header { margin-bottom: 24px; }
.page-title { font-size: 24px; font-weight: 600; color: var(--text-primary); margin: 0 0 8px 0; display: flex; align-items: center; gap: 12px; }
.page-title i { color: var(--color-primary); }
.page-desc { font-size: 14px; color: var(--text-secondary); margin: 0; }

.page-card {
  background: var(--bg-card);
  border: 1px solid var(--border-card);
  border-radius: $radius-lg;
  padding: 24px;
}

.page-toolbar {
  display: flex;
  justify-content: space-between;
  align-items: center;
  margin-bottom: 24px;
}

.view-tabs {
  display: flex;
  gap: 4px;
  background: var(--bg-hover);
  padding: 4px;
  border-radius: $radius-md;
}

.view-tab {
  padding: 8px 16px;
  font-size: 13px;
  font-weight: 500;
  color: var(--text-secondary);
  border: none;
  border-radius: $radius-sm;
  cursor: pointer;
  display: flex;
  align-items: center;
  gap: 6px;
  transition: all 0.2s;
  background: transparent;

  &:hover { color: var(--text-primary); }

  &.active {
    background: var(--bg-card);
    color: var(--text-primary);
    box-shadow: var(--shadow-sm);
  }
}

.stats-row {
  display: grid;
  grid-template-columns: repeat(4, 1fr);
  gap: 16px;
  margin-bottom: 24px;
}

.stat-item {
  text-align: center;
  padding: 20px;
  background: var(--bg-sidebar);
  border-radius: $radius-md;
  border: 1px solid var(--border-card);
}

.stat-number {
  font-size: 28px;
  font-weight: 700;
  margin-bottom: 4px;
}

.stat-label {
  font-size: 13px;
  color: var(--text-muted);
}

.projects-grid {
  display: grid;
  grid-template-columns: repeat(auto-fill, minmax(340px, 1fr));
  gap: 16px;
}

.project-card {
  background: var(--bg-sidebar);
  border: 1px solid var(--border-card);
  border-radius: $radius-lg;
  overflow: hidden;
  transition: all 0.2s ease;

  &:hover {
    box-shadow: var(--shadow-md);
    transform: translateY(-2px);
  }
}

.project-status {
  height: 4px;
}

.project-body {
  padding: 20px;
}

.project-tags {
  display: flex;
  gap: 6px;
  margin-bottom: 12px;
}

.project-tag {
  padding: 2px 10px;
  font-size: 12px;
  font-weight: 500;
  color: var(--color-primary);
  background: rgba(124, 58, 237, 0.1);
  border-radius: $radius-full;
}

.project-name {
  font-size: 16px;
  font-weight: 600;
  color: var(--text-primary);
  margin: 0 0 8px 0;
}

.project-desc {
  font-size: 13px;
  color: var(--text-secondary);
  margin: 0 0 16px 0;
  line-height: 1.5;
  display: -webkit-box;
  -webkit-line-clamp: 2;
  -webkit-box-orient: vertical;
  overflow: hidden;
}

.project-progress {
  margin-bottom: 16px;
}

.progress-label {
  display: flex;
  justify-content: space-between;
  font-size: 12px;
  color: var(--text-muted);
  margin-bottom: 6px;
}

.progress-bar {
  height: 6px;
  background: var(--bg-hover);
  border-radius: $radius-full;
  overflow: hidden;
}

.progress-fill {
  height: 100%;
  border-radius: $radius-full;
  transition: width 0.5s ease;
}

.project-footer {
  display: flex;
  justify-content: space-between;
  align-items: center;
  padding-top: 16px;
  border-top: 1px solid var(--border-card);
}

.project-dates {
  display: flex;
  align-items: center;
  gap: 6px;
  font-size: 12px;
  color: var(--text-muted);

  i { font-size: 12px; }
}

.project-members {
  display: flex;
  gap: -4px;
}

.member-avatar {
  width: 28px;
  height: 28px;
  border-radius: 50%;
  display: flex;
  align-items: center;
  justify-content: center;
  font-size: 11px;
  font-weight: 600;
  color: #ffffff;
  border: 2px solid var(--bg-sidebar);
  margin-left: -6px;

  &:first-child { margin-left: 0; }
}

.timeline-view {
  overflow-x: auto;
}

.timeline-header {
  display: grid;
  grid-template-columns: 160px repeat(12, 1fr);
  gap: 2px;
  margin-bottom: 8px;
}

.timeline-month {
  text-align: center;
  font-size: 12px;
  color: var(--text-muted);
  font-weight: 500;
}

.timeline-row {
  display: grid;
  grid-template-columns: 160px 1fr;
  gap: 12px;
  align-items: center;
  padding: 12px 0;
  border-bottom: 1px solid var(--border-card);
}

.timeline-project-name {
  font-size: 13px;
  font-weight: 500;
  color: var(--text-primary);
  white-space: nowrap;
  overflow: hidden;
  text-overflow: ellipsis;
}

.timeline-track {
  position: relative;
  height: 32px;
  background: var(--bg-hover);
  border-radius: $radius-sm;
}

.timeline-bar {
  position: absolute;
  height: 28px;
  top: 2px;
  border-radius: 6px;
  display: flex;
  align-items: center;
  padding: 0 12px;
  opacity: 0.8;
  transition: opacity 0.2s;

  &:hover { opacity: 1; }
}

.timeline-bar-label {
  font-size: 12px;
  font-weight: 500;
  color: #ffffff;
  white-space: nowrap;
}

@media (max-width: 1200px) {
  .stats-row { grid-template-columns: repeat(2, 1fr); }
}
</style>
