import { fileURLToPath, URL } from 'node:url'
import { defineConfig } from 'vite'
import vue from '@vitejs/plugin-vue'
import path from 'node:path'
import AutoImport from 'unplugin-auto-import/vite'
import Components from 'unplugin-vue-components/vite'
import { ElementPlusResolver } from 'unplugin-vue-components/resolvers'
import viteCompression from "vite-plugin-compression"

export default defineConfig({
  server: {
    port: 8023,
  },
  plugins: [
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
  resolve: {
    alias: {
      '@index': fileURLToPath(new URL('./pages/index', import.meta.url)),
      '@admin': fileURLToPath(new URL('./pages/admin', import.meta.url)),
      '@about': fileURLToPath(new URL('./pages/about', import.meta.url)),
      '@mapbox': fileURLToPath(new URL('./pages/mapbox', import.meta.url)),
      '@': fileURLToPath(new URL('./', import.meta.url)),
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
        manualChunks(id) {
          if (id.includes("node_modules")) {
            return id
              .toString()
              .split("node_modules/")[1] 
              .split("/")[0]
              .toString();
          }
        },
      },
    },
  },
})
