<template>
  <div class="markers-view">
    <el-card>
      <template #header>
        <div class="card-header">
          <span class="title">沙盒模拟</span>
          <div class="header-actions">
            <el-button @click="clearMarkers">清除标记</el-button>
            <el-button type="primary" @click="addRandomMarker">添加标记</el-button>
          </div>
        </div>
      </template>
      <div class="map-container">
        <div ref="mapContainer" class="map-box"></div>
      </div>
      <div class="info-section">
        <el-descriptions :column="2" border>
          <el-descriptions-item label="当前标记数">
            {{ markers.length }}
          </el-descriptions-item>
          <el-descriptions-item label="绘制路线">
            {{ routes.length }} 条
          </el-descriptions-item>
        </el-descriptions>
      </div>
    </el-card>
  </div>
</template>

<script setup>
import { ref, onMounted, onUnmounted } from 'vue'
import { ElMessage } from 'element-plus'

const mapContainer = ref(null)
const markers = ref([])
const routes = ref([])
let map = null

const cities = [
  { name: '北京', lng: 116.4074, lat: 39.9042 },
  { name: '上海', lng: 121.4737, lat: 31.2304 },
  { name: '广州', lng: 113.2644, lat: 23.1291 },
  { name: '深圳', lng: 114.0579, lat: 22.5431 },
  { name: '杭州', lng: 120.1551, lat: 30.2741 }
]

onMounted(() => {
  initMockMap()
})

onUnmounted(() => {
  map = null
})

const initMockMap = () => {
  if (!mapContainer.value) return
  
  mapContainer.value.innerHTML = `
    <div style="width:100%;height:100%;background:linear-gradient(135deg,#667eea 0%,#764ba2 100%);display:flex;align-items:center;justify-content:center;flex-direction:column;color:#fff;">
      <div style="font-size:48px;margin-bottom:16px;">🗺️</div>
      <div style="font-size:18px;">Mapbox 地图模拟</div>
      <div style="font-size:14px;margin-top:8px;opacity:0.8;">点击添加标记按钮添加标记</div>
    </div>
  `
}

const addRandomMarker = () => {
  const city = cities[Math.floor(Math.random() * cities.length)]
  markers.value.push({
    id: Date.now(),
    name: city.name,
    lng: city.lng,
    lat: city.lat
  })
  ElMessage.success(`已添加标记: ${city.name}`)
}

const clearMarkers = () => {
  markers.value = []
  routes.value = []
  ElMessage.info('已清除所有标记')
}
</script>

<style scoped>
.card-header {
  display: flex;
  justify-content: space-between;
  align-items: center;
}

.title {
  font-weight: 600;
  font-size: 16px;
}

.header-actions {
  display: flex;
  gap: 12px;
}

.map-container {
  width: 100%;
  height: 500px;
  border-radius: 8px;
  overflow: hidden;
}

.map-box {
  width: 100%;
  height: 100%;
}

.info-section {
  margin-top: 20px;
}
</style>
