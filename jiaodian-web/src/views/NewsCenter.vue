<script setup>
import { computed, onMounted, ref } from 'vue'
import axios from 'axios'
import HeroCarousel from '../components/HeroCarousel.vue'
import newsCategories from '../config/newsCategories'
import { parseRichContent } from '../utils/richContent'

const newsItems = ref([])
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

async function loadNews() {
  try {
    const response = await axios.get('/api/notifications')
    if (!Array.isArray(response.data?.data)) {
      throw new Error('新闻列表返回数据格式异常')
    }
    newsItems.value = response.data.data
  } catch (error) {
    newsError.value = error.response?.data?.message || error.message || '新闻暂时无法加载'
  }
}

onMounted(loadNews)
</script>

<template>
  <section class="news-center">
    <header class="news-heading">
      <p class="news-eyebrow">椒点 · 新闻通知</p>
      <h1>新闻通知</h1>
      <p>选择分类，查看合作社通知或农业行业资讯。</p>
    </header>

    <HeroCarousel
      :slides="carouselSlides"
      label="新闻通知推荐"
      eyebrow="椒点 · 新闻通知"
    />
    <p v-if="newsError" class="news-error" role="alert">{{ newsError }}</p>

    <h2 class="news-category-heading">按分类浏览</h2>
    <div class="news-category-list">
      <router-link
        v-for="category in newsCategories"
        :key="category.slug"
        class="news-category-item"
        :to="`/news/${category.slug}`"
      >
        <span class="news-category-icon" aria-hidden="true">
          {{ category.slug === 'company' ? '社' : '农' }}
        </span>
        <span class="news-category-copy">
          <strong>{{ category.name }}</strong>
          <small>{{ category.description }}</small>
        </span>
        <span class="news-category-arrow" aria-hidden="true">›</span>
      </router-link>
    </div>
  </section>
</template>

<style scoped>
.news-center {
  width: min(100%, 900px);
  margin: 0 auto;
}

.news-heading {
  margin: 8px 0 30px;
}

.news-eyebrow {
  margin: 0 0 8px;
  color: #34784c;
  font-size: 12px;
  font-weight: 800;
  letter-spacing: 0.12em;
}

.news-heading h1 {
  margin: 0;
  color: #1c3929;
  font-size: clamp(28px, 4vw, 40px);
}

.news-heading > p:last-child {
  margin: 10px 0 0;
  color: #66776c;
  line-height: 1.8;
}

.news-category-heading {
  margin: 0 0 14px;
  color: #1c3929;
  font-size: 22px;
}

.news-error {
  margin: -10px 0 20px;
  color: #a94037;
  font-size: 13px;
}

.news-category-list {
  display: grid;
  gap: 14px;
}

.news-category-item {
  display: flex;
  min-height: 100px;
  align-items: center;
  gap: 18px;
  padding: 18px 22px;
  border: 1px solid #e3e9dd;
  border-radius: 16px;
  color: #1c3929;
  background: #fff;
  box-shadow: 0 10px 30px rgba(31, 57, 39, 0.06);
  text-decoration: none;
  transition: border-color 150ms ease, transform 150ms ease, box-shadow 150ms ease;
}

.news-category-item:hover {
  transform: translateY(-2px);
  border-color: #b8d0b8;
  box-shadow: 0 15px 32px rgba(31, 57, 39, 0.1);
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

.news-category-copy {
  display: grid;
  flex: 1;
  gap: 4px;
}

.news-category-copy strong {
  font-size: 18px;
}

.news-category-copy small {
  color: #738276;
  font-size: 13px;
  line-height: 1.6;
}

.news-category-arrow {
  color: #47815a;
  font-size: 28px;
}

@media (max-width: 520px) {
  .news-category-item {
    gap: 12px;
    padding: 15px;
  }

  .news-category-icon {
    width: 42px;
    height: 42px;
  }
}
</style>
