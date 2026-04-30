<template>
  <div class="users-view">
    <el-config-provider :locale="zhCn">
      <BreadcrumbNav />
      <div class="page-header">
        <h1 class="page-title">用户管理</h1>
        <p class="page-desc">管理系统用户账号、权限和状态</p>
      </div>

      <div class="page-card">
        <div class="card-toolbar">
          <ListFilter
            v-model="filterValues"
            :filter-config="filterConfig"
            @search="handleSearch"
            @reset="handleReset"
          />
          <el-button type="primary" @click="handleAdd">
            <i class="fa-solid fa-plus" style="margin-right: 6px"></i>
            添加用户
          </el-button>
        </div>
        <el-table :data="tableData" style="width: 100%" v-loading="loading">
          <el-table-column label="头像" width="80">
            <template #default="{ row }">
              <el-avatar v-if="row.avatarUrl" :src="row.avatarUrl" :size="40" />
              <el-avatar v-else :size="40" style="background: var(--color-primary);">
                {{ row.nickname?.charAt(0) }}
              </el-avatar>
            </template>
          </el-table-column>
          <el-table-column prop="id" label="ID" width="80" />
          <el-table-column prop="username" label="用户名" width="120" />
          <el-table-column prop="nickname" label="昵称" width="120" />
          <el-table-column prop="email" label="邮箱" />
          <el-table-column prop="phone" label="手机号" width="130" />
          <el-table-column label="所属公司" width="120">
            <template #default="{ row }">
              <el-tag v-if="row.companyName" type="primary" round size="small">{{ row.companyName }}</el-tag>
              <el-tag v-else type="info" round size="small">无</el-tag>
            </template>
          </el-table-column>
          <el-table-column label="角色" width="150">
            <template #default="{ row }">
              <template v-if="row.roleNames && row.roleNames.length > 0">
                <el-tag v-for="name in row.roleNames" :key="name" round size="small" style="margin-right: 4px; margin-bottom: 2px;">{{ name }}</el-tag>
              </template>
              <el-tag v-else type="info" round size="small">无</el-tag>
            </template>
          </el-table-column>
          <el-table-column label="性别" width="80">
            <template #default="{ row }">
              {{ getGenderText(row.gender) }}
            </template>
          </el-table-column>
          <el-table-column label="用户类型" width="100">
            <template #default="{ row }">
              <el-tag :type="row.userType === 1 ? 'danger' : 'primary'" round size="small">
                {{ getUserTypeText(row.userType) }}
              </el-tag>
            </template>
          </el-table-column>
          <el-table-column label="状态" width="100">
            <template #default="{ row }">
              <el-tag :type="row.status === 1 ? 'success' : 'info'" round size="small">
                {{ getStatusText(row.status) }}
              </el-tag>
            </template>
          </el-table-column>
          <el-table-column label="操作" width="160" fixed="right">
            <template #default="{ row }">
              <el-button size="small" @click="handleEdit(row)">
                <i class="fa-solid fa-pen" style="margin-right: 4px"></i>
                编辑
              </el-button>
              <el-button size="small" type="danger" text @click="handleDelete(row)">
                <i class="fa-solid fa-trash"></i>
              </el-button>
            </template>
          </el-table-column>
        </el-table>
        <div class="pagination-wrapper">
          <el-pagination
            v-model:current-page="currentPage"
            v-model:page-size="pageSize"
            :page-sizes="[10, 20, 50, 100]"
            :total="total"
            layout="total, sizes, prev, pager, next, jumper"
            @size-change="handleSizeChange"
            @current-change="handleCurrentChange"
          />
        </div>
      </div>

      <UserForm
        v-model:visible="formVisible"
        :user-id="editingUserId"
        @success="fetchUsers"
      />
    </el-config-provider>
  </div>
</template>

<script setup>
import { ref, onMounted } from 'vue'
import { ElMessage, ElMessageBox, ElConfigProvider } from 'element-plus'
import zhCn from 'element-plus/es/locale/lang/zh-cn'
import ListFilter from '@admin/components/ListFilter.vue'
import UserForm from '@admin/components/UserForm.vue'
import { userApi } from '@admin/api/user'
import { companyApi } from '@admin/api/company'
import BreadcrumbNav from '@admin/components/BreadcrumbNav.vue'

const currentPage = ref(1)
const pageSize = ref(10)
const total = ref(0)
const tableData = ref([])
const loading = ref(false)
const formVisible = ref(false)
const editingUserId = ref(null)

