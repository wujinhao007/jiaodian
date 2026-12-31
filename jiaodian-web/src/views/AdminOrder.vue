<script setup>
import { computed, onMounted, ref } from 'vue'
import axios from 'axios'

const farmers = ref([])
const products = ref([])
const tools = ref([])
const loading = ref(true)
const loadError = ref('')
const orderType = ref('products')
const farmerId = ref('')
const productId = ref('')
const toolId = ref('')
const quantity = ref(1)
const startDate = ref('')
const startTime = ref('09:00')
const endDate = ref('')
const endTime = ref('17:00')
const submitting = ref(false)
const submitError = ref('')
const successMessage = ref('')

const today = localDate(new Date())
const timeOptions = Array.from({ length: 48 }, (_, index) => {
  const hours = String(Math.floor(index / 2)).padStart(2, '0')
  const minutes = index % 2 === 0 ? '00' : '30'
  return `${hours}:${minutes}`
})
const selectedItem = computed(() => {
  if (orderType.value === 'products') {
    return products.value.find((item) => String(item.id) === String(productId.value)) || null
  }
  return tools.value.find((item) => String(item.id) === String(toolId.value)) || null
})

/**
 * 生成 yyyy-MM-dd 格式的本地日期。
 * @param {Date} date 日期对象
 * @returns {string} 本地日期字符串
 */
function localDate(date) {
  const pad = (value) => String(value).padStart(2, '0')
  return `${date.getFullYear()}-${pad(date.getMonth() + 1)}-${pad(date.getDate())}`
}

function authConfig() {
  return { headers: { Authorization: 'Bearer ' + localStorage.getItem('token') } }
}

async function loadData() {
  loading.value = true
  loadError.value = ''
  try {
    const [farmerResponse, productResponse, toolResponse] = await Promise.all([
      axios.get('/api/admin/farmers', authConfig()),
      axios.get('/api/products'),
      axios.get('/api/tools')
    ])
    farmers.value = farmerResponse.data.data
    products.value = productResponse.data.data
    tools.value = toolResponse.data.data
  } catch (err) {
    loadError.value = err.response?.data?.message || '农户、农资和农具数据加载失败'
  } finally {
    loading.value = false
  }
}

function switchType(type) {
  orderType.value = type
  submitError.value = ''
  successMessage.value = ''
}

async function submitOrder() {
  submitError.value = ''
  successMessage.value = ''
  if (!farmerId.value) {
    submitError.value = '请选择要代下单的农户'
    return
  }
  const count = Number(quantity.value)
  if (!Number.isInteger(count) || count <= 0) {
    submitError.value = '请填写大于 0 的整数数量'
    return
  }

  submitting.value = true
  try {
    if (orderType.value === 'products') {
      if (!productId.value) {
        submitError.value = '请选择要预定的农资'
        return
      }
      await axios.post('/api/admin/reservations', {
        farmerId: Number(farmerId.value),
        productId: Number(productId.value),
        quantity: count
      }, authConfig())
    } else {
      if (!toolId.value) {
        submitError.value = '请选择要租借的农具'
        return
      }
      if (!startDate.value || !endDate.value) {
        submitError.value = '请选择完整的租借开始和归还日期'
        return
      }
      const startDateTime = `${startDate.value}T${startTime.value}`
      const endDateTime = `${endDate.value}T${endTime.value}`
      if (endDateTime <= startDateTime) {
        submitError.value = '归还时间必须晚于租借开始时间'
        return
      }
      await axios.post('/api/admin/rentals', {
        farmerId: Number(farmerId.value),
        toolId: Number(toolId.value),
        quantity: count,
        startTime: `${startDateTime}:00`,
        endTime: `${endDateTime}:00`
      }, authConfig())
    }
    const farmer = farmers.value.find((item) => String(item.id) === String(farmerId.value))
    successMessage.value = `已为${farmer?.name || farmer?.username || '该农户'}提交订单，可在“农资审核”或“农具审核”中查看`
    quantity.value = 1
  } catch (err) {
    submitError.value = err.response?.data?.message || '提交订单失败，请稍后重试'
  } finally {
    submitting.value = false
  }
}

onMounted(loadData)
</script>

