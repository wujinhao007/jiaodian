import { createApp } from 'vue'
import axios from 'axios'
import './style.css'
import App from './App.vue'
import router from './router'

axios.defaults.timeout = 10000
axios.interceptors.request.use((config) => {
  const token = localStorage.getItem('token')
  if (token && !config.headers.Authorization) {
    config.headers.Authorization = `Bearer ${token}`
  }
  return config
})

axios.interceptors.response.use(
  (response) => response,
  (error) => {
    const url = error.config?.url || ''
    const isAuthRequest = /\/auth\/(login|register)(?:\?|$)/.test(url)
    if (error.response?.status === 401 && !isAuthRequest) {
      localStorage.removeItem('token')
      localStorage.removeItem('user')
      const currentPath = `${window.location.pathname}${window.location.search}${window.location.hash}`
      window.location.assign(`/login?redirect=${encodeURIComponent(currentPath)}`)
    }
    return Promise.reject(error)
  },
)

// 前端应用启动入口：创建 Vue 根实例，安装路由并挂载到 index.html 的 #app 节点。
createApp(App).use(router).mount('#app')
