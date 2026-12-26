<script setup>
import { ref, onMounted } from 'vue'
import axios from 'axios'

const list = ref([])
const loading = ref(true)
const error = ref('')

/**
 * 调用管理员待审核预定接口，并保存带用户和商品名称的 VO 列表。
 */
async function loadPending() {
  loading.value = true
  error.value = ''
  const token = localStorage.getItem('token')
  try {
    const res = await axios.get('/api/reservations/pending', {
      headers: { Authorization: 'Bearer ' + token }
    })
    list.value = res.data.data
  } catch (err) {
    error.value = err.response?.data?.message || '待审核预定加载失败'
  } finally {
    loading.value = false
  }
}

/**
 * 将审核状态提交给指定预定的审核 API；成功后刷新待审核列表。
 * @param {number} id 预定记录主键。
 * @param {'APPROVED'|'REJECTED'} status 审核通过或拒绝的状态。
 */
async function review(id, status) {
  const comment = status === 'REJECTED' ? window.prompt('请填写拒绝原因：') : ''
  if (status === 'REJECTED' && !comment?.trim()) {
    return
  }
  const token = localStorage.getItem('token')
  try {
    await axios.put('/api/reservations/' + id + '/review',
      { status: status, comment },
      { headers: { Authorization: 'Bearer ' + token } }
    )
    alert('审核成功')
    await loadPending()
  } catch (err) {
    alert(err.response?.data?.message || '审核失败，请稍后重试')
  }
}

// 页面挂载时加载待审核预定。
onMounted(loadPending)
</script>

<template>
  <div>
    <h2>待审核预定</h2>
    <router-link to="/profile">← 返回个人中心</router-link>
    <p v-if="loading">正在加载待审核预定…</p>
    <p v-else-if="error" role="alert">{{ error }}</p>
    <p v-else-if="list.length === 0">当前没有待审核预定。</p>
    <ul>
      <li v-for="r in list" :key="r.id">
        订单 #{{ r.id }}：{{ r.userName }} 订了 {{ r.productName }} × {{ r.quantity }}
        <span v-if="r.reviewComment">审核意见：{{ r.reviewComment }}</span>
        <button @click="review(r.id, 'APPROVED')">通过</button>
        <button @click="review(r.id, 'REJECTED')">拒绝</button>
      </li>
    </ul>
  </div>
</template>
