<template>
  <div class="service-window-page">
    <AppBreadcrumb />
    <div class="page-container">
      <el-row :gutter="20">
        <!-- Sidebar -->
        <el-col :span="6">
          <div class="sidebar-card">
            <div class="sidebar-title">服务分类</div>
            <div class="category-list" v-loading="categoryLoading">
              <div
                class="category-item"
                :class="{ active: activeCategoryId === null }"
                @click="selectCategory(null)"
              >
                全部服务
              </div>
              <div
                v-for="cat in categories"
                :key="cat.id"
                class="category-item"
                :class="{ active: activeCategoryId === cat.id }"
                @click="selectCategory(cat.id)"
              >
                {{ cat.label }}
              </div>
            </div>
          </div>
        </el-col>

        <!-- Main content -->
        <el-col :span="18">
          <div class="main-content">
            <!-- Catalog view -->
            <template v-if="!selectedItem">
              <div class="catalog-grid" v-loading="listLoading">
                <el-row :gutter="16" v-if="list.length > 0">
                  <el-col
                    v-for="item in list"
                    :key="item.id"
                    :span="12"
                  >
                    <div class="service-card" @click="viewDetail(item.id)">
                      <div class="card-icon">
                        <el-icon :size="22"><Tickets /></el-icon>
                      </div>
                      <div class="card-info">
                        <h3 class="card-title">{{ item.title }}</h3>
                        <p class="card-desc">点击查看办事流程与所需材料</p>
                      </div>
                    </div>
                  </el-col>
                </el-row>
                <EmptyState v-else-if="!listLoading" message="暂无服务事项" />
              </div>
            </template>

            <!-- Detail view -->
            <template v-else>
              <div class="detail-view" v-loading="detailLoading">
                <el-button class="back-btn" @click="backToList">
                  <el-icon><ArrowLeft /></el-icon>
                  返回列表
                </el-button>

                <h2 class="detail-title">{{ selectedItem.title }}</h2>

                <!-- Process steps -->
                <div
                  v-if="selectedItem.processSteps && selectedItem.processSteps.length > 0"
                  class="detail-section"
                >
                  <h3 class="section-title">办事流程</h3>
                  <div class="process-steps">
                    <div
                      v-for="step in selectedItem.processSteps"
                      :key="step.stepNo"
                      class="step-item"
                    >
                      <div class="step-number">{{ step.stepNo }}</div>
                      <div class="step-content">
                        <div class="step-title">{{ step.title }}</div>
                        <div v-if="step.description" class="step-desc">
                          {{ step.description }}
                        </div>
                      </div>
                    </div>
                  </div>
                </div>

                <!-- Required documents -->
                <div
                  v-if="selectedItem.requiredDocuments && selectedItem.requiredDocuments.length > 0"
                  class="detail-section"
                >
                  <h3 class="section-title">所需材料</h3>
                  <ul class="required-docs">
                    <li
                      v-for="(doc, idx) in selectedItem.requiredDocuments"
                      :key="idx"
                    >
                      {{ doc }}
                    </li>
                  </ul>
                </div>

                <!-- Downloadable forms -->
                <div
                  v-if="selectedItem.downloadableForms && selectedItem.downloadableForms.length > 0"
                  class="detail-section"
                >
                  <h3 class="section-title">表格下载</h3>
                  <div class="form-downloads">
                    <div
                      v-for="file in selectedItem.downloadableForms"
                      :key="file.fileId"
                      class="download-item"
                    >
                      <el-icon class="file-icon"><Document /></el-icon>
                      <span class="file-name">{{ file.fileName }}</span>
                      <span v-if="file.size" class="file-size">{{ formatFileSize(file.size) }}</span>
                      <a
                        :href="`/api/file/download/${file.fileId}`"
                        target="_blank"
                        class="download-link"
                      >
                        <el-icon><Download /></el-icon>
                        下载
                      </a>
                    </div>
                  </div>
                </div>

                <EmptyState
                  v-if="
                    !detailLoading &&
                    (!selectedItem.processSteps || selectedItem.processSteps.length === 0) &&
                    (!selectedItem.requiredDocuments || selectedItem.requiredDocuments.length === 0) &&
                    (!selectedItem.downloadableForms || selectedItem.downloadableForms.length === 0)
                  "
                  message="暂无详细信息"
                />
              </div>
            </template>
          </div>
        </el-col>
      </el-row>
    </div>
  </div>
