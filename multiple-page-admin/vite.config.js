import { fileURLToPath, URL } from 'node:url'
import { defineConfig } from 'vite'
import vue from '@vitejs/plugin-vue'
import path from 'node:path'
import AutoImport from 'unplugin-auto-import/vite'
import Components from 'unplugin-vue-components/vite'
import { ElementPlusResolver } from 'unplugin-vue-components/resolvers'
import viteCompression from "vite-plugin-compression"
import VueDevTools from 'vite-plugin-vue-devtools' // 引入 VueDevTools 插件


export default defineConfig({
  server: {
    port: 8023,
    open: '/index.html',
    proxy: {
      '/sso': {
        target: 'http://localhost:7700',
        changeOrigin: true
      },
      '/file': {
        target: 'http://localhost:7700',
        changeOrigin: true
      },
      '/sys': {
        target: 'http://localhost:7700',
        changeOrigin: true
      },
      '/ai': {
        target: 'http://localhost:7799',
        changeOrigin: true
      }
    }
  },
  plugins: [
    VueDevTools(), // 必须放在 vue() 前面
    vue(),
    viteCompression({
      verbose: true,
      disable: false,
      threshold: 10240,
      algorithm: "gzip",
      ext: ".gz",
    }),
    AutoImport({
      resolvers: [ElementPlusResolver()],
    }),
    Components({
      resolvers: [ElementPlusResolver()],
    }),
  ],
  optimizeDeps: {
    exclude: ['fontawesome-free'] // 跳过字体优化
  },
  resolve: {
    alias: {
      '@index': fileURLToPath(new URL('./pages/index', import.meta.url)),
      '@admin': fileURLToPath(new URL('./pages/admin', import.meta.url)),
      '@about': fileURLToPath(new URL('./pages/about', import.meta.url)),
      '@mapbox': fileURLToPath(new URL('./pages/mapbox', import.meta.url)),
      '@': fileURLToPath(new URL('./', import.meta.url)),
    },
    extensions: ['.js', '.vue', '.json']
  },
  css: {
    preprocessorOptions: {
      scss: {
        additionalData: `@use "@/styles/design-tokens.scss" as *;`
      }
    }
  },
  build: {
    chunkSizeWarningLimit: 1500,
    rollupOptions: {
      input: {
        index: path.resolve(__dirname, 'index.html'),
        admin: path.resolve(__dirname, 'admin.html'),
        about: path.resolve(__dirname, 'about.html'),
        mapbox: path.resolve(__dirname, 'mapbox.html')
      },
      output: {
        chunkFileNames: (chunkInfo) => {
          const name = chunkInfo.name
          if (['vue-vendor', 'element-plus', 'mapbox', 'utils'].includes(name)) {
            return `assets/js/vendor/[name]-[hash].js`
          }
          return `assets/js/chunks/[name]-[hash].js`
        },
        entryFileNames: (chunkInfo) => {
          const name = chunkInfo.name
          return `assets/js/${name}/[name]-[hash].js`
        },
        assetFileNames: (assetInfo) => {
          const info = assetInfo.name.split('.')
          let extType = info[info.length - 1]
          if (/\.(mp4|webm|ogg|mp3|wav|flac|aac)(\?.*)?$/i.test(assetInfo.name)) {
            extType = 'media'
          } else if (/\.(png|jpe?g|gif|svg|webp)(\?.*)?$/i.test(assetInfo.name)) {
            extType = 'images'
          } else if (/\.(woff2?|eot|ttf|otf)(\?.*)?$/i.test(assetInfo.name)) {
            extType = 'fonts'
          } else if (/\.(css)(\?.*)?$/i.test(assetInfo.name)) {
            extType = 'css'
          }
          return `assets/${extType}/[name]-[hash][extname]`
        },
        manualChunks: {
          'vue-vendor': ['vue', 'vue-router', 'pinia'],
          'element-plus': ['element-plus'],
          'mapbox': ['mapbox-gl', '@turf/turf'],
          'utils': ['axios', 'marked', 'codemirror']
        },
      },
    },
  },
})