<script setup>
import { ref, onMounted } from 'vue'
import axios from 'axios'

const list = ref([])
const loading = ref(true)
const error = ref('')

/**
 * 请求通知列表并更新页面状态；读取通知只要求已登录，不检查管理员角色。
 */
async function loadNotifications() {
  try {
    const res = await axios.get('/api/notifications')
    list.value = res.data.data
  } catch (err) {
    error.value = err.response?.data?.message || '公告暂时无法加载'
  } finally {
    loading.value = false
  }
}

// 通知中心页面挂载后立即加载公告。
onMounted(loadNotifications)
</script>

<template>
  <div>
    <h2>通知公告</h2>
    <p v-if="loading">正在加载公告…</p>
    <p v-else-if="error" role="alert">{{ error }}</p>
    <p v-else-if="list.length === 0">暂无公告。</p>
    <ul>
      <li v-for="notification in list" :key="notification.id">
        <h3>{{ notification.title }}</h3>
        <p>{{ notification.content }}</p>
        <a v-if="notification.link" :href="notification.link" target="_blank" rel="noopener noreferrer">
          查看详情
        </a>
        <small>{{ notification.createTime }}</small>
      </li>
    </ul>
  </div>
</template>
