<template>
  <div class="pagination-bar">
    <el-pagination
      v-model:current-page="currentPage"
      v-model:page-size="pageSizeVal"
      :total="total"
      :page-sizes="[10, 20, 50]"
      layout="total, sizes, prev, pager, next, jumper"
      @current-change="handlePageChange"
      @size-change="handleSizeChange"
    />
  </div>
</template>

<script setup lang="ts">
import { ref, watch } from 'vue'

const props = defineProps<{
  total: number
  page?: number
  pageSize?: number
}>()
const emit = defineEmits<{
  (e: 'page-change', page: number): void
  (e: 'size-change', size: number): void
}>()

const currentPage = ref(props.page || 1)
const pageSizeVal = ref(props.pageSize || 10)

watch(() => props.page, (v) => { if (v) currentPage.value = v })

function handlePageChange(page: number) {
  emit('page-change', page)
}
function handleSizeChange(size: number) {
  pageSizeVal.value = size
  emit('size-change', size)
}
</script>

<style scoped>
.pagination-bar {
  margin-top: 20px;
  display: flex;
  justify-content: center;
}
</style>
