<script setup>
import { ref, onMounted, onUnmounted } from 'vue'
import { useRouter, useRoute } from 'vue-router'
import { ElMessage, ElMessageBox } from 'element-plus'
import { getOrderDetail, cancelOrder, confirmOrder, evaluateOrder, getRiderLocation } from '@/api/service'

const router = useRouter()
const route = useRoute()
const loading = ref(false)
const order = ref(null)
const riderLocation = ref(null)
const showEvaluate = ref(false)
const evaluateForm = ref({
  rating: 5,
  content: ''
})

let locationTimer = null

onMounted(() => {
  loadOrderDetail()
})

onUnmounted(() => {
  if (locationTimer) {
    clearInterval(locationTimer)
  }
})

async function loadOrderDetail() {
  loading.value = true
  try {
    const orderId = route.params.id
    order.value = await getOrderDetail(orderId)
    
    // 如果订单状态是配送中，定时获取骑手位置
    if (order.value.status === 4) {
      startTrackRider()
    }
  } catch (e) {
    ElMessage.error('获取订单详情失败')
  } finally {
    loading.value = false
  }
}

function startTrackRider() {
  if (locationTimer) clearInterval(locationTimer)
  locationTimer = setInterval(async () => {
    if (order.value?.riderId) {
      try {
        riderLocation.value = await getRiderLocation(order.value.riderId)
      } catch (e) {
        console.error('获取骑手位置失败', e)
      }
    }
  }, 10000)
}

