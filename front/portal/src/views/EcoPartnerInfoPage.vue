<template>
  <div class="partner-info-page">
    <AppBreadcrumb />
    <div class="page-container">
      <div v-loading="loading" class="partner-content">
        <template v-if="detail">
          <el-row :gutter="20">
            <!-- Left: Profile Card -->
            <el-col :span="8">
              <div class="profile-card">
                <div class="profile-logo-wrap">
                  <img
                    v-if="detail.logoUrl"
                    :src="detail.logoUrl"
                    alt="Logo"
                    class="profile-logo"
                  />
                  <div v-else class="profile-logo placeholder-logo">
                    <el-icon :size="36" color="#c0c4cc"><OfficeBuilding /></el-icon>
                  </div>
                </div>
                <h2 class="profile-name">{{ detail.unitName }}</h2>
                <div class="profile-rating">
                  <el-rate
                    :model-value="Number(detail.starRating) || 0"
                    disabled
                    show-score
                    score-template="{value} 分"
                  />
                </div>
                <div class="profile-info-list">
                  <div class="profile-info-row">
                    <span class="info-label">统一社会信用代码</span>
                    <span class="info-value">{{ detail.uniformCode || '-' }}</span>
                  </div>
                  <div class="profile-info-row">
                    <span class="info-label">合作类型</span>
                    <span class="info-value">{{ detail.partnerType || '-' }}</span>
                  </div>
                  <div class="profile-info-row">
                    <span class="info-label">单位性质</span>
                    <span class="info-value">{{ detail.unitNature || '-' }}</span>
                  </div>
                  <div class="profile-info-row">
                    <span class="info-label">行业类型</span>
                    <span class="info-value">{{ detail.industryType || '-' }}</span>
                  </div>
                </div>
              </div>
            </el-col>

            <!-- Right: Detail Area -->
            <el-col :span="16">
              <div class="detail-card">
                <div class="detail-section">
                  <h3 class="section-title">企业简介</h3>
                  <div class="rich-content" v-html="detail.synopsis || '<p>暂无简介</p>'"></div>
                </div>
                <div class="detail-section">
                  <h3 class="section-title">联系方式</h3>
                  <el-descriptions :column="2" border>
                    <el-descriptions-item label="联系人">
                      {{ detail.contactName || '-' }}
                    </el-descriptions-item>
                    <el-descriptions-item label="联系电话">
                      {{ detail.contactPhone || '-' }}
                    </el-descriptions-item>
                    <el-descriptions-item label="电子邮箱">
                      {{ detail.email || '-' }}
                    </el-descriptions-item>
                    <el-descriptions-item label="官方网站">
                      <a
                        v-if="detail.officialWebsiteLink"
                        :href="normalizeUrl(detail.officialWebsiteLink)"
                        target="_blank"
                        rel="noopener noreferrer"
                        class="website-link"
                      >
                        {{ detail.officialWebsiteLink }}
                      </a>
                      <span v-else>-</span>
                    </el-descriptions-item>
                  </el-descriptions>
                </div>
              </div>
            </el-col>
          </el-row>
        </template>
      </div>
    </div>
  </div>
</template>

<script setup lang="ts">
import { ref, onMounted } from 'vue'
import { useRoute } from 'vue-router'
import { ElMessage } from 'element-plus'
import { OfficeBuilding } from '@element-plus/icons-vue'
import { getPartnerDetail } from '@/api'
import AppBreadcrumb from '@/components/global/AppBreadcrumb.vue'

interface PartnerDetail {
  partnerId: string
  unitName: string
  uniformCode: string
  partnerType: string
  unitNature: string
  industryType: string
  contactName: string
  contactPhone: string
  email: string
  officialWebsiteLink: string
  synopsis: string
  starRating: string | number
  auditStatus: string
  logoUrl: string
  createTime: string
}

const route = useRoute()
const loading = ref(false)
const detail = ref<PartnerDetail | null>(null)

const normalizeUrl = (url: string): string => {
  if (!url) return ''
  if (url.startsWith('http://') || url.startsWith('https://')) return url
  return 'http://' + url
}

const fetchDetail = async () => {
  // Try to parse from route query param `row` (JSON string) first
  const rowStr = route.query.row as string | undefined
  if (rowStr) {
    try {
      const parsed = JSON.parse(rowStr) as PartnerDetail
      detail.value = parsed
      return
    } catch {
      // If parsing fails, fall through to API fetch
    }
  }

  // Otherwise fetch by partner ID
  const id = (route.query.partnerId as string) || (route.params.id as string)
  if (!id) {
    ElMessage.error('缺少企业信息参数')
    return
  }
  loading.value = true
  try {
    const res = await getPartnerDetail(id)
    detail.value = res.data
  } catch (e: any) {
    ElMessage.error(e.message || '获取企业信息失败')
  } finally {
    loading.value = false
  }
}

onMounted(() => {
  fetchDetail()
})
</script>

<style scoped lang="scss">
.partner-info-page {
  min-height: 100vh;
  background: #f5f7fa;
}

.page-container {
  max-width: var(--max-width, 1200px);
  margin: 0 auto;
  padding: 24px 20px 40px;
}

.partner-content {
  min-height: 300px;
}

/* ---------- Left: Profile Card ---------- */
.profile-card {
  background: #fff;
  border-radius: 8px;
  padding: 24px;
  text-align: center;
}

.profile-logo-wrap {
  display: flex;
  justify-content: center;
  margin-bottom: 0;
}

.profile-logo {
  width: 80px;
  height: 80px;
  border-radius: 50%;
  border: 2px solid #e4e7ed;
  object-fit: cover;
}

.placeholder-logo {
  display: flex;
  align-items: center;
  justify-content: center;
  background: #f5f7fa;
}

.profile-name {
  font-size: 20px;
  font-weight: bold;
  color: var(--color-text-primary, #303133);
  margin: 16px 0 8px;
  line-height: 1.4;
}

.profile-rating {
  display: flex;
  justify-content: center;
  margin-bottom: 20px;
}

.profile-info-list {
  text-align: left;
}

.profile-info-row {
  display: flex;
  justify-content: space-between;
  align-items: flex-start;
  padding: 8px 0;
  border-bottom: 1px dashed #f0f0f0;

  &:last-child {
    border-bottom: none;
  }
}

.info-label {
  font-size: 14px;
  color: var(--color-text-secondary, #909399);
  flex-shrink: 0;
  margin-right: 12px;
}

.info-value {
  font-size: 14px;
  color: var(--color-text-primary, #303133);
  text-align: right;
  word-break: break-all;
}

/* ---------- Right: Detail Card ---------- */
.detail-card {
  background: #fff;
  border-radius: 8px;
  padding: 24px;
}

.detail-section {
  margin-bottom: 32px;

  &:last-child {
    margin-bottom: 0;
  }
}

.section-title {
  font-size: 18px;
  font-weight: bold;
  color: var(--color-text-primary, #303133);
  padding-left: 12px;
  border-left: 4px solid var(--color-primary, #257CFF);
  margin: 0 0 16px;
  line-height: 1.4;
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

.website-link {
  color: var(--color-primary, #257CFF);
  text-decoration: none;

  &:hover {
    text-decoration: underline;
  }
}
</style>
