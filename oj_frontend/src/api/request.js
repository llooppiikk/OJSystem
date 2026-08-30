import axios from 'axios'
import { ElMessage } from 'element-plus'
import { useAuthStore } from '../stores/auth'

const request = axios.create({
  baseURL: '/api',
  timeout: 30000
})

// 请求拦截器 - 添加 JWT token
request.interceptors.request.use(
  config => {
    const token = localStorage.getItem('token')
    if (token) {
      config.headers.Authorization = `Bearer ${token}`
    }
    return config
  },
  error => Promise.reject(error)
)

// 响应拦截器 - 统一处理错误
request.interceptors.response.use(
  response => {
    const res = response.data
    if (res.code === 0) {
      ElMessage.error(res.msg || '请求失败')
      return Promise.reject(new Error(res.msg))
    }
    return res
  },
  error => {
    if (error.response) {
      const status = error.response.status
      if (status === 401) {
        const res = error.response.data
        const isAuthRequest = error.config.url.includes('/login') ||
                              error.config.url.includes('/register')
        if (isAuthRequest) {
          ElMessage.error(res?.msg || '认证失败')
        } else {
          const authStore = useAuthStore()
          authStore.logout()
          ElMessage.error(res?.msg || '登录已过期，请重新登录')
        }
      } else if (status === 403) {
        const res = error.response.data
        ElMessage.error(res?.msg || '无权访问')
      } else if (status === 500) {
        ElMessage.error('服务器内部错误')
      } else {
        ElMessage.error(error.message || '请求失败')
      }
    } else {
      ElMessage.error('网络错误')
    }
    return Promise.reject(error)
  }
)

export default request
