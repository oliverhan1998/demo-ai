import { describe, it, expect, beforeEach, vi } from 'vitest'
import { setActivePinia, createPinia } from 'pinia'
import { useUserStore } from '@/stores/user'

// Mock localStorage
const localStorageMock = (() => {
  let store: Record<string, string> = {}
  return {
    getItem: vi.fn((key: string) => store[key] || null),
    setItem: vi.fn((key: string, value: string) => {
      store[key] = value
    }),
    removeItem: vi.fn((key: string) => {
      delete store[key]
    }),
    clear: vi.fn(() => {
      store = {}
    }),
  }
})()

Object.defineProperty(window, 'localStorage', {
  value: localStorageMock,
  writable: true,
})

describe('User Store', () => {
  beforeEach(() => {
    // Reset localStorage mock
    localStorageMock.clear()
    vi.clearAllMocks()

    // Create a fresh Pinia instance for each test
    setActivePinia(createPinia())
  })

  it('has correct initial state (not logged in)', () => {
    const store = useUserStore()

    expect(store.token).toBe('')
    expect(store.refreshTokenValue).toBe('')
    expect(store.userInfo).toBeNull()
  })

  it('setLogin stores token, refreshToken, and userInfo', () => {
    const store = useUserStore()

    const loginData = {
      token: 'test-token-abc123',
      refreshToken: 'refresh-token-xyz789',
      userInfo: { id: 1, name: '张三', role: 'user' },
    }

    store.setLogin(loginData)

    expect(store.token).toBe('test-token-abc123')
    expect(store.refreshTokenValue).toBe('refresh-token-xyz789')
    expect(store.userInfo).toEqual({ id: 1, name: '张三', role: 'user' })

    // Verify localStorage was updated
    expect(localStorageMock.setItem).toHaveBeenCalledWith('token', 'test-token-abc123')
    expect(localStorageMock.setItem).toHaveBeenCalledWith('refreshToken', 'refresh-token-xyz789')
    expect(localStorageMock.setItem).toHaveBeenCalledWith(
      'userInfo',
      JSON.stringify({ id: 1, name: '张三', role: 'user' })
    )
  })

  it('logout clears state and localStorage', () => {
    const store = useUserStore()

    // First log in
    store.setLogin({
      token: 'some-token',
      refreshToken: 'some-refresh',
      userInfo: { id: 1, name: '李四', role: 'admin' },
    })

    // Then log out
    store.logout()

    expect(store.token).toBe('')
    expect(store.refreshTokenValue).toBe('')
    expect(store.userInfo).toBeNull()

    // Verify localStorage items were removed
    expect(localStorageMock.removeItem).toHaveBeenCalledWith('token')
    expect(localStorageMock.removeItem).toHaveBeenCalledWith('refreshToken')
    expect(localStorageMock.removeItem).toHaveBeenCalledWith('userInfo')
  })

  it('isLoggedIn returns true when token exists', () => {
    const store = useUserStore()

    store.setLogin({
      token: 'valid-token',
      refreshToken: 'refresh',
      userInfo: { id: 1, name: 'Test', role: 'user' },
    })

    expect(store.isLoggedIn()).toBe(true)
  })

  it('isLoggedIn returns false when token is empty', () => {
    const store = useUserStore()

    expect(store.isLoggedIn()).toBe(false)
  })

  it('isLoggedIn returns false after logout', () => {
    const store = useUserStore()

    store.setLogin({
      token: 'valid-token',
      refreshToken: 'refresh',
      userInfo: { id: 1, name: 'Test', role: 'user' },
    })

    store.logout()

    expect(store.isLoggedIn()).toBe(false)
  })

  it('isAdmin returns true when user role is admin', () => {
    const store = useUserStore()

    store.setLogin({
      token: 'admin-token',
      refreshToken: 'refresh',
      userInfo: { id: 1, name: '管理员', role: 'admin' },
    })

    expect(store.isAdmin()).toBe(true)
  })

  it('isAdmin returns false when user role is not admin', () => {
    const store = useUserStore()

    store.setLogin({
      token: 'user-token',
      refreshToken: 'refresh',
      userInfo: { id: 2, name: '普通用户', role: 'user' },
    })

    expect(store.isAdmin()).toBe(false)
  })

  it('isAdmin returns false when no userInfo exists', () => {
    const store = useUserStore()

    expect(store.isAdmin()).toBe(false)
  })
})
