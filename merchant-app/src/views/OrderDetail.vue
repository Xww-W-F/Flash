<script setup>
import { ref, onMounted } from 'vue'
import { useRouter, useRoute } from 'vue-router'
import { ElMessage, ElMessageBox } from 'element-plus'
import { getOrderDetail, cancelOrder, getRiderLocation } from '@/api/service'

const router = useRouter()
const route = useRoute()
const loading = ref(false)
const order = ref(null)

onMounted(() => {
  loadOrderDetail()
})

async function loadOrderDetail() {
  loading.value = true
  try {
    const orderId = route.params.id
    order.value = await getOrderDetail(orderId)
  } catch (e) {
    ElMessage.error('获取订单详情失败')
  } finally {
    loading.value = false
  }
}

function getStatusText(status) {
  const statusMap = {
    0: '待支付', 1: '待接单', 2: '已接单', 3: '取货中',
    4: '配送中', 5: '已送达', 6: '已完成', 7: '已取消'
  }
  return statusMap[status] || '未知'
}

function getStatusType(status) {
  if (status === 0) return 'warning'
  if (status === 1) return 'info'
  if (status === 2 || status === 3) return ''
  if (status === 4) return 'primary'
  if (status === 5 || status === 6) return 'success'
  if (status === 7) return 'danger'
  return 'info'
}

function getDeliveryTypeText(type) {
  const typeMap = { 1: '外卖配送', 2: '快递代取', 3: '文件送达', 4: '物品配送' }
  return typeMap[type] || '其他'
}

function formatTime(time) {
  if (!time) return '-'
  return new Date(time).toLocaleString('zh-CN')
}

async function handleCancelOrder() {
  try {
    await ElMessageBox.confirm('确定要取消该订单吗？', '提示', {
      confirmButtonText: '确定',
      cancelButtonText: '取消',
      type: 'warning'
    })
    await cancelOrder(order.value.id)
    ElMessage.success('订单已取消')
    loadOrderDetail()
  } catch (e) {
    if (e !== 'cancel') {
      ElMessage.error('取消订单失败')
    }
  }
}

function handlePrint() {
  window.print()
}
</script>

<template>
  <div class="order-detail-page" v-loading="loading">
    <!-- 页面标题 -->
    <div class="page-header">
      <div class="header-left">
        <el-button text @click="router.back()">
          <el-icon><ArrowLeft /></el-icon>
          返回
        </el-button>
        <h2>订单详情</h2>
      </div>
      <div class="header-actions" v-if="order">
        <el-button @click="handlePrint">
          <el-icon><Printer /></el-icon>
          打印
        </el-button>
        <el-button v-if="order.status === 1" type="danger" @click="handleCancelOrder">
          取消订单
        </el-button>
      </div>
    </div>

    <template v-if="order">
      <!-- 状态卡片 -->
      <div class="status-card" :class="`status-${order.status}`">
        <div class="status-info">
          <el-tag :type="getStatusType(order.status)" size="large">
            {{ getStatusText(order.status) }}
          </el-tag>
          <span class="order-no">订单编号：{{ order.orderNo }}</span>
        </div>
        <span class="create-time">下单时间：{{ formatTime(order.createTime) }}</span>
      </div>

      <!-- 信息卡片 -->
      <div class="info-cards">
        <!-- 配送信息 -->
        <div class="info-card">
          <h4 class="card-title">
            <el-icon><Box /></el-icon>
            配送信息
          </h4>
          <div class="info-list">
            <div class="info-item">
              <span class="label">配送类型</span>
              <span class="value">{{ getDeliveryTypeText(order.deliveryType) }}</span>
            </div>
            <div class="info-item">
              <span class="label">物品描述</span>
              <span class="value">{{ order.itemDesc || '-' }}</span>
            </div>
            <div class="info-item">
              <span class="label">物品重量</span>
              <span class="value">{{ order.weight ? order.weight + 'kg' : '-' }}</span>
            </div>
            <div class="info-item">
              <span class="label">备注</span>
              <span class="value">{{ order.remark || '-' }}</span>
            </div>
          </div>
        </div>

        <!-- 地址信息 -->
        <div class="info-card">
          <h4 class="card-title">
            <el-icon><Location /></el-icon>
            地址信息
          </h4>
          <div class="address-section">
            <div class="address-item">
              <div class="address-marker pickup">取</div>
              <div class="address-content">
                <p class="address-text">{{ order.pickupAddress }}</p>
                <p class="address-contact">
                  {{ order.pickupContact || '-' }} {{ order.pickupPhone || '' }}
                </p>
              </div>
            </div>
            <div class="address-line"></div>
            <div class="address-item">
              <div class="address-marker delivery">收</div>
              <div class="address-content">
                <p class="address-text">{{ order.deliveryAddress }}</p>
                <p class="address-contact">
                  {{ order.deliveryContact || '-' }} {{ order.deliveryPhone || '' }}
                </p>
              </div>
            </div>
          </div>
        </div>

        <!-- 骑手信息 -->
        <div class="info-card" v-if="order.riderId">
          <h4 class="card-title">
            <el-icon><Bicycle /></el-icon>
            骑手信息
          </h4>
          <div class="rider-info">
            <el-avatar :size="48">
              <el-icon><User /></el-icon>
            </el-avatar>
            <div class="rider-detail">
              <p class="rider-name">{{ order.riderName || '骑手' }}</p>
              <p class="rider-phone">{{ order.riderPhone || '-' }}</p>
            </div>
          </div>
        </div>

        <!-- 费用信息 -->
        <div class="info-card">
          <h4 class="card-title">
            <el-icon><Wallet /></el-icon>
            费用信息
          </h4>
          <div class="fee-list">
            <div class="fee-item">
              <span>配送费</span>
              <span>¥{{ order.deliveryFee?.toFixed(2) || '0.00' }}</span>
            </div>
            <div class="fee-item total">
              <span>合计</span>
              <span class="total-fee">¥{{ order.totalAmount?.toFixed(2) || '0.00' }}</span>
            </div>
          </div>
        </div>
      </div>
    </template>
  </div>
