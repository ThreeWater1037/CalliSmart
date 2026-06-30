import axios from 'axios'
import { useUserStore } from '@/stores'
import { ElMessage } from 'element-plus'
import router from '@/router'
const baseURL = import.meta.env.VITE_API_BASE_URL || '/api'
const instance = axios.create({
  baseURL,
  timeout: 10000
})

// 请求拦截器
instance.interceptors.request.use(
  (config) => {
    const useStore = useUserStore()
    if (useStore.token) {
      config.headers.Authorization = `Bearer ${useStore.token}`
    }
    return config
  },
  (err) => Promise.reject(err)
)

// 响应拦截器：接受到响应之后会执行一些操作，处理业务失败或者其他错误
instance.interceptors.response.use(
  (res) => {
    if (res.data.msg === 'success') {
      return res
    }
    ElMessage.error(res.data.msg || '服务异常')
    return Promise.reject(res.data)
  },
  (err) => {
    if (err.response?.status === 401) {
      router.push('/login')
    }

    ElMessage.error(err.response?.data?.msg || err.response?.data?.message || '服务异常')
    return Promise.reject(err)
  }
)

export default instance//将配置好的axios暴露
export { baseURL }//暴露根目录
