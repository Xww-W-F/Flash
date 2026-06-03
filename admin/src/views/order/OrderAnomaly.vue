<script setup>
import { ref, onMounted } from 'vue'
import { ElMessage, ElMessageBox } from 'element-plus'
import { getAnomalyOrderList } from '@/api/service'
import { getAnomalyLevelStyle } from '@/constants/enums'

const tableData = ref([])
const loading = ref(false)

const filters = ref({
  type: '',
  level: ''
})

function getLevelStyle(level) {
  return getAnomalyLevelStyle(level)
}

function getTypeTag(type) {
  const map = {
    1: { label: '⏱ 超时', type: 'warning' },
    2: { label: '💬 负面评价', type: 'danger' },
    3: { label: '🛰 轨迹异常', type: 'info' }
  }
  return map[type] || { label: '未知', type: 'info' }
}

function handleProcess(row) {
  ElMessageBox.confirm('确定要处理该异常订单吗？', '处理确认', {
    confirmButtonText: '标记已处理',
    cancelButtonText: '取消',
    type: 'warning'
  }).then(() => {
    row.status = '已处理'
    ElMessage.success('已标记处理')
  }).catch(() => {})
}

// 加载数据
async function loadData() {
  loading.value = true
  try {
    const res = await getAnomalyOrderList()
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
  <div class="anomaly-page animate-fade-in">
    <el-card shadow="never">
      <template #header>
        <div class="card-header">
          <div class="title-area">
            <span>异常订单预警</span>
            <el-tag type="danger" size="small" effect="dark">AI</el-tag>
          </div>
          <span class="sub-text">规则引擎 + 3σ 统计检测 + 负面评价聚类</span>
        </div>
      </template>

      <div class="toolbar">
        <el-select v-model="filters.type" placeholder="全部类型" clearable style="width: 140px">
          <el-option label="超时" :value="1" />
          <el-option label="负面评价" :value="2" />
          <el-option label="轨迹异常" :value="3" />
        </el-select>

        <el-select v-model="filters.level" placeholder="全部级别" clearable style="width: 120px">
          <el-option label="高" :value="1" />
          <el-option label="中" :value="2" />
          <el-option label="低" :value="3" />
        </el-select>
      </div>

      <el-table :data="tableData" v-loading="loading" stripe>
        <el-table-column prop="orderId" label="订单号" width="160">
          <template #default="{ row }">
            <span class="num" style="font-weight: 600">{{ row.orderId }}</span>
          </template>
        </el-table-column>

        <el-table-column label="异常类型" width="130">
          <template #default="{ row }">
            <el-tag :type="getTypeTag(row.type).type" size="small">
              {{ getTypeTag(row.type).label }}
            </el-tag>
          </template>
        </el-table-column>

        <el-table-column label="级别" width="90">
          <template #default="{ row }">
            <el-tag :type="getLevelStyle(row.level).type" size="small" effect="dark">
              {{ getLevelStyle(row.level).label }}
            </el-tag>
          </template>
        </el-table-column>

        <el-table-column prop="rider" label="骑手" width="80" />

        <el-table-column prop="desc" label="说明" min-width="150" />

        <el-table-column label="状态" width="100">
          <template #default="{ row }">
            <el-tag :type="row.status === '待处理' ? 'warning' : 'success'" size="small">
              {{ row.status }}
            </el-tag>
          </template>
        </el-table-column>

        <el-table-column label="操作" width="100" align="right">
          <template #default="{ row }">
            <el-button
              v-if="row.status === '待处理'"
              type="primary"
              size="small"
              @click="handleProcess(row)"
            >
              处理
            </el-button>
            <span v-else style="color: var(--fc-text-3); font-size: 12px">已处理</span>
          </template>
        </el-table-column>
      </el-table>
    </el-card>
  </div>
</template>

<style scoped>
.card-header {
  display: flex;
  align-items: center;
  justify-content: space-between;
}

.title-area {
  display: flex;
  align-items: center;
  gap: 10px;
}

.sub-text {
  font-size: 12px;
  color: var(--fc-text-3);
}

.toolbar {
  display: flex;
  gap: 12px;
  margin-bottom: 16px;
}
</style>
