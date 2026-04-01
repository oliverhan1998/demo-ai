<template>
  <div class="policy-list-page">
    <!-- Search Bar -->
    <div class="search-bar">
      <el-input
        v-model="queryParams.keyword"
        placeholder="搜索政策标题/文号"
        clearable
        style="width: 260px"
        @keyup.enter="handleSearch"
      />
      <el-select v-model="queryParams.categoryId" placeholder="政策分类" clearable style="width: 160px; margin-left: 12px">
        <el-option v-for="cat in categories" :key="cat.id" :label="cat.label" :value="cat.id" />
      </el-select>
      <el-button type="primary" style="margin-left: 12px" @click="handleSearch">搜索</el-button>
      <el-button style="margin-left: 8px" @click="handleReset">重置</el-button>
      <div style="flex: 1" />
      <el-button type="primary" @click="handleAdd">新增政策</el-button>
    </div>

    <!-- Table -->
    <el-table :data="tableData" border stripe v-loading="loading" style="width: 100%">
      <el-table-column label="ID" prop="id" width="70" />
      <el-table-column label="标题" prop="title" min-width="250" show-overflow-tooltip />
      <el-table-column label="文号" prop="docNo" min-width="160" show-overflow-tooltip />
      <el-table-column label="发布机构" prop="issuedBy" min-width="150" show-overflow-tooltip />
      <el-table-column label="发布日期" prop="publishDate" width="120" />
      <el-table-column label="操作" width="160" align="center" fixed="right">
        <template #default="{ row }">
          <el-button type="primary" link @click="handleEdit(row)">编辑</el-button>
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
import { getAdminPolicyList, deletePolicy } from '@/api'
import { ElMessage, ElMessageBox } from 'element-plus'

interface PolicyItem {
  id: number
  title: string
  docNo: string
  issuedBy: string
  publishDate: string
}

interface CategoryOption {
  id: number | string
  label: string
}

const router = useRouter()
const loading = ref(false)
const tableData = ref<PolicyItem[]>([])
const total = ref(0)
const categories = ref<CategoryOption[]>([])

const queryParams = reactive({
  keyword: '',
  categoryId: '' as string | number,
  pageNum: 1,
  pageSize: 10
})

const fetchData = async () => {
  loading.value = true
  try {
    const res = await getAdminPolicyList(queryParams)
    tableData.value = res.data.records
    total.value = res.data.total
  } catch {
    ElMessage.error('获取政策列表失败')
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
  queryParams.pageNum = 1
  fetchData()
}

const handleSizeChange = () => {
  queryParams.pageNum = 1
  fetchData()
}

const handleAdd = () => {
  router.push('/admin/content/policy/edit')
}

const handleEdit = (row: PolicyItem) => {
  router.push(`/admin/content/policy/edit/${row.id}`)
}

const handleDelete = async (row: PolicyItem) => {
  try {
    await ElMessageBox.confirm(`确定要删除政策「${row.title}」吗？此操作不可恢复。`, '警告', {
      confirmButtonText: '确定',
      cancelButtonText: '取消',
      type: 'error'
    })
    await deletePolicy(row.id)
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
.policy-list-page {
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
