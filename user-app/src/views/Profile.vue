<script setup>
import { ref, onMounted } from 'vue'
import { useRouter } from 'vue-router'
import { ElMessage, ElMessageBox } from 'element-plus'
import { getUserInfo, updateUserInfo, getOrderList } from '@/api/service'

const router = useRouter()
const loading = ref(false)
const userInfo = ref(null)
const recentOrders = ref([])
const activeTab = ref('profile')

onMounted(() => {
  loadUserInfo()
  loadRecentOrders()
})

async function loadUserInfo() {
  loading.value = true
  try {
    userInfo.value = await getUserInfo()
  } catch (e) {
    ElMessage.error('获取用户信息失败')
  } finally {
    loading.value = false
  }
}

async function loadRecentOrders() {
  try {
    const res = await getOrderList({ page: 1, size: 5 })
    recentOrders.value = res.records || []
  } catch (e) {
    console.error('获取订单失败', e)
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
  const typeMap = { 1: '外卖', 2: '快递', 3: '文件', 4: '物品' }
  return typeMap[type] || '其他'
}

function formatTime(time) {
  if (!time) return '-'
  return new Date(time).toLocaleString('zh-CN')
}

function goToOrderDetail(orderId) {
  router.push(`/order/${orderId}`)
}

function goToWallet() {
  router.push('/wallet')
}

function goToAddress() {
  router.push('/address')
}

function goToMyOrders() {
  router.push('/order/list')
}

function handleLogout() {
  ElMessageBox.confirm('确定要退出登录吗？', '提示', {
    confirmButtonText: '确定',
    cancelButtonText: '取消',
    type: 'warning'
  }).then(() => {
    localStorage.removeItem('user_token')
    localStorage.removeItem('user_info')
    router.push('/login')
    ElMessage.success('已退出登录')
  }).catch(() => {})
}
</script>

<template>
  <div class="profile-page" v-loading="loading">
    <div class="page-header">
      <h2>个人中心</h2>
    </div>

    <template v-if="userInfo">
      <!-- 用户信息卡片 -->
      <div class="user-card">
        <div class="user-info">
          <el-avatar :size="70" :src="userInfo.avatar">
            <el-icon :size="32"><User /></el-icon>
          </el-avatar>
          <div class="user-detail">
            <h3 class="nickname">{{ userInfo.nickname || '用户' }}</h3>
            <p class="phone">{{ userInfo.phone }}</p>
            <el-tag size="small" :type="userInfo.role === 'RIDER' ? 'success' : 'primary'">
              {{ userInfo.role === 'RIDER' ? '骑手' : userInfo.role === 'MERCHANT' ? '商家' : '学生' }}
            </el-tag>
          </div>
        </div>
        <el-button text class="edit-btn" @click="activeTab = 'edit'">
          <el-icon><Edit /></el-icon>
        </el-button>
      </div>

      <!-- 功能菜单 -->
      <div class="menu-section">
        <div class="menu-item" @click="goToMyOrders">
          <div class="menu-icon">
            <el-icon><List /></el-icon>
          </div>
          <div class="menu-content">
            <span>我的订单</span>
            <span class="menu-desc">查看所有订单</span>
          </div>
          <el-icon class="arrow"><ArrowRight /></el-icon>
        </div>

        <div class="menu-item" @click="goToWallet">
          <div class="menu-icon wallet">
            <el-icon><Wallet /></el-icon>
          </div>
          <div class="menu-content">
            <span>我的钱包</span>
            <span class="menu-desc">余额 ¥{{ userInfo.balance?.toFixed(2) || '0.00' }}</span>
          </div>
          <el-icon class="arrow"><ArrowRight /></el-icon>
        </div>

        <div class="menu-item" @click="goToAddress">
          <div class="menu-icon address">
            <el-icon><Location /></el-icon>
          </div>
          <div class="menu-content">
            <span>收货地址</span>
            <span class="menu-desc">管理常用地址</span>
          </div>
          <el-icon class="arrow"><ArrowRight /></el-icon>
        </div>

        <div class="menu-item" v-if="userInfo.role === 'STUDENT'" @click="router.push('/rider/apply')">
          <div class="menu-icon rider">
            <el-icon><Bicycle /></el-icon>
          </div>
          <div class="menu-content">
            <span>成为骑手</span>
            <span class="menu-desc">兼职配送赚钱</span>
          </div>
          <el-icon class="arrow"><ArrowRight /></el-icon>
        </div>
      </div>

      <!-- 最近订单 -->
      <div class="recent-orders" v-if="recentOrders.length > 0">
        <div class="section-header">
          <h4>最近订单</h4>
          <el-button text type="primary" @click="goToMyOrders">查看全部</el-button>
        </div>
        <div class="order-list">
          <div class="order-item" v-for="order in recentOrders" :key="order.id" 
               @click="goToOrderDetail(order.id)">
            <div class="order-info">
              <div class="order-type">
                <el-tag size="small">{{ getDeliveryTypeText(order.deliveryType) }}</el-tag>
                <el-tag size="small" :type="getStatusType(order.status)">
                  {{ getStatusText(order.status) }}
                </el-tag>
              </div>
              <p class="order-address">
                {{ order.pickupAddress }} → {{ order.deliveryAddress }}
              </p>
              <p class="order-time">{{ formatTime(order.createTime) }}</p>
            </div>
            <div class="order-fee">
              ¥{{ order.totalAmount?.toFixed(2) }}
            </div>
          </div>
        </div>
      </div>

      <!-- 设置菜单 -->
      <div class="menu-section">
        <div class="menu-item">
          <div class="menu-icon setting">
            <el-icon><Setting /></el-icon>
          </div>
          <div class="menu-content">
            <span>设置</span>
          </div>
          <el-icon class="arrow"><ArrowRight /></el-icon>
        </div>

        <div class="menu-item">
          <div class="menu-icon help">
            <el-icon><QuestionFilled /></el-icon>
          </div>
          <div class="menu-content">
            <span>帮助与反馈</span>
          </div>
          <el-icon class="arrow"><ArrowRight /></el-icon>
        </div>
      </div>

      <!-- 退出登录 -->
      <div class="logout-section">
        <el-button type="danger" plain @click="handleLogout" class="logout-btn">
          退出登录
        </el-button>
      </div>
    </template>
  </div>
</template>

<style scoped>
.profile-page {
  min-height: 100vh;
  background: #f5f7fa;
  padding-bottom: 80px;
}

.page-header {
  background: linear-gradient(135deg, #FF7A1A, #FF9A4A);
  color: white;
  padding: 40px 20px 60px;
}

.page-header h2 {
  font-size: 24px;
  font-weight: 600;
}

.user-card {
  background: #fff;
  margin: -30px 16px 16px;
  border-radius: 12px;
  padding: 20px;
  display: flex;
  align-items: center;
  justify-content: space-between;
  box-shadow: 0 4px 12px rgba(0,0,0,0.08);
}

.user-info {
  display: flex;
  align-items: center;
  gap: 16px;
}

.user-detail .nickname {
  font-size: 20px;
  font-weight: 600;
  margin-bottom: 4px;
}

.user-detail .phone {
  font-size: 14px;
  color: #999;
  margin-bottom: 8px;
}

.menu-section {
  background: #fff;
  margin: 12px 16px;
  border-radius: 12px;
  overflow: hidden;
  box-shadow: 0 2px 8px rgba(0,0,0,0.04);
}

.menu-item {
  display: flex;
  align-items: center;
  padding: 16px;
  cursor: pointer;
  transition: background 0.2s;
}

.menu-item:hover {
  background: #f9fafb;
}

.menu-item:not(:last-child) {
  border-bottom: 1px solid #f0f0f0;
}

.menu-icon {
  width: 40px;
  height: 40px;
  border-radius: 10px;
  display: flex;
  align-items: center;
  justify-content: center;
  font-size: 20px;
  color: white;
  background: #FF7A1A;
  margin-right: 12px;
}

.menu-icon.wallet {
  background: #F59E0B;
}

.menu-icon.address {
  background: #10B981;
}

.menu-icon.rider {
  background: #3B82F6;
}

.menu-icon.setting {
  background: #6B7280;
}

.menu-icon.help {
  background: #8B5CF6;
}

.menu-content {
  flex: 1;
}

.menu-content span {
  display: block;
}

.menu-content span:first-child {
  font-size: 15px;
  color: #333;
}

.menu-desc {
  font-size: 12px;
  color: #999;
  margin-top: 2px;
}

.arrow {
  color: #ccc;
}

.recent-orders {
  background: #fff;
  margin: 12px 16px;
  border-radius: 12px;
  padding: 16px;
  box-shadow: 0 2px 8px rgba(0,0,0,0.04);
}

.section-header {
  display: flex;
  justify-content: space-between;
  align-items: center;
  margin-bottom: 12px;
}

.section-header h4 {
  font-size: 16px;
  font-weight: 600;
}

.order-item {
  display: flex;
  justify-content: space-between;
  align-items: center;
  padding: 12px 0;
  cursor: pointer;
}

.order-item:not(:last-child) {
  border-bottom: 1px solid #f0f0f0;
}

.order-type {
  display: flex;
  gap: 8px;
  margin-bottom: 6px;
}

.order-address {
  font-size: 14px;
  color: #333;
  margin-bottom: 4px;
  white-space: nowrap;
  overflow: hidden;
  text-overflow: ellipsis;
  max-width: 250px;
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

.logout-section {
  padding: 24px 16px;
}

.logout-btn {
  width: 100%;
  height: 44px;
  font-size: 16px;
}
</style>
