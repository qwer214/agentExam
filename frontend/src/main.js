import { createApp } from 'vue'
import ElementPlus from 'element-plus'
import 'element-plus/dist/index.css'
import * as ElementPlusIconsVue from '@element-plus/icons-vue'
import router from './router'
import App from './App.vue'

// 与 start-all 打开的 tunnel-bridge 一致：若地址栏带 tunnel_url，写入本地供人脸认证等使用
try {
  const q = new URLSearchParams(window.location.search)
  const raw = q.get('tunnel_url')
  if (raw) {
    localStorage.setItem('coze_tunnel_url', decodeURIComponent(raw))
  }
} catch (_) {
  /* ignore */
}

const app = createApp(App)

// 注册所有图标
for (const [key, component] of Object.entries(ElementPlusIconsVue)) {
  app.component(key, component)
}

app.use(ElementPlus)
app.use(router)
app.mount('#app')
