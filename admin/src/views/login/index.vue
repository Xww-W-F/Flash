<script setup>
import { ref, reactive } from 'vue'
import { useRouter } from 'vue-router'
import { ElMessage } from 'element-plus'
import { login } from '@/api/service'

const router = useRouter()
const loading = ref(false)
const loginFormRef = ref(null)
const rememberMe = ref(false)

const loginForm = reactive({
  username: '',
  password: ''
})

const rules = {
  username: [{ required: true, message: '请输入用户名', trigger: 'blur' }],
  password: [
    { required: true, message: '请输入密码', trigger: 'blur' },
    { min: 6, message: '密码长度不少于6位', trigger: 'blur' }
  ]
}

async function handleLogin() {
  try {
    await loginFormRef.value.validate()
  } catch {
    return
  }

  loading.value = true
  try {
    const res = await login({
      username: loginForm.username,
      password: loginForm.password
    })

    localStorage.setItem('admin_token', res.token)
    localStorage.setItem('admin_user', JSON.stringify(res.user))

    ElMessage.success('登录成功')
    router.push('/dashboard')
  } catch (e) {
    // 错误已在拦截器中处理
  } finally {
    loading.value = false
  }
}
</script>

<template>
  <div class="login-page">
    <!-- 动态背景 -->
    <div class="login-bg">
      <div class="bg-gradient"></div>
      <div class="bg-grid"></div>
      <div class="bg-orbs">
        <div class="orb orb-1"></div>
        <div class="orb orb-2"></div>
        <div class="orb orb-3"></div>
        <div class="orb orb-4"></div>
      </div>
      <div class="bg-particles">
        <div v-for="i in 20" :key="i" class="particle" :style="{ '--delay': `${Math.random() * 5}s`, '--x': `${Math.random() * 100}%`, '--y': `${Math.random() * 100}%` }"></div>
      </div>
    </div>

    <!-- 登录卡片 -->
    <div class="login-container">
      <!-- 左侧品牌区 -->
      <div class="login-brand-section">
        <div class="brand-content">
          <div class="brand-badge">
            <el-icon><Promotion /></el-icon>
            <span>校园即时配送平台</span>
          </div>
          <h1 class="brand-title">
            <span class="gradient-text">闪送校园</span>
            <br />
            <span class="brand-title-sub">FlashCampus</span>
          </h1>
          <p class="brand-desc">
            基于 AI 智能调度的校园即时配送管理平台
            <br />
            高效 · 智能 · 可靠
          </p>
          <div class="brand-features">
            <div class="feature-item">
              <div class="feature-icon">
                <el-icon><Cpu /></el-icon>
              </div>
              <div>
                <div class="feature-title">AI 智能派单</div>
                <div class="feature-desc">多因子决策，准点率提升 30%</div>
              </div>
            </div>
            <div class="feature-item">
              <div class="feature-icon teal">
                <el-icon><MapLocation /></el-icon>
              </div>
              <div>
                <div class="feature-title">实时位置追踪</div>
                <div class="feature-desc">高德地图精准定位，10s 刷新</div>
              </div>
            </div>
            <div class="feature-item">
              <div class="feature-icon purple">
                <el-icon><TrendCharts /></el-icon>
              </div>
              <div>
                <div class="feature-title">数据驾驶舱</div>
                <div class="feature-desc">全维度运营数据实时监控</div>
              </div>
            </div>
          </div>
        </div>
      </div>

      <!-- 右侧登录表单 -->
      <div class="login-form-section">
        <div class="login-card">
          <div class="login-header">
            <div class="login-logo">
              <svg viewBox="0 0 24 24" fill="none" stroke="#fff" stroke-width="2.2" stroke-linecap="round" stroke-linejoin="round">
                <path d="M13 2L3 14h7l-1 8 10-12h-7z"/>
              </svg>
            </div>
            <h2>欢迎回来</h2>
            <p>登录您的管理员账号</p>
          </div>

          <el-form
            ref="loginFormRef"
            :model="loginForm"
            :rules="rules"
            size="large"
            @keyup.enter="handleLogin"
          >
            <el-form-item prop="username">
              <el-input
                v-model="loginForm.username"
                placeholder="请输入用户名"
                prefix-icon="User"
              />
            </el-form-item>

            <el-form-item prop="password">
              <el-input
                v-model="loginForm.password"
                type="password"
                placeholder="请输入密码"
                prefix-icon="Lock"
                show-password
              />
            </el-form-item>

            <div class="login-options">
              <el-checkbox v-model="rememberMe">记住我</el-checkbox>
              <el-link type="primary" :underline="false">忘记密码？</el-link>
            </div>

            <el-form-item>
              <el-button
                type="primary"
                :loading="loading"
                class="login-btn"
                @click="handleLogin"
              >
                <span v-if="!loading">登 录</span>
                <span v-else>登录中...</span>
              </el-button>
            </el-form-item>
          </el-form>


        </div>
      </div>
    </div>
  </div>
