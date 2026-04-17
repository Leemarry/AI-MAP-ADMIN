<template>
  <div class="avatar-upload">
    <el-upload
      class="avatar-uploader"
      :show-file-list="false"
      :on-change="handleChange"
      :before-upload="beforeUpload"
      :auto-upload="false"
      :data="{ businessType: 'avatar' }"
      name="file"
    >
      <img v-if="imageUrl" :src="imageUrl" class="avatar" />
      <el-icon v-else class="avatar-uploader-icon"><Plus /></el-icon>
    </el-upload>
  </div>
</template>

<script setup>
import { ref, watch } from 'vue'
import { Plus } from '@element-plus/icons-vue'
import { ElMessage } from 'element-plus'
import { fileApi } from '../api/file'

const props = defineProps({
  modelValue: {
    type: [String, Number],
    default: ''
  },
  avatarUrl: {
    type: String,
    default: ''
  }
})

const emit = defineEmits(['update:modelValue'])

const imageUrl = ref('')
const uploading = ref(false)

watch(() => props.avatarUrl, (newVal) => {
  if (newVal) {
    imageUrl.value = newVal
  }
}, { immediate: true })

watch(() => props.modelValue, async (newVal) => {
  if (newVal && !props.avatarUrl) {
    try {
      const res = await fileApi.getPreview(newVal)
      imageUrl.value = res.data || res
    } catch (e) {
      console.error('获取头像预览失败:', e)
    }
  } else if (!newVal) {
    imageUrl.value = ''
  }
}, { immediate: true })

const beforeUpload = (file) => {
  const isImage = file.type.startsWith('image/')
  const isLt2M = file.size / 1024 / 1024 < 2
  if (!isImage) {
    ElMessage.error('只能上传图片文件!')
    return false
  }
  if (!isLt2M) {
    ElMessage.error('图片大小不能超过 2MB!')
    return false
  }
  return true
}

const handleChange = async (uploadFile) => {
  const file = uploadFile.raw
  if (!file) return

  uploading.value = true
  try {
    const res = await fileApi.upload(file, 'avatar')
    if (res.success) {
      emit('update:modelValue', res.data.id)
      imageUrl.value = res.data.url
      ElMessage.success('上传成功')
    } else {
      ElMessage.error(res.message || '上传失败')
    }
  } catch (e) {
    console.error('上传失败:', e)
    ElMessage.error('上传失败')
  } finally {
    uploading.value = false
  }
}
</script>

<style scoped>
.avatar-uploader .avatar {
  width: 100px;
  height: 100px;
  display: block;
  border-radius: 50%;
  object-fit: cover;
}

.avatar-uploader :deep(.el-upload) {
  border: 1px dashed var(--el-border-color);
  border-radius: 50%;
  cursor: pointer;
  position: relative;
  overflow: hidden;
  transition: var(--el-transition-duration-fast);
}

.avatar-uploader :deep(.el-upload:hover) {
  border-color: var(--el-color-primary);
}

.el-icon.avatar-uploader-icon {
  font-size: 28px;
  color: #8c939d;
  width: 100px;
  height: 100px;
  display: flex;
  justify-content: center;
  align-items: center;
}
</style>
