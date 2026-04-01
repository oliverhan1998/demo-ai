<template>
  <div class="system-config-page">
    <div class="page-header">
      <h3>系统配置</h3>
    </div>

    <el-form
      ref="formRef"
      :model="formData"
      :rules="formRules"
      label-width="120px"
      v-loading="loading"
      class="config-form"
    >
      <el-form-item label="站点名称" prop="site_name">
        <el-input v-model="formData.site_name" placeholder="请输入站点名称" maxlength="100" />
      </el-form-item>

      <el-form-item label="站点Logo" prop="site_logo">
        <div class="logo-upload-area">
          <el-upload
            class="logo-uploader"
            action="/api/file/upload"
            :show-file-list="false"
            :on-success="handleLogoUploadSuccess"
            :before-upload="beforeLogoUpload"
            accept="image/*"
          >
            <el-image
              v-if="formData.site_logo"
              :src="`/api/file/download/${formData.site_logo}`"
              fit="contain"
              style="width: 180px; height: 60px"
            />
            <div v-else class="upload-placeholder">
              <el-icon :size="24"><Plus /></el-icon>
              <span>上传Logo</span>
            </div>
          </el-upload>
          <el-button
            v-if="formData.site_logo"
            type="danger"
            link
            style="margin-left: 12px"
            @click="formData.site_logo = ''"
          >
            移除
          </el-button>
        </div>
      </el-form-item>

      <el-form-item label="ICP备案号" prop="icp_number">
        <el-input v-model="formData.icp_number" placeholder="请输入ICP备案号，如：鲁ICP备XXXXXXXX号" maxlength="100" />
      </el-form-item>

      <el-form-item label="联系电话" prop="contact_phone">
        <el-input v-model="formData.contact_phone" placeholder="请输入联系电话" maxlength="30" />
      </el-form-item>

      <el-form-item label="联系地址" prop="contact_address">
        <el-input v-model="formData.contact_address" placeholder="请输入联系地址" maxlength="300" />
      </el-form-item>

      <el-form-item label="页脚内容" prop="footer_content">
        <el-input
          v-model="formData.footer_content"
          type="textarea"
          :rows="4"
          placeholder="请输入页脚显示内容"
          maxlength="1000"
          show-word-limit
        />
      </el-form-item>

      <el-form-item>
        <el-button type="primary" :loading="saving" @click="handleSave">保存配置</el-button>
      </el-form-item>
    </el-form>
  </div>
</template>

<script setup lang="ts">
import { ref, reactive, onMounted } from 'vue'
import { Plus } from '@element-plus/icons-vue'
import { getSystemConfig, updateSystemConfig } from '@/api'
import { ElMessage } from 'element-plus'
import type { FormInstance, FormRules, UploadProps } from 'element-plus'

const loading = ref(false)
const saving = ref(false)
const formRef = ref<FormInstance>()

const formData = reactive({
  site_name: '',
  site_logo: '',
  icp_number: '',
  contact_phone: '',
  contact_address: '',
  footer_content: ''
})

const formRules: FormRules = {
  site_name: [{ required: true, message: '请输入站点名称', trigger: 'blur' }]
}

const fetchConfig = async () => {
  loading.value = true
  try {
    const res = await getSystemConfig()
    const config = res.data || {}
    formData.site_name = config.site_name || ''
    formData.site_logo = config.site_logo || ''
    formData.icp_number = config.icp_number || ''
    formData.contact_phone = config.contact_phone || ''
    formData.contact_address = config.contact_address || ''
    formData.footer_content = config.footer_content || ''
  } catch {
    ElMessage.error('获取系统配置失败')
  } finally {
    loading.value = false
  }
}

const beforeLogoUpload: UploadProps['beforeUpload'] = (file) => {
  const isImage = file.type.startsWith('image/')
  const isLt2M = file.size / 1024 / 1024 < 2
  if (!isImage) {
    ElMessage.error('只能上传图片文件')
    return false
  }
  if (!isLt2M) {
    ElMessage.error('图片大小不能超过 2MB')
    return false
  }
  return true
}

const handleLogoUploadSuccess: UploadProps['onSuccess'] = (response) => {
  if (response?.data?.fileId) {
    formData.site_logo = response.data.fileId
  }
}

const handleSave = async () => {
  if (!formRef.value) return
  await formRef.value.validate(async (valid) => {
    if (!valid) return
    saving.value = true
    try {
      await updateSystemConfig({ ...formData })
      ElMessage.success('保存成功')
    } catch {
      ElMessage.error('保存失败')
    } finally {
      saving.value = false
    }
  })
}

onMounted(() => {
  fetchConfig()
})
</script>

<style scoped lang="scss">
.system-config-page {
  padding: 20px;
  background: #fff;
  border-radius: 8px;
}

.page-header {
  margin-bottom: 24px;

  h3 {
    margin: 0;
    font-size: 18px;
    color: #303133;
  }
}

.config-form {
  max-width: 700px;
}

.logo-upload-area {
  display: flex;
  align-items: center;
}

.logo-uploader {
  .upload-placeholder {
    width: 180px;
    height: 60px;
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
      font-size: 12px;
      margin-top: 4px;
    }
  }
}
</style>
