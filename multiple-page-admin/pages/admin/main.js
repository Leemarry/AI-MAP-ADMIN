import { createApp } from 'vue'
import { createPinia } from 'pinia'
import piniaPluginPersistedstate from 'pinia-plugin-persistedstate'
import App from './App.vue'
import router from './router'
import './router/permission'
import '../../styles/main.scss'
import ElementPlus from 'element-plus'
import 'element-plus/dist/index.css'
// 顶部引入
import '@fortawesome/fontawesome-free/css/all.min.css'

const pinia = createPinia()
pinia.use(piniaPluginPersistedstate)

const app = createApp(App)
app.use(pinia)
app.use(router)
app.use(ElementPlus, { size: 'default', zIndex: 3000 })
app.mount('#app')
