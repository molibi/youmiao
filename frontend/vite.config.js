import { defineConfig } from 'vite'
import vue from '@vitejs/plugin-vue'
import path from 'node:path'
import { fileURLToPath } from 'node:url'

const __dirname = path.dirname(fileURLToPath(import.meta.url))

// 前端统一通过 /api 访问后端（重写去掉 /api 前缀）
// 后端接口保持 /user/**（用户端）与 /admin/**（管理端）
const proxy = {
  '/api': {
    target: 'http://localhost:8080',
    changeOrigin: true,
    rewrite: (p) => p.replace(/^\/api/, '')
  },
  // 商品/护理图片已镜像在 frontend/public/images 下，由 Vite 直接提供；
  // 仅后台上传到本地 uploads 目录的图片需要代理到后端
  '/uploads': {
    target: 'http://localhost:8080',
    changeOrigin: true
  }
}

export default defineConfig({
  plugins: [vue()],
  resolve: {
    alias: {
      '@': path.resolve(__dirname, 'src')
    }
  },
  server: {
    port: 5173,
    proxy
  },
  preview: {
    port: 4173,
    proxy
  }
})
