<template>
  <div class="partner-list-page">
    <!-- Search Bar -->
    <div class="search-bar">
      <el-input
        v-model="queryParams.keyword"
        placeholder="搜索企业名称/统一信用代码"
        clearable
        style="width: 280px"
        @keyup.enter="handleSearch"
      />
      <el-select v-model="queryParams.auditStatus" placeholder="审核状态" clearable style="width: 140px; margin-left: 12px">
        <el-option label="全部" value="" />
        <el-option label="待审核" value="0" />
        <el-option label="已通过" value="2" />
        <el-option label="已驳回" value="1" />
      </el-select>
      <el-select v-model="queryParams.partnerType" placeholder="合作类型" clearable style="width: 140px; margin-left: 12px">
        <el-option v-for="pt in partnerTypes" :key="pt.value" :label="pt.label" :value="pt.value" />
      </el-select>
      <el-button type="primary" style="margin-left: 12px" @click="handleSearch">搜索</el-button>
      <el-button style="margin-left: 8px" @click="handleReset">重置</el-button>
    </div>

    <!-- Table -->
    <el-table :data="tableData" border stripe v-loading="loading" style="width: 100%">
      <el-table-column label="ID" prop="id" width="70" />
      <el-table-column label="企业名称" prop="unitName" min-width="200" show-overflow-tooltip />
      <el-table-column label="统一信用代码" prop="uniformCode" min-width="200" />
      <el-table-column label="合作类型" prop="partnerType" min-width="120" />
      <el-table-column label="审核状态" width="110" align="center">
        <template #default="{ row }">
          <el-tag :type="auditStatusTag(row.auditStatus)" size="small">
            {{ auditStatusLabel(row.auditStatus) }}
          </el-tag>
        </template>
      </el-table-column>
      <el-table-column label="申请时间" prop="createTime" min-width="170" />
      <el-table-column label="操作" width="160" align="center" fixed="right">
        <template #default="{ row }">
          <el-button type="primary" link @click="handleViewDetail(row)">查看详情</el-button>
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
import { getAdminPartnerList, deletePartner } from '@/api'
import { ElMessage, ElMessageBox } from 'element-plus'

interface PartnerItem {
  id: number
  unitName: string
  uniformCode: string
  partnerType: string
  auditStatus: number
  createTime: string
}

interface TypeOption {
  value: string
  label: string
}

const router = useRouter()
const loading = ref(false)
const tableData = ref<PartnerItem[]>([])
const total = ref(0)

const partnerTypes = ref<TypeOption[]>([
  { value: '算力供应', label: '算力供应' },
  { value: '算力需求', label: '算力需求' },
  { value: '技术服务', label: '技术服务' },
  { value: '其他', label: '其他' }
])

const queryParams = reactive({
  keyword: '',
  auditStatus: '' as string | number,
  partnerType: '',
  pageNum: 1,
  pageSize: 10
})

const auditStatusLabel = (status: number) => {
  const map: Record<number, string> = { 0: '待审核', 1: '已驳回', 2: '已通过' }
  return map[status] ?? '未知'
}

const auditStatusTag = (status: number) => {
  const map: Record<number, string> = { 0: 'warning', 1: 'danger', 2: 'success' }
  return (map[status] ?? 'info') as 'warning' | 'danger' | 'success' | 'info'
}

const fetchData = async () => {
  loading.value = true
  try {
    const res = await getAdminPartnerList(queryParams)
    tableData.value = res.data.records
    total.value = res.data.total
  } catch {
    ElMessage.error('获取合作伙伴列表失败')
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
  queryParams.auditStatus = ''
  queryParams.partnerType = ''
  queryParams.pageNum = 1
  fetchData()
}

const handleSizeChange = () => {
  queryParams.pageNum = 1
  fetchData()
}

const handleViewDetail = (row: PartnerItem) => {
  router.push(`/admin/partner/detail/${row.id}`)
}

const handleDelete = async (row: PartnerItem) => {
  try {
    await ElMessageBox.confirm(`确定要删除合作伙伴「${row.unitName}」吗？此操作不可恢复。`, '警告', {
      confirmButtonText: '确定',
      cancelButtonText: '取消',
      type: 'error'
    })
    await deletePartner(row.id)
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
.partner-list-page {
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
</style>
