<script setup>
import { ref, computed, onMounted, onUnmounted } from 'vue'
import { useRouter, useRoute } from 'vue-router'
import { ElMessage, ElMessageBox } from 'element-plus'
import { useAppStore } from '@/stores/app'

const router = useRouter()
const route = useRoute()
const appStore = useAppStore()

// 时钟
const clock = ref('')
const clockDate = ref('')
let clockTimer = null

function updateClock() {
  const now = new Date()
  clock.value = now.toLocaleTimeString('zh-CN', { hour12: false, hour: '2-digit', minute: '2-digit', second: '2-digit' })
  clockDate.value = now.toLocaleDateString('zh-CN', { month: '2-digit', day: '2-digit', weekday: 'short' })
}

onMounted(() => {
  updateClock()
  clockTimer = setInterval(updateClock, 1000)
  appStore.initUserInfo()
})

onUnmounted(() => {
  clearInterval(clockTimer)
})

// 菜单数据
const menuGroups = [
  {
    label: '核心',
    items: [
      { path: '/dashboard', title: '数据驾驶舱', icon: 'DataBoard' }
    ]
  },
  {
    label: '用户与骑手',
    items: [
      { path: '/user/list', title: '用户管理', icon: 'User' },
      { path: '/audit/rider', title: '骑手审核', icon: 'Checked', badge: 8 },
      { path: '/audit/merchant', title: '商家审核', icon: 'Shop', badge: 3 }
    ]
  },
  {
    label: '骑手管理',
    items: [
      { path: '/rider/list', title: '骑手列表', icon: 'Bicycle' },
      { path: '/rider/map', title: '实时位置监控', icon: 'MapLocation' },
      { path: '/rider/ranking', title: '骑手排行榜', icon: 'Trophy' }
    ]
  },
  {
    label: '订单',
    items: [
      { path: '/order/list', title: '订单管理', icon: 'Box' },
      { path: '/order/anomaly', title: '异常订单', icon: 'Warning', badge: 5 }
    ]
  },
  {
    label: '数据 & AI',
    items: [
      { path: '/statistics', title: '数据统计', icon: 'TrendCharts' },
      { path: '/ai', title: 'AI 运营看板', icon: 'Cpu' }
    ]
  },
  {
    label: '系统',
    items: [
      { path: '/config', title: '系统设置', icon: 'Setting' }
    ]
  }
]

// 当前激活的菜单
const activeMenu = computed(() => route.path)

// 面包屑
const breadcrumbs = computed(() => {
  const matched = route.matched.filter(item => item.meta && item.meta.title)
  const crumbs = [{ path: '/dashboard', title: '首页' }]
  matched.forEach(item => {
    if (item.meta.title !== '首页') {
      crumbs.push({ path: item.path, title: item.meta.title })
    }
  })
  return crumbs
})

// 页面标题
const pageTitle = computed(() => route.meta.title || '数据驾驶舱')

// 导航跳转
function navigateTo(path) {
  router.push(path)
}

// 搜索
const searchQuery = ref('')
function handleSearch() {
  console.log('搜索:', searchQuery.value)
}

// 下拉菜单命令
function handleCommand(command) {
  if (command === 'logout') {
    ElMessageBox.confirm('确定要退出登录吗？', '退出确认', {
      confirmButtonText: '确定',
      cancelButtonText: '取消',
      type: 'warning'
    }).then(() => {
      appStore.logout()
      ElMessage.success('已退出登录')
    }).catch(() => {})
  }
}
</script>

