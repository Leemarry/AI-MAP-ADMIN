import axios from 'axios'

const service = axios.create({
  baseURL: '/file',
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
    return Promise.reject(error)
  }
)

export default service
