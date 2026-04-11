<template>
  <div class="database-table-view">
    <ListFilter
      v-model="filterValues"
      :filter-config="filterConfig"
      @search="handleSearch"
      @reset="handleReset"
    />
    <el-card>
      <template #header>
        <div class="card-header">
          <span class="card-title">数据库表配置</span>
          <el-button type="primary" @click="handleAdd">
            <el-icon><Plus /></el-icon>
            新增
          </el-button>
        </div>
      </template>
      <el-table :data="tableData" style="width: 100%" v-loading="loading">
        <el-table-column prop="id" label="ID" width="80" />
        <el-table-column prop="ipPort" label="IP:端口" width="150" />
        <el-table-column prop="operator" label="运营商" width="100" />
        <el-table-column prop="database" label="数据库" width="120" />
        <el-table-column prop="tableName" label="表名" width="150" />
        <el-table-column label="关联表" width="200">
          <template #default="{ row }">
            <el-tag
              v-for="table in row.relatedTables"
              :key="table"
              size="small"
              style="margin-right: 4px;"
            >
              {{ table }}
            </el-tag>
          </template>
        </el-table-column>
        <el-table-column prop="description" label="本表描述" min-width="120" />
        <el-table-column prop="remark" label="备注" width="120" />
        <el-table-column label="操作" width="150" fixed="right">
          <template #default="{ row }">
            <el-button size="small" @click="handleDetail(row)">详情</el-button>
            <el-button size="small" type="danger" @click="handleDelete(row)">删除</el-button>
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
    </el-card>

    <el-dialog
      v-model="addDialogVisible"
      title="新增数据库表配置"
      width="800px"
      :close-on-click-modal="false"
    >
      <el-form ref="addFormRef" :model="addForm" :rules="addFormRules" label-width="120px">
        <el-form-item label="IP:端口" prop="ipPort">
          <el-select v-model="addForm.ipPort" placeholder="请选择IP:端口" style="width: 100%">
            <el-option
              v-for="ip in ipList"
              :key="ip"
              :label="ip"
              :value="ip"
            />
          </el-select>
        </el-form-item>
        <el-form-item label="运营商" prop="operator">
          <el-select v-model="addForm.operator" placeholder="请选择运营商" style="width: 100%">
            <el-option
              v-for="op in operatorList"
              :key="op"
              :label="op"
              :value="op"
            />
          </el-select>
        </el-form-item>
        <el-form-item label="数据库" prop="database">
          <el-select v-model="addForm.database" placeholder="请选择数据库" style="width: 100%">
            <el-option
              v-for="db in databaseList"
              :key="db"
              :label="db"
              :value="db"
            />
          </el-select>
        </el-form-item>
        <el-form-item label="表名" prop="tableName">
          <el-input v-model="addForm.tableName" placeholder="请输入表名" />
        </el-form-item>
        <el-form-item label="关联表" prop="relatedTables">
          <el-select
            v-model="addForm.relatedTables"
            multiple
            placeholder="请选择关联表（可多选）"
            style="width: 100%"
          >
            <el-option
              v-for="table in tableList"
              :key="table"
              :label="table"
              :value="table"
            />
          </el-select>
        </el-form-item>
        <el-form-item label="本表描述" prop="description">
          <el-input v-model="addForm.description" placeholder="请输入本表描述" />
        </el-form-item>

        <el-form-item label="用户描述" prop="userDescription">
          <div class="textarea-wrapper">
            <el-input
              v-model="addForm.userDescription"
              type="textarea"
              :rows="4"
              placeholder="请输入表设计描述，例如：创建一个用户表，包含用户ID、用户名、邮箱、注册时间等字段"
            />
            <div class="preview-btn-wrapper">
              <el-button
                class="preview-btn"
                type="primary"
                :loading="previewLoading"
                @click="handlePreview"
              >
                <el-icon><Promotion /></el-icon>
                生成
              </el-button>
            </div>
          </div>
        </el-form-item>

        <el-collapse-transition>
          <div v-if="showPreview" class="preview-section">
            <el-divider content-position="left">生成结果</el-divider>
            <div v-if="!previewData.canCreate" class="ai-suggestions">
              <el-alert
                title="AI 建议"
                type="warning"
                :closable="false"
                show-icon
              >
                <p style="white-space: pre-wrap; margin-top: 8px;">{{ previewData.aiSuggestions }}</p>
              </el-alert>
            </div>
            <div v-else>
              <el-form-item label="表结构">
                <el-table :data="previewData.tableStructure" border size="small">
                  <el-table-column prop="field" label="字段名" width="120" />
                  <el-table-column prop="type" label="类型" width="100" />
                  <el-table-column prop="length" label="长度" width="80" />
                  <el-table-column prop="isPrimaryKey" label="主键" width="80">
                    <template #default="{ row }">
                      <el-tag v-if="row.isPrimaryKey" type="success" size="small">是</el-tag>
                      <span v-else>-</span>
                    </template>
                  </el-table-column>
                  <el-table-column prop="isAutoIncrement" label="自增" width="80">
                    <template #default="{ row }">
                      <el-tag v-if="row.isAutoIncrement" type="success" size="small">是</el-tag>
                      <span v-else>-</span>
                    </template>
                  </el-table-column>
                  <el-table-column prop="comment" label="注释" />
                </el-table>
              </el-form-item>
              <el-form-item label="创建SQL">
                <div class="sql-block">
                  <pre>{{ previewData.createSql }}</pre>
                  <el-button size="small" @click="handleCopy(previewData.createSql)">
                    <el-icon><DocumentCopy /></el-icon>
                    复制
                  </el-button>
                </div>
              </el-form-item>
            </div>
          </div>
        </el-collapse-transition>
      </el-form>

      <template #footer>
        <el-button @click="addDialogVisible = false">取消</el-button>
        <el-button type="primary" @click="handleSubmit" :loading="submitLoading">提交</el-button>
      </template>
    </el-dialog>

    <el-drawer
      v-model="detailDrawerVisible"
      title="数据库表详情"
      size="600px"
    >
      <el-tabs>
        <el-tab-pane label="用户描述">
          <div class="detail-content">
            <p>{{ currentDetail.userDescription || '暂无描述' }}</p>
          </div>
        </el-tab-pane>
        <el-tab-pane label="表结构">
          <el-table :data="currentDetail.tableStructure || []" border size="small">
            <el-table-column prop="field" label="字段名" width="120" />
            <el-table-column prop="type" label="类型" width="100" />
            <el-table-column prop="length" label="长度" width="80" />
            <el-table-column prop="isPrimaryKey" label="主键" width="80">
              <template #default="{ row }">
                <el-tag v-if="row.isPrimaryKey" type="success" size="small">是</el-tag>
                <span v-else>-</span>
              </template>
            </el-table-column>
            <el-table-column prop="isAutoIncrement" label="自增" width="80">
              <template #default="{ row }">
                <el-tag v-if="row.isAutoIncrement" type="success" size="small">是</el-tag>
                <span v-else>-</span>
              </template>
            </el-table-column>
            <el-table-column prop="comment" label="注释" />
          </el-table>
        </el-tab-pane>
        <el-tab-pane label="创建SQL">
          <div class="sql-block">
            <pre>{{ currentDetail.createSql || '' }}</pre>
            <el-button size="small" @click="handleCopy(currentDetail.createSql)">
              <el-icon><DocumentCopy /></el-icon>
              复制
            </el-button>
          </div>
        </el-tab-pane>
      </el-tabs>
    </el-drawer>
  </div>
