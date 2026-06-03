/**
 * 统一服务层 - 真实 API 调用
 */
import request from './request'

// ========== 数据驾驶舱 ==========
export const getRealtimeStats = () => request.get('/admin/statistics/realtime')

export const getOrderTrend = (params) => request.get('/admin/statistics/order-trend', { params })

export const getDeliveryTypePie = () => request.get('/admin/statistics/delivery-type')

export const getRevenueData = (params) => request.get('/admin/statistics/revenue', { params })

// ========== 用户管理 ==========
export const getUserList = (params) => request.get('/admin/user/list', { params })

export const getUserDetail = (id) => request.get(`/admin/user/${id}`)

export const toggleUserStatus = (id, status) => request.put(`/admin/user/${id}/status`, { status })

// ========== 骑手审核 ==========
export const getRiderAuditList = (params) => request.get('/admin/rider/audit/list', { params })

export const auditRider = (id, data) => request.post(`/admin/rider/audit/${id}`, data)

// ========== 商家审核 ==========
export const getMerchantAuditList = (params) => request.get('/admin/merchant/audit/list', { params })

export const auditMerchant = (id, data) => request.post(`/admin/merchant/audit/${id}`, data)

// ========== 骑手管理 ==========
export const getRiderList = (params) => request.get('/admin/rider/list', { params })

export const getRiderDetail = (id) => request.get(`/admin/rider/${id}`)

export const getRiderLocations = () => request.get('/admin/rider/location')

export const getRiderRanking = (params) => request.get('/admin/rider/ranking', { params })

// ========== 订单管理 ==========
export const getOrderList = (params) => request.get('/admin/order/list', { params })

export const getOrderDetail = (id) => request.get(`/admin/order/${id}`)

export const updateOrderStatus = (id, data) => request.put('/admin/order/status', { orderId: id, ...data })

export const refundOrder = (id, data) => request.post('/admin/order/refund', { orderId: id, ...data })

export const getAnomalyOrderList = (params) => request.get('/ai/order/anomaly', { params })

export const handleAnomaly = (id, data) => request.post(`/ai/order/anomaly/${id}`, data)

// ========== 数据统计 ==========
export const getOrderStatistics = (params) => request.get('/admin/statistics/order', { params })

export const getUserStatistics = (params) => request.get('/admin/statistics/user', { params })

export const getIncomeStatistics = (params) => request.get('/admin/statistics/income', { params })

export const exportStatistics = (type, params) => request.get(`/admin/statistics/${type}/export`, { params, responseType: 'blob' })

// ========== AI 运营 ==========
export const getChatAnalysis = (params) => request.get('/ai/chat/analysis', { params })

export const getDispatchLogs = (params) => request.get('/ai/dispatch/logs', { params })

export const getDispatchExplain = (orderId) => request.get(`/ai/dispatch/explain/${orderId}`)

export const getEtaPredict = (params) => request.get('/ai/eta/predict', { params })

export const getReviewAnalysis = (params) => request.get('/ai/review/analysis', { params })

// ========== 系统设置 ==========
export const getConfig = () => request.get('/admin/config')

export const saveConfig = (data) => request.put('/admin/config', data)

export const getNoticeList = (params) => request.get('/admin/notice/list', { params })

export const createNotice = (data) => request.post('/admin/notice', data)

export const updateNotice = (id, data) => request.put(`/admin/notice/${id}`, data)

export const deleteNotice = (id) => request.delete(`/admin/notice/${id}`)

// ========== 登录 ==========
export const login = (data) => request.post('/auth/login', data)

export const logout = () => request.post('/auth/logout')

export const getUserInfo = () => request.get('/auth/userinfo')
