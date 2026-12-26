<script setup>
import { onMounted, ref } from 'vue'
import axios from 'axios'
import { safeResourceUrl } from '../utils/richContent'

const categories = ref([])
const loading = ref(true)
const loadError = ref('')

async function loadCategories() {
  try {
    const response = await axios.get('/api/produce-categories')
    if (!Array.isArray(response.data?.data)) {
      throw new Error('产品中心返回数据格式异常')
    }
    categories.value = response.data.data
  } catch (error) {
    loadError.value = error.response?.data?.message || error.message || '产品中心暂时无法加载'
  } finally {
    loading.value = false
  }
}

onMounted(loadCategories)
</script>

<template>
  <section class="catalog-page">
    <header class="catalog-heading">
      <p class="catalog-eyebrow">椒点 · 农产品展示</p>
      <h1>产品中心</h1>
      <p>浏览合作社农产品分类，了解产品介绍与供货信息。</p>
    </header>

    <p v-if="loading" class="catalog-feedback">正在加载产品品类…</p>
    <p v-else-if="loadError" class="catalog-feedback catalog-error" role="alert">{{ loadError }}</p>
    <div v-else-if="categories.length" class="produce-category-grid">
      <router-link
        v-for="category in categories"
        :key="category.id"
        class="produce-category-card"
        :to="`/produce/${category.slug}`"
      >
        <img
          :src="safeResourceUrl(category.image) || '/images/home-banner-1.png'"
          :alt="`${category.name}品类展示`"
        />
        <div class="produce-category-copy">
          <h2>{{ category.name }}</h2>
          <span>查看品类介绍 <span aria-hidden="true">→</span></span>
        </div>
      </router-link>
    </div>
    <div v-else class="catalog-empty-state">
      <strong>暂时没有产品品类</strong>
      <span>管理员添加农产品分类后，将显示在这里。</span>
    </div>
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
