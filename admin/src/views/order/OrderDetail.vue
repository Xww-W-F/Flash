<script setup>
import { ref, onMounted } from 'vue'
import { useRoute, useRouter } from 'vue-router'
import { getOrderStatusStyle } from '@/constants/enums'
import { getOrderDetail } from '@/api/service'
import { ElMessage, ElMessageBox } from 'element-plus'

const route = useRoute()
const router = useRouter()

const order = ref(null)

onMounted(async () => {
  const orderId = route.params.id
  try {
    const res = await getOrderDetail(orderId)
    order.value = res
  } catch (e) {
    // 错误已在拦截器中处理
  }
})

function getStatusStyle(status) {
  return getOrderStatusStyle(status)
}

function goBack() {
  router.push('/order/list')
}

// 修改状态
function handleChangeStatus() {
  ElMessageBox.confirm('确定要修改该订单的状态吗？', '操作确认', {
    confirmButtonText: '确定',
    cancelButtonText: '取消',
    type: 'warning'
  }).then(() => {
    ElMessage.success('状态已更新')
  }).catch(() => {})
}

// 退款
function handleRefund() {
  ElMessageBox.prompt('请输入退款原因', '退款确认', {
    confirmButtonText: '确认退款',
    cancelButtonText: '取消',
    inputPlaceholder: '退款原因',
    type: 'warning'
  }).then(({ value }) => {
    ElMessage.success('退款申请已提交')
  }).catch(() => {})
}
</script>

<template>
  <div class="order-detail-page animate-fade-in" v-if="order">
    <el-page-header @back="goBack" title="返回订单列表">
      <template #content>
        <span class="page-title">订单详情</span>
      </template>
    </el-page-header>

    <div class="detail-content">
      <!-- 订单基本信息 -->
      <el-card shadow="never">
        <template #header>
          <div class="card-header">
            <div>
              <span style="margin-right: 12px">订单号: <b class="num">{{ order.id }}</b></span>
              <el-tag :type="getStatusStyle(order.status).type" size="large">
                {{ getStatusStyle(order.status).label }}
              </el-tag>
            </div>
            <div class="action-btns">
              <el-button type="primary" plain @click="handleChangeStatus">修改状态</el-button>
              <el-button type="danger" plain @click="handleRefund">退款</el-button>
            </div>
          </div>
        </template>

        <div class="info-grid">
          <div class="info-section">
            <h4>配送信息</h4>
            <div class="info-row">
              <span class="label">配送类型</span>
              <span class="value">{{ order.typeName }}</span>
            </div>
            <div class="info-row">
              <span class="label">物品描述</span>
              <span class="value">{{ order.item }}</span>
            </div>
            <div class="info-row">
              <span class="label">取货地址</span>
              <span class="value">校园餐厅 3 楼</span>
            </div>
            <div class="info-row">
              <span class="label">收货地址</span>
              <span class="value">{{ order.address }}</span>
            </div>
            <div class="info-row">
              <span class="label">备注</span>
              <span class="value">{{ order.remark || '无' }}</span>
            </div>
          </div>

          <div class="info-section">
            <h4>费用信息</h4>
            <div class="info-row">
              <span class="label">配送费</span>
              <span class="value text-brand">¥{{ order.fee }}</span>
            </div>
            <div class="info-row">
              <span class="label">支付方式</span>
              <span class="value">余额支付</span>
            </div>
            <div class="info-row">
              <span class="label">下单时间</span>
              <span class="value">{{ order.createTime }}</span>
            </div>
          </div>

          <div class="info-section">
            <h4>骑手信息</h4>
            <div class="info-row">
              <span class="label">骑手</span>
              <span class="value">{{ order.rider }}</span>
            </div>
            <div class="info-row">
              <span class="label">接单时间</span>
              <span class="value">2026-06-02 10:32</span>
            </div>
            <div class="info-row">
              <span class="label">送达时间</span>
              <span class="value">{{ order.status >= 6 ? '2026-06-02 10:58' : '—' }}</span>
            </div>
          </div>
        </div>
      </el-card>

      <!-- 订单轨迹 -->
      <el-card shadow="never" style="margin-top: 18px">
        <template #header>
          <span>订单轨迹</span>
        </template>

        <el-timeline>
          <el-timeline-item timestamp="2026-06-02 10:25" placement="top" type="primary">
            <span>用户提交订单</span>
          </el-timeline-item>
          <el-timeline-item timestamp="2026-06-02 10:28" placement="top" type="primary">
            <span>骑手 张三 接单</span>
          </el-timeline-item>
          <el-timeline-item timestamp="2026-06-02 10:35" placement="top" type="warning">
            <span>骑手到达取货点</span>
          </el-timeline-item>
          <el-timeline-item timestamp="2026-06-02 10:42" placement="top" type="success">
            <span>开始配送</span>
          </el-timeline-item>
          <el-timeline-item timestamp="2026-06-02 10:58" placement="top" type="success">
            <span>已送达</span>
          </el-timeline-item>
        </el-timeline>
      </el-card>
    </div>
  </div>
</template>

<style scoped>
.page-title {
  font-size: 18px;
  font-weight: 600;
}

.detail-content {
  margin-top: 24px;
}

.card-header {
  display: flex;
  align-items: center;
  justify-content: space-between;
}

.action-btns {
  display: flex;
  gap: 10px;
}

.info-grid {
  display: grid;
  grid-template-columns: repeat(3, 1fr);
  gap: 24px;
}

.info-section h4 {
  font-size: 14px;
  font-weight: 600;
  color: var(--fc-text-1);
  margin-bottom: 14px;
  padding-bottom: 10px;
  border-bottom: 1px solid var(--fc-border);
}

.info-row {
  display: flex;
  justify-content: space-between;
  padding: 8px 0;
  font-size: 13px;
}

.info-row .label {
  color: var(--fc-text-3);
}

.info-row .value {
  font-weight: 600;
  color: var(--fc-text-1);
}
</style>
