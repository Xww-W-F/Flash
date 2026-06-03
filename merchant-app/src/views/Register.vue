<script setup>
import { ref, reactive } from 'vue'
import { useRouter } from 'vue-router'
import { ElMessage } from 'element-plus'
import { merchantRegister, submitCertification } from '@/api/service'

const router = useRouter()
const loading = ref(false)
const step = ref(1)
const formRef = ref(null)

const form = reactive({
  phone: '',
  password: '',
  confirmPassword: '',
  code: '',
  shopName: '',
  shopAddress: '',
  lat: '',
  lng: '',
  businessHours: '08:00-22:00',
  contactPhone: '',
  businessLicense: '',
  foodLicense: ''
})

const rules = {
  phone: [
    { required: true, message: '请输入手机号', trigger: 'blur' },
    { pattern: /^1[3-9]\d{9}$/, message: '手机号格式不正确', trigger: 'blur' }
  ],
  password: [
    { required: true, message: '请输入密码', trigger: 'blur' },
    { min: 6, message: '密码长度不少于6位', trigger: 'blur' }
  ],
  confirmPassword: [
    { required: true, message: '请确认密码', trigger: 'blur' },
    {
      validator: (rule, value, callback) => {
        if (value !== form.password) {
          callback(new Error('两次输入的密码不一致'))
        } else {
          callback()
        }
      },
      trigger: 'blur'
    }
  ],
  code: [
    { required: true, message: '请输入验证码', trigger: 'blur' }
  ],
  shopName: [
    { required: true, message: '请输入店铺名称', trigger: 'blur' }
  ],
  shopAddress: [
    { required: true, message: '请输入店铺地址', trigger: 'blur' }
  ],
  contactPhone: [
    { required: true, message: '请输入联系电话', trigger: 'blur' }
  ]
}

const codeLoading = ref(false)
const countdown = ref(0)
let timer = null

function handleGetCode() {
  if (!form.phone || !/^1[3-9]\d{9}$/.test(form.phone)) {
    ElMessage.warning('请先输入正确的手机号')
    return
  }
  codeLoading.value = true
  setTimeout(() => {
    codeLoading.value = false
    countdown.value = 60
    timer = setInterval(() => {
      countdown.value--
      if (countdown.value <= 0) {
        clearInterval(timer)
      }
    }, 1000)
    ElMessage.success('验证码已发送')
  }, 1000)
}

async function handleNextStep() {
  try {
    await formRef.value.validate()
    step.value = 2
  } catch (e) {
    // 验证失败
  }
}

async function handleRegister() {
  try {
    loading.value = true
    await merchantRegister({
      phone: form.phone,
      password: form.password,
      code: form.code,
      shopName: form.shopName,
      shopAddress: form.shopAddress,
      businessHours: form.businessHours,
      contactPhone: form.contactPhone
    })
    ElMessage.success('注册成功，请等待审核')
    router.push('/login')
  } catch (e) {
    ElMessage.error('注册失败')
  } finally {
    loading.value = false
  }
}
</script>

