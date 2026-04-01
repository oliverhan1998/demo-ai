<template>
  <div class="banner-list-page">
    <!-- Top Bar -->
    <div class="search-bar">
      <div style="flex: 1" />
      <el-button type="primary" @click="handleAdd">新增轮播图</el-button>
    </div>

    <!-- Table -->
    <el-table :data="tableData" border stripe v-loading="loading" style="width: 100%">
      <el-table-column label="ID" prop="id" width="70" />
      <el-table-column label="标题" prop="title" min-width="200" show-overflow-tooltip />
      <el-table-column label="图片预览" width="160" align="center">
        <template #default="{ row }">
          <el-image
            v-if="row.imageFileId"
            :src="`/api/file/download/${row.imageFileId}`"
            :preview-src-list="[`/api/file/download/${row.imageFileId}`]"
            fit="cover"
            style="width: 120px; height: 60px; border-radius: 4px"
            preview-teleported
          />
          <span v-else class="no-image">暂无图片</span>
        </template>
      </el-table-column>
      <el-table-column label="链接" prop="linkUrl" min-width="200" show-overflow-tooltip />
      <el-table-column label="排序" prop="sortOrder" width="80" align="center" />
      <el-table-column label="操作" width="160" align="center" fixed="right">
        <template #default="{ row }">
          <el-button type="primary" link @click="handleEdit(row)">编辑</el-button>
          <el-button type="danger" link @click="handleDelete(row)">删除</el-button>
        </template>
      </el-table-column>
    </el-table>

    <!-- Edit Dialog -->
    <el-dialog
      v-model="dialogVisible"
      :title="editingId ? '编辑轮播图' : '新增轮播图'"
      width="600px"
      destroy-on-close
    >
      <el-form ref="formRef" :model="formData" :rules="formRules" label-width="80px">
        <el-form-item label="标题" prop="title">
          <el-input v-model="formData.title" placeholder="请输入轮播图标题" maxlength="100" />
        </el-form-item>
        <el-form-item label="图片" prop="imageFileId">
          <el-upload
            class="banner-uploader"
            action="/api/file/upload"
            :show-file-list="false"
            :on-success="handleUploadSuccess"
            :before-upload="beforeUpload"
            accept="image/*"
          >
            <el-image
              v-if="formData.imageFileId"
              :src="`/api/file/download/${formData.imageFileId}`"
              fit="cover"
              style="width: 320px; height: 120px; border-radius: 4px"
            />
            <div v-else class="upload-placeholder">
              <el-icon :size="28"><Plus /></el-icon>
              <span>点击上传图片</span>
            </div>
          </el-upload>
        </el-form-item>
        <el-form-item label="链接" prop="linkUrl">
          <el-input v-model="formData.linkUrl" placeholder="请输入跳转链接 URL" />
        </el-form-item>
        <el-form-item label="排序" prop="sortOrder">
          <el-input-number v-model="formData.sortOrder" :min="0" controls-position="right" />
        </el-form-item>
      </el-form>
      <template #footer>
        <el-button @click="dialogVisible = false">取消</el-button>
        <el-button type="primary" :loading="submitLoading" @click="handleSubmit">确定</el-button>
      </template>
    </el-dialog>
  </div>
</template>

<script setup lang="ts">
import { ref, reactive, onMounted } from 'vue'
import { Plus } from '@element-plus/icons-vue'
import { getAdminBannerList, createBanner, updateBanner, deleteBanner } from '@/api'
import { ElMessage, ElMessageBox } from 'element-plus'
import type { FormInstance, FormRules, UploadProps } from 'element-plus'

interface BannerItem {
  id: number
  title: string
  imageFileId: number | string
  linkUrl: string
  sortOrder: number
}

const loading = ref(false)
const tableData = ref<BannerItem[]>([])
const dialogVisible = ref(false)
const submitLoading = ref(false)
const editingId = ref<number | null>(null)
const formRef = ref<FormInstance>()

const formData = reactive({
  title: '',
  imageFileId: '' as string | number,
  linkUrl: '',
  sortOrder: 0
})

const formRules: FormRules = {
  title: [{ required: true, message: '请输入标题', trigger: 'blur' }],
  imageFileId: [{ required: true, message: '请上传图片', trigger: 'change' }]
}

const fetchData = async () => {
  loading.value = true
  try {
    const res = await getAdminBannerList()
    tableData.value = res.data || []
  } catch {
    ElMessage.error('获取轮播图列表失败')
  } finally {
    loading.value = false
  }
}

const resetForm = () => {
  formData.title = ''
  formData.imageFileId = ''
  formData.linkUrl = ''
  formData.sortOrder = 0
  editingId.value = null
}

const handleAdd = () => {
  resetForm()
  dialogVisible.value = true
}

const handleEdit = (row: BannerItem) => {
  editingId.value = row.id
  formData.title = row.title
  formData.imageFileId = row.imageFileId
  formData.linkUrl = row.linkUrl
  formData.sortOrder = row.sortOrder
  dialogVisible.value = true
}

const beforeUpload: UploadProps['beforeUpload'] = (file) => {
  const isImage = file.type.startsWith('image/')
  const isLt5M = file.size / 1024 / 1024 < 5
  if (!isImage) {
    ElMessage.error('只能上传图片文件')
    return false
  }
  if (!isLt5M) {
    ElMessage.error('图片大小不能超过 5MB')
    return false
  }
  return true
}

const handleUploadSuccess: UploadProps['onSuccess'] = (response) => {
  if (response?.data?.fileId) {
    formData.imageFileId = response.data.fileId
  }
}

const handleSubmit = async () => {
  if (!formRef.value) return
  await formRef.value.validate(async (valid) => {
    if (!valid) return
    submitLoading.value = true
    try {
      const data = { ...formData }
      if (editingId.value) {
        await updateBanner(editingId.value, data)
        ElMessage.success('更新成功')
      } else {
        await createBanner(data)
        ElMessage.success('创建成功')
      }
      dialogVisible.value = false
      fetchData()
    } catch {
      ElMessage.error('操作失败')
    } finally {
      submitLoading.value = false
    }
  })
}

const handleDelete = async (row: BannerItem) => {
  try {
    await ElMessageBox.confirm(`确定要删除轮播图「${row.title}」吗？`, '警告', {
      confirmButtonText: '确定',
      cancelButtonText: '取消',
      type: 'error'
    })
    await deleteBanner(row.id)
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
.banner-list-page {
  padding: 20px;
  background: #fff;
  border-radius: 8px;
}

.search-bar {
  display: flex;
  align-items: center;
  margin-bottom: 20px;
}

.no-image {
  color: #c0c4cc;
  font-size: 13px;
}

.banner-uploader {
  .upload-placeholder {
    width: 320px;
    height: 120px;
    border: 1px dashed #d9d9d9;
    border-radius: 4px;
    display: flex;
    flex-direction: column;
    align-items: center;
    justify-content: center;
    color: #909399;
    cursor: pointer;
    transition: border-color 0.3s;

    &:hover {
      border-color: #409eff;
      color: #409eff;
    }

    span {
      font-size: 13px;
      margin-top: 6px;
    }
  }
}
</style>
