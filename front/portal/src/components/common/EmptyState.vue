<template>
  <div class="empty-state">
    <el-empty :description="message" />
  </div>
</template>

<script setup lang="ts">
withDefaults(defineProps<{ message?: string }>(), { message: '暂无数据' })
</script>

<style scoped>
.empty-state {
  padding: 40px 0;
}
</style>
