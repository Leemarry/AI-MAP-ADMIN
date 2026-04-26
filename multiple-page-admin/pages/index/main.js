import { createApp } from 'vue'
import { createPinia } from 'pinia'
import App from './App.vue'
import router from './router'
import '../../styles/main.scss'
import ElementPlus from 'element-plus'
import 'element-plus/dist/index.css'

// 引入高德地图
import AMapLoader from "@amap/amap-jsapi-loader";
window._AMapSecurityConfig = {
  securityJsCode: import.meta.env.VITE_AMAP_SECRET, // 高德地图安全密钥
};
// 解决高德跨域
window.USE_CESIUMDOM = false

// 引入 FontAwesome 样式
import '@fortawesome/fontawesome-free/css/all.css'
const app = createApp(App)
app.use(createPinia())
app.use(router)
app.use(ElementPlus, { size: 'default', zIndex: 3000 })
app.mount('#app')
