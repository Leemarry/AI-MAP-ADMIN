import { createRouter, createWebHashHistory } from 'vue-router'
import MapView from '../views/MapView.vue'
import MarkersView from '../views/MarkersView.vue'
import DrawView from '../views/DrawView.vue'
import EditorView from '../views/EditorView.vue'
import DataAnnotationView from '../views/data-annotation/DataAnnotationView.vue'
import DataManagementView from '../views/data-management/DataManagementView.vue'
import GeojsonRouteView from '../views/route-management/GeojsonRouteView.vue'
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
      path: '/data-annotation',
      name: 'dataAnnotation',
      component: DataAnnotationView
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
      path: '/geojson-route',
      name: 'geojsonRoute',
      component: GeojsonRouteView
    },
    {
      path: '/kmz-route',
      name: 'kmzRoute',
      component: KmzRouteView
    }
  ]
})

export default router