</template>

<style scoped>
.login-page {
  width: 100vw;
  height: 100vh;
  display: flex;
  align-items: center;
  justify-content: center;
  position: relative;
  overflow: hidden;
  background: #0a0e17;
}

/* ===== 动态背景 ===== */
.login-bg {
  position: absolute;
  inset: 0;
  overflow: hidden;
}

.bg-gradient {
  position: absolute;
  inset: 0;
  background: 
    radial-gradient(ellipse 80% 50% at 50% -20%, rgba(255, 122, 26, 0.15) 0%, transparent 50%),
    radial-gradient(ellipse 60% 40% at 80% 50%, rgba(17, 181, 164, 0.1) 0%, transparent 50%),
    radial-gradient(ellipse 60% 40% at 20% 80%, rgba(59, 130, 246, 0.1) 0%, transparent 50%);
}

.bg-grid {
  position: absolute;
  inset: 0;
  background-image: 
    linear-gradient(rgba(255, 255, 255, 0.02) 1px, transparent 1px),
    linear-gradient(90deg, rgba(255, 255, 255, 0.02) 1px, transparent 1px);
  background-size: 60px 60px;
}

.bg-orbs {
  position: absolute;
  inset: 0;
}

.orb {
  position: absolute;
  border-radius: 50%;
  filter: blur(80px);
  animation: float 8s ease-in-out infinite;
}

.orb-1 {
  width: 400px;
  height: 400px;
  background: rgba(255, 122, 26, 0.2);
  top: -100px;
  right: -100px;
  animation-delay: 0s;
}

.orb-2 {
  width: 300px;
  height: 300px;
  background: rgba(17, 181, 164, 0.15);
  bottom: -50px;
  left: -50px;
  animation-delay: -2s;
}

.orb-3 {
  width: 250px;
  height: 250px;
  background: rgba(59, 130, 246, 0.15);
  top: 50%;
  left: 50%;
  transform: translate(-50%, -50%);
  animation-delay: -4s;
}

.orb-4 {
  width: 200px;
  height: 200px;
  background: rgba(139, 92, 246, 0.1);
  top: 30%;
  right: 20%;
  animation-delay: -6s;
}

@keyframes float {
  0%, 100% { transform: translate(0, 0) scale(1); }
  25% { transform: translate(20px, -30px) scale(1.05); }
  50% { transform: translate(-10px, 20px) scale(0.95); }
  75% { transform: translate(15px, 10px) scale(1.02); }
}

/* 粒子 */
.bg-particles {
  position: absolute;
  inset: 0;
}

.particle {
  position: absolute;
  width: 4px;
  height: 4px;
  background: rgba(255, 255, 255, 0.3);
  border-radius: 50%;
  left: var(--x);
  top: var(--y);
  animation: particle-float 6s ease-in-out infinite;
  animation-delay: var(--delay);
}

