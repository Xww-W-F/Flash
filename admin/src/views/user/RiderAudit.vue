<script setup>
import { ref, reactive, onMounted } from 'vue'
import { ElMessage, ElMessageBox } from 'element-plus'
import { getRiderAuditList } from '@/api/service'

// 表格数据
const tableData = ref([])
const loading = ref(false)

// 当前Tab
const activeTab = ref('pending')
const tabs = [
  { key: 'pending', label: '待审核', count: 8 },
  { key: 'approved', label: '已通过', count: 142 },
  { key: 'rejected', label: '已拒绝', count: 7 }
]

// 抽屉状态
const drawerVisible = ref(false)
const currentAudit = ref(null)
const auditRemark = ref('')

// 打开审核抽屉
function openDrawer(row) {
  currentAudit.value = row
  auditRemark.value = ''
  drawerVisible.value = true
}

// 关闭抽屉
function closeDrawer() {
  drawerVisible.value = false
  currentAudit.value = null
}

// 审核操作
function handleAudit(action) {
  if (action === 'reject' && !auditRemark.value.trim()) {
    ElMessage.warning('拒绝时必须填写审核备注')
    return
  }

  const actionText = action === 'approve' ? '通过' : '拒绝'
  const riderName = currentAudit.value.name

  ElMessageBox.confirm(
    `确定要${actionText} ${riderName} 的骑手申请吗？`,
    '审核确认',
    {
      confirmButtonText: '确定',
      cancelButtonText: '取消',
      type: action === 'approve' ? 'success' : 'warning'
    }
  ).then(() => {
    // 从列表中移除
    const index = tableData.value.findIndex(item => item.id === currentAudit.value.id)
    if (index > -1) {
      tableData.value.splice(index, 1)
    }

    ElMessage.success(`已${actionText} ${riderName} 的骑手申请`)
    closeDrawer()
  }).catch(() => {})
}

