import axios from 'axios'
import { ElMessage } from 'element-plus/es/components/message/index'
import { useAuthStore } from '@/stores/auth'

const TOKEN_KEY = 'aea_token'
const UNAUTHORIZED_CODE = 40100

export interface ApiResult<T> {
  code: number
  message: string
  data: T
  timestamp: number
}

export const http = axios.create({
  baseURL: '/api',
  timeout: 30000
})

export function getAuthToken() {
  const authStore = useAuthStore()
  return authStore.token || localStorage.getItem(TOKEN_KEY) || ''
}

http.interceptors.request.use((config) => {
  const authStore = useAuthStore()
  const token = authStore.token || localStorage.getItem(TOKEN_KEY)
  if (token) {
    // 所有业务接口统一通过 Bearer Token 鉴权，避免各页面重复拼接请求头。
    config.headers.Authorization = `Bearer ${token}`
  }
  return config
})

function redirectToLogin() {
  const authStore = useAuthStore()
  authStore.logout()
  if (window.location.pathname !== '/login') {
    window.location.href = `/login?redirect=${encodeURIComponent(window.location.pathname + window.location.search)}`
  }
}

http.interceptors.response.use(
  (response) => {
    const result = response.data as ApiResult<unknown> | undefined
    if (result && typeof result.code === 'number' && result.code !== 0) {
      const message = result.message || 'Request failed'
      ElMessage.error(message)
      if (result.code === UNAUTHORIZED_CODE) {
        // 后端业务码 40100 表示登录态失效，前端统一清理 token 并回到登录页。
        redirectToLogin()
      }
      return Promise.reject(new Error(message))
    }
    return response
  },
  (error) => {
    const message = error.response?.data?.message || error.message || 'Request failed'
    ElMessage.error(message)
    if (error.response?.status === 401) {
      redirectToLogin()
    }
    return Promise.reject(error)
  }
)
