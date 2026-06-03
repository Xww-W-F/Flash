<script setup>
import { ref, reactive, onMounted } from 'vue'
import { useRouter, useRoute } from 'vue-router'
import { ElMessage } from 'element-plus'
import { createOrder, calculateFee, getAddressList, getDefaultAddress } from '@/api/service'

const router = useRouter()
const route = useRoute()
const loading = ref(false)
const addressList = ref([])
const showPickupAddress = ref(false)
const showDeliveryAddress = ref(false)

const form = reactive({
  deliveryType: parseInt(route.query.type) || 1,
  pickupAddress: '',
  pickupLat: '',
  pickupLng: '',
  pickupContact: '',
  pickupPhone: '',
  deliveryAddress: '',
  deliveryLat: '',
  deliveryLng: '',
  deliveryContact: '',
  deliveryPhone: '',
  itemDesc: '',
  weight: 0,
  remark: ''
})

const deliveryFee = ref(0)

const deliveryTypes = [
  { id: 1, name: '外卖配送' },
  { id: 2, name: '快递代取' },
  { id: 3, name: '文件送达' },
  { id: 4, name: '物品配送' }
]

onMounted(async () => {
  try {
    addressList.value = await getAddressList()
    // 设置默认收货地址
    const defaultAddr = addressList.value.find(a => a.isDefault === 1)
    if (defaultAddr) {
      form.deliveryAddress = defaultAddr.address
      form.deliveryLat = defaultAddr.lat
      form.deliveryLng = defaultAddr.lng
      form.deliveryContact = defaultAddr.contact
      form.deliveryPhone = defaultAddr.phone
    }
  } catch (e) {
    console.error('获取地址列表失败', e)
  }
})

// 选择地址
function selectPickupAddress(addr) {
  form.pickupAddress = addr.address
  form.pickupLat = addr.lat
  form.pickupLng = addr.lng
  form.pickupContact = addr.contact
  form.pickupPhone = addr.phone
  showPickupAddress.value = false
  calculateDeliveryFee()
}

function selectDeliveryAddress(addr) {
  form.deliveryAddress = addr.address
  form.deliveryLat = addr.lat
  form.deliveryLng = addr.lng
  form.deliveryContact = addr.contact
  form.deliveryPhone = addr.phone
  showDeliveryAddress.value = false
  calculateDeliveryFee()
}

// 计算配送费
async function calculateDeliveryFee() {
  if (!form.pickupLat || !form.deliveryLat) return
  
  try {
    deliveryFee.value = await calculateFee({
      pickupLat: form.pickupLat,
      pickupLng: form.pickupLng,
      deliveryLat: form.deliveryLat,
      deliveryLng: form.deliveryLng,
      weight: form.weight,
      deliveryType: form.deliveryType
    })
  } catch (e) {
    console.error('计算配送费失败', e)
  }
}

// 提交订单
async function handleSubmit() {
  if (!form.pickupAddress) {
    ElMessage.warning('请选择取货地址')
    return
  }
  if (!form.deliveryAddress) {
    ElMessage.warning('请选择收货地址')
    return
  }

  loading.value = true
  try {
    const order = await createOrder(form)
    ElMessage.success('下单成功')
    router.push(`/order/${order.id}`)
  } catch (e) {
    console.error('创建订单失败', e)
  } finally {
    loading.value = false
  }
}
</script>

