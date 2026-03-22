import axios from 'axios'
import config from '../config'

const service = axios.create({
  baseURL: config[import.meta.env.MODE].baseUrl,
  timeout: 15000
})

service.interceptors.request.use(
  config => {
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
