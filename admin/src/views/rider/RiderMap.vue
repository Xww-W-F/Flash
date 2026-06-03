<script setup>
import { ref, onMounted, onUnmounted } from 'vue'
import { getRiderLocations } from '@/api/service'

const riders = ref([])
const activeFilter = ref('all')
let refreshTimer = null

const onlineCount = ref(0)
const deliveringCount = ref(0)

// 筛选骑手
const filteredRiders = ref([])

function updateFilter() {
  if (activeFilter.value === 'all') {
    filteredRiders.value = riders.value.filter(r => r.status !== 0)
  } else if (activeFilter.value === 'delivering') {
    filteredRiders.value = riders.value.filter(r => r.status === 2)
  } else {
    filteredRiders.value = riders.value.filter(r => r.status === 1)
  }
}

function setFilter(filter) {
  activeFilter.value = filter
  updateFilter()
}

// 加载位置数据
async function fetchLocations() {
  try {
    const res = await getRiderLocations()
    riders.value = res
    onlineCount.value = res.filter(r => r.status !== 0).length
    deliveringCount.value = res.filter(r => r.status === 2).length
    updateFilter()
  } catch (e) {
    // 错误已在拦截器中处理
  }
}

onMounted(() => {
  fetchLocations()
  // 10秒刷新位置
  refreshTimer = setInterval(fetchLocations, 10000)
})

function getStatusColor(status) {
  const map = { 0: '#94A3B8', 1: '#11B5A4', 2: '#FF7A1A' }
  return map[status] || '#94A3B8'
}

function getStatusLabel(status) {
  const map = { 0: '离线', 1: '空闲', 2: '配送中' }
  return map[status] || '未知'
}

function getStatusTagType(status) {
  const map = { 0: 'info', 1: 'success', 2: 'warning' }
  return map[status] || 'info'
}

onUnmounted(() => {
  clearInterval(refreshTimer)
})
</script>

<template>
  <div class="rider-map-page animate-fade-in">
    <el-card shadow="never">
      <template #header>
        <div class="map-header">
          <div class="map-title">
            <h3>骑手实时监控</h3>
            <div class="map-stats">
              <el-tag type="success">在线 {{ onlineCount }}</el-tag>
              <el-tag type="warning">配送中 {{ deliveringCount }}</el-tag>
            </div>
          </div>
          <div class="map-filters">
            <el-radio-group v-model="activeFilter" @change="setFilter" size="small">
              <el-radio-button value="all">全部</el-radio-button>
              <el-radio-button value="delivering">配送中</el-radio-button>
              <el-radio-button value="idle">空闲</el-radio-button>
            </el-radio-group>
            <el-button size="small" @click="fetchLocations">
              <el-icon><Refresh /></el-icon>
              刷新
            </el-button>
          </div>
        </div>
      </template>

      <div class="map-content">
        <!-- 地图区域 -->
        <div class="map-area">
          <div class="map-placeholder">
            <div class="map-bg">
              <!-- 校园标注 -->
              <div class="campus-label">桂林电子科技大学 · 主校区</div>

              <!-- 骑手标记点 -->
              <div
                v-for="rider in filteredRiders"
                :key="rider.id"
                class="rider-marker"
                :class="{ delivering: rider.status === 2 }"
                :style="{
                  left: rider.x + '%',
                  top: rider.y + '%',
                  '--marker-color': getStatusColor(rider.status)
                }"
              >
                <div class="marker-dot">
                  <el-icon :size="14"><Bicycle /></el-icon>
                </div>
                <div class="marker-pulse" v-if="rider.status === 2"></div>
                <div class="marker-tooltip">
                  <div class="tooltip-name">{{ rider.name }}</div>
                  <div class="tooltip-status">{{ getStatusLabel(rider.status) }}</div>
                  <div v-if="rider.status === 2" class="tooltip-orders">{{ rider.orders }} 单进行中</div>
                </div>
              </div>
            </div>

            <!-- 图例 -->
            <div class="map-legend">
              <div class="legend-item">
                <span class="legend-dot" style="background: #11B5A4"></span>
                <span>空闲</span>
              </div>
              <div class="legend-item">
                <span class="legend-dot" style="background: #FF7A1A"></span>
                <span>配送中</span>
              </div>
              <div class="legend-item">
                <span class="legend-dot" style="background: #94A3B8"></span>
                <span>离线</span>
              </div>
            </div>
          </div>
        </div>

        <!-- 骑手列表 -->
        <div class="rider-sidebar">
          <div class="sidebar-header">骑手列表</div>
          <div class="rider-list">
            <div
              v-for="rider in filteredRiders"
              :key="rider.id"
              class="rider-item"
            >
              <el-avatar :size="32" class="rider-avatar">{{ rider.name[0] }}</el-avatar>
              <div class="rider-info">
                <div class="rider-name">{{ rider.name }}</div>
                <div class="rider-status">
                  <el-tag :type="getStatusTagType(rider.status)" size="small">
                    {{ getStatusLabel(rider.status) }}
                  </el-tag>
                  <span v-if="rider.status === 2" class="order-count">{{ rider.orders }} 单</span>
                </div>
              </div>
            </div>
          </div>
        </div>
      </div>
    </el-card>
  </div>
