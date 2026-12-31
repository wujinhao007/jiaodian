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
  (response) => {
    // 后端在令牌剩余有效期不足 15 天时通过响应头下发新令牌，前端立即替换本地旧令牌。
    const refreshedToken = response.headers?.['x-refreshed-token']
    if (refreshedToken) {
      localStorage.setItem('token', refreshedToken)
    }
    return response
  },
  (error) => {
    const url = error.config?.url || ''
    const isAuthRequest = /\/auth\/(login|register)(?:\?|$)/.test(url)
    const token = localStorage.getItem('token')
    if (error.response?.status === 401 && !isAuthRequest && token) {
      localStorage.removeItem('token')
      localStorage.removeItem('user')
      const currentPath = `${window.location.pathname}${window.location.search}${window.location.hash}`
      const currentRoute = router.resolve(window.location.pathname)
      const requiresAuth = currentRoute.meta.requiresAuth || currentRoute.meta.requiresAdmin
      const destination = requiresAuth
        ? `/login?redirect=${encodeURIComponent(currentPath)}`
        : currentPath
      window.location.assign(destination)
    }
    return Promise.reject(error)
  },
)

// 前端应用启动入口：创建 Vue 根实例，安装路由并挂载到 index.html 的 #app 节点。
createApp(App).use(router).mount('#app')
