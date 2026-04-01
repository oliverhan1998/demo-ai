<template>
  <div class="policy-service-page">
    <AppBreadcrumb />
    <div class="page-container">
      <el-row :gutter="20">
        <!-- Sidebar -->
        <el-col :span="6">
          <div class="sidebar-card">
            <div class="sidebar-title">政策分类</div>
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

            <!-- Policy list -->
            <div class="policy-list" v-loading="loading">
              <template v-if="list.length > 0">
                <div
                  v-for="item in list"
                  :key="item.id"
                  class="policy-item"
                  @click="goDetail(item.id)"
                >
                  <h3 class="policy-title">{{ item.title }}</h3>
                  <div class="policy-meta">
                    <span v-if="item.docNo">文号：{{ item.docNo }}</span>
                    <span v-if="item.docNo && item.issuedBy" class="meta-divider">|</span>
                    <span v-if="item.issuedBy">发布机构：{{ item.issuedBy }}</span>
                    <span v-if="(item.docNo || item.issuedBy) && item.publishDate" class="meta-divider">|</span>
                    <span v-if="item.publishDate">发布日期：{{ item.publishDate }}</span>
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
        </el-col>
      </el-row>
    </div>
  </div>
</template>

<script setup lang="ts">
import { ref, onMounted } from 'vue'
import { useRouter } from 'vue-router'
import { Search } from '@element-plus/icons-vue'
import { ElMessage } from 'element-plus'
import AppBreadcrumb from '@/components/global/AppBreadcrumb.vue'
import PaginationBar from '@/components/common/PaginationBar.vue'
import EmptyState from '@/components/common/EmptyState.vue'
import { getPolicyList, getPolicyCategories } from '@/api'

interface CategoryNode {
  id: string | number
  label: string
}

interface PolicyItem {
  id: number
  title: string
  docNo: string
  issuedBy: string
  publishDate: string
}

const router = useRouter()

const categoryLoading = ref(false)
const loading = ref(false)
const categories = ref<CategoryNode[]>([])
const activeCategoryId = ref<string | number | null>(null)
const keyword = ref('')
const list = ref<PolicyItem[]>([])
const total = ref(0)
const pageNum = ref(1)
const pageSize = ref(10)

async function loadCategories() {
  categoryLoading.value = true
  try {
    const res = await getPolicyCategories()
    categories.value = res.data || []
  } catch {
    ElMessage.error('加载政策分类失败')
  } finally {
    categoryLoading.value = false
  }
}

async function loadList() {
  loading.value = true
  try {
    const params: any = { pageNum: pageNum.value, pageSize: pageSize.value }
    if (activeCategoryId.value !== null) params.categoryId = activeCategoryId.value
    if (keyword.value.trim()) params.keyword = keyword.value.trim()
    const res = await getPolicyList(params)
    const data = res.data || {}
    list.value = data.records || []
    total.value = data.total || 0
  } catch {
    ElMessage.error('加载政策列表失败')
  } finally {
    loading.value = false
  }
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

function goDetail(id: number) {
  router.push(`/portal/policyServiceInfo/view/${id}`)
}

onMounted(() => {
  loadCategories()
  loadList()
})
</script>

<style scoped lang="scss">
.policy-service-page {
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

.search-bar {
  margin-bottom: 20px;

  .el-input {
    max-width: 400px;
  }
}

/* Policy list */
.policy-list {
  min-height: 200px;
}

.policy-item {
  padding: 16px 0;
  border-bottom: 1px solid #f0f0f0;
  cursor: pointer;
  transition: all 0.2s;

  &:last-child {
    border-bottom: none;
  }

  &:hover {
    .policy-title {
      color: #257cff;
    }
  }
}

.policy-title {
  font-size: 16px;
  font-weight: 700;
  color: #303133;
  margin: 0 0 8px;
  line-height: 1.5;
  transition: color 0.2s;
}

.policy-meta {
  font-size: 13px;
  color: #909399;
  display: flex;
  align-items: center;
  flex-wrap: wrap;
  gap: 4px;
}

.meta-divider {
  margin: 0 6px;
  color: #dcdfe6;
}
</style>
