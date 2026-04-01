<template>
  <div class="about-edit-page">
    <div class="page-header">
      <h2>关于我们 - 内容编辑</h2>
    </div>

    <div class="editor-container">
      <div style="border: 1px solid #ccc">
        <Toolbar
          :editor="editorRef"
          :defaultConfig="toolbarConfig"
          style="border-bottom: 1px solid #ccc"
        />
        <Editor
          v-model="content"
          :defaultConfig="editorConfig"
          style="height: 500px"
          @onCreated="handleCreated"
        />
      </div>

      <div class="action-bar">
        <el-button type="primary" :loading="saving" @click="handleSave">保存</el-button>
      </div>
    </div>
  </div>
</template>

<script setup lang="ts">
import { ref, shallowRef, onMounted, onBeforeUnmount } from 'vue'
import { ElMessage } from 'element-plus'
import { Editor, Toolbar } from '@wangeditor/editor-for-vue'
import '@wangeditor/editor/dist/css/style.css'
import { getAdminAbout, updateAdminAbout, uploadFile } from '@/api'

const content = ref('')
const saving = ref(false)

// WangEditor
const editorRef = shallowRef()
const toolbarConfig = {}
const editorConfig = {
  placeholder: '请输入关于我们的内容...',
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

// Load existing content
async function loadContent() {
  try {
    const res = await getAdminAbout()
    content.value = res.data?.content || ''
  } catch {
    console.error('加载关于我们内容失败')
  }
}

// Save
async function handleSave() {
  saving.value = true
  try {
    await updateAdminAbout({ content: content.value })
    ElMessage.success('保存成功')
  } catch {
    ElMessage.error('保存失败，请重试')
  } finally {
    saving.value = false
  }
}

onMounted(() => {
  loadContent()
})
</script>

<style scoped lang="scss">
.about-edit-page {
  padding: 20px;

  .page-header {
    margin-bottom: 24px;

    h2 {
      margin: 0;
      font-size: 20px;
      color: #303133;
    }
  }

  .editor-container {
    background: #fff;
    padding: 24px;
    border-radius: 4px;
  }

  .action-bar {
    margin-top: 20px;
    display: flex;
    justify-content: flex-end;
  }
}
</style>
