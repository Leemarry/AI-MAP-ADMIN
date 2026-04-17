<template>
  <div class="data-management-view">
    <ListFilter
      v-model="filterValues"
      :filter-config="filterConfig"
      @search="handleSearch"
      @reset="handleReset"
    />
    <el-card>
      <template #header>
        <div class="card-header">
          <span class="card-title">数据管理</span>
          <div class="header-actions">
            <el-button type="primary" @click="handleImport">
              <el-icon><Upload /></el-icon>
              导入数据
            </el-button>
            <el-button type="success" @click="handleExportAll">
              <el-icon><Download /></el-icon>
              导出全部
            </el-button>
          </div>
        </div>
      </template>
      <el-table :data="paginatedDataList" style="width: 100%" v-loading="loading">
        <el-table-column prop="name" label="名称" min-width="150" />
        <el-table-column prop="type" label="类型" width="120">
          <template #default="{ row }">
            <el-tag :type="getTypeTagType(row.type)" size="small">
              {{ getTypeName(row.type) }}
            </el-tag>
          </template>
        </el-table-column>
        <el-table-column prop="coordinates" label="坐标" min-width="200">
          <template #default="{ row }">
            <span class="coordinate-text">{{ formatCoordinates(row.coordinates) }}</span>
          </template>
        </el-table-column>
        <el-table-column prop="createdAt" label="创建时间" width="180" />
        <el-table-column label="操作" width="200">
          <template #default="{ row }">
            <el-button size="small" type="primary" @click="handleView(row)">查看</el-button>
            <el-button size="small" type="danger" @click="handleDelete(row)">删除</el-button>
          </template>
        </el-table-column>
      </el-table>
      <div class="pagination-wrapper">
        <el-pagination
          v-model:current-page="currentPage"
          v-model:page-size="pageSize"
          :page-sizes="[10, 20, 50, 100]"
          :total="filteredDataList.length"
          layout="total, sizes, prev, pager, next, jumper"
          @size-change="handleSizeChange"
          @current-change="handleCurrentChange"
        />
      </div>
    </el-card>
  </div>
</template>

<script setup>
import { ref, computed } from 'vue'
import { ElMessage, ElMessageBox } from 'element-plus'
import { Upload, Download } from '@element-plus/icons-vue'
import ListFilter from '@admin/components/ListFilter.vue'

const currentPage = ref(1)
const pageSize = ref(10)
const loading = ref(false)

const filterValues = ref({
  name: '',
  type: ''
})

const filterConfig = ref([
  {
    key: 'name',
    label: '名称',
    type: 'input',
    placeholder: '请输入名称'
  },
  {
    key: 'type',
    label: '类型',
    type: 'select',
    options: [
      { label: '全部', value: '' },
      { label: '点', value: 'Point' },
      { label: '线', value: 'LineString' },
      { label: '面', value: 'Polygon' }
    ]
  }
])

const dataList = ref([
  { id: 1, name: '杭州西湖', type: 'Polygon', coordinates: [[120.148, 30.287], [120.153, 30.287], [120.153, 30.292], [120.148, 30.292]], createdAt: '2026-04-10 10:30:00' },
  { id: 2, name: '西湖断桥', type: 'Point', coordinates: [120.153576, 30.287434], createdAt: '2026-04-11 14:20:00' },
  { id: 3, name: '京杭大运河', type: 'LineString', coordinates: [[120.153, 30.287], [120.165, 30.295], [120.178, 30.302]], createdAt: '2026-04-12 09:15:00' },
  { id: 4, name: '阿里巴巴园区', type: 'Point', coordinates: [120.192837, 30.278923], createdAt: '2026-04-13 16:45:00' },
  { id: 5, name: '钱江新城', type: 'Polygon', coordinates: [[120.198, 30.245], [120.210, 30.245], [120.210, 30.255], [120.198, 30.255]], createdAt: '2026-04-14 11:00:00' },
  { id: 6, name: '萧山机场', type: 'Point', coordinates: [120.434, 30.229], createdAt: '2026-04-14 12:00:00' },
  { id: 7, name: '千岛湖', type: 'Polygon', coordinates: [[119.008, 29.605], [119.042, 29.605], [119.042, 29.638], [119.008, 29.638]], createdAt: '2026-04-14 13:30:00' },
  { id: 8, name: '西湖文化广场', type: 'Point', coordinates: [120.155, 30.278], createdAt: '2026-04-14 14:00:00' },
  { id: 9, name: '余杭塘河', type: 'LineString', coordinates: [[120.095, 30.295], [120.108, 30.288], [120.125, 30.280]], createdAt: '2026-04-14 15:00:00' },
  { id: 10, name: '黄龙体育中心', type: 'Point', coordinates: [120.147, 30.263], createdAt: '2026-04-14 16:00:00' },
  { id: 11, name: '良渚古城', type: 'Polygon', coordinates: [[119.978, 30.358], [119.995, 30.358], [119.995, 30.375], [119.978, 30.375]], createdAt: '2026-04-14 17:00:00' },
  { id: 12, name: '武林广场', type: 'Point', coordinates: [120.166, 30.279], createdAt: '2026-04-14 18:00:00' }
])

