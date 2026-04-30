<template>
  <div class="role-view">
    <el-config-provider :locale="zhCn">
      <BreadcrumbNav />
      <div class="page-header">
        <h1 class="page-title">角色管理</h1>
        <p class="page-desc">管理系统角色及权限分配</p>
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
            添加角色
          </el-button>
        </div>
        <el-table :data="tableData" style="width: 100%" v-loading="loading">
          <el-table-column prop="id" label="ID" width="80" />
          <el-table-column prop="roleCode" label="角色编码" width="160" />
          <el-table-column prop="roleName" label="角色名称" width="140" />
          <el-table-column prop="roleDesc" label="角色描述" min-width="200" show-overflow-tooltip />
          <el-table-column label="所属公司" width="120">
            <template #default="{ row }">
              <el-tag :type="row.companyName === '全局' ? 'warning' : 'primary'" round size="small">
                {{ row.companyName || '全局' }}
              </el-tag>
            </template>
          </el-table-column>
          <el-table-column label="状态" width="80">
            <template #default="{ row }">
              <el-tag :type="row.status === 1 ? 'success' : 'info'" round size="small">
                {{ row.status === 1 ? '正常' : '禁用' }}
              </el-tag>
            </template>
          </el-table-column>
          <el-table-column prop="sort" label="排序" width="80" />
          <el-table-column label="操作" width="220" fixed="right">
            <template #default="{ row }">
              <el-button size="small" type="primary" text @click="handleAssignMenu(row)">
                <i class="fa-solid fa-shield-halved" style="margin-right: 4px"></i>
                权限
              </el-button>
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

      <el-dialog v-model="formVisible" :title="isEdit ? '编辑角色' : '新增角色'" width="600px" :close-on-click-modal="false">
        <el-form ref="formRef" :model="formData" :rules="formRules" label-width="100px">
          <el-form-item label="角色编码" prop="roleCode">
            <el-input v-model="formData.roleCode" placeholder="请输入角色编码（如 COMPANY_ADMIN）" />
          </el-form-item>
          <el-form-item label="角色名称" prop="roleName">
            <el-input v-model="formData.roleName" placeholder="请输入角色名称" />
          </el-form-item>
          <el-form-item label="角色描述" prop="roleDesc">
            <el-input v-model="formData.roleDesc" type="textarea" :rows="2" placeholder="请输入角色描述" />
          </el-form-item>
          <el-form-item label="所属公司" prop="companyId">
            <el-select v-model="formData.companyId" placeholder="留空为全局角色" clearable style="width: 100%">
              <el-option v-for="c in companyList" :key="c.companyId" :label="c.companyName" :value="c.companyId" />
            </el-select>
          </el-form-item>
          <el-form-item label="排序" prop="sort">
            <el-input-number v-model="formData.sort" :min="0" :max="9999" />
          </el-form-item>
          <el-form-item label="状态" prop="status">
            <el-radio-group v-model="formData.status">
              <el-radio :value="1">正常</el-radio>
              <el-radio :value="0">禁用</el-radio>
            </el-radio-group>
          </el-form-item>
        </el-form>
        <template #footer>
          <el-button @click="formVisible = false">取消</el-button>
          <el-button type="primary" :loading="submitLoading" @click="handleSubmit">保存</el-button>
        </template>
      </el-dialog>

      <el-dialog v-model="assignVisible" title="分配菜单权限" width="500px" :close-on-click-modal="false">
        <p style="margin-bottom: 12px; color: var(--text-secondary);">
          角色：<el-tag type="primary" size="small">{{ currentRole?.roleName }}</el-tag>
        </p>
        <el-tree
          ref="menuTreeRef"
          :data="menuTreeData"
          show-checkbox
          node-key="id"
          :default-checked-keys="checkedMenuIds"
          :props="{ label: 'menuName', children: 'children' }"
          default-expand-all
        />
        <template #footer>
          <el-button @click="assignVisible = false">取消</el-button>
          <el-button type="primary" :loading="assignLoading" @click="handleSaveAssign">保存</el-button>
        </template>
      </el-dialog>
    </el-config-provider>
  </div>
</template>

<script setup>
import { ref, onMounted } from 'vue'
import { ElMessage, ElMessageBox, ElConfigProvider } from 'element-plus'
import zhCn from 'element-plus/es/locale/lang/zh-cn'
import ListFilter from '@admin/components/ListFilter.vue'
import BreadcrumbNav from '@admin/components/BreadcrumbNav.vue'
import { roleApi } from '@admin/api/role'
import { companyApi } from '@admin/api/company'
import { menuApi } from '@admin/api/menu'
import { companyMenuApi } from '@admin/api/companyMenu'

const currentPage = ref(1)
const pageSize = ref(10)
const total = ref(0)
const tableData = ref([])
const loading = ref(false)
const formVisible = ref(false)
const isEdit = ref(false)
const editingId = ref(null)
const formRef = ref(null)
const submitLoading = ref(false)
const companyList = ref([])

const assignVisible = ref(false)
const assignLoading = ref(false)
const currentRole = ref(null)
const menuTreeData = ref([])
const checkedMenuIds = ref([])
const menuTreeRef = ref(null)

const filterValues = ref({ roleName: '', companyId: '' })

const filterConfig = ref([
  { key: 'roleName', label: '角色名称', type: 'input', placeholder: '请输入角色名称' },
  {
    key: 'companyId', label: '所属公司', type: 'select',
    options: [{ label: '全部', value: '' }]
  }
])

