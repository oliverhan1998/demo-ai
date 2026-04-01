<template>
  <div class="my-collection-page">
    <AppBreadcrumb />

    <div class="page-container">
      <div class="page-header">
        <h2 class="page-title">我的收藏</h2>
      </div>

      <div v-if="!isLoggedIn" class="login-prompt">
        <el-result icon="warning" title="请先登录" sub-title="登录后即可查看您的收藏内容">
          <template #extra>
            <el-button type="primary" @click="goLogin">去登录</el-button>
          </template>
        </el-result>
      </div>

      <template v-else>
        <div v-loading="loading" class="collection-content">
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
                        type="danger"
                        text
                        size="small"
                        @click.stop="handleRemoveFavorite(product)"
                      >
                        <el-icon><Delete /></el-icon>
                        取消收藏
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
          <EmptyState v-else-if="!loading" message="暂无收藏内容" />
        </div>

        <PaginationBar
          v-if="total > 0"
          :total="total"
          :page="pageNum"
          :page-size="pageSize"
          @page-change="handlePageChange"
          @size-change="handleSizeChange"
        />
      </template>
    </div>
  </div>
</template>

<script setup lang="ts">
import { ref, computed, onMounted } from 'vue'
import { useRouter, useRoute } from 'vue-router'
import { Delete } from '@element-plus/icons-vue'
import { ElMessage, ElMessageBox } from 'element-plus'
import { getFavoriteList, removeFavorite } from '@/api'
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
}

const router = useRouter()
const route = useRoute()
const userStore = useUserStore()

const isLoggedIn = computed(() => userStore.isLoggedIn())

// Pagination
const pageNum = ref(1)
const pageSize = ref(12)
const total = ref(0)

// Data
const productList = ref<Product[]>([])
const loading = ref(false)

// The route has a :type param, default to 'product'
const collectionType = computed(() => (route.params.type as string) || 'product')

async function fetchFavorites() {
  if (!userStore.isLoggedIn()) return
  loading.value = true
  try {
    const res = await getFavoriteList({
      pageNum: pageNum.value,
      pageSize: pageSize.value,
      type: collectionType.value
    })
    const data = res.data
    productList.value = data.records || []
    total.value = data.total || 0
  } catch (e: any) {
    ElMessage.error(e.message || '获取收藏列表失败')
    productList.value = []
  } finally {
    loading.value = false
  }
}

async function handleRemoveFavorite(product: Product) {
  try {
    await ElMessageBox.confirm(
      `确定要取消收藏「${product.productName}」吗？`,
      '提示',
      {
        confirmButtonText: '确定',
        cancelButtonText: '取消',
        type: 'warning'
      }
    )
    await removeFavorite({ targetId: product.id, targetType: 'product' })
    ElMessage.success('已取消收藏')
    // Remove from local list
    const index = productList.value.findIndex(p => p.id === product.id)
    if (index > -1) {
      productList.value.splice(index, 1)
      total.value = Math.max(0, total.value - 1)
    }
    // If current page is empty and not the first page, go to previous page
    if (productList.value.length === 0 && pageNum.value > 1) {
      pageNum.value--
      fetchFavorites()
    }
  } catch (e: any) {
    // User cancelled the confirm dialog
    if (e === 'cancel' || e?.toString?.().includes('cancel')) return
    ElMessage.error(e.message || '取消收藏失败')
  }
}

function handlePageChange(page: number) {
  pageNum.value = page
  fetchFavorites()
}

function handleSizeChange(size: number) {
  pageSize.value = size
  pageNum.value = 1
  fetchFavorites()
}

function goDetail(id: number) {
  router.push(`/portal/powerMarket/computingPowerDetail/${id}`)
}

function goLogin() {
  ElMessage.info('请点击页面右上角登录按钮进行登录')
}

onMounted(() => {
  if (userStore.isLoggedIn()) {
    fetchFavorites()
  }
})
</script>

<style scoped lang="scss">
.my-collection-page {
  background: #f5f7fa;
  min-height: calc(100vh - 60px);
}

.page-container {
  max-width: var(--max-width, 1200px);
  margin: 0 auto;
  padding: 20px;
}

.page-header {
  margin-bottom: 20px;
}

.page-title {
  font-size: 22px;
  font-weight: 600;
  color: var(--color-text-primary, #303133);
  margin: 0;
}

/* Login Prompt */
.login-prompt {
  background: #fff;
  border-radius: 8px;
  padding: 40px 20px;
  border: 1px solid #e4e7ed;
}

/* Collection Content */
.collection-content {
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
}
</style>
