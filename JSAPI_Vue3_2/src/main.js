import './assets/main.css'

import { createApp } from 'vue'
import App from './App.vue'
window._AMapSecurityConfig = {
  securityJsCode: import.meta.env.VITE_AMAP_SECRET, // 高德地图安全密钥
};
createApp(App).mount('#app')
