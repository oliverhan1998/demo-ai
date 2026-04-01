<template>
  <div class="power-market-page">
    <AppBreadcrumb />

    <!-- Search Header -->
    <div class="search-header">
      <div class="search-inner">
        <el-input
          v-model="keyword"
          placeholder="搜索算力产品..."
          size="large"
          clearable
          @keyup.enter="handleSearch"
        >
          <template #append>
            <el-button :icon="Search" @click="handleSearch">搜索</el-button>
          </template>
        </el-input>
      </div>
    </div>

    <!-- Main Content -->
    <div class="main-content">
      <el-row :gutter="20">
        <!-- Left: Filter Sidebar -->
        <el-col :span="6">
          <div class="filter-sidebar">
            <!-- Category Filter -->
            <div class="filter-section">
              <h3 class="filter-title">产品分类</h3>
              <el-tree
                ref="categoryTreeRef"
                :data="categoryTree"
                :props="treeProps"
                highlight-current
                default-expand-all
                node-key="id"
                :current-node-key="selectedCategoryId"
                @current-change="handleCategoryChange"
              />
            </div>
            <!-- Region Filter -->
            <div class="filter-section">
              <h3 class="filter-title">所属区域</h3>
              <el-tree
                ref="regionTreeRef"
                :data="regionTree"
                :props="treeProps"
                highlight-current
                default-expand-all
                node-key="id"
                :current-node-key="selectedRegionId"
                @current-change="handleRegionChange"
              />
            </div>
          </div>
        </el-col>

        <!-- Right: Sort + Grid + Pagination -->
        <el-col :span="18">
          <!-- Sort Bar -->
          <div class="sort-bar">
            <span
              class="sort-item"
              :class="{ active: sortBy === 'default' }"
              @click="handleSort('default')"
            >综合排序</span>
            <span
              class="sort-item"
              :class="{ active: sortBy === 'sales' }"
              @click="handleSort('sales')"
            >销量</span>
            <span
              class="sort-item"
              :class="{ active: sortBy === 'newest' }"
              @click="handleSort('newest')"
            >最新</span>
            <span
              class="sort-item"
              :class="{ active: sortBy === 'price' }"
              @click="handleSort('price')"
            >
              价格
              <span class="price-arrows">
                <el-icon :class="{ 'arrow-active': sortBy === 'price' && sortDir === 'asc' }"><CaretTop /></el-icon>
                <el-icon :class="{ 'arrow-active': sortBy === 'price' && sortDir === 'desc' }"><CaretBottom /></el-icon>
              </span>
            </span>
          </div>

          <!-- Product Grid -->
          <div v-loading="loading" class="product-grid">
            <template v-if="productList.length">
              <el-row :gutter="20">
                <el-col
                  v-for="product in productList"
                  :key="product.id"
                  :span="8"
                  class="product-col"
                >
                  <div class="product-card" @click="goDetail(product.id)">
                    <div class="card-body">
                      <h4 class="product-name" :title="product.productName">{{ product.productName }}</h4>
                      <p class="product-provider">{{ product.shopName }}</p>
                      <div class="product-specs">
                        <span v-if="product.gpuModel" class="spec-tag">{{ product.gpuModel }}</span>
                        <span v-if="product.cpuSpec" class="spec-tag">{{ product.cpuSpec }}</span>
                        <span v-if="product.memorySize" class="spec-tag">内存 {{ product.memorySize }}</span>
                        <span v-if="product.storageSize" class="spec-tag">存储 {{ product.storageSize }}</span>
                        <span v-if="product.bandwidth" class="spec-tag">带宽 {{ product.bandwidth }}</span>
                      </div>
                      <div class="product-price">
                        <span class="price-value">¥{{ product.price }}</span>
                        <span class="price-unit">/{{ product.priceUnit }}</span>
                      </div>
                      <div class="product-actions" @click.stop>
                        <el-button
                          :icon="product.isFavorited ? StarFilled : Star"
                          text
                          :class="{ 'is-favorited': product.isFavorited }"
                          @click.stop="toggleFavorite(product)"
                        >
                          {{ product.isFavorited ? '已收藏' : '收藏' }}
                        </el-button>
                        <el-button
                          type="primary"
                          size="small"
                          @click.stop="goDetail(product.id)"
                        >
                          立即购买
                        </el-button>
                      </div>
                    </div>
                  </div>
                </el-col>
              </el-row>
            </template>
            <EmptyState v-else-if="!loading" message="暂无相关产品" />
          </div>

          <!-- Pagination -->
          <PaginationBar
            :total="total"
            :page="pageNum"
            :page-size="pageSize"
            @page-change="handlePageChange"
            @size-change="handleSizeChange"
          />
        </el-col>
      </el-row>
    </div>
  </div>
