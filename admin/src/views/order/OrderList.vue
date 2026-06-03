<script setup>
import { ref, reactive, computed, onMounted } from 'vue'
import { useRouter } from 'vue-router'
import { ElMessage } from 'element-plus'
import { DELIVERY_TYPE_OPTIONS, getOrderStatusStyle } from '@/constants/enums'
import { getOrderList } from '@/api/service'

const router = useRouter()

const tableData = ref([])
const loading = ref(false)
const activeTab = ref('all')

const tabs = [
  { key: 'all', label: '全部', count: 128, icon: 'List' },
  { key: 'pending', label: '待接单', count: 12, icon: 'Clock', color: '#3B82F6' },
  { key: 'delivering', label: '配送中', count: 8, icon: 'Position', color: '#FF7A1A' },
  { key: 'completed', label: '已完成', count: 101, icon: 'CircleCheck', color: '#16A34A' },
  { key: 'cancelled', label: '已取消', count: 7, icon: 'CircleClose', color: '#8A92A6' }
]

const filters = reactive({
  orderId: '',
  type: '',
  date: ''
})

const pagination = reactive({
  current: 1,
  pageSize: 10,
  total: 128
})

// Tab筛选
const tabFilterMap = {
  all: null,
  pending: [2],
  delivering: [3, 4, 5],
  completed: [6, 7],
  cancelled: [8]
}

const filteredData = computed(() => {
  let data = tableData.value

  // Tab筛选
  const statusFilter = tabFilterMap[activeTab.value]
  if (statusFilter) {
    data = data.filter(item => statusFilter.includes(item.status))
  }

  // 关键字筛选
  if (filters.orderId) {
    data = data.filter(item => item.id.includes(filters.orderId))
  }
  if (filters.type) {
    data = data.filter(item => item.type === filters.type)
  }

  return data
})

const paginatedData = computed(() => {
  const start = (pagination.current - 1) * pagination.pageSize
  return filteredData.value.slice(start, start + pagination.pageSize)
})

function getStatusStyle(status) {
  return getOrderStatusStyle(status)
}

function viewDetail(row) {
  router.push(`/order/${row.id}`)
}

function handleSearch() {
  pagination.current = 1
}

function handleReset() {
  filters.orderId = ''
  filters.type = ''
  filters.date = ''
  pagination.current = 1
}

function handleExport() {
  ElMessage.success('正在导出，请稍候...')
}

// 加载数据
async function loadData() {
  loading.value = true
  try {
    const res = await getOrderList()
    tableData.value = res
  } catch (e) {
    // 错误已在拦截器中处理
  } finally {
    loading.value = false
  }
}

onMounted(() => {
  loadData().catch(() => {})
})
</script>

