<script setup>
import { onMounted, ref } from 'vue'
import axios from 'axios'
import { moneyText, quickRanges, rangeOf } from '../../utils/statsRange'

const activeTab = ref('progress')
const activeQuick = ref('year')
const startTime = ref('')
const endTime = ref('')
const businessType = ref('all')
const rankSortBy = ref('amount')
const progress = ref(null)
const efficiency = ref(null)
const productRank = ref([])
const toolRank = ref([])
const loading = ref(true)
const error = ref('')

const initial = rangeOf('year')
startTime.value = initial.start
endTime.value = initial.end

/**
 * 并行加载进度、效率与两个排行榜。
 */
async function loadAll() {
  loading.value = true
  error.value = ''
  const params = { startTime: startTime.value, endTime: endTime.value }
  try {
    const [progressResponse, efficiencyResponse, productResponse, toolResponse] = await Promise.all([
      axios.get('/api/admin/statistics/business-progress', {
        params: { ...params, businessType: businessType.value }
      }),
      axios.get('/api/admin/statistics/review-efficiency', {
        params: { ...params, businessType: businessType.value }
      }),
      axios.get('/api/admin/statistics/product-rank', {
        params: { ...params, sortBy: rankSortBy.value, limit: 10 }
      }),
      axios.get('/api/admin/statistics/tool-rank', {
        params: { ...params, limit: 10 }
      })
    ])
    progress.value = progressResponse.data.data
    efficiency.value = efficiencyResponse.data.data
    productRank.value = productResponse.data.data
    toolRank.value = toolResponse.data.data
  } catch (err) {
    error.value = err.response?.data?.message || '业务分析数据加载失败'
  } finally {
    loading.value = false
  }
}

/**
 * 切换快捷时间范围。
 * @param {string} key today/week/month/year
 */
function pickQuickRange(key) {
  activeQuick.value = key
  const range = rangeOf(key)
  startTime.value = range.start
  endTime.value = range.end
  loadAll()
}

function applyCustomRange() {
  activeQuick.value = 'custom'
  loadAll()
}

function changeBusinessType() {
  loadAll()
}

function changeRankSort() {
  loadAll()
}

function formatHours(value) {
  const hours = Number(value || 0)
  if (hours <= 0) return '0 小时'
  if (hours < 24) return `${moneyText(hours)} 小时`
  return `${moneyText(hours / 24)} 天`
}

onMounted(loadAll)
</script>

