<script setup>
import { ref, onMounted } from 'vue'
import axios from 'axios'

const list = ref([])
const loading = ref(true)
const error = ref('')

function statusLabel(status) {
  return {
    PENDING: '待审核（库存暂占）',
    APPROVED: '审核通过，待领取',
    REJECTED: '已拒绝',
  }[status] || '未知状态'
}

/**
 * 从当前浏览器会话读取 JWT，调用“我的预定”接口并把响应数据写入页面列表。
 */
async function loadMine() {
  const token = localStorage.getItem('token')
  try {
    const res = await axios.get('/api/reservations/mine', {
      headers: { Authorization: 'Bearer ' + token }
    })
    list.value = res.data.data
  } catch (err) {
    error.value = err.response?.data?.message || '预定记录暂时无法加载'
  } finally {
    loading.value = false
  }
}

// 页面首次挂载时加载当前用户的预定记录。
onMounted(loadMine)
</script>

<template>
  <div>
    <h2>我的预定</h2>
    <router-link to="/profile">← 返回个人中心</router-link>
    <p v-if="loading">正在加载预定记录…</p>
    <p v-else-if="error" role="alert">{{ error }}</p>
    <p v-else-if="list.length === 0">暂无预定记录。</p>
    <ul>
      <li v-for="r in list" :key="r.id">
        订单 #{{ r.id }}： 订了商品 {{ r.productName }} × {{ r.quantity }}
        状态：{{ statusLabel(r.status) }}
        <span v-if="r.reviewComment">审核意见：{{ r.reviewComment }}</span>
      </li>
    </ul>
  </div>
</template>