<template>
  <div class="order-list-page animate-fade-in">
    <el-card shadow="never" class="main-card">
      <template #header>
        <div class="card-header">
          <div class="card-title">
            <h3>订单管理</h3>
            <el-tag type="info" size="small" effect="plain" class="count-tag">
              共 {{ filteredData.length }} 条
            </el-tag>
          </div>
          <div class="card-actions">
            <el-button @click="handleExport">
              <el-icon><Download /></el-icon>
              导出 Excel
            </el-button>
            <el-button type="primary">
              <el-icon><Refresh /></el-icon>
              刷新
            </el-button>
          </div>
        </div>
      </template>

      <!-- Tab标签 -->
      <div class="order-tabs">
        <div
          v-for="tab in tabs"
          :key="tab.key"
          class="order-tab"
          :class="{ active: activeTab === tab.key }"
          @click="activeTab = tab.key"
        >
          <el-icon v-if="tab.icon" class="tab-icon" :style="activeTab === tab.key && tab.color ? `color: ${tab.color}` : ''">
            <component :is="tab.icon" />
          </el-icon>
          <span class="tab-label">{{ tab.label }}</span>
          <span class="tab-count" :class="{ 'has-value': tab.count > 0 }">{{ tab.count }}</span>
        </div>
      </div>

      <!-- 筛选栏 -->
      <div class="toolbar">
        <div class="toolbar-filters">
          <el-input
            v-model="filters.orderId"
            placeholder="搜索订单号..."
            clearable
            class="filter-input"
            @keyup.enter="handleSearch"
          >
            <template #prefix>
              <el-icon><Search /></el-icon>
            </template>
          </el-input>
          
          <el-select v-model="filters.type" placeholder="全部类型" clearable class="filter-select">
            <el-option
              v-for="item in DELIVERY_TYPE_OPTIONS"
              :key="item.value"
              :label="item.label"
              :value="item.value"
            />
          </el-select>
          
          <el-date-picker
            v-model="filters.date"
            type="date"
            placeholder="选择日期"
            class="filter-date"
          />
          
          <el-button type="primary" @click="handleSearch">
            <el-icon><Search /></el-icon>
            查询
          </el-button>
          <el-button @click="handleReset">重置</el-button>
        </div>
      </div>

      <!-- 表格 -->
      <el-table 
        :data="paginatedData" 
        v-loading="loading" 
        stripe
        class="order-table"
        :header-cell-style="{ background: '#f8f9fc', color: '#4a5160', fontWeight: '600', fontSize: '13px' }"
      >
        <el-table-column prop="id" label="订单号" width="160">
          <template #default="{ row }">
            <div class="order-id-cell">
              <span class="num order-id">{{ row.id }}</span>
              <el-button text type="primary" size="small" @click.stop="viewDetail(row)">
                复制
              </el-button>
            </div>
          </template>
        </el-table-column>

        <el-table-column prop="typeName" label="类型" width="100">
          <template #default="{ row }">
            <el-tag size="small" effect="plain" class="type-tag">{{ row.typeName }}</el-tag>
          </template>
        </el-table-column>

        <el-table-column prop="item" label="物品" min-width="140">
          <template #default="{ row }">
            <div class="item-cell">
              <span class="item-name">{{ row.item }}</span>
            </div>
          </template>
        </el-table-column>

        <el-table-column prop="receiver" label="收货地址" width="140">
          <template #default="{ row }">
            <div class="address-cell">
              <el-icon class="address-icon"><Location /></el-icon>
              <span>{{ row.receiver }}</span>
            </div>
          </template>
        </el-table-column>

        <el-table-column label="状态" width="100" align="center">
          <template #default="{ row }">
            <el-tag
              :type="getStatusStyle(row.status).type"
              size="small"
              :effect="getStatusStyle(row.status).plain ? 'plain' : 'light'"
              :class="{ 'pulse-tag': getStatusStyle(row.status).pulse }"
              class="status-tag"
            >
              <span class="status-dot" :class="getStatusStyle(row.status).type"></span>
              {{ getStatusStyle(row.status).label }}
            </el-tag>
          </template>
        </el-table-column>

        <el-table-column label="配送费" width="100" align="right">
          <template #default="{ row }">
            <span class="fee-amount num">¥{{ row.fee }}</span>
          </template>
        </el-table-column>

        <el-table-column prop="rider" label="骑手" width="80">
          <template #default="{ row }">
            <span class="rider-name">{{ row.rider || '-' }}</span>
          </template>
        </el-table-column>

        <el-table-column prop="createTime" label="下单时间" width="150">
          <template #default="{ row }">
            <span class="time-cell">{{ row.createTime }}</span>
          </template>
        </el-table-column>

        <el-table-column label="操作" width="100" fixed="right" align="center">
          <template #default="{ row }">
            <el-button type="primary" link @click="viewDetail(row)" class="detail-btn">
              <el-icon><View /></el-icon>
              详情
            </el-button>
          </template>
        </el-table-column>
      </el-table>

      <!-- 分页 -->
      <div class="pagination-wrapper">
        <span class="total-text">
          显示 {{ (pagination.current - 1) * pagination.pageSize + 1 }}-{{ Math.min(pagination.current * pagination.pageSize, filteredData.length) }} 条，共 {{ filteredData.length }} 条
        </span>
        <el-pagination
          v-model:current-page="pagination.current"
          v-model:page-size="pagination.pageSize"
          :total="filteredData.length"
          layout="prev, pager, next, jumper"
          :pager-count="5"
        />
      </div>
    </el-card>
  </div>
</template>

<style scoped>
.order-list-page {
  animation: fadeInUp 0.4s ease;
}

.main-card {
  border-radius: var(--radius-xl) !important;
}

.card-header {
  display: flex;
  align-items: center;
  justify-content: space-between;
}

.card-title {
  display: flex;
  align-items: center;
  gap: 12px;
}

.card-title h3 {
  font-size: 16px;
  font-weight: 600;
  color: var(--fc-text-1);
}

.count-tag {
  font-size: 12px;
}

.card-actions {
  display: flex;
  gap: 8px;
}