<template>
  <section class="stats-page">
    <header class="page-heading">
      <div>
        <p class="eyebrow">数据统计</p>
        <h1>业务分析</h1>
        <p class="page-description">
          查看业务完成进度、审核效率，以及农资销量与农具租借热度排行。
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
      <label class="range-field">
        业务类型
        <select v-model="businessType" @change="changeBusinessType">
          <option value="all">全部业务</option>
          <option value="reservation">农资预定</option>
          <option value="rental">农具租借</option>
        </select>
      </label>
    </div>

    <div class="management-tabs" role="tablist" aria-label="业务分析内容">
      <button
        type="button"
        role="tab"
        :aria-selected="activeTab === 'progress'"
        :class="{ active: activeTab === 'progress' }"
        @click="activeTab = 'progress'"
      >进度与效率</button>
      <button
        type="button"
        role="tab"
        :aria-selected="activeTab === 'rank'"
        :class="{ active: activeTab === 'rank' }"
        @click="activeTab = 'rank'"
      >热度排行</button>
    </div>

    <p v-if="loading" class="state-message">正在加载业务分析数据…</p>
    <p v-else-if="error" class="state-message error" role="alert">{{ error }}</p>

    <template v-else>
      <section v-if="activeTab === 'progress'" class="content-panel">
        <div class="panel-heading">
          <h2>业务完成进度</h2>
          <p>以审核通过的订单为基数统计完成率。</p>
        </div>
        <div class="stat-grid">
          <article class="stat-card">
            <p class="stat-label">审核通过订单</p>
            <p class="stat-value">{{ progress?.totalApproved || 0 }}</p>
            <p class="stat-hint">已审核通过的订单总数</p>
          </article>
          <article class="stat-card">
            <p class="stat-label">已完成</p>
            <p class="stat-value">{{ progress?.completed || 0 }}</p>
            <p class="stat-hint">管理员已标记完成</p>
          </article>
          <article class="stat-card">
            <p class="stat-label">未完成</p>
            <p class="stat-value">{{ progress?.uncompleted || 0 }}</p>
            <p class="stat-hint">尚未勾选完成的订单</p>
          </article>
          <article class="stat-card primary">
            <p class="stat-label">完成率</p>
            <p class="stat-value">{{ moneyText(progress?.completionRate) }}%</p>
            <p class="stat-hint">已完成 ÷ 审核通过</p>
          </article>
        </div>

        <div class="panel-heading spacing">
          <h2>审核效率</h2>
          <p>已审核订单看响应速度，待审核订单看积压时长。</p>
        </div>
        <div class="detail-grid">
          <div class="detail-item">
            <span>平均审核时长</span>
            <strong>{{ formatHours(efficiency?.avgReviewHours) }}</strong>
          </div>
          <div class="detail-item">
            <span>待审核平均等待时长</span>
            <strong>{{ formatHours(efficiency?.avgPendingHours) }}</strong>
          </div>
          <div class="detail-item">
            <span>待审核农资预定</span>
            <strong class="warn">{{ efficiency?.pendingReservations || 0 }} 单</strong>
          </div>
          <div class="detail-item">
            <span>待审核农具租借</span>
            <strong class="warn">{{ efficiency?.pendingRentals || 0 }} 单</strong>
          </div>
        </div>
        <p
          v-if="(efficiency?.pendingReservations || 0) + (efficiency?.pendingRentals || 0) > 0"
          class="todo-hint"
        >
          当前有 {{ (efficiency?.pendingReservations || 0) + (efficiency?.pendingRentals || 0) }} 单待审核，
          可前往
          <router-link to="/review">农资审核</router-link>
          或
          <router-link to="/rental-review">农具审核</router-link>
          及时处理。
        </p>
        <p v-else class="todo-hint done">当前没有待审核订单，审核工作已清空。</p>
      </section>

      <template v-else>
        <section class="content-panel">
          <div class="panel-heading">
            <h2>农资销量排行 TOP10</h2>
            <label class="inline-field">
              排序
              <select v-model="rankSortBy" @change="changeRankSort">
                <option value="amount">按销售额</option>
                <option value="quantity">按销量</option>
              </select>
            </label>
          </div>
          <div class="table-scroll">
            <table>
              <thead>
                <tr><th>排名</th><th>农资</th><th>累计销量</th><th>累计销售额</th></tr>
              </thead>
              <tbody>
                <tr v-for="item in productRank" :key="item.productId">
                  <td class="rank">{{ item.rank }}</td>
                  <td>{{ item.name }}</td>
                  <td>{{ moneyText(item.quantity) }} {{ item.unit || '' }}</td>
                  <td class="income">¥{{ moneyText(item.amount) }}</td>
                </tr>
                <tr v-if="productRank.length === 0">
                  <td colspan="4" class="empty-cell">本期没有审核通过的农资预定。</td>
                </tr>
              </tbody>
            </table>
          </div>
        </section>

        <section class="content-panel">
          <div class="panel-heading">
            <h2>农具租借排行 TOP10</h2>
            <p>累计租借天数按每单租期乘以数量累加。</p>
          </div>
          <div class="table-scroll">
            <table>
              <thead>
                <tr><th>排名</th><th>农具</th><th>累计租借单量</th><th>累计租借天数</th></tr>
              </thead>
              <tbody>
                <tr v-for="item in toolRank" :key="item.toolId">
                  <td class="rank">{{ item.rank }}</td>
                  <td>{{ item.name }}</td>
                  <td>{{ moneyText(item.rentCount) }} 单</td>
                  <td>{{ moneyText(item.rentDays) }} 天</td>
                </tr>
                <tr v-if="toolRank.length === 0">
                  <td colspan="4" class="empty-cell">本期没有审核通过的农具租借。</td>
                </tr>
              </tbody>
            </table>
          </div>
        </section>
      </template>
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
  margin-bottom: 20px;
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
.inline-field select {
  min-height: 40px;
  padding: 6px 10px;
  border: 1px solid #dbe4d8;
  border-radius: 10px;
  color: #46584b;
  background: #fff;
  font: inherit;
  font-weight: 400;
}

.management-tabs {
  display: flex;
  gap: 8px;
  margin-bottom: 18px;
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

.panel-heading.spacing {
  margin-top: 26px;
}

.stat-grid {
  display: grid;
  grid-template-columns: repeat(auto-fit, minmax(190px, 1fr));
  gap: 14px;
}

.stat-card {
  padding: 16px 18px;
  border: 1px solid #edf0ea;
  border-radius: 14px;
  background: #fafbf8;
}

.stat-card.primary {
  border-color: #c9ddc1;
  background: linear-gradient(160deg, #f3f8ee, #fff);
}

.stat-label {
  margin-bottom: 8px;
  color: #637567;
  font-size: 13px;
  font-weight: 650;
}

.stat-value {
  margin-bottom: 6px;
  color: #203b2b;
  font-size: 28px;
  font-weight: 750;
  line-height: 1.1;
}

.stat-hint {
  margin-bottom: 0;
  color: #738276;
  font-size: 13px;
}

.detail-grid {
  display: grid;
  grid-template-columns: repeat(auto-fit, minmax(200px, 1fr));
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

.detail-item .warn {
  color: #8a5a00;
}

.todo-hint {
  margin: 16px 0 0;
  padding: 12px 14px;
  border: 1px solid #f0e2bd;
  border-radius: 12px;
  background: #fdf7e7;
  color: #8a5a00;
  font-size: 14px;
}

.todo-hint.done {
  border-color: #cfe0c7;
  background: #eef5e6;
  color: #2f5b3c;
}

.todo-hint a {
  color: #245c39;
  font-weight: 650;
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

td.rank {
  color: #245c39;
  font-weight: 750;
}

td.income {
  color: #245c39;
  font-weight: 650;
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
