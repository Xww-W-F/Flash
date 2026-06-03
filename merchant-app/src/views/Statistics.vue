<script setup>
import { ref, onMounted } from 'vue'
import { getOrderStatistics, getFeeStatistics, getDeliveryStatistics } from '@/api/service'
import * as echarts from 'echarts'

const loading = ref(false)
const dateRange = ref([])
const activeTab = ref('order')

// 统计数据
const orderStats = ref({
  totalOrders: 0,
  completedOrders: 0,
  cancelledOrders: 0,
  completionRate: 0
})

const feeStats = ref({
  totalFee: 0,
  avgFee: 0,
  maxFee: 0,
  minFee: 0
})

const deliveryStats = ref({
  avgTime: 0,
  fastestTime: 0,
  slowestTime: 0,
  onTimeRate: 0
})

onMounted(() => {
  loadStatistics()
  initCharts()
})

async function loadStatistics() {
  loading.value = true
  try {
    // 模拟数据
    orderStats.value = {
      totalOrders: 1256,
      completedOrders: 1189,
      cancelledOrders: 67,
      completionRate: 94.7
    }
    
    feeStats.value = {
      totalFee: 8932.50,
      avgFee: 7.11,
      maxFee: 25.00,
      minFee: 3.00
    }
    
    deliveryStats.value = {
      avgTime: 22,
      fastestTime: 8,
      slowestTime: 45,
      onTimeRate: 96.2
    }
  } catch (e) {
    console.error('加载统计数据失败', e)
  } finally {
    loading.value = false
  }
}

