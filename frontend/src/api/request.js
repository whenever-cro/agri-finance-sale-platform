import axios from 'axios'
import { ElMessage } from 'element-plus'
import router from '../router/index.js'
import { useUserStore } from '../store/user.js'

const request = axios.create({
  baseURL: '/api',
  timeout: 10000
})

request.interceptors.request.use(config => {
  const store = useUserStore()
  if (store.token) config.headers.Authorization = `Bearer ${store.token}`
  return config
})

request.interceptors.response.use(
  response => {
    const body = response.data
    if (body && typeof body.code === 'number' && body.code !== 200) {
      ElMessage.error(body.message || '请求失败')
      if (body.code === 401) {
        useUserStore().logout()
        router.push('/login')
      }
      return Promise.reject(body)
    }
    return body
  },
  error => {
    ElMessage.error(error.message || '网络异常')
    return Promise.reject(error)
  }
)

export default request
