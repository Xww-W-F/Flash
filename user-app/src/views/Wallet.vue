<script setup>
import { ref, onMounted } from 'vue'
import { useRouter } from 'vue-router'
import { ElMessage, ElMessageBox } from 'element-plus'
import { getWalletInfo, recharge, withdraw, getTransactionList } from '@/api/service'

const router = useRouter()
const loading = ref(false)
const walletInfo = ref(null)
const transactions = ref([])
const showRecharge = ref(false)
const showWithdraw = ref(false)
const rechargeForm = ref({ amount: '' })
const withdrawForm = ref({ amount: '', account: '' })

onMounted(() => {
  loadWalletInfo()
  loadTransactions()
})

async function loadWalletInfo() {
  loading.value = true
  try {
    walletInfo.value = await getWalletInfo()
  } catch (e) {
    ElMessage.error('获取钱包信息失败')
  } finally {
    loading.value = false
  }
}

async function loadTransactions() {
  try {
    transactions.value = await getTransactionList({ page: 1, size: 20 })
  } catch (e) {
    console.error('获取交易记录失败', e)
  }
}

function formatAmount(amount) {
  return amount ? amount.toFixed(2) : '0.00'
}

function formatTime(time) {
  if (!time) return '-'
  return new Date(time).toLocaleString('zh-CN')
}

function getTransactionType(type) {
  const typeMap = {
    1: { text: '充值', color: '#10B981' },
    2: { text: '提现', color: '#F56C6C' },
    3: { text: '支付', color: '#F56C6C' },
    4: { text: '退款', color: '#10B981' },
    5: { text: '收入', color: '#10B981' }
  }
  return typeMap[type] || { text: '其他', color: '#999' }
}

async function handleRecharge() {
  const amount = parseFloat(rechargeForm.value.amount)
  if (!amount || amount <= 0) {
    ElMessage.warning('请输入有效的充值金额')
    return
  }
  if (amount > 10000) {
    ElMessage.warning('单次充值不能超过10000元')
    return
  }
  try {
    await ElMessageBox.confirm(`确认充值 ¥${amount.toFixed(2)} 吗？`, '充值确认', {
      confirmButtonText: '确认充值',
      cancelButtonText: '取消'
    })
    await recharge({ amount })
    ElMessage.success('充值成功')
    showRecharge.value = false
    rechargeForm.value.amount = ''
    loadWalletInfo()
    loadTransactions()
  } catch (e) {
    if (e !== 'cancel') {
      ElMessage.error('充值失败')
    }
  }
}

async function handleWithdraw() {
  const amount = parseFloat(withdrawForm.value.amount)
  if (!amount || amount <= 0) {
    ElMessage.warning('请输入有效的提现金额')
    return
  }
  if (amount > (walletInfo.value?.balance || 0)) {
    ElMessage.warning('提现金额不能超过余额')
    return
  }
  if (!withdrawForm.value.account) {
    ElMessage.warning('请输入提现账户')
    return
  }
  try {
    await ElMessageBox.confirm(`确认提现 ¥${amount.toFixed(2)} 到 ${withdrawForm.value.account} 吗？`, '提现确认', {
      confirmButtonText: '确认提现',
      cancelButtonText: '取消'
    })
    await withdraw({ amount, account: withdrawForm.value.account })
    ElMessage.success('提现申请已提交')
    showWithdraw.value = false
    withdrawForm.value = { amount: '', account: '' }
    loadWalletInfo()
    loadTransactions()
  } catch (e) {
    if (e !== 'cancel') {
      ElMessage.error('提现失败')
    }
  }
}

const quickAmounts = [50, 100, 200, 500]
function selectQuickAmount(amount) {
  rechargeForm.value.amount = amount.toString()
}
</script>