<template>
  <div class="create-order-page">
    <!-- 头部 -->
    <div class="page-header">
      <el-button text @click="router.back()">
        <el-icon><ArrowLeft /></el-icon>
      </el-button>
      <h3>创建订单</h3>
      <div></div>
    </div>

    <!-- 配送类型 -->
    <div class="section">
      <div class="section-title">配送类型</div>
      <div class="type-grid">
        <div
          v-for="type in deliveryTypes"
          :key="type.id"
          class="type-item"
          :class="{ active: form.deliveryType === type.id }"
          @click="form.deliveryType = type.id"
        >
          {{ type.name }}
        </div>
      </div>
    </div>

    <!-- 地址信息 -->
    <div class="section">
      <div class="address-card" @click="showPickupAddress = true">
        <div class="address-dot pickup"></div>
        <div class="address-info">
          <div class="address-label">取货地址</div>
          <div class="address-text">{{ form.pickupAddress || '请选择取货地址' }}</div>
        </div>
        <el-icon><ArrowRight /></el-icon>
      </div>

      <div class="address-card" @click="showDeliveryAddress = true">
        <div class="address-dot delivery"></div>
        <div class="address-info">
          <div class="address-label">收货地址</div>
          <div class="address-text">{{ form.deliveryAddress || '请选择收货地址' }}</div>
        </div>
        <el-icon><ArrowRight /></el-icon>
      </div>
    </div>

    <!-- 物品信息 -->
    <div class="section">
      <div class="section-title">物品信息</div>
      <el-input
        v-model="form.itemDesc"
        type="textarea"
        :rows="3"
        placeholder="请描述物品信息（选填）"
      />
      <div class="weight-row">
        <span>物品重量</span>
        <el-input-number v-model="form.weight" :min="0" :max="50" :step="0.5" size="small" />
        <span>kg</span>
      </div>
      <el-input
        v-model="form.remark"
        placeholder="备注信息（选填）"
        style="margin-top: 12px"
      />
    </div>

    <!-- 配送费 -->
    <div class="section fee-section">
      <div class="fee-row">
        <span>配送费</span>
        <span class="fee-amount">¥{{ deliveryFee.toFixed(2) }}</span>
      </div>
    </div>

    <!-- 提交按钮 -->
    <div class="submit-section">
      <el-button
        type="primary"
        size="large"
        class="submit-btn"
        :loading="loading"
        @click="handleSubmit"
      >
        提交订单
      </el-button>
    </div>

    <!-- 选择地址弹窗 -->
    <el-drawer v-model="showPickupAddress" title="选择取货地址" size="80%">
      <div class="address-list">
        <div
          v-for="addr in addressList"
          :key="addr.id"
          class="address-item"
          @click="selectPickupAddress(addr)"
        >
          <div class="address-item-info">
            <div class="address-item-name">{{ addr.name }}</div>
            <div class="address-item-detail">{{ addr.address }}</div>
          </div>
          <el-icon v-if="form.pickupAddress === addr.address"><Check /></el-icon>
        </div>
      </div>
    </el-drawer>

    <el-drawer v-model="showDeliveryAddress" title="选择收货地址" size="80%">
      <div class="address-list">
        <div
          v-for="addr in addressList"
          :key="addr.id"
          class="address-item"
          @click="selectDeliveryAddress(addr)"
        >
          <div class="address-item-info">
            <div class="address-item-name">{{ addr.name }}</div>
            <div class="address-item-detail">{{ addr.address }}</div>
          </div>
          <el-icon v-if="form.deliveryAddress === addr.address"><Check /></el-icon>
        </div>
      </div>
    </el-drawer>
  </div>
</template>

<style scoped>
.create-order-page {
  min-height: 100vh;
  background: #f5f7fa;
  padding-bottom: 100px;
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

.section {
  background: #fff;
  margin: 12px;
  padding: 16px;
  border-radius: 12px;
}

.section-title {
  font-size: 16px;
  font-weight: 600;
  margin-bottom: 12px;
}

.type-grid {
  display: grid;
  grid-template-columns: repeat(4, 1fr);
  gap: 12px;
}

.type-item {
  padding: 12px;
  text-align: center;
  background: #f5f7fa;
  border-radius: 8px;
  cursor: pointer;
  font-size: 14px;
  transition: all 0.2s;
}

.type-item.active {
  background: #FF7A1A;
  color: #fff;
}

.address-card {
  display: flex;
  align-items: center;
  gap: 12px;
  padding: 16px 0;
  border-bottom: 1px solid #f0f0f0;
  cursor: pointer;
}

.address-card:last-child {
  border-bottom: none;
}

.address-dot {
  width: 12px;
  height: 12px;
  border-radius: 50%;
}

.address-dot.pickup {
  background: #FF7A1A;
}

.address-dot.delivery {
  background: #11B5A4;
}

.address-info {
  flex: 1;
}

.address-label {
  font-size: 12px;
  color: #999;
  margin-bottom: 4px;
}

.address-text {
  font-size: 14px;
  color: #333;
}

.weight-row {
  display: flex;
  align-items: center;
  gap: 12px;
  margin-top: 12px;
  font-size: 14px;
}

.fee-section {
  background: linear-gradient(135deg, #FF7A1A 0%, #FF9A4D 100%);
}

.fee-row {
  display: flex;
  justify-content: space-between;
  align-items: center;
}

.fee-row span:first-child {
  color: rgba(255, 255, 255, 0.8);
  font-size: 14px;
}

.fee-amount {
  color: #fff;
  font-size: 24px;
  font-weight: 700;
}

.submit-section {
  position: fixed;
  bottom: 0;
  left: 0;
  right: 0;
  padding: 16px 20px;
  background: #fff;
  box-shadow: 0 -2px 10px rgba(0, 0, 0, 0.05);
}

.submit-btn {
  width: 100%;
  height: 48px;
  font-size: 16px;
  font-weight: 600;
  border-radius: 12px;
}

.address-list {
  padding: 0 16px;
}

.address-item {
  display: flex;
  align-items: center;
  justify-content: space-between;
  padding: 16px 0;
  border-bottom: 1px solid #f0f0f0;
  cursor: pointer;
}

.address-item-name {
  font-size: 16px;
  font-weight: 600;
  margin-bottom: 4px;
}

.address-item-detail {
  font-size: 14px;
  color: #666;
}
</style>
