<script setup>
import { computed, onMounted, ref } from 'vue'
import axios from 'axios'
import HeroCarousel from '../components/HeroCarousel.vue'
import { safeResourceUrl } from '../utils/richContent'

const products = ref([])
const tools = ref([])
const productsLoading = ref(true)
const toolsLoading = ref(true)
const productsError = ref('')
const toolsError = ref('')
const featuredProducts = computed(() => products.value.slice(0, 3))
const featuredTools = computed(() => tools.value.slice(0, 3))
const carouselSlides = computed(() => {
  const productSlides = featuredProducts.value.slice(0, 2).map((product) => ({
    id: `product-${product.id}`,
    image: safeResourceUrl(product.image) || '/images/home-banner-1.png',
    alt: product.name,
    title: product.name,
    description: `农资预定 · ${product.category || '合作社农资'} · ${product.price} 元/${product.unit} · 库存 ${product.stock} ${product.unit}`,
    buttonText: '查看农资并预定',
    href: `/products/${product.id}`
  }))
  const toolSlides = featuredTools.value.slice(0, 2).map((tool) => ({
    id: `tool-${tool.id}`,
    image: safeResourceUrl(tool.image) || '/images/home-banner-3.png',
    alt: tool.name,
    title: tool.name,
    description: `农具租借 · ${tool.price} 元/${tool.unit} · 可租库存 ${tool.stock} ${tool.unit}`,
    buttonText: '查看农具并租借',
    href: `/tools/${tool.id}`
  }))

  if (!productSlides.length) {
    productSlides.push({
      id: 'products-intro',
      image: '/images/home-banner-1.png',
      imagePosition: 'center 20%',
      alt: '合作社农资服务',
      title: '农资预定',
      description: '浏览合作社农资目录，查看商品信息、价格与库存，在线提交预定。',
      buttonText: '查看农资目录',
      href: '/products'
    })
  }
  if (!toolSlides.length) {
    toolSlides.push({
      id: 'tools-intro',
      image: '/images/home-banner-3.png',
      imagePosition: 'center 20%',
      alt: '合作社农具租借服务',
      title: '农具租借',
      description: '查看农具图片、租金和库存，选择租借日期与时间后提交申请。',
      buttonText: '查看农具目录',
      href: '/tools'
    })
  }

  return [...productSlides, ...toolSlides]
})

async function loadProducts() {
  try {
    const response = await axios.get('/api/products')
    if (!Array.isArray(response.data?.data)) {
      throw new Error('农资目录返回数据格式异常')
    }
    products.value = response.data.data
  } catch (err) {
    productsError.value = err.response?.data?.message || err.message || '农资信息暂时无法加载'
  } finally {
    productsLoading.value = false
  }
}

async function loadTools() {
  try {
    const response = await axios.get('/api/tools')
    if (!Array.isArray(response.data?.data)) {
      throw new Error('农具目录返回数据格式异常')
    }
    tools.value = response.data.data
  } catch (err) {
    toolsError.value = err.response?.data?.message || err.message || '农具信息暂时无法加载'
  } finally {
    toolsLoading.value = false
  }
}

onMounted(() => {
  loadProducts()
  loadTools()
})
</script>

<template>
  <section class="business-center">
    <header class="business-heading">
      <p class="business-eyebrow">椒点 · 农业合作社服务</p>
      <h1>业务办理</h1>
      <p>选择农资预定或农具租借，也可以先浏览下方的服务内容和在售商品。</p>
    </header>

    <HeroCarousel
      :slides="carouselSlides"
      label="业务办理推荐"
      eyebrow="椒点 · 合作社服务"
    />

    <nav class="business-category-list" aria-label="业务办理分类">
      <router-link to="/products" class="business-category-card">
        <span class="business-category-icon" aria-hidden="true">资</span>
        <span class="business-category-copy">
          <strong>农资预定</strong>
          <small>浏览农资、查看库存和价格，选择商品后提交预定。</small>
        </span>
        <span class="business-category-arrow" aria-hidden="true">›</span>
      </router-link>
      <router-link to="/tools" class="business-category-card">
        <span class="business-category-icon tool-icon" aria-hidden="true">具</span>
        <span class="business-category-copy">
          <strong>农具租借</strong>
          <small>查看农具图片、租金和库存，再选择租借日期与时间。</small>
        </span>
        <span class="business-category-arrow" aria-hidden="true">›</span>
      </router-link>
    </nav>

    <section class="business-feature-section">
      <header class="business-section-heading">
        <div>
          <p class="business-eyebrow">SUPPLIES</p>
          <h2>农资预定 · 农资展示</h2>
        </div>
        <router-link to="/products">查看全部农资 →</router-link>
      </header>
      <p v-if="productsLoading" class="business-state">正在加载农资信息…</p>
      <p v-else-if="productsError" class="business-state business-error" role="alert">{{ productsError }}</p>
      <p v-else-if="featuredProducts.length === 0" class="business-state">暂无农资上架。</p>
      <div v-else class="business-item-grid">
        <router-link
          v-for="product in featuredProducts"
          :key="product.id"
          :to="`/products/${product.id}`"
          class="business-item-card"
        >
          <div class="business-item-image">
            <img v-if="safeResourceUrl(product.image)" :src="safeResourceUrl(product.image)" :alt="product.name" />
            <span v-else>农资</span>
          </div>
          <div class="business-item-copy">
            <h3>{{ product.name }}</h3>
            <p>{{ product.category }} · {{ product.price }} 元/{{ product.unit }}</p>
            <small>库存 {{ product.stock }} {{ product.unit }}</small>
          </div>
        </router-link>
      </div>
    </section>

    <section class="business-feature-section">
      <header class="business-section-heading">
        <div>
          <p class="business-eyebrow">TOOLS</p>
          <h2>农具租借 · 农具展示</h2>
        </div>
        <router-link to="/tools">查看全部农具 →</router-link>
      </header>
      <p v-if="toolsLoading" class="business-state">正在加载农具信息…</p>
      <p v-else-if="toolsError" class="business-state business-error" role="alert">{{ toolsError }}</p>
      <p v-else-if="featuredTools.length === 0" class="business-state">暂无农具上架。</p>
      <div v-else class="business-item-grid">
        <router-link
          v-for="tool in featuredTools"
          :key="tool.id"
          :to="`/tools/${tool.id}`"
          class="business-item-card"
        >
          <div class="business-item-image">
            <img v-if="safeResourceUrl(tool.image)" :src="safeResourceUrl(tool.image)" :alt="tool.name" />
            <span v-else>农具</span>
          </div>
          <div class="business-item-copy">
            <h3>{{ tool.name }}</h3>
            <p>{{ tool.price }} 元/{{ tool.unit }}</p>
            <small>可租库存 {{ tool.stock }} {{ tool.unit }}</small>
          </div>
        </router-link>
      </div>
    </section>
  </section>
