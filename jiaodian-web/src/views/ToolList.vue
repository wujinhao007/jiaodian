<script setup>
import { onMounted, ref } from 'vue'
import axios from 'axios'
import { safeResourceUrl } from '../utils/richContent'

const tools = ref([])
const loading = ref(true)
const error = ref('')

async function loadTools() {
  try {
    const response = await axios.get('/api/tools')
    tools.value = response.data.data
  } catch (err) {
    error.value = err.response?.data?.message || '农具目录暂时无法加载'
  } finally {
    loading.value = false
  }
}

onMounted(loadTools)
</script>

<template>
  <section class="tool-catalog">
    <header class="tool-catalog-heading">
      <p>农业生产服务</p>
      <h1>农具租借</h1>
      <span>选择农具查看详情，再设置租借时间并提交申请。</span>
    </header>
    <p v-if="loading" class="tool-catalog-state">正在加载农具目录…</p>
    <p v-else-if="error" class="tool-catalog-state tool-catalog-error" role="alert">{{ error }}</p>
    <p v-else-if="tools.length === 0" class="tool-catalog-state">暂无可展示的农具。</p>
    <div v-else class="tool-catalog-grid">
      <router-link
        v-for="tool in tools"
        :key="tool.id"
        :to="`/tools/${tool.id}`"
        class="tool-catalog-card"
      >
        <div class="tool-catalog-image">
          <img v-if="safeResourceUrl(tool.image)" :src="safeResourceUrl(tool.image)" :alt="tool.name" />
          <span v-else>暂无图片</span>
        </div>
        <div class="tool-catalog-copy">
          <h2>{{ tool.name }}</h2>
          <p class="tool-catalog-price">{{ tool.price }} 元/{{ tool.unit }}</p>
          <p class="tool-catalog-description">{{ tool.description || '暂无描述' }}</p>
          <div class="tool-catalog-footer">
            <span>可租库存：{{ tool.stock }} {{ tool.unit }}</span>
            <strong>查看详情 →</strong>
          </div>
        </div>
      </router-link>
    </div>
  </section>
</template>

<style scoped>
.tool-catalog {
  width: min(100%, 1100px);
  margin: 0 auto;
}

.tool-catalog-heading {
  display: grid;
  gap: 5px;
  margin-bottom: 24px;
}

.tool-catalog-heading p {
  margin: 0;
  color: #47815a;
  font-size: 12px;
  font-weight: 700;
}

.tool-catalog-heading h1 {
  margin: 0;
  color: #203b2b;
  font-size: clamp(26px, 4vw, 34px);
}

.tool-catalog-heading span {
  color: #738276;
}

.tool-catalog-state {
  padding: 24px;
  color: #738276;
  text-align: center;
}

.tool-catalog-error {
  color: #a94037;
}

.tool-catalog-grid {
  display: grid;
  grid-template-columns: repeat(auto-fit, minmax(min(100%, 250px), 1fr));
  gap: 18px;
}

.tool-catalog-card {
  overflow: hidden;
  border: 1px solid #e3e9dd;
  border-radius: 16px;
  color: inherit;
  background: #fff;
  box-shadow: 0 8px 24px rgba(31, 57, 39, 0.05);
  text-decoration: none;
  transition: transform 160ms ease, box-shadow 160ms ease;
}

.tool-catalog-card:hover {
  transform: translateY(-3px);
  box-shadow: 0 14px 32px rgba(31, 57, 39, 0.1);
}

.tool-catalog-image {
  display: grid;
  height: 190px;
  place-items: center;
  overflow: hidden;
  color: #738276;
  background: #edf4e8;
}

.tool-catalog-image img {
  width: 100%;
  height: 100%;
  object-fit: cover;
}

.tool-catalog-copy {
  padding: 18px;
}

.tool-catalog-copy h2 {
  margin: 0;
  color: #203b2b;
  font-size: 19px;
}

.tool-catalog-price {
  margin: 8px 0;
  color: #34784c;
  font-size: 17px;
  font-weight: 750;
}

.tool-catalog-description {
  display: -webkit-box;
  min-height: 44px;
  overflow: hidden;
  margin: 0;
  color: #738276;
  line-height: 1.6;
  -webkit-box-orient: vertical;
  -webkit-line-clamp: 2;
}

.tool-catalog-footer {
  display: flex;
  align-items: center;
  justify-content: space-between;
  gap: 10px;
  margin-top: 16px;
  color: #738276;
  font-size: 13px;
}

.tool-catalog-footer strong {
  color: #34784c;
  white-space: nowrap;
}
</style>