<template>
  <div class="admin-layout" :class="{ 'sidebar-collapsed': appStore.sidebarCollapsed }">
    <!-- 侧边栏 -->
    <aside class="sidebar">
      <!-- Logo区域 -->
      <div class="sidebar-brand">
        <div class="brand-logo-wrapper">
          <div class="brand-logo">
            <svg viewBox="0 0 24 24" fill="none" stroke="#fff" stroke-width="2.2" stroke-linecap="round" stroke-linejoin="round">
              <path d="M13 2L3 14h7l-1 8 10-12h-7z"/>
            </svg>
          </div>
          <div class="brand-glow"></div>
        </div>
        <transition name="brand-text">
          <div v-show="!appStore.sidebarCollapsed" class="brand-text">
            <span class="brand-name">闪送校园</span>
            <span class="brand-sub">FLASHCAMPUS</span>
          </div>
        </transition>
      </div>

      <!-- 导航菜单 -->
      <nav class="sidebar-nav">
        <div v-for="(group, groupIndex) in menuGroups" :key="group.label" class="nav-group" :style="{ animationDelay: `${groupIndex * 0.05}s` }">
          <transition name="fade">
            <div v-show="!appStore.sidebarCollapsed" class="nav-group-label">{{ group.label }}</div>
          </transition>
          <div
            v-for="(item, itemIndex) in group.items"
            :key="item.path"
            class="nav-item"
            :class="{ active: activeMenu === item.path }"
            :style="{ animationDelay: `${(groupIndex * 4 + itemIndex) * 0.03}s` }"
            @click="navigateTo(item.path)"
          >
            <div class="nav-item-indicator"></div>
            <el-icon class="nav-icon"><component :is="item.icon" /></el-icon>
            <transition name="fade">
              <span v-show="!appStore.sidebarCollapsed" class="nav-label">{{ item.title }}</span>
            </transition>
            <transition name="badge">
              <span v-if="item.badge && !appStore.sidebarCollapsed" class="nav-badge">{{ item.badge }}</span>
            </transition>
            <el-tooltip
              v-if="appStore.sidebarCollapsed"
              :content="item.title"
              placement="right"
              :show-after="300"
            >
              <span class="nav-tooltip-trigger"></span>
            </el-tooltip>
          </div>
        </div>
      </nav>

      <!-- 底部折叠按钮 -->
      <div class="sidebar-footer">
        <div class="collapse-btn" @click="appStore.toggleSidebar">
          <el-icon :size="18">
            <component :is="appStore.sidebarCollapsed ? 'Expand' : 'Fold'" />
          </el-icon>
          <transition name="fade">
            <span v-show="!appStore.sidebarCollapsed" class="collapse-text">收起菜单</span>
          </transition>
        </div>
      </div>
    </aside>

    <!-- 主内容区 -->
    <div class="main-container">
      <!-- 顶栏 -->
      <header class="topbar">
        <div class="topbar-left">
          <div class="page-title-section">
            <div class="breadcrumbs">
              <span v-for="(crumb, index) in breadcrumbs" :key="index">
                <router-link v-if="index < breadcrumbs.length - 1" :to="crumb.path" class="crumb-link">
                  {{ crumb.title }}
                </router-link>
                <span v-else class="crumb-current">{{ crumb.title }}</span>
                <span v-if="index < breadcrumbs.length - 1" class="crumb-sep">
                  <el-icon :size="12"><ArrowRight /></el-icon>
                </span>
              </span>
            </div>
            <h1 class="page-title">{{ pageTitle }}</h1>
          </div>
        </div>

        <div class="topbar-right">
          <!-- 搜索框 -->
          <div class="search-box">
            <el-icon class="search-icon"><Search /></el-icon>
            <input
              v-model="searchQuery"
              class="search-input"
              placeholder="搜索订单号 / 用户 / 骑手..."
              @keyup.enter="handleSearch"
            />
            <div class="search-shortcut">⌘K</div>
          </div>

          <!-- 时钟 -->
          <div class="clock-wrapper">
            <div class="clock-time num">{{ clock }}</div>
            <div class="clock-date">{{ clockDate }}</div>
          </div>

          <!-- 通知按钮 -->
          <div class="topbar-actions">
            <div class="action-btn" title="异常预警">
              <el-badge :value="5" :max="99" type="danger" :offset="[-4, 4]">
                <el-icon :size="20"><Warning /></el-icon>
              </el-badge>
            </div>

            <div class="action-btn" title="通知">
              <el-badge :value="3" :max="99" :offset="[-4, 4]">
                <el-icon :size="20"><Bell /></el-icon>
              </el-badge>
            </div>

            <!-- 用户头像 -->
            <el-dropdown trigger="click" @command="handleCommand">
              <div class="user-chip">
                <div class="user-avatar">
                  <span>{{ appStore.userInfo?.avatar || '管' }}</span>
                  <div class="avatar-ring"></div>
                </div>
                <div class="user-meta">
                  <div class="user-name">{{ appStore.userInfo?.name || '管理员' }}</div>
                  <div class="user-role">{{ appStore.userInfo?.roleName || '超级管理员' }}</div>
                </div>
                <el-icon class="user-arrow"><ArrowDown /></el-icon>
              </div>
              <template #dropdown>
                <el-dropdown-menu>
                  <el-dropdown-item command="profile">
                    <el-icon><User /></el-icon> 个人设置
                  </el-dropdown-item>
                  <el-dropdown-item command="logout" divided>
                    <el-icon><SwitchButton /></el-icon> 退出登录
                  </el-dropdown-item>
                </el-dropdown-menu>
              </template>
            </el-dropdown>
          </div>
        </div>
      </header>

      <!-- 内容区 -->
      <main class="content-area">
        <router-view v-slot="{ Component, route: r }">
          <component :is="Component" :key="r.fullPath" />
        </router-view>
      </main>
    </div>
  </div>