<template>
  <div class="wallet-page" v-loading="loading">
    <div class="page-header">
      <el-button text @click="router.back()">
        <el-icon><ArrowLeft /></el-icon>
      </el-button>
      <span class="title">我的钱包</span>
    </div>

    <template v-if="walletInfo">
      <!-- 余额卡片 -->
      <div class="balance-card">
        <div class="balance-header">
          <span class="label">账户余额</span>
          <el-icon><QuestionFilled /></el-icon>
        </div>
        <div class="balance-amount">
          <span class="currency">¥</span>
          <span class="amount">{{ formatAmount(walletInfo.balance) }}</span>
        </div>
        <div class="balance-actions">
          <el-button type="primary" @click="showRecharge = true">
            <el-icon><Plus /></el-icon>
            充值
          </el-button>
          <el-button plain @click="showWithdraw = true">
            <el-icon><Minus /></el-icon>
            提现
          </el-button>
        </div>
      </div>

      <!-- 资产统计 -->
      <div class="stats-section">
        <div class="stat-item">
          <p class="stat-value">¥{{ formatAmount(walletInfo.totalIncome) }}</p>
          <p class="stat-label">累计收入</p>
        </div>
        <div class="stat-item">
          <p class="stat-value">¥{{ formatAmount(walletInfo.totalExpense) }}</p>
          <p class="stat-label">累计支出</p>
        </div>
        <div class="stat-item">
          <p class="stat-value">¥{{ formatAmount(walletInfo.frozenAmount) }}</p>
          <p class="stat-label">冻结金额</p>
        </div>
      </div>

      <!-- 交易记录 -->
      <div class="transaction-section">
        <div class="section-header">
          <h4>交易记录</h4>
          <el-button text type="primary">查看全部</el-button>
        </div>
        
        <div v-if="transactions.length === 0" class="empty-tip">
          <el-icon :size="48"><Document /></el-icon>
          <p>暂无交易记录</p>
        </div>

        <div v-else class="transaction-list">
          <div class="transaction-item" v-for="item in transactions" :key="item.id">
            <div class="transaction-info">
              <div class="transaction-icon" :style="{ background: getTransactionType(item.type).color }">
                <el-icon v-if="item.type === 1 || item.type === 5"><Plus /></el-icon>
                <el-icon v-else><Minus /></el-icon>
              </div>
              <div class="transaction-detail">
                <p class="transaction-title">{{ getTransactionType(item.type).text }}</p>
                <p class="transaction-desc">{{ item.remark || '交易' }}</p>
                <p class="transaction-time">{{ formatTime(item.createTime) }}</p>
              </div>
            </div>
            <div class="transaction-amount" :class="{ 
              'income': item.type === 1 || item.type === 4 || item.type === 5,
              'expense': item.type === 2 || item.type === 3 
            }">
              {{ item.type === 2 || item.type === 3 ? '-' : '+' }}¥{{ formatAmount(item.amount) }}
            </div>
          </div>
        </div>
      </div>
    </template>

    <!-- 充值弹窗 -->
    <el-dialog v-model="showRecharge" title="余额充值" width="90%">
      <div class="dialog-content">
        <p class="dialog-tip">请输入充值金额</p>
        <div class="quick-amounts">
          <el-button v-for="amount in quickAmounts" :key="amount"
                     :type="rechargeForm.amount == amount ? 'primary' : ''"
                     @click="selectQuickAmount(amount)">
            ¥{{ amount }}
          </el-button>
        </div>
        <el-input v-model="rechargeForm.amount" type="number" placeholder="其他金额"
                  class="amount-input">
          <template #prefix>¥</template>
        </el-input>
      </div>
      <template #footer>
        <el-button @click="showRecharge = false">取消</el-button>
        <el-button type="primary" @click="handleRecharge">确认充值</el-button>
      </template>
    </el-dialog>

    <!-- 提现弹窗 -->
    <el-dialog v-model="showWithdraw" title="余额提现" width="90%">
      <div class="dialog-content">
        <p class="dialog-tip">可提现余额：¥{{ formatAmount(walletInfo?.balance) }}</p>
        <el-form :model="withdrawForm" label-position="top">
          <el-form-item label="提现金额">
            <el-input v-model="withdrawForm.amount" type="number" placeholder="请输入提现金额">
              <template #prefix>¥</template>
            </el-input>
          </el-form-item>
          <el-form-item label="提现账户">
            <el-input v-model="withdrawForm.account" placeholder="请输入支付宝/银行卡号" />
          </el-form-item>
        </el-form>
      </div>
      <template #footer>
        <el-button @click="showWithdraw = false">取消</el-button>
        <el-button type="primary" @click="handleWithdraw">确认提现</el-button>
      </template>
    </el-dialog>
  </div>
