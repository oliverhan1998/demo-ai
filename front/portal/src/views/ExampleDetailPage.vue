<template>
  <div class="example-detail-page">
    <AppBreadcrumb />
    <div class="page-container">
      <div v-loading="loading" class="detail-card">
        <template v-if="detail">
          <h1 class="detail-title">{{ detail.title }}</h1>
          <div class="detail-meta">
            <span v-if="detail.publishDate">发布日期: {{ detail.publishDate }}</span>
            <span v-if="detail.industryTag" class="meta-sep">行业: {{ detail.industryTag }}</span>
            <span v-if="detail.enterpriseName" class="meta-sep">企业: {{ detail.enterpriseName }}</span>
          </div>
          <el-divider />
          <div class="rich-content" v-html="detail.content"></div>
          <div v-if="detail.outcomes" class="outcomes-section">
            <h3 class="section-title">应用成效</h3>
            <div class="rich-content" v-html="detail.outcomes"></div>
          </div>
          <div class="back-btn-wrap">
            <el-button @click="router.back()">返回列表</el-button>
          </div>
        </template>
      </div>
    </div>
  </div>
</template>

<script setup lang="ts">
import { ref, onMounted } from 'vue'
import { useRoute, useRouter } from 'vue-router'
import { ElMessage } from 'element-plus'
import { getCaseDetail } from '@/api'
import AppBreadcrumb from '@/components/global/AppBreadcrumb.vue'

interface CaseDetail {
  id: number
  title: string
  industryTag: string
  enterpriseName: string
  coverImage: string
  content: string
  outcomes: string
  publishDate: string
}

const route = useRoute()
const router = useRouter()
const loading = ref(false)
const detail = ref<CaseDetail | null>(null)

const fetchDetail = async () => {
  const id = route.params.id as string
  if (!id) {
    ElMessage.error('缺少案例ID参数')
    return
  }
  loading.value = true
  try {
    const res = await getCaseDetail(id)
    detail.value = res.data
  } catch (e: any) {
    ElMessage.error(e.message || '获取案例详情失败')
  } finally {
    loading.value = false
  }
}

onMounted(() => {
  fetchDetail()
})
</script>

<style scoped lang="scss">
.example-detail-page {
  min-height: 100vh;
  background: #f5f7fa;
}

.page-container {
  max-width: var(--max-width, 1200px);
  margin: 0 auto;
  padding: 24px 20px 40px;
}

.detail-card {
  background: #fff;
  border-radius: 4px;
  padding: 30px;
  min-height: 300px;
}

.detail-title {
  font-size: 24px;
  font-weight: bold;
  color: var(--color-text-primary, #303133);
  text-align: center;
  margin: 0 0 16px;
  line-height: 1.4;
}

.detail-meta {
  text-align: center;
  font-size: 14px;
  color: var(--color-text-secondary, #909399);
  margin-bottom: 4px;

  .meta-sep {
    margin-left: 24px;
  }
}

.rich-content {
  :deep(p) {
    line-height: 1.8;
    margin-bottom: 12px;
    color: var(--color-text-regular, #606266);
  }

  :deep(img) {
    max-width: 100%;
    border-radius: 4px;
  }

  :deep(h2),
  :deep(h3) {
    margin: 20px 0 10px;
    color: var(--color-text-primary, #303133);
  }
}

.outcomes-section {
  margin-top: 32px;

  .section-title {
    font-size: 18px;
    font-weight: bold;
    color: var(--color-text-primary, #303133);
    padding-left: 12px;
    border-left: 4px solid var(--color-primary, #257CFF);
    margin: 0 0 16px;
    line-height: 1.4;
  }
}

.back-btn-wrap {
  margin-top: 40px;
  text-align: center;
}
</style>
