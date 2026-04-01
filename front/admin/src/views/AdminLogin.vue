<template>
  <div class="admin-login-page">
    <div class="login-card">
      <div class="login-header">
        <h2>山东省一体化算力服务平台</h2>
        <p>管理后台</p>
      </div>
      <el-form
        ref="loginFormRef"
        :model="loginForm"
        :rules="loginRules"
        label-position="top"
        @keyup.enter="handleLogin"
      >
        <el-form-item label="用户名" prop="username">
          <el-input
            v-model="loginForm.username"
            placeholder="请输入用户名"
            :prefix-icon="User"
            size="large"
          />
        </el-form-item>
        <el-form-item label="密码" prop="password">
          <el-input
            v-model="loginForm.password"
            type="password"
            placeholder="请输入密码"
            :prefix-icon="Lock"
            size="large"
            show-password
          />
        </el-form-item>
        <el-form-item>
          <el-button
            type="primary"
            size="large"
            :loading="loading"
            class="login-btn"
            @click="handleLogin"
          >
            登 录
          </el-button>
        </el-form-item>
      </el-form>
    </div>
  </div>
</template>

<script setup lang="ts">
import { ref, reactive } from 'vue'
import { useRouter } from 'vue-router'
import { User, Lock } from '@element-plus/icons-vue'
import { ElMessage } from 'element-plus'
import type { FormInstance, FormRules } from 'element-plus'
import { adminLogin } from '@/api'
import { useUserStore } from '@/stores/user'

const router = useRouter()
const userStore = useUserStore()
const loginFormRef = ref<FormInstance>()
const loading = ref(false)

const loginForm = reactive({
  username: '',
  password: ''
})

const loginRules: FormRules = {
  username: [
    { required: true, message: '请输入用户名', trigger: 'blur' }
  ],
  password: [
    { required: true, message: '请输入密码', trigger: 'blur' },
    { min: 4, message: '密码长度不能少于4位', trigger: 'blur' }
  ]
}

async function handleLogin() {
  if (!loginFormRef.value) return
  const valid = await loginFormRef.value.validate().catch(() => false)
  if (!valid) return

  loading.value = true
  try {
    const res: any = await adminLogin({
      username: loginForm.username,
      password: loginForm.password
    })
    const data = res.data || res
    const token = data.token || data.accessToken
    const userInfo = data.userInfo || {
      userId: data.userId,
      username: data.username || loginForm.username,
      role: data.role || 'admin'
    }
    userStore.setLogin(token, userInfo)
    ElMessage.success('登录成功')
    router.push('/admin/dashboard')
  } catch (err: any) {
    // Error already handled by axios interceptor
  } finally {
    loading.value = false
  }
}
</script>

<style lang="scss" scoped>
.admin-login-page {
  min-height: 100vh;
  display: flex;
  align-items: center;
  justify-content: center;
  background: linear-gradient(135deg, #1d3557 0%, #457b9d 50%, #2b68c0 100%);
}

.login-card {
  width: 400px;
  background: #fff;
  border-radius: 8px;
  padding: 40px 36px 30px;
  box-shadow: 0 8px 32px rgba(0, 0, 0, 0.2);

  .login-header {
    text-align: center;
    margin-bottom: 32px;

    h2 {
      font-size: 20px;
      color: #303133;
      margin-bottom: 8px;
      font-weight: 600;
    }

    p {
      font-size: 14px;
      color: #909399;
    }
  }

  .login-btn {
    width: 100%;
    margin-top: 8px;
  }
}
</style>
