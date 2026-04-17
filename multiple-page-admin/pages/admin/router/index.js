import { createRouter, createWebHashHistory } from 'vue-router'
import DashboardView from '@admin/views/dashboard/DashboardView.vue'
import UsersView from '@admin/views/users/UsersView.vue'
import AddUserView from '@admin/views/users/AddUserView.vue'
import ArticlesView from '@admin/views/articles/ArticlesView.vue'
import CategoriesView from '@admin/views/categories/CategoriesView.vue'
import EditorView from '@admin/views/editor/EditorView.vue'
import AnalysisView from '@admin/views/analysis/AnalysisView.vue'
import SettingsView from '@admin/views/settings/SettingsView.vue'
import DatabaseTableView from '@admin/views/settings/databaseTable/DatabaseTableView.vue'
import VideoManageView from '@admin/views/media/video/VideoManageView.vue'
import ImageManageView from '@admin/views/media/image/ImageManageView.vue'

const router = createRouter({
  history: createWebHashHistory(),
  routes: [
    {
      path: '/',
      name: 'dashboard',
      component: DashboardView
    },
    {
      path: '/users',
      name: 'users',
      component: UsersView
    },
    {
      path: '/users/add',
      name: 'addUser',
      component: AddUserView
    },
    {
      path: '/articles',
      name: 'articles',
      component: ArticlesView
    },
    {
      path: '/categories',
      name: 'categories',
      component: CategoriesView
    },
    {
      path: '/editor',
      name: 'editor',
      component: EditorView
    },
    {
      path: '/analysis',
      name: 'analysis',
      component: AnalysisView
    },
    {
      path: '/settings',
      name: 'settings',
      component: SettingsView
    },
    {
      path: '/database-table',
      name: 'databaseTable',
      component: DatabaseTableView
    },
    {
      path: '/media/video',
      name: 'videoManage',
      component: VideoManageView
    },
    {
      path: '/media/image',
      name: 'imageManage',
      component: ImageManageView
    }
  ]
})

export default router
