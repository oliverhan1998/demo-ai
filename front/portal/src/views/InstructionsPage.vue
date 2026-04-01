<template>
  <div class="instructions-page">
    <AppBreadcrumb />
    <div class="page-container">
      <el-row :gutter="20">
        <!-- Sidebar -->
        <el-col :span="6">
          <div class="sidebar-card">
            <div class="sidebar-title">操作指南分类</div>
            <div class="category-list" v-loading="categoryLoading">
              <div
                class="category-item"
                :class="{ active: activeCategoryId === null }"
                @click="selectCategory(null)"
              >
                全部分类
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
            <!-- List View -->
            <template v-if="!selectedItem">
              <div class="search-bar">
                <el-input
                  v-model="keyword"
                  placeholder="请输入关键词搜索"
                  clearable
                  @keyup.enter="handleSearch"
                  @clear="handleSearch"
                >
                  <template #append>
                    <el-button :icon="Search" @click="handleSearch" />
                  </template>
                </el-input>
              </div>

              <div class="instruction-list" v-loading="listLoading">
                <template v-if="list.length > 0">
                  <div
                    v-for="item in list"
                    :key="item.id"
                    class="instruction-item"
                    @click="viewDetail(item.id)"
                  >
                    <span class="item-title">{{ item.title }}</span>
                    <span class="item-date">{{ item.publishDate }}</span>
                  </div>
                </template>
                <EmptyState v-else-if="!listLoading" />
              </div>

              <PaginationBar
                :total="total"
                :page="pageNum"
                :page-size="pageSize"
                @page-change="handlePageChange"
                @size-change="handleSizeChange"
              />
            </template>

            <!-- Detail View -->
            <template v-else>
              <div class="detail-view" v-loading="detailLoading">
                <el-button class="back-btn" @click="backToList">
                  <el-icon><ArrowLeft /></el-icon>
                  返回列表
                </el-button>

                <div class="detail-header">
                  <h1 class="detail-title">{{ selectedItem.title }}</h1>
                  <div class="detail-meta">
                    <span>发布日期：{{ selectedItem.publishDate }}</span>
                    <span v-if="selectedItem.categoryName">
                      分类：{{ selectedItem.categoryName }}
                    </span>
                  </div>
                </div>

                <div class="detail-content rich-content" v-html="selectedItem.content"></div>

                <!-- Attachments -->
                <div
                  v-if="selectedItem.attachments && selectedItem.attachments.length > 0"
                  class="attachments-section"
                >
                  <h3 class="attachments-title">附件下载</h3>
                  <div class="attachment-list">
                    <div
                      v-for="file in selectedItem.attachments"
                      :key="file.fileId"
                      class="attachment-item"
                    >
                      <el-icon class="file-icon"><Document /></el-icon>
                      <span class="file-name">{{ file.fileName }}</span>
                      <span class="file-size">{{ formatFileSize(file.size) }}</span>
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
import { Search, ArrowLeft, Document, Download } from '@element-plus/icons-vue'
import { ElMessage } from 'element-plus'
import AppBreadcrumb from '@/components/global/AppBreadcrumb.vue'
import PaginationBar from '@/components/common/PaginationBar.vue'
import EmptyState from '@/components/common/EmptyState.vue'
import {
  getInstructionList,
  getInstructionDetail,
  getInstructionCategories,
} from '@/api'

interface CategoryNode {
  id: string | number
  label: string
  children?: CategoryNode[]
}

interface Attachment {
  fileId: string
  fileName: string
  size: number
  fileType: string
}

interface InstructionListItem {
  id: string
  title: string
  publishDate: string
  categoryName?: string
}

interface InstructionDetail {
  id: string
  title: string
  categoryId: string
  categoryName: string
  publishDate: string
  content: string
  attachments: Attachment[]
}

