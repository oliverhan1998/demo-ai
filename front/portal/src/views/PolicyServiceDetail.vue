<template>
  <div class="policy-detail-page">
    <AppBreadcrumb />
    <div class="page-container">
      <div v-loading="loading" class="detail-card">
        <template v-if="detail">
          <h1 class="detail-title">{{ detail.title }}</h1>
          <div class="detail-meta">
            <span v-if="detail.docNo">文号: {{ detail.docNo }}</span>
            <span v-if="detail.issuedBy" class="meta-sep">发布机构: {{ detail.issuedBy }}</span>
            <span v-if="detail.publishDate" class="meta-sep">发布日期: {{ detail.publishDate }}</span>
          </div>
          <el-divider />
          <div class="rich-content" v-html="detail.content"></div>
          <div v-if="detail.attachments && detail.attachments.length" class="attachments-section">
            <h3 class="attachments-title">附件下载</h3>
            <ul class="attachment-list">
              <li
                v-for="att in detail.attachments"
                :key="att.fileId"
                class="attachment-item"
              >
                <a
                  :href="`/api/file/download/${att.fileId}`"
                  target="_blank"
                  class="attachment-link"
                >
                  <el-icon class="attachment-icon"><Document /></el-icon>
                  <span class="attachment-name">{{ att.fileName }}</span>
                  <span v-if="att.fileSize" class="attachment-size">{{ formatFileSize(att.fileSize) }}</span>
                </a>
              </li>
            </ul>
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
import { Document } from '@element-plus/icons-vue'
import { getPolicyDetail } from '@/api'
import AppBreadcrumb from '@/components/global/AppBreadcrumb.vue'

interface Attachment {
  fileId: string
  fileName: string
  fileSize: number | string
}

interface PolicyDetail {
  id: number
  title: string
  docNo: string
  issuedBy: string
  publishDate: string
  content: string
  attachments: Attachment[]
}

const route = useRoute()
const router = useRouter()
const loading = ref(false)
const detail = ref<PolicyDetail | null>(null)

const formatFileSize = (size: number | string): string => {
  const bytes = typeof size === 'string' ? parseInt(size, 10) : size
  if (!bytes || isNaN(bytes)) return ''
  if (bytes < 1024) return bytes + ' B'
  if (bytes < 1024 * 1024) return (bytes / 1024).toFixed(1) + ' KB'
  if (bytes < 1024 * 1024 * 1024) return (bytes / (1024 * 1024)).toFixed(1) + ' MB'
  return (bytes / (1024 * 1024 * 1024)).toFixed(2) + ' GB'
}

const fetchDetail = async () => {
  const id = route.params.id as string
  if (!id) {
    ElMessage.error('缺少政策ID参数')
    return
  }
  loading.value = true
  try {
    const res = await getPolicyDetail(id)
    detail.value = res.data
  } catch (e: any) {
    ElMessage.error(e.message || '获取政策详情失败')
  } finally {
    loading.value = false
  }
}

onMounted(() => {
  fetchDetail()
})
</script>

<style scoped lang="scss">
.policy-detail-page {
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

.attachments-section {
  margin-top: 32px;

  .attachments-title {
    font-size: 16px;
    font-weight: bold;
    color: var(--color-text-primary, #303133);
    padding-bottom: 12px;
    border-bottom: 2px solid var(--color-primary, #257CFF);
    margin: 0 0 8px;
  }
}

.attachment-list {
  list-style: none;
  margin: 0;
  padding: 0;
}

.attachment-item {
  padding: 10px 0;
  border-bottom: 1px dashed #e4e7ed;

  &:last-child {
    border-bottom: none;
  }
}

.attachment-link {
  display: flex;
  align-items: center;
  gap: 8px;
  text-decoration: none;
  color: var(--color-text-regular, #606266);
  transition: color 0.2s;

  &:hover {
    color: var(--color-primary, #257CFF);
  }
}

.attachment-icon {
  font-size: 18px;
  flex-shrink: 0;
}

.attachment-name {
  flex: 1;
  font-size: 14px;
}

.attachment-size {
  font-size: 12px;
  color: var(--color-text-secondary, #909399);
  flex-shrink: 0;
}

.back-btn-wrap {
  margin-top: 40px;
  text-align: center;
}
</style>
