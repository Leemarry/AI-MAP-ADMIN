<template>
  <div class="analysis-view">
    <h1>数据分析</h1>
    <el-row :gutter="20">
      <el-col :span="12">
        <el-card>
          <template #header>
            <span class="card-title">访问趋势</span>
          </template>
          <div class="chart-placeholder">
            <div class="chart-item" v-for="i in 7" :key="i">
              <div class="chart-bar" :style="{ height: 30 + Math.random() * 70 + '%' }"></div>
              <span>Day {{ i }}</span>
            </div>
          </div>
        </el-card>
      </el-col>
      <el-col :span="12">
        <el-card>
          <template #header>
            <span class="card-title">用户分布</span>
          </template>
          <div class="pie-placeholder">
            <div class="pie-chart">
              <div class="pie-slice slice1"></div>
              <div class="pie-slice slice2"></div>
              <div class="pie-slice slice3"></div>
            </div>
            <div class="pie-legend">
              <div class="legend-item">
                <span class="legend-color color1"></span>
                <span>新用户 45%</span>
              </div>
              <div class="legend-item">
                <span class="legend-color color2"></span>
                <span>活跃用户 35%</span>
              </div>
              <div class="legend-item">
                <span class="legend-color color3"></span>
                <span>流失用户 20%</span>
              </div>
            </div>
          </div>
        </el-card>
      </el-col>
    </el-row>
    <el-card style="margin-top: 20px;">
      <template #header>
        <span class="card-title">详细数据</span>
      </template>
      <el-table :data="data" style="width: 100%">
        <el-table-column prop="date" label="日期" width="150" />
        <el-table-column prop="pv" label="页面浏览量" />
        <el-table-column prop="uv" label="独立访客" />
        <el-table-column prop="bounce" label="跳出率" />
        <el-table-column prop="time" label="平均停留时间" />
      </el-table>
    </el-card>
  </div>
</template>

<script setup>
import { ref } from 'vue'

const data = ref([
  { date: '2024-01-15', pv: 12345, uv: 3456, bounce: '45%', time: '3m 24s' },
  { date: '2024-01-14', pv: 11234, uv: 3123, bounce: '48%', time: '2m 56s' },
  { date: '2024-01-13', pv: 14567, uv: 4012, bounce: '42%', time: '3m 45s' },
  { date: '2024-01-12', pv: 10987, uv: 2987, bounce: '51%', time: '2m 34s' },
  { date: '2024-01-11', pv: 13456, uv: 3678, bounce: '44%', time: '3m 12s' }
])
</script>

<style scoped>
.analysis-view h1 {
  font-size: 24px;
  font-weight: 600;
  margin-bottom: 20px;
  color: #1d1d1f;
}

.card-title {
  font-weight: 600;
}

.chart-placeholder {
  display: flex;
  align-items: flex-end;
  justify-content: space-around;
  height: 250px;
  padding: 20px 0;
}

.chart-item {
  display: flex;
  flex-direction: column;
  align-items: center;
  gap: 8px;
}

.chart-bar {
  width: 40px;
  background: linear-gradient(180deg, #409eff 0%, #66b1ff 100%);
  border-radius: 4px 4px 0 0;
  transition: height 0.3s;
}

.pie-placeholder {
  display: flex;
  align-items: center;
  justify-content: center;
  gap: 40px;
  height: 250px;
}

.pie-chart {
  width: 150px;
  height: 150px;
  border-radius: 50%;
  background: conic-gradient(
    #409eff 0deg 162deg,
    #67c23a 162deg 288deg,
    #e6a23c 288deg 360deg
  );
}

.pie-legend {
  display: flex;
  flex-direction: column;
  gap: 12px;
}

.legend-item {
  display: flex;
  align-items: center;
  gap: 8px;
}

.legend-color {
  width: 16px;
  height: 16px;
  border-radius: 4px;
}

.color1 { background: #409eff; }
.color2 { background: #67c23a; }
.color3 { background: #e6a23c; }
</style>
