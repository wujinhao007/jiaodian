<script setup>
import { computed, onMounted, onUnmounted, ref } from 'vue'
import axios from 'axios'
import homeBanners from '../config/homeBanners'
import SiteFooter from '../components/SiteFooter.vue'
import ImageLightbox from '../components/ImageLightbox.vue'
import { parseRichContent, safeResourceUrl } from '../utils/richContent'

const activeSlideIndex = ref(0)
const products = ref([])
const newsItems = ref([])
const galleryItems = ref([])
const productsLoading = ref(true)
const newsLoading = ref(true)
const galleryLoading = ref(true)
const productsError = ref('')
const newsError = ref('')
const galleryError = ref('')
const activeGalleryImage = ref(null)
const enabledBanners = computed(() => homeBanners
  .filter((banner) => banner.enabled)
  .slice()
  .sort((first, second) => first.order - second.order))
const activeBanner = computed(() => enabledBanners.value[activeSlideIndex.value])
let autoplayTimer

function showSlide(index) {
  const count = enabledBanners.value.length
  if (count === 0) {
    return
  }
  activeSlideIndex.value = (index + count) % count
}

function stopAutoplay() {
  if (autoplayTimer) {
    clearInterval(autoplayTimer)
    autoplayTimer = undefined
  }
}

function startAutoplay() {
  stopAutoplay()
  if (enabledBanners.value.length > 1) {
    autoplayTimer = setInterval(() => {
      showSlide(activeSlideIndex.value + 1)
    }, 5000)
  }
}

function selectSlide(index) {
  showSlide(index)
  startAutoplay()
}

async function loadProducts() {
  try {
    const response = await axios.get('/api/products')
    if (!Array.isArray(response.data?.data)) {
      throw new Error('农资目录返回数据格式异常')
    }
    products.value = response.data.data.slice(0, 4)
  } catch (error) {
    productsError.value = error.response?.data?.message || error.message || '农资目录暂时无法加载'
  } finally {
    productsLoading.value = false
  }
}

async function loadNews() {
  try {
    const response = await axios.get('/api/notifications')
    if (!Array.isArray(response.data?.data)) {
      throw new Error('新闻列表返回数据格式异常')
    }
    newsItems.value = response.data.data.slice(0, 3)
  } catch (error) {
    newsError.value = error.response?.data?.message || error.message || '新闻暂时无法加载'
  } finally {
    newsLoading.value = false
  }
}

async function loadGallery() {
  try {
    const response = await axios.get('/api/gallery-photos')
    if (!Array.isArray(response.data?.data)) {
      throw new Error('图集返回数据格式异常')
    }
    galleryItems.value = response.data.data
  } catch (error) {
    galleryError.value = error.response?.data?.message || error.message || '精美图集暂时无法加载'
  } finally {
    galleryLoading.value = false
  }
}

function formatDate(value) {
  const date = new Date(value)
  if (Number.isNaN(date.getTime())) {
    return value
  }
  return new Intl.DateTimeFormat('zh-CN', {
    year: 'numeric',
    month: '2-digit',
    day: '2-digit',
  }).format(date)
}

function previewContent(value) {
  return parseRichContent(value).map((part) => part.text).join('')
}

/**
 * 打开图集大图预览。
 * @param {object} image 图集记录
 */
function openGallery(image) {
  activeGalleryImage.value = {
    src: safeResourceUrl(image.image) || '/images/home-banner-1.png',
    alt: image.title,
    title: image.title,
    description: image.description,
    video: safeResourceUrl(image.video) || ''
  }
}

onMounted(() => {
  startAutoplay()
  loadProducts()
  loadNews()
  loadGallery()
})

onUnmounted(stopAutoplay)
</script>

