<script setup>
import { ref, watch } from 'vue'
import axios from 'axios'
import { useRoute } from 'vue-router'
import { safeResourceUrl } from '../utils/richContent'

const route = useRoute()
const category = ref(null)
const loading = ref(false)
const error = ref('')

async function loadCategory(slug) {
  loading.value = true
  category.value = null
  error.value = ''
  try {
    const response = await axios.get(`/api/produce-categories/${encodeURIComponent(slug)}`)
    category.value = response.data.data
  } catch (err) {
    error.value = err.response?.data?.message || '产品品类暂时无法加载'
  } finally {
    loading.value = false
  }
}

watch(() => route.params.category, loadCategory, { immediate: true })
</script>

<template>
  <section class="catalog-page">
    <router-link class="catalog-back-link" to="/produce">← 返回产品中心</router-link>
    <p v-if="loading" class="catalog-feedback">正在加载产品品类…</p>
    <p v-else-if="error" class="catalog-feedback catalog-error" role="alert">{{ error }}</p>
    <article v-else-if="category" class="produce-category-detail">
      <img
        :src="safeResourceUrl(category.image) || '/images/home-banner-1.png'"
        :alt="`${category.name}分类展示`"
      />
      <div>
        <p class="catalog-eyebrow">农产品分类</p>
        <h1>{{ category.name }}</h1>
        <p>{{ category.description || '暂无产品介绍。' }}</p>
        <div class="catalog-empty-state">
          <strong>产品详情</strong>
          <span>具体规格、供货与销售安排以合作社发布的信息为准。</span>
        </div>
      </div>
    </article>
  </section>
</template>

<style scoped>
.catalog-feedback {
  padding: 24px;
  color: #738276;
  text-align: center;
}

.catalog-error {
  color: #a94037;
}
</style>
