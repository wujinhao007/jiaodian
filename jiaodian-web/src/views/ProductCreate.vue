<script setup>
import { ref } from 'vue'
import axios from 'axios'

const name = ref('')
const category = ref('')
const unit = ref('')
const price = ref('')
const stock = ref('')
const description = ref('')

async function publishProduct() {
  const token = localStorage.getItem('token')
  try {
    await axios.post('/api/products', {
      name: name.value,
      category: category.value,
      unit: unit.value,
      price: price.value,
      stock: stock.value,
      description: description.value
    }, {
      headers: { Authorization: 'Bearer ' + token }
    })
    alert('上架成功')
    name.value = ''
    category.value = ''
    unit.value = ''
    price.value = ''
    stock.value = ''
    description.value = ''
  } catch (err) {
    alert('上架失败')
  }
}
</script>

<template>
  <div>
    <h2>上架农资</h2>
    <router-link to="/admin">← 返回管理后台</router-link>
    <input v-model="name" placeholder="名称" />
    <input v-model="category" placeholder="类别" />
    <input v-model="unit" placeholder="单位" />
    <input v-model="price" type="number" step="0.01" placeholder="价格" />
    <input v-model="stock" type="number" placeholder="库存" />
    <textarea v-model="description" placeholder="描述"></textarea>
    <button @click="publishProduct">上架</button>
  </div>
</template>
