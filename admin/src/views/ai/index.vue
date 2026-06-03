<script setup>
import { ref, onMounted, onUnmounted, nextTick } from 'vue'
import * as echarts from 'echarts'
import { FC_PALETTE } from '@/constants/enums'
import { getDispatchLogs, getReviewAnalysis } from '@/api/service'

const activeTab = ref('dispatch')

// 派单决策数据
const dispatchLogs = ref([])
const currentDispatch = ref(0)

// 口碑数据
const reputationData = ref([])
const wordCloudData = ref([])

// 图表实例
let radarChart = null
let sentimentChart = null
let etaChart = null

const tabs = [
  { key: 'dispatch', label: '派单决策' },
  { key: 'review', label: '评价分析' },
  { key: 'eta', label: 'ETA 误差' }
]

function switchTab(tab) {
  activeTab.value = tab
  nextTick(() => {
    if (tab === 'dispatch') initRadarChart()
    if (tab === 'review') initSentimentChart()
    if (tab === 'eta') initEtaChart()
  })
}

// 雷达图
function initRadarChart() {
  const dom = document.getElementById('radarChart')
  if (!dom) return

  if (radarChart) radarChart.dispose()
  radarChart = echarts.init(dom)

  const data = dispatchLogs.value[currentDispatch.value]

  radarChart.setOption({
    tooltip: {},
    radar: {
      indicator: [
        { name: '距离', max: 100 },
        { name: '负载', max: 100 },
        { name: '准点率', max: 100 },
        { name: '评分', max: 100 },
        { name: '顺路度', max: 100 }
      ],
      radius: '65%',
      axisName: { color: '#4A5160', fontSize: 12 },
      splitLine: { lineStyle: { color: '#E8EBF0' } },
      splitArea: { areaStyle: { color: ['#fff', '#FAFBFC'] } }
    },
    series: [{
      type: 'radar',
      data: [{
        value: data.scores,
        name: '因子得分',
        areaStyle: { color: 'rgba(255, 122, 26, 0.2)' },
        lineStyle: { color: '#FF7A1A', width: 2 },
        itemStyle: { color: '#FF7A1A' }
      }]
    }]
  })
}

// 情感分析饼图
function initSentimentChart() {
  const dom = document.getElementById('sentimentChart')
  if (!dom) return

  if (sentimentChart) sentimentChart.dispose()
  sentimentChart = echarts.init(dom)

  sentimentChart.setOption({
    tooltip: { trigger: 'item', formatter: '{b}: {c} ({d}%)' },
    legend: { bottom: 0, icon: 'circle', textStyle: { fontSize: 11 } },
    series: [{
      type: 'pie',
      radius: ['45%', '70%'],
      center: ['50%', '45%'],
      itemStyle: { borderColor: '#fff', borderWidth: 3 },
      label: { show: false },
      data: [
        { value: 812, name: '正面', itemStyle: { color: '#16A34A' } },
        { value: 96, name: '中性', itemStyle: { color: '#F59E0B' } },
        { value: 42, name: '负面', itemStyle: { color: '#EF4444' } }
      ]
    }]
  })
}

// ETA误差图
function initEtaChart() {
  const dom = document.getElementById('etaChart')
  if (!dom) return

  if (etaChart) etaChart.dispose()
  etaChart = echarts.init(dom)

  const hours = Array.from({ length: 24 }, (_, i) => `${i}:00`)
  const predicted = hours.map(() => 18 + Math.random() * 12)
  const actual = hours.map((_, i) => predicted[i] + (Math.random() - 0.5) * 8)

  etaChart.setOption({
    tooltip: { trigger: 'axis' },
    legend: {
      top: 0,
      right: 0,
      icon: 'roundRect',
      textStyle: { fontSize: 11 }
    },
    grid: { left: 10, right: 20, top: 30, bottom: 10, containLabel: true },
    xAxis: {
      type: 'category',
      data: hours,
      axisLine: { lineStyle: { color: '#E8EBF0' } },
      axisLabel: { color: '#8A92A6', fontSize: 10, interval: 2 },
      axisTick: { show: false }
    },
    yAxis: {
      type: 'value',
      name: '分钟',
      axisLine: { show: false },
      axisLabel: { color: '#8A92A6', fontSize: 11 },
      axisTick: { show: false },
      splitLine: { lineStyle: { color: '#F0F2F6', type: 'dashed' } }
    },
    series: [
      {
        name: '预测 ETA',
        type: 'line',
        smooth: true,
        showSymbol: false,
        data: predicted,
        lineStyle: { color: '#3B82F6', width: 2.5 }
      },
      {
        name: '实际耗时',
        type: 'line',
        smooth: true,
        showSymbol: false,
        data: actual,
        lineStyle: { color: '#FF7A1A', width: 2.5, type: 'dashed' }
      }
    ]
  })
}

