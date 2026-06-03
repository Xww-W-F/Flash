<script setup>
import { ref, onMounted } from 'vue'
import { useRoute, useRouter } from 'vue-router'
import { getRiderDetail, getOrderList } from '@/api/service'

const route = useRoute()
const router = useRouter()

const rider = ref(null)
const recentOrders = ref([])

onMounted(async () => {
  const riderId = parseInt(route.params.id)
  try {
    const [riderRes, ordersRes] = await Promise.all([
      getRiderDetail(riderId),
      getOrderList({ riderId, pageSize: 5 })
    ])
    rider.value = riderRes
    recentOrders.value = ordersRes
  } catch (e) {
    // 错误已在拦截器中处理
  }
})

function goBack() {
  router.push('/rider/list')
}

function getOnlineLabel(status) {
  const map = { 0: '离线', 1: '空闲', 2: '配送中' }
  return map[status] || '未知'
}

function getOnlineType(status) {
  const map = { 0: 'info', 1: 'success', 2: 'warning' }
  return map[status] || 'info'
}
</script>

<template>
  <div class="rider-detail-page animate-fade-in" v-if="rider">
    <el-page-header @back="goBack" title="返回骑手列表">
      <template #content>
        <span class="page-title">骑手详情</span>
      </template>
    </el-page-header>

    <div class="detail-grid">
      <el-card shadow="never">
        <template #header>
          <div class="card-header">
            <span>基本信息</span>
            <el-tag :type="getOnlineType(rider.onlineStatus)">
              {{ getOnlineLabel(rider.onlineStatus) }}
            </el-tag>
          </div>
        </template>

        <div class="info-grid">
          <div class="info-item">
            <span class="info-label">骑手ID</span>
            <span class="info-value">{{ rider.id }}</span>
          </div>
          <div class="info-item">
            <span class="info-label">姓名</span>
            <span class="info-value">{{ rider.name }}</span>
          </div>
          <div class="info-item">
            <span class="info-label">手机号</span>
            <span class="info-value">{{ rider.phone }}</span>
          </div>
          <div class="info-item">
            <span class="info-label">加入时间</span>
            <span class="info-value">{{ rider.joinDate }}</span>
          </div>
        </div>
      </el-card>

      <el-card shadow="never">
        <template #header>
          <span>业绩数据</span>
        </template>

        <div class="stats-grid">
          <div class="stat-item">
            <div class="stat-num">{{ rider.totalOrders }}</div>
            <div class="stat-label">总单量</div>
          </div>
          <div class="stat-item">
            <div class="stat-num">{{ rider.todayOrders }}</div>
            <div class="stat-label">今日单量</div>
          </div>
          <div class="stat-item">
            <div class="stat-num text-warning">⭐ {{ rider.rating }}</div>
            <div class="stat-label">评分</div>
          </div>
          <div class="stat-item">
            <div class="stat-num text-success">{{ rider.onTimeRate }}</div>
            <div class="stat-label">准时率</div>
          </div>
        </div>
      </el-card>
    </div>

    <el-card shadow="never" style="margin-top: 18px">
      <template #header>
        <div class="card-header">
          <span>最近订单</span>
          <el-button type="primary" link>查看全部</el-button>
        </div>
      </template>

      <el-table :data="recentOrders" stripe>
        <el-table-column prop="id" label="订单号" width="160" />
        <el-table-column prop="typeName" label="类型" width="100" />
        <el-table-column prop="item" label="物品" />
        <el-table-column prop="receiver" label="收货地址" width="150" />
        <el-table-column prop="statusName" label="状态" width="80">
          <template #default="{ row }">
            <el-tag size="small">{{ row.statusName }}</el-tag>
          </template>
        </el-table-column>
        <el-table-column prop="createTime" label="下单时间" width="150" />
      </el-table>
    </el-card>
  </div>
</template>

<style scoped>
.page-title {
  font-size: 18px;
  font-weight: 600;
}

.detail-grid {
  display: grid;
  grid-template-columns: 1fr 1fr;
  gap: 18px;
  margin-top: 24px;
}

.card-header {
  display: flex;
  align-items: center;
  justify-content: space-between;
}

.info-grid {
  display: grid;
  grid-template-columns: 1fr 1fr;
  gap: 16px;
}

.info-item {
  display: flex;
  flex-direction: column;
  gap: 4px;
}

.info-label {
  font-size: 12px;
  color: var(--fc-text-3);
}

.info-value {
  font-size: 14px;
  font-weight: 600;
  color: var(--fc-text-1);
}

.stats-grid {
  display: grid;
  grid-template-columns: repeat(4, 1fr);
  gap: 16px;
  text-align: center;
}

.stat-item {
  padding: 12px;
  background: var(--fc-fill);
  border-radius: var(--radius-md);
}

.stat-num {
  font-size: 24px;
  font-weight: 700;
  color: var(--fc-text-1);
  margin-bottom: 4px;
}

.stat-label {
  font-size: 12px;
  color: var(--fc-text-3);
}
</style>