</template>

<style scoped>
.wallet-page {
  min-height: 100vh;
  background: #f5f7fa;
  padding-bottom: 20px;
}

.page-header {
  background: #fff;
  padding: 16px;
  display: flex;
  align-items: center;
  gap: 12px;
  position: sticky;
  top: 0;
  z-index: 10;
  box-shadow: 0 2px 8px rgba(0,0,0,0.06);
}

.page-header .title {
  font-size: 18px;
  font-weight: 600;
}

.balance-card {
  background: linear-gradient(135deg, #FF7A1A, #FF9A4A);
  margin: 16px;
  border-radius: 16px;
  padding: 24px;
  color: white;
}

.balance-header {
  display: flex;
  align-items: center;
  gap: 8px;
  opacity: 0.9;
  font-size: 14px;
}

.balance-amount {
  margin: 20px 0;
}

.balance-amount .currency {
  font-size: 24px;
  vertical-align: top;
}

.balance-amount .amount {
  font-size: 40px;
  font-weight: 700;
}

.balance-actions {
  display: flex;
  gap: 12px;
}

.balance-actions .el-button {
  flex: 1;
  height: 44px;
  font-size: 16px;
}

.balance-actions .el-button--default {
  background: rgba(255,255,255,0.2);
  border-color: rgba(255,255,255,0.3);
  color: white;
}

.stats-section {
  background: #fff;
  margin: 0 16px 16px;
  border-radius: 12px;
  padding: 20px;
  display: flex;
  justify-content: space-around;
  box-shadow: 0 2px 8px rgba(0,0,0,0.04);
}

.stat-item {
  text-align: center;
}

.stat-value {
  font-size: 18px;
  font-weight: 600;
  color: #333;
  margin-bottom: 4px;
}

.stat-label {
  font-size: 12px;
  color: #999;
}

.transaction-section {
  background: #fff;
  margin: 0 16px;
  border-radius: 12px;
  padding: 16px;
  box-shadow: 0 2px 8px rgba(0,0,0,0.04);
}

.section-header {
  display: flex;
  justify-content: space-between;
  align-items: center;
  margin-bottom: 16px;
}

.section-header h4 {
  font-size: 16px;
  font-weight: 600;
}

.empty-tip {
  text-align: center;
  padding: 40px 0;
  color: #999;
}

.empty-tip p {
  margin-top: 12px;
}

.transaction-list {
  max-height: 400px;
  overflow-y: auto;
}

.transaction-item {
  display: flex;
  justify-content: space-between;
  align-items: center;
  padding: 12px 0;
}

.transaction-item:not(:last-child) {
  border-bottom: 1px solid #f0f0f0;
}

.transaction-info {
  display: flex;
  align-items: center;
  gap: 12px;
}

.transaction-icon {
  width: 36px;
  height: 36px;
  border-radius: 50%;
  display: flex;
  align-items: center;
  justify-content: center;
  color: white;
  font-size: 16px;
}

.transaction-title {
  font-size: 14px;
  color: #333;
  margin-bottom: 2px;
}

.transaction-desc {
  font-size: 12px;
  color: #999;
}

.transaction-time {
  font-size: 11px;
  color: #bbb;
  margin-top: 2px;
}

.transaction-amount {
  font-size: 16px;
  font-weight: 600;
}

.transaction-amount.income {
  color: #10B981;
}

.transaction-amount.expense {
  color: #F56C6C;
}

.dialog-content {
  padding: 10px 0;
}

.dialog-tip {
  color: #666;
  margin-bottom: 16px;
}

.quick-amounts {
  display: flex;
  gap: 10px;
  margin-bottom: 16px;
}

.quick-amounts .el-button {
  flex: 1;
}

.amount-input {
  font-size: 18px;
}
</style>
