import { createRouter, createWebHistory } from 'vue-router'
import LoginView from '../views/LoginView.vue'
import PortalView from '../views/PortalView.vue'

const router = createRouter({
  history: createWebHistory(),
  routes: [
    {
      path: '/',
      redirect: '/login'
    },
    {
      path: '/login',
      name: 'login',
      component: LoginView
    },
    {
      path: '/portal',
      name: 'portal',
      component: PortalView
    },
    {
      path: '/:pathMatch(.*)*',
      name: 'notFound',
      beforeEnter: (to) => {
        return { path: '/login', replace: true }
      }
    }
  ]
})

router.beforeEach((to, from, next) => {
  if (to.name === 'notFound') {
    next({ path: '/login', replace: true })
  } else {
    next()
  }
})

export default router
