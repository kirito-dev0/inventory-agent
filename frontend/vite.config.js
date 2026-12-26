import { defineConfig } from 'vite'
import vue from '@vitejs/plugin-vue'

export default defineConfig({
  plugins: [vue()],
  server: {
    port: 5173,
    proxy: {
      '/biz': { target: 'http://localhost:8080', rewrite: p => p.replace(/^\/biz/, '') },
      '/agent': { target: 'http://localhost:8082', rewrite: p => p.replace(/^\/agent/, '') },
      '/inspect/api': { target: 'http://localhost:8083', rewrite: p => p.replace(/^\/inspect/, '') }
    }
  }
})
