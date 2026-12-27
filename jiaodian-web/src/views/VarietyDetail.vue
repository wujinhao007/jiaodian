<script setup>
import { ref, watch } from 'vue'
import axios from 'axios'
import { useRoute } from 'vue-router'
import { safeResourceUrl } from '../utils/richContent'

const route = useRoute()
const variety = ref(null)
const loading = ref(false)
const error = ref('')

async function loadVariety(id) {
  loading.value = true
  variety.value = null
  error.value = ''
  try {
    const response = await axios.get(`/api/produce-varieties/${id}`)
    variety.value = response.data.data
  } catch (err) {
    error.value = err.response?.data?.message || '品种详情暂时无法加载'
  } finally {
    loading.value = false
  }
}

watch(() => route.params.id, loadVariety, { immediate: true })
</script>

<template>
  <div class="catalog-page">
    <header class="page-band">
      <p class="page-band-eyebrow">产品中心 · 品种详情</p>
      <h1>{{ variety?.name || '品种详情' }}</h1>
      <p>{{ variety?.description || '查看该品种的实拍图片与品种介绍。' }}</p>
    </header>
    <div class="catalog-body">
      <router-link class="catalog-back-link" :to="`/produce/${route.params.category}`">
        ← 返回分类品种列表
      </router-link>

      <p v-if="loading" class="variety-feedback">正在加载品种详情…</p>
      <p v-else-if="error" class="variety-feedback variety-error" role="alert">{{ error }}</p>
      <article v-else-if="variety" class="variety-detail">
        <img
          :src="safeResourceUrl(variety.image) || '/images/home-banner-1.png'"
          :alt="variety.name"
        />
        <div class="variety-detail-copy">
          <p class="catalog-eyebrow">品种明细</p>
          <h2>{{ variety.name }}</h2>
          <p>{{ variety.description || '暂无品种介绍。' }}</p>
          <div class="catalog-empty-state">
            <strong>种植与供货说明</strong>
            <span>具体种植安排、供货时间与销售方式以合作社发布的信息为准。</span>
          </div>
          <div class="variety-detail-actions">
            <router-link class="home-text-link" :to="`/produce/${route.params.category}`">
              查看同分类其它品种 <span aria-hidden="true">→</span>
            </router-link>
            <router-link class="home-text-link" to="/business">
              需要预定农资？进入业务办理 <span aria-hidden="true">→</span>
            </router-link>
          </div>
        </div>
      </article>
    </div>
  </div>
</template>

<style scoped>
.variety-feedback {
  padding: 24px;
  color: #738276;
  text-align: center;
}

.variety-error {
  color: #a94037;
}

.variety-detail {
  display: grid;
  grid-template-columns: minmax(0, 420px) minmax(0, 1fr);
  gap: 30px;
  margin-top: 22px;
  padding: 24px;
  border: 1px solid #e6ebdf;
  border-radius: 14px;
  background: #fff;
  box-shadow: 0 14px 34px rgba(31, 57, 39, 0.07);
}

.variety-detail > img {
  display: block;
  width: 100%;
  height: 100%;
  max-height: 420px;
  border-radius: 12px;
  object-fit: cover;
}

.variety-detail-copy {
  display: grid;
  align-content: start;
  gap: 14px;
}

.variety-detail-copy h2 {
  margin: 0;
  color: #203b2b;
  font-size: clamp(24px, 3.4vw, 32px);
}

.variety-detail-copy > p {
  margin: 0;
  color: #5d6f61;
  font-size: 15px;
  line-height: 1.85;
  white-space: pre-wrap;
}

.variety-detail-actions {
  display: flex;
  flex-wrap: wrap;
  gap: 18px;
}

@media (max-width: 760px) {
  .variety-detail {
    grid-template-columns: 1fr;
    gap: 18px;
    padding: 18px;
  }

  .variety-detail > img {
    max-height: 260px;
  }
}
</style>
