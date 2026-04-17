<template>
  <div class="kmz-route-view">
    <div class="left-panel">
      <div class="panel-section">
        <FileListPanel
          mode="uploaded"
          :files="uploadedFiles"
          :search-keyword="uploadedSearchKeyword"
          :current-page="uploadedCurrentPage"
          :page-size="uploadedPageSize"
          :total="uploadedFiles.length"
          @update:search-keyword="uploadedSearchKeyword = $event"
          @update:current-page="uploadedCurrentPage = $event"
          @update:page-size="uploadedPageSize = $event"
          @preview="handlePreview"
          @clear-preview="handleClearPreview"
          @download="handleDownload"
          @delete="handleDelete"
        />
      </div>
      <div class="button-section">
        <el-button type="primary" @click="handleUploadClick">
          <el-icon><Upload /></el-icon>
          上传文件
        </el-button>
        <el-button type="success" :disabled="pendingFiles.length === 0" @click="handleConfirmUpload">
          确定上传
        </el-button>
        <el-button :disabled="pendingFiles.length === 0" @click="handleClearPending">
          清空
        </el-button>
      </div>
      <div class="panel-section">
        <FileListPanel
          mode="pending"
          :files="pendingFiles"
          :search-keyword="pendingSearchKeyword"
          :current-page="pendingCurrentPage"
          :page-size="pendingPageSize"
          :total="pendingFiles.length"
          @update:search-keyword="pendingSearchKeyword = $event"
          @update:current-page="pendingCurrentPage = $event"
          @update:page-size="pendingPageSize = $event"
          @preview="handlePreview"
          @clear-preview="handleClearPreview"
          @remove="handleRemove"
        />
      </div>
    </div>
    <div class="right-panel">
      <div ref="mapContainer" class="map-box">
        <div class="map-placeholder">
          <div class="placeholder-icon">🗺️</div>
          <div class="placeholder-text">地图预览功能开发中</div>
        </div>
      </div>
    </div>
    <input
      ref="fileInput"
      type="file"
      accept=".kmz"
      multiple
      style="display: none"
      @change="handleFileChange"
    />
  </div>
</template>

<script setup>
import { ref } from 'vue'
import { ElMessage } from 'element-plus'
import { Upload } from '@element-plus/icons-vue'
import FileListPanel from './components/FileListPanel.vue'

const mapContainer = ref(null)
const fileInput = ref(null)

const uploadedFiles = ref([
  { id: 1, name: 'route-shanghai-hangzhou.kmz', size: 15360, createdAt: '2026-04-10 10:30:00', isPreviewing: false },
  { id: 2, name: 'route-beijing-tianjin.kmz', size: 12288, createdAt: '2026-04-11 14:20:00', isPreviewing: false }
])

const pendingFiles = ref([])
const uploadedSearchKeyword = ref('')
const pendingSearchKeyword = ref('')
const uploadedCurrentPage = ref(1)
const pendingCurrentPage = ref(1)
const uploadedPageSize = ref(10)
const pendingPageSize = ref(10)

const handleUploadClick = () => {
  fileInput.value.click()
}

const handleFileChange = (e) => {
  const files = Array.from(e.target.files)
  const maxSize = 10 * 1024 * 1024

  files.forEach(file => {
    if (file.size > maxSize) {
      ElMessage.warning(`文件 ${file.name} 超过 10MB，已跳过`)
      return
    }

    pendingFiles.value.push({
      id: Date.now() + Math.random(),
      name: file.name,
      size: file.size,
      isPreviewing: false
    })
    ElMessage.success(`已添加文件: ${file.name}`)
  })

  fileInput.value.value = ''
}

const handleConfirmUpload = () => {
  const now = new Date().toLocaleString('zh-CN', {
    year: 'numeric',
    month: '2-digit',
    day: '2-digit',
    hour: '2-digit',
    minute: '2-digit'
  }).replace(/\//g, '-')

  pendingFiles.value.forEach(file => {
    uploadedFiles.value.push({
      ...file,
      createdAt: now
    })
  })

  pendingFiles.value = []
  ElMessage.success('上传成功！')
}

const handleClearPending = () => {
  pendingFiles.value = []
  ElMessage.info('已清空待上传列表')
}

const handlePreview = (file) => {
  file.isPreviewing = true
  ElMessage.info(`地图预览功能开发中: ${file.name}`)
}

const handleClearPreview = (file) => {
  file.isPreviewing = false
  ElMessage.info(`已清除预览: ${file.name}`)
}

const handleDownload = (file) => {
  ElMessage.info(`下载文件: ${file.name}`)
}

const handleDelete = (file) => {
  file.isPreviewing = false
  const index = uploadedFiles.value.findIndex(f => f.id === file.id)
  if (index > -1) {
    uploadedFiles.value.splice(index, 1)
    ElMessage.success(`已删除文件: ${file.name}`)
  }
}

const handleRemove = (file) => {
  file.isPreviewing = false
  const index = pendingFiles.value.findIndex(f => f.id === file.id)
  if (index > -1) {
    pendingFiles.value.splice(index, 1)
    ElMessage.success(`已移除文件: ${file.name}`)
  }
}
</script>

<style scoped>
.kmz-route-view {
  display: flex;
  height: 100%;
  gap: 16px;
}

.left-panel {
  width: 320px;
  display: flex;
  flex-direction: column;
  gap: 16px;
  flex-shrink: 0;
}

.panel-section {
  flex: 1;
  min-height: 0;
  background: #fff;
  border: 1px solid #e8e8e8;
  border-radius: 8px;
  overflow: hidden;
}

.button-section {
  display: flex;
  gap: 8px;
  padding: 16px;
  background: #fff;
  border: 1px solid #e8e8e8;
  border-radius: 8px;
  justify-content: center;
}

.right-panel {
  flex: 1;
  min-width: 0;
  background: #fff;
  border: 1px solid #e8e8e8;
  border-radius: 8px;
  overflow: hidden;
}

.map-box {
  width: 100%;
  height: 100%;
  display: flex;
  align-items: center;
  justify-content: center;
  background: linear-gradient(135deg, #f5f7fa 0%, #c3cfe2 100%);
}

.map-placeholder {
  text-align: center;
  color: #606266;
}

.placeholder-icon {
  font-size: 64px;
  margin-bottom: 16px;
}

.placeholder-text {
  font-size: 16px;
  font-weight: 500;
}
</style>
