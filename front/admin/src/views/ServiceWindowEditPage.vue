<template>
  <div class="service-window-edit-page">
    <div class="page-header">
      <h2>{{ isEdit ? '编辑办事窗口' : '新增办事窗口' }}</h2>
    </div>

    <el-form
      ref="formRef"
      :model="form"
      :rules="rules"
      label-width="120px"
      class="edit-form"
    >
      <el-form-item label="标题" prop="title">
        <el-input v-model="form.title" placeholder="请输入标题" />
      </el-form-item>

      <el-form-item label="分类" prop="categoryId">
        <el-cascader
          v-model="form.categoryId"
          :options="categoryOptions"
          :props="cascaderProps"
          placeholder="请选择分类"
          clearable
          style="width: 100%"
        />
      </el-form-item>

      <!-- Process Steps -->
      <el-form-item label="流程步骤">
        <div class="steps-list">
          <div
            v-for="(step, index) in form.processSteps"
            :key="index"
            class="step-item"
          >
            <div class="step-header">
              <span class="step-no">步骤 {{ index + 1 }}</span>
              <div class="step-actions">
                <el-button
                  v-if="index > 0"
                  type="primary"
                  link
                  size="small"
                  @click="moveStep(index, -1)"
                >
                  上移
                </el-button>
                <el-button
                  v-if="index < form.processSteps.length - 1"
                  type="primary"
                  link
                  size="small"
                  @click="moveStep(index, 1)"
                >
                  下移
                </el-button>
                <el-button
                  type="danger"
                  link
                  size="small"
                  @click="removeStep(index)"
                >
                  删除
                </el-button>
              </div>
            </div>
            <el-row :gutter="16">
              <el-col :span="8">
                <el-input v-model="step.title" placeholder="步骤标题" />
              </el-col>
              <el-col :span="16">
                <el-input
                  v-model="step.description"
                  type="textarea"
                  :rows="2"
                  placeholder="步骤描述"
                />
              </el-col>
            </el-row>
          </div>
          <el-button type="primary" :icon="Plus" plain @click="addStep">
            添加步骤
          </el-button>
        </div>
      </el-form-item>

      <!-- Required Documents -->
      <el-form-item label="所需材料">
        <div class="docs-list">
          <el-row
            v-for="(doc, index) in form.requiredDocs"
            :key="index"
            :gutter="16"
            class="doc-row"
          >
            <el-col :span="18">
              <el-input v-model="form.requiredDocs[index]" placeholder="材料名称" />
            </el-col>
            <el-col :span="6">
              <el-button type="danger" :icon="Delete" circle @click="removeDoc(index)" />
            </el-col>
          </el-row>
          <el-button type="primary" :icon="Plus" plain @click="addDoc">
            添加材料
          </el-button>
        </div>
      </el-form-item>

      <!-- Form Attachments -->
      <el-form-item label="表单附件">
        <el-upload
          :file-list="attachmentFileList"
          :http-request="handleAttachmentUpload"
          :on-remove="handleAttachmentRemove"
          multiple
        >
          <el-button type="primary" plain>上传附件</el-button>
          <template #tip>
            <div class="el-upload__tip">支持上传多个表单附件</div>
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
import { ref, reactive, onMounted, computed } from 'vue'
import { useRoute, useRouter } from 'vue-router'
import { ElMessage } from 'element-plus'
import { Delete, Plus } from '@element-plus/icons-vue'
import {
  getAdminServiceWindowDetail,
  createServiceWindow,
  updateServiceWindow,
  getCategoryTree,
  uploadFile
} from '@/api'

interface ProcessStep {
  stepNo: number
  title: string
  description: string
}

const route = useRoute()
const router = useRouter()

const formRef = ref()
const saving = ref(false)

const isEdit = computed(() => !!route.params.id)

const form = reactive({
  title: '',
  categoryId: null as any,
  processSteps: [] as ProcessStep[],
  requiredDocs: [] as string[],
  formFileIds: [] as string[]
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
    form.formFileIds.push(fileData.id)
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
  const index = form.formFileIds.indexOf(fileId)
  if (index > -1) {
    form.formFileIds.splice(index, 1)
  }
}

// Process Steps operations
function addStep() {
  form.processSteps.push({
    stepNo: form.processSteps.length + 1,
    title: '',
    description: ''
  })
}

function removeStep(index: number) {
  form.processSteps.splice(index, 1)
  // Renumber steps
  form.processSteps.forEach((step, i) => {
    step.stepNo = i + 1
  })
}

function moveStep(index: number, direction: number) {
  const targetIndex = index + direction
  if (targetIndex < 0 || targetIndex >= form.processSteps.length) return
  const temp = form.processSteps[index]
  form.processSteps[index] = form.processSteps[targetIndex]
  form.processSteps[targetIndex] = temp
  // Renumber steps
  form.processSteps.forEach((step, i) => {
    step.stepNo = i + 1
  })
}

// Required Documents operations
function addDoc() {
  form.requiredDocs.push('')
}

function removeDoc(index: number) {
  form.requiredDocs.splice(index, 1)
}

// Load categories
async function loadCategories() {
  try {
    const res = await getCategoryTree('service')
    categoryOptions.value = res.data || []
  } catch {
    console.error('加载分类数据失败')
  }
}

// Load detail for edit
async function loadDetail(id: string) {
  try {
    const res = await getAdminServiceWindowDetail(id)
    const data = res.data
    form.title = data.title || ''
    form.categoryId = data.categoryId || null

    // Restore process steps
    form.processSteps = (data.processSteps || []).map((s: any, i: number) => ({
      stepNo: s.stepNo || i + 1,
      title: s.title || '',
      description: s.description || ''
    }))

    // Restore required docs
    form.requiredDocs = data.requiredDocuments || []

    // Restore attachments
    if (data.downloadableForms && data.downloadableForms.length > 0) {
      form.formFileIds = data.downloadableForms.map((a: any) => a.fileId)
      attachmentFileList.value = data.downloadableForms.map((a: any) => ({
        name: a.fileName,
        url: `/api/file/download/${a.fileId}`,
        uid: a.fileId,
        fileId: a.fileId
      }))
    }
  } catch {
    ElMessage.error('加载办事窗口详情失败')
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
      categoryId: form.categoryId,
      processSteps: form.processSteps.filter(s => s.title),
      requiredDocs: form.requiredDocs.filter(d => d),
      formFileIds: form.formFileIds
    }

    if (isEdit.value) {
      await updateServiceWindow(route.params.id as string, payload)
      ElMessage.success('办事窗口更新成功')
    } else {
      await createServiceWindow(payload)
      ElMessage.success('办事窗口创建成功')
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
.service-window-edit-page {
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
    max-width: 1000px;
    background: #fff;
    padding: 24px;
    border-radius: 4px;
  }

  .steps-list {
    width: 100%;

    .step-item {
      background: #f5f7fa;
      border-radius: 4px;
      padding: 16px;
      margin-bottom: 12px;

      .step-header {
        display: flex;
        align-items: center;
        justify-content: space-between;
        margin-bottom: 12px;

        .step-no {
          font-weight: 600;
          color: #303133;
          font-size: 14px;
        }

        .step-actions {
          display: flex;
          gap: 4px;
        }
      }
    }
  }

  .docs-list {
    width: 100%;

    .doc-row {
      margin-bottom: 10px;
    }
  }
}
</style>
