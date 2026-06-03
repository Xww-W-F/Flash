import { createRouter, createWebHistory } from 'vue-router'

const routes = [
  {
    path: '/login',
    name: 'Login',
    component: () => import('@/views/Login.vue'),
    meta: { title: '登录', public: true }
  },
  {
    path: '/',
    name: 'Home',
    component: () => import('@/views/Home.vue'),
    meta: { title: '首页' }
  },
  {
    path: '/order/create',
    name: 'CreateOrder',
    component: () => import('@/views/CreateOrder.vue'),
    meta: { title: '下单' }
  },
  {
    path: '/order/list',
    name: 'OrderList',
    component: () => import('@/views/OrderList.vue'),
    meta: { title: '我的订单' }
  },
  {
    path: '/order/:id',
    name: 'OrderDetail',
    component: () => import('@/views/OrderDetail.vue'),
    meta: { title: '订单详情' }
  },
  {
    path: '/profile',
    name: 'Profile',
    component: () => import('@/views/Profile.vue'),
    meta: { title: '个人中心' }
  },
  {
    path: '/address',
    name: 'Address',
    component: () => import('@/views/Address.vue'),
    meta: { title: '地址管理' }
  },
  {
    path: '/rider/apply',
    name: 'RiderApply',
    component: () => import('@/views/RiderApply.vue'),
    meta: { title: '申请骑手' }
  },
  {
    path: '/rider/orders',
    name: 'RiderOrders',
    component: () => import('@/views/RiderOrders.vue'),
    meta: { title: '骑手接单' }
  },
  {
    path: '/wallet',
    name: 'Wallet',
    component: () => import('@/views/Wallet.vue'),
    meta: { title: '我的钱包' }
  }
]

const router = createRouter({
  history: createWebHistory(),
  routes
})

// 路由守卫
router.beforeEach((to, _from, next) => {
  document.title = to.meta.title ? `${to.meta.title} - 闪送校园` : '闪送校园'

  if (to.meta.public) {
    next()
    return
  }

  const token = localStorage.getItem('user_token')
  if (!token) {
    next('/login')
    return
  }

  next()
})

export default router
