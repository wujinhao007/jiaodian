<script setup>
import { ref, onMounted } from 'vue'
import axios from 'axios'

const products = ref([])
const loading = ref(true)
const error = ref('')

/**
 * 请求农资目录 API，并把服务端返回的产品列表保存到响应式状态。
 */
async function loadProducts() {
  try {
    const res = await axios.get('/api/products')
    products.value = res.data.data
  } catch (err) {
    error.value = err.response?.data?.message || '农资目录暂时无法加载'
  } finally {
    loading.value = false
  }
}

// 页面首次显示时加载农资目录。
onMounted(loadProducts)
</script>

<template>
  <div>
    <h2>农资列表</h2>
    <p v-if="loading">正在加载农资目录…</p>
    <p v-else-if="error" role="alert">{{ error }}</p>
    <p v-else-if="products.length === 0">暂无可展示的农资。</p>
    <ul>
      <li v-for="p in products" :key="p.id">
        <router-link :to="'/products/' + p.id">
          {{ p.name }} —— {{ p.price }} 元/{{ p.unit }}
        </router-link>
      </li>
    </ul>
  </div>
</template>
