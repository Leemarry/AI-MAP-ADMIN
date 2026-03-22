<template>
  <div class="categories-view">
    <div class="page-header">
      <h1>分类管理</h1>
      <el-button type="primary">添加分类</el-button>
    </div>
    <el-card>
      <el-table :data="categories" style="width: 100%">
        <el-table-column prop="id" label="ID" width="80" />
        <el-table-column prop="name" label="分类名称" />
        <el-table-column prop="count" label="文章数" width="100" />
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

const categories = ref([
  { id: 1, name: '技术', count: 45 },
  { id: 2, name: '资讯', count: 23 },
  { id: 3, name: '教程', count: 18 },
  { id: 4, name: '观点', count: 12 }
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
