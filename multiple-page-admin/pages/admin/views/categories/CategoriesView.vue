<template>
  <div class="categories-view">
    <BreadcrumbNav />

    <div class="page-header">
      <h1 class="page-title"><i class="fa-solid fa-folder-tree"></i>分类管理</h1>
      <p class="page-desc">管理系统文章分类，支持添加、编辑和删除分类。</p>
    </div>

    <ListFilter
      v-model="filterValues"
      :filter-config="filterConfig"
      @search="handleSearch"
      @reset="handleReset"
    />

    <div class="page-card">
      <div class="card-toolbar">
        <div class="toolbar-info">
          <i class="fa-solid fa-layer-group"></i>
          <span>共 {{ filteredCategories.length }} 个分类</span>
        </div>
        <el-button type="primary" class="action-btn">
          <i class="fa-solid fa-plus"></i>
          添加分类
        </el-button>
      </div>

      <el-table :data="paginatedCategories" style="width: 100%">
        <el-table-column prop="id" label="ID" width="80" />
        <el-table-column prop="name" label="分类名称" />
        <el-table-column prop="count" label="文章数" width="100" />
        <el-table-column label="操作" width="200">
          <template #default="{ row }">
            <el-button size="small" text>
              <i class="fa-solid fa-pen"></i>
              编辑
            </el-button>
            <el-button size="small" text type="danger">
              <i class="fa-solid fa-trash-can"></i>
              删除
            </el-button>
          </template>
        </el-table-column>
      </el-table>

      <div class="pagination-wrapper">
        <el-pagination
          v-model:current-page="currentPage"
          v-model:page-size="pageSize"
          :page-sizes="[10, 20, 50, 100]"
          :total="filteredCategories.length"
          layout="total, sizes, prev, pager, next, jumper"
          @size-change="handleSizeChange"
          @current-change="handleCurrentChange"
        />
      </div>
    </div>
  </div>
</template>

<script setup>
import { ref, computed } from 'vue'
import ListFilter from '@admin/components/ListFilter.vue'
import BreadcrumbNav from '@admin/components/BreadcrumbNav.vue'

const categories = ref([
  { id: 1, name: '技术', count: 45 },
  { id: 2, name: '资讯', count: 23 },
  { id: 3, name: '教程', count: 18 },
  { id: 4, name: '观点', count: 12 },
  { id: 5, name: '工具', count: 8 },
  { id: 6, name: '设计', count: 15 },
  { id: 7, name: '产品', count: 10 },
  { id: 8, name: '运营', count: 6 },
  { id: 9, name: '职场', count: 9 },
  { id: 10, name: '生活', count: 11 },
  { id: 11, name: 'AI', count: 20 },
  { id: 12, name: '云原生', count: 7 }
])

const filterValues = ref({
  name: ''
})

const filterConfig = ref([
  {
    key: 'name',
    label: '分类名称',
    type: 'input',
    placeholder: '请输入分类名称'
  }
])

const currentPage = ref(1)
const pageSize = ref(10)

const filteredCategories = computed(() => {
  return categories.value.filter((category) => {
    const matchName = !filterValues.value.name || category.name.includes(filterValues.value.name)
    return matchName
  })
})

const paginatedCategories = computed(() => {
  const start = (currentPage.value - 1) * pageSize.value
  const end = start + pageSize.value
  return filteredCategories.value.slice(start, end)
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

<style scoped lang="scss">
.categories-view {
  animation: fadeIn 0.3s ease;
}

@keyframes fadeIn {
  from { opacity: 0; transform: translateY(8px); }
  to { opacity: 1; transform: translateY(0); }
}

.page-header {
  margin-bottom: 24px;
}

.page-title {
  font-size: 24px;
  font-weight: 600;
  color: var(--text-primary);
  margin: 0 0 8px 0;
  letter-spacing: -0.01em;
  display: flex;
  align-items: center;
  gap: 10px;

  i {
    color: var(--color-primary);
    font-size: 20px;
  }
}

.page-desc {
  font-size: 14px;
  color: var(--text-secondary);
  margin: 0;
}

.page-card {
  background: var(--bg-card);
  border: 1px solid var(--border-card);
  border-radius: $radius-lg;
  padding: 24px;
  box-shadow: var(--shadow-sm);
  transition: box-shadow 0.2s ease;

  &:hover {
    box-shadow: var(--shadow-md);
  }
}

.card-toolbar {
  display: flex;
  justify-content: space-between;
  align-items: center;
  margin-bottom: 20px;
  padding-bottom: 16px;
  border-bottom: 1px solid var(--border-card);
}

.toolbar-info {
  display: flex;
  align-items: center;
  gap: 8px;
  font-size: 14px;
  color: var(--text-secondary);

  i {
    color: var(--color-primary);
  }
}

.action-btn {
  display: flex;
  align-items: center;
  gap: 6px;
}

.pagination-wrapper {
  display: flex;
  justify-content: flex-end;
  margin-top: 16px;
  padding-top: 16px;
  border-top: 1px solid var(--border-card);
}
</style>
