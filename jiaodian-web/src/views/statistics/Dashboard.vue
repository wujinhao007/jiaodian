<script setup>
import { onMounted, ref } from 'vue'
import axios from 'axios'
import { moneyText, quickRanges, rangeOf } from '../../utils/statsRange'

const activeQuick = ref('year')
const startTime = ref('')
const endTime = ref('')
const data = ref(null)
const loading = ref(true)
const error = ref('')

const initial = rangeOf('year')
startTime.value = initial.start
endTime.value = initial.end

/**
 * 加载首页概览指标。
 */
async function loadDashboard() {
  loading.value = true
  error.value = ''
  try {
    const response = await axios.get('/api/admin/statistics/dashboard', {
      params: { startTime: startTime.value, endTime: endTime.value }
    })
    data.value = response.data.data
  } catch (err) {
    error.value = err.response?.data?.message || '概览数据加载失败'
  } finally {
    loading.value = false
  }
}

/**
 * 切换快捷时间范围并重新查询。
 * @param {string} key today/week/month/year
 */
function pickQuickRange(key) {
  activeQuick.value = key
  const range = rangeOf(key)
  startTime.value = range.start
  endTime.value = range.end
  loadDashboard()
}

/**
 * 自定义时间范围变更后重新查询。
 */
function applyCustomRange() {
  activeQuick.value = 'custom'
  loadDashboard()
}

onMounted(loadDashboard)
</script>

<template>
  <section class="stats-page">
    <header class="page-heading">
      <div>
        <p class="eyebrow">数据统计</p>
        <h1>数据概览</h1>
        <p class="page-description">
          汇总农户规模、待办审核、库存预警与本期收支，默认展示本年度数据。
        </p>
      </div>
      <router-link to="/profile" class="back-link">返回个人中心</router-link>
    </header>

    <div class="range-bar">
      <div class="quick-ranges">
        <button
          v-for="item in quickRanges"
          :key="item.key"
          type="button"
          :class="{ active: activeQuick === item.key }"
          @click="pickQuickRange(item.key)"
        >{{ item.label }}</button>
      </div>
      <label class="range-field">
        开始
        <input v-model="startTime" type="date" @change="applyCustomRange" />
      </label>
      <label class="range-field">
        结束
        <input v-model="endTime" type="date" @change="applyCustomRange" />
      </label>
    </div>

    <p v-if="loading" class="state-message">正在加载概览数据…</p>
    <p v-else-if="error" class="state-message error" role="alert">{{ error }}</p>

    <template v-else-if="data">
      <div class="stat-grid">
        <article class="stat-card primary">
          <p class="stat-label">总农户数</p>
          <p class="stat-value">{{ data.totalFarmers }}</p>
          <p class="stat-hint">本期新增 {{ data.newFarmers }} 户</p>
        </article>
        <article class="stat-card">
          <p class="stat-label">待审核总数</p>
          <p class="stat-value">{{ data.pendingReservations + data.pendingRentals }}</p>
          <p class="stat-hint">
            农资 {{ data.pendingReservations }} 单 · 农具 {{ data.pendingRentals }} 单
          </p>
        </article>
        <article class="stat-card">
          <p class="stat-label">库存预警项</p>
          <p class="stat-value" :class="{ danger: data.stockWarningCount > 0 }">
            {{ data.stockWarningCount }}
          </p>
          <p class="stat-hint">
            <router-link to="/statistics/stock">查看库存预警</router-link>
          </p>
        </article>
        <article class="stat-card" :class="{ gain: Number(data.netProfit) >= 0, loss: Number(data.netProfit) < 0 }">
          <p class="stat-label">本期净利润</p>
          <p class="stat-value">¥{{ moneyText(data.netProfit) }}</p>
          <p class="stat-hint">总收入减去总支出</p>
        </article>
      </div>

      <section class="overview-panel">
        <div class="panel-heading">
          <h2>本期业务与收支</h2>
          <p>{{ startTime }} 至 {{ endTime }}</p>
        </div>
        <div class="detail-grid">
          <div class="detail-item">
            <span>农资预定单量</span>
            <strong>{{ data.reservationCount }} 单</strong>
          </div>
          <div class="detail-item">
            <span>农具租借单量</span>
            <strong>{{ data.rentalCount }} 单</strong>
          </div>
          <div class="detail-item">
            <span>审核通过率</span>
            <strong>{{ moneyText(data.approvalRate) }}%</strong>
          </div>
          <div class="detail-item">
            <span>合作社总收入</span>
            <strong class="income">¥{{ moneyText(data.totalIncome) }}</strong>
          </div>
          <div class="detail-item">
            <span>合作社总支出</span>
            <strong class="expense">¥{{ moneyText(data.totalExpense) }}</strong>
          </div>
          <div class="detail-item">
            <span>合作社净利润</span>
            <strong>¥{{ moneyText(data.netProfit) }}</strong>
          </div>
        </div>
      </section>
    </template>
  </section>