</template>

<style scoped>
.map-header {
  display: flex;
  align-items: center;
  justify-content: space-between;
  flex-wrap: wrap;
  gap: 12px;
}

.map-title {
  display: flex;
  align-items: center;
  gap: 16px;
}

.map-title h3 {
  font-size: 16px;
  font-weight: 600;
}

.map-stats {
  display: flex;
  gap: 8px;
}

.map-filters {
  display: flex;
  gap: 10px;
  align-items: center;
}

.map-content {
  display: grid;
  grid-template-columns: 1fr 280px;
  height: 560px;
}

.map-area {
  position: relative;
  border-right: 1px solid var(--fc-border);
}

.map-placeholder {
  width: 100%;
  height: 100%;
  position: relative;
}

.map-bg {
  width: 100%;
  height: 100%;
  background:
    radial-gradient(circle at 30% 40%, rgba(17, 181, 164, 0.08), transparent 40%),
    radial-gradient(circle at 70% 60%, rgba(255, 122, 26, 0.08), transparent 40%),
    linear-gradient(#eef2f7, #e8edf4);
  position: relative;
  overflow: hidden;
}

.campus-label {
  position: absolute;
  left: 50%;
  top: 16px;
  transform: translateX(-50%);
  background: rgba(255, 255, 255, 0.9);
  padding: 6px 16px;
  border-radius: 20px;
  font-size: 13px;
  font-weight: 600;
  color: var(--fc-text-2);
  box-shadow: var(--shadow-card);
  z-index: 10;
}

/* 骑手标记 */
.rider-marker {
  position: absolute;
  transform: translate(-50%, -50%);
  cursor: pointer;
  z-index: 5;
}

.marker-dot {
  width: 32px;
  height: 32px;
  border-radius: 50%;
  background: var(--marker-color);
  display: grid;
  place-items: center;
  color: #fff;
  box-shadow: 0 4px 12px color-mix(in srgb, var(--marker-color) 40%, transparent);
  transition: transform 0.4s ease;
}

.rider-marker:hover .marker-dot {
  transform: scale(1.2);
}

.marker-pulse {
  position: absolute;
  inset: -6px;
  border-radius: 50%;
  border: 2px solid var(--marker-color);
  opacity: 0.5;
  animation: ping 2s infinite;
}

@keyframes ping {
  0% { transform: scale(1); opacity: 0.6; }
  100% { transform: scale(2.2); opacity: 0; }
}

.marker-tooltip {
  position: absolute;
  bottom: calc(100% + 8px);
  left: 50%;
  transform: translateX(-50%);
  background: rgba(26, 29, 36, 0.9);
  color: #fff;
  padding: 8px 12px;
  border-radius: 8px;
  font-size: 12px;
  white-space: nowrap;
  opacity: 0;
  pointer-events: none;
  transition: opacity 0.2s;
}

.rider-marker:hover .marker-tooltip {
  opacity: 1;
}

.tooltip-name {
  font-weight: 600;
  margin-bottom: 2px;
}

.tooltip-status {
  color: rgba(255, 255, 255, 0.7);
}

.tooltip-orders {
  color: var(--fc-brand-400);
  margin-top: 2px;
}

.map-legend {
  position: absolute;
  bottom: 16px;
  left: 16px;
  display: flex;
  gap: 16px;
  background: rgba(255, 255, 255, 0.9);
  padding: 8px 14px;
  border-radius: 8px;
  font-size: 12px;
  color: var(--fc-text-2);
  box-shadow: var(--shadow-card);
}

.legend-item {
  display: flex;
  align-items: center;
  gap: 6px;
}

.legend-dot {
  width: 10px;
  height: 10px;
  border-radius: 50%;
}

/* 骑手侧边栏 */
.rider-sidebar {
  display: flex;
  flex-direction: column;
  overflow: hidden;
}

.sidebar-header {
  padding: 14px 16px;
  font-weight: 600;
  font-size: 14px;
  border-bottom: 1px solid var(--fc-border);
  background: var(--fc-fill);
}

.rider-list {
  flex: 1;
  overflow-y: auto;
}

.rider-item {
  display: flex;
  align-items: center;
  gap: 10px;
  padding: 12px 16px;
  border-bottom: 1px solid var(--fc-border);
  cursor: pointer;
  transition: background var(--transition-fast);
}

.rider-item:hover {
  background: var(--fc-brand-50);
}

.rider-avatar {
  background: linear-gradient(135deg, var(--fc-brand-400), var(--fc-brand-600));
  color: #fff;
  font-weight: 700;
  font-size: 13px;
  flex-shrink: 0;
}

.rider-info {
  flex: 1;
  min-width: 0;
}

.rider-name {
  font-size: 13px;
  font-weight: 600;
  color: var(--fc-text-1);
  margin-bottom: 4px;
}

.rider-status {
  display: flex;
  align-items: center;
  gap: 6px;
}

.order-count {
  font-size: 11px;
  color: var(--fc-text-3);
}
</style>
