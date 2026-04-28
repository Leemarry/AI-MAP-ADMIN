<template>
  <div class="video-manage-view">
    <BreadcrumbNav />

    <div class="page-header">
      <h1 class="page-title"><i class="fa-solid fa-video"></i>视频管理</h1>
      <p class="page-desc">管理系统视频文件，支持批量操作、预览和下载。</p>
    </div>

    <div class="page-card filter-card">
      <div class="filter-area">
        <el-input
          v-model="filterValues.fileName"
          placeholder="请输入文件名"
          clearable
          class="filter-input"
        />
        <el-date-picker
          v-model="dateRange"
          type="daterange"
          range-separator="至"
          start-placeholder="开始日期"
          end-placeholder="结束日期"
          value-format="YYYY-MM-DD"
          class="filter-date"
        />
        <el-button type="primary" @click="handleSearch" class="filter-btn">
          <i class="fa-solid fa-magnifying-glass"></i>
          搜索
        </el-button>
        <el-button @click="handleReset" class="filter-btn">
          <i class="fa-solid fa-rotate-left"></i>
          重置
        </el-button>
      </div>
    </div>

    <div class="page-card table-card">
      <div class="toolbar">
        <el-checkbox
          v-model="selectAll"
          :indeterminate="isIndeterminate"
          @change="handleSelectAll"
        >
          全选
        </el-checkbox>
        <div class="toolbar-right">
          <el-button
            type="danger"
            :disabled="!hasSelection"
            @click="handleBatchDelete"
          >
            <i class="fa-solid fa-trash-can"></i>
            批量删除
          </el-button>
          <el-button
            type="primary"
            :disabled="!hasSelection"
            @click="handleBatchDownload"
          >
            <i class="fa-solid fa-download"></i>
            批量下载
          </el-button>
        </div>
      </div>

      <div class="video-grid" v-loading="loading">
        <div
          v-for="video in tableData"
          :key="video.id"
          class="video-card"
          :class="{ selected: selectedIds.includes(video.id) }"
        >
          <div class="card-checkbox" @click.stop>
            <el-checkbox
              :model-value="selectedIds.includes(video.id)"
              @change="handleCardSelect(video.id)"
            />
          </div>

          <div class="card-media" @click="handlePlay(video)">
            <video
              v-if="playingVideoId === video.id"
              :src="video.videoUrl"
              controls
              autoplay
              class="video-player"
            />
            <div v-else class="cover-wrapper">
              <el-image
                v-if="video.coverUrl"
                :src="video.coverUrl"
                fit="cover"
                class="cover-image"
              />
              <div v-else class="cover-placeholder">
                <i class="fa-solid fa-circle-play"></i>
              </div>
              <div class="play-overlay">
                <i class="fa-solid fa-circle-play"></i>
              </div>
            </div>
          </div>

          <div class="card-info">
            <div class="file-name" :title="video.fileName">{{ video.fileName }}</div>
            <div class="file-meta">
              <span>{{ formatFileSize(video.fileSize) }}</span>
              <span>{{ formatDuration(video.duration) }}</span>
            </div>
          </div>

          <div class="card-actions" v-if="selectedIds.includes(video.id)">
            <el-button size="small" type="primary" @click="handleDownload(video)">
              <i class="fa-solid fa-download"></i>
            </el-button>
            <el-button size="small" type="danger" @click="handleDelete(video)">
              <i class="fa-solid fa-trash-can"></i>
            </el-button>
          </div>
        </div>

        <el-empty v-if="!loading && tableData.length === 0" description="暂无视频数据" />
      </div>

      <div class="pagination-wrapper">
        <el-pagination
          v-model:current-page="currentPage"
          v-model:page-size="pageSize"
          :page-sizes="[12, 24, 48, 96]"
          :total="total"
          layout="total, sizes, prev, pager, next, jumper"
          @size-change="handleSizeChange"
          @current-change="handleCurrentChange"
        />
      </div>
    </div>
  </div>
</template>