<template>
  <div class="home-page">
    <section
      v-if="activeBanner"
      class="home-hero"
      aria-roledescription="轮播图"
      aria-label="首页推荐"
      @mouseenter="stopAutoplay"
      @mouseleave="startAutoplay"
      @focusin="stopAutoplay"
      @focusout="startAutoplay"
    >
      <Transition name="home-banner-image" mode="out-in">
        <img
          :key="activeBanner.id"
          class="home-hero-image"
          :src="activeBanner.image"
          :alt="activeBanner.alt"
          :style="{ objectPosition: activeBanner.imagePosition }"
        />
      </Transition>
      <div class="home-hero-shade"></div>
      <div class="home-hero-copy" aria-live="polite">
        <Transition name="home-banner-copy" mode="out-in">
          <div :key="activeBanner.id" class="home-hero-copy-content">
            <p class="home-eyebrow"><span></span> 纳雍县八零版种养殖农民专业合作社</p>
            <h1>{{ activeBanner.title }}</h1>
            <p class="home-lead">{{ activeBanner.description }}</p>
            <router-link class="home-primary" :to="activeBanner.href">
              {{ activeBanner.buttonText }} <span>→</span>
            </router-link>
          </div>
        </Transition>
      </div>
      <button
        v-if="enabledBanners.length > 1"
        class="home-banner-arrow home-banner-previous"
        type="button"
        aria-label="上一张轮播图"
        @click="selectSlide(activeSlideIndex - 1)"
      >
        <span aria-hidden="true">‹</span>
      </button>
      <button
        v-if="enabledBanners.length > 1"
        class="home-banner-arrow home-banner-next"
        type="button"
        aria-label="下一张轮播图"
        @click="selectSlide(activeSlideIndex + 1)"
      >
        <span aria-hidden="true">›</span>
      </button>
      <div v-if="enabledBanners.length > 1" class="home-banner-indicators" aria-label="选择轮播图">
        <button
          v-for="(banner, index) in enabledBanners"
          :key="banner.id"
          type="button"
          :class="{ active: index === activeSlideIndex }"
          :aria-label="`第 ${index + 1} 张：${banner.title}`"
          :aria-current="index === activeSlideIndex ? 'true' : undefined"
          @click="selectSlide(index)"
        ></button>
      </div>
      <div class="home-banner-count" aria-hidden="true">
        <span>{{ String(activeSlideIndex + 1).padStart(2, '0') }}</span>
        <i></i>
        {{ String(enabledBanners.length).padStart(2, '0') }}
      </div>
    </section>

    <section v-else class="home-hero home-hero-empty" aria-label="首页推荐">
      <div class="home-hero-copy">
        <h1>纳雍县八零版种养殖农民专业合作社</h1>
        <p class="home-lead">农资信息清晰可查，农具申请在线办理，让合作社服务触手可及。</p>
        <router-link class="home-primary" to="/products">浏览农资目录 <span>→</span></router-link>
      </div>
    </section>

    <div class="home-service-strip" aria-label="平台服务流程">
      <span><b>01</b> 浏览农资信息</span>
      <i></i>
      <span><b>02</b> 在线提交申请</span>
      <i></i>
      <span><b>03</b> 跟进办理进度</span>
    </div>

    <section id="services" class="home-section home-services-section">
      <header class="home-section-heading">
        <p class="home-section-kicker">COOPERATIVE SERVICES</p>
        <h2>把常用农事服务，办得更简单</h2>
        <p>为农户提供便捷的线上信息查询与申请入口。</p>
      </header>
      <div class="home-service-grid">
        <router-link to="/products" class="home-service-card">
          <span class="home-service-number">01 / SUPPLIES</span>
          <span class="home-service-icon">苗</span>
          <h3>农资预定</h3>
          <p>查看农资目录、价格与库存，登录后提交预定申请。</p>
          <span class="home-card-link">浏览农资 <b>→</b></span>
        </router-link>
        <router-link to="/tools" class="home-service-card">
          <span class="home-service-number">02 / EQUIPMENT</span>
          <span class="home-service-icon home-tool-icon">具</span>
          <h3>农具租借</h3>
          <p>了解农具信息与可用数量，提交租借申请并等待审核。</p>
          <span class="home-card-link">查看农具 <b>→</b></span>
        </router-link>
        <router-link to="/news" class="home-service-card">
          <span class="home-service-number">03 / UPDATES</span>
          <span class="home-service-icon home-notice-icon">告</span>
          <h3>新闻通知</h3>
          <p>浏览合作社通知与农业行业新闻。</p>
          <span class="home-card-link">查看新闻 <b>→</b></span>
        </router-link>
      </div>
    </section>

    <section id="products" class="home-section home-products-section">
      <header class="home-section-heading home-section-heading-row">
        <div>
          <p class="home-section-kicker">SUPPLIES CENTER</p>
          <h2>农资产品</h2>
          <p>先浏览目录和库存，登录后即可提交预定申请。</p>
        </div>
        <router-link class="home-text-link" to="/products">查看全部农资 <span>→</span></router-link>
      </header>
      <p v-if="productsLoading" class="home-feedback">正在加载农资目录…</p>
      <p v-else-if="productsError" class="home-feedback home-feedback-error" role="alert">{{ productsError }}</p>
      <div v-else-if="products.length" class="home-product-grid">
        <router-link
          v-for="(product, index) in products"
          :key="product.id"
          :to="`/products/${product.id}`"
          class="home-product-card"
        >
          <div class="home-product-art" :class="`tone-${index % 4}`" aria-hidden="true">
            <span>{{ product.name?.slice(0, 2) || '农资' }}</span>
            <i></i>
          </div>
          <div class="home-product-copy">
            <h3>{{ product.name }}</h3>
            <p>{{ product.price }} <small>元 / {{ product.unit }}</small></p>
            <span>库存 {{ product.stock }} {{ product.unit || '' }}</span>
          </div>
        </router-link>
      </div>
      <p v-else class="home-feedback">暂无农资上架，欢迎稍后再来查看。</p>
    </section>

    <section id="about" class="home-about-section">
      <div class="home-about-art" aria-hidden="true">
        <div class="about-sun"></div>
        <div class="about-hill about-hill-back"></div>
        <div class="about-hill about-hill-front"></div>
        <div class="about-field-lines"></div>
        <span class="about-leaf about-leaf-one"></span>
        <span class="about-leaf about-leaf-two"></span>
      </div>
      <div class="home-about-copy">
        <p class="home-section-kicker">ABOUT JIAODIAN</p>
        <h2>让信息走近农户<br />让服务连接田间</h2>
        <p>纳雍县八零版种养殖农民专业合作社围绕合作社日常服务建设，支持农资目录查询、农具租借申请与合作社通知、行业新闻浏览。登录后，农户可以提交申请、查看办理状态；管理员可以在线审核并维护服务信息。</p>
        <router-link class="home-about-link" to="/about">了解合作社服务 <span>→</span></router-link>
      </div>
    </section>

    <section id="gallery" class="home-gallery-section" aria-labelledby="gallery-title">
      <header class="home-section-heading">
        <p class="home-section-kicker">FROM OUR FIELDS</p>
        <h2 id="gallery-title">精美图集</h2>
        <p>走进田间，看看合作社农产品的生长与收获。</p>
      </header>
      <p v-if="galleryLoading" class="home-feedback">正在加载图集…</p>
      <p v-else-if="galleryError" class="home-feedback home-feedback-error" role="alert">{{ galleryError }}</p>
      <div v-else-if="galleryItems.length" class="home-gallery-grid">
        <figure v-for="image in galleryItems" :key="image.id" class="home-gallery-card">
          <img
            :src="safeResourceUrl(image.image) || '/images/home-banner-1.png'"
            :alt="image.title"
            loading="lazy"
            decoding="async"
          />
          <button
            class="home-gallery-open"
            type="button"
            :aria-label="`放大查看：${image.title}`"
            @click="openGallery(image)"
          ></button>
          <figcaption>
            <strong>{{ image.title }}</strong>
            <span v-if="image.description">{{ image.description }}</span>
          </figcaption>
        </figure>
      </div>
      <p v-else class="home-feedback">图集内容正在整理中，敬请期待。</p>
      <ImageLightbox :image="activeGalleryImage" @close="activeGalleryImage = null" />
    </section>

    <section id="news" class="home-section home-notices-section">
      <header class="home-section-heading home-section-heading-row">
        <div>
          <p class="home-section-kicker">LATEST UPDATES</p>
          <h2>新闻通知</h2>
          <p>合作社通知与行业新闻，一站查看。</p>
        </div>
        <router-link class="home-text-link" to="/news">更多新闻 <span>→</span></router-link>
      </header>
      <p v-if="newsLoading" class="home-feedback">正在加载新闻…</p>
      <p v-else-if="newsError" class="home-feedback home-feedback-error" role="alert">{{ newsError }}</p>
      <div v-else-if="newsItems.length" class="home-notice-list">
        <article v-for="item in newsItems" :key="item.id" class="home-notice-item">
          <span class="home-notice-mark">{{ item.category === 'INDUSTRY' ? '行业' : '合作社' }}</span>
          <div>
            <h3>{{ item.title }}</h3>
            <p>{{ previewContent(item.content) }}</p>
          </div>
          <time v-if="item.createTime">{{ formatDate(item.createTime) }}</time>
        </article>
      </div>
      <p v-else class="home-feedback">暂无新闻，管理员发布后会显示在这里。</p>
    </section>

    <section id="contact" class="home-contact-section" aria-labelledby="contact-title">
      <div class="home-contact-card">
        <div>
          <p class="home-section-kicker">CONTACT THE COOPERATIVE</p>
          <h2 id="contact-title">联系我们</h2>
          <p>办理农资预定、农具租借或咨询产品信息，可电话或邮箱联系我们，也可查看合作社最新通知。</p>
          <ul class="home-contact-info">
            <li><b>电话</b><a href="tel:8386298684">8386298684</a></li>
            <li><b>邮箱</b><a href="mailto:2427825939@qq.com">2427825939@qq.com</a></li>
          </ul>
        </div>
        <div class="home-contact-actions">
          <router-link to="/news/company">查看合作社通知 <span>→</span></router-link>
          <router-link to="/business">进入业务办理 <span>→</span></router-link>
        </div>
      </div>
    </section>

    <SiteFooter />
  </div>
</template>