const filterValues = ref({
  username: '',
  nickname: '',
  gender: '',
  status: '',
  userType: '',
  companyId: ''
})

const filterConfig = ref([
  { key: 'username', label: '用户名', type: 'input', placeholder: '请输入用户名' },
  { key: 'nickname', label: '昵称', type: 'input', placeholder: '请输入昵称' },
  {
    key: 'gender', label: '性别', type: 'select',
    options: [{ label: '全部', value: '' }, { label: '男', value: 1 }, { label: '女', value: 2 }, { label: '未知', value: 0 }]
  },
  {
    key: 'status', label: '状态', type: 'select',
    options: [{ label: '全部', value: '' }, { label: '正常', value: 1 }, { label: '禁用', value: 0 }]
  },
  {
    key: 'companyId', label: '所属公司', type: 'select',
    options: [{ label: '全部', value: '' }]
  },
  {
    key: 'userType', label: '用户类型', type: 'select',
    options: [{ label: '全部', value: '' }, { label: '管理员', value: 1 }, { label: '普通用户', value: 2 }]
  }
])

const getGenderText = (gender) => {
  const map = { 0: '未知', 1: '男', 2: '女' }
  return map[gender] || '未知'
}

const getUserTypeText = (userType) => {
  const map = { 1: '管理员', 2: '普通用户' }
  return map[userType] || '未知'
}

const getStatusText = (status) => {
  const map = { 0: '禁用', 1: '正常' }
  return map[status] || '未知'
}

const loadCompanyOptions = async () => {
  try {
    const res = await companyApi.listAll()
    const options = [{ label: '全部', value: '' }]
    if (res.data) {
      res.data.forEach(c => options.push({ label: c.companyName, value: c.companyId }))
    }
    filterConfig.value = filterConfig.value.map(f => {
      if (f.key === 'companyId') return { ...f, options }
      return f
    })
  } catch (e) {
    console.error('获取公司列表失败', e)
  }
}

const fetchUsers = async () => {
  loading.value = true
  try {
    const params = { page: currentPage.value, size: pageSize.value, ...filterValues.value }
    const res = await userApi.getPage(params)
    tableData.value = res.data.records || res.data.list || []
    total.value = res.data.total || 0
  } catch (e) {
    ElMessage.error('获取用户列表失败')
  } finally {
    loading.value = false
  }
}

const handleSearch = (filters) => {
  Object.assign(filterValues.value, filters)
  currentPage.value = 1
  fetchUsers()
}

const handleReset = () => {
  filterValues.value = { username: '', nickname: '', gender: '', status: '', userType: '', companyId: '' }
  currentPage.value = 1
  fetchUsers()
}

const handleSizeChange = (val) => { pageSize.value = val; currentPage.value = 1; fetchUsers() }
const handleCurrentChange = (val) => { currentPage.value = val; fetchUsers() }
const handleAdd = () => { editingUserId.value = null; formVisible.value = true }
const handleEdit = (row) => { editingUserId.value = row.id; formVisible.value = true }

const handleDelete = async (row) => {
  try {
    await ElMessageBox.confirm(`确定要删除用户「${row.nickname || row.username}」吗?`, '提示', {
      confirmButtonText: '确定', cancelButtonText: '取消', type: 'warning'
    })
    await userApi.delete(row.id)
    ElMessage.success('删除成功')
    fetchUsers()
  } catch (e) {
    if (e !== 'cancel') ElMessage.error(e.response?.data?.message || '删除失败')
  }
}

onMounted(() => { fetchUsers(); loadCompanyOptions() })
</script>

<style scoped lang="scss">
.page-header { margin-bottom: 24px; }
.page-title { font-size: 24px; font-weight: 600; color: var(--text-primary); margin: 0 0 8px 0; }
.page-desc { font-size: 14px; color: var(--text-secondary); margin: 0; }

.page-card {
  background: var(--bg-card);
  border: 1px solid var(--border-card);
  border-radius: $radius-lg;
  padding: 24px;
}

.card-toolbar {
  display: flex;
  justify-content: space-between;
  align-items: flex-start;
  margin-bottom: 20px;
  gap: 16px;
  flex-wrap: wrap;
}

.pagination-wrapper {
  display: flex;
  justify-content: flex-end;
  margin-top: 16px;
}
</style>
