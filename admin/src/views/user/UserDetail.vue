<script setup>
import { ref, onMounted } from 'vue'
import { useRoute, useRouter } from 'vue-router'
import { getUserDetail, getOrderList } from '@/api/service'
import { getOrderStatusStyle } from '@/constants/enums'

const route = useRoute()
const router = useRouter()

// 用户信息
const user = ref(null)
const userOrders = ref([])

onMounted(async () => {
  const userId = parseInt(route.params.id)
  try {
    const [userRes, ordersRes] = await Promise.all([
      getUserDetail(userId),
      getOrderList({ userId, pageSize: 5 })
    ])
    user.value = userRes
    userOrders.value = ordersRes
  } catch (e) {
    // 错误已在拦截器中处理
  }
})

// 获取角色名称
function getRoleName(role) {
  const map = { 1: '学生', 2: '骑手', 3: '商家', 4: '管理员' }
  return map[role] || '未知'
}

// 获取状态样式
function getStatusStyle(status) {
  return getOrderStatusStyle(status)
}

// 返回列表
function goBack() {
  router.push('/user/list')
}
</script>

<template>
  <div class="user-detail-page animate-fade-in" v-if="user">
    <el-page-header @back="goBack" title="返回用户列表">
      <template #content>
        <span class="page-title">用户详情</span>
      </template>
    </el-page-header>

    <div class="detail-grid">
      <!-- 基本信息 -->
      <el-card shadow="never" class="info-card">
        <template #header>
          <div class="card-header">
            <span>基本信息</span>
            <el-tag :type="user.status === 1 ? 'success' : 'danger'">
              {{ user.status === 1 ? '正常' : '禁用' }}
            </el-tag>
          </div>
        </template>

        <div class="info-grid">
          <div class="info-item">
            <span class="info-label">用户ID</span>
            <span class="info-value">{{ user.id }}</span>
          </div>
          <div class="info-item">
            <span class="info-label">用户名</span>
            <span class="info-value">{{ user.name }}</span>
          </div>
          <div class="info-item">
            <span class="info-label">手机号</span>
            <span class="info-value">{{ user.phone }}</span>
          </div>
          <div class="info-item">
            <span class="info-label">角色</span>
            <el-tag size="small">{{ getRoleName(user.role) }}</el-tag>
          </div>
          <div class="info-item">
            <span class="info-label">账户余额</span>
            <span class="info-value text-brand">¥{{ user.balance }}</span>
          </div>
          <div class="info-item">
            <span class="info-label">注册时间</span>
            <span class="info-value">{{ user.createTime }}</span>
          </div>
          <div class="info-item">
            <span class="info-label">最后登录</span>
            <span class="info-value">{{ user.lastLogin }}</span>
          </div>
          <div class="info-item">
            <span class="info-label">累计订单</span>
            <span class="info-value">{{ user.orderCount }} 单</span>
          </div>
        </div>
      </el-card>

      <!-- 操作区 -->
      <el-card shadow="never" class="action-card">
        <template #header>
          <span>账户操作</span>
        </template>

        <div class="action-list">
          <el-button type="primary" plain block>
            <el-icon><EditPen /></el-icon>
            编辑信息
          </el-button>
          <el-button type="warning" plain block>
            <el-icon><Wallet /></el-icon>
            调整余额
          </el-button>
          <el-button :type="user.status === 1 ? 'danger' : 'success'" plain block>
            <el-icon><Lock /></el-icon>
            {{ user.status === 1 ? '禁用账户' : '启用账户' }}
          </el-button>
          <el-button type="info" plain block>
            <el-icon><Document /></el-icon>
            查看交易记录
          </el-button>
        </div>
      </el-card>
    </div>

    <!-- 最近订单 -->
    <el-card shadow="never" style="margin-top: 18px">
      <template #header>
        <div class="card-header">
          <span>最近订单</span>
          <el-button type="primary" link>查看全部</el-button>
        </div>
      </template>

      <el-table :data="userOrders" stripe>
        <el-table-column prop="id" label="订单号" width="160">
          <template #default="{ row }">
            <span class="num" style="font-weight: 600">{{ row.id }}</span>
          </template>
        </el-table-column>
        <el-table-column prop="typeName" label="类型" width="100" />
        <el-table-column prop="item" label="物品" min-width="120" />
        <el-table-column prop="receiver" label="收货地址" width="150" />
        <el-table-column label="状态" width="100">
          <template #default="{ row }">
            <el-tag
              :type="getStatusStyle(row.status).type"
              size="small"
              :class="{ 'pulse-tag': getStatusStyle(row.status).pulse }"
            >
              {{ getStatusStyle(row.status).label }}
            </el-tag>
          </template>
        </el-table-column>
        <el-table-column label="配送费" width="90">
          <template #default="{ row }">
            <span class="num">¥{{ row.fee }}</span>
          </template>
        </el-table-column>
        <el-table-column prop="createTime" label="下单时间" width="150" />
        <el-table-column label="操作" width="80">
          <template #default="{ row }">
            <el-button type="primary" link size="small">详情</el-button>
          </template>
        </el-table-column>
      </el-table>
    </el-card>
  </div>
</template>

<style scoped>
.page-title {
  font-size: 18px;
  font-weight: 600;
}

.detail-grid {
  display: grid;
  grid-template-columns: 2fr 1fr;
  gap: 18px;
  margin-top: 24px;
}

.card-header {
  display: flex;
  align-items: center;
  justify-content: space-between;
}

.info-grid {
  display: grid;
  grid-template-columns: 1fr 1fr;
  gap: 16px;
}

.info-item {
  display: flex;
  flex-direction: column;
  gap: 4px;
}

.info-label {
  font-size: 12px;
  color: var(--fc-text-3);
}

.info-value {
  font-size: 14px;
  font-weight: 600;
  color: var(--fc-text-1);
}

.action-list {
  display: flex;
  flex-direction: column;
  gap: 10px;
}

.action-list .el-button {
  width: 100%;
}

.pulse-tag {
  animation: pulse 2s infinite;
}

@keyframes pulse {
  0%, 100% { opacity: 1; }
  50% { opacity: 0.6; }
}
</style>
