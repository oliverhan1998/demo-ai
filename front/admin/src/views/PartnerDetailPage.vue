<template>
  <div class="partner-detail-page">
    <div class="page-header">
      <h2>合作伙伴详情</h2>
      <el-button @click="handleBack">返回</el-button>
    </div>

    <div v-loading="loading" class="detail-content">
      <!-- Basic Info -->
      <el-card class="info-card" shadow="never">
        <template #header>
          <span class="card-title">基本信息</span>
        </template>
        <el-descriptions :column="2" border>
          <el-descriptions-item label="单位名称">{{ detail.unitName }}</el-descriptions-item>
          <el-descriptions-item label="统一社会信用代码">{{ detail.uniformCode }}</el-descriptions-item>
          <el-descriptions-item label="合作伙伴类型">{{ detail.partnerType }}</el-descriptions-item>
          <el-descriptions-item label="单位性质">{{ detail.unitNature }}</el-descriptions-item>
          <el-descriptions-item label="行业类型">{{ detail.industryType }}</el-descriptions-item>
          <el-descriptions-item label="联系人">{{ detail.contactName }}</el-descriptions-item>
          <el-descriptions-item label="联系电话">{{ detail.contactPhone }}</el-descriptions-item>
          <el-descriptions-item label="邮箱">{{ detail.email }}</el-descriptions-item>
          <el-descriptions-item label="官方网站" :span="2">
            <a
              v-if="detail.officialWebsiteLink"
              :href="detail.officialWebsiteLink"
              target="_blank"
              rel="noopener noreferrer"
            >
              {{ detail.officialWebsiteLink }}
            </a>
            <span v-else>-</span>
          </el-descriptions-item>
        </el-descriptions>
      </el-card>

      <!-- Synopsis -->
      <el-card class="info-card" shadow="never">
        <template #header>
          <span class="card-title">企业简介</span>
        </template>
        <div class="rich-content" v-html="detail.synopsis"></div>
      </el-card>

      <!-- File Attachments -->
      <el-card class="info-card" shadow="never">
        <template #header>
          <span class="card-title">附件材料</span>
        </template>
        <el-descriptions :column="1" border>
          <el-descriptions-item label="企业Logo">
            <div v-if="detail.logoUrl" class="file-preview">
              <el-image
                :src="detail.logoUrl"
                :preview-src-list="[detail.logoUrl]"
                style="width: 120px; height: 120px"
                fit="contain"
              />
            </div>
            <span v-else>未上传</span>
          </el-descriptions-item>
          <el-descriptions-item label="营业执照">
            <template v-if="detail.businessLicense && detail.businessLicense.length > 0">
              <div v-for="file in detail.businessLicense" :key="file.fileId" class="file-item">
                <el-image
                  v-if="isImageFile(file.fileName)"
                  :src="`/api/file/download/${file.fileId}`"
                  :preview-src-list="[`/api/file/download/${file.fileId}`]"
                  style="width: 120px; height: 120px"
                  fit="contain"
                />
                <a v-else :href="`/api/file/download/${file.fileId}`" target="_blank">
                  {{ file.fileName }}
                </a>
              </div>
            </template>
            <span v-else>未上传</span>
          </el-descriptions-item>
          <el-descriptions-item label="承诺书">
            <template v-if="detail.commitmentLetter && detail.commitmentLetter.length > 0">
              <div v-for="file in detail.commitmentLetter" :key="file.fileId" class="file-item">
                <el-image
                  v-if="isImageFile(file.fileName)"
                  :src="`/api/file/download/${file.fileId}`"
                  :preview-src-list="[`/api/file/download/${file.fileId}`]"
                  style="width: 120px; height: 120px"
                  fit="contain"
                />
                <a v-else :href="`/api/file/download/${file.fileId}`" target="_blank">
                  {{ file.fileName }}
                </a>
              </div>
            </template>
            <span v-else>未上传</span>
          </el-descriptions-item>
        </el-descriptions>
      </el-card>

      <!-- Audit Section -->
      <el-card class="info-card audit-card" shadow="never">
        <template #header>
          <span class="card-title">审核操作</span>
        </template>

        <div class="current-status">
          <span>当前审核状态：</span>
          <el-tag :type="auditStatusTagType">{{ auditStatusText }}</el-tag>
        </div>

        <el-form
          ref="auditFormRef"
          :model="auditForm"
          :rules="auditRules"
          label-width="100px"
          class="audit-form"
        >
          <el-form-item label="审核操作" prop="auditStatus">
            <el-radio-group v-model="auditForm.auditStatus">
              <el-radio :label="2">通过</el-radio>
              <el-radio :label="1">驳回</el-radio>
            </el-radio-group>
          </el-form-item>

          <el-form-item label="审核备注" prop="auditRemark">
            <el-input
              v-model="auditForm.auditRemark"
              type="textarea"
              :rows="3"
              placeholder="请输入审核备注"
            />
          </el-form-item>

          <el-form-item>
            <el-button type="primary" :loading="submitting" @click="handleAuditSubmit">
              提交审核
            </el-button>
          </el-form-item>
        </el-form>
      </el-card>
    </div>
  </div>