function selectDispatch(index) {
  currentDispatch.value = index
  initRadarChart()
}

// 加载数据
async function loadData() {
  try {
    const [logsRes, reviewRes] = await Promise.all([
      getDispatchLogs(),
      getReviewAnalysis()
    ])
    dispatchLogs.value = logsRes || []
    if (reviewRes) {
      reputationData.value = reviewRes.reputation || []
      wordCloudData.value = reviewRes.wordCloud || []
    }
    nextTick(() => {
      initRadarChart()
    })
  } catch (e) {
    // 错误已在拦截器中处理
  }
}

function handleResize() {
  radarChart?.resize()
  sentimentChart?.resize()
  etaChart?.resize()
}

onMounted(() => {
  nextTick(() => {
    initRadarChart()
  })
  window.addEventListener('resize', handleResize)
  loadData().catch(() => {})
})

onUnmounted(() => {
  window.removeEventListener('resize', handleResize)
  radarChart?.dispose()
  sentimentChart?.dispose()
  etaChart?.dispose()
})
</script>

<template>
  <div class="ai-dashboard animate-fade-in">
    <!-- Tab切换 -->
    <div class="ai-tabs">
      <div
        v-for="tab in tabs"
        :key="tab.key"
        class="ai-tab"
        :class="{ active: activeTab === tab.key }"
        @click="switchTab(tab.key)"
      >
        {{ tab.label }}
      </div>
    </div>

    <!-- 派单决策 -->
    <div v-show="activeTab === 'dispatch'" class="tab-content">
      <div class="grid-2-1">
        <el-card shadow="never">
          <template #header>
            <div class="card-header">
              <span>派单决策日志</span>
              <span class="sub-text">点击行查看因子得分</span>
            </div>
          </template>
          <el-table :data="dispatchLogs" highlight-current-row @row-click="(_, __, ___) => selectDispatch(dispatchLogs.indexOf(_))">
            <el-table-column prop="orderId" label="订单号" width="150">
              <template #default="{ row }">
                <span class="num" style="font-weight: 600">{{ row.orderId }}</span>
              </template>
            </el-table-column>
            <el-table-column prop="rider" label="派给骑手" width="100" />
            <el-table-column label="综合分" width="100">
              <template #default="{ row }">
                <b style="color: var(--fc-brand-600)" class="num">{{ row.score }}</b>
              </template>
            </el-table-column>
            <el-table-column prop="candidates" label="候选数" width="80" />
            <el-table-column label="结果" width="100">
              <template #default>
                <el-tag type="success" size="small">已派单</el-tag>
              </template>
            </el-table-column>
          </el-table>
        </el-card>

        <el-card shadow="never">
          <template #header>
            <div class="card-header">
              <span>决策因子雷达</span>
              <span class="sub-text">{{ dispatchLogs[currentDispatch]?.orderId }} → {{ dispatchLogs[currentDispatch]?.rider }}</span>
            </div>
          </template>
          <div id="radarChart" style="height: 300px"></div>
        </el-card>
      </div>
    </div>

    <!-- 评价分析 -->
    <div v-show="activeTab === 'review'" class="tab-content">
      <div class="grid-2">
        <el-card shadow="never">
          <template #header>
            <span>评价情感占比 · 大模型情感分析</span>
          </template>
          <div id="sentimentChart" style="height: 280px"></div>
        </el-card>

        <el-card shadow="never">
          <template #header>
            <span>高频标签词云</span>
          </template>
          <div class="wordcloud">
            <span
              v-for="(word, index) in wordCloudData"
              :key="index"
              class="wc-tag"
              :class="{ negative: word.negative }"
              :style="{ fontSize: `${11 + word.weight * 0.4}px` }"
            >
              {{ word.text }}
            </span>
          </div>
        </el-card>
      </div>

      <el-card shadow="never" style="margin-top: 16px">
        <template #header>
          <span>骑手口碑画像 Top 5</span>
        </template>
        <el-table :data="reputationData" stripe>
          <el-table-column label="骑手" width="120">
            <template #default="{ row }">
              <div class="rider-cell">
                <el-avatar :size="28" class="rider-ava">{{ row.name[0] }}</el-avatar>
                <span>{{ row.name }}</span>
              </div>
            </template>
          </el-table-column>
          <el-table-column label="评分" width="80">
            <template #default="{ row }">
              <span style="color: var(--fc-warning)">⭐ {{ row.rating }}</span>
            </template>
          </el-table-column>
          <el-table-column prop="goodRate" label="好评率" width="80" />
          <el-table-column label="口碑标签">
            <template #default="{ row }">
              <el-tag
                v-for="tag in row.tags"
                :key="tag"
                size="small"
                class="tag-item"
              >
                {{ tag }}
              </el-tag>
            </template>
          </el-table-column>
        </el-table>
      </el-card>
    </div>

    <!-- ETA误差 -->
    <div v-show="activeTab === 'eta'" class="tab-content">
      <el-card shadow="never">
        <template #header>
          <div class="card-header">
            <span>ETA 预测 vs 实际</span>
            <span class="sub-text">平均误差 MAE 3.2 min ↓</span>
          </div>
        </template>
        <div id="etaChart" style="height: 350px"></div>
      </el-card>
    </div>
  </div>