</template>

<style scoped>
.order-detail-page {
  padding: 0;
}

.page-header {
  display: flex;
  justify-content: space-between;
  align-items: center;
  margin-bottom: 20px;
}

.header-left {
  display: flex;
  align-items: center;
  gap: 16px;
}

.header-left h2 {
  font-size: 20px;
  font-weight: 600;
  color: #1E293B;
}

.header-actions {
  display: flex;
  gap: 12px;
}

.status-card {
  background: #fff;
  border-radius: 12px;
  padding: 20px;
  margin-bottom: 20px;
  display: flex;
  justify-content: space-between;
  align-items: center;
  box-shadow: 0 2px 8px rgba(0,0,0,0.04);
}

.status-info {
  display: flex;
  align-items: center;
  gap: 16px;
}

.order-no {
  color: #6B7280;
  font-size: 14px;
}

.create-time {
  color: #6B7280;
  font-size: 14px;
}

.info-cards {
  display: grid;
  grid-template-columns: repeat(2, 1fr);
  gap: 20px;
}

.info-card {
  background: #fff;
  border-radius: 12px;
  padding: 20px;
  box-shadow: 0 2px 8px rgba(0,0,0,0.04);
}

.card-title {
  font-size: 16px;
  font-weight: 600;
  color: #1E293B;
  margin-bottom: 16px;
  display: flex;
  align-items: center;
  gap: 8px;
}

.info-list {
  display: flex;
  flex-direction: column;
  gap: 12px;
}

.info-item {
  display: flex;
  justify-content: space-between;
}

.info-item .label {
  color: #6B7280;
  font-size: 14px;
}

.info-item .value {
  color: #1E293B;
  font-size: 14px;
}

.address-section {
  padding-left: 20px;
}

.address-item {
  display: flex;
  align-items: flex-start;
  gap: 12px;
  padding: 12px 0;
}

.address-marker {
  width: 28px;
  height: 28px;
  border-radius: 50%;
  display: flex;
  align-items: center;
  justify-content: center;
  font-size: 14px;
  font-weight: 600;
  color: white;
  flex-shrink: 0;
}

.pickup {
  background: #3B82F6;
}

.delivery {
  background: #10B981;
}

.address-text {
  font-size: 15px;
  color: #1E293B;
  margin-bottom: 4px;
}

.address-contact {
  font-size: 13px;
  color: #6B7280;
}

.address-line {
  margin-left: 13px;
  width: 2px;
  height: 24px;
  background: #E5E7EB;
}

.rider-info {
  display: flex;
  align-items: center;
  gap: 16px;
}

.rider-name {
  font-size: 16px;
  font-weight: 600;
  color: #1E293B;
  margin-bottom: 4px;
}

.rider-phone {
  font-size: 14px;
  color: #6B7280;
}

.fee-list {
  display: flex;
  flex-direction: column;
  gap: 12px;
}

.fee-item {
  display: flex;
  justify-content: space-between;
  font-size: 14px;
}

.fee-item.total {
  padding-top: 12px;
  border-top: 1px solid #E5E7EB;
  font-weight: 600;
}

.total-fee {
  font-size: 18px;
  color: #F59E0B;
}
</style>
