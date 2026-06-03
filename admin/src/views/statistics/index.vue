<script setup>
import { ref, onMounted, onUnmounted, nextTick } from 'vue'
import * as echarts from 'echarts'
import { FC_PALETTE } from '@/constants/enums'
import { getOrderStatistics, getUserStatistics, getIncomeStatistics } from '@/api/service'

const activeTab = ref('order')
let chartInstance = null

// 统计数据
const stats = ref({
  order: { total: 0, today: 0, week: 0, trend: [] },
  user: { total: 0, newToday: 0, newWeek: 0, trend: [] },
  income: { total: 0, platform: 0, rider: 0, trend: [] }
})

const currentStats = ref(stats.value.order)

// Tab配置
const tabs = [
  { key: 'order', label: '订单统计', icon: 'Box' },
  { key: 'user', label: '用户统计', icon: 'User' },
  { key: 'income', label: '收入统计', icon: 'Money' }
]

function switchTab(tab) {
  activeTab.value = tab
  currentStats.value = stats.value[tab]
  nextTick(() => {
    initChart()
  })
}

// 加载数据
async function loadStats(tab) {
  try {
    if (tab === 'order') {
      const res = await getOrderStatistics()
      stats.value.order = res
    } else if (tab === 'user') {
      const res = await getUserStatistics()
      stats.value.user = res
    } else if (tab === 'income') {
      const res = await getIncomeStatistics()
      stats.value.income = res
    }
    currentStats.value = stats.value[tab]
    nextTick(() => {
      initChart()
    })
  } catch (e) {
    // 错误已在拦截器中处理
  }
}

function initChart() {
  const dom = document.getElementById('statsChart')
  if (!dom) return

  if (chartInstance) {
    chartInstance.dispose()
  }

  chartInstance = echarts.init(dom)

  const days = Array.from({ length: 30 }, (_, i) => `${i + 1}日`)
  const data = currentStats.value.trend

  const option = {
    tooltip: {
      trigger: 'axis',
      backgroundColor: 'rgba(255, 255, 255, 0.95)',
      borderColor: '#E8EBF0',
      borderWidth: 1,
      textStyle: { color: '#1A1D24', fontSize: 12 },
      borderRadius: 10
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
      data: days,
      axisLine: { lineStyle: { color: '#E8EBF0' } },
      axisLabel: { color: '#8A92A6', fontSize: 10, interval: 2 },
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
      data: data,
      smooth: true,
      symbol: 'circle',
      symbolSize: 6,
      showSymbol: false,
      lineStyle: { width: 3, color: FC_PALETTE[0] },
      itemStyle: { color: FC_PALETTE[0] },
      areaStyle: {
        color: new echarts.graphic.LinearGradient(0, 0, 0, 1, [
          { offset: 0, color: 'rgba(255, 122, 26, 0.28)' },
          { offset: 1, color: 'rgba(255, 122, 26, 0)' }
        ])
      }
    }]
  }

  chartInstance.setOption(option)
}

function handleResize() {
  chartInstance?.resize()
}

onMounted(() => {
  loadStats('order').catch(() => {})
  window.addEventListener('resize', handleResize)
})

onUnmounted(() => {
  window.removeEventListener('resize', handleResize)
  chartInstance?.dispose()
})
</script>

