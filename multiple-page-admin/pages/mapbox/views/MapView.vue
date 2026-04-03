<template>
  <div class="map-view">
    <el-card>
      <template #header>
        <div class="card-header">
          <span class="title">AI 问图</span>
        </div>
      </template>
      <div class="upload-section">
        <el-upload
          class="image-uploader"
          drag
          :auto-upload="false"
          :on-change="handleFileChange"
          :show-file-list="false"
          accept="image/*"
        >
          <el-icon class="el-icon--upload"><upload-filled /></el-icon>
          <div class="el-upload__text">
            将图片拖到此处，或<em>点击上传</em>
          </div>
          <template #tip>
            <div class="el-upload__tip">
              支持 jpg/png 文件，文件大小不超过 10MB
            </div>
          </template>
        </el-upload>
        <div v-if="imageUrl" class="preview-section">
          <img :src="imageUrl" class="preview-image" alt="预览" />
        </div>
        <el-button
          v-if="imageUrl"
          type="primary"
          size="large"
          :loading="analyzing"
          @click="handleAnalyze"
          style="margin-top: 20px; width: 100%;"
        >
          {{ analyzing ? '分析中...' : '开始分析' }}
        </el-button>
      </div>
      <div v-if="analysisResult" class="result-section">
        <h3>分析结果</h3>
        <el-descriptions :column="1" border>
          <el-descriptions-item label="场景类型">
            {{ analysisResult.sceneType }}
          </el-descriptions-item>
          <el-descriptions-item label="地理位置">
            {{ analysisResult.location }}
          </el-descriptions-item>
          <el-descriptions-item label="主要物体">
            {{ analysisResult.objects }}
          </el-descriptions-item>
          <el-descriptions-item label="置信度">
            <el-progress :percentage="analysisResult.confidence" :color="'#409eff'" />
          </el-descriptions-item>
        </el-descriptions>
      </div>
    </el-card>
  </div>
</template>

<script setup>
import { ref } from 'vue'
import { UploadFilled } from '@element-plus/icons-vue'
import { ElMessage } from 'element-plus'

const imageUrl = ref('')
const analyzing = ref(false)
const analysisResult = ref(null)

const handleFileChange = (file) => {
  const reader = new FileReader()
  reader.onload = (e) => {
    imageUrl.value = e.target.result
    analysisResult.value = null
  }
  reader.readAsDataURL(file.raw)
}

const handleAnalyze = () => {
  analyzing.value = true
  setTimeout(() => {
    analysisResult.value = {
      sceneType: '城市街景',
      location: '北京市朝阳区',
      objects: '建筑物, 道路, 车辆, 行人',
      confidence: 92
    }
    analyzing.value = false
    ElMessage.success('分析完成！')
  }, 2000)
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

.upload-section {
  text-align: center;
}

.image-uploader {
  width: 100%;
}

.preview-section {
  margin-top: 20px;
}

.preview-image {
  max-width: 100%;
  max-height: 400px;
  border-radius: 8px;
}

.result-section {
  margin-top: 24px;
}

.result-section h3 {
  margin-bottom: 16px;
  font-size: 18px;
  font-weight: 600;
  color: #1d1d1f;
}
</style>
