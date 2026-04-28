<template>
  <div class="files-view">
    <BreadcrumbNav />
    <div class="page-header">
      <h1 class="page-title">
        <i class="fa-solid fa-folder-open"></i>
        文件管理
      </h1>
      <p class="page-desc">浏览和管理项目文件，支持文件夹和文件操作</p>
    </div>

    <div class="page-card">
      <div class="page-toolbar">
        <div class="breadcrumb-path">
          <span class="path-item" @click="currentPath = []">
            <i class="fa-solid fa-house"></i>
          </span>
          <template v-for="(segment, idx) in currentPath" :key="idx">
            <i class="fa-solid fa-chevron-right path-separator"></i>
            <span class="path-item" @click="navigateTo(idx)">{{ segment }}</span>
          </template>
        </div>
        <div class="toolbar-actions">
          <el-button @click="showUploadDialog = true">
            <i class="fa-solid fa-upload" style="margin-right: 6px"></i>
            上传文件
          </el-button>
          <el-button @click="showNewFolderDialog = true">
            <i class="fa-solid fa-folder-plus" style="margin-right: 6px"></i>
            新建文件夹
          </el-button>
        </div>
      </div>

      <div class="files-grid">
        <div
          v-for="item in currentFolderItems"
          :key="item.id"
          class="file-item"
          :class="{ folder: item.type === 'folder' }"
          @click="handleItemClick(item)"
        >
          <div class="file-icon" :class="getFileIconClass(item)">
            <i :class="item.type === 'folder' ? 'fa-solid fa-folder' : getFileIcon(item)"></i>
          </div>
          <p class="file-name">{{ item.name }}</p>
          <div class="file-meta">
            <span v-if="item.type === 'folder'">{{ item.count }} 项</span>
            <template v-else>
              <span>{{ item.size }}</span>
              <span class="meta-dot">·</span>
              <span>{{ item.modified }}</span>
            </template>
          </div>
        </div>
      </div>

      <div v-if="currentFolderItems.length === 0" class="empty-state">
        <i class="fa-solid fa-folder-open"></i>
        <p>此文件夹为空</p>
      </div>
    </div>

    <el-dialog v-model="showUploadDialog" title="上传文件" width="480px">
      <div class="upload-area">
        <i class="fa-solid fa-cloud-arrow-up"></i>
        <p>拖拽文件到此处或点击选择</p>
        <el-button size="small">选择文件</el-button>
      </div>
    </el-dialog>

    <el-dialog v-model="showNewFolderDialog" title="新建文件夹" width="400px">
      <el-form label-width="60px">
        <el-form-item label="名称">
          <el-input placeholder="文件夹名称" />
        </el-form-item>
      </el-form>
      <template #footer>
        <el-button @click="showNewFolderDialog = false">取消</el-button>
        <el-button type="primary">创建</el-button>
      </template>
    </el-dialog>
  </div>
</template>

<script setup>
import { ref, computed } from 'vue'
import BreadcrumbNav from '@admin/components/BreadcrumbNav.vue'

const currentPath = ref([])
const showUploadDialog = ref(false)
const showNewFolderDialog = ref(false)

const allFiles = ref([
  { id: 1, name: '项目文档', type: 'folder', count: 12, path: [] },
  { id: 2, name: '设计稿', type: 'folder', count: 8, path: [] },
  { id: 3, name: '代码仓库', type: 'folder', count: 24, path: [] },
  { id: 4, name: '会议记录', type: 'folder', count: 6, path: [] },
  { id: 5, name: '项目计划.pdf', type: 'file', size: '2.4 MB', modified: '2026-04-25', path: [], fileType: 'pdf' },
  { id: 6, name: '需求文档.docx', type: 'file', size: '1.8 MB', modified: '2026-04-24', path: [], fileType: 'doc' },
  { id: 7, name: 'UI规范.fig', type: 'file', size: '15.6 MB', modified: '2026-04-23', path: [], fileType: 'image' },
  { id: 8, name: '部署脚本.sh', type: 'file', size: '4 KB', modified: '2026-04-22', path: [], fileType: 'code' },
  { id: 9, name: '数据库备份.sql', type: 'file', size: '45.2 MB', modified: '2026-04-21', path: [], fileType: 'code' },
  { id: 10, name: 'API文档.md', type: 'file', size: '128 KB', modified: '2026-04-20', path: [], fileType: 'code' },
  { id: 11, name: '子文件夹A', type: 'folder', count: 5, path: ['项目文档'] },
  { id: 12, name: '设计稿-v2', type: 'folder', count: 3, path: ['设计稿'] },
  { id: 13, name: '前端代码', type: 'folder', count: 15, path: ['代码仓库'] }
])