<template>
  <section class="admin-order">
    <header class="page-heading">
      <div>
        <p class="eyebrow">合作社管理</p>
        <h1>为农户代下单</h1>
        <p class="page-description">选择农户后为其提交农资预定或农具租借，订单同样需要审核。</p>
      </div>
      <router-link to="/profile" class="back-link">返回个人中心</router-link>
    </header>

    <p v-if="loading" class="state-message">正在加载农户、农资和农具…</p>
    <p v-else-if="loadError" class="state-message error" role="alert">{{ loadError }}</p>

    <form v-else class="order-panel" @submit.prevent="submitOrder">
      <label class="order-field">
        选择农户
        <select v-model="farmerId" required>
          <option value="" disabled>请选择农户</option>
          <option v-for="farmer in farmers" :key="farmer.id" :value="farmer.id">
            {{ farmer.name || farmer.username }}（{{ farmer.phone || '未填写电话' }}）
          </option>
        </select>
      </label>

      <div class="order-type" role="group" aria-label="选择代下单类型">
        <button
          type="button"
          :class="{ active: orderType === 'products' }"
          @click="switchType('products')"
        >农资预定</button>
        <button
          type="button"
          :class="{ active: orderType === 'tools' }"
          @click="switchType('tools')"
        >农具租借</button>
      </div>

      <template v-if="orderType === 'products'">
        <label class="order-field">
          选择农资
          <select v-model="productId" required>
            <option value="" disabled>请选择农资</option>
            <option
              v-for="product in products"
              :key="product.id"
              :value="product.id"
              :disabled="!product.stock"
            >
              {{ product.name }} · ¥{{ product.price }} / {{ product.unit }} · 库存 {{ product.stock }}
            </option>
          </select>
        </label>
      </template>

      <template v-else>
        <label class="order-field">
          选择农具
          <select v-model="toolId" required>
            <option value="" disabled>请选择农具</option>
            <option
              v-for="tool in tools"
              :key="tool.id"
              :value="tool.id"
              :disabled="!tool.stock"
            >
              {{ tool.name }} · ¥{{ tool.price }} / {{ tool.unit }} · 库存 {{ tool.stock }}
            </option>
          </select>
        </label>
        <div class="order-date-grid">
          <label class="order-field">
            开始日期
            <input v-model="startDate" type="date" :min="today" required />
          </label>
          <label class="order-field">
            开始时间
            <select v-model="startTime" required>
              <option v-for="time in timeOptions" :key="time" :value="time">{{ time }}</option>
            </select>
          </label>
          <label class="order-field">
            归还日期
            <input v-model="endDate" type="date" :min="startDate || today" required />
          </label>
          <label class="order-field">
            归还时间
            <select v-model="endTime" required>
              <option v-for="time in timeOptions" :key="time" :value="time">{{ time }}</option>
            </select>
          </label>
        </div>
      </template>

      <label class="order-field order-quantity">
        数量
        <input v-model="quantity" type="number" min="1" step="1" required />
      </label>

      <p v-if="selectedItem" class="order-summary">
        当前选择：{{ selectedItem.name }} · 单价 ¥{{ selectedItem.price }} / {{ selectedItem.unit }} · 库存 {{ selectedItem.stock }}
      </p>

      <p v-if="submitError" class="order-message error" role="alert">{{ submitError }}</p>
      <p v-if="successMessage" class="order-message success" role="status">{{ successMessage }}</p>

      <div class="order-actions">
        <button type="submit" :disabled="submitting">
          {{ submitting ? '提交中…' : '提交订单' }}
        </button>
      </div>
    </form>
  </section>
</template>

<style scoped>
.admin-order {
  width: min(100%, 820px);
  margin: 0 auto;
  color: #52675a;
}

.page-heading {
  display: flex;
  align-items: flex-start;
  justify-content: space-between;
  gap: 20px;
  margin-bottom: 26px;
}

.eyebrow {
  margin: 0 0 6px;
  color: #47815a;
  font-size: 12px;
  font-weight: 700;
  letter-spacing: 0.08em;
}

h1 {
  margin: 0 0 6px;
  color: #203b2b;
  font-size: clamp(26px, 4vw, 34px);
}

.page-description {
  margin: 0;
  color: #738276;
}

.back-link {
  color: #34784c;
  font-weight: 650;
  white-space: nowrap;
}

.order-panel {
  display: grid;
  gap: 18px;
  padding: clamp(18px, 3vw, 28px);
  border: 1px solid #e3e9dd;
  border-radius: 16px;
  background: #fff;
  box-shadow: 0 12px 32px rgba(31, 57, 39, 0.05);
}

.order-field {
  display: grid;
  gap: 7px;
  color: #46584b;
  font-size: 14px;
  font-weight: 650;
}

.order-field select,
.order-field input {
  width: 100%;
  min-height: 44px;
  padding: 9px 12px;
  border: 1px solid #dbe4d8;
  border-radius: 10px;
  color: #46584b;
  background: #fff;
  font: inherit;
  font-weight: 400;
}

.order-field select:focus,
.order-field input:focus {
  border-color: #6f9d79;
  outline: 3px solid rgba(52, 120, 76, 0.12);
}

.order-type {
  display: flex;
  gap: 10px;
}

.order-type button {
  flex: 1;
  padding: 11px 14px;
  border: 1px solid #dbe4d8;
  border-radius: 10px;
  color: #52675a;
  background: #f7f9f5;
  cursor: pointer;
  font: inherit;
  font-weight: 650;
}

.order-type button.active {
  color: #fff;
  border-color: #34784c;
  background: #34784c;
}

.order-date-grid {
  display: grid;
  grid-template-columns: repeat(auto-fit, minmax(150px, 1fr));
  gap: 14px;
}

.order-quantity {
  max-width: 240px;
}

.order-summary {
  margin: 0;
  padding: 12px 14px;
  border-radius: 10px;
  color: #2f5b3c;
  background: #f3f7ee;
  font-size: 14px;
}

.order-message {
  margin: 0;
  font-weight: 700;
}

.order-message.error {
  color: #a94037;
}

.order-message.success {
  color: #2c7042;
}

.order-actions {
  display: flex;
  justify-content: flex-end;
}

.order-actions button {
  min-height: 44px;
  padding: 10px 26px;
  border: 0;
  border-radius: 10px;
  color: #fff;
  background: #34784c;
  cursor: pointer;
  font: inherit;
  font-weight: 700;
}

.order-actions button:disabled {
  cursor: wait;
  opacity: 0.65;
}

.state-message {
  padding: 22px;
  color: #738276;
  text-align: center;
}

.state-message.error {
  color: #a94037;
}

@media (max-width: 640px) {
  .page-heading {
    flex-direction: column;
  }
}
</style>
