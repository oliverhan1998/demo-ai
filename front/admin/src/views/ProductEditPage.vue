<template>
  <div class="product-edit-page">
    <div class="page-header">
      <h2>{{ isEdit ? '编辑产品' : '新增产品' }}</h2>
    </div>

    <el-form
      ref="formRef"
      :model="form"
      :rules="rules"
      label-width="120px"
      class="edit-form"
    >
      <el-row :gutter="24">
        <el-col :span="12">
          <el-form-item label="产品名称" prop="productName">
            <el-input v-model="form.productName" placeholder="请输入产品名称" />
          </el-form-item>
        </el-col>
        <el-col :span="12">
          <el-form-item label="供应商名称" prop="shopName">
            <el-input v-model="form.shopName" placeholder="请输入供应商名称" />
          </el-form-item>
        </el-col>
      </el-row>

      <el-row :gutter="24">
        <el-col :span="12">
          <el-form-item label="产品分类" prop="categoryId">
            <el-cascader
              v-model="form.categoryId"
              :options="categoryOptions"
              :props="cascaderProps"
              placeholder="请选择产品分类"
              clearable
              style="width: 100%"
            />
          </el-form-item>
        </el-col>
        <el-col :span="12">
          <el-form-item label="所属区域" prop="regionId">
            <el-cascader
              v-model="form.regionId"
              :options="regionOptions"
              :props="cascaderProps"
              placeholder="请选择所属区域"
              clearable
              style="width: 100%"
            />
          </el-form-item>
        </el-col>
      </el-row>

      <el-row :gutter="24">
        <el-col :span="8">
          <el-form-item label="价格" prop="price">
            <el-input-number
              v-model="form.price"
              :min="0"
              :precision="2"
              :step="0.01"
              placeholder="请输入价格"
              style="width: 100%"
            />
          </el-form-item>
        </el-col>
        <el-col :span="8">
          <el-form-item label="价格单位" prop="priceUnit">
            <el-input v-model="form.priceUnit" placeholder="元" />
          </el-form-item>
        </el-col>
        <el-col :span="8">
          <el-form-item label="计费方式" prop="billingType">
            <el-select v-model="form.billingType" placeholder="请选择计费方式" style="width: 100%">
              <el-option label="按时" value="hourly" />
              <el-option label="按天" value="daily" />
              <el-option label="按月" value="monthly" />
            </el-select>
          </el-form-item>
        </el-col>
      </el-row>

      <el-row :gutter="24">
        <el-col :span="8">
          <el-form-item label="GPU型号" prop="gpuModel">
            <el-input v-model="form.gpuModel" placeholder="请输入GPU型号" />
          </el-form-item>
        </el-col>
        <el-col :span="8">
          <el-form-item label="GPU数量" prop="gpuCount">
            <el-input-number v-model="form.gpuCount" :min="0" style="width: 100%" />
          </el-form-item>
        </el-col>
        <el-col :span="8">
          <el-form-item label="CPU规格" prop="cpuSpec">
            <el-input v-model="form.cpuSpec" placeholder="请输入CPU规格" />
          </el-form-item>
        </el-col>
      </el-row>

      <el-row :gutter="24">
        <el-col :span="8">
          <el-form-item label="内存大小" prop="memorySize">
            <el-input v-model="form.memorySize" placeholder="如: 64GB" />
          </el-form-item>
        </el-col>
        <el-col :span="8">
          <el-form-item label="存储大小" prop="storageSize">
            <el-input v-model="form.storageSize" placeholder="如: 1TB SSD" />
          </el-form-item>
        </el-col>
        <el-col :span="8">
          <el-form-item label="带宽" prop="bandwidth">
            <el-input v-model="form.bandwidth" placeholder="如: 100Mbps" />
          </el-form-item>
        </el-col>
      </el-row>

      <el-row :gutter="24">
        <el-col :span="8">
          <el-form-item label="库存" prop="inventory">
            <el-input-number v-model="form.inventory" :min="0" style="width: 100%" />
          </el-form-item>
        </el-col>
      </el-row>

      <!-- Dynamic Spec List -->
      <el-form-item label="规格参数">
        <div class="spec-list">
          <el-row
            v-for="(spec, index) in form.specList"
            :key="index"
            :gutter="16"
            class="spec-row"
          >
            <el-col :span="8">
              <el-input v-model="spec.label" placeholder="参数名称" />
            </el-col>
            <el-col :span="12">
              <el-input v-model="spec.value" placeholder="参数值" />
            </el-col>
            <el-col :span="4">
              <el-button type="danger" :icon="Delete" circle @click="removeSpec(index)" />
            </el-col>
          </el-row>
          <el-button type="primary" :icon="Plus" plain @click="addSpec">
            添加规格参数
          </el-button>
        </div>
      </el-form-item>

      <!-- Rich Text Editor -->
      <el-form-item label="产品描述" prop="description">
        <div style="border: 1px solid #ccc; width: 100%">
          <Toolbar
            :editor="editorRef"
            :defaultConfig="toolbarConfig"
            style="border-bottom: 1px solid #ccc"
          />
          <Editor
            v-model="form.description"
            :defaultConfig="editorConfig"
            style="height: 400px"
            @onCreated="handleCreated"
          />
        </div>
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
import { Delete, Plus } from '@element-plus/icons-vue'
import { Editor, Toolbar } from '@wangeditor/editor-for-vue'
import '@wangeditor/editor/dist/css/style.css'
import {
  getAdminProductDetail,
  createProduct,
  updateProduct,
  getCategoryTree,
  uploadFile
} from '@/api'

