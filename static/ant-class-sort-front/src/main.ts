import { createApp } from 'vue'
import { createPinia } from 'pinia'
import ElementPlus from 'element-plus'
import 'element-plus/dist/index.css'
import * as ElementPlusIconsVue from '@element-plus/icons-vue'
import axios from 'axios'
import './style.css'
import App from './App.vue'
import router from './router'

const app = createApp(App)
const pinia = createPinia()

// Register all icons
for (const [key, component] of Object.entries(ElementPlusIconsVue)) {
  app.component(key, component)
}

// Request interceptor: auto-attach admin JWT token to all /api/admin/* requests
axios.interceptors.request.use((config) => {
  if (config.url?.startsWith('/api/admin/')) {
    const token = localStorage.getItem('token')
    if (token) {
      config.headers['token'] = token
    }
  }
  return config
})

// Response interceptor: handle 401 unauthorized
axios.interceptors.response.use(
  (response) => response,
  (error) => {
    if (error.response?.status === 401) {
      localStorage.removeItem('token')
      localStorage.removeItem('empId')
      localStorage.removeItem('adminName')
      localStorage.removeItem('adminRole')
      window.location.href = '/login'
    }
    return Promise.reject(error)
  }
)

app.use(pinia)
app.use(router)
app.use(ElementPlus)
app.mount('#app')
