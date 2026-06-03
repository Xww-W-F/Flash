/**
 * 开发环境 API 模拟服务器
 * 仅在开发模式下使用，不影响生产构建
 */
import http from 'http'

const PORT = 8080

// ========== Mock 数据 ==========
const data = {
  realtimeStats: {
    todayOrders: 128, todayRevenue: 3560, onlineRiders: 23,
    activeUsers: 89, pendingOrders: 12, deliveringOrders: 8
  },
  orderTrend: {
    days: ['1日','3日','5日','7日','9日','11日','13日','15日','17日','19日','21日','23日','25日','27日','29日'],
    data: [92, 101, 88, 115, 108, 97, 126, 132, 119, 143, 128, 156, 138, 145, 128]
  },
  deliveryTypePie: [
    { value: 85, name: '外卖配送' }, { value: 42, name: '快递代取' },
    { value: 28, name: '文件送达' }, { value: 15, name: '物品配送' }
  ],
  revenueData: {
    days: ['1日','3日','5日','7日','9日','11日','13日','15日','17日','19日','21日','23日','25日','27日','29日'],
    riderIncome: [520, 580, 480, 620, 590, 520, 680, 720, 630, 780, 680, 820, 730, 780, 680],
    platformIncome: [130, 145, 120, 155, 148, 130, 170, 180, 158, 195, 170, 205, 183, 195, 170]
  },
  userList: Array.from({length: 30}, (_, i) => ({
    id: i + 1, name: `用户${i + 1}`, phone: `1380000${String(i + 1).padStart(4, '0')}`,
    role: [1,2,3,4][i % 4], status: i % 5 === 0 ? 0 : 1,
    orderCount: Math.floor(Math.random() * 100), balance: (Math.random() * 500).toFixed(2),
    createTime: '2026-05-' + String(Math.floor(Math.random() * 28) + 1).padStart(2, '0'),
    lastLogin: '2026-06-0' + Math.min(3, Math.floor(Math.random() * 4) + 1)
  })),
  auditList: Array.from({length: 8}, (_, i) => ({
    id: i + 1, name: `骑手申请人${i + 1}`, phone: `1390000${String(i + 1).padStart(4, '0')}`,
    idCard: `4503****${String(1000 + i)}`, submitTime: '2026-06-0' + (i + 1) + ' 10:30'
  })),
  merchantAuditList: Array.from({length: 6}, (_, i) => ({
    id: i + 1, name: `商家${i + 1}号店`, contact: `联系人${i + 1}`,
    phone: `1370000${String(i + 1).padStart(4, '0')}`, submitTime: '2026-06-0' + (i + 1) + ' 14:00'
  })),
  riderList: Array.from({length: 20}, (_, i) => ({
    id: i + 1, name: `骑手${i + 1}`, phone: `1360000${String(i + 1).padStart(4, '0')}`,
    status: i % 5 === 0 ? 1 : 2, onlineStatus: [0,1,2][i % 3],
    totalOrders: Math.floor(Math.random() * 500) + 100, todayOrders: Math.floor(Math.random() * 20),
    rating: (3.5 + Math.random() * 1.5).toFixed(1), onTimeRate: (85 + Math.random() * 15).toFixed(0) + '%',
    joinDate: '2026-04-' + String(Math.floor(Math.random() * 30) + 1).padStart(2, '0')
  })),
  riderLocations: Array.from({length: 18}, (_, i) => ({
    id: i + 1, name: `骑手${i + 1}`, status: [0,1,2][i % 3],
    x: 10 + Math.random() * 80, y: 10 + Math.random() * 80,
    orders: [0, 2, 1][i % 3]
  })),
  riderRanking: Array.from({length: 10}, (_, i) => ({
    rank: i + 1, name: `骑手${i + 1}`, avatar: `骑${i + 1}`,
    totalOrders: 500 - i * 30, rating: (5.0 - i * 0.1).toFixed(1),
    onTimeRate: (100 - i * 1) + '%', income: (5000 - i * 300).toFixed(0)
  })),
  orderList: Array.from({length: 50}, (_, i) => {
    const statusCodes = [2,3,4,5,6,7,8]
    const status = statusCodes[i % 7]
    return {
      id: 'FC' + String(20260602001 + i),
      type: [1,2,3,4][i % 4],
      typeName: ['外卖配送','快递代取','文件送达','物品配送'][i % 4],
      item: ['午餐套餐','快递包裹','毕业论文','日用品'][i % 4],
      receiver: ['宿舍A栋','图书馆','教学楼B','食堂'][i % 4],
      status,
      statusName: ['待支付','待接单','已接单','取货中','配送中','已送达','已完成','已取消'][status - 1],
      fee: (3 + Math.random() * 10).toFixed(2),
      rider: status > 2 ? `骑手${1 + i % 8}` : '-',
      address: ['宿舍A栋','图书馆','教学楼B','食堂'][i % 4],
      remark: ['','请放前台','电话联系',''][i % 4],
      createTime: '2026-06-03 ' + String(8 + Math.floor(i / 6)).padStart(2, '0') + ':' + String(Math.floor(Math.random() * 60)).padStart(2, '0')
    }
  }),
  anomalyOrders: [
    { id: 1, orderId: 'FC20260602001', type: 1, typeName: '超时', level: 1, rider: '张三', desc: '超时32分钟未送达', status: '待处理' },
    { id: 2, orderId: 'FC20260602003', type: 2, typeName: '负面评价', level: 1, rider: '李四', desc: '态度恶劣，物品损坏', status: '待处理' },
    { id: 3, orderId: 'FC20260602005', type: 1, typeName: '超时', level: 2, rider: '王五', desc: '超时15分钟', status: '待处理' },
    { id: 4, orderId: 'FC20260602008', type: 3, typeName: '轨迹异常', level: 3, rider: '赵六', desc: '配送路线偏离规划路径', status: '已处理' },
    { id: 5, orderId: 'FC20260602012', type: 2, typeName: '负面评价', level: 2, rider: '孙七', desc: '配送速度慢', status: '待处理' }
  ],
  orderStats: { total: 4856, today: 128, week: 856, trend: Array.from({length: 30}, () => Math.floor(Math.random() * 50 + 80)) },
  userStats: { total: 3850, newToday: 12, newWeek: 68, trend: Array.from({length: 30}, () => Math.floor(Math.random() * 30 + 10)) },
  incomeStats: { total: 25600, platform: 6400, rider: 19200, trend: Array.from({length: 30}, () => Math.floor(Math.random() * 200 + 600)) },
  dispatchLogs: [
    { orderId: 'FC20260602001', rider: '张三', score: 87.5, candidates: 5, scores: [75,60,95,88,92] },
    { orderId: 'FC20260602002', rider: '李四', score: 82.3, candidates: 4, scores: [80,70,85,75,78] },
    { orderId: 'FC20260602003', rider: '王五', score: 91.2, candidates: 6, scores: [90,85,88,95,80] },
    { orderId: 'FC20260602004', rider: '赵六', score: 78.9, candidates: 3, scores: [72,68,80,75,70] }
  ],
  riderReputation: [
    { name: '张三', rating: '4.9', goodRate: '97%', tags: ['准时', '态度好', '快速'] },
    { name: '李四', rating: '4.8', goodRate: '95%', tags: ['可靠', '细心', '礼貌'] },
    { name: '王五', rating: '4.7', goodRate: '93%', tags: ['高效', '专业', '友好'] },
    { name: '赵六', rating: '4.6', goodRate: '91%', tags: ['稳定', '耐心'] },
    { name: '孙七', rating: '4.5', goodRate: '88%', tags: ['勤快', '守时'] }
  ],
  wordCloud: [
    { text: '速度快', weight: 40 }, { text: '态度好', weight: 38 }, { text: '准时', weight: 35 },
    { text: '专业', weight: 30 }, { text: '热心', weight: 28 }, { text: '礼貌', weight: 25 },
    { text: '可靠', weight: 22 }, { text: '耐心', weight: 20 }, { text: '迟到', weight: 15, negative: true },
    { text: '慢吞吞', weight: 12, negative: true }, { text: '物品损坏', weight: 10, negative: true },
    { text: '态度差', weight: 8, negative: true }
  ],
  systemConfig: {
    delivery: { baseFee: 3.00, distanceUnitFee: 1.00, weightUnitFee: 0.50, peakHourFee: 1.00 },
    platform: { commissionRate: 0.20, timeoutMinutes: 30, riderRadiusKm: 5.0 },
    features: { smartDispatch: true, aiChatbot: true, nlOrder: true, etaPredict: true, anomalyAlert: false }
  },
  noticeList: [
    { id: 1, title: '系统升级通知', content: '平台将于6月5日凌晨2:00-4:00进行系统升级', status: 1, createTime: '2026-06-01 10:00:00', views: 156 },
    { id: 2, title: '端午假期配送安排', content: '端午节期间配送服务正常运营，部分骑手可能减少', status: 1, createTime: '2026-05-30 14:30:00', views: 342 },
    { id: 3, title: '新功能上线：AI智能派单', content: '即日起全量上线AI智能派单系统，提升配送效率30%', status: 1, createTime: '2026-05-28 09:00:00', views: 520 }
  ]
}

