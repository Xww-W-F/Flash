<script setup>
import { ref, reactive } from 'vue'
import { useRouter } from 'vue-router'
import { ElMessage } from 'element-plus'
import { createOrder, batchCreateOrders } from '@/api/service'

const router = useRouter()
const loading = ref(false)
const createType = ref('single')
const formRef = ref(null)

// 单个创建表单
const form = reactive({
  deliveryType: 1,
  pickupAddress: '',
  pickupLat: '',
  pickupLng: '',
  pickupContact: '',
  pickupPhone: '',
  deliveryAddress: '',
  deliveryLat: '',
  deliveryLng: '',
  deliveryContact: '',
  deliveryPhone: '',
  itemDesc: '',
  weight: 0,
  remark: ''
})

const rules = {
  deliveryType: [{ required: true, message: '请选择配送类型', trigger: 'change' }],
  pickupAddress: [{ required: true, message: '请输入取货地址', trigger: 'blur' }],
  deliveryAddress: [{ required: true, message: '请输入收货地址', trigger: 'blur' }]
}

// 批量创建
const batchFile = ref(null)
const batchData = ref([])

const deliveryTypes = [
  { value: 1, label: '外卖配送' },
  { value: 2, label: '快递代取' },
  { value: 3, label: '文件送达' },
  { value: 4, label: '物品配送' }
]

async function handleCreate() {
  try {
    await formRef.value.validate()
    loading.value = true
    await createOrder(form)
    ElMessage.success('订单创建成功')
    router.push('/orders')
  } catch (e) {
    if (e !== false) {
      ElMessage.error('创建订单失败')
    }
  } finally {
    loading.value = false
  }
}

function handleFileChange(file) {
  batchFile.value = file.raw
  // 解析CSV/Excel文件
  parseBatchFile(file.raw)
}

function parseBatchFile(file) {
  // 简单模拟解析
  batchData.value = [
    { pickupAddress: '食堂一楼', deliveryAddress: '3号宿舍楼', itemDesc: '外卖' },
    { pickupAddress: '菜鸟驿站', deliveryAddress: '5号宿舍楼', itemDesc: '快递' }
  ]
  ElMessage.success(`已解析 ${batchData.value.length} 条订单`)
}

async function handleBatchCreate() {
  if (batchData.value.length === 0) {
    ElMessage.warning('请先上传订单文件')
    return
  }
  try {
    loading.value = true
    await batchCreateOrders(batchData.value)
    ElMessage.success('批量创建成功')
    router.push('/orders')
  } catch (e) {
    ElMessage.error('批量创建失败')
  } finally {
    loading.value = false
  }
}

function downloadTemplate() {
  // 模拟下载模板
  ElMessage.info('模板下载中...')
}
</script>

