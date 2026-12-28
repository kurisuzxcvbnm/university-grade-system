import { createRouter, createWebHistory } from 'vue-router'
import { useUserStore } from '../store/user'

const routes = [
  { path: '/', redirect: '/dashboard' },
  { path: '/login', name: 'login', component: () => import('../views/Login.vue'), meta: { public: true } },
  {
    path: '/',
    component: () => import('../layout/MainLayout.vue'),
    children: [
      { path: 'dashboard', name: 'dashboard', component: () => import('../views/Dashboard.vue'), meta: { title: '工作台', icon: 'DataBoard' } },
      { path: 'grades', name: 'grades', component: () => import('../views/Grades.vue'), meta: { title: '成绩管理', icon: 'EditPen', roles: ['ADMIN', 'TEACHER', 'STUDENT'] } },
      { path: 'statistics', name: 'statistics', component: () => import('../views/Statistics.vue'), meta: { title: '成绩分析', icon: 'TrendCharts', roles: ['ADMIN', 'TEACHER'] } },
      { path: 'transcript', name: 'transcript', component: () => import('../views/Transcript.vue'), meta: { title: '成绩单与绩点', icon: 'Document', roles: ['ADMIN', 'STUDENT'] } },
      { path: 'enrollments', name: 'enrollments', component: () => import('../views/Enrollments.vue'), meta: { title: '选课管理', icon: 'Collection', roles: ['ADMIN', 'TEACHER'] } },
      { path: 'appeals', name: 'appeals', component: () => import('../views/Appeals.vue'), meta: { title: '成绩复核', icon: 'WarningFilled', roles: ['ADMIN', 'TEACHER', 'STUDENT'] } },
      { path: 'academic', name: 'academic', component: () => import('../views/AcademicData.vue'), meta: { title: '基础数据', icon: 'Grid', roles: ['ADMIN'] } },
      { path: 'logs', name: 'logs', component: () => import('../views/Logs.vue'), meta: { title: '操作日志', icon: 'Tickets', roles: ['ADMIN'] } },
      { path: 'profile', name: 'profile', component: () => import('../views/Profile.vue'), meta: { title: '个人中心', icon: 'User' } }
    ]
  }
]

const router = createRouter({
  history: createWebHistory(),
  routes
})

router.beforeEach(async (to, from, next) => {
  const store = useUserStore()
  if (to.meta.public) return next()
  if (!store.token) return next('/login')
  try {
    if (!store.user) await store.loadUser()
    if (!store.meta) await store.loadMeta()
  } catch (e) {
    store.logout()
    return next('/login')
  }
  if (to.meta.roles && !to.meta.roles.includes(store.user?.role)) {
    return next('/dashboard')
  }
  next()
})

export default router