const currentFolderItems = computed(() => {
  return allFiles.value.filter(f => {
    if (f.type === 'folder') return JSON.stringify(f.path) === JSON.stringify(currentPath.value)
    return JSON.stringify(f.path) === JSON.stringify(currentPath.value)
  })
})

const handleItemClick = (item) => {
  if (item.type === 'folder') {
    currentPath.value = [...item.path, item.name]
  }
}

const navigateTo = (index) => {
  currentPath.value = currentPath.value.slice(0, index + 1)
}

const getFileIcon = (item) => {
  const iconMap = {
    pdf: 'fa-solid fa-file-pdf',
    doc: 'fa-solid fa-file-word',
    image: 'fa-solid fa-file-image',
    code: 'fa-solid fa-file-code'
  }
  return iconMap[item.fileType] || 'fa-solid fa-file'
}

const getFileIconClass = (item) => {
  if (item.type === 'folder') return 'folder-icon'
  const colorMap = {
    pdf: 'pdf-icon',
    doc: 'doc-icon',
    image: 'image-icon',
    code: 'code-icon'
  }
  return colorMap[item.fileType] || ''
}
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

.breadcrumb-path {
  display: flex;
  align-items: center;
  gap: 8px;
  font-size: 14px;
}

.path-item {
  display: flex;
  align-items: center;
  gap: 6px;
  padding: 6px 12px;
  border-radius: $radius-sm;
  color: var(--text-secondary);
  cursor: pointer;
  transition: all 0.2s;

  &:hover {
    background: var(--bg-hover);
    color: var(--text-primary);
  }
}

.path-separator {
  font-size: 10px;
  color: var(--text-muted);
}

.toolbar-actions {
  display: flex;
  gap: 8px;
}

.files-grid {
  display: grid;
  grid-template-columns: repeat(auto-fill, minmax(140px, 1fr));
  gap: 16px;
}

.file-item {
  display: flex;
  flex-direction: column;
  align-items: center;
  padding: 20px 16px;
  border-radius: $radius-lg;
  cursor: pointer;
  transition: all 0.2s ease;
  text-align: center;

  &:hover {
    background: var(--bg-hover);
  }

  &.folder:hover {
    background: rgba(124, 58, 237, 0.05);
  }
}

.file-icon {
  font-size: 36px;
  margin-bottom: 12px;
  color: var(--text-muted);

  &.folder-icon { color: var(--color-warning); }
  &.pdf-icon { color: var(--color-danger); }
  &.doc-icon { color: var(--color-secondary); }
  &.image-icon { color: var(--color-info); }
  &.code-icon { color: var(--color-success); }
}

.file-name {
  font-size: 13px;
  font-weight: 500;
  color: var(--text-primary);
  margin: 0 0 4px 0;
  word-break: break-all;
  display: -webkit-box;
  -webkit-line-clamp: 2;
  -webkit-box-orient: vertical;
  overflow: hidden;
}

.file-meta {
  font-size: 12px;
  color: var(--text-muted);
  display: flex;
  align-items: center;
  gap: 4px;
}

.meta-dot {
  font-size: 10px;
}

.empty-state {
  display: flex;
  flex-direction: column;
  align-items: center;
  justify-content: center;
  padding: 60px 0;
  color: var(--text-muted);

  i {
    font-size: 48px;
    margin-bottom: 16px;
    opacity: 0.5;
  }

  p {
    margin: 0;
    font-size: 14px;
  }
}

.upload-area {
  display: flex;
  flex-direction: column;
  align-items: center;
  padding: 40px;
  border: 2px dashed var(--border-card);
  border-radius: $radius-lg;
  text-align: center;
  cursor: pointer;
  transition: all 0.2s;

  &:hover {
    border-color: var(--color-primary);
    background: rgba(124, 58, 237, 0.03);
  }

  i {
    font-size: 48px;
    color: var(--text-muted);
    margin-bottom: 16px;
  }

  p {
    font-size: 14px;
    color: var(--text-secondary);
    margin: 0 0 16px 0;
  }
}
</style>
