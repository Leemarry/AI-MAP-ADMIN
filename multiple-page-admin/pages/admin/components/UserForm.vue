<template>
  <el-dialog v-model="dialogVisible" :title="isEdit ? '编辑用户' : '新增用户'" width="600px" :close-on-click-modal="false"
    @close="handleClose">
    <el-form ref="formRef" :model="formData" :rules="formRules" label-width="100px">
      <el-form-item label="头像" prop="avatar">
        <AvatarUpload v-model="formData.avatar" :avatar-url="formData.avatarUrl" />
      </el-form-item>
      <el-form-item label="用户名" prop="username">
        <el-input v-model="formData.username" placeholder="请输入用户名" :disabled="isEdit" />
      </el-form-item>
      <el-form-item label="密码" prop="password" v-if="!isEdit">
        <el-input v-model="formData.password" type="password" placeholder="请输入密码" show-password />
      </el-form-item>
      <el-form-item label="昵称" prop="nickname">
        <el-input v-model="formData.nickname" placeholder="请输入昵称" />
      </el-form-item>
      <el-form-item label="邮箱" prop="email">
        <el-input v-model="formData.email" placeholder="请输入邮箱" />
      </el-form-item>
      <el-form-item label="手机号" prop="phone">
        <el-input v-model="formData.phone" placeholder="请输入手机号" />
      </el-form-item>
      <el-form-item label="性别" prop="gender">
        <el-select v-model="formData.gender" placeholder="请选择性别" style="width: 100%">
          <el-option label="未知" :value="0" />
          <el-option label="男" :value="1" />
          <el-option label="女" :value="2" />
        </el-select>
      </el-form-item>
      <el-form-item label="用户类型" prop="userType">
        <el-select v-model="formData.userType" placeholder="请选择用户类型" style="width: 100%">
          <el-option label="管理员" :value="1" />
          <el-option label="普通用户" :value="2" />
        </el-select>
      </el-form-item>
      <el-form-item label="状态" prop="status">
        <el-select v-model="formData.status" placeholder="请选择状态" style="width: 100%">
          <el-option label="禁用" :value="0" />
          <el-option label="正常" :value="1" />
        </el-select>
      </el-form-item>
      <el-form-item label="所属公司" prop="companyId">
        <el-select v-model="formData.companyId" placeholder="请选择所属公司" clearable style="width: 100%" @change="handleCompanyChange">
          <el-option v-for="c in companyList" :key="c.companyId" :label="c.companyName" :value="c.companyId" />
        </el-select>
      </el-form-item>
      <el-form-item label="角色" prop="roleIds">
        <el-select v-model="formData.roleIds" multiple placeholder="请选择角色" style="width: 100%">
          <el-option v-for="r in roleList" :key="r.id" :label="r.roleName" :value="r.id" />
        </el-select>
      </el-form-item>
    </el-form>
    <template #footer>
      <el-button @click="handleClose">取消</el-button>
      <el-button type="primary" :loading="loading" @click="handleSubmit">保存</el-button>
    </template>
  </el-dialog>
</template>

<script setup>
import { ref, reactive, computed, watch } from 'vue'
import { ElMessage } from 'element-plus'
import AvatarUpload from './AvatarUpload.vue'
import { userApi } from '../api/user'
import { companyApi } from '../api/company'
import { roleApi } from '../api/role'

const props = defineProps({
  visible: {
    type: Boolean,
    default: false
  },
  userId: {
    type: [String, Number],
    default: null
  }
})

const emit = defineEmits(['update:visible', 'success'])

const dialogVisible = computed({
  get: () => props.visible,
  set: (val) => emit('update:visible', val)
})

const isEdit = computed(() => !!props.userId)
const formRef = ref(null)
const loading = ref(false)
const companyList = ref([])
const roleList = ref([])

const defaultFormData = () => ({
  username: '',
  password: '',
  nickname: '',
  email: '',
  phone: '',
  gender: 0,
  userType: 2,
  status: 1,
  avatar: '',
  avatarUrl: '',
  companyId: null,
  roleIds: []
})

const formData = reactive(defaultFormData())

const formRules = {
  username: [
    { required: true, message: '请输入用户名', trigger: 'blur' },
    { min: 3, max: 20, message: '长度在 3 到 20 个字符', trigger: 'blur' }
  ],
  password: [
    { required: true, message: '请输入密码', trigger: 'blur' },
    { min: 6, max: 20, message: '长度在 6 到 20 个字符', trigger: 'blur' }
  ],
  nickname: [
    { required: true, message: '请输入昵称', trigger: 'blur' },
    { min: 2, max: 20, message: '长度在 2 到 20 个字符', trigger: 'blur' }
  ],
  email: [
    { type: 'email', message: '请输入正确的邮箱地址', trigger: 'blur' }
  ],
  phone: [
    { pattern: /^1[3-9]\d{9}$/, message: '请输入正确的手机号', trigger: 'blur' }
  ]
}

watch(dialogVisible, async (visible) => {
  if (visible) {
    Object.assign(formData, defaultFormData())
    loadCompanyList()
    loadRoleList(null)
    formRef.value?.clearValidate()
    if (props.userId) {
      await loadUserDetail(props.userId)
    }
  }
})

const loadUserDetail = async (id) => {
  try {
    const res = await userApi.getById(id)
    Object.assign(formData, res.data)
    loadRoleList(res.data.companyId)
  } catch (e) {
    ElMessage.error('获取用户详情失败')
  }
}

const loadCompanyList = async () => {
  try {
    const res = await companyApi.listAll()
    companyList.value = res.data || []
  } catch (e) {
    console.error('获取公司列表失败', e)
  }
}

const loadRoleList = async (companyId) => {
  try {
    const res = await roleApi.getList({ companyId })
    roleList.value = res.data || []
  } catch (e) {
    console.error('获取角色列表失败', e)
  }
}

const handleCompanyChange = (companyId) => {
  formData.roleIds = []
  loadRoleList(companyId)
}

const handleClose = () => {
  dialogVisible.value = false
}

const handleSubmit = async () => {
  if (!formRef.value) return
  await formRef.value.validate(async (valid) => {
    if (valid) {
      loading.value = true
      try {
        const submitData = { ...formData }
        delete submitData.avatarUrl
        if (isEdit.value) {
          const res = await userApi.update(props.userId, submitData)
          if (res.code === 200 || res.success) {
            ElMessage.success('更新成功')
            emit('success')
            handleClose()
          } else {
            ElMessage.error(res.message || '更新失败')
          }
        } else {
          const res = await userApi.create(submitData)
          if (res.code === 200 || res.success) {
            ElMessage.success('创建成功')
            emit('success')
            handleClose()
          } else {
            ElMessage.error(res.message || '创建失败')
          }
        }
      } catch (e) {
        console.error('操作失败:', e)
        ElMessage.error(e.response?.data?.message || e.message || '操作失败')
      } finally {
        loading.value = false
      }
    }
  })
}
</script>