</template>

<script setup lang="ts">
import { ref, onMounted } from 'vue'
import { Tickets, ArrowLeft, Document, Download } from '@element-plus/icons-vue'
import { ElMessage } from 'element-plus'
import AppBreadcrumb from '@/components/global/AppBreadcrumb.vue'
import EmptyState from '@/components/common/EmptyState.vue'
import { getServiceWindowList, getServiceWindowDetail } from '@/api'

interface CategoryNode {
  id: string | number
  label: string
}

interface Attachment {
  fileId: string
  fileName: string
  size: number
  fileType?: string
}

interface ProcessStep {
  stepNo: number
  title: string
  description: string
}

interface ServiceListItem {
  id: string
  title: string
  categoryId?: string
}

interface ServiceDetail {
  id: string
  title: string
  processSteps: ProcessStep[]
  requiredDocuments: string[]
  downloadableForms: Attachment[]
}

const categoryLoading = ref(false)
const listLoading = ref(false)
const detailLoading = ref(false)
const categories = ref<CategoryNode[]>([])
const activeCategoryId = ref<string | number | null>(null)
const list = ref<ServiceListItem[]>([])
const selectedItem = ref<ServiceDetail | null>(null)

function formatFileSize(bytes: number): string {
  if (!bytes || bytes === 0) return '0 B'
  const units = ['B', 'KB', 'MB', 'GB']
  let i = 0
  let size = bytes
  while (size >= 1024 && i < units.length - 1) {
    size /= 1024
    i++
  }
  return `${size.toFixed(i === 0 ? 0 : 1)} ${units[i]}`
}

async function loadCategories() {
  categoryLoading.value = true
  try {
    // Service window categories share the category API with type=service
    // We'll extract categories from the list items as a fallback
    const res = await getServiceWindowList({})
    const items: ServiceListItem[] = res.data || []
    // Derive categories from items if available
    const catMap = new Map<string, string>()
    items.forEach((item: any) => {
      if (item.categoryId && item.categoryName) {
        catMap.set(item.categoryId, item.categoryName)
      }
    })
    categories.value = Array.from(catMap.entries()).map(([id, label]) => ({ id, label }))
    // Also store the full list
    list.value = items
  } catch {
    ElMessage.error('加载服务分类失败')
  } finally {
    categoryLoading.value = false
  }
}

async function loadList() {
  listLoading.value = true
  try {
    const params: any = {}
    if (activeCategoryId.value !== null) params.categoryId = activeCategoryId.value
    const res = await getServiceWindowList(params)
    list.value = res.data || []
  } catch {
    ElMessage.error('加载服务列表失败')
  } finally {
    listLoading.value = false
  }
}

async function viewDetail(id: string) {
  detailLoading.value = true
  selectedItem.value = {} as ServiceDetail
  try {
    const res = await getServiceWindowDetail(id)
    selectedItem.value = res.data || null
  } catch {
    ElMessage.error('加载服务详情失败')
    selectedItem.value = null
  } finally {
    detailLoading.value = false
  }
}

function backToList() {
  selectedItem.value = null
}

function selectCategory(id: string | number | null) {
  activeCategoryId.value = id
  selectedItem.value = null
  loadList()
}

onMounted(() => {
  loadCategories()
})
</script>

<style scoped lang="scss">
.service-window-page {
  background: #f5f7fa;
  min-height: calc(100vh - 160px);
}

.page-container {
  max-width: 1200px;
  margin: 0 auto;
  padding: 20px;
}

/* Sidebar */
.sidebar-card {
  background: #fff;
  border-radius: 4px;
  overflow: hidden;
}

.sidebar-title {
  background: #257cff;
  color: #fff;
  padding: 12px 16px;
  font-size: 16px;
  font-weight: 600;
  border-radius: 4px 4px 0 0;
}

.category-list {
  min-height: 100px;
}

.category-item {
  padding: 10px 16px;
  border-bottom: 1px solid #f0f0f0;
  cursor: pointer;
  font-size: 14px;
  color: #303133;
  transition: all 0.2s;

  &:hover {
    background: #f5f7fa;
  }

  &.active {
    color: #257cff;
    background: #e1e8ff;
    font-weight: 600;
  }

  &:last-child {
    border-bottom: none;
  }
}

