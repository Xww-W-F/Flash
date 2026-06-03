<script setup>
import { ref, onMounted, onUnmounted, nextTick } from 'vue'
import * as echarts from 'echarts'
import { FC_PALETTE } from '@/constants/enums'
import {
  getRealtimeStats,
  getOrderTrend,
  getDeliveryTypePie,
  getRevenueData,
  getAnomalyOrderList
} from '@/api/service'

// 实时统计数据
const stats = ref({
  todayOrders: 0, todayRevenue: 0, onlineRiders: 0,
  activeUsers: 0, pendingOrders: 0, deliveringOrders: 0
})
const orderTrend = ref({ days: [], data: [] })
const deliveryTypePie = ref([])
const revenueData = ref({ days: [], riderIncome: [], platformIncome: [] })

// 指标卡配置
const statCards = ref([
  {
    key: 'todayOrders',
    label: '今日订单',
    icon: 'Box',
    color: '#FF7A1A',
    bgColor: 'rgba(255, 122, 26, 0.1)',
    gradient: 'linear-gradient(135deg, #FF7A1A 0%, #FF9A4D 100%)',
    delta: '+12%',
    deltaType: 'up',
    sparkline: [65, 72, 68, 85, 92, 88, 95]
  },
  {
    key: 'todayRevenue',
    label: '今日交易额',
    icon: 'Money',
    color: '#11B5A4',
    bgColor: 'rgba(17, 181, 164, 0.1)',
    gradient: 'linear-gradient(135deg, #11B5A4 0%, #2DD4BF 100%)',
    prefix: '¥',
    delta: '+8%',
    deltaType: 'up',
    sparkline: [520, 580, 620, 590, 680, 720, 780]
  },
  {
    key: 'onlineRiders',
    label: '在线骑手',
    icon: 'Bicycle',
    color: '#3B82F6',
    bgColor: 'rgba(59, 130, 246, 0.1)',
    gradient: 'linear-gradient(135deg, #3B82F6 0%, #60A5FA 100%)',
    delta: '实时',
    deltaType: 'info',
    sparkline: [18, 22, 20, 25, 23, 21, 23]
  },
  {
    key: 'activeUsers',
    label: '活跃用户',
    icon: 'User',
    color: '#8B5CF6',
    bgColor: 'rgba(139, 92, 246, 0.1)',
    gradient: 'linear-gradient(135deg, #8B5CF6 0%, #A78BFA 100%)',
    delta: '+5%',
    deltaType: 'up',
    sparkline: [75, 82, 78, 88, 85, 90, 89]
  },
  {
    key: 'pendingOrders',
    label: '待接单',
    icon: 'Clock',
    color: '#F59E0B',
    bgColor: 'rgba(245, 158, 11, 0.1)',
    gradient: 'linear-gradient(135deg, #F59E0B 0%, #FBBF24 100%)',
    delta: '积压偏高',
    deltaType: 'warning',
    sparkline: [8, 12, 15, 10, 14, 18, 12]
  },
  {
    key: 'deliveringOrders',
    label: '配送中',
    icon: 'Position',
    color: '#16A34A',
    bgColor: 'rgba(22, 163, 74, 0.1)',
    gradient: 'linear-gradient(135deg, #16A34A 0%, #22C55E 100%)',
    delta: '正常',
    deltaType: 'up',
    sparkline: [6, 8, 10, 7, 9, 11, 8]
  }
])

// 异常订单预警
const anomalyOrders = ref([])

// ECharts 实例
let trendChart = null
let pieChart = null
let revenueChart = null
let refreshTimer = null

