import { defineStore } from 'pinia'
import { ref, computed } from 'vue'
import { adminLogin as apiLogin, getCurrentUser } from '@/api'
import router from '@/router'

export interface AdminUserInfo {
  userId: string | number
  username: string
  avatar?: string
  role: string
}

export const useUserStore = defineStore('adminUser', () => {
  const token = ref<string>(localStorage.getItem('admin_token') || '')
  const userInfo = ref<AdminUserInfo | null>(
    (() => {
      try {
        const raw = localStorage.getItem('admin_user')
        return raw ? JSON.parse(raw) : null
      } catch {
        return null
      }
    })()
  )

  const isLoggedIn = computed(() => !!token.value)

  function setLogin(tokenValue: string, user: AdminUserInfo) {
    token.value = tokenValue
    userInfo.value = user
    localStorage.setItem('admin_token', tokenValue)
    localStorage.setItem('admin_user', JSON.stringify(user))
  }

  function logout() {
    token.value = ''
    userInfo.value = null
    localStorage.removeItem('admin_token')
    localStorage.removeItem('admin_user')
    router.push('/admin/login')
  }

  async function fetchCurrentUser() {
    try {
      const res: any = await getCurrentUser()
      const user: AdminUserInfo = res.data || res
      userInfo.value = user
      localStorage.setItem('admin_user', JSON.stringify(user))
    } catch {
      logout()
    }
  }

  return {
    token,
    userInfo,
    isLoggedIn,
    setLogin,
    logout,
    fetchCurrentUser
  }
})
