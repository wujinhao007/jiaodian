<script setup>
import { computed, ref, watch } from 'vue'
import { useRoute, useRouter } from 'vue-router'
import axios from 'axios'
import { safeResourceUrl } from '../utils/richContent'
import { isProfileComplete, profileEditPath } from '../utils/profile'

const route = useRoute()
const router = useRouter()
const tool = ref(null)
const loading = ref(true)
const error = ref('')
const quantity = ref(1)
const startDate = ref('')
const startTime = ref('')
const endDate = ref('')
const endTime = ref('')
const submitting = ref(false)
const today = getLocalDate()
const endDateMin = computed(() => startDate.value || today)
const timeOptions = Array.from({ length: 48 }, (_, index) => {
  const hours = String(Math.floor(index / 2)).padStart(2, '0')
  const minutes = index % 2 === 0 ? '00' : '30'
  return `${hours}:${minutes}`
})

function getLocalDate() {
  const now = new Date()
  const year = now.getFullYear()
  const month = String(now.getMonth() + 1).padStart(2, '0')
  const day = String(now.getDate()).padStart(2, '0')
  return `${year}-${month}-${day}`
}

async function loadTool() {
  loading.value = true
  error.value = ''
  tool.value = null
  try {
    const token = localStorage.getItem('token')
    const config = token ? { headers: { Authorization: 'Bearer ' + token } } : {}
    const response = await axios.get(`/api/tools/${route.params.id}`, config)
    tool.value = response.data.data
    quantity.value = 1
  } catch (err) {
    error.value = err.response?.data?.message || '加载农具详情失败'
  } finally {
    loading.value = false
  }
}

async function rentTool() {
  if (!tool.value) return
  if (!localStorage.getItem('token')) {
    window.location.assign('/login?redirect=' + encodeURIComponent(route.fullPath))
    return
  }
  if (!isProfileComplete()) {
    alert('请先完善个人资料（姓名、电话、地址）后再提交租借')
    await router.push(profileEditPath(route.fullPath))
    return
  }
  if (!Number.isInteger(quantity.value) || quantity.value < 1 || quantity.value > tool.value.stock) {
    alert('请选择有效的租借数量')
    return
  }
  if (!startDate.value || !startTime.value || !endDate.value || !endTime.value) {
    alert('请完整选择租借开始和归还时间')
    return
  }

  const startDateTime = `${startDate.value}T${startTime.value}`
  const endDateTime = `${endDate.value}T${endTime.value}`
  if (endDateTime <= startDateTime) {
    alert('归还时间必须晚于租借开始时间')
    return
  }

  submitting.value = true
  try {
    await axios.post('/api/rentals', {
      toolId: tool.value.id,
      quantity: quantity.value,
      startTime: `${startDateTime}:00`,
      endTime: `${endDateTime}:00`
    }, {
      headers: { Authorization: 'Bearer ' + localStorage.getItem('token') }
    })
    alert('租借申请成功')
    await router.push('/my-rentals')
  } catch (err) {
    alert(err.response?.data?.message || '租借失败，请稍后重试')
  } finally {
    submitting.value = false
  }
}

watch(() => route.params.id, loadTool, { immediate: true })
</script>

<template>
  <section class="tool-detail-page">
    <router-link class="tool-detail-back" to="/tools">← 返回农具列表</router-link>
    <p v-if="loading" class="tool-detail-state">正在加载农具详情…</p>
    <p v-else-if="error" class="tool-detail-state tool-detail-error" role="alert">{{ error }}</p>
    <article v-else-if="tool" class="tool-detail-card">
      <div class="tool-detail-image">
        <img v-if="safeResourceUrl(tool.image)" :src="safeResourceUrl(tool.image)" :alt="tool.name" />
        <span v-else>暂无图片</span>
      </div>
      <div class="tool-detail-content">
        <p class="tool-detail-eyebrow">农具详情</p>
        <h1>{{ tool.name }}</h1>
        <p class="tool-detail-price">{{ tool.price }} 元/{{ tool.unit }}</p>
        <p class="tool-detail-stock">可租库存：{{ tool.stock }} {{ tool.unit }}</p>
        <p class="tool-detail-description">{{ tool.description || '暂无描述' }}</p>

        <form class="rental-settings" @submit.prevent="rentTool">
          <h2>租借设置</h2>
          <label class="rental-quantity">
            租借数量
            <input
              v-model.number="quantity"
              type="number"
              min="1"
              :max="tool.stock"
              step="1"
              required
            />
          </label>
          <div class="rental-time-grid">
            <label>
              开始日期
              <input v-model="startDate" type="date" :min="today" required />
            </label>
            <label>
              开始时间
              <select v-model="startTime" required>
                <option value="" disabled>选择时间</option>
                <option v-for="time in timeOptions" :key="time" :value="time">{{ time }}</option>
              </select>
            </label>
            <label>
              归还日期
              <input v-model="endDate" type="date" :min="endDateMin" required />
            </label>
            <label>
              归还时间
              <select v-model="endTime" required>
                <option value="" disabled>选择时间</option>
                <option v-for="time in timeOptions" :key="time" :value="time">{{ time }}</option>
              </select>
            </label>
          </div>
          <p class="rental-time-hint">日期与时间分开选择，时间以半小时为间隔。提交后由管理员审核。</p>
          <button class="rental-submit" type="submit" :disabled="tool.stock <= 0 || submitting">
            {{ tool.stock <= 0 ? '暂不可租' : submitting ? '提交中…' : '提交租借申请' }}
          </button>
        </form>
      </div>
    </article>
  </section>
