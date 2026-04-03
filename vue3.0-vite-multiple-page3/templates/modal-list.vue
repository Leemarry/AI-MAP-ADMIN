<template>
  <div class="list-view">
    <ListFilter
      v-model="filterValues"
      :filter-config="filterConfig"
      @search="handleSearch"
      @reset="handleReset"
    />
    <el-card>
      <template #header>
        <div class="card-header">
          <span class="card-title">页面标题</span>
          <el-button type="primary" @click="showAddModal = true">添加</el-button>
        </div>
      </template>
      <el-table :data="paginatedData" style="width: 100%">
        <el-table-column prop="id" label="ID" width="80" />
        <el-table-column prop="name" label="名称" />
        <el-table-column label="操作" width="150">
          <template #default="{ row }">
            <el-button size="small" @click="handleEdit(row)">编辑</el-button>
            <el-button size="small" type="danger" @click="handleDelete(row)">删除</el-button>
          </template>
        </el-table-column>
      </el-table>
      <div class="pagination-wrapper">
        <el-pagination
          v-model:current-page="currentPage"
          v-model:page-size="pageSize"
          :page-sizes="[10, 20, 50, 100]"
          :total="filteredData.length"
          layout="total, sizes, prev, pager, next, jumper"
          @size-change="handleSizeChange"
          @current-change="handleCurrentChange"
        />
      </div>
    </el-card>

    <el-dialog v-model="showAddModal" title="添加数据" width="500px">
      <el-form :model="formData" label-width="80px">
        <el-form-item label="名称">
          <el-input v-model="formData.name" placeholder="请输入名称" />
        </el-form-item>
      </el-form>
      <template #footer>
        <el-button @click="showAddModal = false">取消</el-button>
        <el-button type="primary" @click="handleSubmit">确定</el-button>
      </template>
    </el-dialog>

    <el-dialog v-model="showEditModal" title="编辑数据" width="500px">
      <el-form :model="formData" label-width="80px">
        <el-form-item label="名称">
          <el-input v-model="formData.name" placeholder="请输入名称" />
        </el-form-item>
      </el-form>
      <template #footer>
        <el-button @click="showEditModal = false">取消</el-button>
        <el-button type="primary" @click="handleSubmit">确定</el-button>
      </template>
    </el-dialog>
  </div>
</template>

<script setup>
import { ref, computed } from 'vue'
import ListFilter from '../components/ListFilter.vue'

const data = ref([
  { id: 1, name: '示例数据1' },
  { id: 2, name: '示例数据2' },
  { id: 3, name: '示例数据3' }
])

const filterValues = ref({
  name: ''
})

const filterConfig = ref([
  {
    key: 'name',
    label: '名称',
    type: 'input',
    placeholder: '请输入名称'
  }
])

const showAddModal = ref(false)
const showEditModal = ref(false)
const formData = ref({
  id: null,
  name: ''
})

const currentPage = ref(1)
const pageSize = ref(10)

const filteredData = computed(() => {
  return data.value.filter((item) => {
    const matchName = !filterValues.value.name || item.name.includes(filterValues.value.name)
    return matchName
  })
})

const paginatedData = computed(() => {
  const start = (currentPage.value - 1) * pageSize.value
  const end = start + pageSize.value
  return filteredData.value.slice(start, end)
})

const handleEdit = (row) => {
  formData.value = { ...row }
  showEditModal.value = true
}

const handleDelete = (row) => {
  console.log('删除:', row)
}

const handleSubmit = () => {
  console.log('提交:', formData.value)
  showAddModal.value = false
  showEditModal.value = false
}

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