<script setup>
import { ref, computed, onMounted } from 'vue'
import { ElMessage, ElMessageBox } from 'element-plus'
import { Search, Refresh, VideoPlay, Download, Delete } from '@element-plus/icons-vue'
import BreadcrumbNav from '@admin/components/BreadcrumbNav.vue'
import { mediaApi } from '@admin/api/media'

const currentPage = ref(1)
const pageSize = ref(12)
const total = ref(0)
const tableData = ref([])
const loading = ref(false)
const playingVideoId = ref(null)
const selectedIds = ref([])
const selectAll = ref(false)
const isIndeterminate = ref(false)
const dateRange = ref([])

const filterValues = ref({
  fileName: ''
})

const hasSelection = computed(() => selectedIds.value.length > 0)

const fetchVideos = async () => {
  loading.value = true
  try {
    const params = {
      page: currentPage.value,
      size: pageSize.value,
      fileName: filterValues.value.fileName || undefined,
      startTime: dateRange.value?.[0] || undefined,
      endTime: dateRange.value?.[1] || undefined
    }
    const res = await mediaApi.getVideoPage(params)
    tableData.value = res.data.records || res.data.list || []
    total.value = res.data.total || 0
  } catch (e) {
    ElMessage.error('获取视频列表失败')
  } finally {
    loading.value = false
  }
}

const handleSearch = () => {
  currentPage.value = 1
  fetchVideos()
}

const handleReset = () => {
  filterValues.value.fileName = ''
  dateRange.value = []
  currentPage.value = 1
  fetchVideos()
}

const handleSizeChange = (val) => {
  pageSize.value = val
  currentPage.value = 1
  fetchVideos()
}

const handleCurrentChange = (val) => {
  currentPage.value = val
  fetchVideos()
}

const handlePlay = (video) => {
  if (selectedIds.value.includes(video.id)) return
  playingVideoId.value = playingVideoId.value === video.id ? null : video.id
}

const handleCardSelect = (id) => {
  const index = selectedIds.value.indexOf(id)
  if (index > -1) {
    selectedIds.value.splice(index, 1)
  } else {
    selectedIds.value.push(id)
  }
  updateSelectAllState()
}

const handleSelectAll = (checked) => {
  if (checked) {
    selectedIds.value = tableData.value.map(v => v.id)
  } else {
    selectedIds.value = []
  }
  isIndeterminate.value = false
}

const updateSelectAllState = () => {
  const selectedCount = selectedIds.value.length
  selectAll.value = selectedCount === tableData.value.length && tableData.value.length > 0
  isIndeterminate.value = selectedCount > 0 && selectedCount < tableData.value.length
}

const handleDownload = async (video) => {
  try {
    const res = await mediaApi.downloadVideo(video.id)
    ElMessage.success('下载开始')
  } catch (e) {
    ElMessage.error('下载失败')
  }
}

const handleBatchDownload = async () => {
  try {
    await mediaApi.batchDownloadVideo(selectedIds.value)
    ElMessage.success('批量下载开始')
  } catch (e) {
    ElMessage.error('批量下载失败')
  }
}

const handleDelete = async (video) => {
  try {
    await ElMessageBox.confirm(`确定要删除视频「${video.fileName}」吗?`, '提示', {
      confirmButtonText: '确定',
      cancelButtonText: '取消',
      type: 'warning'
    })
    await mediaApi.deleteVideo(video.id)
    ElMessage.success('删除成功')
    fetchVideos()
  } catch (e) {
    if (e !== 'cancel') {
      ElMessage.error(e.response?.data?.message || '删除失败')
    }
  }
}

const handleBatchDelete = async () => {
  try {
    await ElMessageBox.confirm(`确定要删除选中的 ${selectedIds.value.length} 个视频吗?`, '提示', {
      confirmButtonText: '确定',
      cancelButtonText: '取消',
      type: 'warning'
    })
    await mediaApi.batchDeleteVideo(selectedIds.value)
    ElMessage.success('批量删除成功')
    selectedIds.value = []
    selectAll.value = false
    isIndeterminate.value = false
    fetchVideos()
  } catch (e) {
    if (e !== 'cancel') {
      ElMessage.error(e.response?.data?.message || '批量删除失败')
    }
  }
}