</template>

<script setup lang="ts">
import { ref, reactive, onMounted } from 'vue'
import { useRouter } from 'vue-router'
import { Search, Star, StarFilled, CaretTop, CaretBottom } from '@element-plus/icons-vue'
import { ElMessage } from 'element-plus'
import {
  getProductList,
  getProductCategories,
  getProductRegions,
  addFavorite,
  removeFavorite
} from '@/api'
import { useUserStore } from '@/stores/user'
import AppBreadcrumb from '@/components/global/AppBreadcrumb.vue'
import PaginationBar from '@/components/common/PaginationBar.vue'
import EmptyState from '@/components/common/EmptyState.vue'

interface Product {
  id: number
  productName: string
  shopName: string
  gpuModel: string
  cpuSpec: string
  memorySize: string
  storageSize: string
  bandwidth: string
  price: number
  priceUnit: string
  isFavorited: boolean
}

const router = useRouter()
const userStore = useUserStore()

// Search
const keyword = ref('')

// Filter
const categoryTree = ref<any[]>([])
const regionTree = ref<any[]>([])
const selectedCategoryId = ref<number | null>(null)
const selectedRegionId = ref<number | null>(null)
const categoryTreeRef = ref()
const regionTreeRef = ref()
const treeProps = { label: 'categoryName', children: 'children' }

// Sort
const sortBy = ref('default')
const sortDir = ref<'asc' | 'desc'>('asc')

// Pagination
const pageNum = ref(1)
const pageSize = ref(12)
const total = ref(0)

// Data
const productList = ref<Product[]>([])
const loading = ref(false)

async function fetchProducts() {
  loading.value = true
  try {
    const params: any = {
      pageNum: pageNum.value,
      pageSize: pageSize.value
    }
    if (keyword.value.trim()) {
      params.keyword = keyword.value.trim()
    }
    if (selectedCategoryId.value) {
      params.categoryId = selectedCategoryId.value
    }
    if (selectedRegionId.value) {
      params.regionId = selectedRegionId.value
    }
    if (sortBy.value !== 'default') {
      params.sortBy = sortBy.value
      params.sortDir = sortDir.value
    }
    const res = await getProductList(params)
    const data = res.data
    productList.value = data.records || []
    total.value = data.total || 0
  } catch (e: any) {
    ElMessage.error(e.message || '获取产品列表失败')
  } finally {
    loading.value = false
  }
}

async function fetchCategories() {
  try {
    const res = await getProductCategories()
    categoryTree.value = res.data || []
  } catch {
    categoryTree.value = []
  }
}

async function fetchRegions() {
  try {
    const res = await getProductRegions()
    regionTree.value = res.data || []
  } catch {
    regionTree.value = []
  }
}

function handleSearch() {
  pageNum.value = 1
  fetchProducts()
}

function handleCategoryChange(data: any) {
  selectedCategoryId.value = data?.id || null
  pageNum.value = 1
  fetchProducts()
}

function handleRegionChange(data: any) {
  selectedRegionId.value = data?.id || null
  pageNum.value = 1
  fetchProducts()
}

function handleSort(type: string) {
  if (type === 'price') {
    if (sortBy.value === 'price') {
      sortDir.value = sortDir.value === 'asc' ? 'desc' : 'asc'
    } else {
      sortBy.value = 'price'
      sortDir.value = 'asc'
    }
  } else {
    sortBy.value = type
    sortDir.value = 'asc'
  }
  pageNum.value = 1
  fetchProducts()
}

function handlePageChange(page: number) {
  pageNum.value = page
  fetchProducts()
}

function handleSizeChange(size: number) {
  pageSize.value = size
  pageNum.value = 1
  fetchProducts()
}

function goDetail(id: number) {
  router.push(`/portal/powerMarket/computingPowerDetail/${id}`)
}

async function toggleFavorite(product: Product) {
  if (!userStore.isLoggedIn()) {
    ElMessage.warning('请先登录')
    return
  }
  try {
    if (product.isFavorited) {
      await removeFavorite({ targetId: product.id, targetType: 'product' })
      product.isFavorited = false
      ElMessage.success('已取消收藏')
    } else {
      await addFavorite({ targetId: product.id, targetType: 'product' })
      product.isFavorited = true
      ElMessage.success('收藏成功')
    }
  } catch (e: any) {
    ElMessage.error(e.message || '操作失败')
  }
}

