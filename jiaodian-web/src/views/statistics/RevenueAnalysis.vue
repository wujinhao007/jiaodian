<script setup>
import { computed, onMounted, ref } from 'vue'
import axios from 'axios'
import { formatDateTime } from '../../utils/datetime'
import { moneyText, quickRanges, rangeOf } from '../../utils/statsRange'

const activeQuick = ref('year')
const startTime = ref('')
const endTime = ref('')
const keyword = ref('')
const sortOrder = ref('desc')
const page = ref(1)
const size = 10
const overview = ref(null)
const trend = ref([])
const trendYear = ref(new Date().getFullYear())
const incomeDistribution = ref([])
const expenseDistribution = ref([])
const farmers = ref([])
const farmerTotal = ref(0)
const poorThreshold = ref(500)
const poorFarmers = ref([])
const loading = ref(true)
const error = ref('')
const rankLoading = ref(false)
const poorLoading = ref(false)
const detail = ref(null)
const detailLoading = ref(false)
const detailError = ref('')
const detailTab = ref('purchases')

const initial = rangeOf('year')
startTime.value = initial.start
endTime.value = initial.end

const yearOptions = computed(() => {
  const current = new Date().getFullYear()
  return [current, current - 1, current - 2]
})
const pageCount = computed(() => Math.max(Math.ceil(farmerTotal.value / size), 1))
const trendMax = computed(() =>
  Math.max(1, ...trend.value.flatMap((item) => [Number(item.income), Number(item.expense)]))
)
const detailTabItems = [
  { key: 'purchases', label: '收购明细' },
  { key: 'reservations', label: '农资预定' },
  { key: 'rentals', label: '农具租借' },
  { key: 'reliefs', label: '救助金' }
]

function rangeParams() {
  return { startTime: startTime.value, endTime: endTime.value }
}

/**
 * 加载营收概览、月度趋势与收支结构。
 */
async function loadOverview() {
  loading.value = true
  error.value = ''
  try {
    const [overviewResponse, trendResponse, incomeResponse, expenseResponse] = await Promise.all([
      axios.get('/api/admin/statistics/revenue-overview', { params: rangeParams() }),
      axios.get('/api/admin/statistics/monthly-trend', {
        params: { year: trendYear.value, type: 'revenue' }
      }),
      axios.get('/api/admin/statistics/category-distribution', {
        params: { ...rangeParams(), dimension: 'income' }
      }),
      axios.get('/api/admin/statistics/category-distribution', {
        params: { ...rangeParams(), dimension: 'expense' }
      })
    ])
    overview.value = overviewResponse.data.data
    trend.value = trendResponse.data.data
    incomeDistribution.value = incomeResponse.data.data
    expenseDistribution.value = expenseResponse.data.data
  } catch (err) {
    error.value = err.response?.data?.message || '营收数据加载失败'
  } finally {
    loading.value = false
  }
  loadFarmers()
}

/**
 * 加载农户盈利排行当前页。
 */
async function loadFarmers() {
  rankLoading.value = true
  try {
    const response = await axios.get('/api/admin/statistics/farmer-profit-rank', {
      params: {
        ...rangeParams(),
        sortOrder: sortOrder.value,
        keyword: keyword.value.trim(),
        page: page.value,
        size
      }
    })
    farmers.value = response.data.data.list
    farmerTotal.value = response.data.data.total
  } catch (err) {
    error.value = err.response?.data?.message || '农户盈利数据加载失败'
  } finally {
    rankLoading.value = false
  }
}

/**
 * 加载困难农户名单。
 */
async function loadPoorFarmers() {
  poorLoading.value = true
  try {
    const response = await axios.get('/api/admin/statistics/poor-farmers', {
      params: { ...rangeParams(), threshold: poorThreshold.value }
    })
    poorFarmers.value = response.data.data
  } catch (err) {
    error.value = err.response?.data?.message || '困难农户名单加载失败'
  } finally {
    poorLoading.value = false
  }
}

function pickQuickRange(key) {
  activeQuick.value = key
  const range = rangeOf(key)
  startTime.value = range.start
  endTime.value = range.end
  page.value = 1
  loadOverview()
  loadPoorFarmers()
}

function applyCustomRange() {
  activeQuick.value = 'custom'
  page.value = 1
  loadOverview()
  loadPoorFarmers()
}

