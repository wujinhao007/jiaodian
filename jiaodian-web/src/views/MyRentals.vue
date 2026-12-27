<script setup>
import { ref, onMounted } from 'vue'
import axios from 'axios'
import { formatDateTime } from '../utils/datetime'

const list = ref([])
const loading = ref(true)
const error = ref('')

function statusLabel(status) {
  return {
    PENDING: '待审核（该时段暂占资源）',
    APPROVED: '审核通过，待办理',
    REJECTED: '已拒绝',
  }[status] || '未知状态'
}

/**
 * 从当前浏览器会话读取 JWT，调用“我的租借”接口并把响应数据写入页面列表。
 */
async function loadMine() {
  const token = localStorage.getItem('token')
  try {
    const res = await axios.get('/api/rentals/mine', {
      headers: { Authorization: 'Bearer ' + token }
    })
    list.value = res.data.data
  } catch (err) {
    error.value = err.response?.data?.message || '租借记录暂时无法加载'
  } finally {
    loading.value = false
  }
}

// 页面首次挂载时加载当前用户的租借记录。
onMounted(loadMine)
</script>

<template>
  <div>
    <h2>我的租借</h2>
    <router-link to="/profile">← 返回个人中心</router-link>
    <p v-if="loading">正在加载租借记录…</p>
    <p v-else-if="error" role="alert">{{ error }}</p>
    <p v-else-if="list.length === 0">暂无租借记录。</p>
    <ul>
      <li v-for="r in list" :key="r.id">
        租借单 #{{ r.id }}：{{ r.toolName }} × {{ r.quantity }}
        借用时间：{{ formatDateTime(r.startTime) }}，归还时间：{{ formatDateTime(r.endTime) }}
        状态：{{ statusLabel(r.status) }}
        <span v-if="r.reviewComment">审核意见：{{ r.reviewComment }}</span>
      </li>
    </ul>
  </div>
</template>