// 初始化订单趋势图
function initTrendChart() {
  const dom = document.getElementById('trendChart')
  if (!dom) return
  try {
    trendChart = echarts.init(dom)
  } catch (e) { return }
  const option = {
    tooltip: {
      trigger: 'axis',
      backgroundColor: 'rgba(255, 255, 255, 0.98)',
      borderColor: 'rgba(0, 0, 0, 0.05)',
      borderWidth: 1,
      textStyle: { color: '#1A1D24', fontSize: 13 },
      borderRadius: 12,
      shadowBlur: 20,
      shadowColor: 'rgba(0, 0, 0, 0.08)',
      padding: [12, 16],
      formatter: function(params) {
        const data = params[0]
        return `<div style="font-weight: 600; margin-bottom: 8px">${data.name}</div>
                <div style="display: flex; align-items: center; gap: 8px">
                  <span style="display: inline-block; width: 8px; height: 8px; border-radius: 50%; background: #FF7A1A"></span>
                  <span>订单量</span>
                  <span style="font-weight: 700; margin-left: auto">${data.value}</span>
                </div>`
      }
    },
    grid: {
      left: 10,
      right: 20,
      top: 20,
      bottom: 10,
      containLabel: true
    },
    xAxis: {
      type: 'category',
      data: orderTrend.value.days,
      axisLine: { lineStyle: { color: '#E8EBF0' } },
      axisLabel: { color: '#8A92A6', fontSize: 11, interval: 4 },
      axisTick: { show: false }
    },
    yAxis: {
      type: 'value',
      axisLine: { show: false },
      axisLabel: { color: '#8A92A6', fontSize: 11 },
      axisTick: { show: false },
      splitLine: { lineStyle: { color: '#F0F2F6', type: 'dashed' } }
    },
    series: [{
      type: 'line',
      data: orderTrend.value.data,
      smooth: true,
      symbol: 'circle',
      symbolSize: 8,
      showSymbol: false,
      lineStyle: { 
        width: 3, 
        color: new echarts.graphic.LinearGradient(0, 0, 1, 0, [
          { offset: 0, color: '#FF7A1A' },
          { offset: 1, color: '#FF9A4D' }
        ])
      },
      itemStyle: { 
        color: '#FF7A1A',
        borderColor: '#fff',
        borderWidth: 2
      },
      areaStyle: {
        color: new echarts.graphic.LinearGradient(0, 0, 0, 1, [
          { offset: 0, color: 'rgba(255, 122, 26, 0.25)' },
          { offset: 0.5, color: 'rgba(255, 122, 26, 0.08)' },
          { offset: 1, color: 'rgba(255, 122, 26, 0)' }
        ])
      },
      emphasis: {
        itemStyle: {
          shadowBlur: 10,
          shadowColor: 'rgba(255, 122, 26, 0.4)'
        }
      }
    }]
  }
  trendChart.setOption(option)
}

// 初始化配送类型饼图
function initPieChart() {
  const dom = document.getElementById('pieChart')
  if (!dom) return

  try { pieChart = echarts.init(dom) } catch (e) { return }
  const option = {
    tooltip: {
      trigger: 'item',
      backgroundColor: 'rgba(255, 255, 255, 0.98)',
      borderColor: 'rgba(0, 0, 0, 0.05)',
      borderWidth: 1,
      textStyle: { color: '#1A1D24', fontSize: 13 },
      borderRadius: 12,
      shadowBlur: 20,
      shadowColor: 'rgba(0, 0, 0, 0.08)',
      formatter: '{b}: {c} ({d}%)'
    },
    legend: {
      bottom: 0,
      icon: 'circle',
      itemWidth: 10,
      itemHeight: 10,
      textStyle: { fontSize: 12, color: '#4A5160' }
    },
    series: [{
      type: 'pie',
      radius: ['50%', '75%'],
      center: ['50%', '45%'],
      avoidLabelOverlap: false,
      itemStyle: { 
        borderColor: '#fff', 
        borderWidth: 3,
        borderRadius: 6
      },
      label: {
        show: true,
        position: 'outside',
        formatter: '{b}\n{d}%',
        fontSize: 11,
        color: '#8A92A6'
      },
      labelLine: {
        show: true,
        lineStyle: { color: '#E8EBF0' },
        smooth: 0.2,
        length: 15,
        length2: 20
      },
      emphasis: {
        scaleSize: 8,
        itemStyle: {
          shadowBlur: 20,
          shadowColor: 'rgba(0, 0, 0, 0.15)'
        }
      },
      data: deliveryTypePie.value.map((item, index) => ({
        ...item,
        itemStyle: { 
          color: new echarts.graphic.LinearGradient(0, 0, 0, 1, [
            { offset: 0, color: FC_PALETTE[index] },
            { offset: 1, color: FC_PALETTE[index] + 'CC' }
          ])
        }
      }))
    }]
  }
  pieChart.setOption(option)
}