</template>

<style scoped>
.admin-layout {
  display: grid;
  grid-template-columns: 260px 1fr;
  height: 100vh;
  transition: grid-template-columns var(--transition-slow);
  overflow: hidden;
}

.admin-layout.sidebar-collapsed {
  grid-template-columns: 72px 1fr;
}

/* ===== 侧边栏 ===== */
.sidebar {
  background: linear-gradient(180deg, var(--fc-sb) 0%, #0a0e17 100%);
  display: flex;
  flex-direction: column;
  overflow: hidden;
  z-index: 100;
  position: relative;
}

/* 侧边栏装饰线 */
.sidebar::after {
  content: '';
  position: absolute;
  right: 0;
  top: 0;
  bottom: 0;
  width: 1px;
  background: linear-gradient(180deg, rgba(255, 122, 26, 0.3) 0%, rgba(255, 255, 255, 0.05) 50%, rgba(17, 181, 164, 0.3) 100%);
}

.sidebar-brand {
  display: flex;
  align-items: center;
  gap: 14px;
  padding: 20px 20px;
  position: relative;
}

.brand-logo-wrapper {
  position: relative;
  flex-shrink: 0;
}

.brand-logo {
  width: 40px;
  height: 40px;
  border-radius: 12px;
  background: linear-gradient(135deg, var(--fc-brand-500) 0%, var(--fc-brand-700) 100%);
  display: grid;
  place-items: center;
  position: relative;
  z-index: 1;
  box-shadow: 0 4px 16px rgba(255, 122, 26, 0.4);
  transition: transform var(--transition-spring);
}

.brand-logo:hover {
  transform: scale(1.05) rotate(-5deg);
}

.brand-logo svg {
  width: 22px;
  height: 22px;
}

.brand-glow {
  position: absolute;
  inset: -4px;
  border-radius: 16px;
  background: radial-gradient(circle, rgba(255, 122, 26, 0.3), transparent 70%);
  filter: blur(8px);
  animation: pulse 3s infinite;
}

.brand-text {
  display: flex;
  flex-direction: column;
  min-width: 0;
}

.brand-name {
  font-weight: 800;
  color: #fff;
  font-size: 18px;
  line-height: 1.2;
  white-space: nowrap;
  letter-spacing: 1px;
}

.brand-sub {
  font-size: 10px;
  color: var(--fc-sb-text);
  font-weight: 500;
  letter-spacing: 3px;
  margin-top: 2px;
}

/* 品牌文字过渡 */
.brand-text-enter-active,
.brand-text-leave-active {
  transition: all 0.3s ease;
}
.brand-text-enter-from,
.brand-text-leave-to {
  opacity: 0;
  transform: translateX(-10px);
}

/* 导航 */
.sidebar-nav {
  flex: 1;
  overflow-y: auto;
  overflow-x: hidden;
  padding: 8px 12px;
}

.sidebar-nav::-webkit-scrollbar {
  width: 4px;
}

.sidebar-nav::-webkit-scrollbar-thumb {
  background: rgba(255, 255, 255, 0.1);
  border-radius: 4px;
}

.nav-group {
  margin-bottom: 8px;
  animation: fadeIn 0.4s ease backwards;
}

.nav-group-label {
  font-size: 11px;
  letter-spacing: 1.5px;
  color: rgba(255, 255, 255, 0.25);
  padding: 16px 12px 8px;
  text-transform: uppercase;
  font-weight: 600;
}

.admin-layout.sidebar-collapsed .nav-group-label {
  text-align: center;
  font-size: 9px;
  padding: 14px 0 6px;
  letter-spacing: 0;
}

.nav-item {
  display: flex;
  align-items: center;
  gap: 12px;
  padding: 11px 14px;
  border-radius: var(--radius-md);
  cursor: pointer;
  color: var(--fc-sb-text);
  font-size: 14px;
  font-weight: 500;
  position: relative;
  transition: all var(--transition-normal);
  white-space: nowrap;
  margin-bottom: 2px;
  animation: slideInLeft 0.3s ease backwards;
}

.nav-item:hover {
  background: rgba(255, 255, 255, 0.06);
  color: var(--fc-sb-text-hover);
}

.nav-item-indicator {
  position: absolute;
  left: 0;
  top: 50%;
  transform: translateY(-50%);
  width: 3px;
  height: 0;
  background: var(--fc-brand-500);
  border-radius: 0 3px 3px 0;
  transition: height var(--transition-normal);
  box-shadow: 0 0 8px rgba(255, 122, 26, 0.5);
}

.nav-item.active {
  background: var(--fc-sb-active-bg);
  color: #fff;
}

.nav-item.active .nav-item-indicator {
  height: 24px;
}

.nav-icon {
  width: 20px;
  height: 20px;
  flex-shrink: 0;
  font-size: 18px;
  transition: transform var(--transition-fast);
}

.nav-item:hover .nav-icon {
  transform: scale(1.1);
}

.nav-item.active .nav-icon {
  color: var(--fc-brand-400);
}

.nav-label {
  flex: 1;
  overflow: hidden;
  text-overflow: ellipsis;
}

.nav-badge {
  background: linear-gradient(135deg, var(--fc-danger) 0%, #dc2626 100%);
  color: #fff;
  font-size: 11px;
  font-weight: 700;
  padding: 2px 8px;
  border-radius: var(--radius-pill);
  min-width: 20px;
  text-align: center;
  box-shadow: 0 2px 8px rgba(239, 68, 68, 0.4);
}

/* 徽章动画 */
.badge-enter-active,
.badge-leave-active {
  transition: all 0.3s ease;
}
.badge-enter-from,
.badge-leave-to {
  opacity: 0;
  transform: scale(0.8);
}

.nav-tooltip-trigger {
  position: absolute;
  inset: 0;
}

.admin-layout.sidebar-collapsed .nav-item {
  justify-content: center;
  padding: 14px;
}

/* 侧边栏底部 */
.sidebar-footer {
  padding: 12px;
  border-top: 1px solid var(--fc-sb-border);
}

.collapse-btn {
  display: flex;
  align-items: center;
  gap: 10px;
  padding: 10px 14px;
  border-radius: var(--radius-md);
  cursor: pointer;
  color: var(--fc-sb-text);
  transition: all var(--transition-fast);
}

.collapse-btn:hover {
  background: rgba(255, 255, 255, 0.06);
  color: var(--fc-sb-text-hover);
}

.collapse-text {
  font-size: 13px;
  white-space: nowrap;
}

.admin-layout.sidebar-collapsed .collapse-btn {
  justify-content: center;
}

/* ===== 主容器 ===== */
.main-container {
  display: flex;
  flex-direction: column;
  overflow: hidden;
  background: var(--fc-bg);
}

/* 顶栏 */
.topbar {
  height: 64px;
  background: var(--fc-card);
  border-bottom: 1px solid var(--fc-border-light);
  display: flex;
  align-items: center;
  justify-content: space-between;
  padding: 0 28px;
  flex-shrink: 0;
  z-index: 10;
  box-shadow: var(--shadow-xs);
}

.topbar-left {
  display: flex;
  align-items: center;
  gap: 20px;
}

.page-title-section {
  display: flex;
  flex-direction: column;
  gap: 2px;
}

.breadcrumbs {
  font-size: 12px;
  color: var(--fc-text-3);
  display: flex;
  align-items: center;
}

.crumb-link {
  color: var(--fc-text-3);
  text-decoration: none;
  transition: color var(--transition-fast);
}

.crumb-link:hover {
  color: var(--fc-brand-500);
}

.crumb-current {
  color: var(--fc-text-2);
  font-weight: 500;
}

.crumb-sep {
  margin: 0 6px;
  color: var(--fc-text-3);
  display: flex;
  align-items: center;
}

.page-title {
  font-size: 18px;
  font-weight: 700;
  letter-spacing: -0.3px;
  color: var(--fc-text-1);
  line-height: 1.2;
}

.topbar-right {
  display: flex;
  align-items: center;
  gap: 16px;
}

/* 搜索框 */
.search-box {
  position: relative;
  width: 320px;
}

.search-icon {
  position: absolute;
  left: 14px;
  top: 50%;
  transform: translateY(-50%);
  color: var(--fc-text-3);
  font-size: 16px;
  pointer-events: none;
}

.search-input {
  width: 100%;
  height: 40px;
  border: 1px solid var(--fc-border);
  background: var(--fc-fill-light);
  border-radius: var(--radius-lg);
  padding: 0 80px 0 40px;
  font-family: var(--font-family);
  font-size: 13px;
  color: var(--fc-text-1);
  outline: none;
  transition: all var(--transition-fast);
}

.search-input:focus {
  border-color: var(--fc-brand-400);
  background: #fff;
  box-shadow: 0 0 0 3px var(--fc-brand-50);
}

.search-input::placeholder {
  color: var(--fc-text-3);
}

.search-shortcut {
  position: absolute;
  right: 12px;
  top: 50%;
  transform: translateY(-50%);
  background: var(--fc-fill);
  border: 1px solid var(--fc-border);
  border-radius: var(--radius-xs);
  padding: 2px 8px;
  font-size: 11px;
  color: var(--fc-text-3);
  font-family: var(--font-mono);
}

/* 时钟 */
.clock-wrapper {
  display: flex;
  flex-direction: column;
  align-items: flex-end;
  padding-right: 16px;
  border-right: 1px solid var(--fc-border-light);
}

.clock-time {
  font-size: 14px;
  font-weight: 600;
  color: var(--fc-text-1);
  letter-spacing: 0.5px;
}

.clock-date {
  font-size: 11px;
  color: var(--fc-text-3);
}

/* 操作按钮 */
.topbar-actions {
  display: flex;
  align-items: center;
  gap: 8px;
}

.action-btn {
  width: 40px;
  height: 40px;
  border-radius: var(--radius-md);
  display: grid;
  place-items: center;
  cursor: pointer;
  color: var(--fc-text-2);
  transition: all var(--transition-fast);
  position: relative;
}

.action-btn:hover {
  background: var(--fc-fill);
  color: var(--fc-text-1);
}

/* 用户头像 */
.user-chip {
  display: flex;
  align-items: center;
  gap: 12px;
  padding: 6px 14px 6px 6px;
  border-radius: var(--radius-pill);
  cursor: pointer;
  transition: all var(--transition-fast);
  margin-left: 8px;
}

.user-chip:hover {
  background: var(--fc-fill);
}

.user-avatar {
  width: 36px;
  height: 36px;
  border-radius: 50%;
  background: linear-gradient(135deg, var(--fc-teal-500) 0%, var(--fc-teal-600) 100%);
  color: #fff;
  display: grid;
  place-items: center;
  font-weight: 700;
  font-size: 14px;
  position: relative;
  flex-shrink: 0;
}

.avatar-ring {
  position: absolute;
  inset: -3px;
  border-radius: 50%;
  border: 2px solid transparent;
  background: linear-gradient(135deg, var(--fc-teal-400), var(--fc-brand-400)) border-box;
  -webkit-mask: linear-gradient(#fff 0 0) padding-box, linear-gradient(#fff 0 0);
  -webkit-mask-composite: xor;
  mask-composite: exclude;
  opacity: 0;
  transition: opacity var(--transition-fast);
}

.user-chip:hover .avatar-ring {
  opacity: 1;
}

.user-meta {
  line-height: 1.3;
}

.user-name {
  font-size: 13px;
  font-weight: 600;
  color: var(--fc-text-1);
}

.user-role {
  font-size: 11px;
  color: var(--fc-text-3);
}

.user-arrow {
  color: var(--fc-text-3);
  transition: transform var(--transition-fast);
}

.user-chip:hover .user-arrow {
  transform: rotate(180deg);
}

/* ===== 内容区 ===== */
.content-area {
  flex: 1;
  overflow-y: auto;
  padding: 24px 28px 40px;
  background: linear-gradient(180deg, var(--fc-bg) 0%, #eef1f6 100%);
}

/* 页面过渡 */
.page-slide-enter-active {
  transition: all 0.3s ease-out;
}

.page-slide-leave-active {
  transition: all 0.2s ease-in;
}

.page-slide-enter-from {
  opacity: 0;
  transform: translateY(16px);
}

.page-slide-leave-to {
  opacity: 0;
  transform: translateY(-8px);
}

/* Fade过渡 */
.fade-enter-active,
.fade-leave-active {
  transition: opacity 0.2s ease;
}

.fade-enter-from,
.fade-leave-to {
  opacity: 0;
}

/* 脉冲动画 */
@keyframes pulse {
  0%, 100% { opacity: 0.3; }
  50% { opacity: 0.6; }
}

/* 响应式 */
@media (max-width: 1200px) {
  .search-box {
    width: 240px;
  }
  
  .clock-wrapper {
    display: none;
  }
}
</style>