<template>
  <div class="register-page">
    <div class="register-card">
      <div class="register-header">
        <el-icon :size="48" color="#3B82F6"><Shop /></el-icon>
        <h2>商家入驻</h2>
        <p>加入闪送校园，拓展您的生意</p>
      </div>

      <!-- 步骤条 -->
      <el-steps :active="step" finish-status="success" class="steps">
        <el-step title="账号信息" />
        <el-step title="店铺信息" />
      </el-steps>

      <el-form ref="formRef" :model="form" :rules="rules" class="register-form">
        <!-- 第一步：账号信息 -->
        <template v-if="step === 1">
          <el-form-item prop="phone">
            <el-input v-model="form.phone" placeholder="请输入手机号" size="large">
              <template #prefix>
                <el-icon><Iphone /></el-icon>
              </template>
            </el-input>
          </el-form-item>

          <el-form-item prop="code">
            <div class="code-row">
              <el-input v-model="form.code" placeholder="请输入验证码" size="large">
                <template #prefix>
                  <el-icon><Message /></el-icon>
                </template>
              </el-input>
              <el-button size="large" :disabled="countdown > 0" :loading="codeLoading" 
                         @click="handleGetCode">
                {{ countdown > 0 ? `${countdown}s` : '获取验证码' }}
              </el-button>
            </div>
          </el-form-item>

          <el-form-item prop="password">
            <el-input v-model="form.password" type="password" placeholder="请设置密码" 
                      size="large" show-password>
              <template #prefix>
                <el-icon><Lock /></el-icon>
              </template>
            </el-input>
          </el-form-item>

          <el-form-item prop="confirmPassword">
            <el-input v-model="form.confirmPassword" type="password" placeholder="请确认密码" 
                      size="large" show-password>
              <template #prefix>
                <el-icon><Lock /></el-icon>
              </template>
            </el-input>
          </el-form-item>

          <el-button type="primary" size="large" class="submit-btn" @click="handleNextStep">
            下一步
          </el-button>
        </template>

        <!-- 第二步：店铺信息 -->
        <template v-if="step === 2">
          <el-form-item prop="shopName">
            <el-input v-model="form.shopName" placeholder="请输入店铺名称" size="large">
              <template #prefix>
                <el-icon><Shop /></el-icon>
              </template>
            </el-input>
          </el-form-item>

          <el-form-item prop="shopAddress">
            <el-input v-model="form.shopAddress" placeholder="请输入店铺地址" size="large">
              <template #prefix>
                <el-icon><Location /></el-icon>
              </template>
            </el-input>
          </el-form-item>

          <el-form-item label="营业时间">
            <el-input v-model="form.businessHours" placeholder="如：08:00-22:00" size="large">
              <template #prefix>
                <el-icon><Clock /></el-icon>
              </template>
            </el-input>
          </el-form-item>

          <el-form-item prop="contactPhone">
            <el-input v-model="form.contactPhone" placeholder="请输入联系电话" size="large">
              <template #prefix>
                <el-icon><Phone /></el-icon>
              </template>
            </el-input>
          </el-form-item>

          <el-form-item label="营业执照">
            <el-upload
              action="/api/upload"
              :limit="1"
              accept="image/*"
            >
              <el-button size="large">
                <el-icon><Upload /></el-icon>
                上传营业执照
              </el-button>
            </el-upload>
          </el-form-item>

          <div class="btn-group">
            <el-button size="large" @click="step = 1">上一步</el-button>
            <el-button type="primary" size="large" :loading="loading" @click="handleRegister">
              提交注册
            </el-button>
          </div>
        </template>
      </el-form>

      <div class="register-footer">
        <span>已有账号？</span>
        <el-button text type="primary" @click="router.push('/login')">立即登录</el-button>
      </div>
    </div>
  </div>
</template>

<style scoped>
.register-page {
  min-height: 100vh;
  display: flex;
  align-items: center;
  justify-content: center;
  background: linear-gradient(135deg, #1E3A5F 0%, #2D5F8B 100%);
  padding: 20px;
}

.register-card {
  background: #fff;
  border-radius: 16px;
  padding: 40px;
  width: 500px;
  box-shadow: 0 20px 60px rgba(0,0,0,0.3);
}

.register-header {
  text-align: center;
  margin-bottom: 24px;
}

.register-header h2 {
  font-size: 24px;
  color: #1E293B;
  margin: 12px 0 8px;
}

.register-header p {
  color: #6B7280;
  font-size: 14px;
}

.steps {
  margin-bottom: 32px;
}

.register-form {
  margin-bottom: 20px;
}

.code-row {
  display: flex;
  gap: 12px;
  width: 100%;
}

.code-row .el-input {
  flex: 1;
}

.submit-btn {
  width: 100%;
  height: 44px;
  font-size: 16px;
}

.btn-group {
  display: flex;
  gap: 12px;
}

.btn-group .el-button {
  flex: 1;
  height: 44px;
  font-size: 16px;
}

.register-footer {
  text-align: center;
  color: #6B7280;
  font-size: 14px;
}
</style>
