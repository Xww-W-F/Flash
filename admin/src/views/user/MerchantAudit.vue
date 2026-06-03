<script setup>
import { ref, onMounted } from 'vue'
import { ElMessage, ElMessageBox } from 'element-plus'
import { getMerchantAuditList } from '@/api/service'

const tableData = ref([])
const loading = ref(false)

// 抽屉状态
const drawerVisible = ref(false)
const currentMerchant = ref(null)
const auditRemark = ref('')

function openDrawer(row) {
  currentMerchant.value = row
  auditRemark.value = ''
  drawerVisible.value = true
}

function closeDrawer() {
  drawerVisible.value = false
  currentMerchant.value = null
}

function handleAudit(action) {
  if (action === 'reject' && !auditRemark.value.trim()) {
    ElMessage.warning('拒绝时必须填写审核备注')
    return
  }

  const actionText = action === 'approve' ? '通过' : '拒绝'
  const name = currentMerchant.value.name

  ElMessageBox.confirm(
    `确定要${actionText}商家 ${name} 的入驻申请吗？`,
    '审核确认',
    {
      confirmButtonText: '确定',
      cancelButtonText: '取消',
      type: action === 'approve' ? 'success' : 'warning'
    }
  ).then(() => {
    const index = tableData.value.findIndex(item => item.id === currentMerchant.value.id)
    if (index > -1) {
      tableData.value.splice(index, 1)
    }
    ElMessage.success(`已${actionText} ${name} 的入驻申请`)
    closeDrawer()
  }).catch(() => {})
}

// 加载数据
async function loadData() {
  loading.value = true
  try {
    const res = await getMerchantAuditList()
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
  <div class="merchant-audit-page animate-fade-in">
    <el-card shadow="never">
      <el-table :data="tableData" v-loading="loading" stripe>
        <el-table-column label="商家名称" min-width="150">
          <template #default="{ row }">
            <div class="merchant-cell">
              <el-avatar :size="32" class="merchant-avatar" shape="square">
                <el-icon><Shop /></el-icon>
              </el-avatar>
              <div>
                <div class="merchant-name">{{ row.name }}</div>
                <div class="merchant-contact">{{ row.contact }}</div>
              </div>
            </div>
          </template>
        </el-table-column>

        <el-table-column prop="phone" label="联系电话" width="130" />
        <el-table-column prop="submitTime" label="提交时间" width="160" />

        <el-table-column label="状态" width="100">
          <template #default>
            <el-tag type="primary" size="small">待审核</el-tag>
          </template>
        </el-table-column>

        <el-table-column label="操作" width="120" align="right">
          <template #default="{ row }">
            <el-button type="primary" @click="openDrawer(row)">
              <el-icon><View /></el-icon>
              查看资质
            </el-button>
          </template>
        </el-table-column>
      </el-table>

      <el-empty v-if="tableData.length === 0" description="暂无待审核的商家申请" />
    </el-card>

    <!-- 审核抽屉 -->
    <el-drawer
      v-model="drawerVisible"
      title="商家审核"
      size="480px"
      :close-on-click-modal="false"
    >
      <template v-if="currentMerchant">
        <div class="drawer-section">
          <div class="section-title">商家信息</div>
          <div class="info-row">
            <span class="info-label">商家名称</span>
            <span class="info-value">{{ currentMerchant.name }}</span>
          </div>
          <div class="info-row">
            <span class="info-label">联系人</span>
            <span class="info-value">{{ currentMerchant.contact }}</span>
          </div>
          <div class="info-row">
            <span class="info-label">联系电话</span>
            <span class="info-value">{{ currentMerchant.phone }}</span>
          </div>
          <div class="info-row">
            <span class="info-label">申请时间</span>
            <span class="info-value">{{ currentMerchant.submitTime }}</span>
          </div>
        </div>

        <div class="drawer-section">
          <div class="section-title">资质文件</div>
          <div class="docs-grid">
            <div class="doc-card">
              <div class="doc-preview">
                <el-icon :size="32" color="var(--fc-text-3)"><Document /></el-icon>
              </div>
              <div class="doc-label">营业执照</div>
            </div>
            <div class="doc-card">
              <div class="doc-preview">
                <el-icon :size="32" color="var(--fc-text-3)"><Document /></el-icon>
              </div>
              <div class="doc-label">食品经营许可证</div>
            </div>
            <div class="doc-card">
              <div class="doc-preview">
                <el-icon :size="32" color="var(--fc-text-3)"><Picture /></el-icon>
              </div>
              <div class="doc-label">门店照片</div>
            </div>
          </div>
        </div>

        <div class="drawer-section">
          <div class="section-title">审核备注</div>
          <el-input
            v-model="auditRemark"
            type="textarea"
            :rows="4"
            placeholder="拒绝时必填"
          />
        </div>
      </template>

      <template #footer>
        <div class="drawer-footer">
          <el-button type="success" size="large" style="flex: 1" @click="handleAudit('approve')">
            <el-icon><Check /></el-icon> 通过
          </el-button>
          <el-button type="danger" size="large" style="flex: 1" @click="handleAudit('reject')">
            <el-icon><Close /></el-icon> 拒绝
          </el-button>
        </div>
      </template>
    </el-drawer>
  </div>
</template>

<style scoped>
.merchant-cell {
  display: flex;
  align-items: center;
  gap: 10px;
}

.merchant-avatar {
  background: linear-gradient(135deg, var(--fc-brand-400), var(--fc-brand-600));
  color: #fff;
  flex-shrink: 0;
}

.merchant-name {
  font-size: 14px;
  font-weight: 600;
  color: var(--fc-text-1);
}

.merchant-contact {
  font-size: 12px;
  color: var(--fc-text-3);
}

.drawer-section {
  margin-bottom: 24px;
}

.section-title {
  font-size: 12px;
  letter-spacing: 1px;
  color: var(--fc-text-3);
  font-weight: 700;
  text-transform: uppercase;
  margin-bottom: 14px;
}

.info-row {
  display: flex;
  justify-content: space-between;
  padding: 12px 0;
  border-bottom: 1px dashed var(--fc-border);
  font-size: 14px;
}

.info-label {
  color: var(--fc-text-3);
}

.info-value {
  font-weight: 600;
  color: var(--fc-text-1);
}

.docs-grid {
  display: grid;
  grid-template-columns: 1fr 1fr;
  gap: 14px;
}

.doc-card {
  border-radius: 12px;
  overflow: hidden;
  border: 1px solid var(--fc-border);
  background: var(--fc-fill);
  cursor: pointer;
}

.doc-preview {
  height: 100px;
  display: grid;
  place-items: center;
  background: repeating-linear-gradient(45deg, #eef1f6, #eef1f6 10px, #e7ebf2 10px, #e7ebf2 20px);
}

.doc-label {
  padding: 10px 12px;
  font-size: 12px;
  color: var(--fc-text-2);
  font-weight: 600;
  background: #fff;
  border-top: 1px solid var(--fc-border);
}

.drawer-footer {
  display: flex;
  gap: 12px;
}
</style>
