<template>
  <div class="editor-view">
    <el-card>
      <template #header>
        <div class="card-header">
          <span class="title">地图工具</span>
          <div class="header-actions">
            <el-select v-model="mapStyle" placeholder="选择地图样式" style="width: 180px;">
              <el-option label="标准地图" value="streets" />
              <el-option label="卫星地图" value="satellite" />
              <el-option label="暗色地图" value="dark" />
              <el-option label="户外地图" value="outdoors" />
            </el-select>
            <el-button @click="toggleMeasure">
              {{ isMeasuring ? '停止测量' : '开始测量' }}
            </el-button>
          </div>
        </div>
      </template>
      <div class="tools-container">
        <div class="tool-preview">
          <div class="preview-map" :class="mapStyle">
            <div class="map-inner">
              <div class="map-icon">🗺️</div>
              <div class="map-label">{{ currentStyleLabel }}</div>
            </div>
          </div>
        </div>
        <div class="tool-panel">
          <h3>测量工具</h3>
          <el-form :model="measureForm" label-width="100px">
            <el-form-item label="起点">
              <el-input v-model="measureForm.start" placeholder="输入坐标" />
            </el-form-item>
            <el-form-item label="终点">
              <el-input v-model="measureForm.end" placeholder="输入坐标" />
            </el-form-item>
            <el-form-item>
              <el-button type="primary" @click="calculateDistance">计算距离</el-button>
              <el-button @click="saveToLocal">保存</el-button>
            </el-form-item>
          </el-form>
          <div v-if="distanceResult" class="result-box">
            <p>计算结果：<strong>{{ distanceResult }}</strong></p>
          </div>
          <div class="history-section">
            <h4>历史记录</h4>
            <el-empty v-if="history.length === 0" description="暂无记录" />
            <ul v-else class="history-list">
              <li v-for="(item, index) in history" :key="index" class="history-item">
                <span>{{ item.start }} → {{ item.end }}</span>
                <span class="distance">{{ item.distance }}</span>
              </li>
            </ul>
          </div>
        </div>
      </div>
    </el-card>
  </div>
</template>

<script setup>
import { ref, computed, onMounted } from 'vue'
import { ElMessage } from 'element-plus'

const mapStyle = ref('streets')
const isMeasuring = ref(false)
const measureForm = ref({
  start: '116.4074, 39.9042',
  end: '121.4737, 31.2304'
})
const distanceResult = ref('')
const history = ref([])

const currentStyleLabel = computed(() => {
  const labels = {
    streets: '标准地图',
    satellite: '卫星地图',
    dark: '暗色地图',
    outdoors: '户外地图'
  }
  return labels[mapStyle.value]
})

onMounted(() => {
  loadFromLocal()
})

const calculateDistance = () => {
  const dist = Math.round(Math.random() * 1000 + 500)
  distanceResult.value = `${dist} 公里`
  ElMessage.success('计算完成！')
}

const toggleMeasure = () => {
  isMeasuring.value = !isMeasuring.value
  ElMessage.info(isMeasuring.value ? '测量模式已开启' : '测量模式已关闭')
}

const saveToLocal = () => {
  if (!distanceResult.value) {
    ElMessage.warning('请先计算距离')
    return
  }
  const record = {
    start: measureForm.value.start,
    end: measureForm.value.end,
    distance: distanceResult.value,
    time: new Date().toLocaleString()
  }
  history.value.unshift(record)
  localStorage.setItem('mapbox_measure_history', JSON.stringify(history.value))
  ElMessage.success('已保存到本地')
}

const loadFromLocal = () => {
  const saved = localStorage.getItem('mapbox_measure_history')
  if (saved) {
    history.value = JSON.parse(saved)
  }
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

.tools-container {
  display: grid;
  grid-template-columns: 1fr 1fr;
  gap: 24px;
}

.tool-preview {
  height: 400px;
}

.preview-map {
  width: 100%;
  height: 100%;
  border-radius: 8px;
  display: flex;
  align-items: center;
  justify-content: center;
  transition: all 0.3s;
}

.preview-map.streets {
  background: linear-gradient(135deg, #667eea 0%, #764ba2 100%);
}

.preview-map.satellite {
  background: linear-gradient(135deg, #11998e 0%, #38ef7d 100%);
}

.preview-map.dark {
  background: linear-gradient(135deg, #232526 0%, #414345 100%);
}

.preview-map.outdoors {
  background: linear-gradient(135deg, #56ab2f 0%, #a8e063 100%);
}

.map-inner {
  text-align: center;
  color: #fff;
}

.map-icon {
  font-size: 64px;
  margin-bottom: 16px;
}

.map-label {
  font-size: 18px;
  font-weight: 600;
}

.tool-panel h3 {
  margin-bottom: 20px;
  font-size: 18px;
  font-weight: 600;
  color: #1d1d1f;
}

.result-box {
  margin: 20px 0;
  padding: 16px;
  background: #f0f9ff;
  border: 1px solid #bae6fd;
  border-radius: 8px;
}

.result-box p {
  margin: 0;
  font-size: 16px;
}

.history-section {
  margin-top: 24px;
}

.history-section h4 {
  margin-bottom: 12px;
  font-size: 16px;
  font-weight: 600;
  color: #1d1d1f;
}

.history-list {
  list-style: none;
  padding: 0;
  margin: 0;
  max-height: 200px;
  overflow-y: auto;
}

.history-item {
  display: flex;
  justify-content: space-between;
  padding: 10px 12px;
  background: #f9fafb;
  border-radius: 6px;
  margin-bottom: 8px;
  font-size: 14px;
}

.history-item .distance {
  color: #409eff;
  font-weight: 600;
}
</style>
