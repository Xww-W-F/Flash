import request from './request'

// ========== 数据驾驶舱 ==========

/** 获取实时统计数据 */
export function getRealtimeStats() {
  return request.get('/admin/statistics/realtime')
}

/** 获取订单趋势数据 */
export function getOrderTrend(params) {
  return request.get('/admin/statistics/order-trend', { params })
}

// ========== 用户管理 ==========

/** 获取用户列表 */
export function getUserList(params) {
  return request.get('/admin/user/list', { params })
}

/** 获取用户详情 */
export function getUserDetail(id) {
  return request.get(`/admin/user/${id}`)
}

/** 禁用/启用用户 */
export function toggleUserStatus(id, status) {
  return request.put(`/admin/user/${id}/status`, { status })
}

// ========== 骑手审核 ==========

/** 获取骑手审核列表 */
export function getRiderAuditList(params) {
  return request.get('/admin/rider/audit/list', { params })
}

/** 骑手审核操作 */
export function auditRider(id, data) {
  return request.post(`/admin/rider/audit/${id}`, data)
}

// ========== 商家审核 ==========

/** 获取商家审核列表 */
export function getMerchantAuditList(params) {
  return request.get('/admin/merchant/audit/list', { params })
}

/** 商家审核操作 */
export function auditMerchant(id, data) {
  return request.post(`/admin/merchant/audit/${id}`, data)
}

// ========== 骑手管理 ==========

/** 获取骑手列表 */
export function getRiderList(params) {
  return request.get('/admin/rider/list', { params })
}

/** 获取骑手详情 */
export function getRiderDetail(id) {
  return request.get(`/admin/rider/${id}`)
}

/** 获取骑手实时位置 */
export function getRiderLocations() {
  return request.get('/admin/rider/location')
}

/** 获取骑手排行榜 */
export function getRiderRanking(params) {
  return request.get('/admin/rider/ranking', { params })
}

// ========== 订单管理 ==========

/** 获取订单列表 */
export function getOrderList(params) {
  return request.get('/admin/order/list', { params })
}

/** 获取订单详情 */
export function getOrderDetail(id) {
  return request.get(`/admin/order/${id}`)
}

/** 修改订单状态 */
export function updateOrderStatus(id, data) {
  return request.put(`/admin/order/status`, { orderId: id, ...data })
}

/** 订单退款 */
export function refundOrder(id, data) {
  return request.post(`/admin/order/refund`, { orderId: id, ...data })
}

/** 获取异常订单列表 */
export function getAnomalyOrderList(params) {
  return request.get('/ai/order/anomaly', { params })
}

/** 处理异常订单 */
export function handleAnomaly(id, data) {
  return request.post(`/ai/order/anomaly/${id}`, data)
}

// ========== 数据统计 ==========

/** 获取订单统计 */
export function getOrderStatistics(params) {
  return request.get('/admin/statistics/order', { params })
}

/** 获取用户统计 */
export function getUserStatistics(params) {
  return request.get('/admin/statistics/user', { params })
}

/** 获取收入统计 */
export function getIncomeStatistics(params) {
  return request.get('/admin/statistics/income', { params })
}

/** 导出统计数据 */
export function exportStatistics(type, params) {
  return request.get(`/admin/statistics/${type}/export`, {
    params,
    responseType: 'blob'
  })
}

// ========== AI 运营 ==========

/** 获取客服会话分析 */
export function getChatAnalysis(params) {
  return request.get('/ai/chat/analysis', { params })
}

/** 获取派单决策日志 */
export function getDispatchLogs(params) {
  return request.get('/ai/dispatch/logs', { params })
}

/** 获取派单决策详情 */
export function getDispatchExplain(orderId) {
  return request.get(`/ai/dispatch/explain/${orderId}`)
}

/** 获取ETA预测数据 */
export function getEtaPredict(params) {
  return request.get('/ai/eta/predict', { params })
}

/** 获取评价分析 */
export function getReviewAnalysis(params) {
  return request.get('/ai/review/analysis', { params })
}

// ========== 系统设置 ==========

/** 获取系统配置 */
export function getConfig() {
  return request.get('/admin/config')
}

/** 保存系统配置 */
export function saveConfig(data) {
  return request.put('/admin/config', data)
}

/** 获取公告列表 */
export function getNoticeList(params) {
  return request.get('/admin/notice/list', { params })
}

/** 创建公告 */
export function createNotice(data) {
  return request.post('/admin/notice', data)
}

/** 更新公告 */
export function updateNotice(id, data) {
  return request.put(`/admin/notice/${id}`, data)
}

/** 删除公告 */
export function deleteNotice(id) {
  return request.delete(`/admin/notice/${id}`)
}