<template>
  <div class="create-order-page">
    <div class="page-header">
      <h2>创建订单</h2>
    </div>

    <el-tabs v-model="createType" class="create-tabs">
      <!-- 单个创建 -->
      <el-tab-pane label="单个创建" name="single">
        <div class="form-card">
          <el-form ref="formRef" :model="form" :rules="rules" label-width="100px">
            <el-form-item label="配送类型" prop="deliveryType">
              <el-radio-group v-model="form.deliveryType">
                <el-radio-button v-for="item in deliveryTypes" :key="item.value" :value="item.value">
                  {{ item.label }}
                </el-radio-button>
              </el-radio-group>
            </el-form-item>

            <el-divider content-position="left">取货信息</el-divider>

            <el-form-item label="取货地址" prop="pickupAddress">
              <el-input v-model="form.pickupAddress" placeholder="请输入取货地址" />
            </el-form-item>
            <el-form-item label="联系人">
              <el-input v-model="form.pickupContact" placeholder="请输入联系人" />
            </el-form-item>
            <el-form-item label="联系电话">
              <el-input v-model="form.pickupPhone" placeholder="请输入联系电话" />
            </el-form-item>

            <el-divider content-position="left">收货信息</el-divider>

            <el-form-item label="收货地址" prop="deliveryAddress">
              <el-input v-model="form.deliveryAddress" placeholder="请输入收货地址" />
            </el-form-item>
            <el-form-item label="联系人">
              <el-input v-model="form.deliveryContact" placeholder="请输入联系人" />
            </el-form-item>
            <el-form-item label="联系电话">
              <el-input v-model="form.deliveryPhone" placeholder="请输入联系电话" />
            </el-form-item>

            <el-divider content-position="left">物品信息</el-divider>

            <el-form-item label="物品描述">
              <el-input v-model="form.itemDesc" type="textarea" :rows="3" placeholder="请描述物品信息" />
            </el-form-item>
            <el-form-item label="物品重量">
              <el-input-number v-model="form.weight" :min="0" :max="50" :precision="1" />
              <span class="unit">kg</span>
            </el-form-item>
            <el-form-item label="备注">
              <el-input v-model="form.remark" type="textarea" :rows="2" placeholder="其他备注信息" />
            </el-form-item>

            <el-form-item>
              <el-button type="primary" size="large" :loading="loading" @click="handleCreate">
                创建订单
              </el-button>
              <el-button size="large" @click="router.back()">取消</el-button>
            </el-form-item>
          </el-form>
        </div>
      </el-tab-pane>

      <!-- 批量创建 -->
      <el-tab-pane label="批量创建" name="batch">
        <div class="form-card">
          <div class="batch-section">
            <div class="upload-area">
              <el-upload
                drag
                :auto-upload="false"
                accept=".csv,.xlsx,.xls"
                :limit="1"
                :on-change="handleFileChange"
              >
                <el-icon :size="48"><Upload /></el-icon>
                <div class="upload-text">
                  <p>将文件拖到此处，或<em>点击上传</em></p>
                  <p class="upload-tip">支持 CSV、Excel 文件</p>
                </div>
              </el-upload>
              <el-button text type="primary" @click="downloadTemplate">
                下载导入模板
              </el-button>
            </div>

            <div class="batch-preview" v-if="batchData.length > 0">
              <h4>预览（{{ batchData.length }} 条订单）</h4>
              <el-table :data="batchData" border size="small" max-height="300">
                <el-table-column type="index" label="序号" width="60" />
                <el-table-column prop="pickupAddress" label="取货地址" />
                <el-table-column prop="deliveryAddress" label="收货地址" />
                <el-table-column prop="itemDesc" label="物品描述" />
              </el-table>
              <div class="batch-actions">
                <el-button type="primary" size="large" :loading="loading" @click="handleBatchCreate">
                  批量创建
                </el-button>
              </div>
            </div>
          </div>
        </div>
      </el-tab-pane>
    </el-tabs>
  </div>
</template>

<style scoped>
.create-order-page {
  padding: 0;
}

.page-header {
  margin-bottom: 20px;
}

.page-header h2 {
  font-size: 20px;
  font-weight: 600;
  color: #1E293B;
}

.create-tabs {
  background: #fff;
  border-radius: 12px;
  padding: 20px;
  box-shadow: 0 2px 8px rgba(0,0,0,0.04);
}

.form-card {
  max-width: 800px;
  margin: 0 auto;
  padding: 20px 0;
}

.unit {
  margin-left: 8px;
  color: #6B7280;
}

.batch-section {
  display: flex;
  flex-direction: column;
  gap: 24px;
}

.upload-area {
  display: flex;
  flex-direction: column;
  align-items: center;
  gap: 16px;
}

.upload-text {
  margin-top: 8px;
}

.upload-text em {
  color: #3B82F6;
  font-style: normal;
}

.upload-tip {
  font-size: 12px;
  color: #6B7280;
  margin-top: 4px;
}

.batch-preview h4 {
  font-size: 16px;
  font-weight: 600;
  color: #1E293B;
  margin-bottom: 12px;
}

.batch-actions {
  margin-top: 16px;
  text-align: center;
}
</style>
