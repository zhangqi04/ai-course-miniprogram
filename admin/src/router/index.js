import { createRouter, createWebHistory } from 'vue-router'

const routes = [
  {
    path: '/login',
    name: 'Login',
    component: () => import('@/views/login/Login.vue'),
    meta: { title: '管理员登录' }
  },
  {
    path: '/',
    component: () => import('@/views/layout/MainLayout.vue'),
    redirect: '/dashboard',
    children: [
      { path: 'dashboard',     name: 'Dashboard',    component: () => import('@/views/dashboard/Dashboard.vue'),   meta: { title: '数据看板',    icon: 'DataAnalysis' } },
      { path: 'users',         name: 'Users',        component: () => import('@/views/users/Users.vue'),           meta: { title: '用户管理',    icon: 'User' } },
      { path: 'leads',         name: 'Leads',        component: () => import('@/views/leads/Leads.vue'),           meta: { title: '线索管理',    icon: 'PhoneFilled' } },
      { path: 'course-config', name: 'CourseConfig', component: () => import('@/views/course/CourseConfig.vue'),   meta: { title: '课程配置',    icon: 'Setting' } },
      { path: 'landing-config',name: 'LandingConfig',component: () => import('@/views/landing/LandingConfig.vue'),meta: { title: '落地页配置',  icon: 'PictureFilled' } },
      { path: 'chapters',      name: 'Chapters',     component: () => import('@/views/course/Chapters.vue'),       meta: { title: '章节管理',    icon: 'Document' } },
      { path: 'trial-lessons', name: 'TrialLessons', component: () => import('@/views/trial/TrialLessons.vue'),    meta: { title: '试听课管理',  icon: 'VideoPlay' } },
      { path: 'coupons',       name: 'Coupons',      component: () => import('@/views/coupons/Coupons.vue'),       meta: { title: '优惠券管理',  icon: 'Ticket' } },
      { path: 'reviews',       name: 'Reviews',      component: () => import('@/views/reviews/Reviews.vue'),       meta: { title: '评价管理',    icon: 'ChatLineSquare' } },
      { path: 'channels',      name: 'Channels',     component: () => import('@/views/channels/Channels.vue'),      meta: { title: '来源渠道',    icon: 'Connection' } },
      { path: 'qrcodes',       name: 'Qrcodes',      component: () => import('@/views/qrcodes/Qrcodes.vue'),       meta: { title: '二维码管理',  icon: 'Camera' } },
      { path: 'orders',        name: 'Orders',       component: () => import('@/views/orders/Orders.vue'),         meta: { title: '订单管理',    icon: 'List' } },
      { path: 'actions',       name: 'Actions',      component: () => import('@/views/actions/Actions.vue'),       meta: { title: '行为埋点',    icon: 'TrendCharts' } },
    ]
  }
]

const router = createRouter({
  history: createWebHistory(),
  routes
})

router.beforeEach((to, from, next) => {
  const token = localStorage.getItem('admin_token')
  if (to.name !== 'Login' && !token) {
    next('/login')
  } else if (to.name === 'Login' && token) {
    next('/dashboard')
  } else {
    document.title = to.meta.title ? `${to.meta.title} | AI课程管理后台` : 'AI课程管理后台'
    next()
  }
})

export default router
