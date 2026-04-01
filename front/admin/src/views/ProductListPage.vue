<template>
  <div class="product-list-page">
    <!-- Search Bar -->
    <div class="search-bar">
      <el-input
        v-model="queryParams.keyword"
        placeholder="搜索产品名称/供应商"
        clearable
        style="width: 240px"
        @keyup.enter="handleSearch"
      />
      <el-select v-model="queryParams.categoryId" placeholder="产品分类" clearable style="width: 160px; margin-left: 12px">
        <el-option v-for="cat in categories" :key="cat.id" :label="cat.categoryName" :value="cat.id" />
      </el-select>
      <el-select v-model="queryParams.status" placeholder="状态" clearable style="width: 140px; margin-left: 12px">
        <el-option label="全部" :value="null" />
        <el-option label="上架" :value="0" />
        <el-option label="下架" :value="1" />
      </el-select>
      <el-button type="primary" style="margin-left: 12px" @click="handleSearch">搜索</el-button>
      <el-button style="margin-left: 8px" @click="handleReset">重置</el-button>
      <div style="flex: 1" />
      <el-button type="primary" @click="handleAdd">新增产品</el-button>
    </div>

    <!-- Table -->
    <el-table :data="tableData" border stripe v-loading="loading" style="width: 100%">
      <el-table-column label="ID" prop="id" width="70" />
      <el-table-column label="产品名称" prop="productName" min-width="180" show-overflow-tooltip />
      <el-table-column label="供应商" prop="shopName" min-width="140" show-overflow-tooltip />
      <el-table-column label="价格" width="140" align="right">
        <template #default="{ row }">
          <span class="price-text">{{ row.price }}</span>
          <span class="price-unit">{{ row.priceUnit || '元' }}/{{ billingLabel(row.billingType) }}</span>
        </template>
      </el-table-column>
      <el-table-column label="GPU型号" prop="gpuModel" min-width="130" show-overflow-tooltip />
      <el-table-column label="库存" prop="inventory" width="80" align="center" />
      <el-table-column label="销量" prop="salesCount" width="80" align="center" />
      <el-table-column label="状态" width="90" align="center">
        <template #default="{ row }">
          <el-tag :type="row.dataStatus === 0 ? 'success' : 'info'" size="small">
            {{ row.dataStatus === 0 ? '上架' : '下架' }}
          </el-tag>
        </template>
      </el-table-column>
      <el-table-column label="创建时间" prop="createTime" min-width="170" />
      <el-table-column label="操作" width="200" align="center" fixed="right">
        <template #default="{ row }">
          <el-button type="primary" link @click="handleEdit(row)">编辑</el-button>
          <el-button
            :type="row.dataStatus === 0 ? 'warning' : 'success'"
            link
            @click="handleToggleStatus(row)"
          >
            {{ row.dataStatus === 0 ? '下架' : '上架' }}
          </el-button>
          <el-button type="danger" link @click="handleDelete(row)">删除</el-button>
        </template>
      </el-table-column>
    </el-table>

    <!-- Pagination -->
    <div class="pagination-wrapper">
      <el-pagination
        v-model:current-page="queryParams.pageNum"
        v-model:page-size="queryParams.pageSize"
        :total="total"
        :page-sizes="[10, 20, 50]"
        layout="total, sizes, prev, pager, next, jumper"
        background
        @current-change="fetchData"
        @size-change="handleSizeChange"
      />
    </div>
  </div>
</template>

<script setup lang="ts">
import { ref, reactive, onMounted } from 'vue'
import { useRouter } from 'vue-router'
import { getAdminProductList, deleteProduct, updateProductStatus } from '@/api'
import { ElMessage, ElMessageBox } from 'element-plus'

interface ProductItem {
  id: number
  productName: string
  shopName: string
  price: number
  priceUnit: string
  billingType: string
  gpuModel: string
  inventory: number
  salesCount: number
  dataStatus: number
  createTime: string
}

interface CategoryOption {
  id: number | string
  categoryName: string
}

const router = useRouter()
const loading = ref(false)
const tableData = ref<ProductItem[]>([])
const total = ref(0)
const categories = ref<CategoryOption[]>([])

const queryParams = reactive({
  keyword: '',
  categoryId: '' as string | number,
  status: null as number | null,
  pageNum: 1,
  pageSize: 10
})

const billingLabel = (type: string) => {
  const map: Record<string, string> = { hourly: '时', daily: '天', monthly: '月' }
  return map[type] || type || '月'
}

const fetchData = async () => {
  loading.value = true
  try {
    const res = await getAdminProductList(queryParams)
    tableData.value = res.data.records
    total.value = res.data.total
  } catch {
    ElMessage.error('获取产品列表失败')
  } finally {
    loading.value = false
  }
}

const handleSearch = () => {
  queryParams.pageNum = 1
  fetchData()
}

const handleReset = () => {
  queryParams.keyword = ''
  queryParams.categoryId = ''
  queryParams.status = null
  queryParams.pageNum = 1
  fetchData()
}

const handleSizeChange = () => {
  queryParams.pageNum = 1
  fetchData()
}

const handleAdd = () => {
  router.push('/admin/product/edit')
}

const handleEdit = (row: ProductItem) => {
  router.push(`/admin/product/edit/${row.id}`)
}

const handleToggleStatus = async (row: ProductItem) => {
  const newStatus = row.dataStatus === 0 ? 1 : 0
  const action = row.dataStatus === 0 ? '下架' : '上架'
  try {
    await ElMessageBox.confirm(`确定要${action}产品「${row.productName}」吗？`, '提示', {
      confirmButtonText: '确定',
      cancelButtonText: '取消',
      type: 'warning'
    })
    await updateProductStatus(row.id, { dataStatus: newStatus })
    ElMessage.success(`${action}成功`)
    fetchData()
  } catch {
    // cancelled
  }
}

const handleDelete = async (row: ProductItem) => {
  try {
    await ElMessageBox.confirm(`确定要删除产品「${row.productName}」吗？此操作不可恢复。`, '警告', {
      confirmButtonText: '确定',
      cancelButtonText: '取消',
      type: 'error'
    })
    await deleteProduct(row.id)
    ElMessage.success('删除成功')
    fetchData()
  } catch {
    // cancelled
  }
}

onMounted(() => {
  fetchData()
})
</script>

<style scoped lang="scss">
.product-list-page {
  padding: 20px;
  background: #fff;
  border-radius: 8px;
}

.search-bar {
  display: flex;
  align-items: center;
  flex-wrap: wrap;
  margin-bottom: 20px;
}

.pagination-wrapper {
  display: flex;
  justify-content: flex-end;
  margin-top: 20px;
}

.price-text {
  font-weight: bold;
  color: #ff6600;
  font-size: 15px;
}

.price-unit {
  color: #909399;
  font-size: 12px;
  margin-left: 2px;
}
</style>
