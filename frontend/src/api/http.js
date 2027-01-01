import axios from 'axios'
import { ElMessage } from 'element-plus'
import 'element-plus/es/components/message/style/css'

const http = axios.create({ baseURL: '/api', timeout: 15000 })
const key = 'campus-kit:token'
export const session = {
  read: () => sessionStorage.getItem(key),
  write: token => sessionStorage.setItem(key, token),
  clear: () => sessionStorage.removeItem(key)
}

http.interceptors.request.use(config => {
  const token = session.read()
  if (token && !config.guest) config.headers.Authorization = 'Bearer ' + token
  return config
})

// 统一拆包。文件接口成功时使用 Blob，错误时仍是 JSON。
http.interceptors.response.use(
  response => {
    const data = response.data
    if (data instanceof Blob) return data
    if (data?.code === 200) return data.data
    const message = data?.message || '服务暂不可用，请稍后重试'
    ElMessage.error(message)
    return Promise.reject(new Error(message))
  },
  async error => {
    const { config, response } = error
    let data = response?.data
    if (data instanceof Blob) {
      try { data = JSON.parse(await data.text()) } catch { data = null }
    }
    let message = data?.message || (error.code === 'ECONNABORTED' ? '请求超时，请重试' : '连接失败，请检查网络及后端服务')
    if (response?.status === 401 && !config.guest) {
      // 防止旧会话的响应把刚切换的用户登出。
      if (config.headers.Authorization === 'Bearer ' + session.read()) {
        session.clear()
        window.dispatchEvent(new Event('session-expired'))
        message = '登录已失效，请重新登录'
      } else return Promise.reject(error)
    }
    ElMessage.error(message)
    return Promise.reject(error)
  }
)

export function upload(url, files, multiple = false) {
  const body = new FormData()
  files.forEach(file => body.append(multiple ? 'files' : 'file', file))
  return http.post(url, body, { timeout: 60000 })
}

export async function download(url, name, params) {
  const blob = await http.get(url, { params, responseType: 'blob', timeout: 60000 })
  const link = document.createElement('a')
  link.href = URL.createObjectURL(blob)
  link.download = name
  link.click()
  setTimeout(() => URL.revokeObjectURL(link.href), 10000)
}

export default http