// 初始化收入构成图
function initRevenueChart() {
  const dom = document.getElementById('revenueChart')
  if (!dom) return

  try { revenueChart = echarts.init(dom) } catch (e) { return }
  const option = {
    tooltip: {
      trigger: 'axis',
      axisPointer: { 
        type: 'shadow',
        shadowStyle: { color: 'rgba(255, 122, 26, 0.04)' }
      },
      backgroundColor: 'rgba(255, 255, 255, 0.98)',
      borderColor: 'rgba(0, 0, 0, 0.05)',
      borderWidth: 1,
      textStyle: { color: '#1A1D24', fontSize: 13 },
      borderRadius: 12,
      shadowBlur: 20,
      shadowColor: 'rgba(0, 0, 0, 0.08)',
      padding: [12, 16]
    },
    legend: {
      top: 0,
      right: 0,
      icon: 'roundRect',
      itemWidth: 12,
      itemHeight: 12,
      textStyle: { fontSize: 12, color: '#4A5160' }
    },
    grid: {
      left: 10,
      right: 18,
      top: 36,
      bottom: 10,
      containLabel: true
    },
    xAxis: {
      type: 'category',
      data: revenueData.value.days,
      axisLine: { lineStyle: { color: '#E8EBF0' } },
      axisLabel: { color: '#8A92A6', fontSize: 11 },
      axisTick: { show: false }
    },
    yAxis: {
      type: 'value',
      axisLine: { show: false },
      axisLabel: { color: '#8A92A6', fontSize: 11 },
      axisTick: { show: false },
      splitLine: { lineStyle: { color: '#F0F2F6', type: 'dashed' } }
    },
    series: [
      {
        name: '骑手收入',
        type: 'bar',
        stack: 'income',
        data: revenueData.value.riderIncome,
        itemStyle: { 
          color: new echarts.graphic.LinearGradient(0, 0, 0, 1, [
            { offset: 0, color: '#FF9A4D' },
            { offset: 1, color: '#FF7A1A' }
          ]),
          borderRadius: [0, 0, 0, 0]
        },
        barWidth: '50%'
      },
      {
        name: '平台抽成',
        type: 'bar',
        stack: 'income',
        data: revenueData.value.platformIncome,
        itemStyle: {
          color: new echarts.graphic.LinearGradient(0, 0, 0, 1, [
            { offset: 0, color: '#2DD4BF' },
            { offset: 1, color: '#11B5A4' }
          ]),
          borderRadius: [4, 4, 0, 0]
        }
      }
    ]
  }
  revenueChart.setOption(option)
}

// 窗口大小变化时重绘图表
function handleResize() {
  trendChart?.resize()
  pieChart?.resize()
  revenueChart?.resize()
}

// 加载数据
async function loadData() {
  try {
    const [statsRes, trendRes, pieRes, revenueRes, anomalyRes] = await Promise.all([
      getRealtimeStats(),
      getOrderTrend(),
      getDeliveryTypePie(),
      getRevenueData(),
      getAnomalyOrderList()
    ])
    stats.value = statsRes
    orderTrend.value = trendRes
    deliveryTypePie.value = pieRes
    revenueData.value = revenueRes
    anomalyOrders.value = anomalyRes
    nextTick(() => {
      try {
        initTrendChart()
        initPieChart()
        initRevenueChart()
      } catch (e) {
        console.error('Chart init failed:', e)
      }
    })
  } catch (e) {
    // 错误已在拦截器中处理
  }
}

// 数据刷新
function refreshData() {
  loadData()
}

onMounted(() => {
  loadData().catch(() => {})
  window.addEventListener('resize', handleResize)

  // 30秒自动刷新
  refreshTimer = setInterval(refreshData, 30000)
})

onUnmounted(() => {
  window.removeEventListener('resize', handleResize)
  clearInterval(refreshTimer)
  trendChart?.dispose()
  pieChart?.dispose()
  revenueChart?.dispose()
})

