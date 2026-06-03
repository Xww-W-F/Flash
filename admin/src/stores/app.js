import { defineStore } from 'pinia'
import { ref, computed } from 'vue'

export const useAppStore = defineStore('app', () => {
  // 侧边栏折叠状态
  const sidebarCollapsed = ref(false)

  // 当前用户信息
  const userInfo = ref(null)

  // 是否已登录
  const isLoggedIn = computed(() => !!userInfo.value)

  // 初始化用户信息（从 localStorage 恢复）
  function initUserInfo() {
    const stored = localStorage.getItem('admin_user')
    if (stored) {
      try {
        userInfo.value = JSON.parse(stored)
      } catch {
        userInfo.value = null
      }
    }
  }

  // 设置用户信息
  function setUserInfo(user) {
    userInfo.value = user
    localStorage.setItem('admin_user', JSON.stringify(user))
  }

  // 登出
  function logout() {
    userInfo.value = null
    localStorage.removeItem('admin_token')
    localStorage.removeItem('admin_user')
    // 使用 window.location 跳转，避免在 store 中直接使用 useRouter
    window.location.href = '/login'
  }

  // 切换侧边栏
  function toggleSidebar() {
    sidebarCollapsed.value = !sidebarCollapsed.value
  }

  // 初始化
  initUserInfo()

  return {
    sidebarCollapsed,
    userInfo,
    isLoggedIn,
    toggleSidebar,
    setUserInfo,
    logout
  }
})