function changeTrendYear() {
  axios.get('/api/admin/statistics/monthly-trend', {
    params: { year: trendYear.value, type: 'revenue' }
  }).then((response) => {
    trend.value = response.data.data
  }).catch((err) => {
    error.value = err.response?.data?.message || '月度趋势加载失败'
  })
}

function changeSortOrder() {
  page.value = 1
  loadFarmers()
}

function searchFarmers() {
  page.value = 1
  loadFarmers()
}

function changePage(nextPage) {
  if (nextPage < 1 || nextPage > pageCount.value) return
  page.value = nextPage
  loadFarmers()
}

/**
 * 打开农户收支明细弹窗。
 * @param {object} farmer 农户排行条目
 */
async function showDetail(farmer) {
  detail.value = { farmer: { name: farmer.farmerName, phone: farmer.phone } }
  detailError.value = ''
  detailTab.value = 'purchases'
  detailLoading.value = true
  try {
    const response = await axios.get(
      `/api/admin/statistics/farmer/${farmer.farmerId}/profit-detail`,
      { params: rangeParams() }
    )
    detail.value = response.data.data
  } catch (err) {
    detailError.value = err.response?.data?.message || '农户收支明细加载失败'
  } finally {
    detailLoading.value = false
  }
}

function closeDetail() {
  detail.value = null
  detailError.value = ''
}

function barWidth(value, max) {
  const ratio = Number(value || 0) / (Number(max) || 1)
  return `${Math.min(Math.round(ratio * 100), 100)}%`
}

/**
 * 导出困难农户名单为 xlsx。
 */
async function exportPoorFarmers() {
  if (poorFarmers.value.length === 0) {
    window.alert('当前没有符合条件的困难农户')
    return
  }
  const module = await import('xlsx')
  const xlsx = module.default ?? module
  const headers = ['农户姓名', '电话', '收购收入', '农资支出', '租借支出', '净收益', '交易笔数']
  const rows = poorFarmers.value.map((item) => [
    item.farmerName || '未填写',
    item.phone || '未填写',
    Number(item.purchaseIncome).toFixed(2),
    Number(item.reservationExpense).toFixed(2),
    Number(item.rentalExpense).toFixed(2),
    Number(item.netProfit).toFixed(2),
    item.transactionCount
  ])
  const worksheet = xlsx.utils.aoa_to_sheet([headers, ...rows])
  worksheet['!cols'] = [14, 16, 14, 14, 14, 14, 10].map((wch) => ({ wch }))
  const workbook = xlsx.utils.book_new()
  xlsx.utils.book_append_sheet(workbook, worksheet, '困难农户')
  const writeFile = xlsx.writeFileXLSX || xlsx.writeFile
  writeFile(workbook, `困难农户名单_${startTime.value}_${endTime.value}.xlsx`)
}

onMounted(() => {
  loadOverview()
  loadPoorFarmers()
})
</script>

