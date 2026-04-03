<template>
  <div class="users-view">
    <ListFilter
      v-model="filterValues"
      :filter-config="filterConfig"
      @search="handleSearch"
      @reset="handleReset"
    />
    <el-card>
      <template #header>
        <div class="card-header">
          <span class="card-title">用户管理</span>
          <el-button type="primary" @click="$router.push('/users/add')">添加用户</el-button>
        </div>
      </template>
      <el-table :data="paginatedUsers" style="width: 100%">
        <el-table-column prop="id" label="ID" width="80" />
        <el-table-column prop="name" label="姓名" width="120" />
        <el-table-column prop="email" label="邮箱" />
        <el-table-column prop="role" label="角色" width="100">
          <template #default="{ row }">
            <el-tag :type="row.role === 'admin' ? 'danger' : 'primary'">
              {{ row.role }}
            </el-tag>
          </template>
        </el-table-column>
        <el-table-column prop="status" label="状态" width="100">
          <template #default="{ row }">
            <el-tag :type="row.status === 'active' ? 'success' : 'info'">
              {{ row.status === 'active' ? '启用' : '禁用' }}
            </el-tag>
          </template>
        </el-table-column>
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
          :total="filteredUsers.length"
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
import ListFilter from '../components/ListFilter.vue'

const users = ref([
  { id: 1, name: '张三', email: 'zhangsan@example.com', role: 'admin', status: 'active' },
  { id: 2, name: '李四', email: 'lisi@example.com', role: 'user', status: 'active' },
  { id: 3, name: '王五', email: 'wangwu@example.com', role: 'user', status: 'inactive' },
  { id: 4, name: '赵六', email: 'zhaoliu@example.com', role: 'user', status: 'active' },
  { id: 5, name: '钱七', email: 'qianqi@example.com', role: 'user', status: 'active' },
  { id: 6, name: '孙八', email: 'sunba@example.com', role: 'user', status: 'active' },
  { id: 7, name: '周九', email: 'zhoujiu@example.com', role: 'user', status: 'inactive' },
  { id: 8, name: '吴十', email: 'wushi@example.com', role: 'user', status: 'active' },
  { id: 9, name: '郑十一', email: 'zheng11@example.com', role: 'user', status: 'active' },
  { id: 10, name: '王十二', email: 'wang12@example.com', role: 'user', status: 'active' },
  { id: 11, name: '李十三', email: 'li13@example.com', role: 'user', status: 'active' },
  { id: 12, name: '张十四', email: 'zhang14@example.com', role: 'user', status: 'inactive' },
  { id: 13, name: '刘十五', email: 'liu15@example.com', role: 'user', status: 'active' },
  { id: 14, name: '陈十六', email: 'chen16@example.com', role: 'user', status: 'active' },
  { id: 15, name: '杨十七', email: 'yang17@example.com', role: 'user', status: 'active' }
])

const filterValues = ref({
  name: '',
  email: '',
  role: '',
  status: ''
})

const filterConfig = ref([
  {
    key: 'name',
    label: '姓名',
    type: 'input',
    placeholder: '请输入姓名'
  },
  {
    key: 'email',
    label: '邮箱',
    type: 'input',
    placeholder: '请输入邮箱'
  },
  {
    key: 'role',
    label: '角色',
    type: 'select',
    options: [
      { label: '全部', value: '' },
      { label: '管理员', value: 'admin' },
      { label: '普通用户', value: 'user' }
    ]
  },
  {
    key: 'status',
    label: '状态',
    type: 'select',
    options: [
      { label: '全部', value: '' },
      { label: '启用', value: 'active' },
      { label: '禁用', value: 'inactive' }
    ]
  }
])

const currentPage = ref(1)
const pageSize = ref(10)

const filteredUsers = computed(() => {
  return users.value.filter((user) => {
    const matchName = !filterValues.value.name || user.name.includes(filterValues.value.name)
    const matchEmail = !filterValues.value.email || user.email.includes(filterValues.value.email)
    const matchRole = !filterValues.value.role || user.role === filterValues.value.role
    const matchStatus = !filterValues.value.status || user.status === filterValues.value.status
    return matchName && matchEmail && matchRole && matchStatus
  })
})

const paginatedUsers = computed(() => {
  const start = (currentPage.value - 1) * pageSize.value
  const end = start + pageSize.value
  return filteredUsers.value.slice(start, end)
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
