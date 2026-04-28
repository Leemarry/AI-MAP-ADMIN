<template>
  <div class="list-filter">
    <div class="filter-form">
      <div
        v-for="item in filterConfig"
        :key="item.key"
        class="filter-item"
      >
        <label class="filter-label">{{ item.label }}</label>
        <el-select
          v-if="item.type === 'select'"
          v-model="filterValues[item.key]"
          :placeholder="item.placeholder || '请选择'"
          clearable
          size="default"
        >
          <el-option
            v-for="opt in item.options"
            :key="opt.value"
            :label="opt.label"
            :value="opt.value"
          />
        </el-select>
        <el-input
          v-else
          v-model="filterValues[item.key]"
          :placeholder="item.placeholder || '请输入'"
          clearable
          size="default"
        />
      </div>
    </div>
    <div class="filter-actions">
      <el-button type="primary" @click="handleSearch">
        <i class="fa-solid fa-magnifying-glass" style="margin-right: 6px"></i>
        搜索
      </el-button>
      <el-button @click="handleReset">
        <i class="fa-solid fa-rotate-right" style="margin-right: 6px"></i>
        重置
      </el-button>
    </div>
  </div>
</template>

<script setup>
import { reactive, watch } from 'vue'

const props = defineProps({
  modelValue: { type: Object, required: true },
  filterConfig: { type: Array, default: () => [] }
})

const emit = defineEmits(['update:modelValue', 'search', 'reset'])

const filterValues = reactive({ ...props.modelValue })

watch(
  () => props.modelValue,
  (val) => { Object.assign(filterValues, val) },
  { deep: true }
)

watch(filterValues, (val) => { emit('update:modelValue', val) }, { deep: true })

const handleSearch = () => emit('search', { ...filterValues })
const handleReset = () => {
  Object.keys(filterValues).forEach((key) => { filterValues[key] = '' })
  emit('reset')
}
</script>

<style scoped lang="scss">
.list-filter {
  display: flex;
  gap: 16px;
  align-items: flex-end;
  flex-wrap: wrap;
  margin-bottom: 16px;
}

.filter-form {
  display: flex;
  gap: 12px;
  flex-wrap: wrap;
  flex: 1;
}

.filter-item {
  display: flex;
  flex-direction: column;
  gap: 6px;
  min-width: 180px;
}

.filter-label {
  font-size: 13px;
  font-weight: 500;
  color: var(--text-secondary);
}

.filter-actions {
  display: flex;
  gap: 8px;
  flex-shrink: 0;
}
</style>