<template>
  <section class="stats-page">
    <header class="page-heading">
      <div>
        <p class="eyebrow">数据统计</p>
        <h1>经营营收</h1>
        <p class="page-description">
          汇总合作社收入、支出与净利润，查看农户盈利排行和困难农户名单。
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

    <p v-if="loading" class="state-message">正在加载营收数据…</p>
    <p v-else-if="error" class="state-message error" role="alert">{{ error }}</p>

    <template v-else-if="overview">
      <div class="stat-grid">
        <article class="stat-card primary">
          <p class="stat-label">总收入</p>
          <p class="stat-value">¥{{ moneyText(overview.totalIncome) }}</p>
          <p class="stat-hint">
            农资销售 ¥{{ moneyText(overview.productIncome) }} · 农具租借 ¥{{ moneyText(overview.toolIncome) }}
          </p>
        </article>
        <article class="stat-card">
          <p class="stat-label">总支出</p>
          <p class="stat-value">¥{{ moneyText(overview.totalExpense) }}</p>
          <p class="stat-hint">
            农产品收购 ¥{{ moneyText(overview.purchaseExpense) }} · 救助金 ¥{{ moneyText(overview.reliefExpense) }}
          </p>
        </article>
        <article class="stat-card" :class="{ gain: Number(overview.netProfit) >= 0, loss: Number(overview.netProfit) < 0 }">
          <p class="stat-label">净利润</p>
          <p class="stat-value">¥{{ moneyText(overview.netProfit) }}</p>
          <p class="stat-hint">总收入减去总支出</p>
        </article>
        <article class="stat-card">
          <p class="stat-label">活跃农户数</p>
          <p class="stat-value">{{ overview.activeFarmers }}</p>
          <p class="stat-hint">本期交易总笔数 {{ overview.transactionCount }} 笔</p>
        </article>
      </div>

      <div class="two-columns">
        <section class="content-panel">
          <div class="panel-heading">
            <h2>月度趋势</h2>
            <label class="inline-field">
              年份
              <select v-model.number="trendYear" @change="changeTrendYear">
                <option v-for="year in yearOptions" :key="year" :value="year">{{ year }} 年</option>
              </select>
            </label>
          </div>
          <div class="trend-chart">
            <div v-for="item in trend" :key="item.month" class="trend-row">
              <span class="trend-month">{{ item.month }}月</span>
              <div class="trend-bars">
                <div class="trend-bar income" :style="{ width: barWidth(item.income, trendMax) }">
                  <span>收 {{ moneyText(item.income) }}</span>
                </div>
                <div class="trend-bar expense" :style="{ width: barWidth(item.expense, trendMax) }">
                  <span>支 {{ moneyText(item.expense) }}</span>
                </div>
              </div>
              <span class="trend-profit" :class="{ negative: Number(item.profit) < 0 }">
                净 {{ moneyText(item.profit) }}
              </span>
            </div>
          </div>
        </section>

        <section class="content-panel">
          <div class="panel-heading">
            <h2>收支结构</h2>
            <p>占本期对应总额的比例</p>
          </div>
          <p class="dist-title">收入构成</p>
          <div v-for="item in incomeDistribution" :key="item.name" class="dist-row">
            <div class="dist-copy">
              <span>{{ item.name }}</span>
              <span>¥{{ moneyText(item.amount) }} · {{ moneyText(item.ratio) }}%</span>
            </div>
            <div class="dist-track">
              <div class="dist-fill income" :style="{ width: `${item.ratio}%` }"></div>
            </div>
          </div>
          <p class="dist-title spacing">支出构成</p>
          <div v-for="item in expenseDistribution" :key="item.name" class="dist-row">
            <div class="dist-copy">
              <span>{{ item.name }}</span>
              <span>¥{{ moneyText(item.amount) }} · {{ moneyText(item.ratio) }}%</span>
            </div>
            <div class="dist-track">
              <div class="dist-fill expense" :style="{ width: `${item.ratio}%` }"></div>
            </div>
          </div>
        </section>
      </div>

      <section class="content-panel">
        <div class="panel-heading">
          <h2>农户盈利排行</h2>
          <p>共 {{ farmerTotal }} 位农户；净收益 = 收购收入 − 农资支出 − 租借支出</p>
        </div>
        <div class="filter-row">
          <input
            v-model="keyword"
            class="search-input"
            type="search"
            placeholder="输入农户姓名或手机号查询"
            @keyup.enter="searchFarmers"
          />
          <button type="button" class="primary-button" @click="searchFarmers">查询</button>
          <label class="inline-field">
            排序
            <select v-model="sortOrder" @change="changeSortOrder">
              <option value="desc">净收益从高到低</option>
              <option value="asc">净收益从低到高</option>
            </select>
          </label>
        </div>
        <p v-if="rankLoading" class="state-message">正在加载农户盈利数据…</p>
        <div v-else class="table-scroll">
          <table>
            <thead>
              <tr>
                <th>农户</th><th>电话</th><th>收购收入</th><th>农资支出</th>
                <th>租借支出</th><th>净收益</th><th>交易笔数</th><th>操作</th>
              </tr>
            </thead>
            <tbody>
              <tr v-for="farmer in farmers" :key="farmer.farmerId">
                <td>{{ farmer.farmerName || '未填写' }}</td>
                <td>{{ farmer.phone || '未填写' }}</td>
                <td>¥{{ moneyText(farmer.purchaseIncome) }}</td>
                <td>¥{{ moneyText(farmer.reservationExpense) }}</td>
                <td>¥{{ moneyText(farmer.rentalExpense) }}</td>
                <td :class="Number(farmer.netProfit) < 0 ? 'negative' : 'income'">
                  ¥{{ moneyText(farmer.netProfit) }}
                </td>
                <td>{{ farmer.transactionCount }}</td>
                <td>
                  <button type="button" class="text-button" @click="showDetail(farmer)">查看明细</button>
                </td>
              </tr>
              <tr v-if="farmers.length === 0">
                <td colspan="8" class="empty-cell">没有找到符合条件的农户。</td>
              </tr>
            </tbody>
          </table>
        </div>
        <div class="pagination">
          <button type="button" :disabled="page <= 1" @click="changePage(page - 1)">上一页</button>
          <span>第 {{ page }} / {{ pageCount }} 页</span>
          <button type="button" :disabled="page >= pageCount" @click="changePage(page + 1)">下一页</button>
        </div>
      </section>

      <section class="content-panel">
        <div class="panel-heading">
          <h2>困难农户名单</h2>
          <p>净收益低于阈值且本期有交易的农户，可用于救助金发放参考。</p>
        </div>
        <div class="filter-row">
          <label class="inline-field">
            净收益阈值（元）
            <input v-model="poorThreshold" type="number" min="0" step="50" />
          </label>
          <button type="button" class="primary-button" :disabled="poorLoading" @click="loadPoorFarmers">
            {{ poorLoading ? '查询中…' : '筛选' }}
          </button>
          <button type="button" class="export-button" @click="exportPoorFarmers">一键导出名单</button>
        </div>
        <p v-if="poorLoading" class="state-message">正在筛选困难农户…</p>
        <p v-else-if="poorFarmers.length === 0" class="empty-cell">
          当前没有净收益低于 {{ poorThreshold }} 元且有交易的农户。
        </p>
        <div v-else class="table-scroll">
          <table>
            <thead>
              <tr><th>农户</th><th>电话</th><th>收购收入</th><th>支出合计</th><th>净收益</th><th>交易笔数</th></tr>
            </thead>
            <tbody>
              <tr v-for="farmer in poorFarmers" :key="farmer.farmerId">
                <td>{{ farmer.farmerName || '未填写' }}</td>
                <td>{{ farmer.phone || '未填写' }}</td>
                <td>¥{{ moneyText(farmer.purchaseIncome) }}</td>
                <td>¥{{ moneyText(Number(farmer.reservationExpense) + Number(farmer.rentalExpense)) }}</td>
                <td :class="Number(farmer.netProfit) < 0 ? 'negative' : 'income'">
                  ¥{{ moneyText(farmer.netProfit) }}
                </td>
                <td>{{ farmer.transactionCount }}</td>
              </tr>
            </tbody>
          </table>
        </div>
      </section>
    </template>

    <div v-if="detail" class="modal-mask" role="dialog" aria-modal="true" @click.self="closeDetail">
      <div class="modal-card">
        <header class="modal-heading">
          <div>
            <p class="eyebrow">农户收支明细</p>
            <h2>{{ detail.farmer?.name || detail.farmer?.username || '农户' }}</h2>
            <p>{{ detail.farmer?.phone || '未填写电话' }} · {{ detail.farmer?.address || '未填写地址' }}</p>
          </div>
          <button type="button" class="close-button" aria-label="关闭" @click="closeDetail">×</button>
        </header>

        <p v-if="detailLoading" class="state-message">正在加载收支明细…</p>
        <p v-else-if="detailError" class="state-message error" role="alert">{{ detailError }}</p>

        <template v-else>
          <div class="detail-grid">
            <div class="detail-item">
              <span>收购收入</span>
              <strong class="income">¥{{ moneyText(detail.purchaseIncome) }}</strong>
            </div>
            <div class="detail-item">
              <span>农资支出</span>
              <strong class="expense">¥{{ moneyText(detail.reservationExpense) }}</strong>
            </div>
            <div class="detail-item">
              <span>租借支出</span>
              <strong class="expense">¥{{ moneyText(detail.rentalExpense) }}</strong>
            </div>
            <div class="detail-item">
              <span>救助金</span>
              <strong>¥{{ moneyText(detail.reliefAmount) }}</strong>
            </div>
            <div class="detail-item">
              <span>净收益</span>
              <strong :class="Number(detail.netProfit) < 0 ? 'negative' : 'income'">
                ¥{{ moneyText(detail.netProfit) }}
              </strong>
            </div>
            <div class="detail-item">
              <span>交易笔数</span>
              <strong>{{ detail.transactionCount }} 笔</strong>
            </div>
          </div>

          <div class="management-tabs detail-tabs" role="tablist" aria-label="明细类型">
            <button
              v-for="item in detailTabItems"
              :key="item.key"
              type="button"
              role="tab"
              :aria-selected="detailTab === item.key"
              :class="{ active: detailTab === item.key }"
              @click="detailTab = item.key"
            >{{ item.label }}</button>
          </div>

          <div class="table-scroll">
            <table v-if="detailTab === 'reliefs'">
              <thead>
                <tr><th>发放原因</th><th>金额</th><th>时间</th></tr>
              </thead>
              <tbody>
                <tr v-for="item in detail.reliefs || []" :key="item.id">
                  <td>{{ item.note || '救助金发放' }}</td>
                  <td>¥{{ moneyText(item.amount) }}</td>
                  <td>{{ formatDateTime(item.time) }}</td>
                </tr>
                <tr v-if="(detail.reliefs || []).length === 0">
                  <td colspan="3" class="empty-cell">暂无救助金记录。</td>
                </tr>
              </tbody>
            </table>
            <table v-else>
              <thead>
                <tr><th>名称</th><th>数量</th><th>金额</th><th>时间</th><th>备注</th></tr>
              </thead>
              <tbody>
                <tr v-for="item in detail[detailTab] || []" :key="item.id">
                  <td>{{ item.itemName }}</td>
                  <td>{{ item.quantity === null ? '—' : `${moneyText(item.quantity)} ${item.unit || ''}` }}</td>
                  <td>¥{{ moneyText(item.amount) }}</td>
                  <td>{{ formatDateTime(item.time) }}</td>
                  <td>{{ item.note || '—' }}</td>
                </tr>
                <tr v-if="(detail[detailTab] || []).length === 0">
                  <td colspan="5" class="empty-cell">暂无明细记录。</td>
                </tr>
              </tbody>
            </table>
          </div>
        </template>
      </div>
    </div>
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

