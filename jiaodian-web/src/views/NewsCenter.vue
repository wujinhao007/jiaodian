<script setup>
import { computed, onMounted, ref } from 'vue'
import axios from 'axios'
import HeroCarousel from '../components/HeroCarousel.vue'
import SiteFooter from '../components/SiteFooter.vue'
import newsCategories from '../config/newsCategories'
import { parseRichContent } from '../utils/richContent'

const newsItems = ref([])
const newsLoading = ref(true)
const newsError = ref('')

const carouselSlides = computed(() => {
  const categorySlides = newsCategories.map((category, index) => ({
    id: `category-${category.slug}`,
    image: `/images/home-banner-${index + 2}.png`,
    imagePosition: 'center 20%',
    alt: `${category.name}轮播图片`,
    title: category.name,
    description: category.description,
    buttonText: `浏览${category.name}`,
    href: `/news/${category.slug}`
  }))
  const newsSlides = newsItems.value.slice(0, 3).map((item) => {
    const category = newsCategories.find(
      (entry) => entry.slug.toUpperCase() === String(item.category || '').toUpperCase()
    ) || newsCategories[0]
    const contentParts = parseRichContent(item.content)
    const excerpt = contentParts
      .filter((part) => part.type === 'text')
      .map((part) => part.text)
      .join(' ')
      .replace(/\s+/g, ' ')
      .trim()

    return {
      id: `news-${item.id}`,
      image: contentParts.find((part) => part.type === 'image')?.url
        || `/images/home-banner-${category.slug === 'company' ? 2 : 3}.png`,
      imagePosition: 'center 20%',
      alt: item.title,
      title: item.title,
      description: excerpt.slice(0, 160) || category.description,
      buttonText: `查看${category.name}`,
      href: `/news/${category.slug}`
    }
  })

  return [...categorySlides, ...newsSlides]
})

const newsByCategory = computed(() => newsCategories.map((category) => ({
  ...category,
  items: newsItems.value.filter(
    (item) => String(item.category || '').toUpperCase() === category.slug.toUpperCase()
  )
})))

const latestNews = computed(() => newsItems.value.slice(0, 6))

function formatDate(value) {
  if (!value) return ''
  const date = new Date(value)
  if (Number.isNaN(date.getTime())) return value
  return new Intl.DateTimeFormat('zh-CN', {
    year: 'numeric',
    month: '2-digit',
    day: '2-digit'
  }).format(date)
}

function previewContent(value) {
  return parseRichContent(value).map((part) => part.text).join('')
}

async function loadNews() {
  try {
    const response = await axios.get('/api/notifications')
    if (!Array.isArray(response.data?.data)) {
      throw new Error('新闻列表返回数据格式异常')
    }
    newsItems.value = response.data.data
  } catch (error) {
    newsError.value = error.response?.data?.message || error.message || '新闻暂时无法加载'
  } finally {
    newsLoading.value = false
  }
}

onMounted(loadNews)
</script>