</template>

<style scoped>
.tool-detail-page {
  width: min(100%, 1040px);
  margin: 0 auto;
}

.tool-detail-back {
  display: inline-block;
  margin-bottom: 20px;
  color: #34784c;
  font-weight: 650;
  text-decoration: none;
}

.tool-detail-state {
  padding: 24px;
  color: #738276;
  text-align: center;
}

.tool-detail-error {
  color: #a94037;
}

.tool-detail-card {
  display: grid;
  grid-template-columns: minmax(220px, 380px) minmax(0, 1fr);
  align-items: start;
  gap: clamp(24px, 5vw, 48px);
}

.tool-detail-image {
  display: grid;
  min-height: 280px;
  place-items: center;
  overflow: hidden;
  border: 1px solid #e3e9dd;
  border-radius: 16px;
  color: #738276;
  background: #edf4e8;
}

.tool-detail-image img {
  display: block;
  width: 100%;
  max-height: 460px;
  object-fit: contain;
}

.tool-detail-content {
  min-width: 0;
}

.tool-detail-eyebrow {
  margin: 0 0 4px;
  color: #47815a;
  font-size: 12px;
  font-weight: 700;
}

.tool-detail-content h1 {
  margin: 0;
  color: #203b2b;
  font-size: clamp(25px, 4vw, 34px);
}

.tool-detail-price {
  margin: 10px 0;
  color: #34784c;
  font-size: 22px;
  font-weight: 750;
}

.tool-detail-stock {
  color: #52675a;
  font-weight: 650;
}

.tool-detail-description {
  line-height: 1.7;
  white-space: pre-wrap;
}

.rental-settings {
  display: grid;
  gap: 16px;
  margin-top: 22px;
  padding: clamp(18px, 3vw, 24px);
  border: 1px solid #e3e9dd;
  border-radius: 15px;
  background: #f7f9f5;
}

.rental-settings h2 {
  margin: 0;
  color: #203b2b;
  font-size: 19px;
}

.rental-settings label {
  display: grid;
  min-width: 0;
  gap: 6px;
  color: #46584b;
  font-size: 13px;
  font-weight: 650;
}

.rental-settings input,
.rental-settings select {
  width: 100%;
  min-height: 42px;
  padding: 8px 10px;
  border: 1px solid #dbe4d8;
  border-radius: 8px;
  color: #46584b;
  background: #fff;
  font: inherit;
}

.rental-time-grid {
  display: grid;
  grid-template-columns: repeat(2, minmax(0, 1fr));
  gap: 12px;
}

.rental-time-hint {
  margin: -4px 0 0;
  color: #738276;
  font-size: 12px;
}

.rental-submit {
  min-height: 44px;
  border: 0;
  border-radius: 9px;
  color: #fff;
  background: #34784c;
  cursor: pointer;
  font: inherit;
  font-weight: 700;
}

.rental-submit:disabled {
  cursor: not-allowed;
  opacity: 0.6;
}

@media (max-width: 720px) {
  .tool-detail-card {
    grid-template-columns: 1fr;
  }

  .tool-detail-image {
    min-height: 210px;
  }
}

@media (max-width: 440px) {
  .rental-time-grid {
    grid-template-columns: 1fr;
  }
}
</style>
