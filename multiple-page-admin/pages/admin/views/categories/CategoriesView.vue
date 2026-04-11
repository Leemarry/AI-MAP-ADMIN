<template>
  <div class="categories-view">
    <ListFilter
      v-model="filterValues"
      :filter-config="filterConfig"
      @search="handleSearch"
      @reset="handleReset"
    />
    <el-card>
      <template #header>
        <div class="card-header">
          <span class="card-title">分类管理</span>
          <el-button type="primary">添加分类</el-button>
        </div>
      </template>
      <el-table :data="paginatedCategories" style="width: 100%">
        <el-table-column prop="id" label="ID" width="80" />
        <el-table-column prop="name" label="分类名称" />
        <el-table-column prop="count" label="文章数" width="100" />
        <el-table-column label="操作" width="200">
          <template #default="{ row }">
            <el-button size="small">编辑</el-button>
            <el-button size="small" type="danger">删除</el-button>
          </template>
        </el-table-column>
      </el-table>
      <div class="pagination-wrapper">
        <el-pagination
          v-model:current-page="currentPage"
          v-model:page-size="pageSize"
          :page-sizes="[10, 20, 50, 100]"
          :total="filteredCategories.length"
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
import ListFilter from '@admin/components/ListFilter.vue'

const categories = ref([
  { id: 1, name: '技术', count: 45 },
  { id: 2, name: '资讯', count: 23 },
  { id: 3, name: '教程', count: 18 },
  { id: 4, name: '观点', count: 12 },
  { id: 5, name: '工具', count: 8 },
  { id: 6, name: '设计', count: 15 },
  { id: 7, name: '产品', count: 10 },
  { id: 8, name: '运营', count: 6 },
  { id: 9, name: '职场', count: 9 },
  { id: 10, name: '生活', count: 11 },
  { id: 11, name: 'AI', count: 20 },
  { id: 12, name: '云原生', count: 7 }
])

const filterValues = ref({
  name: ''
})

const filterConfig = ref([
  {
    key: 'name',
    label: '分类名称',
    type: 'input',
    placeholder: '请输入分类名称'
  }
])

const currentPage = ref(1)
const pageSize = ref(10)

const filteredCategories = computed(() => {
  return categories.value.filter((category) => {
    const matchName = !filterValues.value.name || category.name.includes(filterValues.value.name)
    return matchName
  })
})

const paginatedCategories = computed(() => {
  const start = (currentPage.value - 1) * pageSize.value
  const end = start + pageSize.value
  return filteredCategories.value.slice(start, end)
})

const handleSearch = (filters) => {
  console.log('查询筛选条件:', filters)
  currentPage.value = 1
}

const handleReset = () => {
  console.log('重置筛选')
  currentPage.value = 1
}

const handleSizeChange = (val) => {
  pageSize.value = val
  currentPage.value = 1
}

const handleCurrentChange = (val) => {
  currentPage.value = val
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

.pagination-wrapper {
  display: flex;
  justify-content: flex-end;
  margin-top: 16px;
}
</style>
