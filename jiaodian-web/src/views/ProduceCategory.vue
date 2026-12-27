<script setup>
import { ref, watch } from 'vue'
import axios from 'axios'
import { useRoute } from 'vue-router'
import { safeResourceUrl } from '../utils/richContent'

const route = useRoute()
const category = ref(null)
const varieties = ref([])
const loading = ref(false)
const error = ref('')
const varietiesLoading = ref(false)
const varietiesError = ref('')

async function loadCategory(slug) {
  loading.value = true
  category.value = null
  varieties.value = []
  error.value = ''
  varietiesError.value = ''
  try {
    const response = await axios.get(`/api/produce-categories/${encodeURIComponent(slug)}`)
    category.value = response.data.data
  } catch (err) {
    error.value = err.response?.data?.message || '产品品类暂时无法加载'
  } finally {
    loading.value = false
  }
}

async function loadVarieties(slug) {
  varietiesLoading.value = true
  try {
    const response = await axios.get(`/api/produce-categories/${encodeURIComponent(slug)}/varieties`)
    varieties.value = Array.isArray(response.data?.data) ? response.data.data : []
  } catch (err) {
    varietiesError.value = err.response?.data?.message || '品种明细暂时无法加载'
  } finally {
    varietiesLoading.value = false
  }
}

watch(() => route.params.category, (slug) => {
  loadCategory(slug)
  loadVarieties(slug)
}, { immediate: true })
</script>

<template>
  <div class="catalog-page">
    <header class="page-band">
      <p class="page-band-eyebrow">产品中心 · 农产品分类</p>
      <h1>{{ category?.name || '农产品分类' }}</h1>
      <p>{{ category?.description || '查看该品类的产品介绍与供货信息。' }}</p>
    </header>
    <div class="catalog-body">
      <router-link class="catalog-back-link" to="/produce">← 返回产品中心</router-link>
      <p v-if="loading" class="catalog-feedback">正在加载产品品类…</p>
      <p v-else-if="error" class="catalog-feedback catalog-error" role="alert">{{ error }}</p>
      <template v-else-if="category">
        <article class="produce-category-detail">
          <img
            :src="safeResourceUrl(category.image) || '/images/home-banner-1.png'"
            :alt="`${category.name}分类展示`"
          />
          <div>
            <p class="catalog-eyebrow">农产品分类</p>
            <h2>{{ category.name }}</h2>
            <p>{{ category.description || '暂无产品介绍。' }}</p>
            <div class="catalog-empty-state">
              <strong>产品详情</strong>
              <span>具体规格、供货与销售安排以合作社发布的信息为准。</span>
            </div>
          </div>
        </article>

        <section class="variety-section" aria-labelledby="variety-title">
          <header class="variety-heading">
            <p class="catalog-eyebrow">品种明细</p>
            <h2 id="variety-title">{{ category.name }}的主要品种</h2>
            <p>收录该品类下的具体品种，包含实拍图片与品种介绍。</p>
          </header>

          <p v-if="varietiesLoading" class="catalog-feedback">正在加载品种明细…</p>
          <p v-else-if="varietiesError" class="catalog-feedback catalog-error" role="alert">{{ varietiesError }}</p>
          <div v-else-if="varieties.length" class="variety-grid">
            <router-link
              v-for="variety in varieties"
              :key="variety.id"
              class="variety-card"
              :to="`/produce/${route.params.category}/variety/${variety.id}`"
            >
              <img
                :src="safeResourceUrl(variety.image) || '/images/home-banner-1.png'"
                :alt="variety.name"
                loading="lazy"
                decoding="async"
              />
              <div class="variety-card-copy">
                <h3>{{ variety.name }}</h3>
                <p>{{ variety.description || '暂无品种介绍。' }}</p>
                <span class="variety-card-more">查看品种详情 <span aria-hidden="true">→</span></span>
              </div>
            </router-link>
          </div>
          <div v-else class="catalog-empty-state">
            <strong>暂无品种明细</strong>
            <span>管理员在「产品中心管理」中添加品种后，将显示在这里。</span>
          </div>
        </section>
      </template>
    </div>
  </div>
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

.variety-section {
  margin-top: 46px;
  padding-top: 34px;
  border-top: 1px solid #e6ebdf;
}

.variety-heading {
  display: grid;
  gap: 8px;
  margin-bottom: 22px;
}

.variety-heading h2 {
  margin: 0;
  color: #203b2b;
  font-size: clamp(22px, 3vw, 28px);
}

.variety-heading > p:last-child {
  margin: 0;
  color: #738276;
  font-size: 14px;
}

.variety-grid {
  display: grid;
  grid-template-columns: repeat(auto-fit, minmax(min(100%, 260px), 1fr));
  gap: 20px;
}

.variety-card {
  display: block;
  overflow: hidden;
  border: 1px solid #e6ebdf;
  border-radius: 12px;
  color: inherit;
  background: #fff;
  box-shadow: 0 12px 30px rgba(31, 57, 39, 0.06);
  text-decoration: none;
  transition: transform 160ms ease, border-color 160ms ease, box-shadow 160ms ease;
}

.variety-card:hover {
  transform: translateY(-3px);
  border-color: #b6cc9b;
  box-shadow: 0 18px 38px rgba(41, 73, 48, 0.12);
}

.variety-card img {
  display: block;
  width: 100%;
  height: 200px;
  object-fit: cover;
}

.variety-card-copy {
  padding: 18px 20px 20px;
}

.variety-card-copy h3 {
  margin: 0 0 8px;
  color: #2a4030;
  font-size: 18px;
}

.variety-card-copy p {
  margin: 0;
  color: #6b7b6d;
  font-size: 13px;
  line-height: 1.8;
}

.variety-card-more {
  display: inline-flex;
  align-items: center;
  gap: 6px;
  margin-top: 12px;
  color: #47764b;
  font-size: 13px;
  font-weight: 700;
}

@media (max-width: 640px) {
  .variety-grid {
    grid-template-columns: 1fr;
  }
}
</style>