</template>

<script setup lang="ts">
import { ref, reactive, computed, onMounted } from 'vue'
import { useRoute, useRouter } from 'vue-router'
import { ElMessage } from 'element-plus'
import { getAdminPartnerDetail, auditPartner } from '@/api'

const route = useRoute()
const router = useRouter()

const loading = ref(false)
const submitting = ref(false)
const auditFormRef = ref()

const detail = ref<any>({})

const auditForm = reactive({
  auditStatus: null as number | null,
  auditRemark: ''
})

const auditRules = {
  auditStatus: [{ required: true, message: '请选择审核操作', trigger: 'change' }]
}

const auditStatusMap: Record<number, string> = {
  0: '待审核',
  1: '已驳回',
  2: '已通过'
}
const auditStatusTagMap: Record<number, string> = {
  0: 'warning',
  1: 'danger',
  2: 'success'
}

const auditStatusText = computed(() => {
  return auditStatusMap[detail.value.auditStatus] || '未知'
})
const auditStatusTagType = computed(() => {
  return auditStatusTagMap[detail.value.auditStatus] || 'info'
})

function isImageFile(fileName: string): boolean {
  if (!fileName) return false
  const ext = fileName.toLowerCase().split('.').pop()
  return ['jpg', 'jpeg', 'png', 'gif', 'bmp', 'webp', 'svg'].includes(ext || '')
}

// Load partner detail
async function loadDetail() {
  const id = route.params.id as string
  if (!id) return

  loading.value = true
  try {
    const res = await getAdminPartnerDetail(id)
    detail.value = res.data || {}
  } catch {
    ElMessage.error('加载合作伙伴详情失败')
  } finally {
    loading.value = false
  }
}

// Submit audit
async function handleAuditSubmit() {
  try {
    await auditFormRef.value.validate()
  } catch {
    return
  }

  submitting.value = true
  try {
    await auditPartner(route.params.id as string, {
      auditStatus: auditForm.auditStatus,
      auditRemark: auditForm.auditRemark
    })
    ElMessage.success('审核操作成功')
    await loadDetail()
    auditForm.auditStatus = null
    auditForm.auditRemark = ''
  } catch {
    ElMessage.error('审核操作失败，请重试')
  } finally {
    submitting.value = false
  }
}

function handleBack() {
  router.back()
}

onMounted(() => {
  loadDetail()
})
</script>

<style scoped lang="scss">
.partner-detail-page {
  padding: 20px;

  .page-header {
    display: flex;
    align-items: center;
    justify-content: space-between;
    margin-bottom: 24px;

    h2 {
      margin: 0;
      font-size: 20px;
      color: #303133;
    }
  }

  .detail-content {
    max-width: 1000px;
  }

  .info-card {
    margin-bottom: 20px;

    .card-title {
      font-size: 16px;
      font-weight: 600;
      color: #303133;
    }
  }

  .rich-content {
    line-height: 1.8;
    color: #606266;

    :deep(img) {
      max-width: 100%;
    }
  }

  .file-preview {
    display: inline-block;
  }

  .file-item {
    margin-bottom: 8px;

    a {
      color: #409eff;
      text-decoration: none;

      &:hover {
        text-decoration: underline;
      }
    }
  }

  .audit-card {
    .current-status {
      margin-bottom: 20px;
      font-size: 14px;
      color: #606266;

      .el-tag {
        margin-left: 8px;
      }
    }

    .audit-form {
      max-width: 600px;
    }
  }
}
</style>
