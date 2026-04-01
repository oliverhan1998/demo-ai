<template>
  <div class="app-breadcrumb" v-if="breadcrumbs.length">
    <div class="breadcrumb-inner">
      <el-breadcrumb separator="/">
        <el-breadcrumb-item :to="{ path: '/portal/index' }">首页</el-breadcrumb-item>
        <el-breadcrumb-item
          v-for="(item, index) in breadcrumbs.slice(1)"
          :key="index"
        >
          {{ item }}
        </el-breadcrumb-item>
      </el-breadcrumb>
    </div>
  </div>
</template>

<script setup lang="ts">
import { computed } from 'vue'
import { useRoute } from 'vue-router'

const route = useRoute()
const breadcrumbs = computed(() => {
  return (route.meta.breadcrumb as string[]) || []
})
</script>

<style scoped lang="scss">
.app-breadcrumb {
  background: #fff;
  border-bottom: 1px solid #e4e7ed;
}
.breadcrumb-inner {
  max-width: 1200px;
  margin: 0 auto;
  padding: 12px 20px;
}
</style>
