import { createRouter, createWebHashHistory } from 'vue-router'

export const routes = [
  { path: '/login', name: 'login', component: () => import('../views/login.vue') },
  {
    path: '/', name: '首页', component: () => import('../views/index.vue'),
    children: [
      { path: '/', name: '概览', component: () => import('../views/home.vue') },
      { path: '/ocean_device', name: '海洋设备', component: () => import('../views/ocean_device/list.vue') },
      { path: '/mission_booking', name: '任务预约', component: () => import('../views/mission_booking/list.vue') },
      { path: '/mission_record', name: '观测记录', component: () => import('../views/mission_record/list.vue') },
      { path: '/news', name: '新闻资讯', component: () => import('../views/news/list.vue') },
      { path: '/syslog', name: '操作日志', component: () => import('../views/syslog/list.vue') }
    ]
  }
]

const router = createRouter({ history: createWebHashHistory(process.env.BASE_URL), routes })

// 路由守卫：未登录跳转到登录页
router.beforeEach((to, from, next) => {
  const token = localStorage.getItem('TOKEN')
  if (to.path !== '/login' && !token) {
    next('/login')
  } else if (to.path === '/login' && token) {
    next('/')
  } else {
    next()
  }
})

export default router