</template>

<style scoped>
.business-center {
  width: min(100%, 1080px);
  margin: 0 auto;
}

.business-heading {
  margin: 8px 0 26px;
}

.business-eyebrow {
  margin: 0 0 7px;
  color: #34784c;
  font-size: 12px;
  font-weight: 800;
  letter-spacing: 0.1em;
}

.business-heading h1,
.business-section-heading h2 {
  margin: 0;
  color: #1c3929;
}

.business-heading h1 {
  font-size: clamp(28px, 4vw, 40px);
}

.business-heading > p:last-child {
  margin: 10px 0 0;
  color: #66776c;
  line-height: 1.8;
}

.business-category-list {
  display: grid;
  grid-template-columns: repeat(2, minmax(0, 1fr));
  gap: 14px;
}

.business-category-card {
  display: flex;
  min-height: 112px;
  align-items: center;
  gap: 16px;
  padding: 18px;
  border: 1px solid #e3e9dd;
  border-radius: 16px;
  color: #1c3929;
  background: #fff;
  box-shadow: 0 10px 30px rgba(31, 57, 39, 0.06);
  text-decoration: none;
  transition: border-color 150ms ease, transform 150ms ease, box-shadow 150ms ease;
}

.business-category-card:hover,
.business-item-card:hover {
  transform: translateY(-2px);
  border-color: #b8d0b8;
  box-shadow: 0 15px 32px rgba(31, 57, 39, 0.1);
}

.business-category-icon {
  display: grid;
  width: 48px;
  height: 48px;
  flex: 0 0 auto;
  place-items: center;
  border-radius: 14px;
  color: #2f7047;
  background: #edf4e8;
  font-size: 20px;
  font-weight: 800;
}

.business-category-icon.tool-icon {
  color: #8b6928;
  background: #f8f1df;
}

.business-category-copy {
  display: grid;
  flex: 1;
  gap: 4px;
}

.business-category-copy strong {
  font-size: 18px;
}

.business-category-copy small {
  color: #738276;
  font-size: 13px;
  line-height: 1.6;
}

.business-category-arrow {
  color: #47815a;
  font-size: 28px;
}

.business-feature-section {
  margin-top: 36px;
}

.business-section-heading {
  display: flex;
  align-items: end;
  justify-content: space-between;
  gap: 16px;
  margin-bottom: 14px;
}

.business-section-heading h2 {
  font-size: clamp(19px, 3vw, 24px);
}

.business-section-heading a {
  flex: 0 0 auto;
  color: #34784c;
  font-size: 13px;
}

.business-item-grid {
  display: grid;
  grid-template-columns: repeat(auto-fit, minmax(min(100%, 220px), 1fr));
  gap: 14px;
}

.business-item-card {
  overflow: hidden;
  border: 1px solid #e3e9dd;
  border-radius: 14px;
  color: inherit;
  background: #fff;
  box-shadow: 0 8px 24px rgba(31, 57, 39, 0.05);
  text-decoration: none;
  transition: border-color 150ms ease, transform 150ms ease, box-shadow 150ms ease;
}

.business-item-image {
  display: grid;
  height: 150px;
  place-items: center;
  overflow: hidden;
  color: #789179;
  background: #edf4e8;
  font-size: 24px;
  font-weight: 800;
}

.business-item-image img {
  width: 100%;
  height: 100%;
  object-fit: cover;
}

.business-item-copy {
  padding: 14px 16px 16px;
}

.business-item-copy h3 {
  margin: 0 0 6px;
  color: #203b2b;
  font-size: 16px;
}

.business-item-copy p {
  margin: 0 0 5px;
  color: #34784c;
  font-weight: 700;
}

.business-item-copy small {
  color: #738276;
}

.business-state {
  padding: 18px;
  color: #738276;
}

.business-error {
  color: #a94037;
}

@media (max-width: 640px) {
  .business-category-list {
    grid-template-columns: 1fr;
  }

  .business-section-heading {
    align-items: flex-start;
  }
}

@media (max-width: 420px) {
  .business-section-heading {
    flex-direction: column;
    gap: 8px;
  }
}
</style>