// 加载数据
async function loadData() {
  loading.value = true
  try {
    const res = await getRiderAuditList()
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
  <div class="rider-audit-page animate-fade-in">
    <el-card shadow="never">
      <!-- Tab 标签 -->
      <div class="audit-tabs">
        <div
          v-for="tab in tabs"
          :key="tab.key"
          class="audit-tab"
          :class="{ active: activeTab === tab.key }"
          @click="activeTab = tab.key"
        >
          <span class="tab-label">{{ tab.label }}</span>
          <span class="tab-count">{{ tab.count }}</span>
        </div>
      </div>

      <!-- 表格 -->
      <el-table :data="tableData" v-loading="loading" stripe style="width: 100%">
        <el-table-column label="申请人" min-width="150">
          <template #default="{ row }">
            <div class="user-cell">
              <el-avatar :size="32" class="user-avatar">{{ row.name[0] }}</el-avatar>
              <div>
                <div class="user-name">{{ row.name }}</div>
              </div>
            </div>
          </template>
        </el-table-column>

        <el-table-column prop="phone" label="手机号" width="130" />

        <el-table-column prop="idCard" label="身份证" width="160" />

        <el-table-column prop="submitTime" label="提交时间" width="160" />

        <el-table-column label="资料" width="100" align="center">
          <template #default="{ row }">
            <el-tag type="primary" size="small">待审核</el-tag>
          </template>
        </el-table-column>

        <el-table-column label="操作" width="120" align="right" fixed="right">
          <template #default="{ row }">
            <el-button type="primary" @click="openDrawer(row)">
              <el-icon><View /></el-icon>
              查看证件
            </el-button>
          </template>
        </el-table-column>
      </el-table>

      <!-- 空状态 -->
      <el-empty v-if="tableData.length === 0" description="暂无待审核的骑手申请" />
    </el-card>

    <!-- 审核抽屉 -->
    <el-drawer
      v-model="drawerVisible"
      title="骑手审核"
      size="480px"
      :close-on-click-modal="false"
    >
      <template v-if="currentAudit">
        <!-- 实名信息 -->
        <div class="drawer-section">
          <div class="section-title">实名信息</div>
          <div class="info-row">
            <span class="info-label">真实姓名</span>
            <span class="info-value">{{ currentAudit.name }}</span>
          </div>
          <div class="info-row">
            <span class="info-label">手机号</span>
            <span class="info-value">{{ currentAudit.phone }}</span>
          </div>
          <div class="info-row">
            <span class="info-label">身份证号</span>
            <span class="info-value">{{ currentAudit.idCard }}</span>
          </div>
          <div class="info-row">
            <span class="info-label">申请时间</span>
            <span class="info-value">{{ currentAudit.submitTime }}</span>
          </div>
        </div>

        <!-- 证件照片 -->
        <div class="drawer-section">
          <div class="section-title">证件照片（点击可放大）</div>
          <div class="docs-grid">
            <div class="doc-card">
              <div class="doc-preview">
                <el-icon :size="32" color="var(--fc-text-3)"><Picture /></el-icon>
              </div>
              <div class="doc-label">学生证</div>
            </div>
            <div class="doc-card">
              <div class="doc-preview">
                <el-icon :size="32" color="var(--fc-text-3)"><Picture /></el-icon>
              </div>
              <div class="doc-label">身份证 · 正面</div>
            </div>
            <div class="doc-card">
              <div class="doc-preview">
                <el-icon :size="32" color="var(--fc-text-3)"><Picture /></el-icon>
              </div>
              <div class="doc-label">身份证 · 反面</div>
            </div>
            <div class="doc-card">
              <div class="doc-preview" style="color: var(--fc-success)">
                <el-icon :size="32"><CircleCheck /></el-icon>
              </div>
              <div class="doc-label">人脸核验 · 已通过</div>
            </div>
          </div>
        </div>

        <!-- 审核备注 -->
        <div class="drawer-section">
          <div class="section-title">审核备注</div>
          <el-input
            v-model="auditRemark"
            type="textarea"
            :rows="4"
            placeholder="拒绝时必填，例：身份证照片模糊，请重新上传…"
          />
        </div>
      </template>

      <template #footer>
        <div class="drawer-footer">
          <el-button
            type="success"
            size="large"
            style="flex: 1"
            @click="handleAudit('approve')"
          >
            <el-icon><Check /></el-icon>
            通过
          </el-button>
          <el-button
            type="danger"
            size="large"
            style="flex: 1"
            @click="handleAudit('reject')"
          >
            <el-icon><Close /></el-icon>
            拒绝
          </el-button>
        </div>
      </template>
    </el-drawer>
  </div>
</template>

<style scoped>
.audit-tabs {
  display: flex;
  gap: 4px;
  margin-bottom: 18px;
  border-bottom: 1px solid var(--fc-border);
  padding-bottom: 0;
}

.audit-tab {
  padding: 12px 20px;
  font-size: 14px;
  font-weight: 600;
  color: var(--fc-text-3);
  cursor: pointer;
  position: relative;
  transition: color var(--transition-fast);
  display: flex;
  align-items: center;
  gap: 8px;
}

.audit-tab:hover {
  color: var(--fc-text-1);
}

.audit-tab.active {
  color: var(--fc-brand-600);
}

.audit-tab.active::after {
  content: "";
  position: absolute;
  left: 16px;
  right: 16px;
  bottom: -1px;
  height: 2.5px;
  background: var(--fc-brand-500);
  border-radius: 3px;
}

.tab-count {
  font-size: 12px;
  background: var(--fc-fill);
  padding: 2px 8px;
  border-radius: 12px;
  color: var(--fc-text-3);
}

.audit-tab.active .tab-count {
  background: var(--fc-brand-50);
  color: var(--fc-brand-600);
}

.user-cell {
  display: flex;
  align-items: center;
  gap: 10px;
}

.user-avatar {
  background: linear-gradient(135deg, var(--fc-teal-500), var(--fc-teal-600));
  color: #fff;
  font-weight: 700;
  font-size: 13px;
  flex-shrink: 0;
}

.user-name {
  font-size: 14px;
  font-weight: 600;
  color: var(--fc-text-1);
}

/* 抽屉样式 */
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
  transition: border-color var(--transition-fast);
}

.doc-card:hover {
  border-color: var(--fc-brand-400);
}

.doc-preview {
  height: 110px;
  display: grid;
  place-items: center;
  background: repeating-linear-gradient(
    45deg,
    #eef1f6,
    #eef1f6 10px,
    #e7ebf2 10px,
    #e7ebf2 20px
  );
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
