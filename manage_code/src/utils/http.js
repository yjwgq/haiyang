import axios from 'axios'
import { ElMessage } from 'element-plus'
import router from '../router'

const http = axios.create({
  baseURL: process.env.VUE_APP_BASE_API || 'http://127.0.0.1:8080',
  timeout: 20000
})

http.interceptors.request.use(config => {
  const token = localStorage.getItem('TOKEN')
  if (token) {
    config.headers['token'] = token
  }
  return config
}, err => {
  return Promise.reject(err)
})

http.interceptors.response.use(
  resp => resp.data, 
  err => {
    // 处理 401 未授权错误
    if (err.response && err.response.status === 401) {
      ElMessage.error('未登录或会话已过期，请重新登录')
      localStorage.removeItem('TOKEN')
      localStorage.removeItem('USERNAME')
      localStorage.removeItem('ROLE')
      router.push('/login')
    }
    return Promise.reject(err)
  }
)

export default http