const route = useRoute()
const router = useRouter()

const formRef = ref()
const saving = ref(false)

const isEdit = computed(() => !!route.params.id)

const form = reactive({
  productName: '',
  shopName: '',
  categoryId: null as any,
  regionId: null as any,
  price: 0,
  priceUnit: '元',
  billingType: '',
  gpuModel: '',
  gpuCount: 0,
  cpuSpec: '',
  memorySize: '',
  storageSize: '',
  bandwidth: '',
  inventory: 0,
  description: '',
  specList: [] as Array<{ label: string; value: string }>
})

const rules = {
  productName: [{ required: true, message: '请输入产品名称', trigger: 'blur' }],
  shopName: [{ required: true, message: '请输入供应商名称', trigger: 'blur' }],
  price: [{ required: true, message: '请输入价格', trigger: 'blur' }],
  inventory: [{ required: true, message: '请输入库存', trigger: 'blur' }]
}

const cascaderProps = { value: 'id', label: 'categoryName', children: 'children', checkStrictly: true, emitPath: false }
const categoryOptions = ref<any[]>([])
const regionOptions = ref<any[]>([])

// WangEditor
const editorRef = shallowRef()
const toolbarConfig = {}
const editorConfig = {
  placeholder: '请输入产品描述...',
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

// Spec list operations
function addSpec() {
  form.specList.push({ label: '', value: '' })
}
function removeSpec(index: number) {
  form.specList.splice(index, 1)
}

// Load categories
async function loadCategories() {
  try {
    const [catRes, regRes] = await Promise.all([
      getCategoryTree('product'),
      getCategoryTree('region')
    ])
    categoryOptions.value = catRes.data || []
    regionOptions.value = regRes.data || []
  } catch {
    console.error('加载分类数据失败')
  }
}

// Load detail for edit
async function loadDetail(id: string) {
  try {
    const res = await getAdminProductDetail(id)
    const data = res.data
    form.productName = data.productName || ''
    form.shopName = data.shopName || ''
    form.categoryId = data.categoryId || null
    form.regionId = data.regionId || null
    form.price = data.price || 0
    form.priceUnit = data.priceUnit || '元'
    form.billingType = data.billingType || ''
    form.gpuModel = data.gpuModel || ''
    form.gpuCount = data.gpuCount || 0
    form.cpuSpec = data.cpuSpec || ''
    form.memorySize = data.memorySize || ''
    form.storageSize = data.storageSize || ''
    form.bandwidth = data.bandwidth || ''
    form.inventory = data.inventory || 0
    form.description = data.description || ''
    form.specList = (data.specList || []).map((s: any) => ({ label: s.specName || s.label, value: s.specValue || s.value }))
  } catch {
    ElMessage.error('加载产品详情失败')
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
      productName: form.productName,
      shopName: form.shopName,
      categoryId: form.categoryId,
      regionId: form.regionId,
      price: form.price,
      priceUnit: form.priceUnit,
      billingType: form.billingType,
      gpuModel: form.gpuModel,
      gpuCount: form.gpuCount,
      cpuSpec: form.cpuSpec,
      memorySize: form.memorySize,
      storageSize: form.storageSize,
      bandwidth: form.bandwidth,
      inventory: form.inventory,
      description: form.description,
      specList: form.specList.filter(s => s.label && s.value).map(s => ({ specName: s.label, specValue: s.value }))
    }

    if (isEdit.value) {
      await updateProduct(route.params.id as string, payload)
      ElMessage.success('产品更新成功')
    } else {
      await createProduct(payload)
      ElMessage.success('产品创建成功')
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
.product-edit-page {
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
    max-width: 1100px;
    background: #fff;
    padding: 24px;
    border-radius: 4px;
  }

  .spec-list {
    width: 100%;

    .spec-row {
      margin-bottom: 10px;
    }
  }
}
</style>
