<script setup>
import { ref } from 'vue'
import axios from 'axios'

const toolName = ref('')
const toolUnit = ref('')
const toolPrice = ref('')
const toolStock = ref('')
const toolDescription = ref('')

async function publishTool() {
  const token = localStorage.getItem('token')
  try {
    await axios.post('/api/tools', {
      name: toolName.value,
      unit: toolUnit.value,
      price: toolPrice.value,
      stock: toolStock.value,
      description: toolDescription.value
    }, {
      headers: { Authorization: 'Bearer ' + token }
    })
    alert('上架成功')
    toolName.value = ''
    toolUnit.value = ''
    toolPrice.value = ''
    toolStock.value = ''
    toolDescription.value = ''
  } catch (err) {
    alert('上架失败')
  }
}
</script>

<template>
  <div>
    <h2>上架农具</h2>
    <router-link to="/profile">← 返回个人中心</router-link>
    <input v-model="toolName" placeholder="工具名" />
    <input v-model="toolUnit" placeholder="单位" />
    <input v-model="toolPrice" type="number" step="0.01" placeholder="租金" />
    <input v-model="toolStock" type="number" placeholder="库存" />
    <textarea v-model="toolDescription" placeholder="描述"></textarea>
    <button @click="publishTool">上架</button>
  </div>
</template>
