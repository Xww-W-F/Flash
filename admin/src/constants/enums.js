/**
 * 闪送校园 · 共用业务枚举
 * 三端统一常量字典，避免魔法数字
 */

// 配送类型
export const DELIVERY_TYPE = {
  1: '外卖配送',
  2: '快递代取',
  3: '文件送达',
  4: '物品配送'
}

export const DELIVERY_TYPE_OPTIONS = [
  { label: '外卖配送', value: 1 },
  { label: '快递代取', value: 2 },
  { label: '文件送达', value: 3 },
  { label: '物品配送', value: 4 }
]

// 用户角色
export const ROLE = {
  1: '学生',
  2: '骑手',
  3: '商家',
  4: '管理员'
}

export const ROLE_OPTIONS = [
  { label: '学生', value: 1 },
  { label: '骑手', value: 2 },
  { label: '商家', value: 3 },
  { label: '管理员', value: 4 }
]

// 订单状态
export const ORDER_STATUS = {
  1: '待支付',
  2: '待接单',
  3: '已接单',
  4: '取货中',
  5: '配送中',
  6: '已送达',
  7: '已完成',
  8: '已取消'
}

export const ORDER_STATUS_OPTIONS = [
  { label: '待支付', value: 1 },
  { label: '待接单', value: 2 },
  { label: '已接单', value: 3 },
  { label: '取货中', value: 4 },
  { label: '配送中', value: 5 },
  { label: '已送达', value: 6 },
  { label: '已完成', value: 7 },
  { label: '已取消', value: 8 }
]

// 骑手审核状态
export const RIDER_AUDIT_STATUS = {
  0: '未申请',
  1: '审核中',
  2: '已通过',
  3: '已拒绝'
}

export const RIDER_AUDIT_STATUS_OPTIONS = [
  { label: '待审核', value: 1 },
  { label: '已通过', value: 2 },
  { label: '已拒绝', value: 3 }
]

// 骑手在线状态
export const RIDER_ONLINE_STATUS = {
  0: '离线',
  1: '空闲',
  2: '配送中'
}

// 交易类型
export const TX_TYPE = {
  1: '充值',
  2: '提现',
  3: '支付',
  4: '退款',
  5: '收入'
}

// 异常订单类型
export const ANOMALY_TYPE = {
  1: '超时',
  2: '负面评价',
  3: '轨迹异常'
}

// 异常级别
export const ANOMALY_LEVEL = {
  1: '高',
  2: '中',
  3: '低'
}

// 订单状态标签样式映射
export const ORDER_STATUS_STYLE = {
  1: { type: 'warning', color: '#F59E0B', bg: '#FEF3C7', label: '待支付', plain: true },
  2: { type: 'primary', color: '#3B82F6', bg: '#DBEAFE', label: '待接单', pulse: true },
  3: { type: '', color: '#FF7A1A', bg: '#FFF4ED', label: '已接单' },
  4: { type: '', color: '#FF7A1A', bg: '#FFF4ED', label: '取货中' },
  5: { type: '', color: '#FF7A1A', bg: '#FFF4ED', label: '配送中' },
  6: { type: 'success', color: '#11B5A4', bg: '#E5F8F6', label: '已送达' },
  7: { type: 'success', color: '#16A34A', bg: '#DCFCE7', label: '已完成' },
  8: { type: 'info', color: '#8A92A6', bg: '#F1F5F9', label: '已取消' }
}

// 骑手审核状态样式映射
export const AUDIT_STATUS_STYLE = {
  1: { type: 'primary', color: '#3B82F6', bg: '#DBEAFE', label: '待审核' },
  2: { type: 'success', color: '#16A34A', bg: '#DCFCE7', label: '已通过' },
  3: { type: 'danger', color: '#EF4444', bg: '#FEE2E2', label: '已拒绝' }
}

// 异常级别样式映射
export const ANOMALY_LEVEL_STYLE = {
  1: { type: 'danger', color: '#B91C1C', bg: '#FEE2E2', label: '🔴 高' },
  2: { type: 'warning', color: '#B45309', bg: '#FEF3C7', label: '🟡 中' },
  3: { type: 'info', color: '#475569', bg: '#F1F5F9', label: '⚪ 低' }
}

// ECharts 统一色板
export const FC_PALETTE = ['#FF7A1A', '#11B5A4', '#3B82F6', '#F59E0B', '#16A34A', '#8B5CF6']

/**
 * 获取订单状态标签配置
 * @param {number} status - 状态码
 * @returns {object} { label, type, color, bg }
 */
export function getOrderStatusStyle(status) {
  return ORDER_STATUS_STYLE[status] || { type: 'info', color: '#8A92A6', bg: '#F1F5F9', label: '未知' }
}

/**
 * 获取骑手审核状态标签配置
 * @param {number} status - 状态码
 * @returns {object} { label, type, color, bg }
 */
export function getAuditStatusStyle(status) {
  return AUDIT_STATUS_STYLE[status] || { type: 'info', color: '#8A92A6', bg: '#F1F5F9', label: '未知' }
}

/**
 * 获取异常级别标签配置
 * @param {number} level - 级别码
 * @returns {object} { label, type, color, bg }
 */
export function getAnomalyLevelStyle(level) {
  return ANOMALY_LEVEL_STYLE[level] || { type: 'info', color: '#8A92A6', bg: '#F1F5F9', label: '未知' }
}