function initCharts() {
  // 订单趋势图
  const trendChart = echarts.init(document.getElementById('orderTrendChart'))
  trendChart.setOption({
    tooltip: { trigger: 'axis' },
    legend: { data: ['订单量', '完成量'] },
    xAxis: {
      type: 'category',
      data: ['1月', '2月', '3月', '4月', '5月', '6月', '7月', '8月', '9月', '10月', '11月', '12月']
    },
    yAxis: { type: 'value' },
    series: [
      {
        name: '订单量',
        type: 'bar',
        data: [820, 932, 901, 1034, 1290, 1330, 1320, 1200, 1100, 1250, 1380, 1450],
        itemStyle: { color: '#3B82F6' }
      },
      {
        name: '完成量',
        type: 'bar',
        data: [780, 890, 860, 980, 1230, 1280, 1270, 1150, 1050, 1200, 1320, 1400],
        itemStyle: { color: '#10B981' }
      }
    ]
  })

  // 配送时效分布
  const timeChart = echarts.init(document.getElementById('deliveryTimeChart'))
  timeChart.setOption({
    tooltip: { trigger: 'item' },
    legend: { bottom: '5%' },
    series: [{
      name: '配送时效',
      type: 'pie',
      radius: ['40%', '70%'],
      data: [
        { value: 35, name: '10分钟内', itemStyle: { color: '#10B981' } },
        { value: 45, name: '10-20分钟', itemStyle: { color: '#3B82F6' } },
        { value: 15, name: '20-30分钟', itemStyle: { color: '#F59E0B' } },
        { value: 5, name: '30分钟以上', itemStyle: { color: '#EF4444' } }
      ]
    }]
  })

  // 配送类型统计
  const typeChart = echarts.init(document.getElementById('orderTypeChart'))
  typeChart.setOption({
    tooltip: { trigger: 'axis' },
    xAxis: {
      type: 'category',
      data: ['外卖配送', '快递代取', '文件送达', '物品配送']
    },
    yAxis: { type: 'value' },
    series: [{
      type: 'bar',
      data: [
        { value: 580, itemStyle: { color: '#3B82F6' } },
        { value: 320, itemStyle: { color: '#10B981' } },
        { value: 180, itemStyle: { color: '#F59E0B' } },
        { value: 176, itemStyle: { color: '#8B5CF6' } }
      ]
    }]
  })

  // 每小时订单分布
  const hourChart = echarts.init(document.getElementById('hourChart'))
  hourChart.setOption({
    tooltip: { trigger: 'axis' },
    xAxis: {
      type: 'category',
      data: Array.from({ length: 24 }, (_, i) => `${i}:00`)
    },
    yAxis: { type: 'value' },
    series: [{
      type: 'line',
      smooth: true,
      data: [5, 3, 2, 1, 2, 8, 25, 45, 38, 32, 28, 52, 68, 55, 35, 28, 42, 58, 65, 48, 32, 18, 12, 8],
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

  // 响应式
  window.addEventListener('resize', () => {
    trendChart.resize()
    timeChart.resize()
    typeChart.resize()
    hourChart.resize()
  })
}
</script>

<template>
  <div class="statistics-page" v-loading="loading">
    <div class="page-header">
      <h2>数据统计</h2>
      <el-date-picker
        v-model="dateRange"
        type="daterange"
        range-separator="至"
        start-placeholder="开始日期"
        end-placeholder="结束日期"
      />
    </div>

    <!-- 统计卡片 -->
    <div class="stat-cards">
      <div class="stat-card">
        <div class="stat-icon" style="background: #EFF6FF;">
          <el-icon :size="24" color="#3B82F6"><Document /></el-icon>
        </div>
        <div class="stat-info">
          <p class="stat-value">{{ orderStats.totalOrders }}</p>
          <p class="stat-label">总订单数</p>
        </div>
      </div>
      
      <div class="stat-card">
        <div class="stat-icon" style="background: #F0FDF4;">
          <el-icon :size="24" color="#10B981"><CircleCheck /></el-icon>
        </div>
        <div class="stat-info">
          <p class="stat-value">{{ orderStats.completedOrders }}</p>
          <p class="stat-label">完成订单</p>
        </div>
      </div>
      
      <div class="stat-card">
        <div class="stat-icon" style="background: #FFF7ED;">
          <el-icon :size="24" color="#F59E0B"><Wallet /></el-icon>
        </div>
        <div class="stat-info">
          <p class="stat-value">¥{{ feeStats.totalFee?.toFixed(2) }}</p>
          <p class="stat-label">总收入</p>
        </div>
      </div>
      
      <div class="stat-card">
        <div class="stat-icon" style="background: #F5F3FF;">
          <el-icon :size="24" color="#8B5CF6"><Timer /></el-icon>
        </div>
        <div class="stat-info">
          <p class="stat-value">{{ deliveryStats.avgTime }}分钟</p>
          <p class="stat-label">平均配送时长</p>
        </div>
      </div>
    </div>

    <!-- 详细统计 -->
    <el-tabs v-model="activeTab" class="stats-tabs">
      <el-tab-pane label="订单统计" name="order">
        <div class="charts-row">
          <div class="chart-card">
            <h4>订单趋势</h4>
            <div id="orderTrendChart" class="chart"></div>
          </div>
          <div class="chart-card">
            <h4>配送类型分布</h4>
            <div id="orderTypeChart" class="chart"></div>
          </div>
        </div>
      </el-tab-pane>

      <el-tab-pane label="配送统计" name="delivery">
        <div class="stats-detail">
          <div class="detail-card">
            <h4>配送时效</h4>
            <div class="detail-grid">
              <div class="detail-item">
                <p class="detail-value">{{ deliveryStats.avgTime }}分钟</p>
                <p class="detail-label">平均配送时长</p>
              </div>
              <div class="detail-item">
                <p class="detail-value">{{ deliveryStats.fastestTime }}分钟</p>
                <p class="detail-label">最快配送</p>
              </div>
              <div class="detail-item">
                <p class="detail-value">{{ deliveryStats.slowestTime }}分钟</p>
                <p class="detail-label">最慢配送</p>
              </div>
              <div class="detail-item">
                <p class="detail-value">{{ deliveryStats.onTimeRate }}%</p>
                <p class="detail-label">准时率</p>
              </div>
            </div>
          </div>
          <div class="chart-card">
            <h4>配送时效分布</h4>
            <div id="deliveryTimeChart" class="chart"></div>
          </div>
        </div>
      </el-tab-pane>

      <el-tab-pane label="时段分析" name="hour">
        <div class="chart-card">
          <h4>每小时订单分布</h4>
          <div id="hourChart" class="chart"></div>
        </div>
      </el-tab-pane>
    </el-tabs>
  </div>
</template>

<style scoped>
.statistics-page {
  padding: 0;
}

.page-header {
  display: flex;
  justify-content: space-between;
  align-items: center;
  margin-bottom: 20px;
}

.page-header h2 {
  font-size: 20px;
  font-weight: 600;
  color: #1E293B;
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

.stats-tabs {
  background: #fff;
  border-radius: 12px;
  padding: 20px;
  box-shadow: 0 2px 8px rgba(0,0,0,0.04);
}

.charts-row {
  display: grid;
  grid-template-columns: repeat(2, 1fr);
  gap: 20px;
}

.chart-card {
  background: #f9fafb;
  border-radius: 8px;
  padding: 16px;
}

.chart-card h4 {
  font-size: 15px;
  font-weight: 600;
  color: #1E293B;
  margin-bottom: 12px;
}

.chart {
  height: 300px;
}

.stats-detail {
  display: grid;
  grid-template-columns: 1fr 1fr;
  gap: 20px;
}

.detail-card {
  background: #f9fafb;
  border-radius: 8px;
  padding: 20px;
}

.detail-card h4 {
  font-size: 15px;
  font-weight: 600;
  color: #1E293B;
  margin-bottom: 16px;
}

.detail-grid {
  display: grid;
  grid-template-columns: repeat(2, 1fr);
  gap: 16px;
}

.detail-item {
  text-align: center;
  padding: 16px;
  background: #fff;
  border-radius: 8px;
}

.detail-value {
  font-size: 24px;
  font-weight: 700;
  color: #1E293B;
  margin-bottom: 4px;
}

.detail-label {
  font-size: 13px;
  color: #6B7280;
}
</style>
