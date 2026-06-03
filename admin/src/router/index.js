import { createRouter, createWebHistory } from 'vue-router'

const Layout = () => import('@/layouts/AdminLayout.vue')
const Login = () => import('@/views/login/index.vue')
const Dashboard = () => import('@/views/dashboard/index.vue')
const UserList = () => import('@/views/user/UserList.vue')
const UserDetail = () => import('@/views/user/UserDetail.vue')
const RiderAudit = () => import('@/views/user/RiderAudit.vue')
const MerchantAudit = () => import('@/views/user/MerchantAudit.vue')
const RiderList = () => import('@/views/rider/RiderList.vue')
const RiderDetail = () => import('@/views/rider/RiderDetail.vue')
const RiderMap = () => import('@/views/rider/RiderMap.vue')
const RiderRanking = () => import('@/views/rider/RiderRanking.vue')
const OrderList = () => import('@/views/order/OrderList.vue')
const OrderDetail = () => import('@/views/order/OrderDetail.vue')
const OrderAnomaly = () => import('@/views/order/OrderAnomaly.vue')
const Statistics = () => import('@/views/statistics/index.vue')
const AiDashboard = () => import('@/views/ai/index.vue')
const SystemConfig = () => import('@/views/config/index.vue')

const routes = [
  {
    path: '/login',
    name: 'Login',
    component: Login,
    meta: { title: '登录', public: true }
  },
  {
    path: '/',
    component: Layout,
    redirect: '/dashboard',
    children: [
      { path: 'dashboard', name: 'Dashboard', component: Dashboard, meta: { title: '数据驾驶舱' } },
      { path: 'user/list', name: 'UserList', component: UserList, meta: { title: '用户列表' } },
      { path: 'user/:id', name: 'UserDetail', component: UserDetail, meta: { title: '用户详情', hidden: true } },
      { path: 'audit/rider', name: 'RiderAudit', component: RiderAudit, meta: { title: '骑手审核' } },
      { path: 'audit/merchant', name: 'MerchantAudit', component: MerchantAudit, meta: { title: '商家审核' } },
      { path: 'rider/list', name: 'RiderList', component: RiderList, meta: { title: '骑手列表' } },
      { path: 'rider/:id', name: 'RiderDetail', component: RiderDetail, meta: { title: '骑手详情', hidden: true } },
      { path: 'rider/map', name: 'RiderMap', component: RiderMap, meta: { title: '实时位置监控' } },
      { path: 'rider/ranking', name: 'RiderRanking', component: RiderRanking, meta: { title: '骑手排行榜' } },
      { path: 'order/list', name: 'OrderList', component: OrderList, meta: { title: '订单列表' } },
      { path: 'order/:id', name: 'OrderDetail', component: OrderDetail, meta: { title: '订单详情', hidden: true } },
      { path: 'order/anomaly', name: 'OrderAnomaly', component: OrderAnomaly, meta: { title: '异常订单' } },
      { path: 'statistics', name: 'Statistics', component: Statistics, meta: { title: '数据统计' } },
      { path: 'ai', name: 'AiDashboard', component: AiDashboard, meta: { title: 'AI 运营看板' } },
      { path: 'config', name: 'SystemConfig', component: SystemConfig, meta: { title: '系统设置' } }
    ]
  }
]

const router = createRouter({
  history: createWebHistory(),
  routes
})

// 路由守卫
router.beforeEach((to, _from, next) => {
  document.title = to.meta.title ? `${to.meta.title} - 闪送校园管理后台` : '闪送校园管理后台'

  // 公开页面直接放行
  if (to.meta.public) {
    next()
    return
  }

  // 检查登录状态
  const token = localStorage.getItem('admin_token')
  if (!token) {
    next('/login')
    return
  }

  next()
})

export default router
