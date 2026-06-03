import { defineConfig, loadEnv } from 'vite'
import vue from '@vitejs/plugin-vue'
import path from 'path'
import { spawn } from 'child_process'

// 自动启动开发 API 服务器的插件
function devApiPlugin() {
  let serverProcess = null
  return {
    name: 'dev-api-server',
    configureServer() {
      serverProcess = spawn('node', ['dev-api-server.js'], {
        cwd: process.cwd(),
        stdio: 'inherit',
        shell: true
      })
      serverProcess.on('error', (err) => {
        console.error('开发 API 服务器启动失败:', err.message)
      })
    },
    closeBundle() {
      if (serverProcess) {
        serverProcess.kill()
        serverProcess = null
      }
    }
  }
}

export default defineConfig(({ mode }) => {
  const env = loadEnv(mode, process.cwd())

  return {
    plugins: [vue(), devApiPlugin()],
    resolve: {
      alias: {
        '@': path.resolve(__dirname, './src')
      }
    },
    server: {
      port: 3000,
      host: '0.0.0.0',
      open: true,
      proxy: {
        '/api': {
          target: 'http://localhost:8080',
          changeOrigin: true
        }
      }
    }
  }
})
