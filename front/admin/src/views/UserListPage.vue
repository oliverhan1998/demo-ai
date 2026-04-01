<template>
  <div class="user-list-page">
    <!-- Search Bar -->
    <div class="search-bar">
      <el-input
        v-model="queryParams.keyword"
        placeholder="搜索用户名/手机号"
        clearable
        style="width: 240px"
        @keyup.enter="handleSearch"
      />
      <el-select v-model="queryParams.status" placeholder="状态" clearable style="width: 140px; margin-left: 12px">
        <el-option label="全部" value="" />
        <el-option label="正常" value="0" />
        <el-option label="禁用" value="1" />
      </el-select>
      <el-button type="primary" style="margin-left: 12px" @click="handleSearch">搜索</el-button>
    </div>

    <!-- Table -->
    <el-table :data="tableData" border stripe v-loading="loading" style="width: 100%">
      <el-table-column label="ID" prop="id" width="80" />
      <el-table-column label="用户名" prop="username" min-width="120" />
      <el-table-column label="手机号" prop="phone" min-width="130" />
      <el-table-column label="角色" prop="role" width="100" align="center">
        <template #default="{ row }">
          <el-tag :type="row.role === 'admin' ? 'danger' : 'info'" size="small">
            {{ row.role === 'admin' ? '管理员' : '用户' }}
          </el-tag>
        </template>
      </el-table-column>
      <el-table-column label="状态" prop="dataStatus" width="100" align="center">
        <template #default="{ row }">
          <el-tag :type="row.dataStatus === 0 ? 'success' : 'danger'" size="small">
            {{ row.dataStatus === 0 ? '正常' : '禁用' }}
          </el-tag>
        </template>
      </el-table-column>
      <el-table-column label="创建时间" prop="createTime" min-width="170" />
      <el-table-column label="操作" width="200" align="center" fixed="right">
        <template #default="{ row }">
          <el-switch
            :model-value="row.dataStatus === 0"
            active-text="启用"
            inactive-text="禁用"
            inline-prompt
            @change="(val: boolean) => handleToggleStatus(row, val)"
          />
          <el-button type="warning" link style="margin-left: 12px" @click="handleResetPassword(row)">
            重置密码
          </el-button>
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

    <!-- Reset Password Result Dialog -->
    <el-dialog v-model="resetDialogVisible" title="密码重置成功" width="400px" align-center>
      <div class="reset-result">
        <p>临时密码为：</p>
        <el-input :model-value="tempPassword" readonly>
          <template #append>
            <el-button @click="copyPassword">复制</el-button>
          </template>
        </el-input>
        <p class="reset-tip">请通知用户登录后及时修改密码。</p>
      </div>
      <template #footer>
        <el-button type="primary" @click="resetDialogVisible = false">确定</el-button>
      </template>
    </el-dialog>
  </div>
</template>

<script setup lang="ts">
import { ref, reactive, onMounted } from 'vue'
import { getUserList, updateUserStatus, resetUserPassword } from '@/api'
import { ElMessage, ElMessageBox } from 'element-plus'

interface UserItem {
  id: number
  username: string
  phone: string
  role: string
  dataStatus: number
  createTime: string
}

const loading = ref(false)
const tableData = ref<UserItem[]>([])
const total = ref(0)
const resetDialogVisible = ref(false)
const tempPassword = ref('')

const queryParams = reactive({
  keyword: '',
  status: '',
  pageNum: 1,
  pageSize: 10
})

const fetchData = async () => {
  loading.value = true
  try {
    const res = await getUserList(queryParams)
    tableData.value = res.data.records
    total.value = res.data.total
  } catch {
    ElMessage.error('获取用户列表失败')
  } finally {
    loading.value = false
  }
}

const handleSearch = () => {
  queryParams.pageNum = 1
  fetchData()
}

const handleSizeChange = () => {
  queryParams.pageNum = 1
  fetchData()
}

const handleToggleStatus = async (row: UserItem, enabled: boolean) => {
  const newStatus = enabled ? 0 : 1
  const action = enabled ? '启用' : '禁用'
  try {
    await ElMessageBox.confirm(`确定要${action}用户「${row.username}」吗？`, '提示', {
      confirmButtonText: '确定',
      cancelButtonText: '取消',
      type: 'warning'
    })
    await updateUserStatus(row.id, { dataStatus: newStatus })
    ElMessage.success(`${action}成功`)
    fetchData()
  } catch {
    // cancelled or error
  }
}

const handleResetPassword = async (row: UserItem) => {
  try {
    await ElMessageBox.confirm(`确定要重置用户「${row.username}」的密码吗？`, '提示', {
      confirmButtonText: '确定',
      cancelButtonText: '取消',
      type: 'warning'
    })
    const res = await resetUserPassword(row.id)
    tempPassword.value = res.data.tempPassword
    resetDialogVisible.value = true
  } catch {
    // cancelled or error
  }
}

const copyPassword = () => {
  navigator.clipboard.writeText(tempPassword.value).then(() => {
    ElMessage.success('已复制到剪贴板')
  })
}

onMounted(() => {
  fetchData()
})
</script>

<style scoped lang="scss">
.user-list-page {
  padding: 20px;
  background: #fff;
  border-radius: 8px;
}

.search-bar {
  display: flex;
  align-items: center;
  margin-bottom: 20px;
}

.pagination-wrapper {
  display: flex;
  justify-content: flex-end;
  margin-top: 20px;
}

.reset-result {
  text-align: center;

  p {
    margin: 8px 0;
  }

  .reset-tip {
    font-size: 13px;
    color: #909399;
    margin-top: 12px;
  }
}
</style>