/* Main content */
.main-content {
  background: #fff;
  border-radius: 4px;
  padding: 20px;
  min-height: 400px;
}

/* Card grid */
.catalog-grid {
  min-height: 200px;
}

.service-card {
  display: flex;
  align-items: center;
  gap: 16px;
  background: #fff;
  border: 1px solid #e4e7ed;
  border-radius: 8px;
  padding: 20px;
  margin-bottom: 16px;
  cursor: pointer;
  transition: all 0.3s;

  &:hover {
    box-shadow: 0 4px 16px rgba(0, 0, 0, 0.1);
    border-color: #257cff;
  }
}

.card-icon {
  width: 40px;
  height: 40px;
  border-radius: 50%;
  background: #e1e8ff;
  display: flex;
  align-items: center;
  justify-content: center;
  flex-shrink: 0;
  color: #257cff;
}

.card-info {
  flex: 1;
  min-width: 0;
}

.card-title {
  font-size: 16px;
  font-weight: 700;
  color: #303133;
  margin: 0 0 4px;
  overflow: hidden;
  text-overflow: ellipsis;
  white-space: nowrap;
}

.card-desc {
  font-size: 13px;
  color: #909399;
  margin: 0;
}

/* Detail view */
.detail-view {
  min-height: 300px;
}

.back-btn {
  margin-bottom: 20px;
}

.detail-title {
  font-size: 22px;
  font-weight: 700;
  color: #303133;
  margin: 0 0 24px;
  padding-bottom: 16px;
  border-bottom: 1px solid #e4e7ed;
}

.detail-section {
  margin-bottom: 32px;
}

.section-title {
  font-size: 18px;
  font-weight: 600;
  color: #303133;
  margin: 0 0 16px;
  padding-left: 12px;
  border-left: 3px solid #257cff;
}

/* Process steps */
.process-steps {
  padding-left: 8px;
}

.step-item {
  display: flex;
  gap: 16px;
  margin-bottom: 20px;
  position: relative;

  &:not(:last-child)::after {
    content: '';
    position: absolute;
    left: 16px;
    top: 36px;
    bottom: -16px;
    width: 2px;
    background: #e4e7ed;
  }

  &:last-child {
    margin-bottom: 0;
  }
}

.step-number {
  width: 32px;
  height: 32px;
  border-radius: 50%;
  background: #257cff;
  color: #fff;
  display: flex;
  align-items: center;
  justify-content: center;
  font-size: 14px;
  font-weight: 700;
  flex-shrink: 0;
  position: relative;
  z-index: 1;
}

.step-content {
  flex: 1;
  padding-top: 4px;
}

.step-title {
  font-size: 15px;
  font-weight: 600;
  color: #303133;
  margin-bottom: 4px;
}

.step-desc {
  font-size: 14px;
  color: #606266;
  line-height: 1.6;
}

/* Required documents */
.required-docs {
  margin: 0;
  padding: 0 0 0 20px;
  list-style-type: disc;

  li {
    font-size: 14px;
    color: #606266;
    line-height: 2;
  }
}

/* Form downloads */
.form-downloads {
  display: flex;
  flex-direction: column;
  gap: 8px;
}

.download-item {
  display: flex;
  align-items: center;
  padding: 10px 12px;
  background: #f5f7fa;
  border-radius: 4px;
  transition: background 0.2s;

  &:hover {
    background: #e1e8ff;
  }
}

.file-icon {
  font-size: 18px;
  color: #257cff;
  margin-right: 8px;
}

.file-name {
  font-size: 14px;
  color: #303133;
  flex: 1;
  overflow: hidden;
  text-overflow: ellipsis;
  white-space: nowrap;
}

.file-size {
  font-size: 13px;
  color: #909399;
  margin: 0 16px;
  flex-shrink: 0;
}

.download-link {
  display: inline-flex;
  align-items: center;
  gap: 4px;
  font-size: 14px;
  color: #257cff;
  text-decoration: none;
  flex-shrink: 0;

  &:hover {
    color: #2b68c0;
  }
}
</style>