<template>
  <div class="statistics-page animate-fade-in">
    <!-- Tab切换 -->
    <div class="stats-tabs">
      <div
        v-for="tab in tabs"
        :key="tab.key"
        class="stats-tab"
        :class="{ active: activeTab === tab.key }"
        @click="switchTab(tab.key); loadStats(tab.key).catch(() => {})"
      >
        <el-icon><component :is="tab.icon" /></el-icon>
        <span>{{ tab.label }}</span>
      </div>
    </div>

    <!-- 指标卡 -->
    <div class="stat-cards">
      <div class="stat-card" v-if="activeTab === 'order'">
        <div class="stat-label">总订单</div>
        <div class="stat-value num">{{ currentStats.total }}</div>
      </div>
      <div class="stat-card" v-if="activeTab === 'order'">
        <div class="stat-label">今日订单</div>
        <div class="stat-value num text-brand">{{ currentStats.today }}</div>
      </div>
      <div class="stat-card" v-if="activeTab === 'order'">
        <div class="stat-label">本周订单</div>
        <div class="stat-value num">{{ currentStats.week }}</div>
      </div>

      <div class="stat-card" v-if="activeTab === 'user'">
        <div class="stat-label">总用户</div>
        <div class="stat-value num">{{ currentStats.total }}</div>
      </div>
      <div class="stat-card" v-if="activeTab === 'user'">
        <div class="stat-label">今日新增</div>
        <div class="stat-value num text-brand">{{ currentStats.newToday }}</div>
      </div>
      <div class="stat-card" v-if="activeTab === 'user'">
        <div class="stat-label">本周新增</div>
        <div class="stat-value num">{{ currentStats.newWeek }}</div>
      </div>

      <div class="stat-card" v-if="activeTab === 'income'">
        <div class="stat-label">总营收</div>
        <div class="stat-value num">¥{{ currentStats.total }}</div>
      </div>
      <div class="stat-card" v-if="activeTab === 'income'">
        <div class="stat-label">平台抽成</div>
        <div class="stat-value num text-teal">¥{{ currentStats.platform }}</div>
      </div>
      <div class="stat-card" v-if="activeTab === 'income'">
        <div class="stat-label">骑手收入</div>
        <div class="stat-value num text-brand">¥{{ currentStats.rider }}</div>
      </div>
    </div>

    <!-- 图表 -->
    <el-card shadow="never">
      <template #header>
        <div class="chart-header">
          <span>{{ tabs.find(t => t.key === activeTab)?.label }}趋势</span>
          <div class="date-range">
            <el-date-picker
              type="daterange"
              range-separator="至"
              start-placeholder="开始日期"
              end-placeholder="结束日期"
              size="small"
            />
          </div>
        </div>
      </template>
      <div id="statsChart" style="height: 350px"></div>
    </el-card>

    <!-- 数据明细 -->
    <el-card shadow="never" style="margin-top: 18px">
      <template #header>
        <div class="chart-header">
          <span>数据明细</span>
          <el-button size="small">
            <el-icon><Download /></el-icon>
            导出
          </el-button>
        </div>
      </template>

      <el-table stripe>
        <el-table-column prop="date" label="日期" width="120" />
        <el-table-column prop="value" label="数值" width="100" />
        <el-table-column prop="growth" label="环比增长" width="100" />
        <el-table-column prop="remark" label="备注" />
      </el-table>
    </el-card>
  </div>
</template>

<style scoped>
.stats-tabs {
  display: flex;
  gap: 8px;
  margin-bottom: 20px;
}

.stats-tab {
  display: flex;
  align-items: center;
  gap: 8px;
  padding: 10px 20px;
  border-radius: var(--radius-md);
  background: var(--fc-card);
  border: 1px solid var(--fc-border);
  cursor: pointer;
  font-size: 14px;
  font-weight: 600;
  color: var(--fc-text-2);
  transition: all var(--transition-fast);
}

.stats-tab:hover {
  border-color: var(--fc-brand-400);
  color: var(--fc-brand-600);
}

.stats-tab.active {
  background: linear-gradient(135deg, var(--fc-brand-500), var(--fc-brand-600));
  border-color: transparent;
  color: #fff;
  box-shadow: 0 4px 12px rgba(255, 122, 26, 0.3);
}

.stat-cards {
  display: grid;
  grid-template-columns: repeat(3, 1fr);
  gap: 16px;
  margin-bottom: 20px;
}

.stat-card {
  background: var(--fc-card);
  border: 1px solid var(--fc-border);
  border-radius: var(--radius-lg);
  padding: 20px;
  box-shadow: var(--shadow-card);
}

.stat-label {
  font-size: 13px;
  color: var(--fc-text-3);
  margin-bottom: 8px;
}

.stat-value {
  font-size: 28px;
  font-weight: 700;
  color: var(--fc-text-1);
}

.chart-header {
  display: flex;
  align-items: center;
  justify-content: space-between;
}

.date-range {
  display: flex;
  gap: 10px;
  align-items: center;
}
</style>
