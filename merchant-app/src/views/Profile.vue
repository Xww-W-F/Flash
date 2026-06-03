<script setup>
import { ref, reactive, onMounted } from 'vue'
import { ElMessage } from 'element-plus'
import { getMerchantInfo, updateMerchantInfo } from '@/api/service'

const loading = ref(false)
const saving = ref(false)
const formRef = ref(null)

const form = reactive({
  shopName: '',
  shopAddress: '',
  lat: '',
  lng: '',
  phone: '',
  businessHours: '08:00-22:00',
  businessLicense: '',
  foodLicense: '',
  description: ''
})

const rules = {
  shopName: [{ required: true, message: '请输入店铺名称', trigger: 'blur' }],
  shopAddress: [{ required: true, message: '请输入店铺地址', trigger: 'blur' }],
  phone: [{ required: true, message: '请输入联系电话', trigger: 'blur' }]
}

onMounted(() => {
  loadMerchantInfo()
})

async function loadMerchantInfo() {
  loading.value = true
  try {
    const info = await getMerchantInfo()
    Object.assign(form, info)
  } catch (e) {
    // 使用默认数据
    form.shopName = '示例商家'
    form.shopAddress = '校园商业街1号'
    form.phone = '13800138000'
    form.businessHours = '08:00-22:00'
  } finally {
    loading.value = false
  }
}

async function handleSave() {
  try {
    await formRef.value.validate()
    saving.value = true
    await updateMerchantInfo(form)
    ElMessage.success('保存成功')
  } catch (e) {
    if (e !== false) {
      ElMessage.error('保存失败')
    }
  } finally {
    saving.value = false
  }
}
</script>

<template>
  <div class="profile-page" v-loading="loading">
    <div class="page-header">
      <h2>店铺设置</h2>
    </div>

    <div class="form-card">
      <el-form ref="formRef" :model="form" :rules="rules" label-width="100px">
        <el-form-item label="店铺名称" prop="shopName">
          <el-input v-model="form.shopName" placeholder="请输入店铺名称" />
        </el-form-item>

        <el-form-item label="店铺地址" prop="shopAddress">
          <el-input v-model="form.shopAddress" placeholder="请输入店铺地址" />
        </el-form-item>

        <el-form-item label="联系电话" prop="phone">
          <el-input v-model="form.phone" placeholder="请输入联系电话" />
        </el-form-item>

        <el-form-item label="营业时间">
          <el-input v-model="form.businessHours" placeholder="如：08:00-22:00" />
        </el-form-item>

        <el-form-item label="店铺简介">
          <el-input v-model="form.description" type="textarea" :rows="4" 
                    placeholder="介绍一下您的店铺..." />
        </el-form-item>

        <el-form-item label="营业执照">
          <el-upload
            action="/api/upload"
            :limit="1"
            accept="image/*"
          >
            <el-button>
              <el-icon><Upload /></el-icon>
              上传营业执照
            </el-button>
          </el-upload>
        </el-form-item>

        <el-form-item label="食品许可">
          <el-upload
            action="/api/upload"
            :limit="1"
            accept="image/*"
          >
            <el-button>
              <el-icon><Upload /></el-icon>
              上传食品经营许可证
            </el-button>
          </el-upload>
        </el-form-item>

        <el-form-item>
          <el-button type="primary" size="large" :loading="saving" @click="handleSave">
            保存设置
          </el-button>
        </el-form-item>
      </el-form>
    </div>
  </div>
</template>

<style scoped>
.profile-page {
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

.form-card {
  background: #fff;
  border-radius: 12px;
  padding: 30px;
  max-width: 800px;
  box-shadow: 0 2px 8px rgba(0,0,0,0.04);
}
</style>
