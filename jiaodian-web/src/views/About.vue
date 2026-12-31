<script setup>
import { onMounted, ref } from 'vue'
import axios from 'axios'
import HeroCarousel from '../components/HeroCarousel.vue'
import SiteFooter from '../components/SiteFooter.vue'
import ImageLightbox from '../components/ImageLightbox.vue'
import { safeResourceUrl } from '../utils/richContent'

const galleryItems = ref([])
const galleryLoading = ref(true)
const galleryError = ref('')
const activeGalleryImage = ref(null)

const carouselSlides = [
  {
    id: 'about-cooperative',
    image: '/images/home-banner-2.png',
    imagePosition: 'center 20%',
    alt: '合作社辣椒种植田间景象',
    title: '扎根田间的合作社',
    description: '从种植到服务，合作社把日常农事搬到线上，让农户少跑一趟、多一份清楚。',
    buttonText: '了解合作社',
    href: '#about'
  },
  {
    id: 'about-contact',
    image: '/images/home-banner-1.png',
    imagePosition: 'center 20%',
    alt: '成熟的红辣椒挂在枝头',
    title: '随时联系合作社',
    description: '农资预定、农具租借与产品咨询，都能在平台上找到对应的办理入口。',
    buttonText: '查看联系方式',
    href: '#contact'
  },
  {
    id: 'about-gallery',
    image: '/images/home-banner-3.png',
    imagePosition: 'center 20%',
    alt: '阳光下成熟的新鲜辣椒',
    title: '走进田间图集',
    description: '记录合作社农产品的生长与收获，看看田间的真实样子。',
    buttonText: '浏览精美图集',
    href: '#gallery'
  }
]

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

onMounted(loadGallery)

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
</script>

<template>
  <div class="about-page">
    <HeroCarousel
      :slides="carouselSlides"
      label="关于我们推荐"
      eyebrow="纳雍县八零版种养殖农民专业合作社"
    />

    <div class="home-service-strip" aria-label="关于我们导航">
      <router-link to="/about#about"><b>01</b> 合作社简介</router-link>
      <i></i>
      <router-link to="/about#contact"><b>02</b> 联系我们</router-link>
      <i></i>
      <router-link to="/about#gallery"><b>03</b> 精美图集</router-link>
    </div>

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
        <p>
          纳雍县八零版种养殖农民专业合作社围绕合作社日常服务建设，支持农资目录查询、农具租借申请与合作社通知、行业新闻浏览。
          登录后，农户可以提交申请、查看办理状态；管理员可以在线审核并维护服务信息。
        </p>
        <p>
          我们希望把过去依赖微信群口头对接的流程，整理成清晰可查的线上记录：提交了什么、审核到哪一步、
          什么时候可以领取，都能在个人中心看到。
        </p>
        <router-link class="home-about-link" to="/business">查看可办理的业务 <span>→</span></router-link>
      </div>
    </section>

    <section id="gallery" class="home-gallery-section" aria-labelledby="about-gallery-title">
      <header class="home-section-heading">
        <p class="home-section-kicker">FROM OUR FIELDS</p>
        <h2 id="about-gallery-title">精美图集</h2>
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

    <section id="contact" class="home-contact-section" aria-labelledby="about-contact-title">
      <div class="home-contact-card">
        <div>
          <p class="home-section-kicker">CONTACT THE COOPERATIVE</p>
          <h2 id="about-contact-title">联系我们</h2>
          <p>办理农资预定、农具租借或咨询产品信息，可电话或邮箱联系我们，也可直接进入业务办理页面。</p>
          <ul class="home-contact-info">
            <li><b>电话</b><a href="tel:8386298684">8386298684</a></li>
            <li><b>邮箱</b><a href="mailto:2427825939@qq.com">2427825939@qq.com</a></li>
          </ul>
        </div>
        <div class="home-contact-actions">
          <router-link to="/news/company">查看合作社通知 <span>→</span></router-link>
          <router-link to="/business">进入业务办理 <span>→</span></router-link>
          <router-link to="/about#gallery">浏览精美图集 <span>→</span></router-link>
        </div>
      </div>
    </section>

    <SiteFooter />
  </div>
</template>