@keyframes particle-float {
  0%, 100% { opacity: 0; transform: translateY(0); }
  50% { opacity: 1; transform: translateY(-30px); }
}

/* ===== 登录容器 ===== */
.login-container {
  display: flex;
  width: 1000px;
  min-height: 600px;
  background: rgba(255, 255, 255, 0.03);
  backdrop-filter: blur(40px);
  -webkit-backdrop-filter: blur(40px);
  border-radius: 24px;
  border: 1px solid rgba(255, 255, 255, 0.08);
  box-shadow: 0 40px 100px rgba(0, 0, 0, 0.4);
  overflow: hidden;
  position: relative;
  z-index: 10;
  animation: fadeInScale 0.6s ease;
}

@keyframes fadeInScale {
  from { opacity: 0; transform: scale(0.95); }
  to { opacity: 1; transform: scale(1); }
}

/* 左侧品牌区 */
.login-brand-section {
  flex: 1;
  padding: 48px;
  display: flex;
  align-items: center;
  background: linear-gradient(135deg, rgba(255, 122, 26, 0.08) 0%, rgba(17, 181, 164, 0.05) 100%);
  border-right: 1px solid rgba(255, 255, 255, 0.06);
}

.brand-content {
  width: 100%;
}

.brand-badge {
  display: inline-flex;
  align-items: center;
  gap: 8px;
  background: rgba(255, 122, 26, 0.15);
  color: var(--fc-brand-400);
  padding: 6px 16px;
  border-radius: var(--radius-pill);
  font-size: 13px;
  font-weight: 500;
  margin-bottom: 24px;
}

.brand-title {
  font-size: 42px;
  font-weight: 800;
  line-height: 1.1;
  margin-bottom: 16px;
  color: #fff;
}

.brand-title .gradient-text {
  background: linear-gradient(135deg, var(--fc-brand-400) 0%, var(--fc-brand-300) 100%);
  -webkit-background-clip: text;
  -webkit-text-fill-color: transparent;
  background-clip: text;
}

.brand-title-sub {
  font-size: 24px;
  font-weight: 400;
  color: rgba(255, 255, 255, 0.5);
  letter-spacing: 2px;
}

.brand-desc {
  color: rgba(255, 255, 255, 0.6);
  font-size: 15px;
  line-height: 1.6;
  margin-bottom: 40px;
}

.brand-features {
  display: flex;
  flex-direction: column;
  gap: 20px;
}

.feature-item {
  display: flex;
  align-items: center;
  gap: 16px;
}

.feature-icon {
  width: 44px;
  height: 44px;
  border-radius: 12px;
  background: rgba(255, 122, 26, 0.15);
  color: var(--fc-brand-400);
  display: grid;
  place-items: center;
  font-size: 20px;
  flex-shrink: 0;
}

.feature-icon.teal {
  background: rgba(17, 181, 164, 0.15);
  color: var(--fc-teal-400);
}

.feature-icon.purple {
  background: rgba(139, 92, 246, 0.15);
  color: #a78bfa;
}

.feature-title {
  font-size: 14px;
  font-weight: 600;
  color: #fff;
  margin-bottom: 2px;
}

.feature-desc {
  font-size: 12px;
  color: rgba(255, 255, 255, 0.5);
}

/* 右侧登录表单 */
.login-form-section {
  width: 420px;
  display: flex;
  align-items: center;
  justify-content: center;
  padding: 48px;
}

.login-card {
  width: 100%;
}

.login-header {
  text-align: center;
  margin-bottom: 32px;
}

.login-logo {
  width: 56px;
  height: 56px;
  border-radius: 16px;
  background: linear-gradient(135deg, var(--fc-brand-500) 0%, var(--fc-brand-700) 100%);
  display: grid;
  place-items: center;
  margin: 0 auto 16px;
  box-shadow: 0 8px 24px rgba(255, 122, 26, 0.4);
}

