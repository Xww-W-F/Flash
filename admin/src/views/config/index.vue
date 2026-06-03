<script setup>
import { ref, reactive, onMounted } from 'vue'
import { ElMessage, ElMessageBox } from 'element-plus'
import { getConfig, getNoticeList } from '@/api/service'

// 配送费规则
const deliveryConfig = reactive({
  baseFee: 3.00,
  distanceUnitFee: 1.00,
  weightUnitFee: 0.50,
  peakHourFee: 1.00
})

// 平台参数
const platformConfig = reactive({
  commissionRate: 0.20,
  timeoutMinutes: 30,
  riderRadiusKm: 5.0
})

// 功能开关
const features = reactive({
  smartDispatch: true,
  aiChatbot: true,
  nlOrder: true,
  etaPredict: true,
  anomalyAlert: false
})

// 公告列表
const noticeList = ref([])
const noticeDialogVisible = ref(false)
const editingNotice = ref(null)

const noticeForm = reactive({
  title: '',
  content: ''
})

// 保存配置
function handleSaveConfig() {
  ElMessageBox.confirm(
    '配置将影响后续新订单，确定保存吗？',
    '保存确认',
    {
      confirmButtonText: '确定保存',
      cancelButtonText: '取消',
      type: 'warning'
    }
  ).then(() => {
    ElMessage.success('配置已保存')
  }).catch(() => {})
}

// 新增公告
function handleAddNotice() {
  editingNotice.value = null
  noticeForm.title = ''
  noticeForm.content = ''
  noticeDialogVisible.value = true
}

// 编辑公告
function handleEditNotice(row) {
  editingNotice.value = row
  noticeForm.title = row.title
  noticeForm.content = row.content
  noticeDialogVisible.value = true
}

// 删除公告
function handleDeleteNotice(row) {
  ElMessageBox.confirm(
    `确定删除公告「${row.title}」吗？`,
    '删除确认',
    {
      confirmButtonText: '确定删除',
      cancelButtonText: '取消',
      type: 'danger'
    }
  ).then(() => {
    const index = noticeList.value.findIndex(item => item.id === row.id)
    if (index > -1) {
      noticeList.value.splice(index, 1)
    }
    ElMessage.success('已删除')
  }).catch(() => {})
}

// 保存公告
function handleSaveNotice() {
  if (!noticeForm.title.trim()) {
    ElMessage.warning('请输入公告标题')
    return
  }

  if (editingNotice.value) {
    editingNotice.value.title = noticeForm.title
    editingNotice.value.content = noticeForm.content
  } else {
    noticeList.value.unshift({
      id: Date.now(),
      title: noticeForm.title,
      content: noticeForm.content,
      status: 1,
      createTime: new Date().toLocaleString('zh-CN'),
      views: 0
    })
  }

  noticeDialogVisible.value = false
  ElMessage.success('已保存')
}

// 加载数据
async function loadData() {
  try {
    const [configRes, noticesRes] = await Promise.all([
      getConfig(),
      getNoticeList()
    ])
    if (configRes) {
      deliveryConfig.baseFee = configRes.delivery?.baseFee ?? deliveryConfig.baseFee
      deliveryConfig.distanceUnitFee = configRes.delivery?.distanceUnitFee ?? deliveryConfig.distanceUnitFee
      deliveryConfig.weightUnitFee = configRes.delivery?.weightUnitFee ?? deliveryConfig.weightUnitFee
      deliveryConfig.peakHourFee = configRes.delivery?.peakHourFee ?? deliveryConfig.peakHourFee
      platformConfig.commissionRate = configRes.platform?.commissionRate ?? platformConfig.commissionRate
      platformConfig.timeoutMinutes = configRes.platform?.timeoutMinutes ?? platformConfig.timeoutMinutes
      platformConfig.riderRadiusKm = configRes.platform?.riderRadiusKm ?? platformConfig.riderRadiusKm
      if (configRes.features) {
        features.smartDispatch = configRes.features.smartDispatch ?? features.smartDispatch
        features.aiChatbot = configRes.features.aiChatbot ?? features.aiChatbot
        features.nlOrder = configRes.features.nlOrder ?? features.nlOrder
        features.etaPredict = configRes.features.etaPredict ?? features.etaPredict
        features.anomalyAlert = configRes.features.anomalyAlert ?? features.anomalyAlert
      }
    }
    noticeList.value = noticesRes || []
  } catch (e) {
    // 错误已在拦截器中处理
  }
}

onMounted(() => {
  loadData().catch(() => {})
})
</script>

