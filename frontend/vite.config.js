import { defineConfig, loadEnv } from 'vite'
import vue from '@vitejs/plugin-vue'
import { resolve } from 'path'

// https://vitejs.dev/config/
export default defineConfig(({ mode }) => {
  const env = loadEnv(mode, process.cwd(), '')
  /** 开发环境模拟客户端 IPv4（单一地址，勿含逗号）。在 .env.development.local 中设置 VITE_DEV_MOCK_CLIENT_IP=10.20.30.40 */
  const devMockClientIp = (env.VITE_DEV_MOCK_CLIENT_IP || '').trim()

  return {
    plugins: [vue()],
    resolve: {
      alias: {
        '@': resolve(__dirname, 'src')
      }
    },
    server: {
      port: 3000,
      proxy: {
        '/api': {
          target: 'http://localhost:8080',
          changeOrigin: true,
          configure: (proxy) => {
            if (!devMockClientIp) return
            proxy.on('proxyReq', (proxyReq) => {
              proxyReq.setHeader('X-Forwarded-For', devMockClientIp)
            })
          }
        }
      }
    },
    // Monaco Editor 配置
    optimizeDeps: {
      exclude: ['monaco-editor']
    },
    build: {
      commonjsOptions: {
        include: [/monaco-editor/, /node_modules/]
      }
    }
  }
})
