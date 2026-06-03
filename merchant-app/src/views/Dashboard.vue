<script setup>
import { ref, onMounted } from 'vue'
import { useRouter } from 'vue-router'
import { getOrderList, getOrderStatistics } from '@/api/service'
import * as echarts from 'echarts'

const router = useRouter()
const loading = ref(false)

// 统计数据
const stats = ref({
  todayOrders: 0,
  todayAmount: 0,
  pendingOrders: 0,
  deliveringOrders: 0
})

// 最近订单
const recentOrders = ref([])

onMounted(() => {
  loadData()
  initCharts()
})

async function loadData() {
  loading.value = true
  try {
    // 模拟数据
    stats.value = {
      todayOrders: 28,
      todayAmount: 156.50,
      pendingOrders: 5,
      deliveringOrders: 3
    }
    
    // 加载最近订单
    const res = await getOrderList({ page: 1, size: 5 })
    recentOrders.value = res.records || []
  } catch (e) {
    console.error('加载数据失败', e)
  } finally {
    loading.value = false
  }
}

function initCharts() {
  // 订单趋势图
  const trendChart = echarts.init(document.getElementById('orderTrend'))
  trendChart.setOption({
    tooltip: { trigger: 'axis' },
    xAxis: {
      type: 'category',
      data: ['周一', '周二', '周三', '周四', '周五', '周六', '周日']
    },
    yAxis: { type: 'value' },
    series: [{
      name: '订单量',
      type: 'line',
      smooth: true,
      data: [32, 28, 35, 42, 38, 56, 48],
      areaStyle: {
        color: new echarts.graphic.LinearGradient(0, 0, 0, 1, [
          { offset: 0, color: 'rgba(59,130,246,0.3)' },
          { offset: 1, color: 'rgba(59,130,246,0.05)' }
        ])
      },
      lineStyle: { color: '#3B82F6' },
      itemStyle: { color: '#3B82F6' }
    }]
  })

  // 配送类型分布
  const typeChart = echarts.init(document.getElementById('orderType'))
  typeChart.setOption({
    tooltip: { trigger: 'item' },
    legend: { bottom: '5%' },
    series: [{
      name: '配送类型',
      type: 'pie',
      radius: ['40%', '70%'],
      avoidLabelOverlap: false,
      itemStyle: { borderRadius: 10 },
      label: { show: false },
      emphasis: {
        label: { show: true, fontSize: 14, fontWeight: 'bold' }
      },
      data: [
        { value: 156, name: '外卖配送', itemStyle: { color: '#3B82F6' } },
        { value: 89, name: '快递代取', itemStyle: { color: '#10B981' } },
        { value: 45, name: '文件送达', itemStyle: { color: '#F59E0B' } },
        { value: 32, name: '物品配送', itemStyle: { color: '#8B5CF6' } }
      ]
    }]
  })

  // 响应式
  window.addEventListener('resize', () => {
    trendChart.resize()
    typeChart.resize()
  })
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

function formatTime(time) {
  if (!time) return '-'
  return new Date(time).toLocaleString('zh-CN')
}
</script>

<template>
  <div class="dashboard-page" v-loading="loading">
    <!-- 统计卡片 -->
    <div class="stat-cards">
      <div class="stat-card">
        <div class="stat-icon" style="background: #EFF6FF;">
          <el-icon :size="24" color="#3B82F6"><Document /></el-icon>
        </div>
        <div class="stat-info">
          <p class="stat-value">{{ stats.todayOrders }}</p>
          <p class="stat-label">今日订单</p>
        </div>
      </div>
      
      <div class="stat-card">
        <div class="stat-icon" style="background: #F0FDF4;">
          <el-icon :size="24" color="#10B981"><Wallet /></el-icon>
        </div>
        <div class="stat-info">
          <p class="stat-value">¥{{ stats.todayAmount?.toFixed(2) }}</p>
          <p class="stat-label">今日收入</p>
        </div>
      </div>
      
      <div class="stat-card">
        <div class="stat-icon" style="background: #FFF7ED;">
          <el-icon :size="24" color="#F59E0B"><Clock /></el-icon>
        </div>
        <div class="stat-info">
          <p class="stat-value">{{ stats.pendingOrders }}</p>
          <p class="stat-label">待接单</p>
        </div>
      </div>
      
      <div class="stat-card">
        <div class="stat-icon" style="background: #F5F3FF;">
          <el-icon :size="24" color="#8B5CF6"><Van /></el-icon>
        </div>
        <div class="stat-info">
          <p class="stat-value">{{ stats.deliveringOrders }}</p>
          <p class="stat-label">配送中</p>
        </div>
      </div>
    </div>

    <!-- 图表区域 -->
    <div class="charts-row">
      <div class="chart-card">
        <h4 class="chart-title">本周订单趋势</h4>
        <div id="orderTrend" class="chart"></div>
      </div>
      <div class="chart-card">
        <h4 class="chart-title">配送类型分布</h4>
        <div id="orderType" class="chart"></div>
      </div>
    </div>

    <!-- 最近订单 -->
    <div class="recent-orders-card">
      <div class="card-header">
        <h4>最近订单</h4>
        <el-button text type="primary" @click="router.push('/orders')">查看全部</el-button>
      </div>
      
      <el-table :data="recentOrders" style="width: 100%">
        <el-table-column prop="orderNo" label="订单编号" width="180" />
        <el-table-column label="配送类型" width="100">
          <template #default="{ row }">
            {{ ['外卖配送', '快递代取', '文件送达', '物品配送'][row.deliveryType - 1] }}
          </template>
        </el-table-column>
        <el-table-column prop="pickupAddress" label="取货地址" show-overflow-tooltip />
        <el-table-column prop="deliveryAddress" label="收货地址" show-overflow-tooltip />
        <el-table-column label="状态" width="100">
          <template #default="{ row }">
            <el-tag :type="getStatusType(row.status)" size="small">
              {{ getStatusText(row.status) }}
            </el-tag>
          </template>
        </el-table-column>
        <el-table-column label="金额" width="100">
          <template #default="{ row }">
            <span class="amount">¥{{ row.totalAmount?.toFixed(2) }}</span>
          </template>
        </el-table-column>
        <el-table-column label="下单时间" width="180">
          <template #default="{ row }">
            {{ formatTime(row.createTime) }}
          </template>
        </el-table-column>
        <el-table-column label="操作" width="100" fixed="right">
          <template #default="{ row }">
            <el-button text type="primary" @click="router.push(`/orders/${row.id}`)">
              详情
            </el-button>
          </template>
        </el-table-column>
      </el-table>
    </div>
  </div>
</template>

<style scoped>
.dashboard-page {
  padding: 0;
}

.stat-cards {
  display: grid;
  grid-template-columns: repeat(4, 1fr);
  gap: 20px;
  margin-bottom: 20px;
}

.stat-card {
  background: #fff;
  border-radius: 12px;
  padding: 20px;
  display: flex;
  align-items: center;
  gap: 16px;
  box-shadow: 0 2px 8px rgba(0,0,0,0.04);
}

.stat-icon {
  width: 56px;
  height: 56px;
  border-radius: 12px;
  display: flex;
  align-items: center;
  justify-content: center;
}

.stat-value {
  font-size: 24px;
  font-weight: 700;
  color: #1E293B;
  margin-bottom: 4px;
}

.stat-label {
  font-size: 14px;
  color: #6B7280;
}

.charts-row {
  display: grid;
  grid-template-columns: repeat(2, 1fr);
  gap: 20px;
  margin-bottom: 20px;
}

.chart-card {
  background: #fff;
  border-radius: 12px;
  padding: 20px;
  box-shadow: 0 2px 8px rgba(0,0,0,0.04);
}

.chart-title {
  font-size: 16px;
  font-weight: 600;
  color: #1E293B;
  margin-bottom: 16px;
}

.chart {
  height: 300px;
}

.recent-orders-card {
  background: #fff;
  border-radius: 12px;
  padding: 20px;
  box-shadow: 0 2px 8px rgba(0,0,0,0.04);
}

.card-header {
  display: flex;
  justify-content: space-between;
  align-items: center;
  margin-bottom: 16px;
}

.card-header h4 {
  font-size: 16px;
  font-weight: 600;
  color: #1E293B;
}

.amount {
  font-weight: 600;
  color: #F59E0B;
}
</style>
