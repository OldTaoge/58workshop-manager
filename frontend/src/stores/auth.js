import { computed } from 'vue'
import { ElMessage } from 'element-plus'
import { fetchCurrentUser, login as loginApi, logout as logoutApi } from '@/api/auth'
import { authState } from './authState'

const ensureInitialized = async () => {
  if (authState.initialized) return
  await loadCurrentUser()
}

const loadCurrentUser = async () => {
  authState.loading = true
  try {
    const res = await fetchCurrentUser()
    authState.user = res.data
  } catch (error) {
    authState.user = null
  } finally {
    authState.loading = false
    authState.initialized = true
  }
}

const login = async (payload) => {
  try {
    await loginApi(payload)
    await loadCurrentUser()
    ElMessage.success('登录成功')
  } catch (error) {
    throw error
  }
}

const logout = async () => {
  try {
    await logoutApi()
  } finally {
    authState.user = null
    authState.initialized = true
  }
}

export function useAuthStore() {
  const isAuthenticated = computed(() => !!authState.user)
  return {
    state: authState,
    isAuthenticated,
    ensureInitialized,
    loadCurrentUser,
    login,
    logout,
  }
}

