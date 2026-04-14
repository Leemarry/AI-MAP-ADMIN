import { defineConfig } from 'vite'
import vue from '@vitejs/plugin-vue'

export default defineConfig({
  plugins: [vue()],
  server: {
    port: 5174,
    host: true,
    proxy: {
      '/api': {
        target: 'http://localhost:7799/ai',
        changeOrigin: true,
        rewrite: (path) => path.replace(/^\/api/, '/map')
      }
    }
  }
})
