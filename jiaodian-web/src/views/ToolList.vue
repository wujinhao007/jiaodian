<script setup>
import { ref, onMounted } from 'vue'
import axios from 'axios'

const tools = ref([])
const startTime = ref('')
const endTime = ref('')
const quantity = ref(1)
const loading = ref(true)
const error = ref('')

/**
 * 从农具目录 API 获取全部农具，并更新页面列表。
 */
async function loadTools() {
  try {
    const res = await axios.get('/api/tools')
    tools.value = res.data.data
  } catch (err) {
    error.value = err.response?.data?.message || '农具目录暂时无法加载'
  } finally {
    loading.value = false
  }
}

/**
 * 为选中的农具提交租借申请，读取数量并将选定的借还时间随请求发送。
 * @param {Object} t 当前选中的农具记录，需包含 id。
 */
async function rent(t) {
  if (!localStorage.getItem('token')) {
    window.location.assign('/login?redirect=%2Ftools')
    return
  }
  if (!startTime.value || !endTime.value) {
    alert('请先选择借出时间和归还时间')
    return
  }
  if (new Date(endTime.value) <= new Date(startTime.value)) {
    alert('归还时间必须晚于借出时间')
    return
  }
  if (!Number.isInteger(quantity.value) || quantity.value < 1 || quantity.value > t.stock) {
    alert('租借数量必须在可用库存范围内')
    return
  }
  const token = localStorage.getItem('token')
  try {
    await axios.post('/api/rentals', {
      toolId: t.id,
      quantity: quantity.value,
      startTime: startTime.value + ':00',
      endTime: endTime.value + ':00'
    }, {
      headers: { Authorization: 'Bearer ' + token }
    })
    alert('租借申请成功')
  } catch (err) {
    alert(err.response?.data?.message || '租借失败，请稍后重试')
  }
}

// 农具目录首次挂载时加载库存列表。
onMounted(loadTools)
</script>

<template>
  <div>
    <h2>农具列表</h2>
    <div>
      借出时间：<input type="datetime-local" v-model="startTime" />
      归还时间：<input type="datetime-local" v-model="endTime" />
      租借数量：<input v-model.number="quantity" type="number" min="1" />
    </div>
    <p v-if="loading">正在加载农具目录…</p>
    <p v-else-if="error" role="alert">{{ error }}</p>
    <p v-else-if="tools.length === 0">暂无可展示的农具。</p>
    <ul>
      <li v-for="t in tools" :key="t.id">
        {{ t.name }} —— {{ t.price }} 元/{{ t.unit }}（库存 {{ t.stock }}）
        <button :disabled="t.stock <= 0" @click="rent(t)">{{ t.stock <= 0 ? '暂不可租' : '提交申请' }}</button>
      </li>
    </ul>
  </div>
</template>
