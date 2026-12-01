import axios from 'axios'
import { ElMessage } from 'element-plus'

// 统一请求实例：baseURL 指向后端 /api，经 vite 代理转发
const request = axios.create({
  baseURL: '/api',
  timeout: 10000
})

// 响应拦截器：解包统一 Result 结构
request.interceptors.response.use(
  (response) => {
    const res = response.data
    if (res.code !== 0) {
      ElMessage.error(res.message || '请求失败')
      return Promise.reject(new Error(res.message || '请求失败'))
    }
    return res.data
  },
  (error) => {
    ElMessage.error(error.message || '网络错误')
    return Promise.reject(error)
  }
)

export default request