const filteredDataList = computed(() => {
  return dataList.value.filter((item) => {
    const matchName = !filterValues.value.name || item.name.toLowerCase().includes(filterValues.value.name.toLowerCase())
    const matchType = !filterValues.value.type || item.type === filterValues.value.type
    return matchName && matchType
  })
})

const paginatedDataList = computed(() => {
  const start = (currentPage.value - 1) * pageSize.value
  const end = start + pageSize.value
  return filteredDataList.value.slice(start, end)
})

const getTypeTagType = (type) => {
  const typeMap = { Point: 'success', LineString: 'warning', Polygon: 'info' }
  return typeMap[type] || ''
}

const getTypeName = (type) => {
  const typeMap = { Point: '点', LineString: '线', Polygon: '面' }
  return typeMap[type] || type
}

const formatCoordinates = (coords) => {
  if (!coords) return '-'
  if (Array.isArray(coords[0])) {
    return coords.slice(0, 2).map(c => `[${c[0].toFixed(4)}, ${c[1].toFixed(4)}]`).join('...')
  }
  return `[${coords[0].toFixed(4)}, ${coords[1].toFixed(4)}]`
}

const handleSearch = (filters) => {
  Object.assign(filterValues.value, filters)
  currentPage.value = 1
}

const handleReset = () => {
  filterValues.value = {
    name: '',
    type: ''
  }
  currentPage.value = 1
}

const handleSizeChange = (val) => {
  pageSize.value = val
  currentPage.value = 1
}

const handleCurrentChange = (val) => {
  currentPage.value = val
}

const handleImport = () => {
  ElMessage.info('导入功能开发中...')
}

const handleExportAll = () => {
  const exportData = {
    type: 'FeatureCollection',
    features: dataList.value.map(item => ({
      type: 'Feature',
      properties: {
        id: item.id,
        name: item.name,
        description: item.description || ''
      },
      geometry: {
        type: item.type,
        coordinates: item.coordinates
      }
    }))
  }

  const blob = new Blob([JSON.stringify(exportData, null, 2)], { type: 'application/json' })
  const url = URL.createObjectURL(blob)
  const link = document.createElement('a')
  link.href = url
  link.download = `map-data-export-${Date.now()}.geojson`
  link.click()
  URL.revokeObjectURL(url)

  ElMessage.success('数据导出成功！')
}

const handleView = (row) => {
  ElMessage.info(`查看标注：${row.name}`)
}

const handleDelete = async (row) => {
  try {
    await ElMessageBox.confirm(`确定要删除标注 "${row.name}" 吗？`, '提示', {
      confirmButtonText: '确定',
      cancelButtonText: '取消',
      type: 'warning'
    })
    const index = dataList.value.findIndex(item => item.id === row.id)
    if (index > -1) {
      dataList.value.splice(index, 1)
      ElMessage.success('删除成功')
    }
  } catch {
    // 用户取消
  }
}
</script>

<style scoped>
.card-header {
  display: flex;
  justify-content: space-between;
  align-items: center;
}

.card-title {
  font-size: 16px;
  font-weight: 600;
  color: #1d1d1f;
}

.header-actions {
  display: flex;
  gap: 12px;
}

.coordinate-text {
  font-family: monospace;
  font-size: 12px;
  color: #606266;
}

.pagination-wrapper {
  display: flex;
  justify-content: flex-end;
  margin-top: 16px;
}
</style>