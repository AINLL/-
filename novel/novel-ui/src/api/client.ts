import axios, { isAxiosError } from 'axios'
import type { ApiResponse } from './types'

/**
 * 开发：默认 '' + Vite 代理 /api → 8080。
 * 预览(vite preview)/生产包：默认直连 8080；后端已放行 http://localhost:* 的 CORS。
 * 同域部署可设 VITE_API_BASE 为空并由反向代理转发 /api。
 */
const baseURL =
  import.meta.env.VITE_API_BASE ?? (import.meta.env.DEV ? '' : 'http://localhost:8080')

export const http = axios.create({
  baseURL,
  timeout: 20000,
})

http.interceptors.request.use((config) => {
  const t = localStorage.getItem('novel_token')
  if (t) {
    config.headers = config.headers ?? {}
    config.headers.Authorization = `Bearer ${t}`
  }
  return config
})

/** 将 4xx/5xx 下后端 {@link ApiResponse} 的 message 转成 Error，便于界面展示校验失败原因 */
http.interceptors.response.use(
  (r) => r,
  (error: unknown) => {
    if (isAxiosError(error) && error.response?.data && typeof error.response.data === 'object') {
      const data = error.response.data as Partial<ApiResponse<unknown>>
      if (data.ok === false && typeof data.message === 'string' && data.message.length > 0) {
        return Promise.reject(new Error(data.message))
      }
    }
    return Promise.reject(error instanceof Error ? error : new Error('请求失败'))
  },
)