/* Tab标签 */
.order-tabs {
  display: flex;
  gap: 4px;
  margin-bottom: 20px;
  padding: 4px;
  background: var(--fc-fill-light);
  border-radius: var(--radius-md);
}

.order-tab {
  flex: 1;
  display: flex;
  align-items: center;
  justify-content: center;
  gap: 8px;
  padding: 12px 16px;
  font-size: 13px;
  font-weight: 500;
  color: var(--fc-text-3);
  cursor: pointer;
  border-radius: var(--radius-sm);
  transition: all var(--transition-fast);
}

.order-tab:hover {
  color: var(--fc-text-2);
  background: var(--fc-card);
}

.order-tab.active {
  color: var(--fc-text-1);
  background: var(--fc-card);
  box-shadow: var(--shadow-sm);
  font-weight: 600;
}

.tab-icon {
  font-size: 16px;
  transition: color var(--transition-fast);
}

.tab-count {
  font-size: 11px;
  background: var(--fc-fill);
  padding: 2px 8px;
  border-radius: var(--radius-pill);
  color: var(--fc-text-3);
  min-width: 28px;
  text-align: center;
}

.tab-count.has-value {
  background: var(--fc-brand-50);
  color: var(--fc-brand-600);
}

.order-tab.active .tab-count {
  background: var(--fc-brand-500);
  color: #fff;
}

/* 工具栏 */
.toolbar {
  margin-bottom: 16px;
}

.toolbar-filters {
  display: flex;
  gap: 12px;
  align-items: center;
  flex-wrap: wrap;
}

.filter-input {
  width: 220px;
}

.filter-select {
  width: 140px;
}

.filter-date {
  width: 160px;
}

/* 表格优化 */
.order-table {
  border-radius: var(--radius-md);
  overflow: hidden;
}

.order-id-cell {
  display: flex;
  align-items: center;
  gap: 8px;
}

.order-id {
  font-weight: 600;
  color: var(--fc-text-1);
  font-size: 13px;
}

.type-tag {
  font-size: 12px;
}

.item-cell {
  display: flex;
  flex-direction: column;
  gap: 2px;
}

.item-name {
  font-weight: 500;
  color: var(--fc-text-1);
}

.address-cell {
  display: flex;
  align-items: center;
  gap: 6px;
  color: var(--fc-text-2);
}

.address-icon {
  color: var(--fc-text-3);
  font-size: 14px;
}

.status-tag {
  display: inline-flex;
  align-items: center;
  gap: 6px;
  min-width: 72px;
  justify-content: center;
}

.status-dot {
  width: 6px;
  height: 6px;
  border-radius: 50%;
  display: inline-block;
}

.status-dot.success {
  background: var(--fc-success);
  box-shadow: 0 0 6px rgba(22, 163, 74, 0.4);
}

.status-dot.warning {
  background: var(--fc-warning);
  box-shadow: 0 0 6px rgba(245, 158, 11, 0.4);
}

.status-dot.danger {
  background: var(--fc-danger);
  box-shadow: 0 0 6px rgba(239, 68, 68, 0.4);
}

.status-dot.info {
  background: var(--fc-info);
  box-shadow: 0 0 6px rgba(59, 130, 246, 0.4);
}

.fee-amount {
  font-weight: 600;
  color: var(--fc-brand-600);
}

.rider-name {
  color: var(--fc-text-2);
}

.time-cell {
  font-size: 13px;
  color: var(--fc-text-3);
}

.detail-btn {
  font-size: 13px;
}

.detail-btn .el-icon {
  margin-right: 4px;
}

.pulse-tag {
  animation: pulse 2s infinite;
}

@keyframes pulse {
  0%, 100% { opacity: 1; }
  50% { opacity: 0.7; }
}

/* 分页 */
.pagination-wrapper {
  display: flex;
  align-items: center;
  justify-content: space-between;
  margin-top: 20px;
  padding-top: 20px;
  border-top: 1px solid var(--fc-border-light);
}

.total-text {
  font-size: 13px;
  color: var(--fc-text-3);
}

/* 动画 */
@keyframes fadeInUp {
  from { 
    opacity: 0; 
    transform: translateY(16px); 
  }
  to { 
    opacity: 1; 
    transform: translateY(0); 
  }
}

/* 响应式 */
@media (max-width: 1200px) {
  .filter-input {
    width: 180px;
  }
  
  .toolbar-filters {
    gap: 8px;
  }
}
</style>
