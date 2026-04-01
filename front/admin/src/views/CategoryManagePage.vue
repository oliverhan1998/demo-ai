<template>
  <div class="category-manage-page">
    <!-- Tabs -->
    <el-tabs v-model="activeTab" @tab-change="handleTabChange">
      <el-tab-pane label="产品分类" name="product" />
      <el-tab-pane label="区域分类" name="region" />
      <el-tab-pane label="指南分类" name="instruction" />
      <el-tab-pane label="政策分类" name="policy" />
      <el-tab-pane label="资讯分类" name="news" />
      <el-tab-pane label="服务分类" name="service" />
    </el-tabs>

    <!-- Toolbar -->
    <div class="toolbar">
      <el-button type="primary" @click="handleAddCategory">添加分类</el-button>
    </div>

    <!-- Category Tree -->
    <div class="tree-wrapper" v-loading="loading">
      <el-tree
        ref="treeRef"
        :data="treeData"
        :props="treeProps"
        node-key="id"
        default-expand-all
        :expand-on-click-node="false"
      >
        <template #default="{ node, data }">
          <div class="tree-node">
            <span class="tree-node__label">{{ node.label }}</span>
            <span class="tree-node__actions">
              <el-button type="primary" link size="small" @click.stop="handleEditNode(data)">
                <el-icon><Edit /></el-icon>
              </el-button>
              <el-button type="danger" link size="small" @click.stop="handleDeleteNode(data)">
                <el-icon><Delete /></el-icon>
              </el-button>
            </span>
          </div>
        </template>
      </el-tree>
      <el-empty v-if="!loading && treeData.length === 0" description="暂无分类数据" />
    </div>

    <!-- Add/Edit Dialog -->
    <el-dialog
      v-model="dialogVisible"
      :title="editingId ? '编辑分类' : '添加分类'"
      width="500px"
      destroy-on-close
    >
      <el-form ref="formRef" :model="formData" :rules="formRules" label-width="80px">
        <el-form-item label="上级分类" prop="parentId" v-if="!editingId">
          <el-select v-model="formData.parentId" placeholder="无（顶级分类）" clearable style="width: 100%">
            <el-option label="无（顶级分类）" :value="0" />
            <el-option
              v-for="item in flatCategories"
              :key="item.id"
              :label="item.categoryName"
              :value="item.id"
            />
          </el-select>
        </el-form-item>
        <el-form-item label="分类名称" prop="categoryName">
          <el-input v-model="formData.categoryName" placeholder="请输入分类名称" maxlength="50" />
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
import { ref, reactive, computed, onMounted } from 'vue'
import { Edit, Delete } from '@element-plus/icons-vue'
import { getCategoryTree, createCategory, updateCategory, deleteCategory } from '@/api'
import { ElMessage, ElMessageBox } from 'element-plus'
import type { FormInstance, FormRules } from 'element-plus'

interface CategoryNode {
  id: number
  label: string
  categoryName: string
  sortOrder: number
  parentId: number
  children?: CategoryNode[]
}

const activeTab = ref('product')
const loading = ref(false)
const treeData = ref<CategoryNode[]>([])
const treeRef = ref()
const dialogVisible = ref(false)
const submitLoading = ref(false)
const editingId = ref<number | null>(null)
const formRef = ref<FormInstance>()

const treeProps = {
  children: 'children',
  label: 'categoryName'
}

const formData = reactive({
  parentId: 0,
  categoryName: '',
  sortOrder: 0
})

const formRules: FormRules = {
  categoryName: [{ required: true, message: '请输入分类名称', trigger: 'blur' }]
}

const flatCategories = computed(() => {
  const result: CategoryNode[] = []
  const flatten = (nodes: CategoryNode[]) => {
    for (const node of nodes) {
      result.push(node)
      if (node.children?.length) {
        flatten(node.children)
      }
    }
  }
  flatten(treeData.value)
  return result
})

const fetchTree = async () => {
  loading.value = true
  try {
    const res = await getCategoryTree(activeTab.value)
    treeData.value = res.data || []
  } catch {
    ElMessage.error('获取分类树失败')
  } finally {
    loading.value = false
  }
}

const handleTabChange = () => {
  fetchTree()
}

const handleAddCategory = () => {
  editingId.value = null
  formData.parentId = 0
  formData.categoryName = ''
  formData.sortOrder = 0
  dialogVisible.value = true
}

const handleEditNode = (data: CategoryNode) => {
  editingId.value = data.id
  formData.parentId = data.parentId || 0
  formData.categoryName = data.categoryName || data.label
  formData.sortOrder = data.sortOrder || 0
  dialogVisible.value = true
}

const handleDeleteNode = async (data: CategoryNode) => {
  if (data.children && data.children.length > 0) {
    ElMessage.warning('该分类下有子分类，请先删除子分类')
    return
  }
  try {
    await ElMessageBox.confirm(`确定要删除分类「${data.label}」吗？`, '警告', {
      confirmButtonText: '确定',
      cancelButtonText: '取消',
      type: 'error'
    })
    await deleteCategory(data.id)
    ElMessage.success('删除成功')
    fetchTree()
  } catch {
    // cancelled
  }
}

const handleSubmit = async () => {
  if (!formRef.value) return
  await formRef.value.validate(async (valid) => {
    if (!valid) return
    submitLoading.value = true
    try {
      const payload = {
        parentId: formData.parentId,
        categoryType: activeTab.value,
        categoryName: formData.categoryName,
        sortOrder: formData.sortOrder
      }
      if (editingId.value) {
        await updateCategory(editingId.value, payload)
        ElMessage.success('更新成功')
      } else {
        await createCategory(payload)
        ElMessage.success('创建成功')
      }
      dialogVisible.value = false
      fetchTree()
    } catch {
      ElMessage.error('操作失败')
    } finally {
      submitLoading.value = false
    }
  })
}

onMounted(() => {
  fetchTree()
})
</script>

<style scoped lang="scss">
.category-manage-page {
  padding: 20px;
  background: #fff;
  border-radius: 8px;
}

.toolbar {
  margin-bottom: 16px;
}

.tree-wrapper {
  min-height: 200px;
}

.tree-node {
  display: flex;
  align-items: center;
  justify-content: space-between;
  flex: 1;
  padding-right: 8px;

  &__label {
    font-size: 14px;
  }

  &__actions {
    opacity: 0;
    transition: opacity 0.2s;
  }

  &:hover &__actions {
    opacity: 1;
  }
}
</style>
