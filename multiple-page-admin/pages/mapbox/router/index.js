import { createRouter, createWebHashHistory } from 'vue-router'
import MapView from '../views/MapView.vue'
import MarkersView from '../views/MarkersView.vue'
import DrawView from '../views/DrawView.vue'
import EditorView from '../views/EditorView.vue'
import DataManagementView from '../views/data-management/DataManagementView.vue'
import KmzRouteView from '../views/route-management/KmzRouteView.vue'

const router = createRouter({
  history: createWebHashHistory(),
  routes: [
    {
      path: '/',
      name: 'map',
      component: MapView
    },
    {
      path: '/data-management',
      name: 'dataManagement',
      component: DataManagementView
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
    },
    {
      path: '/kmz-route',
      name: 'kmzRoute',
      component: KmzRouteView
    }
  ]
})

export default router
