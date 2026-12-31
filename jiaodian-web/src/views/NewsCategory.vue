<script setup>
import { computed, ref, watch } from 'vue'
import { useRoute } from 'vue-router'
import axios from 'axios'
import newsCategories from '../config/newsCategories'
import { parseRichContent, safeResourceUrl } from '../utils/richContent'

const route = useRoute()
const category = computed(() =>
  newsCategories.find((item) => item.slug === route.params.category)
)
const notifications = ref([])
const loading = ref(false)
const error = ref('')

async function loadNews(categoryInfo) {
  if (!categoryInfo) return

  loading.value = true
  error.value = ''
  notifications.value = []
  try {
    const response = await axios.get('/api/notifications', {
      params: { category: categoryInfo.slug.toUpperCase() }
    })
    notifications.value = response.data.data
  } catch (err) {
    error.value = err.response?.data?.message || '新闻暂时无法加载'
  } finally {
    loading.value = false
  }
}

function formatDate(value) {
  if (!value) return ''
  const date = new Date(value)
  return Number.isNaN(date.getTime()) ? value : date.toLocaleString('zh-CN')
}

watch(category, loadNews, { immediate: true })
</script>

<template>
  <div v-if="category" class="catalog-page news-category-page">
    <header class="page-band">
      <p class="page-band-eyebrow">新闻通知 · 分类浏览</p>
      <h1>{{ category.name }}</h1>
      <p>{{ category.description }}</p>
    </header>
    <div class="catalog-body">
      <router-link class="catalog-back-link" to="/news">← 返回新闻通知</router-link>
      <p v-if="loading" class="news-feedback">正在加载{{ category.name }}…</p>
      <p v-else-if="error" class="news-feedback news-error" role="alert">{{ error }}</p>
      <div v-else-if="notifications.length" class="news-article-list">
        <article v-for="notification in notifications" :key="notification.id" class="news-article">
          <time v-if="notification.createTime">{{ formatDate(notification.createTime) }}</time>
          <h2>{{ notification.title }}</h2>
          <p>
            <template v-for="(part, index) in parseRichContent(notification.content)" :key="index">
              <img
                v-if="part.type === 'image'"
                class="news-inline-image"
                :src="part.url"
                :alt="part.text"
              />
              <a
                v-else-if="part.type === 'link'"
                :href="part.url"
                target="_blank"
                rel="noopener noreferrer"
              >{{ part.text }}</a>
              <span v-else>{{ part.text }}</span>
            </template>
          </p>
          <video
            v-if="safeResourceUrl(notification.video)"
            class="news-video"
            :src="safeResourceUrl(notification.video)"
            controls
          ></video>
          <a
            v-if="safeResourceUrl(notification.link)"
            :href="safeResourceUrl(notification.link)"
            target="_blank"
            rel="noopener noreferrer"
          >查看详情</a>
        </article>
      </div>
      <div v-else class="catalog-empty-state">
        <strong>该分类暂时没有内容</strong>
        <span>管理员发布{{ category.name }}后，将显示在这里。</span>
      </div>
    </div>
  </div>
</template>

<style scoped>
.news-feedback {
  padding: 24px;
  color: #738276;
  text-align: center;
}

.news-error {
  color: #a94037;
}

.news-article-list {
  display: grid;
  gap: 14px;
}

.news-article {
  padding: clamp(18px, 3vw, 26px);
  border: 1px solid #e3e9dd;
  border-radius: 14px;
  background: #fff;
  box-shadow: 0 8px 24px rgba(31, 57, 39, 0.05);
}

.news-article time {
  color: #788679;
  font-size: 12px;
}

.news-article h2 {
  margin: 8px 0;
  color: #203b2b;
  font-size: 20px;
}

.news-article p {
  margin: 0;
  color: #52675a;
  line-height: 1.8;
  white-space: pre-wrap;
}

.news-inline-image {
  display: block;
  max-width: 100%;
  max-height: 520px;
  margin: 12px 0;
  border-radius: 10px;
  object-fit: contain;
}

.news-article a {
  display: inline-block;
  margin-top: 12px;
  color: #34784c;
  font-weight: 650;
}

.news-video {
  display: block;
  width: 100%;
  max-height: 520px;
  margin-top: 12px;
  border-radius: 10px;
  background: #0b1a10;
}

</style>