</template>

<style scoped>
.stats-page {
  color: #52675a;
}

.page-heading {
  display: flex;
  align-items: flex-start;
  justify-content: space-between;
  gap: 20px;
  margin-bottom: 24px;
}

h1,
h2,
p {
  margin-top: 0;
}

h1 {
  margin-bottom: 6px;
  color: #203b2b;
  font-size: clamp(26px, 4vw, 36px);
}

h2 {
  margin-bottom: 4px;
  color: #203b2b;
  font-size: 20px;
}

.eyebrow {
  margin-bottom: 6px;
  color: #47815a;
  font-size: 12px;
  font-weight: 700;
  letter-spacing: 0.08em;
}

.page-description,
.panel-heading p {
  margin-bottom: 0;
  color: #738276;
}

.back-link {
  color: #34784c;
  font-weight: 650;
  white-space: nowrap;
}

.range-bar {
  display: flex;
  flex-wrap: wrap;
  align-items: flex-end;
  gap: 12px 18px;
  margin-bottom: 22px;
  padding: 14px 16px;
  border: 1px solid #e3e9dd;
  border-radius: 14px;
  background: #fff;
}

.quick-ranges {
  display: flex;
  flex-wrap: wrap;
  gap: 8px;
}

.quick-ranges button {
  padding: 8px 15px;
  border: 1px solid #dbe4d8;
  border-radius: 999px;
  color: #657568;
  background: #fff;
  cursor: pointer;
  font: inherit;
}

.quick-ranges button.active {
  border-color: #b9d3bd;
  color: #245c39;
  background: #edf4e8;
  font-weight: 700;
}

.range-field {
  display: grid;
  gap: 5px;
  color: #52675a;
  font-size: 13px;
  font-weight: 650;
}

.range-field input {
  min-height: 40px;
  padding: 6px 10px;
  border: 1px solid #dbe4d8;
  border-radius: 10px;
  color: #46584b;
  background: #fff;
  font: inherit;
  font-weight: 400;
}

.stat-grid {
  display: grid;
  grid-template-columns: repeat(auto-fit, minmax(210px, 1fr));
  gap: 16px;
  margin-bottom: 22px;
}

.stat-card {
  padding: 18px 20px;
  border: 1px solid #e3e9dd;
  border-radius: 16px;
  background: #fff;
  box-shadow: 0 12px 32px rgba(31, 57, 39, 0.05);
}

.stat-card.primary {
  border-color: #c9ddc1;
  background: linear-gradient(160deg, #f3f8ee, #fff);
}

.stat-card.gain .stat-value {
  color: #245c39;
}

.stat-card.loss .stat-value {
  color: #a94037;
}

.stat-label {
  margin-bottom: 10px;
  color: #637567;
  font-size: 14px;
  font-weight: 650;
}

.stat-value {
  margin-bottom: 8px;
  color: #203b2b;
  font-size: clamp(26px, 4vw, 34px);
  font-weight: 750;
  line-height: 1.1;
}

.stat-value.danger {
  color: #a94037;
}

.stat-hint {
  margin-bottom: 0;
  color: #738276;
  font-size: 13px;
}

.stat-hint a {
  color: #34784c;
  font-weight: 650;
}

.overview-panel {
  padding: clamp(16px, 3vw, 26px);
  border: 1px solid #e3e9dd;
  border-radius: 16px;
  background: #fff;
  box-shadow: 0 12px 32px rgba(31, 57, 39, 0.05);
}

.panel-heading {
  display: flex;
  flex-wrap: wrap;
  align-items: center;
  justify-content: space-between;
  gap: 10px;
  margin-bottom: 16px;
}

.detail-grid {
  display: grid;
  grid-template-columns: repeat(auto-fit, minmax(180px, 1fr));
  gap: 12px;
}

.detail-item {
  display: grid;
  gap: 6px;
  padding: 14px 16px;
  border: 1px solid #edf0ea;
  border-radius: 12px;
  background: #fafbf8;
}

.detail-item span {
  color: #637567;
  font-size: 13px;
}

.detail-item strong {
  color: #203b2b;
  font-size: 19px;
}

.detail-item .income {
  color: #245c39;
}

.detail-item .expense {
  color: #a94037;
}

.state-message {
  padding: 24px;
  border: 1px solid #e3e9dd;
  border-radius: 14px;
  background: #fff;
  color: #788679;
  text-align: center;
}

.error {
  color: #a94037;
}

@media (max-width: 640px) {
  .page-heading {
    flex-direction: column;
  }

  .range-bar {
    align-items: stretch;
    flex-direction: column;
  }
}
</style>