// 获取异常级别样式
function getLevelTag(level) {
  const map = {
    1: { type: 'danger', label: '高', icon: '●' },
    2: { type: 'warning', label: '中', icon: '●' },
    3: { type: 'info', label: '低', icon: '●' }
  }
  return map[level] || { type: 'info', label: '未知', icon: '●' }
}

// 格式化数字
function formatNumber(num) {
  if (num == null || isNaN(num)) return '0'
  if (num >= 10000) {
    return (num / 10000).toFixed(1) + 'w'
  }
  return num.toLocaleString()
}
</script>

<template>
  <div class="dashboard-page animate-fade-in">
    <!-- 欢迎区域 -->
    <div class="welcome-section">
      <div class="welcome-content">
        <h2>数据驾驶舱</h2>
        <p>实时监控平台运营数据，掌握业务动态</p>
      </div>
      <div class="welcome-time">
        <el-icon><Timer /></el-icon>
        <span>每 30 秒自动刷新</span>
      </div>
    </div>

    <!-- 统计卡片区 -->
    <div class="stat-grid">
      <div
        v-for="(card, index) in statCards"
        :key="card.key"
        class="stat-card"
        :style="{ animationDelay: `${index * 0.05}s` }"
      >
        <div class="stat-card-header">
          <div class="stat-icon" :style="{ background: card.bgColor, color: card.color }">
            <el-icon :size="20"><component :is="card.icon" /></el-icon>
          </div>
          <div class="stat-delta" :class="card.deltaType">
            <span v-if="card.deltaType === 'up'" class="delta-icon">↑</span>
            <span v-else-if="card.deltaType === 'down'" class="delta-icon">↓</span>
            <span v-else class="delta-icon">●</span>
            {{ card.delta }}
          </div>
        </div>
        <div class="stat-label">{{ card.label }}</div>
        <div class="stat-value num">
          <span v-if="card.prefix" class="stat-prefix">{{ card.prefix }}</span>
          {{ formatNumber(stats[card.key]) }}
        </div>
        <!-- 迷你趋势线 -->
        <div class="stat-sparkline">
          <svg viewBox="0 0 100 30" preserveAspectRatio="none">
            <defs>
              <linearGradient :id="'sparkGrad-' + index" x1="0" y1="0" x2="0" y2="1">
                <stop offset="0%" :stop-color="card.color" stop-opacity="0.3"/>
                <stop offset="100%" :stop-color="card.color" stop-opacity="0"/>
              </linearGradient>
            </defs>
            <path
              :d="`M ${card.sparkline.map((v, i) => `${i * (100 / 6)},${30 - (v / Math.max(...card.sparkline)) * 25}`).join(' L')} L 100,30 L 0,30 Z`"
              :fill="`url(#sparkGrad-${index})`"
            />
            <polyline
              :points="card.sparkline.map((v, i) => `${i * (100 / 6)},${30 - (v / Math.max(...card.sparkline)) * 25}`).join(' ')"
              fill="none"
              :stroke="card.color"
              stroke-width="2"
              stroke-linecap="round"
              stroke-linejoin="round"
            />
          </svg>
        </div>
      </div>
    </div>

    <!-- 图表区 -->
    <div class="chart-row-2">
      <div class="card chart-card">
        <div class="card-header">
          <div class="card-title">
            <h3>订单量趋势</h3>
            <span class="card-sub">近 30 天</span>
          </div>
          <el-radio-group size="small" model-value="month">
            <el-radio-button value="week">本周</el-radio-button>
            <el-radio-button value="month">本月</el-radio-button>
          </el-radio-group>
        </div>
        <div id="trendChart" class="chart-container"></div>
      </div>
      <div class="card chart-card">
        <div class="card-header">
          <div class="card-title">
            <h3>配送类型占比</h3>
            <span class="card-sub">本月</span>
          </div>
        </div>
        <div id="pieChart" class="chart-container"></div>
      </div>
    </div>

    <div class="chart-row-3">
      <div class="card chart-card">
        <div class="card-header">
          <div class="card-title">
            <h3>收入构成</h3>
            <span class="card-sub">平台抽成 vs 骑手收入</span>
          </div>
        </div>
        <div id="revenueChart" class="chart-container"></div>
      </div>
      <div class="card anomaly-card">
        <div class="card-header">
          <div class="card-title">
            <h3>异常订单预警</h3>
            <el-badge :value="anomalyOrders.length" type="danger" class="anomaly-badge">
              <span class="card-sub">待处理</span>
            </el-badge>
          </div>
          <el-button text type="primary" size="small">查看全部</el-button>
        </div>
        <div class="anomaly-list">
          <div
            v-for="item in anomalyOrders"
            :key="item.id"
            class="anomaly-item"
          >
            <div class="anomaly-level">
              <el-tag 
                :type="getLevelTag(item.level).type" 
                size="small" 
                effect="dark"
                class="level-tag"
              >
                <span class="level-dot">{{ getLevelTag(item.level).icon }}</span>
                {{ getLevelTag(item.level).label }}
              </el-tag>
            </div>
            <div class="anomaly-info">
              <div class="anomaly-header">
                <span class="anomaly-no">{{ item.orderId }}</span>
                <span class="anomaly-type">{{ item.typeName }}</span>
              </div>
              <div class="anomaly-desc">{{ item.desc }}</div>
            </div>
            <el-button text type="primary" size="small" class="anomaly-action">
              处理
            </el-button>
          </div>
        </div>
      </div>
    </div>
  </div>
