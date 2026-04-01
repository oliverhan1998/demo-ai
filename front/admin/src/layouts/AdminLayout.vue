<template>
  <div class="admin-layout">
    <!-- Sidebar -->
    <div class="admin-sidebar" :class="{ 'is-collapsed': isCollapsed }">
      <div class="sidebar-logo">
        <h1 v-show="!isCollapsed">管理后台</h1>
        <h1 v-show="isCollapsed">管</h1>
      </div>
      <el-scrollbar>
        <el-menu
          :default-active="activeMenu"
          :collapse="isCollapsed"
          :collapse-transition="false"
          background-color="#304156"
          text-color="#bfcbd9"
          active-text-color="#409EFF"
          router
          unique-opened
        >
          <!-- 仪表盘 -->
          <el-menu-item index="/admin/dashboard">
            <el-icon><Odometer /></el-icon>
            <template #title>仪表盘</template>
          </el-menu-item>

          <!-- 内容管理 -->
          <el-sub-menu index="content">
            <template #title>
              <el-icon><Document /></el-icon>
              <span>内容管理</span>
            </template>
            <el-menu-item index="/admin/content/banner">轮播图管理</el-menu-item>
            <el-menu-item index="/admin/content/news">新闻管理</el-menu-item>
            <el-menu-item index="/admin/content/industry-info">行业资讯管理</el-menu-item>
            <el-menu-item index="/admin/content/policy">政策管理</el-menu-item>
            <el-menu-item index="/admin/content/instruction">操作指南管理</el-menu-item>
            <el-menu-item index="/admin/content/case">优秀案例管理</el-menu-item>
            <el-menu-item index="/admin/content/about">关于我们</el-menu-item>
          </el-sub-menu>

          <!-- 产品管理 -->
          <el-menu-item index="/admin/product/list">
            <el-icon><ShoppingCart /></el-icon>
            <template #title>产品管理</template>
          </el-menu-item>

          <!-- 互动管理 -->
          <el-menu-item index="/admin/interact/list">
            <el-icon><ChatDotRound /></el-icon>
            <template #title>互动管理</template>
          </el-menu-item>

          <!-- 合作伙伴 -->
          <el-menu-item index="/admin/partner/list">
            <el-icon><OfficeBuilding /></el-icon>
            <template #title>合作伙伴</template>
          </el-menu-item>

          <!-- 办事窗口 -->
          <el-menu-item index="/admin/service-window/list">
            <el-icon><Service /></el-icon>
            <template #title>办事窗口</template>
          </el-menu-item>

          <!-- 分类管理 -->
          <el-menu-item index="/admin/category">
            <el-icon><Menu /></el-icon>
            <template #title>分类管理</template>
          </el-menu-item>

          <!-- 用户管理 -->
          <el-menu-item index="/admin/user">
            <el-icon><User /></el-icon>
            <template #title>用户管理</template>
          </el-menu-item>

          <!-- 系统设置 -->
          <el-menu-item index="/admin/system/config">
            <el-icon><Setting /></el-icon>
            <template #title>系统设置</template>
          </el-menu-item>
        </el-menu>
      </el-scrollbar>
    </div>

    <!-- Main area -->
    <div class="admin-main" :class="{ 'sidebar-collapsed': isCollapsed }">
      <!-- Header -->
      <div class="admin-header">
        <div class="header-left">
          <el-icon class="collapse-btn" @click="toggleCollapse">
            <Fold v-if="!isCollapsed" />
            <Expand v-else />
          </el-icon>
          <el-breadcrumb separator="/">
            <el-breadcrumb-item :to="{ path: '/admin/dashboard' }">首页</el-breadcrumb-item>
            <el-breadcrumb-item v-if="currentRoute?.meta?.parent">
              {{ currentRoute.meta.parent }}
            </el-breadcrumb-item>
            <el-breadcrumb-item>{{ currentRoute?.meta?.title || '' }}</el-breadcrumb-item>
          </el-breadcrumb>
        </div>
        <div class="header-right">
          <el-dropdown trigger="click" @command="handleUserCommand">
            <span class="user-info">
              <el-icon><UserFilled /></el-icon>
              <span class="username">{{ userStore.userInfo?.username || '管理员' }}</span>
              <el-icon><ArrowDown /></el-icon>
            </span>
            <template #dropdown>
              <el-dropdown-menu>
                <el-dropdown-item command="profile">个人信息</el-dropdown-item>
                <el-dropdown-item command="logout" divided>退出登录</el-dropdown-item>
              </el-dropdown-menu>
            </template>
          </el-dropdown>
        </div>
      </div>

      <!-- Content -->
      <div class="admin-content">
        <router-view />
      </div>
    </div>
  </div>