const formatFileSize = (bytes) => {
  if (!bytes) return '0 B'
  const k = 1024
  const sizes = ['B', 'KB', 'MB', 'GB']
  const i = Math.floor(Math.log(bytes) / Math.log(k))
  return parseFloat((bytes / Math.pow(k, i)).toFixed(2)) + ' ' + sizes[i]
}

const formatDuration = (seconds) => {
  if (!seconds) return '0:00'
  const mins = Math.floor(seconds / 60)
  const secs = seconds % 60
  return `${mins}:${secs.toString().padStart(2, '0')}`
}

onMounted(() => {
  fetchVideos()
})
</script>

<style scoped lang="scss">
.video-manage-view {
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

.filter-card {
  margin-bottom: 16px;
}

.filter-area {
  display: flex;
  gap: 12px;
  align-items: center;
  flex-wrap: wrap;
}

.filter-input {
  width: 200px;
}

.filter-date {
  width: 280px;
}

.filter-btn {
  display: inline-flex;
  align-items: center;
  gap: 6px;
}

.toolbar {
  display: flex;
  justify-content: space-between;
  align-items: center;
  margin-bottom: 20px;
  padding-bottom: 16px;
  border-bottom: 1px solid var(--border-card);
}

.toolbar-right {
  display: flex;
  gap: 8px;
}

.el-button {
  display: inline-flex;
  align-items: center;
  gap: 6px;
}

.video-grid {
  display: grid;
  grid-template-columns: repeat(auto-fill, minmax(200px, 1fr));
  gap: 16px;
}

.video-card {
  position: relative;
  background: var(--bg-card);
  border: 1px solid var(--border-card);
  border-radius: $radius-md;
  overflow: hidden;
  transition: all 0.3s ease;

  &:hover {
    box-shadow: var(--shadow-md);
  }

  &.selected {
    border-color: var(--color-primary);
    box-shadow: 0 0 0 2px rgba(124, 58, 237, 0.2);
  }
}

.card-checkbox {
  position: absolute;
  top: 8px;
  right: 8px;
  z-index: 10;
  background: rgba(255, 255, 255, 0.9);
  border-radius: $radius-sm;
  padding: 2px;
}

.card-media {
  position: relative;
  aspect-ratio: 16/9;
  background: var(--bg-input);
  cursor: pointer;
}

.cover-wrapper {
  position: relative;
  width: 100%;
  height: 100%;
}

.cover-image {
  width: 100%;
  height: 100%;
}

.cover-placeholder {
  width: 100%;
  height: 100%;
  display: flex;
  align-items: center;
  justify-content: center;
  background: var(--bg-hover);
  color: var(--text-muted);
  font-size: 40px;
}

.play-overlay {
  position: absolute;
  top: 0;
  left: 0;
  right: 0;
  bottom: 0;
  display: flex;
  align-items: center;
  justify-content: center;
  background: rgba(0, 0, 0, 0.3);
  opacity: 0;
  transition: opacity 0.3s ease;
  color: #ffffff;
  font-size: 30px;
}

.cover-wrapper:hover .play-overlay {
  opacity: 1;
}

.video-player {
  width: 100%;
  height: 100%;
  object-fit: contain;
}

.card-info {
  padding: 12px;
}

.file-name {
  font-size: 14px;
  color: var(--text-primary);
  white-space: nowrap;
  overflow: hidden;
  text-overflow: ellipsis;
  margin-bottom: 4px;
}

.file-meta {
  display: flex;
  justify-content: space-between;
  font-size: 12px;
  color: var(--text-muted);
}

.card-actions {
  display: flex;
  justify-content: center;
  gap: 8px;
  padding: 8px 12px 12px;
}

.pagination-wrapper {
  display: flex;
  justify-content: flex-end;
  margin-top: 16px;
  padding-top: 16px;
  border-top: 1px solid var(--border-card);
}
</style>
