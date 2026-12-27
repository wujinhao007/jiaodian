<script setup>
import { computed, onMounted, ref } from 'vue'
import { useRoute, useRouter } from 'vue-router'
import axios from 'axios'
import { isProfileComplete, profileEditPath } from '../utils/profile'

const route = useRoute()
const router = useRouter()
const id = route.params.id
const product = ref(null)
const loading = ref(true)
const error = ref('')
const quantity = ref(1)
const reserving = ref(false)
const totalPrice = computed(() => {
  const unitPrice = Number(product.value?.price || 0)
  const selectedQuantity = Number(quantity.value) || 0
  return (unitPrice * selectedQuantity).toFixed(2)
})

async function loadProduct() {
  const token = localStorage.getItem('token')
  try {
    const config = token ? { headers: { Authorization: 'Bearer ' + token } } : {}
    const res = await axios.get('/api/products/' + id, config)
    product.value = res.data.data
  } catch (err) {
    error.value = err.response?.data?.message || '加载农资详情失败'
  } finally {
    loading.value = false
  }
}

function decreaseQuantity() {
  if (quantity.value > 1) {
    quantity.value -= 1
  }
}

function increaseQuantity() {
  if (product.value && quantity.value < product.value.stock) {
    quantity.value += 1
  }
}

async function reserveProduct() {
  if (!product.value) {
    return
  }
  if (!localStorage.getItem('token')) {
    window.location.assign('/login?redirect=' + encodeURIComponent(route.fullPath))
    return
  }
  if (!isProfileComplete()) {
    alert('请先完善个人资料（姓名、电话、地址）后再提交预定')
    await router.push(profileEditPath(route.fullPath))
    return
  }
  if (!Number.isInteger(quantity.value) || quantity.value < 1 || quantity.value > product.value.stock) {
    alert('请选择有效的预定数量')
    return
  }

  reserving.value = true
  const token = localStorage.getItem('token')
  try {
    await axios.post('/api/reservations', {
      productId: product.value.id,
      quantity: quantity.value
    }, {
      headers: { Authorization: 'Bearer ' + token }
    })
    alert('申请已提交，库存已暂占；审核结果可在“我的预定”查看。')
    await router.push('/mine')
  } catch (err) {
    alert(err.response?.data?.message || '预定失败')
  } finally {
    reserving.value = false
  }
}

onMounted(loadProduct)
</script>

<template>
  <div>
    <h2>农资详情</h2>
    <router-link to="/products">← 返回农资中心</router-link>

    <section v-if="product" class="product-detail">
      <div class="product-image-frame">
        <img v-if="product.image" :src="product.image" :alt="product.name" />
        <p v-else class="product-image-placeholder">暂无图片</p>
      </div>
      <div class="product-detail-copy">
        <h3>{{ product.name }}</h3>
        <p class="product-detail-price">{{ product.price }} 元/{{ product.unit }}</p>
        <p>库存：{{ product.stock }} {{ product.unit }}</p>
        <p class="product-stock-note">提交申请后会暂占库存；如审核拒绝，库存将释放。</p>
        <p>类别：{{ product.category }}</p>
        <p>描述：{{ product.description || '暂无描述' }}</p>
        <div class="product-purchase">
          <div class="quantity-control">
            <span>预定数量</span>
            <div class="quantity-stepper">
              <button type="button" aria-label="减少数量" :disabled="quantity <= 1" @click="decreaseQuantity">−</button>
              <input
                v-model.number="quantity"
                type="number"
                min="1"
                :max="product.stock"
                aria-label="预定数量"
              />
              <button
                type="button"
                aria-label="增加数量"
                :disabled="quantity >= product.stock"
                @click="increaseQuantity"
              >+</button>
            </div>
          </div>
          <p class="product-total">
            <span>合计</span>
            <strong>¥{{ totalPrice }}</strong>
          </p>
          <button
            class="reserve-button"
            :disabled="product.stock <= 0 || reserving"
            @click="reserveProduct"
          >{{ product.stock <= 0 ? '暂时缺货' : reserving ? '提交中…' : '立即预定' }}</button>
        </div>
      </div>
    </section>
    <p v-else-if="loading">正在加载农资详情…</p>
    <p v-else role="alert">{{ error }}</p>
  </div>
</template>
