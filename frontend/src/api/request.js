import axios from 'axios'
import { ElMessage } from 'element-plus'
import { authState } from '@/stores/authState'
import { localAccount } from '@/utils/directory'

const request = axios.create({ baseURL: '/api', timeout: 10000 })
let redirecting = false
function reject(error, config = {}) {
  error.message =
    error.response?.data?.message ||
    error.response?.data?.errors?.[0]?.defaultMessage ||
    error.message ||
    '网络错误，请稍后重试'
  if (error.response?.status === 401) {
    const loginPath =
      authState.user && localAccount(authState.user) ? '/admin-login' : '/login'
    authState.user = null
    const isLogin = ['/login', '/admin-login'].includes(
      window.location.pathname
    )
    if (!isLogin && !redirecting) {
      redirecting = true
      window.location.assign(
        `${loginPath}?redirect=${encodeURIComponent(window.location.pathname + window.location.search)}`
      )
    }
  }
  if (!config.silent && !error.notified) {
    ElMessage.error(error.message)
    error.notified = true
  }
  return Promise.reject(error)
}
request.interceptors.response.use(
  (response) => {
    const result = response.data
    if (result?.success) return result
    if (response.status === 204 || result === '')
      return { success: true, data: null }
    const error = new Error(result?.message || '请求失败')
    error.response = response
    return reject(error, response.config)
  },
  (error) => reject(error, error.config)
)

export default request
