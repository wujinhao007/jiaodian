<script setup>
import { computed, onMounted, ref } from 'vue'
import axios from 'axios'
import HeroCarousel from '../components/HeroCarousel.vue'
import SiteFooter from '../components/SiteFooter.vue'
import { safeResourceUrl } from '../utils/richContent'

const categories = ref([])
const loading = ref(true)
const loadError = ref('')

const carouselSlides = computed(() => {
  const slides = categories.value.slice(0, 4).map((category, index) => ({
    id: `produce-${category.id}`,
    image: safeResourceUrl(category.image) || `/images/home-banner-${(index % 3) + 1}.png`,
    imagePosition: 'center 20%',
    alt: `${category.name}品类展示`,
    title: category.name,
    description: category.description || '查看该品类的种植情况、产品介绍与供货信息。',
    buttonText: `查看${category.name}`,
    href: `/produce/${category.slug}`
  }))

  if (slides.length === 0) {
    slides.push({
      id: 'produce-intro',
      image: '/images/home-banner-1.png',
      imagePosition: 'center 20%',
      alt: '合作社农产品展示',
      title: '合作社农产品',
      description: '浏览合作社的农产品品类，了解产品介绍与供货信息。',
      buttonText: '查看业务办理',
      href: '/business'
    })
  }

  return slides
})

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
  <div class="produce-page">
    <HeroCarousel
      :slides="carouselSlides"
      label="产品中心推荐"
      eyebrow="纳雍县八零版种养殖农民专业合作社"
    />

    <div class="home-service-strip" aria-label="产品中心导航">
      <span><b>01</b> 选择农产品品类</span>
      <i></i>
      <span><b>02</b> 查看品类介绍</span>
      <i></i>
      <router-link to="/business"><b>03</b> 进入业务办理</router-link>
    </div>

    <section id="produce-categories" class="home-section produce-category-section">
      <header class="home-section-heading">
        <p class="home-section-kicker">PRODUCT CATEGORIES</p>
        <h2>农产品品类</h2>
        <p>合作社按品类整理农产品信息，点击品类卡片即可查看完整介绍。</p>
      </header>

      <p v-if="loading" class="home-feedback">正在加载产品品类…</p>
      <p v-else-if="loadError" class="home-feedback home-feedback-error" role="alert">{{ loadError }}</p>
      <div v-else-if="categories.length" class="produce-category-grid produce-category-grid-wide">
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

    <section class="home-contact-section">
      <div class="home-contact-card">
        <div>
          <p class="home-section-kicker">ORDER SUPPLIES</p>
          <h2>需要预定农资？</h2>
          <p>产品中心展示的是合作社种植与供货信息，农资预定与农具租借请进入业务办理。</p>
          <small>具体规格、供货与销售安排以合作社发布的信息为准。</small>
        </div>
        <div class="home-contact-actions">
          <router-link to="/business">进入业务办理 <span>→</span></router-link>
          <router-link to="/products">浏览农资目录 <span>→</span></router-link>
        </div>
      </div>
    </section>

    <SiteFooter />
  </div>
</template>

<style scoped>
.produce-category-section {
  padding-top: 76px;
  padding-bottom: 76px;
}

.produce-category-grid-wide {
  grid-template-columns: repeat(auto-fit, minmax(min(100%, 280px), 1fr));
  gap: 22px;
}

.produce-category-grid-wide .produce-category-copy h2 {
  font-size: 21px;
}

@media (max-width: 760px) {
  .produce-category-grid-wide {
    grid-template-columns: repeat(2, minmax(0, 1fr));
    gap: 14px;
  }
}

@media (max-width: 520px) {
  .produce-category-grid-wide {
    grid-template-columns: 1fr;
  }
}
</style>
