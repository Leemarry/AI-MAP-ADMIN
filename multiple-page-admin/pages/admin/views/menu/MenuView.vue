<template>
  <div class="menu-view">
    <el-config-provider :locale="zhCn">
      <BreadcrumbNav />
      <div class="page-header">
        <h1 class="page-title">菜单管理</h1>
        <p class="page-desc">管理系统菜单及权限配置</p>
      </div>

      <div class="page-card">
        <div class="card-toolbar">
          <div></div>
          <el-button type="primary" @click="handleAdd(null)">
            <i class="fa-solid fa-plus" style="margin-right: 6px"></i>
            添加菜单
          </el-button>
        </div>
        <el-table
          :data="tableData"
          style="width: 100%"
          v-loading="loading"
          row-key="id"
          :tree-props="{ children: 'children', hasChildren: 'hasChildren' }"
          default-expand-all
        >
          <el-table-column prop="menuName" label="菜单名称" width="200" />
          <el-table-column prop="menuCode" label="菜单编码" width="160" />
          <el-table-column label="类型" width="100">
            <template #default="{ row }">
              <el-tag v-if="row.menuType === 1" type="warning" round size="small">目录</el-tag>
              <el-tag v-else-if="row.menuType === 2" type="primary" round size="small">菜单</el-tag>
              <el-tag v-else-if="row.menuType === 3" type="info" round size="small">按钮</el-tag>
            </template>
          </el-table-column>
          <el-table-column prop="path" label="路由路径" width="160" />
          <el-table-column prop="icon" label="图标" width="120" />
          <el-table-column prop="sort" label="排序" width="80" />
          <el-table-column label="状态" width="80">
            <template #default="{ row }">
              <el-tag :type="row.status === 1 ? 'success' : 'info'" round size="small">
                {{ row.status === 1 ? '正常' : '禁用' }}
              </el-tag>
            </template>
          </el-table-column>
          <el-table-column label="操作" width="220" fixed="right">
            <template #default="{ row }">
              <el-button v-if="row.menuType !== 3" size="small" @click="handleAdd(row)">
                <i class="fa-solid fa-plus" style="margin-right: 4px"></i>
                子菜单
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
      </div>

      <el-dialog v-model="formVisible" :title="isEdit ? '编辑菜单' : '新增菜单'" width="600px" :close-on-click-modal="false">
        <el-form ref="formRef" :model="formData" :rules="formRules" label-width="100px">
          <el-form-item label="上级菜单">
            <el-input :value="parentMenuName" disabled />
          </el-form-item>
          <el-form-item label="菜单类型" prop="menuType">
            <el-radio-group v-model="formData.menuType">
              <el-radio :value="1">目录</el-radio>
              <el-radio :value="2">菜单</el-radio>
              <el-radio :value="3">按钮</el-radio>
            </el-radio-group>
          </el-form-item>
          <el-form-item label="菜单名称" prop="menuName">
            <el-input v-model="formData.menuName" placeholder="请输入菜单名称" />
          </el-form-item>
          <el-form-item label="菜单编码" prop="menuCode">
            <el-input v-model="formData.menuCode" placeholder="请输入菜单编码（如 USER_MANAGE）" />
          </el-form-item>
          <el-form-item v-if="formData.menuType !== 3" label="路由路径" prop="path">
            <el-input v-model="formData.path" placeholder="请输入路由路径" />
          </el-form-item>
          <el-form-item v-if="formData.menuType !== 3" label="图标" prop="icon">
            <el-input v-model="formData.icon" placeholder="请输入图标类名（如 fa-gear）" />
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
    </el-config-provider>
  </div>
</template>

<script setup>
import { ref, onMounted } from 'vue'
import { ElMessage, ElMessageBox, ElConfigProvider } from 'element-plus'
import zhCn from 'element-plus/es/locale/lang/zh-cn'
import BreadcrumbNav from '@admin/components/BreadcrumbNav.vue'
import { menuApi } from '@admin/api/menu'

const tableData = ref([])
const loading = ref(false)
const formVisible = ref(false)
const isEdit = ref(false)
const editingId = ref(null)
const formRef = ref(null)
const submitLoading = ref(false)
const parentMenuName = ref('顶级菜单')

const defaultFormData = () => ({
  parentId: 0,
  menuName: '',
  menuCode: '',
  menuType: 2,
  path: '',
  icon: '',
  sort: 100,
  status: 1
})

const formData = ref(defaultFormData())

const formRules = {
  menuName: [{ required: true, message: '请输入菜单名称', trigger: 'blur' }],
  menuCode: [{ required: true, message: '请输入菜单编码', trigger: 'blur' }],
  menuType: [{ required: true, message: '请选择菜单类型', trigger: 'change' }]
}

const fetchMenus = async () => {
  loading.value = true
  try {
    const res = await menuApi.getTree()
    tableData.value = res.data || []
  } catch (e) {
    ElMessage.error('获取菜单列表失败')
  } finally {
    loading.value = false
  }
}

const handleAdd = (parentRow) => {
  isEdit.value = false
  editingId.value = null
  if (parentRow) {
    formData.value = { ...defaultFormData(), parentId: parentRow.id, menuType: parentRow.menuType === 1 ? 2 : 3 }
    parentMenuName.value = parentRow.menuName
  } else {
    formData.value = { ...defaultFormData(), parentId: 0 }
    parentMenuName.value = '顶级菜单'
  }
  formVisible.value = true
}

const handleEdit = (row) => {
  isEdit.value = true
  editingId.value = row.id
  formData.value = {
    parentId: row.parentId,
    menuName: row.menuName,
    menuCode: row.menuCode,
    menuType: row.menuType,
    path: row.path || '',
    icon: row.icon || '',
    sort: row.sort,
    status: row.status
  }
  parentMenuName.value = row.parentId === 0 ? '顶级菜单' : findMenuName(row.parentId, tableData.value) || '未知'
  formVisible.value = true
}

const findMenuName = (id, menus) => {
  for (const menu of menus) {
    if (menu.id === id) return menu.menuName
    if (menu.children) {
      const found = findMenuName(id, menu.children)
      if (found) return found
    }
  }
  return null
}

const handleSubmit = async () => {
  if (!formRef.value) return
  await formRef.value.validate(async (valid) => {
    if (valid) {
      submitLoading.value = true
      try {
        if (isEdit.value) {
          await menuApi.update(editingId.value, formData.value)
          ElMessage.success('更新成功')
        } else {
          await menuApi.create(formData.value)
          ElMessage.success('创建成功')
        }
        formVisible.value = false
        fetchMenus()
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
    await ElMessageBox.confirm(`确定要删除菜单「${row.menuName}」吗? 子菜单将一并删除。`, '提示', {
      confirmButtonText: '确定', cancelButtonText: '取消', type: 'warning'
    })
    await menuApi.delete(row.id)
    ElMessage.success('删除成功')
    fetchMenus()
  } catch (e) {
    if (e !== 'cancel') ElMessage.error(e.response?.data?.message || '删除失败')
  }
}

onMounted(() => { fetchMenus() })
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
</style>