// ========== 路由 ==========
const routes = {
  // 认证
  'POST /auth/login': (body) => ({
    code: 200, data: {
      token: 'admin_token_' + Date.now(),
      user: { id: 1, name: '管理员', role: 4, roleName: '超级管理员', avatar: '管' }
    }
  }),
  'POST /auth/logout': () => ({ code: 200, data: { success: true } }),

  // 数据驾驶舱
  'GET /admin/statistics/realtime': () => ({ code: 200, data: data.realtimeStats }),
  'GET /admin/statistics/order-trend': () => ({ code: 200, data: data.orderTrend }),
  'GET /admin/statistics/delivery-type': () => ({ code: 200, data: data.deliveryTypePie }),
  'GET /admin/statistics/revenue': () => ({ code: 200, data: data.revenueData }),

  // 用户
  'GET /admin/user/list': () => ({ code: 200, data: data.userList }),
  'GET /admin/user/:id': (_, id) => ({ code: 200, data: data.userList.find(u => u.id === parseInt(id)) || data.userList[0] }),
  'PUT /admin/user/:id/status': () => ({ code: 200, data: { success: true } }),

  // 骑手审核
  'GET /admin/rider/audit/list': () => ({ code: 200, data: data.auditList }),
  'POST /admin/rider/audit/:id': () => ({ code: 200, data: { success: true } }),

  // 商家审核
  'GET /admin/merchant/audit/list': () => ({ code: 200, data: data.merchantAuditList }),
  'POST /admin/merchant/audit/:id': () => ({ code: 200, data: { success: true } }),

  // 骑手
  'GET /admin/rider/list': () => ({ code: 200, data: data.riderList }),
  'GET /admin/rider/:id': (_, id) => ({ code: 200, data: data.riderList.find(r => r.id === parseInt(id)) || data.riderList[0] }),
  'GET /admin/rider/location': () => ({ code: 200, data: data.riderLocations }),
  'GET /admin/rider/ranking': () => ({ code: 200, data: data.riderRanking }),

  // 订单
  'GET /admin/order/list': () => ({ code: 200, data: data.orderList }),
  'GET /admin/order/:id': (_, id) => ({ code: 200, data: data.orderList.find(o => o.id === id) || data.orderList[0] }),
  'PUT /admin/order/status': () => ({ code: 200, data: { success: true } }),
  'POST /admin/order/refund': () => ({ code: 200, data: { success: true } }),

  // 异常订单
  'GET /ai/order/anomaly': () => ({ code: 200, data: data.anomalyOrders }),
  'POST /ai/order/anomaly/:id': () => ({ code: 200, data: { success: true } }),

  // 统计
  'GET /admin/statistics/order': () => ({ code: 200, data: data.orderStats }),
  'GET /admin/statistics/user': () => ({ code: 200, data: data.userStats }),
  'GET /admin/statistics/income': () => ({ code: 200, data: data.incomeStats }),

  // AI
  'GET /ai/dispatch/logs': () => ({ code: 200, data: data.dispatchLogs }),
  'GET /ai/review/analysis': () => ({ code: 200, data: { reputation: data.riderReputation, wordCloud: data.wordCloud } }),
  'GET /ai/dispatch/explain/:orderId': () => ({ code: 200, data: data.dispatchLogs[0] }),

  // 系统设置
  'GET /admin/config': () => ({ code: 200, data: data.systemConfig }),
  'PUT /admin/config': () => ({ code: 200, data: { success: true } }),
  'GET /admin/notice/list': () => ({ code: 200, data: data.noticeList }),
  'POST /admin/notice': (body) => ({ code: 200, data: { id: Date.now(), ...body } }),
  'PUT /admin/notice/:id': () => ({ code: 200, data: { success: true } }),
  'DELETE /admin/notice/:id': () => ({ code: 200, data: { success: true } })
}

