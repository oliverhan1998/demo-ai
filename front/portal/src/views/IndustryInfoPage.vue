<template>
  <div class="industry-info-page">
    <AppBreadcrumb />
    <div class="page-container">
      <div class="main-card">
        <!-- Category tabs -->
        <div class="category-tabs">
          <div
            v-for="tab in categoryTabs"
            :key="tab.value"
            class="tab-item"
            :class="{ active: activeCategory === tab.value }"
            @click="switchCategory(tab.value)"
          >
            {{ tab.label }}
          </div>
        </div>

        <!-- Search -->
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

        <!-- Article list -->
        <div class="article-list" v-loading="loading">
          <template v-if="list.length > 0">
            <div
              v-for="item in list"
              :key="item.id"
              class="article-item"
              @click="goDetail(item.id)"
            >
              <div class="article-cover">
                <img
                  v-if="item.coverImage"
                  :src="item.coverImage"
                  :alt="item.title"
                />
                <div v-else class="cover-placeholder">
                  <el-icon :size="28"><Picture /></el-icon>
                </div>
              </div>
              <div class="article-info">
                <h3 class="article-title">{{ item.title }}</h3>
                <div class="article-meta">
                  <span>{{ item.publishDate }}</span>
                  <span v-if="item.category" class="meta-category">{{ getCategoryLabel(item.category) }}</span>
                </div>
                <p class="article-summary">{{ item.summary }}</p>
              </div>
            </div>
          </template>
          <EmptyState v-else-if="!loading" />
        </div>

        <PaginationBar
          :total="total"
          :page="pageNum"
          :page-size="pageSize"
          @page-change="handlePageChange"
          @size-change="handleSizeChange"
        />
      </div>
    </div>
  </div>
</template>

<script setup lang="ts">
import { ref, onMounted } from 'vue'
import { useRouter } from 'vue-router'
import { Search, Picture } from '@element-plus/icons-vue'
import { ElMessage } from 'element-plus'
import AppBreadcrumb from '@/components/global/AppBreadcrumb.vue'
import PaginationBar from '@/components/common/PaginationBar.vue'
import EmptyState from '@/components/common/EmptyState.vue'
import { getIndustryInfoList } from '@/api'

interface IndustryInfoArticle {
  id: string
  title: string
  category: string
  publishDate: string
  summary: string
  coverImage?: string
}

const router = useRouter()

const categoryTabs = [
  { label: '全部', value: '' },
  { label: '行业动态', value: '行业动态' },
  { label: '技术前沿', value: '技术前沿' },
  { label: '市场分析', value: '市场分析' },
]

const categoryLabelMap: Record<string, string> = {
  '行业动态': '行业动态',
  '技术前沿': '技术前沿',
  '市场分析': '市场分析',
}

function getCategoryLabel(category: string): string {
  return categoryLabelMap[category] || category
}

const activeCategory = ref('')
const keyword = ref('')
const loading = ref(false)
const list = ref<IndustryInfoArticle[]>([])
const total = ref(0)
const pageNum = ref(1)
const pageSize = ref(10)

async function loadList() {
  loading.value = true
  try {
    const params: any = { pageNum: pageNum.value, pageSize: pageSize.value }
    if (activeCategory.value) params.category = activeCategory.value
    if (keyword.value.trim()) params.keyword = keyword.value.trim()
    const res = await getIndustryInfoList(params)
    const data = res.data || {}
    list.value = data.records || []
    total.value = data.total || 0
  } catch {
    ElMessage.error('加载行业资讯失败')
  } finally {
    loading.value = false
  }
}

function switchCategory(value: string) {
  activeCategory.value = value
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

function goDetail(id: string) {
  router.push(`/portal/industry-info/detail/${id}`)
}

onMounted(() => {
  loadList()
})
</script>

<style scoped lang="scss">
.industry-info-page {
  background: #f5f7fa;
  min-height: calc(100vh - 160px);
}

.page-container {
  max-width: 1200px;
  margin: 0 auto;
  padding: 20px;
}

.main-card {
  background: #fff;
  border-radius: 4px;
  padding: 24px;
}

/* Category tabs */
.category-tabs {
  display: flex;
  gap: 0;
  border-bottom: 2px solid #e4e7ed;
  margin-bottom: 20px;
}

.tab-item {
  padding: 10px 24px;
  font-size: 15px;
  color: #606266;
  cursor: pointer;
  border-bottom: 2px solid transparent;
  margin-bottom: -2px;
  transition: all 0.2s;
  font-weight: 500;

  &:hover {
    color: #257cff;
  }

  &.active {
    color: #257cff;
    border-bottom-color: #257cff;
    font-weight: 600;
  }
}

/* Search */
.search-bar {
  margin-bottom: 20px;

  .el-input {
    max-width: 400px;
  }
}

/* Article list */
.article-list {
  min-height: 200px;
}

.article-item {
  display: flex;
  padding: 16px 0;
  border-bottom: 1px solid #f0f0f0;
  cursor: pointer;
  transition: all 0.2s;

  &:last-child {
    border-bottom: none;
  }

  &:hover {
    .article-title {
      color: #257cff;
    }
  }
}

.article-cover {
  width: 120px;
  height: 80px;
  border-radius: 4px;
  overflow: hidden;
  flex-shrink: 0;
  margin-right: 16px;

  img {
    width: 100%;
    height: 100%;
    object-fit: cover;
  }
}

.cover-placeholder {
  width: 100%;
  height: 100%;
  background: #f5f7fa;
  display: flex;
  align-items: center;
  justify-content: center;
  color: #c0c4cc;
}

.article-info {
  flex: 1;
  min-width: 0;
  display: flex;
  flex-direction: column;
  justify-content: center;
}

.article-title {
  font-size: 16px;
  font-weight: 700;
  color: #303133;
  margin: 0 0 6px;
  overflow: hidden;
  text-overflow: ellipsis;
  white-space: nowrap;
  transition: color 0.2s;
}

.article-meta {
  font-size: 12px;
  color: #909399;
  margin-bottom: 6px;
  display: flex;
  gap: 12px;
}

.meta-category {
  background: #f0f2f5;
  padding: 1px 8px;
  border-radius: 2px;
}

.article-summary {
  font-size: 14px;
  color: #606266;
  margin: 0;
  line-height: 1.6;
  display: -webkit-box;
  -webkit-line-clamp: 2;
  -webkit-box-orient: vertical;
  overflow: hidden;
  text-overflow: ellipsis;
}
</style>
