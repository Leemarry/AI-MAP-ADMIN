<template>
  <div class="articles-view">
    <div class="page-header">
      <h1>文章管理</h1>
      <el-button type="primary">发布文章</el-button>
    </div>
    <el-card>
      <el-table :data="articles" style="width: 100%">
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
            <el-button size="small">编辑</el-button>
            <el-button size="small" type="danger">删除</el-button>
          </template>
        </el-table-column>
      </el-table>
    </el-card>
  </div>
</template>

<script setup>
import { ref } from 'vue'

const articles = ref([
  { id: 1, title: 'Vue 3 入门指南', author: '张三', category: '技术', status: 'published' },
  { id: 2, title: 'Vite 构建工具详解', author: '李四', category: '技术', status: 'published' },
  { id: 3, title: '2024 前端趋势', author: '王五', category: '资讯', status: 'draft' },
  { id: 4, title: 'TypeScript 最佳实践', author: '赵六', category: '技术', status: 'published' }
])
</script>

<style scoped>
.page-header {
  display: flex;
  justify-content: space-between;
  align-items: center;
  margin-bottom: 20px;
}

.page-header h1 {
  font-size: 24px;
  font-weight: 600;
  color: #1d1d1f;
}
</style>
