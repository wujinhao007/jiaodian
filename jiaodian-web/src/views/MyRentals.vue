<script setup>
import { ref, onMounted } from 'vue'
import axios from 'axios'
import { formatDateTime } from '../utils/datetime'
import { safeResourceUrl } from '../utils/richContent'

const list = ref([])
const loading = ref(true)
const error = ref('')

function statusLabel(status) {
  return {
    PENDING: '待审核（该时段暂占资源）',
    APPROVED: '审核通过，待办理',
    REJECTED: '已拒绝',
  }[status] || '未知状态'
}

function statusClass(status) {
  return {
    PENDING: 'status-pending',
    APPROVED: 'status-approved',
    REJECTED: 'status-rejected',
  }[status] || ''
}

/**
 * 从当前浏览器会话读取 JWT，调用“我的租借”接口并把响应数据写入页面列表。
 */
async function loadMine() {
  const token = localStorage.getItem('token')
  try {
    const res = await axios.get('/api/rentals/mine', {
      headers: { Authorization: 'Bearer ' + token }
    })
    list.value = res.data.data
  } catch (err) {
    error.value = err.response?.data?.message || '租借记录暂时无法加载'
  } finally {
    loading.value = false
  }
}

// 页面首次挂载时加载当前用户的租借记录。
onMounted(loadMine)
</script>

<template>
  <section class="rental-page">
    <header class="rental-heading">
      <p class="rental-eyebrow">个人中心</p>
      <h1>我的租借</h1>
      <p>查看农具租借记录和审核状态。</p>
      <router-link to="/profile" class="rental-back">← 返回个人中心</router-link>
    </header>

    <p v-if="loading" class="rental-state">正在加载租借记录…</p>
    <p v-else-if="error" class="rental-state rental-error" role="alert">{{ error }}</p>
    <p v-else-if="list.length === 0" class="rental-state">暂无租借记录。</p>
    <div v-else class="rental-grid">
      <article v-for="r in list" :key="r.id" class="rental-card">
        <router-link :to="'/tools/' + r.toolId" class="rental-image">
          <img v-if="safeResourceUrl(r.image)" :src="safeResourceUrl(r.image)" :alt="r.toolName" />
          <span v-else>暂无图片</span>
        </router-link>
        <div class="rental-copy">
          <div class="rental-title">
            <h2>
              <router-link :to="'/tools/' + r.toolId">{{ r.toolName }}</router-link>
            </h2>
            <span class="status-chip" :class="statusClass(r.status)">{{ statusLabel(r.status) }}</span>
          </div>
          <p class="rental-meta">租借单 #{{ r.id }} · 数量 {{ r.quantity }}</p>
          <p class="rental-meta">借用时间：{{ formatDateTime(r.startTime) }}</p>
          <p class="rental-meta">归还时间：{{ formatDateTime(r.endTime) }}</p>
          <p v-if="r.reviewComment" class="rental-review">审核意见：{{ r.reviewComment }}</p>
          <div class="rental-footer">
            <span>{{ r.reviewTime ? '审核时间：' + formatDateTime(r.reviewTime) : '等待管理员审核' }}</span>
            <router-link :to="'/tools/' + r.toolId" class="rental-detail">查看农具 →</router-link>
          </div>
        </div>
      </article>
    </div>
  </section>
</template>

<style scoped>
.rental-page {
  max-width: 980px;
  margin: 0 auto;
  color: #52675a;
}

.rental-heading {
  margin-bottom: 24px;
}

.rental-eyebrow {
  margin: 0 0 5px;
  color: #47815a;
  font-size: 12px;
  font-weight: 700;
  letter-spacing: 0.08em;
}

.rental-heading h1 {
  margin: 0 0 6px;
  color: #203b2b;
  font-size: clamp(26px, 4vw, 34px);
}

.rental-heading p {
  margin: 0 0 10px;
  color: #738276;
}

.rental-back {
  font-size: 13px;
  font-weight: 650;
}

.rental-state {
  padding: 24px;
  color: #738276;
  text-align: center;
}

.rental-error {
  color: #a94037;
}

.rental-grid {
  display: grid;
  grid-template-columns: repeat(auto-fit, minmax(min(100%, 300px), 1fr));
  gap: 18px;
}

.rental-card {
  display: flex;
  overflow: hidden;
  flex-direction: column;
  border: 1px solid #e3e9dd;
  border-radius: 16px;
  background: #fff;
  box-shadow: 0 8px 24px rgba(31, 57, 39, 0.05);
}

.rental-image {
  display: grid;
  height: 170px;
  place-items: center;
  overflow: hidden;
  color: #738276;
  background: #edf4e8;
  text-decoration: none;
}

.rental-image img {
  width: 100%;
  height: 100%;
  object-fit: cover;
}

.rental-copy {
  display: flex;
  flex: 1;
  flex-direction: column;
  padding: 16px 18px 18px;
}

.rental-title {
  display: flex;
  align-items: flex-start;
  justify-content: space-between;
  gap: 10px;
}

.rental-title h2 {
  margin: 0;
  font-size: 18px;
}

.rental-title h2 a {
  color: #203b2b;
  text-decoration: none;
}

.rental-title h2 a:hover {
  color: #245c39;
}

.status-chip {
  flex: 0 0 auto;
  padding: 3px 10px;
  border-radius: 999px;
  font-size: 12px;
  font-weight: 700;
  white-space: nowrap;
}

.status-approved {
  color: #2f7a4a;
  background: #e7f3e7;
}

.status-pending {
  color: #8a6d1f;
  background: #f8f1dc;
}

.status-rejected {
  color: #9d4a41;
  background: #f8ece9;
}

.rental-meta {
  margin: 8px 0 0;
  color: #738276;
  font-size: 13px;
}

.rental-review {
  margin: 8px 0 0;
  padding: 8px 10px;
  border-radius: 8px;
  color: #9d4a41;
  background: #f8ece9;
  font-size: 13px;
}

.rental-footer {
  display: flex;
  align-items: center;
  justify-content: space-between;
  gap: 10px;
  margin-top: auto;
  padding-top: 14px;
  color: #8a968b;
  font-size: 12px;
}

.rental-detail {
  color: #34784c;
  font-size: 13px;
  font-weight: 700;
  white-space: nowrap;
}

/* 手机端：降低封面高度，页脚信息允许换行 */
@media (max-width: 480px) {
  .rental-image {
    height: 150px;
  }

  .rental-copy {
    padding: 14px 14px 16px;
  }

  .rental-footer {
    flex-wrap: wrap;
    row-gap: 6px;
  }
}
</style>
