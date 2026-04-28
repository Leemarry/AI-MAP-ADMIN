<template>
  <div class="team-view">
    <BreadcrumbNav />
    <div class="page-header">
      <h1 class="page-title">
        <i class="fa-solid fa-user-group"></i>
        团队管理
      </h1>
      <p class="page-desc">管理团队成员信息、角色分配和协作关系</p>
    </div>

    <div class="page-card">
      <div class="page-toolbar">
        <div class="search-box">
          <i class="fa-solid fa-magnifying-glass search-icon"></i>
          <input v-model="searchQuery" type="text" class="search-input" placeholder="搜索成员..." />
        </div>
        <el-button type="primary" @click="showAddDialog = true">
          <i class="fa-solid fa-user-plus" style="margin-right: 6px"></i>
          添加成员
        </el-button>
      </div>

      <div class="team-grid">
        <div v-for="member in filteredMembers" :key="member.id" class="member-card">
          <div class="member-avatar" :style="{ background: member.avatarBg }">
            <span>{{ member.name.charAt(0) }}</span>
          </div>
          <h3 class="member-name">{{ member.name }}</h3>
          <p class="member-role">{{ member.role }}</p>
          <div class="member-info">
            <div class="info-item">
              <i class="fa-solid fa-envelope"></i>
              <span>{{ member.email }}</span>
            </div>
            <div class="info-item">
              <i class="fa-solid fa-location-dot"></i>
              <span>{{ member.location }}</span>
            </div>
          </div>
          <div class="member-skills">
            <span class="skill-tag" v-for="skill in member.skills" :key="skill">{{ skill }}</span>
          </div>
          <div class="member-status">
            <span class="status-dot" :class="member.online ? 'online' : 'offline'"></span>
            {{ member.online ? '在线' : '离线' }}
          </div>
          <div class="member-actions">
            <el-button text size="small">
              <i class="fa-solid fa-pen" style="margin-right: 4px"></i>
              编辑
            </el-button>
            <el-button text size="small" type="danger">
              <i class="fa-solid fa-trash"></i>
            </el-button>
          </div>
        </div>
      </div>
    </div>

    <el-dialog v-model="showAddDialog" title="添加成员" width="480px">
      <el-form label-width="70px" label-position="left">
        <el-form-item label="姓名">
          <el-input placeholder="输入姓名" />
        </el-form-item>
        <el-form-item label="角色">
          <el-select placeholder="选择角色">
            <el-option label="产品经理" value="pm" />
            <el-option label="前端开发" value="frontend" />
            <el-option label="后端开发" value="backend" />
            <el-option label="UI设计师" value="designer" />
          </el-select>
        </el-form-item>
        <el-form-item label="邮箱">
          <el-input placeholder="输入邮箱" />
        </el-form-item>
      </el-form>
      <template #footer>
        <el-button @click="showAddDialog = false">取消</el-button>
        <el-button type="primary">添加</el-button>
      </template>
    </el-dialog>
  </div>
</template>

<script setup>
import { ref, computed } from 'vue'
import BreadcrumbNav from '@admin/components/BreadcrumbNav.vue'

const searchQuery = ref('')
const showAddDialog = ref(false)

const members = ref([
  { id: 1, name: '郭德纲', role: '产品经理', email: 'guo@example.com', location: '北京', online: true, skills: ['产品设计', '项目管理', '用户研究'], avatarBg: 'rgba(124, 58, 237, 0.15)' },
  { id: 2, name: '于谦', role: '前端负责人', email: 'yu@example.com', location: '上海', online: true, skills: ['Vue.js', 'TypeScript', '架构设计'], avatarBg: 'rgba(59, 130, 246, 0.15)' },
  { id: 3, name: '范德彪', role: '后端开发', email: 'fan@example.com', location: '深圳', online: false, skills: ['Java', 'Spring Cloud', 'MySQL'], avatarBg: 'rgba(16, 185, 129, 0.15)' },
  { id: 4, name: '宋小宝', role: 'UI设计师', email: 'song@example.com', location: '杭州', online: true, skills: ['Figma', '设计系统', '动效'], avatarBg: 'rgba(245, 158, 11, 0.15)' },
  { id: 5, name: '谢大脚', role: '测试工程师', email: 'xie@example.com', location: '成都', online: true, skills: ['自动化测试', '性能测试', 'CI/CD'], avatarBg: 'rgba(239, 68, 68, 0.15)' },
  { id: 6, name: '二丫', role: 'DevOps', email: 'er@example.com', location: '广州', online: false, skills: ['Docker', 'K8s', 'Linux'], avatarBg: 'rgba(6, 182, 212, 0.15)' },
  { id: 7, name: '谢广坤', role: '前端开发', email: 'guangkun@example.com', location: '武汉', online: true, skills: ['React', 'Next.js', 'Tailwind'], avatarBg: 'rgba(124, 58, 237, 0.15)' },
  { id: 8, name: '刘能', role: '数据工程师', email: 'liu@example.com', location: '南京', online: false, skills: ['Python', 'Spark', 'Airflow'], avatarBg: 'rgba(59, 130, 246, 0.15)' }
])