</template>

<script setup>
import { ref, reactive, computed, onMounted } from 'vue'
import { ElMessage, ElMessageBox } from 'element-plus'
import { Search, Refresh, Plus, Promotion, DocumentCopy } from '@element-plus/icons-vue'
import ListFilter from '@admin/components/ListFilter.vue'
import { databaseTableApi } from '@admin/api/databaseTable'

const loading = ref(false)
const previewLoading = ref(false)
const submitLoading = ref(false)

const filterValues = ref({
  ipPort: '',
  description: '',
  tableName: '',
  database: ''
})

const filterConfig = ref([
  {
    key: 'ipPort',
    label: 'IP',
    type: 'select',
    options: []
  },
  {
    key: 'description',
    label: '描述',
    type: 'input',
    placeholder: '请输入描述'
  },
  {
    key: 'tableName',
    label: '表名',
    type: 'select',
    options: []
  },
  {
    key: 'database',
    label: '库名',
    type: 'select',
    options: []
  }
])

const tableData = ref([])
const ipList = ref([])
const tableList = ref([])
const databaseList = ref([])
const operatorList = ref([])

const currentPage = ref(1)
const pageSize = ref(10)
const total = ref(0)

const addDialogVisible = ref(false)
const detailDrawerVisible = ref(false)
const showPreview = ref(false)

