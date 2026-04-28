<template>
  <div class="agents-view">
    <BreadcrumbNav />
    <div class="page-header">
      <h1 class="page-title">
        <i class="fa-solid fa-robot"></i>
        智能体管理
      </h1>
      <p class="page-desc">创建和管理AI智能体，配置模型参数和功能</p>
    </div>

    <div class="page-card">
      <div class="page-toolbar">
        <div class="search-box">
          <i class="fa-solid fa-magnifying-glass search-icon"></i>
          <input v-model="searchQuery" type="text" class="search-input" placeholder="搜索智能体..." />
        </div>
        <el-button type="primary" @click="showCreateDialog = true">
          <i class="fa-solid fa-plus" style="margin-right: 6px"></i>
          新建智能体
        </el-button>
      </div>

      <div class="agents-grid">
        <div v-for="agent in filteredAgents" :key="agent.id" class="agent-card">
          <div class="agent-header">
            <div class="agent-icon" :style="{ background: agent.color }">
              <i :class="agent.icon"></i>
            </div>
            <el-tag :type="agent.status === 'active' ? 'success' : 'info'" round size="small">
              {{ agent.statusText }}
            </el-tag>
          </div>
          <h3 class="agent-name">{{ agent.name }}</h3>
          <p class="agent-desc">{{ agent.description }}</p>
          <div class="agent-meta">
            <div class="meta-item">
              <i class="fa-solid fa-microchip"></i>
              <span>{{ agent.model }}</span>
            </div>
            <div class="meta-item">
              <i class="fa-solid fa-coins"></i>
              <span>{{ agent.tokens.toLocaleString() }} tokens</span>
            </div>
            <div class="meta-item">
              <i class="fa-solid fa-calendar"></i>
              <span>{{ agent.updatedAt }}</span>
            </div>
          </div>
          <div class="agent-actions">
            <el-button text size="small">
              <i class="fa-solid fa-pen" style="margin-right: 4px"></i>
              编辑
            </el-button>
            <el-button text size="small">
              <i class="fa-solid fa-play" style="margin-right: 4px"></i>
              测试
            </el-button>
            <el-button text size="small" type="danger">
              <i class="fa-solid fa-trash"></i>
            </el-button>
          </div>
        </div>
      </div>
    </div>

    <el-dialog v-model="showCreateDialog" title="新建智能体" width="520px">
      <el-form label-width="80px" label-position="left">
        <el-form-item label="名称">
          <el-input placeholder="输入智能体名称" />
        </el-form-item>
        <el-form-item label="描述">
          <el-input type="textarea" :rows="3" placeholder="描述智能体的功能" />
        </el-form-item>
        <el-form-item label="模型">
          <el-select placeholder="选择模型">
            <el-option label="GPT-4o" value="gpt-4o" />
            <el-option label="GPT-4o-mini" value="gpt-4o-mini" />
            <el-option label="Claude 3.5 Sonnet" value="claude-3-5" />
          </el-select>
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
import { ref, computed } from 'vue'
import BreadcrumbNav from '@admin/components/BreadcrumbNav.vue'

const searchQuery = ref('')
const showCreateDialog = ref(false)

const agents = ref([
  { id: 1, name: '客服助手', description: '专业的客户服务AI助手，支持多轮对话和知识库检索', model: 'GPT-4o', tokens: 125680, status: 'active', statusText: '运行中', icon: 'fa-solid fa-headset', color: 'rgba(124, 58, 237, 0.1)', updatedAt: '2026-04-25' },
  { id: 2, name: '代码助手', description: '代码生成、审查和优化，支持多种编程语言', model: 'Claude 3.5', tokens: 89432, status: 'active', statusText: '运行中', icon: 'fa-solid fa-code', color: 'rgba(59, 130, 246, 0.1)', updatedAt: '2026-04-24' },
  { id: 3, name: '数据分析师', description: '数据分析、报表生成和可视化建议', model: 'GPT-4o', tokens: 45210, status: 'active', statusText: '运行中', icon: 'fa-solid fa-chart-line', color: 'rgba(16, 185, 129, 0.1)', updatedAt: '2026-04-23' },
  { id: 4, name: '内容创作', description: '文章撰写、文案策划和创意写作', model: 'GPT-4o-mini', tokens: 67890, status: 'inactive', statusText: '已停用', icon: 'fa-solid fa-pen-nib', color: 'rgba(245, 158, 11, 0.1)', updatedAt: '2026-04-22' },
  { id: 5, name: '翻译助手', description: '多语言翻译，支持50+种语言互译', model: 'GPT-4o', tokens: 34560, status: 'active', statusText: '运行中', icon: 'fa-solid fa-language', color: 'rgba(6, 182, 212, 0.1)', updatedAt: '2026-04-21' }
])

const filteredAgents = computed(() => {
  if (!searchQuery.value) return agents.value
  const q = searchQuery.value.toLowerCase()
  return agents.value.filter(a => a.name.toLowerCase().includes(q) || a.description.toLowerCase().includes(q))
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

.agents-grid {
  display: grid;
  grid-template-columns: repeat(auto-fill, minmax(320px, 1fr));
  gap: 16px;
}

.agent-card {
  background: var(--bg-sidebar);
  border: 1px solid var(--border-card);
  border-radius: $radius-lg;
  padding: 24px;
  transition: all 0.2s ease;

  &:hover {
    box-shadow: var(--shadow-md);
    transform: translateY(-2px);
  }
}

.agent-header {
  display: flex;
  justify-content: space-between;
  align-items: flex-start;
  margin-bottom: 16px;
}

.agent-icon {
  width: 48px;
  height: 48px;
  border-radius: $radius-md;
  display: flex;
  align-items: center;
  justify-content: center;
  font-size: 20px;
  color: var(--color-primary);
}

.agent-name {
  font-size: 16px;
  font-weight: 600;
  color: var(--text-primary);
  margin: 0 0 8px 0;
}

.agent-desc {
  font-size: 13px;
  color: var(--text-secondary);
  margin: 0 0 16px 0;
  line-height: 1.5;
  display: -webkit-box;
  -webkit-line-clamp: 2;
  -webkit-box-orient: vertical;
  overflow: hidden;
}

.agent-meta {
  display: flex;
  flex-direction: column;
  gap: 8px;
  padding-top: 16px;
  border-top: 1px solid var(--border-card);
  margin-bottom: 16px;
}

.meta-item {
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

.agent-actions {
  display: flex;
  gap: 4px;
}

:deep(.el-tag) {
  font-weight: 500;
}
</style>