</template>

<script setup lang="ts">
import { ref, computed } from 'vue'
import { useRoute } from 'vue-router'
import { useUserStore } from '@/stores/user'

const route = useRoute()
const userStore = useUserStore()
const isCollapsed = ref(false)

const activeMenu = computed(() => {
  const path = route.path
  // For edit pages, highlight the parent list page
  if (path.includes('/edit/') || path.includes('/edit')) {
    // e.g. /admin/content/news/edit/1 → /admin/content/news
    const parts = path.split('/')
    const editIndex = parts.indexOf('edit')
    if (editIndex > 0) {
      return parts.slice(0, editIndex).join('/')
    }
  }
  if (path.includes('/detail/')) {
    // e.g. /admin/partner/detail/1 → /admin/partner/list
    const parts = path.split('/')
    const detailIndex = parts.indexOf('detail')
    if (detailIndex > 0) {
      return parts.slice(0, detailIndex).join('/') + '/list'
    }
  }
  return path
})

const currentRoute = computed(() => route)

function toggleCollapse() {
  isCollapsed.value = !isCollapsed.value
}

function handleUserCommand(command: string) {
  if (command === 'logout') {
    userStore.logout()
  }
}
</script>

<style lang="scss" scoped>
.admin-layout {
  display: flex;
  min-height: 100vh;
}

.admin-sidebar {
  width: var(--admin-sidebar-width);
  background-color: var(--admin-sidebar-bg);
  position: fixed;
  top: 0;
  left: 0;
  bottom: 0;
  z-index: 1000;
  transition: width 0.3s;
  overflow: hidden;

  &.is-collapsed {
    width: 64px;
  }

  .sidebar-logo {
    height: var(--admin-header-height);
    display: flex;
    align-items: center;
    justify-content: center;
    background-color: var(--admin-sidebar-active-bg);

    h1 {
      color: #fff;
      font-size: 16px;
      white-space: nowrap;
      overflow: hidden;
    }
  }

  :deep(.el-menu) {
    border-right: none;
  }
}

.admin-main {
  flex: 1;
  margin-left: var(--admin-sidebar-width);
  transition: margin-left 0.3s;
  display: flex;
  flex-direction: column;
  min-height: 100vh;

  &.sidebar-collapsed {
    margin-left: 64px;
  }
}

.admin-header {
  height: var(--admin-header-height);
  background: #fff;
  box-shadow: 0 1px 4px rgba(0, 21, 41, 0.08);
  display: flex;
  align-items: center;
  justify-content: space-between;
  padding: 0 20px;
  position: sticky;
  top: 0;
  z-index: 900;

  .header-left {
    display: flex;
    align-items: center;
    gap: 12px;

    .collapse-btn {
      font-size: 20px;
      cursor: pointer;
      color: #606266;

      &:hover {
        color: var(--admin-primary);
      }
    }
  }

  .header-right {
    .user-info {
      display: flex;
      align-items: center;
      gap: 6px;
      cursor: pointer;
      color: #606266;
      font-size: 14px;

      &:hover {
        color: var(--admin-primary);
      }

      .username {
        max-width: 120px;
        overflow: hidden;
        text-overflow: ellipsis;
        white-space: nowrap;
      }
    }
  }
}

.admin-content {
  flex: 1;
  padding: 20px;
  background: #f0f2f5;
  overflow-y: auto;
}
</style>
