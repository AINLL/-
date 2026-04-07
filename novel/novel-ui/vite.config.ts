import { defineConfig } from 'vite'
import vue from '@vitejs/plugin-vue'
import { fileURLToPath, URL } from 'node:url'

const apiProxy = {
  '/api': { target: 'http://localhost:8080', changeOrigin: true },
} as const

export default defineConfig({
  plugins: [vue()],
  resolve: {
    alias: { '@': fileURLToPath(new URL('./src', import.meta.url)) },
  },
  server: {
    port: 5173,
    proxy: { ...apiProxy },
  },
  /** `vite preview` 默认不走 devServer；不配则相对路径 /api 会打到预览端口自身导致 403/404 */
  preview: {
    proxy: { ...apiProxy },
  },
})
