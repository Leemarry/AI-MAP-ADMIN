<template>
  <div class="expert-mode-selector" ref="wrapperRef">
    <button
      class="expert-btn"
      :class="{ active: selectedValue !== null }"
      :disabled="selectedValue !== null"
      @click="selectedValue === null && toggleDropdown()"
    >
      <i :class="selectedOption?.icon || defaultIcon"></i>
      <span>{{ selectedOption?.label || label }}</span>
      <span v-if="selectedValue !== null" class="expert-clear-btn" @click.stop="clearSelected" title="移除">
        <i class="fa-solid fa-xmark"></i>
      </span>
    </button>

    <Teleport to="body">
      <div class="expert-dropdown-teleport" v-show="dropdownVisible" :style="dropdownStyle">
        <div
          v-for="opt in options"
          :key="opt.value"
          class="expert-dropdown-item"
          @click="selectOption(opt.value)"
        >
          <i :class="opt.icon"></i>
          <span>{{ opt.label }}</span>
        </div>
      </div>
    </Teleport>
  </div>
</template>

<script setup>
import { ref, computed, onMounted, onUnmounted } from 'vue'

const props = defineProps({
  label: {
    type: String,
    default: '专家模式'
  },
  defaultIcon: {
    type: String,
    default: 'fa-solid fa-user-tie'
  },
  modelValue: {
    type: String,
    default: null
  },
  options: {
    type: Array,
    default: () => []
  }
})

const emit = defineEmits(['update:modelValue'])

const wrapperRef = ref(null)
const dropdownVisible = ref(false)

const selectedValue = computed({
  get: () => props.modelValue,
  set: (val) => emit('update:modelValue', val)
})

const selectedOption = computed(() => {
  return props.options.find(opt => opt.value === selectedValue.value) || null
})

const dropdownStyle = ref({})

const updateDropdownPosition = () => {
  if (!dropdownVisible.value || !wrapperRef.value) return
  const rect = wrapperRef.value.getBoundingClientRect()
  dropdownStyle.value = {
    position: 'fixed',
    left: rect.left + 'px',
    bottom: (window.innerHeight - rect.top + 6) + 'px',
    zIndex: 9999
  }
}

const toggleDropdown = () => {
  dropdownVisible.value = !dropdownVisible.value
  if (dropdownVisible.value) {
    setTimeout(updateDropdownPosition, 0)
  }
}

const selectOption = (value) => {
  selectedValue.value = value
  dropdownVisible.value = false
}

const clearSelected = () => {
  selectedValue.value = null
  dropdownVisible.value = false
}

const handleClickOutside = (e) => {
  if (dropdownVisible.value && wrapperRef.value && !wrapperRef.value.contains(e.target)) {
    dropdownVisible.value = false
  }
}

onMounted(() => {
  document.addEventListener('click', handleClickOutside)
  window.addEventListener('resize', updateDropdownPosition)
  window.addEventListener('scroll', updateDropdownPosition, true)
})

onUnmounted(() => {
  document.removeEventListener('click', handleClickOutside)
  window.removeEventListener('resize', updateDropdownPosition)
  window.removeEventListener('scroll', updateDropdownPosition, true)
})
</script>

<style scoped>
.expert-mode-selector {
  position: relative;
  flex-shrink: 0;
}

.expert-btn {
  position: relative;
  width: auto;
  padding: 0 10px;
  border-radius: 16px;
  font-size: 12px;
  gap: 4px;
  white-space: nowrap;
  box-shadow: 0 2px 6px rgba(0, 0, 0, 0.06);
  display: flex;
  align-items: center;
  justify-content: center;
  background: none;
  border: none;
  cursor: pointer;
  height: 32px;
  color: #86868b;
  transition: all 0.2s ease;
}

.expert-btn:hover {
  color: #1d1d1f;
  background: rgba(0, 0, 0, 0.04);
  box-shadow: 0 3px 10px rgba(0, 0, 0, 0.1);
}

.expert-btn.active {
  color: #fff;
  background-color: #0066cc;
  box-shadow: 0 2px 8px rgba(0, 102, 204, 0.3);
}

.expert-btn.active:hover {
  background-color: #0077ed;
  box-shadow: 0 4px 16px rgba(0, 102, 204, 0.4);
  cursor: default;
}

.expert-btn:disabled {
  cursor: default;
  opacity: 1;
}

.expert-btn i,
.expert-btn span {
  font-size: 12px;
  font-weight: 500;
}

.expert-clear-btn {
  position: absolute;
  top: -4px;
  right: -4px;
  width: 14px;
  height: 14px;
  background: #ff4757;
  border-radius: 50%;
  display: flex;
  align-items: center;
  justify-content: center;
  cursor: pointer;
  z-index: 2;
  transition: all 0.15s ease;
  box-shadow: 0 1px 4px rgba(255, 71, 87, 0.4);
}

.expert-clear-btn:hover {
  background: #ff6b81;
  transform: scale(1.15);
}

.expert-clear-btn i {
  font-size: 8px;
  color: #fff;
  line-height: 1;
}

.expert-dropdown-teleport {
  background: #ffffff;
  border-radius: 10px;
  box-shadow: 0 4px 16px rgba(0, 0, 0, 0.15);
  border: 1px solid rgba(0, 0, 0, 0.06);
  padding: 4px;
  min-width: 140px;
}

.expert-dropdown-item {
  display: flex;
  align-items: center;
  gap: 8px;
  padding: 8px 12px;
  border-radius: 8px;
  cursor: pointer;
  transition: all 0.15s ease;
  font-size: 13px;
  color: #333;
  white-space: nowrap;
}

.expert-dropdown-item:hover {
  background: #eff6ff;
  color: #0066cc;
}

.expert-dropdown-item i {
  font-size: 14px;
  width: 16px;
  text-align: center;
}
</style>
