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
import AgentsView from '@admin/views/agents/AgentsView.vue'
import ProjectsView from '@admin/views/projects/ProjectsView.vue'
import TeamView from '@admin/views/team/TeamView.vue'
import FilesView from '@admin/views/files/FilesView.vue'
import CompanyView from '@admin/views/company/CompanyView.vue'
import MenuView from '@admin/views/menu/MenuView.vue'
import RoleView from '@admin/views/role/RoleView.vue'

const router = createRouter({
  history: createWebHashHistory(),
  routes: [
    {
      path: '/',
      name: 'dashboard',
      component: DashboardView,
      meta: { title: '仪表盘' }
    },
    {
      path: '/users',
      name: 'users',
      component: UsersView,
      meta: { title: '用户管理' }
    },
    {
      path: '/users/add',
      name: 'addUser',
      component: AddUserView,
      meta: { title: '添加用户' }
    },
    {
      path: '/articles',
      name: 'articles',
      component: ArticlesView,
      meta: { title: '文章管理' }
    },
    {
      path: '/categories',
      name: 'categories',
      component: CategoriesView,
      meta: { title: '分类管理' }
    },
    {
      path: '/editor',
      name: 'editor',
      component: EditorView,
      meta: { title: '代码编辑器' }
    },
    {
      path: '/analysis',
      name: 'analysis',
      component: AnalysisView,
      meta: { title: '数据分析' }
    },
    {
      path: '/settings',
      name: 'settings',
      component: SettingsView,
      meta: { title: '基本设置' }
    },
    {
      path: '/database-table',
      name: 'databaseTable',
      component: DatabaseTableView,
      meta: { title: '数据库表管理' }
    },
    {
      path: '/media/video',
      name: 'videoManage',
      component: VideoManageView,
      meta: { title: '视频管理' }
    },
    {
      path: '/media/image',
      name: 'imageManage',
      component: ImageManageView,
      meta: { title: '图片管理' }
    },
    {
      path: '/agents',
      name: 'agents',
      component: AgentsView,
      meta: { title: '智能体管理' }
    },
    {
      path: '/projects',
      name: 'projects',
      component: ProjectsView,
      meta: { title: '项目管理' }
    },
    {
      path: '/team',
      name: 'team',
      component: TeamView,
      meta: { title: '团队管理' }
    },
    {
      path: '/files',
      name: 'files',
      component: FilesView,
      meta: { title: '文件管理' }
    },
    {
      path: '/company',
      name: 'company',
      component: CompanyView,
      meta: { title: '公司管理' }
    },
    {
      path: '/menus',
      name: 'menus',
      component: MenuView,
      meta: { title: '菜单管理' }
    },
    {
      path: '/roles',
      name: 'roles',
      component: RoleView,
      meta: { title: '角色管理' }
    }
  ]
})

export default router
