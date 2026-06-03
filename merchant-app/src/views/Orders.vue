<script setup>
import { ref, onMounted } from 'vue'
import { useRouter } from 'vue-router'
import { ElMessage, ElMessageBox } from 'element-plus'
import { getOrderList, cancelOrder, exportOrders } from '@/api/service'

const router = useRouter()
const loading = ref(false)
const orderList = ref([])
const total = ref(0)

// 查询参数
const queryParams = ref({
  page: 1,
  size: 20,
  status: '',
  keyword: '',
  dateRange: []
})

const activeTab = ref('all')

const tabs = [
  { key: 'all', label: '全部', status: '' },
  { key: 'pending', label: '待接单', status: 1 },
  { key: 'accepted', label: '已接单', status: 2 },
  { key: 'delivering', label: '配送中', status: 4 },
  { key: 'completed', label: '已完成', status: 6 },
  { key: 'cancelled', label: '已取消', status: 7 }
]

onMounted(() => {
  loadOrders()
})

async function loadOrders() {
  loading.value = true
  try {
    const params = {
      page: queryParams.value.page,
      size: queryParams.value.size
    }
    if (queryParams.value.status) {
      params.status = queryParams.value.status
    }
    if (queryParams.value.keyword) {
      params.keyword = queryParams.value.keyword
    }
    
    const res = await getOrderList(params)
    orderList.value = res.records || []
    total.value = res.total || 0
  } catch (e) {
    ElMessage.error('获取订单列表失败')
  } finally {
    loading.value = false
  }
}

function handleTabChange(tab) {
  const item = tabs.find(t => t.key === tab)
  queryParams.value.status = item?.status || ''
  queryParams.value.page = 1
  loadOrders()
}

function handleSearch() {
  queryParams.value.page = 1
  loadOrders()
}

function handlePageChange(page) {
  queryParams.value.page = page
  loadOrders()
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

async function handleCancelOrder(row) {
  try {
    await ElMessageBox.confirm('确定要取消该订单吗？', '提示', {
      confirmButtonText: '确定',
      cancelButtonText: '取消',
      type: 'warning'
    })
    await cancelOrder(row.id)
    ElMessage.success('订单已取消')
    loadOrders()
  } catch (e) {
    if (e !== 'cancel') {
      ElMessage.error('取消订单失败')
    }
  }
}

async function handleExport() {
  try {
    ElMessage.info('正在导出...')
    const blob = await exportOrders(queryParams.value)
    const url = window.URL.createObjectURL(blob)
    const a = document.createElement('a')
    a.href = url
    a.download = `订单列表_${new Date().toLocaleDateString()}.xlsx`
    a.click()
    window.URL.revokeObjectURL(url)
    ElMessage.success('导出成功')
  } catch (e) {
    ElMessage.error('导出失败')
  }
}
</script>

<template>
  <div class="orders-page">
    <!-- 页面标题 -->
    <div class="page-header">
      <h2>订单管理</h2>
      <div class="header-actions">
        <el-button type="primary" @click="router.push('/orders/create')">
          <el-icon><Plus /></el-icon>
          创建订单
        </el-button>
        <el-button @click="handleExport">
          <el-icon><Download /></el-icon>
          导出
        </el-button>
      </div>
    </div>

    <!-- 搜索栏 -->
    <div class="search-bar">
      <el-input
        v-model="queryParams.keyword"
        placeholder="搜索订单编号/地址"
        clearable
        style="width: 300px"
        @keyup.enter="handleSearch"
      >
        <template #prefix>
          <el-icon><Search /></el-icon>
        </template>
      </el-input>
      <el-date-picker
        v-model="queryParams.dateRange"
        type="daterange"
        range-separator="至"
        start-placeholder="开始日期"
        end-placeholder="结束日期"
        style="width: 300px"
      />
      <el-button type="primary" @click="handleSearch">搜索</el-button>
    </div>

    <!-- 状态标签页 -->
    <el-tabs v-model="activeTab" @tab-change="handleTabChange" class="order-tabs">
      <el-tab-pane v-for="tab in tabs" :key="tab.key" :label="tab.label" :name="tab.key" />
    </el-tabs>

    <!-- 订单列表 -->
    <div class="table-card">
      <el-table :data="orderList" v-loading="loading" style="width: 100%">
        <el-table-column prop="orderNo" label="订单编号" width="180" />
        <el-table-column label="配送类型" width="100">
          <template #default="{ row }">
            {{ ['外卖配送', '快递代取', '文件送达', '物品配送'][row.deliveryType - 1] }}
          </template>
        </el-table-column>
        <el-table-column prop="pickupAddress" label="取货地址" show-overflow-tooltip />
        <el-table-column prop="deliveryAddress" label="收货地址" show-overflow-tooltip />
        <el-table-column label="骑手" width="100">
          <template #default="{ row }">
            {{ row.riderName || '-' }}
          </template>
        </el-table-column>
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
        <el-table-column label="操作" width="150" fixed="right">
          <template #default="{ row }">
            <el-button text type="primary" @click="router.push(`/orders/${row.id}`)">
              详情
            </el-button>
            <el-button v-if="row.status === 1" text type="danger" @click="handleCancelOrder(row)">
              取消
            </el-button>
          </template>
        </el-table-column>
      </el-table>

      <!-- 分页 -->
      <div class="pagination">
        <el-pagination
          v-model:current-page="queryParams.page"
          v-model:page-size="queryParams.size"
          :total="total"
          :page-sizes="[10, 20, 50, 100]"
          layout="total, sizes, prev, pager, next, jumper"
          @current-change="handlePageChange"
          @size-change="loadOrders"
        />
      </div>
    </div>
  </div>
</template>

<style scoped>
.orders-page {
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

.header-actions {
  display: flex;
  gap: 12px;
}

.search-bar {
  display: flex;
  gap: 12px;
  margin-bottom: 20px;
}

.order-tabs {
  margin-bottom: 20px;
}

.table-card {
  background: #fff;
  border-radius: 12px;
  padding: 20px;
  box-shadow: 0 2px 8px rgba(0,0,0,0.04);
}

.amount {
  font-weight: 600;
  color: #F59E0B;
}

.pagination {
  margin-top: 20px;
  display: flex;
  justify-content: flex-end;
}
</style>
