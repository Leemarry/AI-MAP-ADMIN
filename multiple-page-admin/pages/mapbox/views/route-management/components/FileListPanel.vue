<template>
  <div class="file-list-panel">
    <div v-if="showSearch" class="panel-header">
      <div class="search-wrapper">
        <el-input
          v-model="localSearchKeyword"
          placeholder="搜索文件..."
          clearable
          @keyup.enter="handleSearchConfirm"
        >
          <template #prefix>
            <el-icon><Search /></el-icon>
          </template>
        </el-input>
        <el-button type="primary" @click="handleSearchConfirm">
          <el-icon><Search /></el-icon>
        </el-button>
      </div>
    </div>
    <div class="file-list">
      <div
        v-for="file in paginatedFiles"
        :key="file.id"
        class="file-card"
      >
        <div class="card-glow"></div>
        <div class="card-content">
          <div class="file-info">
            <div class="file-icon">
              <el-icon :size="32" color="#409eff">
                <Document />
              </el-icon>
            </div>
            <div class="file-details">
              <div class="file-name">{{ file.name }}</div>
              <div class="file-meta">
                <span class="file-size">{{ formatFileSize(file.size) }}</span>
                <span v-if="mode === 'uploaded' && file.createdAt" class="file-time">
                  {{ formatDate(file.createdAt) }}
                </span>
              </div>
            </div>
          </div>
          <div class="file-actions">
            <template v-if="mode === 'uploaded'">
              <el-tooltip content="下载" placement="top">
                <el-button circle size="small" @click="handleDownload(file)">
                  <el-icon><Download /></el-icon>
                </el-button>
              </el-tooltip>
              <el-tooltip :content="file.isPreviewing ? '清除预览' : '预览'" placement="top">
                <el-button
                  circle
                  size="small"
                  :type="file.isPreviewing ? 'warning' : ''"
                  @click="file.isPreviewing ? handleClearPreview(file) : handlePreview(file)"
                >
                  <el-icon><View /></el-icon>
                </el-button>
              </el-tooltip>
              <el-tooltip content="删除" placement="top">
                <el-button circle size="small" type="danger" @click="handleDelete(file)">
                  <el-icon><Delete /></el-icon>
                </el-button>
              </el-tooltip>
            </template>
            <template v-else>
              <el-tooltip :content="file.isPreviewing ? '清除预览' : '预览'" placement="top">
                <el-button
                  circle
                  size="small"
                  :type="file.isPreviewing ? 'warning' : ''"
                  @click="file.isPreviewing ? handleClearPreview(file) : handlePreview(file)"
                >
                  <el-icon><View /></el-icon>
                </el-button>
              </el-tooltip>
              <el-tooltip content="移除" placement="top">
                <el-button circle size="small" type="danger" @click="handleRemove(file)">
                  <el-icon><Delete /></el-icon>
                </el-button>
              </el-tooltip>
            </template>
          </div>
        </div>
      </div>
    </div>
    <div v-if="total > 0" class="panel-footer">
      <el-pagination
        small
        :current-page="currentPage"
        :page-size="pageSize"
        :page-sizes="[5, 10, 20]"
        :total="total"
        layout="total, prev, pager, next"
        @update:current-page="handleCurrentChange"
        @update:page-size="handleSizeChange"
      />
    </div>
  </div>
</template>

<script setup>
import { ref, computed, watch } from 'vue'
import { Search, Document, Download, View, Delete } from '@element-plus/icons-vue'

const props = defineProps({
  mode: {
    type: String,
    default: 'uploaded',
    validator: (value) => ['uploaded', 'pending'].includes(value)
  },
  files: {
    type: Array,
    default: () => []
  },
  searchKeyword: {
    type: String,
    default: ''
  },
  currentPage: {
    type: Number,
    default: 1
  },
  pageSize: {
    type: Number,
    default: 10
  },
  total: {
    type: Number,
    default: 0
  },
  showSearch: {
    type: Boolean,
    default: true
  }
})

const emit = defineEmits([
  'update:searchKeyword',
  'update:currentPage',
  'update:pageSize',
  'preview',
  'clear-preview',
  'download',
  'delete',
  'remove',
  'page-change',
  'size-change'
])

const localSearchKeyword = ref(props.searchKeyword)

