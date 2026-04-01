<template>
  <div class="industry-info-detail-page">
    <AppBreadcrumb />
    <div class="page-container">
      <div v-loading="loading" class="detail-card">
        <template v-if="article">
          <div class="article-header">
            <h1 class="article-title">{{ article.title }}</h1>
            <div class="article-meta">
              <span v-if="article.publishDate">{{ article.publishDate }}</span>
              <span v-if="article.category" class="meta-category">{{ article.category }}</span>
            </div>
            <p v-if="article.summary" class="article-summary">{{ article.summary }}</p>
          </div>

          <div v-if="article.coverImage" class="cover-wrap">
            <img :src="article.coverImage" :alt="article.title" class="cover-image" />
          </div>

          <div class="article-body" v-html="article.content || '<p>暂无内容</p>'"></div>
        </template>
        <EmptyState v-else-if="!loading" message="资讯不存在或已下架" />
      </div>
    </div>
  </div>
</template>

<script setup lang="ts">
import { ref, onMounted } from 'vue'
import { useRoute } from 'vue-router'
import { ElMessage } from 'element-plus'
import { getIndustryInfoDetail } from '@/api'
import AppBreadcrumb from '@/components/global/AppBreadcrumb.vue'
import EmptyState from '@/components/common/EmptyState.vue'

interface NewsDetail {
  id: string | number
  title: string
  summary: string
  content: string
  category: string
  coverImage: string
  publishDate: string
  published: boolean
}

const route = useRoute()
const loading = ref(false)
const article = ref<NewsDetail | null>(null)

async function fetchDetail() {
  const id = route.params.id as string
  if (!id) {
    ElMessage.error('缺少资讯ID参数')
    return
  }
  loading.value = true
  try {
    const res = await getIndustryInfoDetail(id)
    article.value = res.data
  } catch (e: any) {
    ElMessage.error(e.message || '获取资讯详情失败')
    article.value = null
  } finally {
    loading.value = false
  }
}

onMounted(() => {
  fetchDetail()
})
</script>

<style scoped lang="scss">
.industry-info-detail-page {
  background: #f5f7fa;
  min-height: calc(100vh - 160px);
}

.page-container {
  max-width: 900px;
  margin: 0 auto;
  padding: 24px 20px 40px;
}

.detail-card {
  background: #fff;
  border-radius: 8px;
  padding: 32px 40px;
  min-height: 300px;
}

.article-header {
  margin-bottom: 24px;
  padding-bottom: 20px;
  border-bottom: 1px solid #f0f0f0;
}

.article-title {
  font-size: 26px;
  font-weight: bold;
  color: var(--color-text-primary, #303133);
  margin: 0 0 12px;
  line-height: 1.4;
}

.article-meta {
  display: flex;
  align-items: center;
  gap: 12px;
  font-size: 13px;
  color: var(--color-text-secondary, #909399);
  margin-bottom: 12px;
}

.meta-category {
  background: #f0f2f5;
  padding: 2px 10px;
  border-radius: 2px;
  color: var(--color-text-regular, #606266);
}

.article-summary {
  font-size: 15px;
  color: var(--color-text-regular, #606266);
  line-height: 1.7;
  margin: 0;
  padding: 12px 16px;
  background: #f9f9f9;
  border-left: 4px solid var(--color-primary, #257cff);
  border-radius: 0 4px 4px 0;
}

.cover-wrap {
  margin-bottom: 24px;
  text-align: center;
}

.cover-image {
  max-width: 100%;
  max-height: 400px;
  border-radius: 6px;
  object-fit: cover;
}

.article-body {
  font-size: 15px;
  line-height: 1.85;
  color: var(--color-text-regular, #606266);

  :deep(h2),
  :deep(h3),
  :deep(h4) {
    color: var(--color-text-primary, #303133);
    margin: 24px 0 12px;
  }

  :deep(p) {
    margin: 0 0 16px;
  }

  :deep(img) {
    max-width: 100%;
    height: auto;
    border-radius: 4px;
    display: block;
    margin: 12px auto;
  }

  :deep(ul),
  :deep(ol) {
    padding-left: 24px;
    margin-bottom: 16px;

    li {
      margin-bottom: 6px;
    }
  }

  :deep(blockquote) {
    border-left: 4px solid #e4e7ed;
    margin: 16px 0;
    padding: 8px 16px;
    color: #909399;
    background: #f9f9f9;
  }

  :deep(a) {
    color: var(--color-primary, #257cff);
    text-decoration: none;

    &:hover {
      text-decoration: underline;
    }
  }
}
</style>