// ========== 匹配路由 ==========
function matchRoute(method, url) {
  for (const [key, handler] of Object.entries(routes)) {
    const [routeMethod, routeUrl] = key.split(' ')
    if (routeMethod !== method) continue

    // 精确匹配
    if (routeUrl === url) return { handler, params: {} }

    // 带参数的匹配
    const routeParts = routeUrl.split('/')
    const urlParts = url.split('/')
    if (routeParts.length !== urlParts.length) continue

    const params = {}
    let matched = true
    for (let i = 0; i < routeParts.length; i++) {
      if (routeParts[i].startsWith(':')) {
        params[routeParts[i].slice(1)] = urlParts[i]
      } else if (routeParts[i] !== urlParts[i]) {
        matched = false
        break
      }
    }
    if (matched) return { handler, params }
  }
  return null
}

// ========== 创建服务器 ==========
const server = http.createServer((req, res) => {
  res.setHeader('Access-Control-Allow-Origin', '*')
  res.setHeader('Access-Control-Allow-Methods', 'GET, POST, PUT, DELETE, OPTIONS')
  res.setHeader('Access-Control-Allow-Headers', 'Content-Type, Authorization')
  res.setHeader('Content-Type', 'application/json; charset=utf-8')

  if (req.method === 'OPTIONS') {
    res.writeHead(204)
    res.end()
    return
  }

  // 解析 body
  let body = ''
  req.on('data', chunk => { body += chunk })
  req.on('end', () => {
    let parsedBody = {}
    try { parsedBody = JSON.parse(body || '{}') } catch {}

    const matched = matchRoute(req.method, req.url)
    if (matched) {
      const result = matched.handler(parsedBody, ...Object.values(matched.params))
      res.writeHead(200)
      res.end(JSON.stringify(result))
    } else {
      console.log(`[API] 404: ${req.method} ${req.url}`)
      res.writeHead(404)
      res.end(JSON.stringify({ code: 404, message: 'Not Found' }))
    }
  })
})

server.listen(PORT, () => {
  console.log(`✅ 开发 API 服务器已启动: http://localhost:${PORT}`)
})
