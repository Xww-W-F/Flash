import { createApp } from 'vue'
import { createPinia } from 'pinia'
import ElementPlus from 'element-plus'
import * as ElementPlusIconsVue from '@element-plus/icons-vue'
import 'element-plus/dist/index.css'
import zhCn from 'element-plus/dist/locale/zh-cn.mjs'

import App from './App.vue'
import router from './router'
import './styles/tokens.css'

const app = createApp(App)

// 注册 Element Plus
app.use(ElementPlus, { locale: zhCn })

// 注册所有图标
for (const [key, component] of Object.entries(ElementPlusIconsVue)) {
  app.component(key, component)
}

// 全局错误捕获，防止未处理错误导致白屏
app.config.errorHandler = (err, instance, info) => {
  console.error('[Vue Error]', info, err)
  // 不让错误继续传播，避免阻塞组件更新
}

// 注册 Pinia
app.use(createPinia())

// 注册路由
app.use(router)

// 挂载应用
app.mount('#app')
