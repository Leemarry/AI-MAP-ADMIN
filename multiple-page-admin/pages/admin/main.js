import { createApp } from 'vue'
import { createPinia } from 'pinia'
import piniaPluginPersistedstate from 'pinia-plugin-persistedstate'
import App from './App.vue'
import router from './router'
import './router/permission'
import '../../styles/main.scss'
import ElementPlus from 'element-plus'
// 注意：不再引入 element-plus/dist/index.css 和 element-plus/theme-chalk/dark/css-vars.css
// 我们完全使用自己定义的主题覆盖 Element Plus 的默认样式
import '@fortawesome/fontawesome-free/css/all.min.css'
import { useThemeStore } from '../../stores'

const pinia = createPinia()
pinia.use(piniaPluginPersistedstate)

const app = createApp(App)
app.use(pinia)

// 初始化主题
const themeStore = useThemeStore(pinia)
themeStore.setTheme(themeStore.theme)

app.use(router)
app.use(ElementPlus, { size: 'default', zIndex: 3000 })
app.mount('#app')
