<template>
  <div class="analysis-view">
    <BreadcrumbNav />

    <div class="page-header">
      <h1 class="page-title"><i class="fa-solid fa-chart-line"></i>数据分析</h1>
      <p class="page-desc">查看网站访问趋势、用户分布和详细数据统计。</p>
    </div>

    <div class="dashboard-grid">
      <div class="page-card chart-card">
        <div class="card-title">
          <i class="fa-solid fa-chart-bar"></i>
          访问趋势
        </div>
        <div class="chart-placeholder">
          <div class="chart-item" v-for="i in 7" :key="i">
            <div class="chart-bar" :style="{ height: 30 + Math.random() * 70 + '%' }"></div>
            <span>Day {{ i }}</span>
          </div>
        </div>
      </div>

      <div class="page-card chart-card">
        <div class="card-title">
          <i class="fa-solid fa-chart-pie"></i>
          用户分布
        </div>
        <div class="pie-placeholder">
          <div class="pie-chart">
            <div class="pie-slice slice1"></div>
            <div class="pie-slice slice2"></div>
            <div class="pie-slice slice3"></div>
          </div>
          <div class="pie-legend">
            <div class="legend-item">
              <span class="legend-color" style="background: var(--color-secondary);"></span>
              <span>新用户 45%</span>
            </div>
            <div class="legend-item">
              <span class="legend-color" style="background: var(--color-success);"></span>
              <span>活跃用户 35%</span>
            </div>
            <div class="legend-item">
              <span class="legend-color" style="background: var(--color-warning);"></span>
              <span>流失用户 20%</span>
            </div>
          </div>
        </div>
      </div>
    </div>

    <div class="page-card detail-card">
      <div class="card-title">
        <i class="fa-solid fa-table"></i>
        详细数据
      </div>
      <el-table :data="data" style="width: 100%">
        <el-table-column prop="date" label="日期" width="150" />
        <el-table-column prop="pv" label="页面浏览量" />
        <el-table-column prop="uv" label="独立访客" />
        <el-table-column prop="bounce" label="跳出率" />
        <el-table-column prop="time" label="平均停留时间" />
      </el-table>
    </div>
  </div>
</template>

<script setup>
import { ref } from 'vue'
import BreadcrumbNav from '@admin/components/BreadcrumbNav.vue'

const data = ref([
  { date: '2024-01-15', pv: 12345, uv: 3456, bounce: '45%', time: '3m 24s' },
  { date: '2024-01-14', pv: 11234, uv: 3123, bounce: '48%', time: '2m 56s' },
  { date: '2024-01-13', pv: 14567, uv: 4012, bounce: '42%', time: '3m 45s' },
  { date: '2024-01-12', pv: 10987, uv: 2987, bounce: '51%', time: '2m 34s' },
  { date: '2024-01-11', pv: 13456, uv: 3678, bounce: '44%', time: '3m 12s' }
])
</script>

<style scoped lang="scss">
.analysis-view {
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

.card-title {
  font-size: 16px;
  font-weight: 600;
  color: var(--text-primary);
  margin-bottom: 20px;
  display: flex;
  align-items: center;
  gap: 8px;

  i {
    color: var(--color-primary);
    font-size: 14px;
  }
}

.dashboard-grid {
  display: grid;
  grid-template-columns: repeat(2, 1fr);
  gap: 16px;
  margin-bottom: 16px;
}

.chart-card {
  min-height: 320px;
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

  span {
    font-size: 12px;
    color: var(--text-muted);
  }
}

.chart-bar {
  width: 40px;
  background: linear-gradient(180deg, var(--color-secondary) 0%, #66b1ff 100%);
  border-radius: $radius-sm $radius-sm 0 0;
  transition: height 0.3s ease;

  &:hover {
    opacity: 0.8;
  }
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
    var(--color-secondary) 0deg 162deg,
    var(--color-success) 162deg 288deg,
    var(--color-warning) 288deg 360deg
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
  font-size: 14px;
  color: var(--text-primary);
}

.legend-color {
  width: 16px;
  height: 16px;
  border-radius: $radius-sm;
  flex-shrink: 0;
}

.detail-card {
  margin-top: 0;
}

@media (max-width: 1024px) {
  .dashboard-grid {
    grid-template-columns: 1fr;
  }
}
</style>
