<template>
  <div class="interact-list-page">
    <!-- Search Bar -->
    <div class="search-bar">
      <el-input
        v-model="queryParams.keyword"
        placeholder="搜索标题/内容"
        clearable
        style="width: 240px"
        @keyup.enter="handleSearch"
      />
      <el-select v-model="queryParams.hasReply" placeholder="回复状态" clearable style="width: 140px; margin-left: 12px">
        <el-option label="全部" value="" />
        <el-option label="已回复" value="1" />
        <el-option label="未回复" value="0" />
      </el-select>
      <el-button type="primary" style="margin-left: 12px" @click="handleSearch">搜索</el-button>
      <el-button style="margin-left: 8px" @click="handleReset">重置</el-button>
    </div>

    <!-- Table -->
    <el-table :data="tableData" border stripe v-loading="loading" style="width: 100%">
      <el-table-column label="ID" prop="id" width="70" />
      <el-table-column label="标题" prop="title" min-width="180" show-overflow-tooltip />
      <el-table-column label="内容" prop="content" min-width="220" show-overflow-tooltip />
      <el-table-column label="提问者" prop="authorName" width="120" />
      <el-table-column label="回复状态" width="100" align="center">
        <template #default="{ row }">
          <el-tag :type="row.replyContent ? 'success' : 'warning'" size="small">
            {{ row.replyContent ? '已回复' : '未回复' }}
          </el-tag>
        </template>
      </el-table-column>
      <el-table-column label="时间" prop="createTime" min-width="170" />
      <el-table-column label="操作" width="160" align="center" fixed="right">
        <template #default="{ row }">
          <el-button type="primary" link @click="handleReply(row)">回复</el-button>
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

    <!-- Reply Dialog -->
    <el-dialog v-model="replyDialogVisible" title="回复留言" width="600px" destroy-on-close>
      <div class="reply-dialog-content">
        <div class="original-question">
          <h4>原始提问</h4>
          <div class="question-title">{{ currentRow?.title }}</div>
          <div class="question-content">{{ currentRow?.content }}</div>
          <div class="question-meta">
            <span>提问者：{{ currentRow?.authorName }}</span>
            <span style="margin-left: 20px">时间：{{ currentRow?.createTime }}</span>
          </div>
        </div>
        <el-divider />
        <div class="reply-form">
          <h4>回复内容</h4>
          <el-input
            v-model="replyContent"
            type="textarea"
            :rows="5"
            placeholder="请输入回复内容"
            maxlength="2000"
            show-word-limit
          />
        </div>
      </div>
      <template #footer>
        <el-button @click="replyDialogVisible = false">取消</el-button>
        <el-button type="primary" :loading="replyLoading" @click="submitReply">提交回复</el-button>
      </template>
    </el-dialog>
  </div>
</template>

<script setup lang="ts">
import { ref, reactive, onMounted } from 'vue'
import { getAdminInteractList, replyInteract, deleteInteract } from '@/api'
import { ElMessage, ElMessageBox } from 'element-plus'

interface InteractItem {
  id: number
  title: string
  content: string
  authorName: string
  replyContent: string | null
  replyBy: string | null
  replyTime: string | null
  createTime: string
}

const loading = ref(false)
const tableData = ref<InteractItem[]>([])
const total = ref(0)
const replyDialogVisible = ref(false)
const replyLoading = ref(false)
const replyContent = ref('')
const currentRow = ref<InteractItem | null>(null)

const queryParams = reactive({
  keyword: '',
  hasReply: '',
  pageNum: 1,
  pageSize: 10
})

const fetchData = async () => {
  loading.value = true
  try {
    const res = await getAdminInteractList(queryParams)
    tableData.value = res.data.records
    total.value = res.data.total
  } catch {
    ElMessage.error('获取互动交流列表失败')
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
  queryParams.hasReply = ''
  queryParams.pageNum = 1
  fetchData()
}

const handleSizeChange = () => {
  queryParams.pageNum = 1
  fetchData()
}

const handleReply = (row: InteractItem) => {
  currentRow.value = row
  replyContent.value = row.replyContent || ''
  replyDialogVisible.value = true
}

const submitReply = async () => {
  if (!replyContent.value.trim()) {
    ElMessage.warning('请输入回复内容')
    return
  }
  replyLoading.value = true
  try {
    await replyInteract(currentRow.value!.id, { replyContent: replyContent.value })
    ElMessage.success('回复成功')
    replyDialogVisible.value = false
    fetchData()
  } catch {
    ElMessage.error('回复失败')
  } finally {
    replyLoading.value = false
  }
}

const handleDelete = async (row: InteractItem) => {
  try {
    await ElMessageBox.confirm(`确定要删除该留言吗？此操作不可恢复。`, '警告', {
      confirmButtonText: '确定',
      cancelButtonText: '取消',
      type: 'error'
    })
    await deleteInteract(row.id)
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
.interact-list-page {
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

.reply-dialog-content {
  .original-question {
    h4 {
      margin: 0 0 8px 0;
      font-size: 14px;
      color: #303133;
    }

    .question-title {
      font-size: 15px;
      font-weight: 600;
      color: #303133;
      margin-bottom: 8px;
    }

    .question-content {
      font-size: 14px;
      color: #606266;
      line-height: 1.6;
      background: #f5f7fa;
      padding: 12px;
      border-radius: 4px;
      margin-bottom: 8px;
    }

    .question-meta {
      font-size: 13px;
      color: #909399;
    }
  }

  .reply-form {
    h4 {
      margin: 0 0 8px 0;
      font-size: 14px;
      color: #303133;
    }
  }
}
</style>
