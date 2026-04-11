import { createRouter, createWebHistory } from 'vue-router'
import LandingPage from '../views/LandingPage.vue'
import MainLayout from '../views/MainLayout.vue'

const routes = [
  {
    path: '/',
    name: 'Landing',
    component: LandingPage
  },
  {
    path: '/chat',
    name: 'Chat',
    component: MainLayout
  }
]

const router = createRouter({
  history: createWebHistory(),
  routes
})

export default router
