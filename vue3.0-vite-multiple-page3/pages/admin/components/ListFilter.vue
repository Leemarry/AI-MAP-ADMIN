<template>
  <el-card class="list-filter">
    <el-form :model="filterForm" inline class="filter-form">
      <el-form-item
        v-for="item in filterConfig"
        :key="item.key"
        :label="item.label"
      >
        <el-input
          v-if="item.type === 'input'"
          v-model="filterForm[item.key]"
          :placeholder="item.placeholder || `请输入${item.label}`"
          clearable
          style="width: 200px"
        />
        <el-select
          v-else-if="item.type === 'select'"
          v-model="filterForm[item.key]"
          :placeholder="item.placeholder || `请选择${item.label}`"
          clearable
          style="width: 200px"
        >
          <el-option
            v-for="option in item.options"
            :key="option.value"
            :label="option.label"
            :value="option.value"
          />
        </el-select>
      </el-form-item>
      <el-form-item>
        <el-button type="primary" @click="handleSearch">
          <el-icon><Search /></el-icon>
          查询
        </el-button>
        <el-button @click="handleReset">
          <el-icon><Refresh /></el-icon>
          重置
        </el-button>
      </el-form-item>
    </el-form>
  </el-card>
</template>

<script setup>
import { ref, watch } from 'vue'
import { Search, Refresh } from '@element-plus/icons-vue'

const props = defineProps({
  filterConfig: {
    type: Array,
    required: true,
    default: () => []
  },
  modelValue: {
    type: Object,
    default: () => ({})
  }
})

const emit = defineEmits(['update:modelValue', 'search', 'reset'])

const filterForm = ref({ ...props.modelValue })

watch(
  () => props.modelValue,
  (newVal) => {
    filterForm.value = { ...newVal }
  },
  { deep: true }
)

const handleSearch = () => {
  emit('update:modelValue', { ...filterForm.value })
  emit('search', { ...filterForm.value })
}

const handleReset = () => {
  const resetForm = {}
  props.filterConfig.forEach((item) => {
    resetForm[item.key] = ''
  })
  filterForm.value = { ...resetForm }
  emit('update:modelValue', { ...resetForm })
  emit('reset', { ...resetForm })
}
</script>

<style scoped>
.list-filter {
  margin-bottom: 16px;
}

.filter-form {
  display: flex;
  flex-wrap: wrap;
  align-items: center;
  gap: 8px 16px;
}

:deep(.el-form-item) {
  margin-bottom: 0;
}
</style>
