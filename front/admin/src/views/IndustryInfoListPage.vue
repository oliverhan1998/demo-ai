<template>
  <div class="industry-info-list-page">
    <!-- Search Bar -->
    <div class="search-bar">
      <el-input
        v-model="queryParams.keyword"
        placeholder="搜索资讯标题"
        clearable
        style="width: 240px"
        @keyup.enter="handleSearch"
      />
      <el-select v-model="queryParams.status" placeholder="发布状态" clearable style="width: 140px; margin-left: 12px">
        <el-option label="全部" value="" />
        <el-option label="已发布" value="1" />
        <el-option label="未发布" value="0" />
      </el-select>
      <el-button type="primary" style="margin-left: 12px" @click="handleSearch">搜索</el-button>
      <el-button style="margin-left: 8px" @click="handleReset">重置</el-button>
      <div style="flex: 1" />
      <el-button type="primary" @click="handleAdd">新增行业资讯</el-button>
    </div>

    <!-- Table -->
    <el-table :data="tableData" border stripe v-loading="loading" style="width: 100%">
      <el-table-column label="ID" prop="id" width="70" />
      <el-table-column label="标题" prop="title" min-width="250" show-overflow-tooltip />
      <el-table-column label="摘要" prop="summary" min-width="200" show-overflow-tooltip />
      <el-table-column label="发布日期" prop="publishDate" width="120" />
      <el-table-column label="发布状态" width="100" align="center">
        <template #default="{ row }">
          <el-tag :type="row.published ? 'success' : 'info'" size="small">
            {{ row.published ? '已发布' : '未发布' }}
          </el-tag>
        </template>
      </el-table-column>
      <el-table-column label="操作" width="220" align="center" fixed="right">
        <template #default="{ row }">
          <el-button type="primary" link @click="handleEdit(row)">编辑</el-button>
          <el-button
            :type="row.published ? 'warning' : 'success'"
            link
            @click="handleTogglePublish(row)"
          >
            {{ row.published ? '撤回' : '发布' }}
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
import { getAdminNewsList, deleteNews, publishNews } from '@/api'
import { ElMessage, ElMessageBox } from 'element-plus'

interface IndustryInfoItem {
  id: number
  title: string
  summary: string
  publishDate: string
  published: boolean
}

const router = useRouter()
const loading = ref(false)
const tableData = ref<IndustryInfoItem[]>([])
const total = ref(0)

const queryParams = reactive({
  keyword: '',
  status: '',
  category: 'industry',
  pageNum: 1,
  pageSize: 10
})

const fetchData = async () => {
  loading.value = true
  try {
    const res = await getAdminNewsList(queryParams)
    tableData.value = res.data.records
    total.value = res.data.total
  } catch {
    ElMessage.error('获取行业资讯列表失败')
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
  queryParams.status = ''
  queryParams.pageNum = 1
  fetchData()
}

const handleSizeChange = () => {
  queryParams.pageNum = 1
  fetchData()
}

const handleAdd = () => {
  router.push('/admin/content/industry-info/edit')
}

const handleEdit = (row: IndustryInfoItem) => {
  router.push(`/admin/content/industry-info/edit/${row.id}`)
}

const handleTogglePublish = async (row: IndustryInfoItem) => {
  const action = row.published ? '撤回' : '发布'
  try {
    await ElMessageBox.confirm(`确定要${action}资讯「${row.title}」吗？`, '提示', {
      confirmButtonText: '确定',
      cancelButtonText: '取消',
      type: 'warning'
    })
    await publishNews(row.id, { published: !row.published })
    ElMessage.success(`${action}成功`)
    fetchData()
  } catch {
    // cancelled
  }
}

const handleDelete = async (row: IndustryInfoItem) => {
  try {
    await ElMessageBox.confirm(`确定要删除资讯「${row.title}」吗？此操作不可恢复。`, '警告', {
      confirmButtonText: '确定',
      cancelButtonText: '取消',
      type: 'error'
    })
    await deleteNews(row.id)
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
.industry-info-list-page {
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
