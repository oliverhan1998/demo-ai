<template>
  <div class="computing-power-detail-page">
    <AppBreadcrumb />

    <div v-loading="loading" class="detail-container">
      <template v-if="product">
        <!-- Product Info Card -->
        <div class="detail-card">
          <!-- Product Header -->
          <div class="product-header">
            <h1 class="product-name">{{ product.productName }}</h1>
            <p class="shop-name">{{ product.shopName }}</p>
          </div>

          <!-- Product Spec Table -->
          <div class="spec-section">
            <h3 class="section-title">产品规格</h3>
            <div class="spec-table">
              <div class="spec-row">
                <span class="spec-label">GPU型号</span>
                <span class="spec-value">{{ product.gpuModel || '-' }}</span>
              </div>
              <div class="spec-row">
                <span class="spec-label">GPU数量</span>
                <span class="spec-value">{{ product.gpuCount || '-' }}</span>
              </div>
              <div class="spec-row">
                <span class="spec-label">CPU规格</span>
                <span class="spec-value">{{ product.cpuSpec || '-' }}</span>
              </div>
              <div class="spec-row">
                <span class="spec-label">内存</span>
                <span class="spec-value">{{ product.memorySize || '-' }}</span>
              </div>
              <div class="spec-row">
                <span class="spec-label">存储</span>
                <span class="spec-value">{{ product.storageSize || '-' }}</span>
              </div>
              <div class="spec-row">
                <span class="spec-label">带宽</span>
                <span class="spec-value">{{ product.bandwidth || '-' }}</span>
              </div>
              <div v-if="product.inventory != null" class="spec-row">
                <span class="spec-label">库存</span>
                <span class="spec-value">{{ product.inventory }}</span>
              </div>
              <div
                v-for="spec in product.specList"
                :key="spec.specName"
                class="spec-row"
              >
                <span class="spec-label">{{ spec.specName }}</span>
                <span class="spec-value">{{ spec.specValue || '-' }}</span>
              </div>
            </div>
          </div>

          <!-- Product Pricing -->
          <div class="pricing-section">
            <div class="price-display">
              <span class="price-value">¥{{ product.price }}</span>
              <span class="price-meta">
                {{ product.billingType ? product.billingType + ' · ' : '' }}{{ product.priceUnit }}
              </span>
            </div>
          </div>

          <!-- Product Actions -->
          <div class="action-section">
            <el-button
              :icon="isFavorited ? StarFilled : Star"
              :type="isFavorited ? 'warning' : 'default'"
              :plain="!isFavorited"
              @click="toggleFavorite"
            >
              {{ isFavorited ? '已收藏' : '收藏' }}
            </el-button>
            <el-button @click="handleReserve">立即预约</el-button>
            <el-button type="primary" @click="handleBuy">立即购买</el-button>
          </div>

          <!-- Product Description -->
          <div v-if="product.description" class="description-section">
            <h3 class="section-title">产品描述</h3>
            <div class="description-content" v-html="product.description"></div>
          </div>
        </div>

        <!-- Provider Info Card -->
        <div v-if="product.provider" class="provider-card">
          <h3 class="section-title">供应商信息</h3>
          <div class="provider-info">
            <div class="provider-row">
              <span class="provider-label">供应商名称</span>
              <span class="provider-value">{{ product.provider.shopName }}</span>
            </div>
            <div v-if="product.provider.contactInfo" class="provider-row">
              <span class="provider-label">联系方式</span>
              <span class="provider-value">{{ product.provider.contactInfo }}</span>
            </div>
          </div>
        </div>
      </template>

      <EmptyState v-else-if="!loading" message="产品不存在或已下架" />
    </div>
  </div>
</template>

<script setup lang="ts">
import { ref, onMounted } from 'vue'
import { useRoute, useRouter } from 'vue-router'
import { Star, StarFilled } from '@element-plus/icons-vue'
import { ElMessage } from 'element-plus'
import { getProductDetail, checkFavorite, addFavorite, removeFavorite } from '@/api'
import { useUserStore } from '@/stores/user'
import AppBreadcrumb from '@/components/global/AppBreadcrumb.vue'
import EmptyState from '@/components/common/EmptyState.vue'

interface SpecItem {
  specName: string
  specValue: string
}

interface ProviderInfo {
  shopName: string
  contactInfo: string
}

interface ProductDetail {
  id: number
  productName: string
  shopName: string
  price: number
  priceUnit: string
  billingType: string
  gpuModel: string
  gpuCount: number | string
  cpuSpec: string
  memorySize: string
  storageSize: string
  bandwidth: string
  inventory: number | null
  description: string
  specList: SpecItem[]
  provider: ProviderInfo | null
}

const route = useRoute()
const router = useRouter()
const userStore = useUserStore()

const product = ref<ProductDetail | null>(null)
const isFavorited = ref(false)
const loading = ref(false)

const productId = route.params.id as string