const addFormRef = ref(null)
const addForm = reactive({
  ipPort: '',
  operator: '',
  database: '',
  tableName: '',
  relatedTables: [],
  description: '',
  userDescription: ''
})

const addFormRules = {
  ipPort: [{ required: true, message: '请选择IP:端口', trigger: 'change' }],
  operator: [{ required: true, message: '请选择运营商', trigger: 'change' }],
  database: [{ required: true, message: '请选择数据库', trigger: 'change' }],
  tableName: [{ required: true, message: '请输入表名', trigger: 'blur' }],
  description: [{ required: true, message: '请输入本表描述', trigger: 'blur' }]
}

const previewData = ref({
  canCreate: false,
  aiSuggestions: '',
  tableName: '',
  tableDescription: '',
  tableStructure: [],
  createSql: ''
})

const currentDetail = ref({})



const loadData = async () => {
  loading.value = true
  try {
    const params = {
      page: currentPage.value,
      size: pageSize.value,
      ...filterValues.value
    }
    const res = await databaseTableApi.getPage(params)
    if (res.code === 200) {
      tableData.value = res.data.records || res.data.list || []
      total.value = res.data.total || 0
    }
  } catch (error) {
    ElMessage.error('加载数据失败')
  } finally {
    loading.value = false
  }
}

const loadOptions = async () => {
  try {
    const ipRes = await databaseTableApi.getIpList()
    if (ipRes.code === 200) {
      ipList.value = ipRes.data || []
    }
    const tableRes = databaseTableApi.getTableList()
    tableList.value = tableRes.data || []
    
    const dbRes = databaseTableApi.getDatabaseList()
    databaseList.value = dbRes.data || []
    
    const opRes = databaseTableApi.getOperatorList()
    operatorList.value = opRes.data || []

    filterConfig.value[0].options = ipList.value.map(ip => ({ label: ip, value: ip }))
    filterConfig.value[2].options = tableList.value.map(t => ({ label: t, value: t }))
    filterConfig.value[3].options = databaseList.value.map(db => ({ label: db, value: db }))
  } catch (error) {
    console.error('加载选项失败', error)
  }
}

const handleSearch = (filters) => {
  Object.assign(filterValues.value, filters)
  currentPage.value = 1
  loadData()
}

const handleReset = () => {
  filterValues.value = {
    ipPort: '',
    description: '',
    tableName: '',
    database: ''
  }
  currentPage.value = 1
  loadData()
}

const handleSizeChange = () => {
  currentPage.value = 1
  loadData()
}

const handleCurrentChange = () => {
  loadData()
}

const handleAdd = () => {
  addDialogVisible.value = true
  showPreview.value = false
  Object.assign(addForm, {
    ipPort: '',
    operator: '',
    database: '',
    tableName: '',
    relatedTables: [],
    description: '',
    userDescription: ''
  })
  Object.assign(previewData.value, {
    canCreate: false,
    aiSuggestions: '',
    tableName: '',
    tableDescription: '',
    tableStructure: [],
    createSql: ''
  })
}

