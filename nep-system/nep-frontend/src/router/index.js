import { createRouter, createWebHistory } from 'vue-router'
import { hasRole, isLoggedIn, ROLES } from '@/utils/auth'

const routes = [
  { path: '/', redirect: '/home' },
  { path: '/home', name: 'Home', component: () => import('@/views/HomeView.vue'), meta: { title: '系统首页', public: true } },

  { path: '/neps', name: 'NEPS', component: () => import('@/views/NepsView.vue'), meta: { title: '公众监督员端', role: ROLES.SUPERVISOR } },
  { path: '/neps/login', name: 'NepsLogin', component: () => import('@/views/NepsView.vue'), meta: { title: '监督员登录', public: true } },
  { path: '/neps/register', name: 'NepsRegister', component: () => import('@/views/NepsView.vue'), meta: { title: '监督员注册', public: true } },
  { path: '/neps/feedback', name: 'NepsFeedback', component: () => import('@/views/NepsView.vue'), meta: { title: '提交监督信息', role: ROLES.SUPERVISOR } },
  { path: '/neps/history', name: 'NepsHistory', component: () => import('@/views/NepsView.vue'), meta: { title: '我的历史反馈', role: ROLES.SUPERVISOR } },

  { path: '/nepg', name: 'NEPG', component: () => import('@/views/NepgView.vue'), meta: { title: 'AQI检测网格员端', role: ROLES.GRID } },
  { path: '/nepg/login', name: 'NepgLogin', component: () => import('@/views/NepgView.vue'), meta: { title: '网格员登录', public: true } },
  { path: '/nepg/tasks', name: 'NepgTasks', component: () => import('@/views/NepgView.vue'), meta: { title: '我的任务', role: ROLES.GRID } },
  { path: '/nepg/task/:id', name: 'NepgTaskDetail', component: () => import('@/views/NepgView.vue'), meta: { title: '任务详情', role: ROLES.GRID } },
  { path: '/nepg/aqi-submit/:feedbackId?', name: 'NepgAqiSubmit', component: () => import('@/views/NepgView.vue'), meta: { title: '提交实测AQI', role: ROLES.GRID } },

  { path: '/nepm', name: 'NEPM', component: () => import('@/views/NepmView.vue'), meta: { title: '系统管理端', role: ROLES.ADMIN } },
  { path: '/nepm/login', name: 'NepmLogin', component: () => import('@/views/NepmView.vue'), meta: { title: '管理员登录', public: true } },
  { path: '/nepm/feedback', name: 'NepmFeedback', component: () => import('@/views/NepmView.vue'), meta: { title: '公众监督数据管理', role: ROLES.ADMIN } },
  { path: '/nepm/aqi', name: 'NepmAqi', component: () => import('@/views/NepmView.vue'), meta: { title: '确认AQI数据管理', role: ROLES.ADMIN } },
  { path: '/nepm/stat', name: 'NepmStat', component: () => import('@/views/NepmView.vue'), meta: { title: '统计数据管理', role: ROLES.ADMIN } },

  { path: '/nepv', name: 'NEPV', component: () => import('@/views/NepvView.vue'), meta: { title: '可视化大屏', public: true } }
]

const loginByRole = {
  [ROLES.SUPERVISOR]: '/neps/login',
  [ROLES.GRID]: '/nepg/login',
  [ROLES.ADMIN]: '/nepm/login'
}

const router = createRouter({
  history: createWebHistory(),
  routes
})

router.beforeEach(to => {
  if (to.meta.public) return true
  const role = to.meta.role
  if (!isLoggedIn()) return { path: loginByRole[role] || '/home', query: { redirect: to.fullPath } }
  if (role && !hasRole(role)) return { path: loginByRole[role] || '/home' }
  return true
})

router.afterEach(to => {
  document.title = to.meta.title ? `${to.meta.title} - NEP` : 'NEP'
})

export default router
