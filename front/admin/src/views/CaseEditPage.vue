<template>
  <div class="case-edit-page">
    <div class="page-header">
      <h2>{{ isEdit ? '编辑优秀案例' : '新增优秀案例' }}</h2>
    </div>

    <el-form
      ref="formRef"
      :model="form"
      :rules="rules"
      label-width="120px"
      class="edit-form"
    >
      <el-form-item label="标题" prop="title">
        <el-input v-model="form.title" placeholder="请输入案例标题" />
      </el-form-item>

      <el-form-item label="行业标签" prop="industryTag">
        <el-input v-model="form.industryTag" placeholder="请输入行业标签" />
      </el-form-item>

      <el-form-item label="企业名称" prop="enterpriseName">
        <el-input v-model="form.enterpriseName" placeholder="请输入企业名称" />
      </el-form-item>

      <el-form-item label="封面图片" prop="coverImage">
        <el-upload
          class="cover-uploader"
          :show-file-list="false"
          :http-request="handleCoverUpload"
          accept="image/*"
        >
          <img v-if="coverPreviewUrl" :src="coverPreviewUrl" class="cover-preview" />
          <el-icon v-else class="cover-uploader-icon"><Plus /></el-icon>
        </el-upload>
      </el-form-item>

      <el-form-item label="发布日期" prop="publishDate">
        <el-date-picker
          v-model="form.publishDate"
          type="date"
          placeholder="请选择发布日期"
          value-format="YYYY-MM-DD"
          style="width: 100%"
        />
      </el-form-item>

      <el-form-item label="内容" prop="content">
        <div style="border: 1px solid #ccc; width: 100%">
          <Toolbar
            :editor="editorRef"
            :defaultConfig="toolbarConfig"
            style="border-bottom: 1px solid #ccc"
          />
          <Editor
            v-model="form.content"
            :defaultConfig="editorConfig"
            style="height: 400px"
            @onCreated="handleCreated"
          />
        </div>
      </el-form-item>

      <el-form-item label="应用成效" prop="outcomes">
        <el-input
          v-model="form.outcomes"
          type="textarea"
          :rows="4"
          placeholder="请输入应用成效"
        />
      </el-form-item>

      <el-form-item>
        <el-button type="primary" :loading="saving" @click="handleSave">保存</el-button>
        <el-button @click="handleCancel">取消</el-button>
      </el-form-item>
    </el-form>
  </div>
</template>

<script setup lang="ts">
import { ref, reactive, shallowRef, onMounted, onBeforeUnmount, computed } from 'vue'
import { useRoute, useRouter } from 'vue-router'
import { ElMessage } from 'element-plus'
import { Plus } from '@element-plus/icons-vue'
import { Editor, Toolbar } from '@wangeditor/editor-for-vue'
import '@wangeditor/editor/dist/css/style.css'
import { createCase, updateCase, uploadFile } from '@/api'

const route = useRoute()
const router = useRouter()

const formRef = ref()
const saving = ref(false)

const isEdit = computed(() => !!route.params.id)

const form = reactive({
  title: '',
  industryTag: '',
  enterpriseName: '',
  coverImage: '',
  publishDate: '',
  content: '',
  outcomes: ''
})

const rules = {
  title: [{ required: true, message: '请输入标题', trigger: 'blur' }]
}

const coverPreviewUrl = computed(() => {
  if (form.coverImage) {
    return `/api/file/download/${form.coverImage}`
  }
  return ''
})

// Cover upload
async function handleCoverUpload(options: any) {
  try {
    const res = await uploadFile(options.file)
    form.coverImage = res.data.id
    ElMessage.success('封面上传成功')
  } catch {
    ElMessage.error('封面上传失败')
  }
}

// WangEditor
const editorRef = shallowRef()
const toolbarConfig = {}
const editorConfig = {
  placeholder: '请输入内容...',
  MENU_CONF: {
    uploadImage: {
      async customUpload(file: File, insertFn: Function) {
        const res = await uploadFile(file)
        insertFn(`/api/file/download/${res.data.id}`, res.data.fileName, '')
      }
    }
  }
}
const handleCreated = (editor: any) => {
  editorRef.value = editor
}
onBeforeUnmount(() => {
  editorRef.value?.destroy()
})

// Load detail for edit
async function loadDetail(id: string) {
  try {
    const { getAdminCaseById } = await import('@/api')
    const res = await getAdminCaseById(Number(id))
    const data = res.data
    if (data) {
      form.title = data.title || ''
      form.industryTag = data.industryTag || ''
      form.enterpriseName = data.enterpriseName || ''
      form.coverImage = data.coverImage || ''
      form.publishDate = data.publishDate || ''
      form.content = data.content || ''
      form.outcomes = data.outcomes || ''
    }
  } catch {
    ElMessage.error('加载案例详情失败')
  }
}

// Save
async function handleSave() {
  try {
    await formRef.value.validate()
  } catch {
    return
  }

  saving.value = true
  try {
    const payload = {
      title: form.title,
      industryTag: form.industryTag,
      enterpriseName: form.enterpriseName,
      coverImage: form.coverImage,
      publishDate: form.publishDate,
      content: form.content,
      outcomes: form.outcomes
    }

    if (isEdit.value) {
      await updateCase(route.params.id as string, payload)
      ElMessage.success('案例更新成功')
    } else {
      await createCase(payload)
      ElMessage.success('案例创建成功')
    }
    router.back()
  } catch {
    ElMessage.error('保存失败，请重试')
  } finally {
    saving.value = false
  }
}

function handleCancel() {
  router.back()
}

onMounted(() => {
  if (route.params.id) {
    loadDetail(route.params.id as string)
  }
})
</script>

<style scoped lang="scss">
.case-edit-page {
  padding: 20px;

  .page-header {
    margin-bottom: 24px;

    h2 {
      margin: 0;
      font-size: 20px;
      color: #303133;
    }
  }

  .edit-form {
    max-width: 900px;
    background: #fff;
    padding: 24px;
    border-radius: 4px;
  }

  .cover-uploader {
    :deep(.el-upload) {
      border: 1px dashed #d9d9d9;
      border-radius: 6px;
      cursor: pointer;
      position: relative;
      overflow: hidden;
      width: 178px;
      height: 178px;
      display: flex;
      align-items: center;
      justify-content: center;

      &:hover {
        border-color: #409eff;
      }
    }

    .cover-preview {
      width: 178px;
      height: 178px;
      object-fit: cover;
    }

    .cover-uploader-icon {
      font-size: 28px;
      color: #8c939d;
    }
  }
}
</style>
