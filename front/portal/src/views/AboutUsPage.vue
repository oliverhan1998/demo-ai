<template>
  <div class="about-us-page">
    <AppBreadcrumb />
    <div class="page-container">
      <div class="about-card" v-loading="loading">
        <h1 class="about-title">关于我们</h1>
        <div
          v-if="content"
          class="about-content rich-content"
          v-html="content"
        ></div>
        <EmptyState v-else-if="!loading" message="暂无内容" />
      </div>
    </div>
  </div>
</template>

<script setup lang="ts">
import { ref, onMounted } from 'vue'
import { ElMessage } from 'element-plus'
import AppBreadcrumb from '@/components/global/AppBreadcrumb.vue'
import EmptyState from '@/components/common/EmptyState.vue'
import { getAboutContent } from '@/api'

const loading = ref(false)
const content = ref('')

async function loadContent() {
  loading.value = true
  try {
    const res = await getAboutContent()
    const data = res.data || {}
    content.value = data.content || ''
  } catch {
    ElMessage.error('加载内容失败')
  } finally {
    loading.value = false
  }
}

onMounted(() => {
  loadContent()
})
</script>

<style scoped lang="scss">
.about-us-page {
  background: #f5f7fa;
  min-height: calc(100vh - 160px);
}

.page-container {
  max-width: 1200px;
  margin: 0 auto;
  padding: 20px;
}

.about-card {
  background: #fff;
  padding: 30px;
  border-radius: 4px;
  min-height: 300px;
}

.about-title {
  font-size: 24px;
  font-weight: 700;
  color: #303133;
  text-align: center;
  margin: 0 0 30px;
}

/* Rich content styling */
.rich-content {
  font-size: 15px;
  color: #303133;
  line-height: 1.8;

  :deep(img) {
    max-width: 100%;
    height: auto;
    border-radius: 4px;
    margin: 10px 0;
  }

  :deep(p) {
    line-height: 1.8;
    margin-bottom: 12px;
  }

  :deep(h2) {
    font-size: 20px;
    margin-top: 20px;
    margin-bottom: 12px;
    color: #303133;
    font-weight: 600;
  }

  :deep(h3) {
    font-size: 18px;
    margin-top: 20px;
    margin-bottom: 10px;
    color: #303133;
    font-weight: 600;
  }

  :deep(h4) {
    font-size: 16px;
    margin-top: 16px;
    margin-bottom: 8px;
    color: #303133;
    font-weight: 600;
  }

  :deep(ul),
  :deep(ol) {
    padding-left: 24px;
    margin-bottom: 12px;
  }

  :deep(li) {
    line-height: 1.8;
    margin-bottom: 4px;
  }

  :deep(blockquote) {
    border-left: 4px solid #257cff;
    padding: 10px 16px;
    background: #f5f7fa;
    margin: 12px 0;
    color: #606266;
  }

  :deep(table) {
    border-collapse: collapse;
    width: 100%;
    margin: 12px 0;

    td,
    th {
      border: 1px solid #e4e7ed;
      padding: 8px 12px;
      text-align: left;
    }

    th {
      background: #f5f7fa;
      font-weight: 600;
    }
  }

  :deep(a) {
    color: #257cff;
    text-decoration: none;

    &:hover {
      text-decoration: underline;
    }
  }

  :deep(strong) {
    font-weight: 600;
  }

  :deep(hr) {
    border: none;
    border-top: 1px solid #e4e7ed;
    margin: 20px 0;
  }
}
</style>
