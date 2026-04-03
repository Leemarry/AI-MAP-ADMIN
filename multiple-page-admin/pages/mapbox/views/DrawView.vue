<template>
  <div class="draw-view">
    <el-card>
      <template #header>
        <div class="card-header">
          <span class="title">文档预览</span>
        </div>
      </template>
      <div class="doc-section">
        <el-tabs v-model="activeDoc">
          <el-tab-pane label="Mapbox GL JS 文档" name="mapbox">
            <div class="doc-content">
              <h2>Mapbox GL JS 快速入门</h2>
              <p>Mapbox GL JS 是一个 JavaScript 库，用于在 Web 上渲染交互式地图。</p>
              <h3>基本使用</h3>
              <pre class="code-block"><code>import mapboxgl from 'mapbox-gl';

mapboxgl.accessToken = 'YOUR_ACCESS_TOKEN';
const map = new mapboxgl.Map({
  container: 'map',
  style: 'mapbox://styles/mapbox/streets-v12',
  center: [-74.5, 40],
  zoom: 9
});</code></pre>
              <h3>添加标记</h3>
              <pre class="code-block"><code>new mapboxgl.Marker()
  .setLngLat([-74.5, 40])
  .addTo(map);</code></pre>
            </div>
          </el-tab-pane>
          <el-tab-pane label="Turf.js 文档" name="turf">
            <div class="doc-content">
              <h2>Turf.js 地理空间分析</h2>
              <p>Turf 是一个用于地理空间分析的 JavaScript 库。</p>
              <h3>常用函数</h3>
              <pre class="code-block"><code>import * as turf from '@turf/turf';

// 计算两点之间的距离
const from = turf.point([-75.343, 39.984]);
const to = turf.point([-75.534, 39.123]);
const options = { units: 'miles' };
const distance = turf.distance(from, to, options);

// 创建缓冲区
const point = turf.point([-75.343, 39.984]);
const buffered = turf.buffer(point, 5, { units: 'miles' });</code></pre>
            </div>
          </el-tab-pane>
        </el-tabs>
      </div>
    </el-card>
  </div>
</template>

<script setup>
import { ref } from 'vue'

const activeDoc = ref('mapbox')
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

.doc-section {
  min-height: 600px;
}

.doc-content {
  padding: 20px 0;
}

.doc-content h2 {
  font-size: 24px;
  font-weight: 600;
  margin-bottom: 16px;
  color: #1d1d1f;
}

.doc-content h3 {
  font-size: 18px;
  font-weight: 600;
  margin: 24px 0 12px;
  color: #1d1d1f;
}

.doc-content p {
  font-size: 15px;
  line-height: 1.7;
  color: #555;
  margin-bottom: 16px;
}

.code-block {
  background: #1e1e1e;
  padding: 16px;
  border-radius: 8px;
  overflow-x: auto;
  margin: 16px 0;
}

.code-block code {
  color: #d4d4d4;
  font-family: 'Monaco', 'Menlo', 'Ubuntu Mono', monospace;
  font-size: 14px;
  line-height: 1.6;
}
</style>