function getStatusText(status) {
  const statusMap = {
    0: '待支付',
    1: '待接单',
    2: '已接单',
    3: '取货中',
    4: '配送中',
    5: '已送达',
    6: '已完成',
    7: '已取消'
  }
  return statusMap[status] || '未知状态'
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

async function handleConfirmOrder() {
  try {
    await ElMessageBox.confirm('确认已收到货物？', '确认收货', {
      confirmButtonText: '确认收货',
      cancelButtonText: '取消',
      type: 'info'
    })
    await confirmOrder(order.value.id)
    ElMessage.success('已确认收货')
    loadOrderDetail()
  } catch (e) {
    if (e !== 'cancel') {
      ElMessage.error('确认收货失败')
    }
  }
}

function openEvaluate() {
  showEvaluate.value = true
}

async function submitEvaluate() {
  if (!evaluateForm.value.content) {
    ElMessage.warning('请输入评价内容')
    return
  }
  try {
    await evaluateOrder(order.value.id, evaluateForm.value)
    ElMessage.success('评价成功')
    showEvaluate.value = false
    loadOrderDetail()
  } catch (e) {
    ElMessage.error('评价失败')
  }
}

function callRider() {
  if (order.value?.riderPhone) {
    window.location.href = `tel:${order.value.riderPhone}`
  }
}
</script>

<template>
  <div class="order-detail-page" v-loading="loading">
    <div class="page-header">
      <el-button text @click="router.back()">
        <el-icon><ArrowLeft /></el-icon>
        返回
      </el-button>
      <span class="title">订单详情</span>
    </div>

    <template v-if="order">
      <!-- 订单状态 -->
      <div class="status-card" :class="`status-${order.status}`">
        <div class="status-icon">
          <el-icon v-if="order.status === 4"><Van /></el-icon>
          <el-icon v-else-if="order.status === 6"><CircleCheck /></el-icon>
          <el-icon v-else-if="order.status === 7"><CircleClose /></el-icon>
          <el-icon v-else><Clock /></el-icon>
        </div>
        <div class="status-info">
          <h3>{{ getStatusText(order.status) }}</h3>
          <p v-if="order.status === 1">等待骑手接单中...</p>
          <p v-else-if="order.status === 4">骑手正在配送中，请耐心等待</p>
          <p v-else-if="order.status === 5">货物已送达，请确认收货</p>
        </div>
      </div>

      <!-- 骑手信息 -->
      <div class="info-card" v-if="order.riderId && (order.status >= 2 && order.status <= 5)">
        <h4 class="card-title">
          <el-icon><Bicycle /></el-icon>
          骑手信息
        </h4>
        <div class="rider-info">
          <div class="rider-avatar">
            <el-avatar :size="50">
              <el-icon><User /></el-icon>
            </el-avatar>
          </div>
          <div class="rider-detail">
            <p class="rider-name">{{ order.riderName || '骑手' }}</p>
            <p class="rider-rating">
              <el-rate v-model="order.riderRating" disabled show-score />
            </p>
          </div>
          <el-button type="primary" @click="callRider">
            <el-icon><Phone /></el-icon>
            联系骑手
          </el-button>
        </div>
      </div>

      <!-- 骑手位置追踪 -->
      <div class="info-card" v-if="order.status === 4">
        <h4 class="card-title">
          <el-icon><Location /></el-icon>
          实时追踪
        </h4>
        <div class="map-container">
          <div class="map-placeholder">
            <el-icon :size="48"><MapLocation /></el-icon>
            <p>地图加载中...</p>
            <p class="map-tip" v-if="riderLocation">
              骑手当前位置：{{ riderLocation.lat }}, {{ riderLocation.lng }}
            </p>
            <p class="map-tip">实际项目中集成高德地图API展示实时位置</p>
          </div>
        </div>
      </div>

      <!-- 配送信息 -->
      <div class="info-card">
        <h4 class="card-title">
          <el-icon><Box /></el-icon>
          配送信息
        </h4>
        <div class="info-list">
          <div class="info-item">
            <span class="label">订单编号</span>
            <span class="value">{{ order.orderNo }}</span>
          </div>
          <div class="info-item">
            <span class="label">配送类型</span>
            <span class="value">{{ getDeliveryTypeText(order.deliveryType) }}</span>
          </div>
          <div class="info-item">
            <span class="label">下单时间</span>
            <span class="value">{{ formatTime(order.createTime) }}</span>
          </div>
        </div>
      </div>

      <!-- 地址信息 -->
      <div class="info-card">
        <h4 class="card-title">
          <el-icon><Position /></el-icon>
          地址信息
        </h4>
        <div class="address-section">
          <div class="address-item pickup">
            <div class="address-marker">取</div>
            <div class="address-content">
              <p class="address-text">{{ order.pickupAddress }}</p>
              <p class="address-contact" v-if="order.pickupContact">
                {{ order.pickupContact }} {{ order.pickupPhone }}
              </p>
            </div>
          </div>
          <div class="address-line"></div>
          <div class="address-item delivery">
            <div class="address-marker">收</div>
            <div class="address-content">
              <p class="address-text">{{ order.deliveryAddress }}</p>
              <p class="address-contact" v-if="order.deliveryContact">
                {{ order.deliveryContact }} {{ order.deliveryPhone }}
              </p>
            </div>
          </div>
        </div>
      </div>

      <!-- 物品信息 -->
      <div class="info-card">
        <h4 class="card-title">
          <el-icon><Goods /></el-icon>
          物品信息
        </h4>
        <div class="info-list">
          <div class="info-item" v-if="order.itemDesc">
            <span class="label">物品描述</span>
            <span class="value">{{ order.itemDesc }}</span>
          </div>
          <div class="info-item" v-if="order.weight">
            <span class="label">物品重量</span>
            <span class="value">{{ order.weight }}kg</span>
          </div>
          <div class="info-item" v-if="order.remark">
            <span class="label">备注</span>
            <span class="value">{{ order.remark }}</span>
          </div>
        </div>
      </div>

      <!-- 费用信息 -->
      <div class="info-card">
        <h4 class="card-title">
          <el-icon><Wallet /></el-icon>
          费用信息
        </h4>
        <div class="fee-section">
          <div class="fee-item">
            <span>配送费</span>
            <span class="fee-value">¥{{ order.deliveryFee?.toFixed(2) }}</span>
          </div>
          <div class="fee-item total">
            <span>应付金额</span>
            <span class="fee-value total-value">¥{{ order.totalAmount?.toFixed(2) }}</span>
          </div>
        </div>
      </div>

      <!-- 评价信息 -->
      <div class="info-card" v-if="order.evaluation">
        <h4 class="card-title">
          <el-icon><Star /></el-icon>
          评价信息
        </h4>
        <div class="evaluation-content">
          <el-rate :model-value="order.evaluation.rating" disabled />
          <p class="eval-text">{{ order.evaluation.content }}</p>
          <p class="eval-time">{{ formatTime(order.evaluation.createTime) }}</p>
        </div>
      </div>

      <!-- 底部操作 -->
      <div class="bottom-bar">
        <el-button v-if="order.status === 0 || order.status === 1" 
                   type="danger" @click="handleCancelOrder">
          取消订单
        </el-button>
        <el-button v-if="order.status === 0" type="primary">
          去支付
        </el-button>
        <el-button v-if="order.status === 5" type="success" @click="handleConfirmOrder">
          确认收货
        </el-button>
        <el-button v-if="order.status === 6 && !order.evaluation" 
                   type="warning" @click="openEvaluate">
          评价订单
        </el-button>
      </div>
    </template>

    <!-- 评价弹窗 -->
    <el-dialog v-model="showEvaluate" title="评价订单" width="90%">
      <el-form :model="evaluateForm">
        <el-form-item label="评分">
          <el-rate v-model="evaluateForm.rating" show-text />
        </el-form-item>
        <el-form-item label="评价内容">
          <el-input v-model="evaluateForm.content" type="textarea" 
                    :rows="4" placeholder="分享您的配送体验..." />
        </el-form-item>
      </el-form>
      <template #footer>
        <el-button @click="showEvaluate = false">取消</el-button>
        <el-button type="primary" @click="submitEvaluate">提交评价</el-button>
      </template>
    </el-dialog>
  </div>
</template>

<style scoped>
.order-detail-page {
  min-height: 100vh;
  background: #f5f7fa;
  padding-bottom: 80px;
}

.page-header {
  background: #fff;
  padding: 16px;
  display: flex;
  align-items: center;
  gap: 12px;
  position: sticky;
  top: 0;
  z-index: 10;
  box-shadow: 0 2px 8px rgba(0,0,0,0.06);
}

.page-header .title {
  font-size: 18px;
  font-weight: 600;
}

.status-card {
  background: linear-gradient(135deg, #FF7A1A, #FF9A4A);
  color: white;
  padding: 24px;
  display: flex;
  align-items: center;
  gap: 16px;
}

.status-card.status-4 {
  background: linear-gradient(135deg, #3B82F6, #60A5FA);
}

.status-card.status-6 {
  background: linear-gradient(135deg, #10B981, #34D399);
}

.status-card.status-7 {
  background: linear-gradient(135deg, #6B7280, #9CA3AF);
}

.status-icon {
  font-size: 48px;
}

.status-info h3 {
  font-size: 20px;
  margin-bottom: 4px;
}

.status-info p {
  font-size: 14px;
  opacity: 0.9;
}

.info-card {
  background: #fff;
  margin: 12px 16px;
  border-radius: 12px;
  padding: 16px;
  box-shadow: 0 2px 8px rgba(0,0,0,0.04);
}

.card-title {
  font-size: 16px;
  font-weight: 600;
  margin-bottom: 16px;
  display: flex;
  align-items: center;
  gap: 8px;
  color: #333;
}

.rider-info {
  display: flex;
  align-items: center;
  gap: 16px;
}

.rider-detail {
  flex: 1;
}

.rider-name {
  font-weight: 600;
  font-size: 16px;
  margin-bottom: 4px;
}

.map-container {
  height: 200px;
  background: #f0f2f5;
  border-radius: 8px;
  overflow: hidden;
}

.map-placeholder {
  height: 100%;
  display: flex;
  flex-direction: column;
  align-items: center;
  justify-content: center;
  color: #999;
}

.map-tip {
  font-size: 12px;
  margin-top: 8px;
  color: #bbb;
}

.info-list {
  display: flex;
  flex-direction: column;
  gap: 12px;
}

.info-item {
  display: flex;
  justify-content: space-between;
  align-items: flex-start;
}

.info-item .label {
  color: #999;
  font-size: 14px;
  flex-shrink: 0;
  width: 80px;
}

.info-item .value {
  color: #333;
  font-size: 14px;
  text-align: right;
  flex: 1;
  word-break: break-all;
}

.address-section {
  position: relative;
  padding-left: 24px;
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

.pickup .address-marker {
  background: #FF7A1A;
}

.delivery .address-marker {
  background: #10B981;
}

.address-text {
  font-size: 15px;
  color: #333;
  margin-bottom: 4px;
}

.address-contact {
  font-size: 13px;
  color: #999;
}

.address-line {
  position: absolute;
  left: 37px;
  top: 52px;
  bottom: 52px;
  width: 2px;
  background: #E5E7EB;
}

.fee-section {
  display: flex;
  flex-direction: column;
  gap: 12px;
}

.fee-item {
  display: flex;
  justify-content: space-between;
  font-size: 14px;
}

.fee-value {
  color: #333;
  font-weight: 500;
}

.fee-item.total {
  padding-top: 12px;
  border-top: 1px solid #eee;
  font-size: 16px;
  font-weight: 600;
}

.total-value {
  color: #FF7A1A;
  font-size: 20px;
}

.evaluation-content {
  padding: 12px;
  background: #f9fafb;
  border-radius: 8px;
}

.eval-text {
  margin: 8px 0;
  color: #333;
  font-size: 14px;
  line-height: 1.6;
}

.eval-time {
  font-size: 12px;
  color: #999;
}

.bottom-bar {
  position: fixed;
  bottom: 0;
  left: 0;
  right: 0;
  background: #fff;
  padding: 12px 16px;
  display: flex;
  justify-content: flex-end;
  gap: 12px;
  box-shadow: 0 -2px 8px rgba(0,0,0,0.06);
}
</style>
