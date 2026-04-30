<template>
  <div class="company-view">
    <el-config-provider :locale="zhCn">
      <BreadcrumbNav />
      <div class="page-header">
        <h1 class="page-title">公司管理</h1>
        <p class="page-desc">管理系统入驻公司信息</p>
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
            添加公司
          </el-button>
        </div>
        <el-table :data="tableData" style="width: 100%" v-loading="loading">
          <el-table-column prop="companyId" label="ID" width="80" />
          <el-table-column prop="companyName" label="公司名称" width="180" />
          <el-table-column prop="companyContact" label="联系人" width="120" />
          <el-table-column prop="companyPhone" label="电话" width="130" />
          <el-table-column prop="companyEmail" label="邮箱" min-width="180" />
          <el-table-column prop="companyAddress" label="地址" min-width="200" show-overflow-tooltip />
          <el-table-column prop="createdAt" label="创建时间" width="170" />
          <el-table-column label="操作" width="240" fixed="right">
            <template #default="{ row }">
              <el-button size="small" type="primary" text @click="handleMenuAuth(row)">
                <i class="fa-solid fa-shield-halved" style="margin-right: 4px"></i>
                菜单授权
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

      <el-dialog v-model="formVisible" :title="isEdit ? '编辑公司' : '新增公司'" width="600px" :close-on-click-modal="false">
        <el-form ref="formRef" :model="formData" :rules="formRules" label-width="100px">
          <el-form-item label="公司名称" prop="companyName">
            <el-input v-model="formData.companyName" placeholder="请输入公司名称" />
          </el-form-item>
          <el-form-item label="联系人" prop="companyContact">
            <el-input v-model="formData.companyContact" placeholder="请输入联系人" />
          </el-form-item>
          <el-form-item label="联系电话" prop="companyPhone">
            <el-input v-model="formData.companyPhone" placeholder="请输入联系电话" />
          </el-form-item>
          <el-form-item label="邮箱" prop="companyEmail">
            <el-input v-model="formData.companyEmail" placeholder="请输入邮箱" />
          </el-form-item>
          <el-form-item label="地址" prop="companyAddress">
            <el-input v-model="formData.companyAddress" placeholder="请输入公司地址" />
          </el-form-item>
          <el-form-item label="简介" prop="companyIntro">
            <el-input v-model="formData.companyIntro" type="textarea" :rows="3" placeholder="请输入公司简介" />
          </el-form-item>
        </el-form>
        <template #footer>
          <el-button @click="formVisible = false">取消</el-button>
          <el-button type="primary" :loading="submitLoading" @click="handleSubmit">保存</el-button>
        </template>
      </el-dialog>

      <el-dialog v-model="menuAuthVisible" title="菜单授权" width="500px" :close-on-click-modal="false">
        <p style="margin-bottom: 12px; color: var(--text-secondary);">
          公司：<el-tag type="primary" size="small">{{ currentCompany?.companyName }}</el-tag>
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
          <el-button @click="menuAuthVisible = false">取消</el-button>
          <el-button type="primary" :loading="menuAuthLoading" @click="handleSaveMenuAuth">保存</el-button>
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
import { companyApi } from '@admin/api/company'
import { companyMenuApi } from '@admin/api/companyMenu'
import { menuApi } from '@admin/api/menu'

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
const menuAuthVisible = ref(false)
const menuAuthLoading = ref(false)
const currentCompany = ref(null)
const menuTreeData = ref([])
const checkedMenuIds = ref([])
const menuTreeRef = ref(null)

const filterValues = ref({ companyName: '' })

const filterConfig = ref([
  { key: 'companyName', label: '公司名称', type: 'input', placeholder: '请输入公司名称' }
])

const defaultFormData = () => ({
  companyName: '',
  companyContact: '',
  companyPhone: '',
  companyEmail: '',
  companyAddress: '',
  companyIntro: ''
})

const formData = ref(defaultFormData())

const formRules = {
  companyName: [
    { required: true, message: '请输入公司名称', trigger: 'blur' }
  ]
}

const fetchCompanies = async () => {
  loading.value = true
  try {
    const params = { page: currentPage.value, size: pageSize.value, ...filterValues.value }
    const res = await companyApi.getPage(params)
    tableData.value = res.data.records || res.data.list || []
    total.value = res.data.total || 0
  } catch (e) {
    ElMessage.error('获取公司列表失败')
  } finally {
    loading.value = false
  }
}

const handleSearch = (filters) => {
  Object.assign(filterValues.value, filters)
  currentPage.value = 1
  fetchCompanies()
}

const handleReset = () => {
  filterValues.value = { companyName: '' }
  currentPage.value = 1
  fetchCompanies()
}

const handleSizeChange = (val) => { pageSize.value = val; currentPage.value = 1; fetchCompanies() }
const handleCurrentChange = (val) => { currentPage.value = val; fetchCompanies() }

const handleAdd = () => {
  isEdit.value = false
  editingId.value = null
  formData.value = defaultFormData()
  formVisible.value = true
}

const handleEdit = (row) => {
  isEdit.value = true
  editingId.value = row.companyId
  formData.value = {
    companyName: row.companyName,
    companyContact: row.companyContact || '',
    companyPhone: row.companyPhone || '',
    companyEmail: row.companyEmail || '',
    companyAddress: row.companyAddress || '',
    companyIntro: row.companyIntro || ''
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
          await companyApi.update(editingId.value, formData.value)
          ElMessage.success('更新成功')
        } else {
          await companyApi.create(formData.value)
          ElMessage.success('创建成功')
        }
        formVisible.value = false
        fetchCompanies()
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
    await ElMessageBox.confirm(`确定要删除公司「${row.companyName}」吗?`, '提示', {
      confirmButtonText: '确定', cancelButtonText: '取消', type: 'warning'
    })
    await companyApi.delete(row.companyId)
    ElMessage.success('删除成功')
    fetchCompanies()
  } catch (e) {
    if (e !== 'cancel') ElMessage.error(e.response?.data?.message || '删除失败')
  }
}

const handleMenuAuth = async (row) => {
  currentCompany.value = row
  try {
    const [treeRes, menuIdsRes] = await Promise.all([
      menuApi.getTree(),
      companyMenuApi.getByCompanyId(row.companyId)
    ])
    menuTreeData.value = treeRes.data || []
    checkedMenuIds.value = (menuIdsRes.data || []).filter(id => {
      return !menuTreeData.value.some(m => m.children?.some(c => c.id === id))
    })
    menuAuthVisible.value = true
  } catch (e) {
    ElMessage.error('获取菜单数据失败')
  }
}

const handleSaveMenuAuth = async () => {
  if (!menuTreeRef.value || !currentCompany.value) return
  menuAuthLoading.value = true
  try {
    const checkedKeys = menuTreeRef.value.getCheckedKeys()
    const halfCheckedKeys = menuTreeRef.value.getHalfCheckedKeys()
    const menuIds = [...checkedKeys, ...halfCheckedKeys]
    await companyMenuApi.assign({ companyId: currentCompany.value.companyId, menuIds })
    ElMessage.success('菜单授权成功')
    menuAuthVisible.value = false
  } catch (e) {
    ElMessage.error(e.response?.data?.message || '菜单授权失败')
  } finally {
    menuAuthLoading.value = false
  }
}

onMounted(() => { fetchCompanies() })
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