async function fetchDetail() {
  loading.value = true
  try {
    const res = await getProductDetail(productId)
    product.value = res.data
  } catch (e: any) {
    ElMessage.error(e.message || '获取产品详情失败')
    product.value = null
  } finally {
    loading.value = false
  }
}

async function fetchFavoriteStatus() {
  if (!userStore.isLoggedIn()) return
  try {
    const res = await checkFavorite(Number(productId), 'product')
    isFavorited.value = res.data?.isFavorited || false
  } catch {
    isFavorited.value = false
  }
}

async function toggleFavorite() {
  if (!userStore.isLoggedIn()) {
    ElMessage.warning('请先登录')
    return
  }
  try {
    if (isFavorited.value) {
      await removeFavorite({ targetId: Number(productId), targetType: 'product' })
      isFavorited.value = false
      ElMessage.success('已取消收藏')
    } else {
      await addFavorite({ targetId: Number(productId), targetType: 'product' })
      isFavorited.value = true
      ElMessage.success('收藏成功')
    }
  } catch (e: any) {
    ElMessage.error(e.message || '操作失败')
  }
}

function handleReserve() {
  if (!userStore.isLoggedIn()) {
    ElMessage.warning('请先登录后再预约')
    return
  }
  ElMessage.info('预约功能开发中，敬请期待')
}

function handleBuy() {
  if (!userStore.isLoggedIn()) {
    ElMessage.warning('请先登录后再购买')
    return
  }
  ElMessage.info('购买功能开发中，敬请期待')
}

onMounted(() => {
  fetchDetail()
  fetchFavoriteStatus()
})
</script>

<style scoped lang="scss">
.computing-power-detail-page {
  background: #f5f7fa;
  min-height: calc(100vh - 60px);
}

.detail-container {
  max-width: var(--max-width, 1200px);
  margin: 20px auto;
  padding: 0 20px;
  min-height: 300px;
}

.detail-card {
  background: #fff;
  border-radius: 8px;
  padding: 30px;
  margin-bottom: 20px;
  border: 1px solid #e4e7ed;
}

/* Product Header */
.product-header {
  margin-bottom: 24px;
  padding-bottom: 20px;
  border-bottom: 1px solid #f0f0f0;
}

.product-name {
  font-size: 24px;
  font-weight: bold;
  color: var(--color-text-primary, #303133);
  margin: 0 0 8px 0;
  line-height: 1.4;
}

.shop-name {
  font-size: 14px;
  color: var(--color-text-secondary, #909399);
  margin: 0;
}

/* Section Title */
.section-title {
  font-size: 16px;
  font-weight: 600;
  color: var(--color-text-primary, #303133);
  margin: 0 0 16px 0;
}

/* Spec Table */
.spec-section {
  margin-bottom: 24px;
}

.spec-table {
  display: grid;
  grid-template-columns: 1fr 1fr;
  gap: 0;
}

.spec-row {
  display: flex;
  align-items: center;
  padding: 12px 0;
  border-bottom: 1px solid #f0f0f0;
}

.spec-label {
  width: 100px;
  flex-shrink: 0;
  font-size: 14px;
  color: var(--color-text-regular, #606266);
}

.spec-value {
  font-size: 14px;
  color: var(--color-text-primary, #303133);
  font-weight: 500;
}

/* Pricing */
.pricing-section {
  margin-bottom: 24px;
  padding: 20px;
  background: #fff8f0;
  border-radius: 6px;
  border: 1px solid #ffe0b2;
}

.price-display {
  display: flex;
  align-items: baseline;
  gap: 12px;
}

.price-value {
  font-size: 36px;
  font-weight: bold;
  color: var(--color-price, #FF6600);
  line-height: 1;
}

.price-meta {
  font-size: 14px;
  color: var(--color-text-secondary, #909399);
}

/* Actions */
.action-section {
  display: flex;
  align-items: center;
  gap: 12px;
  margin-bottom: 24px;
  padding-bottom: 24px;
  border-bottom: 1px solid #f0f0f0;
}

/* Description */
.description-section {
  margin-top: 8px;
}

.description-content {
  font-size: 14px;
  color: var(--color-text-regular, #606266);
  line-height: 1.8;

  :deep(img) {
    max-width: 100%;
    height: auto;
  }
}

/* Provider Card */
.provider-card {
  background: #fff;
  border-radius: 8px;
  padding: 24px 30px;
  border: 1px solid #e4e7ed;
}

.provider-info {
  display: flex;
  flex-direction: column;
  gap: 0;
}

.provider-row {
  display: flex;
  align-items: center;
  padding: 12px 0;
  border-bottom: 1px solid #f0f0f0;

  &:last-child {
    border-bottom: none;
  }
}

.provider-label {
  width: 120px;
  flex-shrink: 0;
  font-size: 14px;
  color: var(--color-text-regular, #606266);
}

.provider-value {
  font-size: 14px;
  color: var(--color-text-primary, #303133);
  font-weight: 500;
}
</style>