.login-logo svg {
  width: 28px;
  height: 28px;
}

.login-header h2 {
  font-size: 24px;
  font-weight: 700;
  color: #fff;
  margin-bottom: 8px;
}

.login-header p {
  font-size: 14px;
  color: rgba(255, 255, 255, 0.5);
}

/* 表单样式覆盖 */
.login-card :deep(.el-form) {
  --el-fill-color-blank: rgba(255, 255, 255, 0.06);
  --el-text-color-regular: rgba(255, 255, 255, 0.8);
  --el-text-color-placeholder: rgba(255, 255, 255, 0.3);
  --el-border-color: rgba(255, 255, 255, 0.1);
  --el-border-color-hover: rgba(255, 122, 26, 0.5);
}

.login-card :deep(.el-input__wrapper) {
  background: rgba(255, 255, 255, 0.06) !important;
  box-shadow: 0 0 0 1px rgba(255, 255, 255, 0.1) inset !important;
  border-radius: var(--radius-md) !important;
  height: 48px;
  padding: 0 16px;
}

.login-card :deep(.el-input__wrapper:hover) {
  box-shadow: 0 0 0 1px rgba(255, 122, 26, 0.4) inset !important;
}

.login-card :deep(.el-input__wrapper.is-focus) {
  box-shadow: 0 0 0 2px rgba(255, 122, 26, 0.2) inset, 0 0 0 1px rgba(255, 122, 26, 0.5) inset !important;
}

.login-card :deep(.el-input__inner) {
  color: #fff;
  font-size: 14px;
}

.login-card :deep(.el-input__prefix) {
  color: rgba(255, 255, 255, 0.4);
}

.login-options {
  display: flex;
  align-items: center;
  justify-content: space-between;
  margin-bottom: 24px;
}

.login-card :deep(.el-checkbox__label) {
  color: rgba(255, 255, 255, 0.6);
  font-size: 13px;
}

.login-card :deep(.el-checkbox__inner) {
  background: rgba(255, 255, 255, 0.1);
  border-color: rgba(255, 255, 255, 0.2);
}

.login-card :deep(.el-checkbox__input.is-checked .el-checkbox__inner) {
  background: var(--fc-brand-500);
  border-color: var(--fc-brand-500);
}

.login-card :deep(.el-link) {
  font-size: 13px;
}

.login-btn {
  width: 100%;
  height: 48px;
  font-size: 16px;
  font-weight: 600;
  border-radius: var(--radius-md) !important;
  background: linear-gradient(135deg, var(--fc-brand-500) 0%, var(--fc-brand-600) 100%) !important;
  border: none !important;
  box-shadow: 0 4px 16px rgba(255, 122, 26, 0.4) !important;
  transition: all var(--transition-fast) !important;
}

.login-btn:hover {
  transform: translateY(-2px);
  box-shadow: 0 8px 24px rgba(255, 122, 26, 0.5) !important;
}

.login-btn:active {
  transform: translateY(0);
}

.login-tip {
  text-align: center;
  margin-top: 24px;
  font-size: 12px;
  color: rgba(255, 255, 255, 0.4);
  display: flex;
  align-items: center;
  justify-content: center;
  gap: 8px;
}

.mock-tag {
  background: rgba(255, 255, 255, 0.08) !important;
  border: 1px solid rgba(255, 255, 255, 0.1) !important;
  color: rgba(255, 255, 255, 0.6) !important;
}

.mock-tag :deep(.el-icon) {
  margin-right: 4px;
}

/* 响应式 */
@media (max-width: 1024px) {
  .login-container {
    width: 90%;
    max-width: 420px;
    flex-direction: column;
    min-height: auto;
  }

  .login-brand-section {
    display: none;
  }

  .login-form-section {
    width: 100%;
    padding: 40px 32px;
  }
}
</style>
