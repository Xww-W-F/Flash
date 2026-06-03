<script setup>
import { ref, onMounted } from 'vue'
import { useRouter } from 'vue-router'
import { getOrderList } from '@/api/service'

const router = useRouter()
const loading = ref(false)
const orderList = ref([])
const activeTab = ref('all')

const tabs = [
  { key: 'all', label: '全部' },
  { key: 'pending', label: '待接单', status: 1 },
  { key: 'accepted', label: '已接单', status: 2 },
  { key: 'delivering', label: '配送中', status: 4 },
  { key: 'completed', label: '已完成', status: 6 },
  { key: 'cancelled', label: '已取消', status: 7 }
]

onMounted(() => {
  loadOrders()
})

async function loadOrders() {
  loading.value = true
  try {
    const tab = tabs.find(t => t.key === activeTab.value)
    const params = {
      page: 1,
      size: 20
    }
    if (tab?.status) {
      params.status = tab.status
    }
    const res = await getOrderList(params)
    orderList.value = res.records || []
  } catch (e) {
    console.error('获取订单列表失败', e)
  } finally {
    loading.value = false
  }
}

function handleTabChange() {
  loadOrders()
}

function getStatusText(status) {
  const map = {
    0: '待支付',
    1: '待接单',
    2: '已接单',
    3: '取货中',
    4: '配送中',
    5: '已送达',
    6: '已完成',
    7: '已取消',
    8: '已退款'
  }
  return map[status] || '未知'
}

function getStatusColor(status) {
  const map = {
    0: '#E6A23C',
    1: '#FF7A1A',
    2: '#3B82F6',
    3: '#3B82F6',
    4: '#11B5A4',
    5: '#11B5A4',
    6: '#67C23A',
    7: '#909399',
    8: '#F56C6C'
  }
  return map[status] || '#909399'
}

function getDeliveryTypeName(type) {
  const map = {
    1: '外卖配送',
    2: '快递代取',
    3: '文件送达',
    4: '物品配送'
  }
  return map[type] || '未知'
}
</script>

<template>
  <div class="order-list-page">
    <div class="page-header">
      <el-button text @click="router.back()">
        <el-icon><ArrowLeft /></el-icon>
      </el-button>
      <h3>我的订单</h3>
      <div></div>
    </div>

    <el-tabs v-model="activeTab" @tab-change="handleTabChange" class="order-tabs">
      <el-tab-pane
        v-for="tab in tabs"
        :key="tab.key"
        :label="tab.label"
        :name="tab.key"
      />
    </el-tabs>

    <div v-loading="loading" class="order-content">
      <div v-if="orderList.length === 0" class="empty-state">
        <el-icon size="48" color="#ccc"><Document /></el-icon>
        <p>暂无订单</p>
      </div>

      <div
        v-for="order in orderList"
        :key="order.id"
        class="order-card"
        @click="router.push(`/order/${order.id}`)"
      >
        <div class="order-header">
          <span class="order-no">{{ order.orderNo }}</span>
          <span class="order-status" :style="{ color: getStatusColor(order.status) }">
            {{ getStatusText(order.status) }}
          </span>
        </div>

        <div class="order-body">
          <div class="order-route">
            <div class="route-item">
              <div class="route-dot pickup"></div>
              <div class="route-text">{{ order.pickupAddress }}</div>
            </div>
            <div class="route-line"></div>
            <div class="route-item">
              <div class="route-dot delivery"></div>
              <div class="route-text">{{ order.deliveryAddress }}</div>
            </div>
          </div>

          <div class="order-info">
            <span>{{ getDeliveryTypeName(order.deliveryType) }}</span>
            <span>{{ order.itemDesc || '无描述' }}</span>
          </div>
        </div>

        <div class="order-footer">
          <span class="order-time">{{ order.createTime }}</span>
          <span class="order-fee">¥{{ order.deliveryFee }}</span>
        </div>
      </div>
    </div>
  </div>
</template>

<style scoped>
.order-list-page {
  min-height: 100vh;
  background: #f5f7fa;
}

.page-header {
  display: flex;
  align-items: center;
  justify-content: space-between;
  padding: 16px 20px;
  background: #fff;
  border-bottom: 1px solid #eee;
}

.page-header h3 {
  font-size: 18px;
  font-weight: 600;
}

.order-tabs {
  background: #fff;
  padding: 0 20px;
}

.order-content {
  padding: 12px;
  min-height: 400px;
}

.empty-state {
  display: flex;
  flex-direction: column;
  align-items: center;
  justify-content: center;
  padding: 80px 0;
  color: #999;
}

.empty-state p {
  margin-top: 12px;
}

.order-card {
  background: #fff;
  border-radius: 12px;
  margin-bottom: 12px;
  padding: 16px;
  cursor: pointer;
  transition: all 0.2s;
}

.order-card:hover {
  box-shadow: 0 4px 16px rgba(0, 0, 0, 0.08);
}

.order-header {
  display: flex;
  justify-content: space-between;
  align-items: center;
  margin-bottom: 12px;
}

.order-no {
  font-size: 14px;
  color: #666;
}

.order-status {
  font-size: 14px;
  font-weight: 600;
}

.order-route {
  padding: 0 8px;
}

.route-item {
  display: flex;
  align-items: center;
  gap: 12px;
  padding: 8px 0;
}

.route-dot {
  width: 10px;
  height: 10px;
  border-radius: 50%;
  flex-shrink: 0;
}

.route-dot.pickup {
  background: #FF7A1A;
}

.route-dot.delivery {
  background: #11B5A4;
}

.route-text {
  font-size: 14px;
  color: #333;
}

.route-line {
  width: 2px;
  height: 20px;
  background: #ddd;
  margin-left: 4px;
}

.order-info {
  display: flex;
  gap: 12px;
  margin-top: 12px;
  font-size: 12px;
  color: #999;
}

.order-footer {
  display: flex;
  justify-content: space-between;
  align-items: center;
  margin-top: 12px;
  padding-top: 12px;
  border-top: 1px solid #f0f0f0;
}

.order-time {
  font-size: 12px;
  color: #999;
}

.order-fee {
  font-size: 16px;
  font-weight: 600;
  color: #FF7A1A;
}
</style>
