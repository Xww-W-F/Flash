<script setup>
import { ref, reactive, computed, onMounted } from 'vue'
import { useRouter } from 'vue-router'
import { ElMessage, ElMessageBox } from 'element-plus'
import { ROLE_OPTIONS } from '@/constants/enums'
import { getUserList } from '@/api/service'

const router = useRouter()

// 表格数据
const tableData = ref([])
const loading = ref(false)

// 筛选条件
const filters = reactive({
  keyword: '',
  role: '',
  status: ''
})

// 分页
const pagination = reactive({
  current: 1,
  pageSize: 10,
  total: 100
})

// 筛选后的数据
const filteredData = computed(() => {
  let data = tableData.value
  if (filters.keyword) {
    data = data.filter(item =>
      item.name.includes(filters.keyword) ||
      item.phone.includes(filters.keyword)
    )
  }
  if (filters.role) {
    data = data.filter(item => item.role === filters.role)
  }
  if (filters.status !== '') {
    data = data.filter(item => item.status === filters.status)
  }
  return data
})

// 分页数据
const paginatedData = computed(() => {
  const start = (pagination.current - 1) * pagination.pageSize
  const end = start + pagination.pageSize
  return filteredData.value.slice(start, end)
})

// 获取角色标签
function getRoleName(role) {
  const map = { 1: '学生', 2: '骑手', 3: '商家', 4: '管理员' }
  return map[role] || '未知'
}

function getRoleType(role) {
  const map = { 1: '', 2: 'success', 3: 'warning', 4: 'danger' }
  return map[role] || 'info'
}

function getRoleIcon(role) {
  const map = { 1: 'User', 2: 'Bicycle', 3: 'Shop', 4: 'Setting' }
  return map[role] || 'User'
}

// 查看用户详情
function viewDetail(row) {
  router.push(`/user/${row.id}`)
}

// 禁用/启用用户
function toggleStatus(row) {
  const action = row.status === 1 ? '禁用' : '启用'
  ElMessageBox.confirm(
    `确定要${action}用户 ${row.name} 吗？`,
    '操作确认',
    {
      confirmButtonText: '确定',
      cancelButtonText: '取消',
      type: 'warning'
    }
  ).then(() => {
    row.status = row.status === 1 ? 0 : 1
    ElMessage.success(`已${action}`)
  }).catch(() => {})
}

// 搜索
function handleSearch() {
  pagination.current = 1
}

// 重置
function handleReset() {
  filters.keyword = ''
  filters.role = ''
  filters.status = ''
  pagination.current = 1
}

// 分页变化
function handlePageChange(page) {
  pagination.current = page
}

function handleSizeChange(size) {
  pagination.pageSize = size
  pagination.current = 1
}