.range-field,
.inline-field {
  display: grid;
  gap: 5px;
  color: #52675a;
  font-size: 13px;
  font-weight: 650;
  white-space: nowrap;
}

.inline-field {
  display: flex;
  align-items: center;
  gap: 8px;
}

.range-field input,
.range-field select,
.inline-field select,
.inline-field input {
  min-height: 40px;
  padding: 6px 10px;
  border: 1px solid #dbe4d8;
  border-radius: 10px;
  color: #46584b;
  background: #fff;
  font: inherit;
  font-weight: 400;
}

.inline-field input {
  width: 110px;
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
  font-size: clamp(24px, 3.6vw, 32px);
  font-weight: 750;
  line-height: 1.1;
}

.stat-hint {
  margin-bottom: 0;
  color: #738276;
  font-size: 13px;
}

.two-columns {
  display: grid;
  grid-template-columns: repeat(auto-fit, minmax(320px, 1fr));
  gap: 16px;
}

.content-panel {
  margin-bottom: 20px;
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

.trend-chart {
  display: grid;
  gap: 10px;
}

.trend-row {
  display: grid;
  grid-template-columns: 46px minmax(0, 1fr) 120px;
  align-items: center;
  gap: 10px;
}

.trend-month {
  color: #637567;
  font-size: 13px;
}

.trend-bars {
  display: grid;
  gap: 4px;
}

.trend-bar {
  min-height: 18px;
  border-radius: 5px;
  color: #fff;
  font-size: 11px;
  line-height: 18px;
  white-space: nowrap;
  transition: width 220ms ease;
}

.trend-bar span {
  padding-left: 6px;
}

.trend-bar.income {
  background: #5a9a6e;
}

.trend-bar.expense {
  background: #c97b70;
}

.trend-profit {
  color: #245c39;
  font-size: 13px;
  font-weight: 650;
  text-align: right;
}

.trend-profit.negative {
  color: #a94037;
}

.dist-title {
  margin-bottom: 12px;
  color: #203b2b;
  font-size: 15px;
  font-weight: 700;
}

.dist-title.spacing {
  margin-top: 20px;
}

.dist-row {
  margin-bottom: 12px;
}

.dist-copy {
  display: flex;
  justify-content: space-between;
  gap: 12px;
  margin-bottom: 6px;
  color: #52675a;
  font-size: 13px;
}

.dist-track {
  height: 10px;
  border-radius: 999px;
  background: #eff3ea;
  overflow: hidden;
}

.dist-fill {
  height: 100%;
  border-radius: 999px;
  transition: width 220ms ease;
}

.dist-fill.income {
  background: #5a9a6e;
}

.dist-fill.expense {
  background: #c97b70;
}

.filter-row {
  display: flex;
  flex-wrap: wrap;
  align-items: center;
  gap: 10px 14px;
  margin-bottom: 16px;
}

.search-input {
  min-height: 42px;
  min-width: 240px;
  padding: 8px 13px;
  border: 1px solid #dbe4d8;
  border-radius: 10px;
  color: #46584b;
  background: #fff;
  font: inherit;
}

.primary-button,
.export-button {
  min-height: 42px;
  padding: 9px 16px;
  border-radius: 10px;
  cursor: pointer;
  font: inherit;
  font-weight: 650;
  white-space: nowrap;
}

.primary-button {
  border: 1px solid #245c39;
  color: #fff;
  background: #245c39;
}

.primary-button:disabled {
  opacity: 0.65;
  cursor: not-allowed;
}

.export-button {
  border: 1px solid #b9d3bd;
  color: #245c39;
  background: #edf4e8;
}

.export-button:hover {
  background: #e2eede;
}

.table-scroll {
  overflow-x: auto;
  width: 100%;
}

table {
  width: 100%;
  border-collapse: collapse;
  text-align: left;
  white-space: nowrap;
}

th,
td {
  padding: 12px 14px;
  border-bottom: 1px solid #edf0ea;
  vertical-align: top;
}

th {
  color: #52675a;
  background: #f7f9f5;
  font-size: 13px;
  font-weight: 700;
}

td {
  color: #46584b;
  font-size: 14px;
}

.income {
  color: #245c39;
  font-weight: 650;
}

.expense,
.negative {
  color: #a94037;
  font-weight: 650;
}

.text-button {
  padding: 0;
  border: 0;
  color: #34784c;
  background: transparent;
  cursor: pointer;
  font: inherit;
  font-weight: 650;
}

.pagination {
  display: flex;
  align-items: center;
  justify-content: flex-end;
  gap: 12px;
  margin-top: 14px;
  color: #637567;
  font-size: 13px;
}

.pagination button {
  padding: 7px 14px;
  border: 1px solid #dbe4d8;
  border-radius: 9px;
  color: #245c39;
  background: #fff;
  cursor: pointer;
  font: inherit;
}

.pagination button:disabled {
  color: #a7b3a8;
  cursor: not-allowed;
}

.empty-cell,
.state-message {
  padding: 20px;
  color: #788679;
  text-align: center;
}

.error {
  color: #a94037;
}

.modal-mask {
  position: fixed;
  inset: 0;
  z-index: 40;
  display: flex;
  align-items: center;
  justify-content: center;
  padding: 20px;
  background: rgba(24, 42, 30, 0.45);
}

.modal-card {
  width: min(980px, 100%);
  max-height: 88vh;
  overflow-y: auto;
  padding: clamp(18px, 3vw, 28px);
  border-radius: 18px;
  background: #fff;
  box-shadow: 0 24px 60px rgba(20, 36, 26, 0.28);
}

.modal-heading {
  display: flex;
  align-items: flex-start;
  justify-content: space-between;
  gap: 16px;
  margin-bottom: 16px;
}

.modal-heading p {
  margin-bottom: 0;
  color: #738276;
}

.close-button {
  width: 38px;
  height: 38px;
  border: 1px solid #dbe4d8;
  border-radius: 10px;
  color: #52675a;
  background: #fff;
  cursor: pointer;
  font-size: 20px;
  line-height: 1;
}

.detail-grid {
  display: grid;
  grid-template-columns: repeat(auto-fit, minmax(160px, 1fr));
  gap: 12px;
  margin-bottom: 8px;
}

.detail-item {
  display: grid;
  gap: 6px;
  padding: 12px 14px;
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
  font-size: 18px;
}

.management-tabs {
  display: flex;
  gap: 8px;
  margin: 18px 0 14px;
  padding-bottom: 10px;
  border-bottom: 1px solid #e3e9dd;
}

.management-tabs button {
  padding: 9px 15px;
  border: 0;
  border-radius: 10px;
  color: #657568;
  background: transparent;
  cursor: pointer;
  font: inherit;
}

.management-tabs button.active {
  color: #245c39;
  background: #edf4e8;
  font-weight: 700;
}

@media (max-width: 640px) {
  .page-heading {
    flex-direction: column;
  }

  .range-bar {
    align-items: stretch;
    flex-direction: column;
  }

  .modal-card {
    padding: 16px;
  }
}
</style>