const categoryLoading = ref(false)
const listLoading = ref(false)
const detailLoading = ref(false)
const categories = ref<CategoryNode[]>([])
const activeCategoryId = ref<string | number | null>(null)
const keyword = ref('')
const list = ref<InstructionListItem[]>([])
const total = ref(0)
const pageNum = ref(1)
const pageSize = ref(10)
const selectedItem = ref<InstructionDetail | null>(null)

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
    const res = await getInstructionCategories()
    categories.value = res.data || []
  } catch {
    ElMessage.error('加载分类失败')
  } finally {
    categoryLoading.value = false
  }
}

async function loadList() {
  listLoading.value = true
  try {
    const params: any = { pageNum: pageNum.value, pageSize: pageSize.value }
    if (activeCategoryId.value !== null) params.categoryId = activeCategoryId.value
    if (keyword.value.trim()) params.keyword = keyword.value.trim()
    const res = await getInstructionList(params)
    const data = res.data || {}
    list.value = data.records || []
    total.value = data.total || 0
  } catch {
    ElMessage.error('加载列表失败')
  } finally {
    listLoading.value = false
  }
}

async function viewDetail(id: string | number) {
  detailLoading.value = true
  selectedItem.value = {} as InstructionDetail
  try {
    const res = await getInstructionDetail(id)
    selectedItem.value = res.data || null
  } catch {
    ElMessage.error('加载详情失败')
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
  pageNum.value = 1
  loadList()
}

function handleSearch() {
  pageNum.value = 1
  loadList()
}

function handlePageChange(page: number) {
  pageNum.value = page
  loadList()
}

function handleSizeChange(size: number) {
  pageSize.value = size
  pageNum.value = 1
  loadList()
}

onMounted(() => {
  loadCategories()
  loadList()
})
</script>

<style scoped lang="scss">
.instructions-page {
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
  color: var(--color-text-primary, #303133);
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

.search-bar {
  margin-bottom: 20px;

  .el-input {
    max-width: 400px;
  }
}

/* List */
.instruction-list {
  min-height: 200px;
}

.instruction-item {
  display: flex;
  justify-content: space-between;
  align-items: center;
  padding: 14px 0;
  border-bottom: 1px solid #f0f0f0;
  cursor: pointer;
  transition: all 0.2s;

  &:hover {
    .item-title {
      color: #257cff;
    }
  }

  &:last-child {
    border-bottom: none;
  }
}

.item-title {
  font-size: 16px;
  color: #303133;
  flex: 1;
  overflow: hidden;
  text-overflow: ellipsis;
  white-space: nowrap;
  margin-right: 20px;
}

.item-date {
  font-size: 14px;
  color: #909399;
  flex-shrink: 0;
}

/* Detail */
.detail-view {
  min-height: 300px;
}

.back-btn {
  margin-bottom: 20px;
}

.detail-header {
  border-bottom: 1px solid #e4e7ed;
  padding-bottom: 20px;
  margin-bottom: 24px;
}

.detail-title {
  font-size: 22px;
  color: #303133;
  font-weight: 700;
  margin: 0 0 12px;
  line-height: 1.4;
}

.detail-meta {
  font-size: 14px;
  color: #909399;

  span {
    margin-right: 24px;
  }
}

/* Rich content */
.rich-content {
  line-height: 1.8;
  font-size: 15px;
  color: #303133;

  :deep(img) {
    max-width: 100%;
    height: auto;
    border-radius: 4px;
  }

  :deep(p) {
    line-height: 1.8;
    margin-bottom: 12px;
  }

  :deep(h2),
  :deep(h3) {
    margin-top: 20px;
    margin-bottom: 10px;
  }

  :deep(table) {
    border-collapse: collapse;
    width: 100%;
    margin: 12px 0;

    td,
    th {
      border: 1px solid #e4e7ed;
      padding: 8px 12px;
    }
  }
}

/* Attachments */
.attachments-section {
  margin-top: 40px;
  border-top: 1px solid #e4e7ed;
  padding-top: 20px;
}

.attachments-title {
  font-size: 16px;
  color: #303133;
  font-weight: 600;
  margin: 0 0 16px;
}

.attachment-item {
  display: flex;
  align-items: center;
  padding: 10px 12px;
  background: #f5f7fa;
  border-radius: 4px;
  margin-bottom: 8px;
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
