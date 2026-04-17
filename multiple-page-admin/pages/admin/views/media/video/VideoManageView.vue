<template>
  <div class="video-manage-view">
    <el-card class="filter-card">
      <div class="filter-area">
        <el-input
          v-model="filterValues.fileName"
          placeholder="请输入文件名"
          clearable
          style="width: 200px"
        />
        <el-date-picker
          v-model="dateRange"
          type="daterange"
          range-separator="至"
          start-placeholder="开始日期"
          end-placeholder="结束日期"
          value-format="YYYY-MM-DD"
          style="width: 280px"
        />
        <el-button type="primary" @click="handleSearch">
          <el-icon><Search /></el-icon>
          搜索
        </el-button>
        <el-button @click="handleReset">
          <el-icon><Refresh /></el-icon>
          重置
        </el-button>
      </div>
    </el-card>

    <el-card class="table-card">
      <template #header>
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
              批量删除
            </el-button>
            <el-button
              type="primary"
              :disabled="!hasSelection"
              @click="handleBatchDownload"
            >
              批量下载
            </el-button>
          </div>
        </div>
      </template>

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
                <el-icon :size="40"><VideoPlay /></el-icon>
              </div>
              <div class="play-overlay">
                <el-icon :size="30"><VideoPlay /></el-icon>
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
              <el-icon><Download /></el-icon>
            </el-button>
            <el-button size="small" type="danger" @click="handleDelete(video)">
              <el-icon><Delete /></el-icon>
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
    </el-card>
  </div>
</template>

<script setup>
import { ref, computed, onMounted } from 'vue'
import { ElMessage, ElMessageBox } from 'element-plus'
import { Search, Refresh, VideoPlay, Download, Delete } from '@element-plus/icons-vue'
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

<style scoped>
.video-manage-view {
  padding: 16px;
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

.toolbar {
  display: flex;
  justify-content: space-between;
  align-items: center;
}

.toolbar-right {
  display: flex;
  gap: 8px;
}

.table-card {
  min-height: 500px;
}

.video-grid {
  display: grid;
  grid-template-columns: repeat(auto-fill, minmax(200px, 1fr));
  gap: 16px;
}

.video-card {
  position: relative;
  background: #fff;
  border: 1px solid #e4e7ed;
  border-radius: 8px;
  overflow: hidden;
  transition: all 0.3s;
}

.video-card:hover {
  box-shadow: 0 4px 12px rgba(0, 0, 0, 0.1);
}

.video-card.selected {
  border-color: #409eff;
}

.card-checkbox {
  position: absolute;
  top: 8px;
  right: 8px;
  z-index: 10;
  background: rgba(255, 255, 255, 0.9);
  border-radius: 4px;
  padding: 2px;
}

.card-media {
  position: relative;
  aspect-ratio: 16/9;
  background: #000;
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
  background: #f5f7fa;
  color: #909399;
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
  transition: opacity 0.3s;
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
  color: #303133;
  white-space: nowrap;
  overflow: hidden;
  text-overflow: ellipsis;
  margin-bottom: 4px;
}

.file-meta {
  display: flex;
  justify-content: space-between;
  font-size: 12px;
  color: #909399;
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
}
</style>
