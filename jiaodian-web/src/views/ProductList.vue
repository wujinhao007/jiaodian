<script setup>
import { ref, onMounted } from 'vue'
import axios from 'axios'
import { safeResourceUrl } from '../utils/richContent'

const products = ref([])
const loading = ref(true)
const error = ref('')

/**
 * 请求农资目录 API，并把服务端返回的产品列表保存到响应式状态。
 */
async function loadProducts() {
  try {
    const res = await axios.get('/api/products')
    products.value = res.data.data
  } catch (err) {
    error.value = err.response?.data?.message || '农资目录暂时无法加载'
  } finally {
    loading.value = false
  }
}

// 页面首次显示时加载农资目录。
onMounted(loadProducts)
</script>

<template>
  <section class="product-catalog">
    <header class="product-catalog-heading">
      <p>业务办理</p>
      <h1>农资预定</h1>
      <span>选择农资查看详情，确认数量后即可提交预定申请。</span>
    </header>

    <p v-if="loading" class="product-catalog-state">正在加载农资目录…</p>
    <p v-else-if="error" class="product-catalog-state product-catalog-error" role="alert">{{ error }}</p>
    <p v-else-if="products.length === 0" class="product-catalog-state">暂无可展示的农资。</p>
    <div v-else class="product-catalog-grid">
      <router-link
        v-for="product in products"
        :key="product.id"
        :to="`/products/${product.id}`"
        class="product-catalog-card"
      >
        <div class="product-catalog-image">
          <img
            v-if="safeResourceUrl(product.image)"
            :src="safeResourceUrl(product.image)"
            :alt="product.name"
          />
          <span v-else>暂无图片</span>
        </div>
        <div class="product-catalog-copy">
          <span v-if="product.category" class="product-catalog-category">{{ product.category }}</span>
          <h2>{{ product.name }}</h2>
          <p class="product-catalog-price">{{ product.price }} 元/{{ product.unit }}</p>
          <p class="product-catalog-description">{{ product.description || '暂无描述' }}</p>
          <div class="product-catalog-footer">
            <span>库存：{{ product.stock }} {{ product.unit }}</span>
            <strong>查看详情 →</strong>
          </div>
        </div>
      </router-link>
    </div>
  </section>
</template>

<style scoped>
.product-catalog {
  width: min(100%, 1100px);
  margin: 0 auto;
}

.product-catalog-heading {
  display: grid;
  gap: 5px;
  margin-bottom: 24px;
}

.product-catalog-heading p {
  margin: 0;
  color: #47815a;
  font-size: 12px;
  font-weight: 700;
  letter-spacing: 0.08em;
}

.product-catalog-heading h1 {
  margin: 0;
  color: #203b2b;
  font-size: clamp(26px, 4vw, 34px);
}

.product-catalog-heading span {
  color: #738276;
}

.product-catalog-state {
  padding: 24px;
  color: #738276;
  text-align: center;
}

.product-catalog-error {
  color: #a94037;
}

.product-catalog-grid {
  display: grid;
  grid-template-columns: repeat(auto-fit, minmax(min(100%, 250px), 1fr));
  gap: 18px;
}

.product-catalog-card {
  display: flex;
  overflow: hidden;
  flex-direction: column;
  border: 1px solid #e3e9dd;
  border-radius: 16px;
  color: inherit;
  background: #fff;
  box-shadow: 0 8px 24px rgba(31, 57, 39, 0.05);
  text-decoration: none;
  transition: transform 160ms ease, box-shadow 160ms ease;
}

.product-catalog-card:hover {
  transform: translateY(-3px);
  box-shadow: 0 14px 32px rgba(31, 57, 39, 0.1);
}

.product-catalog-image {
  display: grid;
  height: 190px;
  place-items: center;
  overflow: hidden;
  color: #738276;
  background: #edf4e8;
}

.product-catalog-image img {
  width: 100%;
  height: 100%;
  object-fit: cover;
}

.product-catalog-copy {
  display: flex;
  flex: 1;
  flex-direction: column;
  padding: 18px;
}

.product-catalog-category {
  align-self: flex-start;
  margin-bottom: 6px;
  padding: 2px 10px;
  border-radius: 999px;
  color: #2f7a4a;
  background: #e7f3e7;
  font-size: 12px;
  font-weight: 700;
}

.product-catalog-copy h2 {
  margin: 0;
  color: #203b2b;
  font-size: 19px;
}

.product-catalog-price {
  margin: 8px 0;
  color: #34784c;
  font-size: 17px;
  font-weight: 750;
}

.product-catalog-description {
  display: -webkit-box;
  min-height: 44px;
  overflow: hidden;
  margin: 0;
  color: #738276;
  line-height: 1.6;
  -webkit-box-orient: vertical;
  -webkit-line-clamp: 2;
}

.product-catalog-footer {
  display: flex;
  align-items: center;
  justify-content: space-between;
  gap: 10px;
  margin-top: auto;
  padding-top: 16px;
  color: #738276;
  font-size: 13px;
}

.product-catalog-footer strong {
  color: #34784c;
  white-space: nowrap;
}
</style>
