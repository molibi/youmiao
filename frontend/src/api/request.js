import axios from 'axios'
import { ElMessage } from 'element-plus'

const USER_TOKEN_KEY = 'youmiao_user_token'
const ADMIN_TOKEN_KEY = 'youmiao_admin_token'

function createRequest(tokenKey, tokenHeader, loginPath) {
  const service = axios.create({
    baseURL: '/api',
    timeout: 20000
  })

  service.interceptors.request.use((config) => {
    const token = localStorage.getItem(tokenKey)
    if (token) {
      config.headers[tokenHeader] = token
    }
    return config
  })

  service.interceptors.response.use(
    (response) => {
      const res = response.data
      if (res && typeof res === 'object' && 'code' in res) {
        if (res.code === 1) {
          return res.data
        }
        const msg = res.msg || '操作失败，请稍后再试'
        ElMessage.error(msg)
        return Promise.reject(new Error(msg))
      }
      return res
    },
    (error) => {
      const status = error.response?.status
      if (status === 401) {
        localStorage.removeItem(tokenKey)
        if (!window.location.pathname.startsWith(loginPath)) {
          const redirect = encodeURIComponent(window.location.pathname + window.location.search)
          ElMessage.warning('登录已失效，请重新登录')
          window.location.href = `${loginPath}?redirect=${redirect}`
        } else {
          ElMessage.error('账号或密码有误，请重新登录')
        }
      } else if (status === 404) {
        ElMessage.error('接口不存在，请确认后端服务已启动')
      } else {
        ElMessage.error(error.response?.data?.msg || error.message || '网络开小差了，请稍后再试')
      }
      return Promise.reject(error)
    }
  )
  return service
}

export const userHttp = createRequest(USER_TOKEN_KEY, 'authentication', '/user/login')
export const adminHttp = createRequest(ADMIN_TOKEN_KEY, 'token', '/admin/login')

export { USER_TOKEN_KEY, ADMIN_TOKEN_KEY }