// 加载数据
async function loadData() {
  loading.value = true
  try {
    const res = await getUserList()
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
  <div class="user-list-page animate-fade-in">
    <el-card shadow="never" class="main-card">
      <template #header>
        <div class="card-header">
          <div class="card-title">
            <h3>用户管理</h3>
            <el-tag type="info" size="small" effect="plain" class="count-tag">
              共 {{ filteredData.length }} 位用户
            </el-tag>
          </div>
          <div class="card-actions">
            <el-button>
              <el-icon><Download /></el-icon>
              导出
            </el-button>
          </div>
        </div>
      </template>

      <!-- 工具栏 -->
      <div class="toolbar">
        <div class="toolbar-filters">
          <el-input
            v-model="filters.keyword"
            placeholder="搜索用户名 / 手机号"
            clearable
            class="filter-input"
            @keyup.enter="handleSearch"
          >
            <template #prefix>
              <el-icon><Search /></el-icon>
            </template>
          </el-input>

          <el-select v-model="filters.role" placeholder="全部角色" clearable class="filter-select">
            <el-option
              v-for="item in ROLE_OPTIONS"
              :key="item.value"
              :label="item.label"
              :value="item.value"
            />
          </el-select>

          <el-select v-model="filters.status" placeholder="全部状态" clearable class="filter-select">
            <el-option label="正常" :value="1" />
            <el-option label="禁用" :value="0" />
          </el-select>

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
        class="user-table"
        :header-cell-style="{ background: '#f8f9fc', color: '#4a5160', fontWeight: '600', fontSize: '13px' }"
      >
        <el-table-column prop="id" label="ID" width="70" align="center">
          <template #default="{ row }">
            <span class="id-cell num">{{ row.id }}</span>
          </template>
        </el-table-column>

        <el-table-column label="用户信息" min-width="180">
          <template #default="{ row }">
            <div class="user-cell">
              <div class="user-avatar-wrapper">
                <el-avatar :size="40" class="user-avatar">
                  <span class="avatar-text">{{ row.name[0] }}</span>
                </el-avatar>
                <div class="avatar-status" :class="row.status === 1 ? 'online' : 'offline'"></div>
              </div>
              <div class="user-info">
                <div class="user-name">{{ row.name }}</div>
                <div class="user-phone">
                  <el-icon><Phone /></el-icon>
                  {{ row.phone }}
                </div>
              </div>
            </div>
          </template>
        </el-table-column>

        <el-table-column label="角色" width="110" align="center">
          <template #default="{ row }">
            <el-tag :type="getRoleType(row.role)" size="small" effect="light" class="role-tag">
              <el-icon class="role-icon"><component :is="getRoleIcon(row.role)" /></el-icon>
              {{ getRoleName(row.role) }}
            </el-tag>
          </template>
        </el-table-column>

        <el-table-column prop="orderCount" label="订单数" width="90" align="center">
          <template #default="{ row }">
            <span class="order-count num">{{ row.orderCount }}</span>
          </template>
        </el-table-column>

        <el-table-column label="余额" width="110" align="right">
          <template #default="{ row }">
            <span class="balance-amount num">¥{{ row.balance }}</span>
          </template>
        </el-table-column>

        <el-table-column label="状态" width="90" align="center">
          <template #default="{ row }">
            <div class="status-cell">
              <el-tag 
                :type="row.status === 1 ? 'success' : 'danger'" 
                size="small" 
                effect="light"
                class="status-tag"
              >
                <span class="status-dot" :class="row.status === 1 ? 'success' : 'danger'"></span>
                {{ row.status === 1 ? '正常' : '禁用' }}
              </el-tag>
            </div>
          </template>
        </el-table-column>

        <el-table-column prop="createTime" label="注册时间" width="120">
          <template #default="{ row }">
            <span class="time-cell">{{ row.createTime }}</span>
          </template>
        </el-table-column>

        <el-table-column prop="lastLogin" label="最后登录" width="140">
          <template #default="{ row }">
            <span class="time-cell">{{ row.lastLogin }}</span>
          </template>
        </el-table-column>

        <el-table-column label="操作" width="140" fixed="right" align="center">
          <template #default="{ row }">
            <div class="action-cell">
              <el-button type="primary" link @click="viewDetail(row)" class="action-btn">
                <el-icon><View /></el-icon>
                详情
              </el-button>
              <el-divider direction="vertical" />
              <el-button
                :type="row.status === 1 ? 'danger' : 'success'"
                link
                @click="toggleStatus(row)"
                class="action-btn"
              >
                <el-icon><component :is="row.status === 1 ? 'Lock' : 'Unlock'" /></el-icon>
                {{ row.status === 1 ? '禁用' : '启用' }}
              </el-button>
            </div>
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
          :page-sizes="[10, 20, 50]"
          :total="filteredData.length"
          layout="sizes, prev, pager, next, jumper"
          @current-change="handlePageChange"
          @size-change="handleSizeChange"
          :pager-count="5"
        />
      </div>
    </el-card>
  </div>
</template>

<style scoped>
.user-list-page {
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
  width: 240px;
}

.filter-select {
  width: 140px;
}

/* 表格优化 */
.user-table {
  border-radius: var(--radius-md);
  overflow: hidden;
}

.id-cell {
  font-size: 13px;
  color: var(--fc-text-3);
}

.user-cell {
  display: flex;
  align-items: center;
  gap: 14px;
}

.user-avatar-wrapper {
  position: relative;
  flex-shrink: 0;
}

.user-avatar {
  background: linear-gradient(135deg, var(--fc-teal-500) 0%, var(--fc-teal-600) 100%);
  border: 2px solid var(--fc-card);
  box-shadow: var(--shadow-sm);
}

.avatar-text {
  color: #fff;
  font-weight: 700;
  font-size: 16px;
}

.avatar-status {
  position: absolute;
  bottom: 2px;
  right: 2px;
  width: 10px;
  height: 10px;
  border-radius: 50%;
  border: 2px solid var(--fc-card);
}

.avatar-status.online {
  background: var(--fc-success);
  box-shadow: 0 0 6px rgba(22, 163, 74, 0.5);
}

.avatar-status.offline {
  background: var(--fc-text-3);
}

.user-info {
  display: flex;
  flex-direction: column;
  gap: 4px;
}

.user-name {
  font-size: 14px;
  font-weight: 600;
  color: var(--fc-text-1);
}

.user-phone {
  display: flex;
  align-items: center;
  gap: 4px;
  font-size: 12px;
  color: var(--fc-text-3);
}

.user-phone .el-icon {
  font-size: 12px;
}

.role-tag {
  display: inline-flex;
  align-items: center;
  gap: 6px;
  min-width: 64px;
  justify-content: center;
}

.role-icon {
  font-size: 12px;
}

.order-count {
  font-weight: 600;
  color: var(--fc-text-1);
}

.balance-amount {
  font-weight: 600;
  color: var(--fc-brand-600);
}

.status-cell {
  display: flex;
  justify-content: center;
}

.status-tag {
  display: inline-flex;
  align-items: center;
  gap: 6px;
  min-width: 56px;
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

.status-dot.danger {
  background: var(--fc-danger);
  box-shadow: 0 0 6px rgba(239, 68, 68, 0.4);
}

.time-cell {
  font-size: 13px;
  color: var(--fc-text-3);
}

.action-cell {
  display: flex;
  align-items: center;
  justify-content: center;
  gap: 4px;
}

.action-btn {
  font-size: 13px;
  display: inline-flex;
  align-items: center;
  gap: 4px;
}

.action-btn .el-icon {
  font-size: 14px;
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
    width: 200px;
  }
  
  .toolbar-filters {
    gap: 8px;
  }
}
</style>