const defaultFormData = () => ({
  roleCode: '',
  roleName: '',
  roleDesc: '',
  companyId: null,
  sort: 100,
  status: 1
})

const formData = ref(defaultFormData())

const formRules = {
  roleCode: [{ required: true, message: '请输入角色编码', trigger: 'blur' }],
  roleName: [{ required: true, message: '请输入角色名称', trigger: 'blur' }]
}

const fetchRoles = async () => {
  loading.value = true
  try {
    const params = { page: currentPage.value, size: pageSize.value, ...filterValues.value }
    const res = await roleApi.getPage(params)
    tableData.value = res.data.records || res.data.list || []
    total.value = res.data.total || 0
  } catch (e) {
    ElMessage.error('获取角色列表失败')
  } finally {
    loading.value = false
  }
}

const fetchCompanyList = async () => {
  try {
    const res = await companyApi.listAll()
    companyList.value = res.data || []
    const companyOptions = [
      { label: '全部', value: '' },
      ...companyList.value.map(c => ({ label: c.companyName, value: c.companyId }))
    ]
    filterConfig.value[1].options = companyOptions
  } catch (e) {
    console.error('获取公司列表失败', e)
  }
}

const handleSearch = (filters) => {
  Object.assign(filterValues.value, filters)
  currentPage.value = 1
  fetchRoles()
}

const handleReset = () => {
  filterValues.value = { roleName: '', companyId: '' }
  currentPage.value = 1
  fetchRoles()
}

const handleSizeChange = (val) => { pageSize.value = val; currentPage.value = 1; fetchRoles() }
const handleCurrentChange = (val) => { currentPage.value = val; fetchRoles() }

const handleAdd = () => {
  isEdit.value = false
  editingId.value = null
  formData.value = defaultFormData()
  formVisible.value = true
}

const handleEdit = (row) => {
  isEdit.value = true
  editingId.value = row.id
  formData.value = {
    roleCode: row.roleCode,
    roleName: row.roleName,
    roleDesc: row.roleDesc || '',
    companyId: row.companyId,
    sort: row.sort,
    status: row.status
  }
  formVisible.value = true
}

const handleSubmit = async () => {
  if (!formRef.value) return
  await formRef.value.validate(async (valid) => {
    if (valid) {
      submitLoading.value = true
      try {
        if (isEdit.value) {
          await roleApi.update(editingId.value, formData.value)
          ElMessage.success('更新成功')
        } else {
          await roleApi.create(formData.value)
          ElMessage.success('创建成功')
        }
        formVisible.value = false
        fetchRoles()
      } catch (e) {
        ElMessage.error(e.response?.data?.message || e.message || '操作失败')
      } finally {
        submitLoading.value = false
      }
    }
  })
}

const handleDelete = async (row) => {
  try {
    await ElMessageBox.confirm(`确定要删除角色「${row.roleName}」吗?`, '提示', {
      confirmButtonText: '确定', cancelButtonText: '取消', type: 'warning'
    })
    await roleApi.delete(row.id)
    ElMessage.success('删除成功')
    fetchRoles()
  } catch (e) {
    if (e !== 'cancel') ElMessage.error(e.response?.data?.message || '删除失败')
  }
}

const filterMenuTreeByAuthorizedIds = (tree, authorizedIds) => {
  if (!authorizedIds || authorizedIds.length === 0) return []
  const authorizedSet = new Set(authorizedIds)
  const filter = (nodes) => {
    return nodes
      .filter(node => authorizedSet.has(node.id))
      .map(node => ({
        ...node,
        children: node.children ? filter(node.children) : []
      }))
      .filter(node => {
        if (node.children && node.children.length > 0) return true
        const isLeaf = !node.children || node.children.length === 0
        return isLeaf && authorizedSet.has(node.id)
      })
  }
  return filter(tree)
}

const handleAssignMenu = async (row) => {
  currentRole.value = row
  try {
    const requests = [
      menuApi.getTreeForAssign(),
      roleApi.getRoleMenuIds(row.id)
    ]
    if (row.companyId) {
      requests.push(companyMenuApi.getByCompanyId(row.companyId))
    }
    const results = await Promise.all(requests)
    const treeRes = results[0]
    const menuIdsRes = results[1]
    const companyMenuIdsRes = row.companyId ? results[2] : null

    let fullTree = treeRes.data || []
    if (companyMenuIdsRes) {
      const companyMenuIds = companyMenuIdsRes.data || []
      fullTree = filterMenuTreeByAuthorizedIds(fullTree, companyMenuIds)
    }

    menuTreeData.value = fullTree
    checkedMenuIds.value = (menuIdsRes.data || []).filter(id => {
      return !menuTreeData.value.some(m => m.children?.some(c => c.id === id))
    })
    assignVisible.value = true
  } catch (e) {
    ElMessage.error('获取菜单数据失败')
  }
}

const handleSaveAssign = async () => {
  if (!menuTreeRef.value || !currentRole.value) return
  assignLoading.value = true
  try {
    const checkedKeys = menuTreeRef.value.getCheckedKeys()
    const halfCheckedKeys = menuTreeRef.value.getHalfCheckedKeys()
    const menuIds = [...checkedKeys, ...halfCheckedKeys]
    await roleApi.assignMenus({ roleId: currentRole.value.id, menuIds })
    ElMessage.success('权限分配成功')
    assignVisible.value = false
  } catch (e) {
    ElMessage.error(e.response?.data?.message || '权限分配失败')
  } finally {
    assignLoading.value = false
  }
}

onMounted(() => {
  fetchRoles()
  fetchCompanyList()
})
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