</template>

<style scoped>
.dashboard-page {
  display: flex;
  flex-direction: column;
  gap: 20px;
}

/* 欢迎区域 */
.welcome-section {
  display: flex;
  align-items: center;
  justify-content: space-between;
  padding: 20px 24px;
  background: linear-gradient(135deg, rgba(255, 122, 26, 0.08) 0%, rgba(17, 181, 164, 0.05) 100%);
  border-radius: var(--radius-xl);
  border: 1px solid rgba(255, 122, 26, 0.1);
}

.welcome-content h2 {
  font-size: 20px;
  font-weight: 700;
  color: var(--fc-text-1);
  margin-bottom: 4px;
}

.welcome-content p {
  font-size: 14px;
  color: var(--fc-text-3);
}

.welcome-time {
  display: flex;
  align-items: center;
  gap: 8px;
  font-size: 13px;
  color: var(--fc-text-3);
  background: var(--fc-card);
  padding: 8px 16px;
  border-radius: var(--radius-pill);
  box-shadow: var(--shadow-xs);
}

/* 统计卡片网格 */
.stat-grid {
  display: grid;
  grid-template-columns: repeat(6, 1fr);
  gap: 16px;
}

.stat-card {
  background: var(--fc-card);
  border: 1px solid var(--fc-border-light);
  border-radius: var(--radius-lg);
  padding: 20px;
  position: relative;
  overflow: hidden;
  box-shadow: var(--shadow-card);
  transition: all var(--transition-normal);
  animation: fadeInUp 0.4s ease backwards;
}

.stat-card:hover {
  transform: translateY(-4px);
  box-shadow: var(--shadow-card-hover);
  border-color: var(--fc-border);
}

.stat-card-header {
  display: flex;
  align-items: flex-start;
  justify-content: space-between;
  margin-bottom: 16px;
}

.stat-icon {
  width: 44px;
  height: 44px;
  border-radius: var(--radius-md);
  display: grid;
  place-items: center;
  transition: transform var(--transition-fast);
}

.stat-card:hover .stat-icon {
  transform: scale(1.05);
}

.stat-delta {
  font-size: 12px;
  font-weight: 600;
  display: flex;
  align-items: center;
  gap: 4px;
  padding: 4px 10px;
  border-radius: var(--radius-pill);
}

.stat-delta.up {
  color: var(--fc-success);
  background: var(--fc-success-light);
}

.stat-delta.down {
  color: var(--fc-danger);
  background: var(--fc-danger-light);
}

.stat-delta.warning {
  color: var(--fc-warning);
  background: var(--fc-warning-light);
}

.stat-delta.info {
  color: var(--fc-info);
  background: var(--fc-info-light);
}

.delta-icon {
  font-size: 10px;
}

.stat-label {
  font-size: 13px;
  color: var(--fc-text-3);
  margin-bottom: 8px;
}

.stat-value {
  font-size: 32px;
  font-weight: 800;
  letter-spacing: -0.5px;
  line-height: 1;
  color: var(--fc-text-1);
}