watch(() => props.searchKeyword, (val) => {
  localSearchKeyword.value = val
})

const formatFileSize = (bytes) => {
  if (bytes === 0) return '0 B'
  const k = 1024
  const sizes = ['B', 'KB', 'MB', 'GB', 'TB']
  const i = Math.floor(Math.log(bytes) / Math.log(k))
  return parseFloat((bytes / Math.pow(k, i)).toFixed(2)) + ' ' + sizes[i]
}

const formatDate = (dateString) => {
  const date = new Date(dateString)
  return date.toLocaleString('zh-CN', {
    year: 'numeric',
    month: '2-digit',
    day: '2-digit',
    hour: '2-digit',
    minute: '2-digit'
  })
}

const handleSearchConfirm = () => {
  emit('update:searchKeyword', localSearchKeyword.value)
}

const handlePreview = (file) => {
  emit('preview', file)
}

const handleClearPreview = (file) => {
  emit('clear-preview', file)
}

const handleDownload = (file) => {
  emit('download', file)
}

const handleDelete = (file) => {
  emit('delete', file)
}

const handleRemove = (file) => {
  emit('remove', file)
}

const handleSizeChange = (val) => {
  emit('update:pageSize', val)
  emit('size-change', val)
}

const handleCurrentChange = (val) => {
  emit('update:currentPage', val)
  emit('page-change', val)
}

const filteredFiles = computed(() => {
  if (!props.searchKeyword) return props.files
  return props.files.filter(f => 
    f.name.toLowerCase().includes(props.searchKeyword.toLowerCase())
  )
})

const paginatedFiles = computed(() => {
  const start = (props.currentPage - 1) * props.pageSize
  const end = start + props.pageSize
  return filteredFiles.value.slice(start, end)
})
</script>

<style scoped>
.file-list-panel {
  display: flex;
  flex-direction: column;
  height: 100%;
}

.panel-header {
  padding: 12px 16px;
  border-bottom: 1px solid #f0f0f0;
}

.search-wrapper {
  display: flex;
  gap: 8px;
}

.search-wrapper :deep(.el-input) {
  flex: 1;
}

.search-wrapper :deep(.el-button) {
  padding: 8px 12px;
}

.file-list {
  flex: 1;
  overflow-y: auto;
  padding: 12px;
}

.file-card {
  position: relative;
  height: 80px;
  margin-bottom: 10px;
  background: #ffffff;
  border: 1px solid #f0f0f0;
  border-radius: 12px;
  overflow: hidden;
  transition: all 0.25s ease;
}

.file-card:hover {
  border-color: #409eff;
  transform: translateY(-2px);
  box-shadow: 0 4px 16px rgba(64, 158, 255, 0.12);
}

.file-card:hover .card-glow {
  opacity: 1;
}

.card-glow {
  position: absolute;
  top: 0;
  left: 0;
  right: 0;
  height: 3px;
  background: linear-gradient(90deg, #409eff, #67c23a, #409eff);
  background-size: 200% 100%;
  opacity: 0;
  transition: opacity 0.25s ease;
}

.card-content {
  display: flex;
  justify-content: space-between;
  align-items: center;
  height: 100%;
  padding: 0 14px;
}

.file-info {
  display: flex;
  align-items: center;
  gap: 12px;
  flex: 1;
  min-width: 0;
}

.file-icon {
  display: flex;
  align-items: center;
  justify-content: center;
  flex-shrink: 0;
  width: 44px;
  height: 44px;
  background: linear-gradient(135deg, #ecf5ff 0%, #f0f9ff 100%);
  border-radius: 10px;
}

.file-details {
  display: flex;
  flex-direction: column;
  gap: 4px;
  min-width: 0;
  flex: 1;
}

.file-name {
  font-size: 13px;
  font-weight: 500;
  color: #303133;
  overflow: hidden;
  text-overflow: ellipsis;
  white-space: nowrap;
}

.file-meta {
  display: flex;
  gap: 12px;
  font-size: 11px;
  color: #909399;
}

.file-actions {
  display: flex;
  gap: 4px;
  flex-shrink: 0;
}

.file-actions :deep(.el-button) {
  padding: 6px;
  font-size: 12px;
}

.panel-footer {
  padding: 10px;
  border-top: 1px solid #f0f0f0;
  display: flex;
  justify-content: center;
}
</style>