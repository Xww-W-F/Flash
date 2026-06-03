<script setup>
import { ref, reactive, computed, onMounted } from 'vue'
import { useRouter } from 'vue-router'
import { getRiderList } from '@/api/service'

const router = useRouter()

const tableData = ref([])
const loading = ref(false)

const filters = reactive({
  keyword: '',
  status: '',
  onlineStatus: ''
})

const pagination = reactive({
  current: 1,
  pageSize: 10,
  total: 20
})

const filteredData = computed(() => {
  let data = tableData.value
  if (filters.keyword) {
    data = data.filter(item => item.name.includes(filters.keyword))
  }
  if (filters.status) {
    data = data.filter(item => item.status === filters.status)
  }
  if (filters.onlineStatus !== '') {
    data = data.filter(item => item.onlineStatus === filters.onlineStatus)
  }
  return data
})

function getStatusType(status) {
  return status === 2 ? 'success' : 'warning'
}

function getStatusLabel(status) {
  return status === 2 ? '已通过' : '审核中'
}

function getOnlineType(status) {
  const map = { 0: 'info', 1: 'success', 2: 'warning' }
  return map[status] || 'info'
}

function getOnlineLabel(status) {
  const map = { 0: '离线', 1: '空闲', 2: '配送中' }
  return map[status] || '未知'
}

function viewDetail(row) {
  router.push(`/rider/${row.id}`)
}

function handleSearch() {
  pagination.current = 1
}

function handleReset() {
  filters.keyword = ''
  filters.status = ''
  filters.onlineStatus = ''
  pagination.current = 1
}

// 加载数据
async function loadData() {
  loading.value = true
  try {
    const res = await getRiderList()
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
  <div class="rider-list-page animate-fade-in">
    <el-card shadow="never">
      <div class="toolbar">
        <el-input
          v-model="filters.keyword"
          placeholder="搜索骑手姓名"
          clearable
          style="width: 200px"
          @keyup.enter="handleSearch"
        >
          <template #prefix><el-icon><Search /></el-icon></template>
        </el-input>

        <el-select v-model="filters.status" placeholder="审核状态" clearable style="width: 120px">
          <el-option label="已通过" :value="2" />
          <el-option label="审核中" :value="1" />
        </el-select>

        <el-select v-model="filters.onlineStatus" placeholder="在线状态" clearable style="width: 120px">
          <el-option label="在线" :value="1" />
          <el-option label="配送中" :value="2" />
          <el-option label="离线" :value="0" />
        </el-select>

        <el-button type="primary" @click="handleSearch">
          <el-icon><Search /></el-icon> 查询
        </el-button>
        <el-button @click="handleReset">重置</el-button>
      </div>

      <el-table :data="filteredData" v-loading="loading" stripe>
        <el-table-column label="骑手" min-width="150">
          <template #default="{ row }">
            <div class="rider-cell">
              <el-avatar :size="32" class="rider-avatar">{{ row.name[0] }}</el-avatar>
              <div>
                <div class="rider-name">{{ row.name }}</div>
                <div class="rider-phone">{{ row.phone }}</div>
              </div>
            </div>
          </template>
        </el-table-column>

        <el-table-column label="审核状态" width="100">
          <template #default="{ row }">
            <el-tag :type="getStatusType(row.status)" size="small">
              {{ getStatusLabel(row.status) }}
            </el-tag>
          </template>
        </el-table-column>

        <el-table-column label="在线状态" width="100">
          <template #default="{ row }">
            <el-tag :type="getOnlineType(row.onlineStatus)" size="small">
              {{ getOnlineLabel(row.onlineStatus) }}
            </el-tag>
          </template>
        </el-table-column>

        <el-table-column prop="totalOrders" label="总单量" width="80" align="center" />
        <el-table-column prop="todayOrders" label="今日单" width="80" align="center" />

        <el-table-column label="评分" width="80">
          <template #default="{ row }">
            <span style="color: var(--fc-warning)">⭐ {{ row.rating }}</span>
          </template>
        </el-table-column>

        <el-table-column prop="onTimeRate" label="准时率" width="80" />

        <el-table-column prop="joinDate" label="加入时间" width="120" />

        <el-table-column label="操作" width="100" fixed="right">
          <template #default="{ row }">
            <el-button type="primary" link @click="viewDetail(row)">详情</el-button>
          </template>
        </el-table-column>
      </el-table>

      <div class="pagination-wrapper">
        <span class="total-text">共 {{ filteredData.length }} 条</span>
        <el-pagination
          v-model:current-page="pagination.current"
          v-model:page-size="pagination.pageSize"
          :total="filteredData.length"
          layout="prev, pager, next"
        />
      </div>
    </el-card>
  </div>
</template>

<style scoped>
.toolbar {
  display: flex;
  gap: 12px;
  align-items: center;
  flex-wrap: wrap;
  margin-bottom: 18px;
}

.rider-cell {
  display: flex;
  align-items: center;
  gap: 10px;
}

.rider-avatar {
  background: linear-gradient(135deg, var(--fc-brand-400), var(--fc-brand-600));
  color: #fff;
  font-weight: 700;
  font-size: 13px;
  flex-shrink: 0;
}

.rider-name {
  font-size: 14px;
  font-weight: 600;
  color: var(--fc-text-1);
}

.rider-phone {
  font-size: 12px;
  color: var(--fc-text-3);
}

.pagination-wrapper {
  display: flex;
  align-items: center;
  justify-content: space-between;
  margin-top: 18px;
  padding-top: 18px;
  border-top: 1px solid var(--fc-border);
}

.total-text {
  font-size: 13px;
  color: var(--fc-text-3);
}
</style>
