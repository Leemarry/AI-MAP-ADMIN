import { createRouter, createWebHashHistory } from 'vue-router'
import MapView from '../views/MapView.vue'
import MarkersView from '../views/MarkersView.vue'
import DrawView from '../views/DrawView.vue'
import EditorView from '../views/EditorView.vue'

const router = createRouter({
  history: createWebHashHistory(),
  routes: [
    {
      path: '/',
      name: 'map',
      component: MapView
    },
    {
      path: '/markers',
      name: 'markers',
      component: MarkersView
    },
    {
      path: '/draw',
      name: 'draw',
      component: DrawView
    },
    {
      path: '/editor',
      name: 'editor',
      component: EditorView
    }
  ]
})

export default router
