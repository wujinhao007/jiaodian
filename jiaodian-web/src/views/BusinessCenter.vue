<script setup>
import { computed, onMounted, ref } from 'vue'
import axios from 'axios'
import HeroCarousel from '../components/HeroCarousel.vue'
import SiteFooter from '../components/SiteFooter.vue'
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
    imagePosition: 'center 20%',
    alt: product.name,
    title: product.name,
    description: `农资预定 · ${product.category || '合作社农资'} · ${product.price} 元/${product.unit} · 库存 ${product.stock} ${product.unit}`,
    buttonText: '查看农资并预定',
    href: `/products/${product.id}`
  }))
  const toolSlides = featuredTools.value.slice(0, 2).map((tool) => ({
    id: `tool-${tool.id}`,
    image: safeResourceUrl(tool.image) || '/images/home-banner-3.png',
    imagePosition: 'center 20%',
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
  <div class="business-page">
    <HeroCarousel
      :slides="carouselSlides"
      label="业务办理推荐"
      eyebrow="纳雍县八零版种养殖农民专业合作社"
    />

    <div class="home-service-strip" aria-label="业务办理导航">
      <router-link to="/products"><b>01</b> 农资预定</router-link>
      <i></i>
      <router-link to="/tools"><b>02</b> 农具租借</router-link>
      <i></i>
      <span><b>03</b> 审核通过后办理领取</span>
    </div>

    <section class="home-section business-choose-section">
      <header class="home-section-heading">
        <p class="home-section-kicker">COOPERATIVE SERVICES</p>
        <h2>选择要办理的业务</h2>
        <p>先选择业务类型，再查看下方对应的农资与农具内容。</p>
      </header>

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
    </section>

    <section id="business-products" class="home-section home-products-section">
      <header class="home-section-heading home-section-heading-row">
        <div>
          <p class="home-section-kicker">SUPPLIES</p>
          <h2>农资预定 · 精选农资</h2>
          <p>合作社当前可预定的农资，点击即可查看详情并提交申请。</p>
        </div>
        <router-link class="home-text-link" to="/products">查看全部农资 <span>→</span></router-link>
      </header>

      <p v-if="productsLoading" class="home-feedback">正在加载农资信息…</p>
      <p v-else-if="productsError" class="home-feedback home-feedback-error" role="alert">{{ productsError }}</p>
      <p v-else-if="featuredProducts.length === 0" class="home-feedback">暂无农资上架，欢迎稍后再来查看。</p>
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

    <section id="business-tools" class="home-section">
      <header class="home-section-heading home-section-heading-row">
        <div>
          <p class="home-section-kicker">TOOLS</p>
          <h2>农具租借 · 精选农具</h2>
          <p>选择租借日期与时间后提交申请，审核通过即可使用。</p>
        </div>
        <router-link class="home-text-link" to="/tools">查看全部农具 <span>→</span></router-link>
      </header>

      <p v-if="toolsLoading" class="home-feedback">正在加载农具信息…</p>
      <p v-else-if="toolsError" class="home-feedback home-feedback-error" role="alert">{{ toolsError }}</p>
      <p v-else-if="featuredTools.length === 0" class="home-feedback">暂无农具上架，欢迎稍后再来查看。</p>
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

    <SiteFooter />
  </div>
</template>

<style scoped>
.business-choose-section {
  padding-top: 76px;
  padding-bottom: 60px;
}

.business-category-list {
  display: grid;
  grid-template-columns: repeat(2, minmax(0, 1fr));
  gap: 18px;
}

.business-category-card {
  display: flex;
  min-height: 124px;
  align-items: center;
  gap: 18px;
  padding: 22px 24px;
  border: 1px solid #e6ebdf;
  border-radius: 12px;
  color: #263e2e;
  background: #fff;
  box-shadow: 0 12px 30px rgba(31, 57, 39, 0.06);
  text-decoration: none;
  transition: border-color 160ms ease, transform 160ms ease, box-shadow 160ms ease;
}

.business-category-card:hover {
  transform: translateY(-3px);
  border-color: #b6cc9b;
  box-shadow: 0 18px 38px rgba(41, 73, 48, 0.1);
}

.business-category-icon {
  display: grid;
  width: 56px;
  height: 56px;
  flex: 0 0 auto;
  place-items: center;
  border-radius: 50%;
  color: #467746;
  background: #edf3df;
  font-size: 22px;
  font-weight: 800;
}

.business-category-icon.tool-icon {
  color: #99713e;
  background: #f5efdf;
}

.business-category-copy {
  display: grid;
  flex: 1;
  gap: 5px;
}

.business-category-copy strong {
  font-size: 20px;
}

.business-category-copy small {
  color: #778478;
  font-size: 13px;
  line-height: 1.7;
}

.business-category-arrow {
  flex: 0 0 auto;
  color: #829183;
  font-size: 30px;
  line-height: 1;
}

.business-item-grid {
  display: grid;
  grid-template-columns: repeat(3, minmax(0, 1fr));
  gap: 18px;
}

.business-item-card {
  overflow: hidden;
  border: 1px solid #e6ebdf;
  border-radius: 10px;
  color: inherit;
  background: #fff;
  box-shadow: 0 10px 26px rgba(31, 57, 39, 0.05);
  text-decoration: none;
  transition: border-color 160ms ease, transform 160ms ease, box-shadow 160ms ease;
}

.business-item-card:hover {
  transform: translateY(-3px);
  border-color: #b6cc9b;
  box-shadow: 0 16px 34px rgba(41, 73, 48, 0.1);
}

.business-item-image {
  display: grid;
  height: 190px;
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
  padding: 18px 20px 20px;
}

.business-item-copy h3 {
  margin: 0 0 8px;
  color: #2a4030;
  font-size: 17px;
}

.business-item-copy p {
  margin: 0 0 6px;
  color: #597e4d;
  font-size: 15px;
  font-weight: 700;
}

.business-item-copy small {
  color: #879186;
  font-size: 12px;
}

@media (max-width: 900px) {
  .business-item-grid {
    grid-template-columns: repeat(2, minmax(0, 1fr));
  }
}

@media (max-width: 760px) {
  .business-category-list {
    grid-template-columns: 1fr;
    gap: 14px;
  }

  .business-category-card {
    padding: 18px;
  }

  .business-item-grid {
    grid-template-columns: 1fr;
    gap: 14px;
  }

  .business-item-image {
    height: 160px;
  }
}
</style>
