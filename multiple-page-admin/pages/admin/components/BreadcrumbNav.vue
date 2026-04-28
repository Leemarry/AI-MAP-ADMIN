<template>
  <div class="breadcrumb-nav">
    <el-breadcrumb separator="/">
      <el-breadcrumb-item :to="{ path: '/' }">
        <i class="fa-solid fa-house" style="margin-right: 4px"></i>
        首页
      </el-breadcrumb-item>
      <el-breadcrumb-item
        v-for="(item, index) in breadcrumbs"
        :key="index"
        :to="index < breadcrumbs.length - 1 ? { path: item.path } : undefined"
      >
        {{ item.meta?.title || item.name }}
      </el-breadcrumb-item>
    </el-breadcrumb>
  </div>
</template>

<script setup>
import { computed } from 'vue'
import { useRoute } from 'vue-router'

const route = useRoute()

const breadcrumbs = computed(() => {
  return route.matched.filter((item) => item.path !== '/')
})
</script>

<style scoped lang="scss">
.breadcrumb-nav {
  margin-bottom: 16px;
}

:deep(.el-breadcrumb) {
  font-size: 13px;

  .el-breadcrumb__item {
    .el-breadcrumb__inner {
      color: var(--text-secondary);
      transition: color 0.2s ease;

      &:hover {
        color: var(--color-primary);
      }

      &.is-link {
        color: var(--text-secondary);

        &:hover {
          color: var(--color-primary);
        }
      }
    }

    &:last-child .el-breadcrumb__inner {
      color: var(--text-primary);
      font-weight: 500;
    }
  }

  .el-breadcrumb__separator {
    color: var(--text-muted);
  }
}
</style>
