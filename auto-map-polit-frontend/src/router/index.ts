import { createRouter, createWebHistory } from 'vue-router'
import type { RouteRecordRaw } from 'vue-router'
import Dashboard from '@/views/Dashboard.vue'
import DataManagement from '@/views/DataManagement.vue'
import SpatialAnalysis from '@/views/SpatialAnalysis.vue'
import MapViewer from '@/views/MapViewer.vue'

const routes: Array<RouteRecordRaw> = [
  {
    path: '/',
    name: 'Dashboard',
    component: Dashboard
  },
  {
    path: '/dashboard',
    name: 'DashboardHome',
    component: Dashboard
  },
  {
    path: '/data-management',
    name: 'DataManagement',
    component: DataManagement
  },
  {
    path: '/spatial-analysis',
    name: 'SpatialAnalysis',
    component: SpatialAnalysis
  },
  {
    path: '/map-viewer',
    name: 'MapViewer',
    component: MapViewer
  },
  // 默认重定向到仪表板
  {
    path: '/:pathMatch(.*)*',
    redirect: '/'
  }
]

const router = createRouter({
  history: createWebHistory(),
  routes
})

export default router