.stat-prefix {
  font-size: 18px;
  font-weight: 600;
  color: var(--fc-text-3);
}

/* 迷你趋势线 */
.stat-sparkline {
  position: absolute;
  bottom: 0;
  left: 0;
  right: 0;
  height: 40px;
  opacity: 0.6;
  transition: opacity var(--transition-fast);
}

.stat-card:hover .stat-sparkline {
  opacity: 1;
}

.stat-sparkline svg {
  width: 100%;
  height: 100%;
}

/* 卡片通用 */
.card {
  background: var(--fc-card);
  border: 1px solid var(--fc-border-light);
  border-radius: var(--radius-lg);
  box-shadow: var(--shadow-card);
  overflow: hidden;
  transition: all var(--transition-normal);
}

.card:hover {
  box-shadow: var(--shadow-card-hover);
}

.card-header {
  display: flex;
  align-items: center;
  justify-content: space-between;
  padding: 18px 24px;
  border-bottom: 1px solid var(--fc-border-light);
}

.card-title {
  display: flex;
  align-items: center;
  gap: 12px;
}

.card-title h3 {
  font-size: 15px;
  font-weight: 600;
  color: var(--fc-text-1);
}

.card-sub {
  font-size: 12px;
  color: var(--fc-text-3);
  background: var(--fc-fill);
  padding: 4px 10px;
  border-radius: var(--radius-pill);
}

/* 图表容器 */
.chart-container {
  width: 100%;
  height: 300px;
  padding: 16px;
}

/* 图表布局 */
.chart-row-2 {
  display: grid;
  grid-template-columns: 1fr 1fr;
  gap: 20px;
}

.chart-row-3 {
  display: grid;
  grid-template-columns: 1.6fr 1fr;
  gap: 20px;
}

/* 异常订单卡片 */
.anomaly-card {
  display: flex;
  flex-direction: column;
}

.anomaly-badge {
  margin-left: 8px;
}

.anomaly-list {
  flex: 1;
  overflow-y: auto;
  padding: 8px 0;
}

.anomaly-item {
  display: flex;
  align-items: center;
  gap: 16px;
  padding: 14px 24px;
  border-bottom: 1px solid var(--fc-border-light);
  transition: background var(--transition-fast);
}

.anomaly-item:last-child {
  border-bottom: none;
}

.anomaly-item:hover {
  background: var(--fc-fill-light);
}

.level-tag {
  min-width: 48px;
  justify-content: center;
  font-size: 12px;
}

.level-dot {
  font-size: 8px;
  margin-right: 4px;
}

.anomaly-info {
  flex: 1;
  min-width: 0;
}

.anomaly-header {
  display: flex;
  align-items: center;
  gap: 10px;
  margin-bottom: 4px;
}

.anomaly-no {
  font-size: 13px;
  font-weight: 600;
  color: var(--fc-text-1);
  font-family: var(--font-mono);
}

.anomaly-type {
  font-size: 12px;
  color: var(--fc-text-3);
}

.anomaly-desc {
  font-size: 12px;
  color: var(--fc-text-3);
  white-space: nowrap;
  overflow: hidden;
  text-overflow: ellipsis;
}

.anomaly-action {
  opacity: 0;
  transition: opacity var(--transition-fast);
}

.anomaly-item:hover .anomaly-action {
  opacity: 1;
}

/* 响应式 */
@media (max-width: 1600px) {
  .stat-grid {
    grid-template-columns: repeat(3, 1fr);
  }
}

@media (max-width: 1400px) {
  .stat-grid {
    grid-template-columns: repeat(3, 1fr);
  }
}

@media (max-width: 1200px) {
  .chart-row-2,
  .chart-row-3 {
    grid-template-columns: 1fr;
  }
}

@media (max-width: 768px) {
  .stat-grid {
    grid-template-columns: repeat(2, 1fr);
  }
  
  .welcome-section {
    flex-direction: column;
    gap: 12px;
    align-items: flex-start;
  }
}

/* 动画 */
@keyframes fadeInUp {
  from { 
    opacity: 0; 
    transform: translateY(20px); 
  }
  to { 
    opacity: 1; 
    transform: translateY(0); 
  }
}
</style>
