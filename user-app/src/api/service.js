import request from './request'

// ========== 用户相关 ==========
export const login = (data) => request.post('/user/login', data)

export const register = (data) => request.post('/user/register', data)

export const getCode = (phone) => request.get('/user/code', { params: { phone } })

export const getUserInfo = () => request.get('/user/info')

export const updateUserInfo = (data) => request.put('/user/info', data)

// ========== 地址相关 ==========
export const getAddressList = () => request.get('/address/list')

export const getAddress = (id) => request.get(`/address/${id}`)

export const addAddress = (data) => request.post('/address', data)

export const updateAddress = (id, data) => request.put(`/address/${id}`, data)

export const deleteAddress = (id) => request.delete(`/address/${id}`)

export const setDefaultAddress = (id) => request.put(`/address/${id}/default`)

export const getDefaultAddress = () => request.get('/address/default')

// ========== 订单相关 ==========
export const createOrder = (data) => request.post('/order/create', data)

export const calculateFee = (params) => request.post('/order/calculate-fee', null, { params })

export const getOrderList = (params) => request.get('/order/list', { params })

export const getOrderDetail = (id) => request.get(`/order/${id}`)

export const cancelOrder = (id, reason) => request.put(`/order/cancel/${id}`, null, { params: { reason } })

export const confirmOrder = (id) => request.put(`/order/confirm/${id}`)

export const evaluateOrder = (id, data) => request.post(`/order/evaluate/${id}`, null, { params: data })

// ========== 骑手相关 ==========
export const applyRider = (data) => request.post('/rider/apply', data)

export const getRiderInfo = () => request.get('/rider/info')

export const updateRiderLocation = (lat, lng) => request.put('/rider/location', null, { params: { lat, lng } })

export const updateRiderStatus = (status) => request.put('/rider/status', null, { params: { status } })

export const getAvailableOrders = (params) => request.get('/order/available', { params })

export const getRiderOrders = (params) => request.get('/order/rider/mine', { params })

export const acceptOrder = (id) => request.post(`/order/accept/${id}`)

export const pickupOrder = (id) => request.post(`/order/pickup/${id}`)

export const deliverOrder = (id) => request.post(`/order/deliver/${id}`)

export const getRiderLocation = (riderId) => request.get(`/rider/location/${riderId}`)

// ========== 钱包相关 ==========
export const getWalletInfo = () => request.get('/user/wallet')

export const recharge = (data) => request.post('/user/wallet/recharge', data)

export const withdraw = (data) => request.post('/user/wallet/withdraw', data)

export const getTransactionList = (params) => request.get('/user/wallet/transactions', { params })
