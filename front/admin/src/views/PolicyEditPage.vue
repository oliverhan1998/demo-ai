<template>
  <div class="policy-edit-page">
    <div class="page-header">
      <h2>{{ isEdit ? '编辑政策' : '新增政策' }}</h2>
    </div>

    <el-form
      ref="formRef"
      :model="form"
      :rules="rules"
      label-width="120px"
      class="edit-form"
    >
      <el-form-item label="标题" prop="title">
        <el-input v-model="form.title" placeholder="请输入政策标题" />
      </el-form-item>

      <el-form-item label="文号" prop="docNo">
        <el-input v-model="form.docNo" placeholder="请输入文号" />
      </el-form-item>

      <el-form-item label="发布机构" prop="issuedBy">
        <el-input v-model="form.issuedBy" placeholder="请输入发布机构" />
      </el-form-item>

      <el-form-item label="分类" prop="categoryId">
        <el-cascader
          v-model="form.categoryId"
          :options="categoryOptions"
          :props="cascaderProps"
          placeholder="请选择政策分类"
          clearable
          style="width: 100%"
        />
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

      <el-form-item label="附件" prop="attachments">
        <el-upload
          :file-list="attachmentFileList"
          :http-request="handleAttachmentUpload"
          :on-remove="handleAttachmentRemove"
          multiple
        >
          <el-button type="primary" plain>上传附件</el-button>
          <template #tip>
            <div class="el-upload__tip">支持上传多个附件文件</div>
          </template>
        </el-upload>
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
import { Editor, Toolbar } from '@wangeditor/editor-for-vue'
import '@wangeditor/editor/dist/css/style.css'
import {
  getAdminPolicyList,
  createPolicy,
  updatePolicy,
  getCategoryTree,
  uploadFile
} from '@/api'

const route = useRoute()
const router = useRouter()

const formRef = ref()
const saving = ref(false)

const isEdit = computed(() => !!route.params.id)

const form = reactive({
  title: '',
  docNo: '',
  issuedBy: '',
  categoryId: null as any,
  publishDate: '',
  content: '',
  attachmentFileIds: [] as string[]
})

const rules = {
  title: [{ required: true, message: '请输入标题', trigger: 'blur' }]
}

const cascaderProps = { value: 'id', label: 'categoryName', children: 'children', checkStrictly: true, emitPath: false }
const categoryOptions = ref<any[]>([])

// Attachment management
const attachmentFileList = ref<any[]>([])

async function handleAttachmentUpload(options: any) {
  try {
    const res = await uploadFile(options.file)
    const fileData = res.data
    form.attachmentFileIds.push(fileData.id)
    attachmentFileList.value.push({
      name: fileData.fileName,
      url: `/api/file/download/${fileData.id}`,
      uid: fileData.id,
      fileId: fileData.id
    })
    ElMessage.success('附件上传成功')
  } catch {
    ElMessage.error('附件上传失败')
  }
}

function handleAttachmentRemove(file: any) {
  const fileId = file.fileId || file.uid
  const index = form.attachmentFileIds.indexOf(fileId)
  if (index > -1) {
    form.attachmentFileIds.splice(index, 1)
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

// Load categories
async function loadCategories() {
  try {
    const res = await getCategoryTree('policy')
    categoryOptions.value = res.data || []
  } catch {
    console.error('加载分类数据失败')
  }
}

// Load detail for edit
async function loadDetail(id: string) {
  try {
    const res = await getAdminPolicyList({ id, pageNum: 1, pageSize: 1 })
    const list = res.data?.records || []
    if (list.length > 0) {
      const data = list[0]
      form.title = data.title || ''
      form.docNo = data.docNo || ''
      form.issuedBy = data.issuedBy || ''
      form.categoryId = data.categoryId || null
      form.publishDate = data.publishDate || ''
      form.content = data.content || ''

      // Restore attachments
      if (data.attachments && data.attachments.length > 0) {
        form.attachmentFileIds = data.attachments.map((a: any) => a.fileId)
        attachmentFileList.value = data.attachments.map((a: any) => ({
          name: a.fileName,
          url: `/api/file/download/${a.fileId}`,
          uid: a.fileId,
          fileId: a.fileId
        }))
      }
    }
  } catch {
    ElMessage.error('加载政策详情失败')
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
      docNo: form.docNo,
      issuedBy: form.issuedBy,
      categoryId: form.categoryId,
      publishDate: form.publishDate,
      content: form.content,
      attachmentFileIds: form.attachmentFileIds
    }

    if (isEdit.value) {
      await updatePolicy(route.params.id as string, payload)
      ElMessage.success('政策更新成功')
    } else {
      await createPolicy(payload)
      ElMessage.success('政策创建成功')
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
  loadCategories()
  if (route.params.id) {
    loadDetail(route.params.id as string)
  }
})
</script>

<style scoped lang="scss">
.policy-edit-page {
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
}
</style>
