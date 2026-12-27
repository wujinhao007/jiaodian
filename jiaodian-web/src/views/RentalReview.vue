<script setup>
import { ref, onMounted } from 'vue'
import axios from 'axios'
import { formatDateTime } from '../utils/datetime'

const list = ref([])
const loading = ref(true)
const error = ref('')

/**
 * 调用管理员待审核租借接口，并将返回的 RentalVO 列表用于页面渲染。
 */
async function loadPending() {
  loading.value = true
  error.value = ''
  const token = localStorage.getItem('token')
  try {
    const res = await axios.get('/api/rentals/pending', {
      headers: { Authorization: 'Bearer ' + token }
    })
    list.value = res.data.data
  } catch (err) {
    error.value = err.response?.data?.message || '待审核租借加载失败'
  } finally {
    loading.value = false
  }
}

/**
 * 向指定租借单提交审核结论；成功后重新拉取列表以移除已审核记录。
 * @param {number} id 租借单主键。
 * @param {'APPROVED'|'REJECTED'} status 审核通过或拒绝的状态。
 */
async function review(id, status) {
  const comment = status === 'REJECTED' ? window.prompt('请填写拒绝原因：') : ''
  if (status === 'REJECTED' && !comment?.trim()) {
    return
  }
  const token = localStorage.getItem('token')
  try {
    await axios.put('/api/rentals/' + id + '/review',
      { status: status, comment },
      { headers: { Authorization: 'Bearer ' + token } }
    )
    alert('审核成功')
    await loadPending()
  } catch (err) {
    alert(err.response?.data?.message || '审核失败，请稍后重试')
  }
}

// 审核页面挂载后加载待审核租借单。
onMounted(loadPending)
</script>

<template>
  <div>
    <h2>待审核租借</h2>
    <router-link to="/profile">← 返回个人中心</router-link>
    <p v-if="loading">正在加载待审核租借…</p>
    <p v-else-if="error" role="alert">{{ error }}</p>
    <p v-else-if="list.length === 0">当前没有待审核租借。</p>
    <ul>
      <li v-for="r in list" :key="r.id">
        租借单 #{{ r.id }}：用户 {{ r.userName }} 租借农具 {{ r.toolName }} × {{ r.quantity }}
        （{{ formatDateTime(r.startTime) }} 至 {{ formatDateTime(r.endTime) }}）
        <span v-if="r.reviewComment">审核意见：{{ r.reviewComment }}</span>
        <button @click="review(r.id, 'APPROVED')">通过</button>
        <button @click="review(r.id, 'REJECTED')">拒绝</button>
      </li>
    </ul>
  </div>
</template>
