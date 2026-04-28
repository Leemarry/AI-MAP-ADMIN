<template>
  <div class="articles-view">
    <BreadcrumbNav />

    <div class="page-header">
      <h1 class="page-title"><i class="fa-solid fa-file-lines"></i>文章管理</h1>
      <p class="page-desc">管理和发布所有文章内容，支持搜索、筛选和分页浏览。</p>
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
          <span>共 {{ filteredArticles.length }} 篇文章</span>
        </div>
        <el-button type="primary" class="action-btn">
          <i class="fa-solid fa-plus"></i>
          发布文章
        </el-button>
      </div>

      <el-table :data="paginatedArticles" style="width: 100%">
        <el-table-column prop="id" label="ID" width="80" />
        <el-table-column prop="title" label="标题" />
        <el-table-column prop="author" label="作者" width="120" />
        <el-table-column prop="category" label="分类" width="120" />
        <el-table-column prop="status" label="状态" width="100">
          <template #default="{ row }">
            <el-tag :type="row.status === 'published' ? 'success' : 'warning'">
              {{ row.status === 'published' ? '已发布' : '草稿' }}
            </el-tag>
          </template>
        </el-table-column>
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
          :total="filteredArticles.length"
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

const articles = ref([
  { id: 1, title: 'Vue 3 入门指南', author: '张三', category: '技术', status: 'published' },
  { id: 2, title: 'Vite 构建工具详解', author: '李四', category: '技术', status: 'published' },
  { id: 3, title: '2024 前端趋势', author: '王五', category: '资讯', status: 'draft' },
  { id: 4, title: 'TypeScript 最佳实践', author: '赵六', category: '技术', status: 'published' },
  { id: 5, title: 'React 18 新特性', author: '钱七', category: '技术', status: 'published' },
  { id: 6, title: 'Node.js 性能优化', author: '孙八', category: '技术', status: 'draft' },
  { id: 7, title: 'CSS 现代布局方案', author: '周九', category: '技术', status: 'published' },
  { id: 8, title: 'JavaScript 设计模式', author: '吴十', category: '技术', status: 'published' },
  { id: 9, title: '前端工程化实践', author: '郑十一', category: '技术', status: 'published' },
  { id: 10, title: 'Webpack 5 配置详解', author: '王十二', category: '技术', status: 'published' },
  { id: 11, title: 'GraphQL 入门', author: '李十三', category: '技术', status: 'draft' },
  { id: 12, title: '微前端架构', author: '张十四', category: '技术', status: 'published' },
  { id: 13, title: 'PWA 应用开发', author: '刘十五', category: '技术', status: 'published' }
])

const filterValues = ref({
  title: '',
  author: '',
  category: '',
  status: ''
})

const filterConfig = ref([
  {
    key: 'title',
    label: '标题',
    type: 'input',
    placeholder: '请输入标题'
  },
  {
    key: 'author',
    label: '作者',
    type: 'input',
    placeholder: '请输入作者'
  },
  {
    key: 'category',
    label: '分类',
    type: 'select',
    options: [
      { label: '全部', value: '' },
      { label: '技术', value: '技术' },
      { label: '资讯', value: '资讯' },
      { label: '生活', value: '生活' }
    ]
  },
  {
    key: 'status',
    label: '状态',
    type: 'select',
    options: [
      { label: '全部', value: '' },
      { label: '已发布', value: 'published' },
      { label: '草稿', value: 'draft' }
    ]
  }
])

const currentPage = ref(1)
const pageSize = ref(10)

const filteredArticles = computed(() => {
  return articles.value.filter((article) => {
    const matchTitle = !filterValues.value.title || article.title.includes(filterValues.value.title)
    const matchAuthor = !filterValues.value.author || article.author.includes(filterValues.value.author)
    const matchCategory = !filterValues.value.category || article.category === filterValues.value.category
    const matchStatus = !filterValues.value.status || article.status === filterValues.value.status
    return matchTitle && matchAuthor && matchCategory && matchStatus
  })
})

const paginatedArticles = computed(() => {
  const start = (currentPage.value - 1) * pageSize.value
  const end = start + pageSize.value
  return filteredArticles.value.slice(start, end)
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
.articles-view {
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
