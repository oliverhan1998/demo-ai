<template>
  <header class="app-header">
    <div class="header-inner">
      <div class="header-logo" @click="$router.push('/portal/index')">
        <img src="" alt="" class="logo-img" />
        <span class="logo-text">山东省一体化算力服务平台</span>
      </div>
      <el-menu
        mode="horizontal"
        :default-active="activeMenu"
        :router="true"
        class="header-nav"
        background-color="transparent"
        text-color="#fff"
        active-text-color="#fff"
      >
        <el-menu-item index="/portal/index">首页</el-menu-item>
        <el-menu-item index="/portal/power-market">算力市场</el-menu-item>
        <el-menu-item index="/portal/instructions">操作指南</el-menu-item>
        <el-menu-item index="/portal/industry-info">行业资讯</el-menu-item>
        <el-menu-item index="/portal/policy-service">政策服务</el-menu-item>
        <el-menu-item index="/portal/interact">互动交流</el-menu-item>
        <el-menu-item index="/portal/about-us">关于我们</el-menu-item>
        <el-menu-item index="/portal/ServiceWindow">办事窗口</el-menu-item>
      </el-menu>
      <div class="header-user">
        <template v-if="userStore.isLoggedIn()">
          <el-dropdown>
            <span class="user-name">{{ userStore.userInfo?.username }}</span>
            <template #dropdown>
              <el-dropdown-menu>
                <el-dropdown-item @click="$router.push('/portal/powerMarket/myCollection/product')">
                  我的收藏
                </el-dropdown-item>
                <el-dropdown-item divided @click="handleLogout">退出登录</el-dropdown-item>
              </el-dropdown-menu>
            </template>
          </el-dropdown>
        </template>
        <template v-else>
          <el-button type="primary" size="small" plain @click="showLogin = true">登录</el-button>
        </template>
      </div>
    </div>
    <!-- Login Dialog -->
    <el-dialog v-model="showLogin" title="用户登录" width="400px" :close-on-click-modal="false">
      <el-form :model="loginForm" label-width="80px">
        <el-form-item label="用户名">
          <el-input v-model="loginForm.username" placeholder="请输入用户名" />
        </el-form-item>
        <el-form-item label="密码">
          <el-input v-model="loginForm.password" type="password" placeholder="请输入密码" show-password />
        </el-form-item>
      </el-form>
      <template #footer>
        <el-button @click="showLogin = false">取消</el-button>
        <el-button type="primary" @click="handleLogin" :loading="loginLoading">登录</el-button>
      </template>
    </el-dialog>
  </header>
</template>

<script setup lang="ts">
import { ref, computed } from 'vue'
import { useRoute } from 'vue-router'
import { ElMessage } from 'element-plus'
import { useUserStore } from '@/stores/user'
import { login } from '@/api'

const route = useRoute()
const userStore = useUserStore()

const activeMenu = computed(() => route.path)
const showLogin = ref(false)
const loginLoading = ref(false)
const loginForm = ref({ username: '', password: '' })

async function handleLogin() {
  if (!loginForm.value.username || !loginForm.value.password) {
    ElMessage.warning('请填写用户名和密码')
    return
  }
  loginLoading.value = true
  try {
    const res: any = await login(loginForm.value)
    userStore.setLogin(res.data)
    ElMessage.success('登录成功')
    showLogin.value = false
    loginForm.value = { username: '', password: '' }
  } catch (e) {
    // handled by interceptor
  } finally {
    loginLoading.value = false
  }
}

function handleLogout() {
  userStore.logout()
  ElMessage.success('已退出登录')
}
</script>

<style scoped lang="scss">
.app-header {
  background-color: #2B68C0;
  position: sticky;
  top: 0;
  z-index: 1000;
}
.header-inner {
  max-width: 1200px;
  margin: 0 auto;
  display: flex;
  align-items: center;
  height: 64px;
  padding: 0 20px;
}
.header-logo {
  display: flex;
  align-items: center;
  cursor: pointer;
  flex-shrink: 0;
  .logo-img {
    height: 36px;
    margin-right: 10px;
  }
  .logo-text {
    color: #fff;
    font-size: 18px;
    font-weight: 600;
    white-space: nowrap;
  }
}
.header-nav {
  flex: 1;
  margin-left: 30px;
  :deep(.el-menu-item) {
    font-size: 14px;
    height: 64px;
    line-height: 64px;
    padding: 0 15px;
    border-bottom: none !important;
    &:hover {
      background-color: rgba(255, 255, 255, 0.1) !important;
    }
    &.is-active {
      background-color: rgba(255, 255, 255, 0.2) !important;
      border-bottom: 2px solid #fff !important;
    }
  }
}
.header-user {
  flex-shrink: 0;
  margin-left: 20px;
  .user-name {
    color: #fff;
    cursor: pointer;
    font-size: 14px;
  }
}
</style>
