<template>
  <div class="landing-page">
    <div class="landing-hero">
      <h1 class="title">AI Map ChatBox</h1>
      <p class="subtitle">基于自然语言的地理数据交互平台</p>
      <div class="features">
        <div class="feature-item">
          <span class="feature-icon">&#128172;</span>
          <h3>智能对话</h3>
          <p>通过文字指令控制地图操作</p>
        </div>
        <div class="feature-item">
          <span class="feature-icon">&#128506;</span>
          <h3>地图可视化</h3>
          <p>标记、区域、路线、热力图、3D地形</p>
        </div>
        <div class="feature-item">
          <span class="feature-icon">&#128228;</span>
          <h3>文件导入</h3>
          <p>支持 JSON / GeoJSON / 图片文件上传</p>
        </div>
      </div>
      <button class="enter-btn" @click="$router.push('/chat')">进入系统</button>
    </div>
  </div>
</template>

<script setup>
</script>

<style scoped>
.landing-page {
  width: 100vw;
  height: 100vh;
  display: flex;
  align-items: center;
  justify-content: center;
  background-color: #f8fafc;
}

.landing-hero {
  text-align: center;
  max-width: 640px;
  padding: 48px;
}

.title {
  font-size: 42px;
  font-weight: 700;
  color: #111827;
  margin-bottom: 12px;
  letter-spacing: -0.5px;
}

.subtitle {
  font-size: 18px;
  color: #6b7280;
  margin-bottom: 48px;
}

.features {
  display: grid;
  grid-template-columns: repeat(3, 1fr);
  gap: 24px;
  margin-bottom: 48px;
}

.feature-item {
  padding: 24px 16px;
  background-color: #ffffff;
  border: 1px solid #e5e7eb;
  border-radius: 8px;
}

.feature-icon {
  font-size: 28px;
  display: block;
  margin-bottom: 12px;
}

.feature-item h3 {
  font-size: 15px;
  font-weight: 600;
  color: #374151;
  margin-bottom: 6px;
}

.feature-item p {
  font-size: 13px;
  color: #9ca3af;
  line-height: 1.5;
}

.enter-btn {
  padding: 14px 48px;
  background-color: #2563eb;
  color: #ffffff;
  font-size: 16px;
  font-weight: 600;
  border-radius: 8px;
  transition: background-color 0.15s;
}

.enter-btn:hover {
  background-color: #1d4ed8;
}
</style>
