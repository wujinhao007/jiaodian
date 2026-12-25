import vue from '@vitejs/plugin-vue'
import { defineConfig } from 'vite'

// https://vite.dev/config/
export default defineConfig({
  plugins:[vue()],
  server:{
    proxy:{
      '/api':{
        target:'http://localhost:8080',
        changeOrigin:true,
        // 剥除浏览器请求前缀 /api，使后端按自身 Controller 路径接收请求。
        // @param {string} path Vite 代理准备转发的原始请求路径。
        rewrite:(path) => path.replace(/^\/api/,''),
      },
    },
  },
  devtools: {
    // Remove this `apply` property to enable devtools for build as well
    apply: 'serve',
  },
  plugins: [vue()],
})