<template>
  <div class="news-page">
    <HeroCarousel
      :slides="carouselSlides"
      label="新闻通知推荐"
      eyebrow="纳雍县八零版种养殖农民专业合作社"
    />

    <div class="home-service-strip" aria-label="新闻通知导航">
      <router-link to="/news/company"><b>01</b> 合作社通知</router-link>
      <i></i>
      <router-link to="/news/industry"><b>02</b> 行业新闻</router-link>
      <i></i>
      <a href="#news-categories"><b>03</b> 按分类浏览</a>
    </div>

    <p v-if="newsError" class="news-state news-state-error" role="alert">{{ newsError }}</p>

    <section id="news-categories" class="home-section news-category-section">
      <header class="home-section-heading">
        <p class="home-section-kicker">BROWSE BY CATEGORY</p>
        <h2>按分类浏览</h2>
        <p>先看分类里的主要通知，点击即可进入对应分类查看完整内容。</p>
      </header>

      <div class="news-category-grid">
        <article v-for="category in newsByCategory" :key="category.slug" class="news-category-card">
          <header class="news-category-card-head">
            <span class="news-category-icon" aria-hidden="true">
              {{ category.slug === 'company' ? '社' : '农' }}
            </span>
            <div>
              <h3>{{ category.name }}</h3>
              <p>{{ category.description }}</p>
            </div>
          </header>

          <p v-if="newsLoading" class="news-preview-empty">正在加载{{ category.name }}…</p>
          <ul v-else-if="category.items.length" class="news-preview-list">
            <li v-for="item in category.items.slice(0, 3)" :key="item.id">
              <router-link :to="`/news/${category.slug}`">
                <strong>{{ item.title }}</strong>
                <time v-if="item.createTime">{{ formatDate(item.createTime) }}</time>
              </router-link>
            </li>
          </ul>
          <p v-else class="news-preview-empty">该分类暂无内容，发布后将显示在这里。</p>

          <router-link class="news-category-more" :to="`/news/${category.slug}`">
            进入{{ category.name }}查看全部 <span aria-hidden="true">→</span>
          </router-link>
        </article>
      </div>
    </section>

    <section class="home-section home-notices-section">
      <header class="home-section-heading home-section-heading-row">
        <div>
          <p class="home-section-kicker">LATEST UPDATES</p>
          <h2>最新发布</h2>
          <p>合作社通知与行业新闻的最新内容，一站查看。</p>
        </div>
        <router-link class="home-text-link" to="/news/company">查看全部 <span>→</span></router-link>
      </header>
      <p v-if="newsLoading" class="home-feedback">正在加载新闻…</p>
      <div v-else-if="latestNews.length" class="home-notice-list">
        <article v-for="item in latestNews" :key="item.id" class="home-notice-item">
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

    <SiteFooter />
  </div>
</template>

<style scoped>
.news-state {
  margin: 0;
  padding: 18px max(24px, calc((100% - 1192px) / 2));
  color: #738276;
}

.news-state-error {
  color: #a94037;
}

.news-category-section {
  padding-top: 76px;
  padding-bottom: 76px;
}

.news-category-grid {
  display: grid;
  grid-template-columns: repeat(2, minmax(0, 1fr));
  gap: 22px;
}

.news-category-card {
  display: flex;
  flex-direction: column;
  gap: 18px;
  padding: 26px 26px 22px;
  border: 1px solid #e6ebdf;
  border-radius: 12px;
  background: #fff;
  box-shadow: 0 12px 30px rgba(31, 57, 39, 0.06);
}

.news-category-card-head {
  display: flex;
  align-items: flex-start;
  gap: 15px;
}

.news-category-icon {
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

.news-category-card-head h3 {
  margin: 2px 0 6px;
  color: #263e2e;
  font-size: 20px;
}

.news-category-card-head p {
  color: #778478;
  font-size: 13px;
  line-height: 1.7;
}

.news-preview-list {
  display: grid;
  grid-template-columns: 1fr;
  gap: 0;
  margin: 0;
  padding: 0;
  border-top: 1px solid #eef1ea;
  list-style: none;
}

.news-preview-list li {
  display: block;
  gap: 0;
  padding: 0;
  border: 0;
  border-bottom: 1px solid #eef1ea;
  border-radius: 0;
  background: transparent;
  transition: none;
}

.news-preview-list li:hover {
  transform: none;
  border-color: #eef1ea;
  box-shadow: none;
}

.news-preview-list a {
  display: flex;
  align-items: baseline;
  justify-content: space-between;
  gap: 16px;
  padding: 13px 2px;
  color: #2b4131;
  font-size: 14px;
  font-weight: 600;
}

.news-preview-list a:hover {
  color: #245c39;
}

.news-preview-list strong {
  overflow: hidden;
  font-weight: 650;
  text-overflow: ellipsis;
  white-space: nowrap;
}

.news-preview-list time {
  flex: 0 0 auto;
  color: #929c90;
  font-size: 12px;
  font-weight: 500;
}

.news-preview-empty {
  padding: 16px 2px;
  color: #8a978b;
  font-size: 13px;
}

.news-category-more {
  display: inline-flex;
  align-items: center;
  gap: 10px;
  margin-top: auto;
  color: #47764b;
  font-size: 13px;
  font-weight: 750;
}

.news-category-more span {
  font-size: 17px;
}

@media (max-width: 760px) {
  .news-category-grid {
    grid-template-columns: 1fr;
    gap: 16px;
  }

  .news-category-card {
    padding: 20px 18px;
  }
}
</style>