</template>

<style scoped>
.ai-tabs {
  display: flex;
  gap: 8px;
  margin-bottom: 20px;
}

.ai-tab {
  padding: 10px 24px;
  border-radius: var(--radius-md);
  background: var(--fc-card);
  border: 1px solid var(--fc-border);
  cursor: pointer;
  font-size: 14px;
  font-weight: 600;
  color: var(--fc-text-2);
  transition: all var(--transition-fast);
}

.ai-tab:hover {
  border-color: var(--fc-brand-400);
  color: var(--fc-brand-600);
}

.ai-tab.active {
  background: linear-gradient(135deg, var(--fc-brand-500), var(--fc-brand-600));
  border-color: transparent;
  color: #fff;
  box-shadow: 0 4px 12px rgba(255, 122, 26, 0.3);
}

.grid-2 {
  display: grid;
  grid-template-columns: 1fr 1fr;
  gap: 16px;
}

.grid-2-1 {
  display: grid;
  grid-template-columns: 1.4fr 1fr;
  gap: 16px;
}

.card-header {
  display: flex;
  align-items: center;
  justify-content: space-between;
}

.sub-text {
  font-size: 12px;
  color: var(--fc-text-3);
}

.wordcloud {
  display: flex;
  flex-wrap: wrap;
  gap: 10px;
  padding: 20px;
  align-content: flex-start;
  min-height: 240px;
}

.wc-tag {
  padding: 5px 14px;
  border-radius: 20px;
  font-weight: 600;
  background: var(--fc-brand-50);
  color: var(--fc-brand-700);
  transition: transform var(--transition-fast);
}

.wc-tag:hover {
  transform: scale(1.05);
}

.wc-tag.negative {
  background: var(--fc-danger-light);
  color: var(--fc-danger);
}

.rider-cell {
  display: flex;
  align-items: center;
  gap: 8px;
}

.rider-ava {
  background: linear-gradient(135deg, var(--fc-brand-400), var(--fc-brand-600));
  color: #fff;
  font-weight: 700;
  font-size: 12px;
  flex-shrink: 0;
}

.tag-item {
  margin: 2px 4px;
}
</style>