const handlePreview = async () => {
  if (!addForm.userDescription) {
    ElMessage.warning('请先输入用户描述')
    return
  }
  previewLoading.value = true
  try {
    const res = await databaseTableApi.generateTableStructure({
      tableName: addForm.tableName,
      tableDescription: addForm.description,
      relatedTables: addForm.relatedTables,
      userDescription: addForm.userDescription
    })
    if (res.code === 200) {
      previewData.value = res.data
      showPreview.value = true

      if (res.data.canCreate) {
        if (res.data.tableName) {
          addForm.tableName = res.data.tableName
        }
        if (res.data.tableDescription) {
          addForm.description = res.data.tableDescription
        }
        ElMessage.success('生成成功')
      } else {
        ElMessage.warning('信息不足，请查看AI建议')
      }
    }
  } catch (error) {
    ElMessage.error('生成失败')
  } finally {
    previewLoading.value = false
  }
}

const handleSubmit = async () => {
  if (!addFormRef.value) return

  await addFormRef.value.validate(async (valid) => {
    if (valid) {
      submitLoading.value = true
      try {
        if (showPreview.value) {
          addForm.tableStructure = previewData.value.tableStructure
          addForm.createSql = previewData.value.createSql
        }
        const res = await databaseTableApi.create(addForm)
        if (res.code === 200) {
          ElMessage.success(res.message || '创建成功')
          addDialogVisible.value = false
          loadData()
        }
      } catch (error) {
        ElMessage.error('创建失败')
      } finally {
        submitLoading.value = false
      }
    }
  })
}

const handleDetail = async (row) => {
  const res = await databaseTableApi.getById(row.id)
  if (res.code === 200) {
    currentDetail.value = res.data
    detailDrawerVisible.value = true
  }
}

const handleDelete = async (row) => {
  try {
    await ElMessageBox.confirm(
      `确定要删除表配置"${row.tableName}"吗？删除后将无法恢复。`,
      '删除确认',
      {
        confirmButtonText: '确定',
        cancelButtonText: '取消',
        type: 'warning'
      }
    )
    const res = await databaseTableApi.delete(row.id)
    if (res.code === 200) {
      ElMessage.success(res.message || '删除成功')
      loadData()
    }
  } catch {
    // 用户取消
  }
}

const handleCopy = (text) => {
  navigator.clipboard.writeText(text).then(() => {
    ElMessage.success('复制成功')
  }).catch(() => {
    ElMessage.error('复制失败')
  })
}

onMounted(async () => {
  await loadOptions()
  loadData()
})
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

.textarea-wrapper {
  position: relative;
  width: 100%;
}

.textarea-wrapper :deep(.el-textarea) {
  width: 100%;
}

.preview-btn-wrapper {
  position: absolute;
  right: 8px;
  bottom: 8px;
  z-index: 10;
}

.preview-btn {
  display: flex;
  align-items: center;
  gap: 4px;
}

.preview-section {
  background: #f5f7fa;
  padding: 16px;
  border-radius: 4px;
}

.preview-section :deep(.el-form-item) {
  margin-bottom: 12px;
}

.sql-block {
  position: relative;
  background: #1e1e1e;
  border-radius: 4px;
  padding: 16px;
  padding-top: 48px;
  min-height: 80px;
  width: 100%;
  box-sizing: border-box;
}

.sql-block pre {
  margin: 0;
  color: #d4d4d4;
  font-family: 'Courier New', monospace;
  font-size: 13px;
  line-height: 1.5;
  white-space: pre-wrap;
  word-break: break-all;
}

.sql-block .el-button {
  position: absolute;
  top: 8px;
  right: 8px;
  background: rgba(255, 255, 255, 0.1);
  border-color: rgba(255, 255, 255, 0.3);
  color: #ffffff;
  display: flex;
  align-items: center;
  gap: 4px;
}

.sql-block .el-button:hover {
  background: rgba(255, 255, 255, 0.2);
  border-color: rgba(255, 255, 255, 0.5);
  color: #ffffff;
}

.detail-content {
  padding: 8px 0;
  line-height: 1.8;
  color: #606266;
}

.ai-suggestions {
  margin-bottom: 16px;
}
</style>
