import request from './request'

// ========== 商家认证相关 ==========
export const merchantRegister = (data) => request.post('/merchant/register', data)

export const merchantLogin = (data) => request.post('/merchant/login', data)

export const submitCertification = (data) => request.post('/merchant/certification', data)

export const getMerchantStatus = () => request.get('/merchant/status')

export const getMerchantInfo = () => request.get('/merchant/info')

export const updateMerchantInfo = (data) => request.put('/merchant/info', data)

// ========== 订单相关 ==========
export const createOrder = (data) => request.post('/merchant/order/create', data)

export const batchCreateOrders = (data) => request.post('/merchant/order/batch', data)

export const getOrderList = (params) => request.get('/merchant/order/list', { params })

export const getOrderDetail = (id) => request.get(`/merchant/order/${id}`)

export const cancelOrder = (id) => request.put(`/merchant/order/cancel/${id}`)

export const exportOrders = (params) => request.get('/merchant/order/export', { 
  params,
  responseType: 'blob'
})

// ========== 数据统计 ==========
export const getOrderStatistics = (params) => request.get('/merchant/statistics/order', { params })

export const getFeeStatistics = (params) => request.get('/merchant/statistics/fee', { params })

export const getDeliveryStatistics = (params) => request.get('/merchant/statistics/delivery', { params })

// ========== 骑手相关 ==========
export const getRiderLocation = (riderId) => request.get(`/rider/location/${riderId}`)