onMounted(() => {
  fetchProducts()
  fetchCategories()
  fetchRegions()
})
</script>

<style scoped lang="scss">
.power-market-page {
  background: #f5f7fa;
  min-height: calc(100vh - 60px);
}

.search-header {
  background: #fff;
  padding: 24px 20px;
  border-bottom: 1px solid #e4e7ed;
}

.search-inner {
  max-width: 600px;
  margin: 0 auto;
}

.main-content {
  max-width: var(--max-width, 1200px);
  margin: 20px auto;
  padding: 0 20px;
}

/* Filter Sidebar */
.filter-sidebar {
  background: #fff;
  border-radius: 4px;
  padding: 16px;
  border: 1px solid #e4e7ed;
}

.filter-section {
  &:not(:last-child) {
    margin-bottom: 20px;
    padding-bottom: 16px;
    border-bottom: 1px solid #f0f0f0;
  }
}

.filter-title {
  font-size: 15px;
  font-weight: 600;
  color: var(--color-text-primary, #303133);
  margin: 0 0 12px 0;
}

:deep(.el-tree) {
  background: transparent;

  .el-tree-node__content {
    height: 34px;
    border-radius: 4px;
    transition: all 0.2s;
  }

  .el-tree-node.is-current > .el-tree-node__content {
    color: #257CFF;
    background: #E1E8FF;
    font-weight: 500;
  }

  .el-tree-node__content:hover {
    background: #f0f4ff;
  }
}

/* Sort Bar */
.sort-bar {
  background: #fff;
  border-radius: 4px;
  padding: 12px 16px;
  margin-bottom: 16px;
  display: flex;
  align-items: center;
  gap: 24px;
  border: 1px solid #e4e7ed;
}

.sort-item {
  font-size: 14px;
  color: var(--color-text-regular, #606266);
  cursor: pointer;
  padding-bottom: 4px;
  border-bottom: 2px solid transparent;
  transition: all 0.2s;
  display: inline-flex;
  align-items: center;
  user-select: none;

  &:hover {
    color: #257CFF;
  }

  &.active {
    color: #257CFF;
    border-bottom-color: #257CFF;
    font-weight: 500;
  }
}

.price-arrows {
  display: inline-flex;
  flex-direction: column;
  margin-left: 2px;
  line-height: 0;

  .el-icon {
    font-size: 12px;
    color: #c0c4cc;
    line-height: 8px;

    &.arrow-active {
      color: #257CFF;
    }
  }
}

/* Product Grid */
.product-grid {
  min-height: 200px;
}

.product-col {
  margin-bottom: 20px;
}

.product-card {
  background: #fff;
  border: 1px solid #e4e7ed;
  border-radius: 8px;
  overflow: hidden;
  cursor: pointer;
  transition: all 0.3s;

  &:hover {
    box-shadow: 0 4px 12px rgba(0, 0, 0, 0.1);
    border-color: #d0d7de;
  }
}

.card-body {
  padding: 16px;
}

.product-name {
  font-size: 16px;
  font-weight: bold;
  color: var(--color-text-primary, #303133);
  margin: 0 0 8px 0;
  overflow: hidden;
  text-overflow: ellipsis;
  white-space: nowrap;
}

.product-provider {
  font-size: 14px;
  color: var(--color-text-secondary, #909399);
  margin: 0 0 12px 0;
}

.product-specs {
  display: flex;
  flex-wrap: wrap;
  gap: 6px;
  margin-bottom: 12px;
}

.spec-tag {
  font-size: 12px;
  background: #f5f7fa;
  color: var(--color-text-regular, #606266);
  border-radius: 2px;
  padding: 2px 8px;
  line-height: 18px;
}

.product-price {
  margin-bottom: 12px;
}

.price-value {
  font-size: 24px;
  font-weight: bold;
  color: var(--color-price, #FF6600);
}

.price-unit {
  font-size: 14px;
  color: var(--color-text-secondary, #909399);
}

.product-actions {
  display: flex;
  justify-content: space-between;
  align-items: center;
  border-top: 1px solid #f0f0f0;
  padding-top: 12px;

  .is-favorited {
    color: #FF6600;
  }
}
</style>