<template>
  <div class="config-page animate-fade-in">
    <div class="config-header">
      <el-button type="primary" size="large" @click="handleSaveConfig">
        <el-icon><Check /></el-icon>
        保存配置
      </el-button>
    </div>

    <div class="config-grid">
      <!-- 配送费规则 -->
      <el-card shadow="never">
        <template #header>
          <div class="card-header">
            <span>配送费规则</span>
            <span class="sub-text">flash_campus_base · system_config</span>
          </div>
        </template>

        <div class="config-rows">
          <div class="config-row">
            <div class="config-info">
              <b>基础配送费</b>
              <small>delivery.base_fee（元，2 公里内）</small>
            </div>
            <el-input-number
              v-model="deliveryConfig.baseFee"
              :precision="2"
              :step="0.5"
              :min="0"
              controls-position="right"
              style="width: 120px"
            />
          </div>

          <div class="config-row">
            <div class="config-info">
              <b>每公里加价</b>
              <small>delivery.distance_unit_fee（元/km）</small>
            </div>
            <el-input-number
              v-model="deliveryConfig.distanceUnitFee"
              :precision="2"
              :step="0.5"
              :min="0"
              controls-position="right"
              style="width: 120px"
            />
          </div>

          <div class="config-row">
            <div class="config-info">
              <b>重量加价</b>
              <small>超 5kg 每公斤（元）</small>
            </div>
            <el-input-number
              v-model="deliveryConfig.weightUnitFee"
              :precision="2"
              :step="0.1"
              :min="0"
              controls-position="right"
              style="width: 120px"
            />
          </div>

          <div class="config-row">
            <div class="config-info">
              <b>高峰时段加价</b>
              <small>11:30-13:00 / 17:30-19:00（元）</small>
            </div>
            <el-input-number
              v-model="deliveryConfig.peakHourFee"
              :precision="2"
              :step="0.5"
              :min="0"
              controls-position="right"
              style="width: 120px"
            />
          </div>

          <div class="config-row">
            <div class="config-info">
              <b>平台抽成比例</b>
              <small>platform.commission_rate</small>
            </div>
            <el-input-number
              v-model="platformConfig.commissionRate"
              :precision="2"
              :step="0.01"
              :min="0"
              :max="1"
              controls-position="right"
              style="width: 120px"
            />
          </div>

          <div class="config-row">
            <div class="config-info">
              <b>骑手可见半径</b>
              <small>rider.radius_km（km）</small>
            </div>
            <el-input-number
              v-model="platformConfig.riderRadiusKm"
              :precision="1"
              :step="0.5"
              :min="1"
              controls-position="right"
              style="width: 120px"
            />
          </div>
        </div>
      </el-card>

      <!-- AI功能开关 -->
      <el-card shadow="never">
        <template #header>
          <div class="card-header">
            <span>派单模式 & AI 能力开关</span>
            <span class="sub-text">可热切换 · 失效自动降级</span>
          </div>
        </template>

        <div class="config-rows">
          <div class="config-row">
            <div class="config-info">
              <b>智能派单模式</b>
              <small>开启=系统派单 / 关闭=骑手抢单</small>
            </div>
            <el-switch v-model="features.smartDispatch" />
          </div>

          <div class="config-row">
            <div class="config-info">
              <b>AI 智能客服（RAG）</b>
              <small>失效降级人工 / FAQ</small>
            </div>
            <el-switch v-model="features.aiChatbot" />
          </div>

          <div class="config-row">
            <div class="config-info">
              <b>自然语言下单</b>
              <small>失效降级普通表单</small>
            </div>
            <el-switch v-model="features.nlOrder" />
          </div>

          <div class="config-row">
            <div class="config-info">
              <b>ETA 智能预测</b>
              <small>下单 / 追踪展示预计送达</small>
            </div>
            <el-switch v-model="features.etaPredict" />
          </div>

          <div class="config-row">
            <div class="config-info">
              <b>异常订单预警</b>
              <small>超时 / 负面 / 轨迹异常</small>
            </div>
            <el-switch v-model="features.anomalyAlert" />
          </div>
        </div>
      </el-card>
    </div>

    <!-- 公告管理 -->
    <el-card shadow="never" style="margin-top: 20px">
      <template #header>
        <div class="card-header">
          <span>公告管理</span>
          <el-button type="primary" @click="handleAddNotice">
            <el-icon><Plus /></el-icon>
            新增公告
          </el-button>
        </div>
      </template>

      <el-table :data="noticeList" stripe>
        <el-table-column prop="id" label="ID" width="70" />
        <el-table-column prop="title" label="标题" min-width="200" />
        <el-table-column label="状态" width="80">
          <template #default="{ row }">
            <el-tag :type="row.status === 1 ? 'success' : 'info'" size="small">
              {{ row.status === 1 ? '已发布' : '草稿' }}
            </el-tag>
          </template>
        </el-table-column>
        <el-table-column prop="createTime" label="创建时间" width="160" />
        <el-table-column prop="views" label="浏览" width="70" />
        <el-table-column label="操作" width="150">
          <template #default="{ row }">
            <el-button type="primary" link @click="handleEditNotice(row)">编辑</el-button>
            <el-button type="danger" link @click="handleDeleteNotice(row)">删除</el-button>
          </template>
        </el-table-column>
      </el-table>
    </el-card>

    <!-- 公告编辑弹窗 -->
    <el-dialog
      v-model="noticeDialogVisible"
      :title="editingNotice ? '编辑公告' : '新增公告'"
      width="600px"
    >
      <el-form label-width="80px">
        <el-form-item label="标题">
          <el-input v-model="noticeForm.title" placeholder="请输入公告标题" />
        </el-form-item>
        <el-form-item label="内容">
          <el-input
            v-model="noticeForm.content"
            type="textarea"
            :rows="6"
            placeholder="请输入公告内容"
          />
        </el-form-item>
      </el-form>
      <template #footer>
        <el-button @click="noticeDialogVisible = false">取消</el-button>
        <el-button type="primary" @click="handleSaveNotice">保存</el-button>
      </template>
    </el-dialog>
  </div>
</template>

<style scoped>
.config-header {
  display: flex;
  justify-content: flex-end;
  margin-bottom: 20px;
}

.config-grid {
  display: grid;
  grid-template-columns: 1fr 1fr;
  gap: 20px;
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

.config-rows {
  display: flex;
  flex-direction: column;
}

.config-row {
  display: flex;
  align-items: center;
  justify-content: space-between;
  padding: 16px 0;
  border-bottom: 1px solid var(--fc-border);
}

.config-row:last-child {
  border-bottom: none;
}

.config-info {
  display: flex;
  flex-direction: column;
  gap: 4px;
}

.config-info b {
  font-size: 14px;
  font-weight: 600;
  color: var(--fc-text-1);
}

.config-info small {
  font-size: 12px;
  color: var(--fc-text-3);
}
</style>
