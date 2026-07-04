import { createRouter, createWebHistory } from 'vue-router'

const routes = [
  {
    path: '/',
    redirect: '/home'
  },
  {
    path: '/home',
    name: 'Home',
    component: () => import('@/views/HomeView.vue'),
    meta: { title: '系统首页' }
  },
  {
    path: '/neps',
    name: 'NEPS',
    component: () => import('@/views/NepsView.vue'),
    meta: { title: '公众监督员端' }
  },
  {
    path: '/nepg',
    name: 'NEPG',
    component: () => import('@/views/NepgView.vue'),
    meta: { title: 'AQI检测网格员端' }
  },
  {
    path: '/nepm',
    name: 'NEPM',
    component: () => import('@/views/NepmView.vue'),
    meta: { title: '系统管理端' }
  },
  {
    path: '/nepv',
    name: 'NEPV',
    component: () => import('@/views/NepvView.vue'),
    meta: { title: '可视化大屏' }
  }
]

const router = createRouter({
  history: createWebHistory(),
  routes
})

router.afterEach(to => {
  document.title = to.meta.title ? `${to.meta.title} - NEP` : 'NEP'
})

export default router
