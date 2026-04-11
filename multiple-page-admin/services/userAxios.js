import axios from 'axios'
import { ElMessage } from 'element-plus'

const service = axios.create({
  baseURL: '/sso',
  timeout: 15000,
  withCredentials: true
})

service.interceptors.request.use(
  config => {
    const token = localStorage.getItem('BUSINESS_TOKEN')
    if (token) {
      config.headers['Authorization'] = `Bearer ${token}`
    }
    return config
  },
  error => {
    return Promise.reject(error)
  }
)

service.interceptors.response.use(
  response => {
    return response.data
  },
  error => {
    console.error(error, error.response, error.response?.data?.message)
    const errorMsg = error.response?.data?.message || '请求失败，请稍后重试'
    ElMessage.error(errorMsg)
    if (error.response?.status === 401) {
      localStorage.removeItem('BUSINESS_TOKEN')
      const redirectUrl = error.response?.headers?.['x-redirect-url']
      if (redirectUrl) {
        window.location.href = redirectUrl
      }
    }
    return Promise.reject(error)
  }
)

export default service