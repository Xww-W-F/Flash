<script setup>
import { ref, onMounted } from 'vue'
import { useRouter } from 'vue-router'
import { getUserInfo } from '@/api/service'

const router = useRouter()
const userInfo = ref(null)

onMounted(async () => {
  try {
    userInfo.value = await getUserInfo()
  } catch (e) {
    console.error('获取用户信息失败', e)
  }
})

const deliveryTypes = [
  { id: 1, name: '外卖配送', icon: '🍔', desc: '食堂、外卖代取', color: '#FF7A1A' },
  { id: 2, name: '快递代取', icon: '📦', desc: '菜鸟、京东、顺丰', color: '#11B5A4' },
  { id: 3, name: '文件送达', icon: '📄', desc: '文件、资料代送', color: '#3B82F6' },
  { id: 4, name: '物品配送', icon: '🎒', desc: '其他物品配送', color: '#8B5CF6' }
]

function handleCreateOrder(type) {
  router.push({ path: '/order/create', query: { type: type.id } })
}
</script>

<template>
  <div class="home-page">
    <!-- 头部 -->
    <div class="header">
      <div class="header-content">
        <div class="greeting">
          <h2>你好，{{ userInfo?.nickname || '同学' }} 👋</h2>
          <p>今天需要什么配送服务？</p>
        </div>
        <div class="header-actions">
          <el-badge :value="3" :max="99">
            <el-button circle>
              <el-icon><Bell /></el-icon>
            </el-button>
          </el-badge>
        </div>
      </div>
    </div>

    <!-- 配送类型 -->
    <div class="section">
      <h3 class="section-title">选择配送类型</h3>
      <div class="delivery-grid">
        <div
          v-for="type in deliveryTypes"
          :key="type.id"
          class="delivery-card"
          @click="handleCreateOrder(type)"
        >
          <div class="delivery-icon" :style="{ background: type.color + '15', color: type.color }">
            <span>{{ type.icon }}</span>
          </div>
          <div class="delivery-info">
            <div class="delivery-name">{{ type.name }}</div>
            <div class="delivery-desc">{{ type.desc }}</div>
          </div>
          <el-icon class="delivery-arrow"><ArrowRight /></el-icon>
        </div>
      </div>
    </div>

    <!-- 快捷入口 -->
    <div class="section">
      <h3 class="section-title">快捷入口</h3>
      <div class="quick-grid">
        <div class="quick-item" @click="router.push('/order/list')">
          <el-icon size="24" color="#FF7A1A"><List /></el-icon>
          <span>我的订单</span>
        </div>
        <div class="quick-item" @click="router.push('/address')">
          <el-icon size="24" color="#11B5A4"><Location /></el-icon>
          <span>地址管理</span>
        </div>
        <div class="quick-item" @click="router.push('/rider/apply')">
          <el-icon size="24" color="#3B82F6"><Bicycle /></el-icon>
          <span>成为骑手</span>
        </div>
        <div class="quick-item" @click="router.push('/profile')">
          <el-icon size="24" color="#8B5CF6"><User /></el-icon>
          <span>个人中心</span>
        </div>
      </div>
    </div>

    <!-- 底部导航 -->
    <div class="tabbar">
      <div class="tabbar-item active" @click="router.push('/')">
        <el-icon size="24"><HomeFilled /></el-icon>
        <span>首页</span>
      </div>
      <div class="tabbar-item" @click="router.push('/order/list')">
        <el-icon size="24"><Document /></el-icon>
        <span>订单</span>
      </div>
      <div class="tabbar-item" @click="router.push('/rider/orders')">
        <el-icon size="24"><Bicycle /></el-icon>
        <span>接单</span>
      </div>
      <div class="tabbar-item" @click="router.push('/profile')">
        <el-icon size="24"><User /></el-icon>
        <span>我的</span>
      </div>
    </div>
  </div>
</template>

<style scoped>
.home-page {
  min-height: 100vh;
  background: #f5f7fa;
  padding-bottom: 80px;
}

.header {
  background: linear-gradient(135deg, #FF7A1A 0%, #FF9A4D 100%);
  padding: 20px;
  padding-top: 40px;
  border-radius: 0 0 24px 24px;
}

.header-content {
  display: flex;
  justify-content: space-between;
  align-items: center;
}

.greeting h2 {
  color: #fff;
  font-size: 24px;
  font-weight: 700;
  margin-bottom: 4px;
}

.greeting p {
  color: rgba(255, 255, 255, 0.8);
  font-size: 14px;
}

.section {
  padding: 20px;
}

.section-title {
  font-size: 18px;
  font-weight: 600;
  color: #1a1a2e;
  margin-bottom: 16px;
}

.delivery-grid {
  display: flex;
  flex-direction: column;
  gap: 12px;
}

.delivery-card {
  display: flex;
  align-items: center;
  gap: 16px;
  background: #fff;
  padding: 16px;
  border-radius: 12px;
  box-shadow: 0 2px 8px rgba(0, 0, 0, 0.05);
  cursor: pointer;
  transition: all 0.2s;
}

.delivery-card:hover {
  transform: translateY(-2px);
  box-shadow: 0 4px 16px rgba(0, 0, 0, 0.1);
}

.delivery-icon {
  width: 48px;
  height: 48px;
  border-radius: 12px;
  display: flex;
  align-items: center;
  justify-content: center;
  font-size: 24px;
}

.delivery-info {
  flex: 1;
}

.delivery-name {
  font-size: 16px;
  font-weight: 600;
  color: #1a1a2e;
  margin-bottom: 4px;
}

.delivery-desc {
  font-size: 12px;
  color: #666;
}

.delivery-arrow {
  color: #999;
}

.quick-grid {
  display: grid;
  grid-template-columns: repeat(4, 1fr);
  gap: 16px;
}

.quick-item {
  display: flex;
  flex-direction: column;
  align-items: center;
  gap: 8px;
  background: #fff;
  padding: 16px 8px;
  border-radius: 12px;
  cursor: pointer;
  transition: all 0.2s;
}

.quick-item:hover {
  transform: translateY(-2px);
  box-shadow: 0 4px 16px rgba(0, 0, 0, 0.1);
}

.quick-item span {
  font-size: 12px;
  color: #666;
}

.tabbar {
  position: fixed;
  bottom: 0;
  left: 0;
  right: 0;
  height: 60px;
  background: #fff;
  display: flex;
  align-items: center;
  justify-content: space-around;
  box-shadow: 0 -2px 10px rgba(0, 0, 0, 0.05);
  z-index: 100;
}

.tabbar-item {
  display: flex;
  flex-direction: column;
  align-items: center;
  gap: 4px;
  cursor: pointer;
  color: #666;
  font-size: 12px;
}

.tabbar-item.active {
  color: #FF7A1A;
}
</style>