const filteredMembers = computed(() => {
  if (!searchQuery.value) return members.value
  const q = searchQuery.value.toLowerCase()
  return members.value.filter(m =>
    m.name.toLowerCase().includes(q) ||
    m.role.toLowerCase().includes(q) ||
    m.skills.some(s => s.toLowerCase().includes(q))
  )
})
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

.search-box {
  position: relative;
  width: 300px;
}

.search-icon {
  position: absolute;
  left: 12px;
  top: 50%;
  transform: translateY(-50%);
  color: var(--text-muted);
  font-size: 14px;
}

.search-input {
  width: 100%;
  height: 40px;
  padding: 0 16px 0 36px;
  border: 1px solid var(--border-input);
  border-radius: $radius-md;
  background: var(--bg-input);
  color: var(--text-primary);
  font-size: 14px;
  outline: none;
  transition: all 0.2s;

  &:focus {
    border-color: var(--color-primary);
    box-shadow: 0 0 0 3px rgba(124, 58, 237, 0.1);
  }
}

.team-grid {
  display: grid;
  grid-template-columns: repeat(auto-fill, minmax(280px, 1fr));
  gap: 16px;
}

.member-card {
  background: var(--bg-sidebar);
  border: 1px solid var(--border-card);
  border-radius: $radius-lg;
  padding: 24px;
  text-align: center;
  transition: all 0.2s ease;

  &:hover {
    box-shadow: var(--shadow-md);
    transform: translateY(-2px);
  }
}

.member-avatar {
  width: 64px;
  height: 64px;
  border-radius: 50%;
  display: flex;
  align-items: center;
  justify-content: center;
  margin: 0 auto 16px;
  font-size: 24px;
  font-weight: 600;
  color: var(--color-primary);
}

.member-name {
  font-size: 16px;
  font-weight: 600;
  color: var(--text-primary);
  margin: 0 0 4px 0;
}

.member-role {
  font-size: 13px;
  color: var(--text-muted);
  margin: 0 0 16px 0;
}

.member-info {
  text-align: left;
  padding: 16px 0;
  border-top: 1px solid var(--border-card);
  border-bottom: 1px solid var(--border-card);
  margin-bottom: 16px;
  display: flex;
  flex-direction: column;
  gap: 8px;
}

.info-item {
  display: flex;
  align-items: center;
  gap: 8px;
  font-size: 13px;
  color: var(--text-secondary);

  i {
    width: 16px;
    text-align: center;
    color: var(--text-muted);
    font-size: 12px;
  }
}

.member-skills {
  display: flex;
  flex-wrap: wrap;
  justify-content: center;
  gap: 6px;
  margin-bottom: 16px;
}

.skill-tag {
  padding: 4px 10px;
  font-size: 12px;
  color: var(--text-secondary);
  background: var(--bg-hover);
  border-radius: $radius-full;
}

.member-status {
  display: flex;
  align-items: center;
  justify-content: center;
  gap: 6px;
  font-size: 12px;
  color: var(--text-muted);
  margin-bottom: 16px;
}

.status-dot {
  width: 8px;
  height: 8px;
  border-radius: 50%;

  &.online { background: var(--color-success); }
  &.offline { background: var(--text-muted); }
}

.member-actions {
  display: flex;
  justify-content: center;
  gap: 8px;
}
</style>
