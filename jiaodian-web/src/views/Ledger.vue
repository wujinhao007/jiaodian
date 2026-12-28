<script setup>
import { computed, onMounted, ref } from 'vue'
import axios from 'axios'
import { formatDateTime } from '../utils/datetime'

const ledger = ref({ totalIncome: 0, totalExpense: 0, entries: [] })
const loading = ref(true)
const error = ref('')
const submitting = ref(false)
const activeFilter = ref('all')
const form = ref(createEmptyForm())

const filteredEntries = computed(() => {
  const entries = ledger.value.entries || []
  if (activeFilter.value === 'income') {
    return entries.filter((entry) => entry.source === 'PURCHASE')
  }
  if (activeFilter.value === 'expense') {
    return entries.filter((entry) => entry.source !== 'PURCHASE')
  }
  return entries
})

function createEmptyForm() {
  return {
    cropName: '',
    quantity: '',
    unit: '千克',
    amount: '',
    purchaseTime: nowInputValue(),
    remark: ''
  }
}

function nowInputValue() {
  const now = new Date()
  const pad = (value) => String(value).padStart(2, '0')
  return `${now.getFullYear()}-${pad(now.getMonth() + 1)}-${pad(now.getDate())}T${pad(now.getHours())}:${pad(now.getMinutes())}`
}

function authConfig() {
  return { headers: { Authorization: 'Bearer ' + localStorage.getItem('token') } }
}

function formatMoney(value) {
  return Number(value || 0).toFixed(2)
}

function formatQuantity(value) {
  return String(Number(value || 0))
}

function sourceLabel(source) {
  return {
    RESERVATION: '农资预定',
    RENTAL: '农具租借',
    PURCHASE: '收购收入'
  }[source] || '其他账单'
}

function statusLabel(status) {
  return {
    PENDING: '待审核',
    APPROVED: '已通过',
    REJECTED: '已拒绝'
  }[status] || status
}

async function loadLedger() {
  loading.value = true
  error.value = ''
  try {
    const res = await axios.get('/api/ledger', authConfig())
    ledger.value = res.data.data || { totalIncome: 0, totalExpense: 0, entries: [] }
  } catch (err) {
    error.value = err.response?.data?.message || '账单数据暂时无法加载'
  } finally {
    loading.value = false
  }
}

async function submitIncome() {
  const cropName = form.value.cropName.trim()
  const quantity = Number(form.value.quantity)
  const amount = Number(form.value.amount)
  if (!cropName) {
    alert('请填写农作物名称')
    return
  }
  if (!(quantity > 0)) {
    alert('请填写正确的收购数量')
    return
  }
  if (!(amount > 0)) {
    alert('请填写正确的收购金额')
    return
  }
  if (!form.value.purchaseTime) {
    alert('请选择收购时间')
    return
  }
  submitting.value = true
  try {
    await axios.post('/api/ledger/incomes', {
      cropName,
      quantity,
      unit: form.value.unit.trim() || '千克',
      amount,
      purchaseTime: form.value.purchaseTime + ':00',
      remark: form.value.remark.trim()
    }, authConfig())
    alert('已记录收购收入')
    form.value = createEmptyForm()
    await loadLedger()
  } catch (err) {
    alert(err.response?.data?.message || '收入记录保存失败，请稍后重试')
  } finally {
    submitting.value = false
  }
}

async function removeIncome(entry) {
  if (!window.confirm(`确定删除这条收购收入记录（${entry.title} ¥${formatMoney(entry.amount)}）吗？`)) {
    return
  }
  const id = entry.entryKey.split('-')[1]
  try {
    await axios.delete('/api/ledger/incomes/' + id, authConfig())
    await loadLedger()
  } catch (err) {
    alert(err.response?.data?.message || '删除失败，请稍后重试')
  }
}

// 页面挂载后加载当前用户的账单明细。
onMounted(loadLedger)
</script>

<template>
  <section class="ledger-page">
    <header class="ledger-heading">
      <p class="ledger-eyebrow">常用工具</p>
      <h1>记账本</h1>
      <p>汇总农资预定、农具租借的支出与合作社收购所得，随时查看收支统计。</p>
      <router-link to="/profile" class="ledger-back">← 返回个人中心</router-link>
    </header>

    <section class="ledger-stats">
      <article class="stat-card stat-income">
        <span>总收入</span>
        <strong>¥ {{ formatMoney(ledger.totalIncome) }}</strong>
        <small>合作社收购所得合计</small>
      </article>
      <article class="stat-card stat-expense">
        <span>总支出</span>
        <strong>¥ {{ formatMoney(ledger.totalExpense) }}</strong>
        <small>仅统计审核通过的预定与租借</small>
      </article>
    </section>

    <section class="ledger-panel">
      <div class="ledger-panel-heading">
        <h2>记录收购收入</h2>
        <p>录入农作物被合作社收购的品种、数量和金额，例如“小米辣 100 千克 300 元”。</p>
      </div>
      <form class="income-form" @submit.prevent="submitIncome">
        <label>
          农作物名称
          <input v-model="form.cropName" maxlength="50" placeholder="例如：小米辣" />
        </label>
        <label>
          收购数量
          <span class="quantity-field">
            <input v-model="form.quantity" type="number" min="0.01" step="0.01" placeholder="100" />
            <input v-model="form.unit" maxlength="10" placeholder="千克" />
          </span>
        </label>
        <label>
          收购金额（元）
          <input v-model="form.amount" type="number" min="0.01" step="0.01" placeholder="300" />
        </label>
        <label>
          收购时间
          <input v-model="form.purchaseTime" type="datetime-local" />
        </label>
        <label class="wide-field">
          备注（选填）
          <input v-model="form.remark" maxlength="255" placeholder="例如：合作社上门收购" />
        </label>
        <div class="income-form-actions">
          <button type="submit" :disabled="submitting">{{ submitting ? '保存中…' : '保存收入' }}</button>
        </div>
      </form>
    </section>

    <section class="ledger-panel">
      <div class="ledger-panel-heading ledger-list-heading">
        <div>
          <h2>账单明细</h2>
          <p>支出为提交预定或租借的时间，收入为实际收购时间。</p>
        </div>
        <div class="ledger-filters" role="group" aria-label="账单筛选">
          <button
            type="button"
            class="filter-button"
            :class="{ active: activeFilter === 'all' }"
            @click="activeFilter = 'all'"
          >全部</button>
          <button
            type="button"
            class="filter-button"
            :class="{ active: activeFilter === 'income' }"
            @click="activeFilter = 'income'"
          >收入</button>
          <button
            type="button"
            class="filter-button"
            :class="{ active: activeFilter === 'expense' }"
            @click="activeFilter = 'expense'"
          >支出</button>
        </div>
      </div>

      <p v-if="loading" class="ledger-empty">正在加载账单…</p>
      <p v-else-if="error" class="ledger-empty ledger-error" role="alert">{{ error }}</p>
      <p v-else-if="filteredEntries.length === 0" class="ledger-empty">暂无账单记录。</p>
      <ul v-else class="ledger-list">
        <li v-for="entry in filteredEntries" :key="entry.entryKey" class="ledger-row">
          <div class="ledger-row-main">
            <span class="entry-tag" :class="entry.source === 'PURCHASE' ? 'tag-income' : 'tag-expense'">
              {{ sourceLabel(entry.source) }}
            </span>
            <div class="entry-copy">
              <strong>{{ entry.title }} × {{ formatQuantity(entry.quantity) }}{{ entry.unit }}</strong>
              <small>
                {{ formatDateTime(entry.time) }}
                <template v-if="entry.note"> · {{ entry.note }}</template>
              </small>
            </div>
          </div>
          <div class="ledger-row-side">
            <span class="entry-amount" :class="entry.source === 'PURCHASE' ? 'amount-income' : 'amount-expense'">
              {{ entry.source === 'PURCHASE' ? '+' : '−' }}¥{{ formatMoney(entry.amount) }}
            </span>
            <span
              v-if="entry.status"
              class="entry-status"
              :class="'status-' + entry.status.toLowerCase()"
            >{{ statusLabel(entry.status) }}</span>
            <button
              v-if="entry.source === 'PURCHASE'"
              type="button"
              class="row-delete button-danger"
              @click="removeIncome(entry)"
            >删除</button>
          </div>
        </li>
      </ul>
    </section>
  </section>
</template>

<style scoped>
.ledger-page {
  max-width: 860px;
  margin: 0 auto;
  color: #52675a;
}

.ledger-heading {
  margin-bottom: 24px;
}

.ledger-eyebrow {
  margin: 0 0 5px;
  color: #47815a;
  font-size: 12px;
  font-weight: 700;
  letter-spacing: 0.08em;
}

.ledger-heading h1 {
  margin: 0 0 6px;
  color: #203b2b;
  font-size: clamp(26px, 4vw, 34px);
}

.ledger-heading p {
  margin: 0 0 10px;
  color: #738276;
}

.ledger-back {
  font-size: 13px;
  font-weight: 650;
}

.ledger-stats {
  display: grid;
  grid-template-columns: repeat(auto-fit, minmax(min(100%, 240px), 1fr));
  gap: 14px;
  margin-bottom: 22px;
}

.stat-card {
  display: grid;
  gap: 6px;
  padding: 20px 22px;
  border: 1px solid #e3e9dd;
  border-radius: 15px;
  background: #fff;
}

.stat-card span {
  color: #738276;
  font-size: 13px;
}

.stat-card strong {
  font-size: 28px;
  font-weight: 780;
  letter-spacing: -0.02em;
}

.stat-card small {
  color: #8a968b;
  font-size: 12px;
}

.stat-income strong {
  color: #2f7a4a;
}

.stat-expense strong {
  color: #a94037;
}

.ledger-panel {
  margin-bottom: 22px;
  padding: clamp(18px, 3vw, 26px);
  border: 1px solid #e3e9dd;
  border-radius: 15px;
  background: #fff;
}

.ledger-panel-heading {
  margin-bottom: 16px;
}

.ledger-panel-heading h2 {
  margin: 0 0 4px;
  color: #203b2b;
  font-size: 20px;
}

.ledger-panel-heading p {
  margin: 0;
  color: #738276;
  font-size: 13px;
}

.ledger-list-heading {
  display: flex;
  flex-wrap: wrap;
  align-items: flex-start;
  justify-content: space-between;
  gap: 12px;
}

.income-form {
  display: grid;
  grid-template-columns: repeat(2, minmax(0, 1fr));
  gap: 12px 16px;
}

.income-form label {
  display: grid;
  gap: 6px;
  color: #3c5747;
  font-size: 13px;
  font-weight: 650;
}

.income-form input {
  width: 100%;
  min-height: 42px;
  margin: 0;
  padding: 9px 12px;
  font-size: 14px;
}

.quantity-field {
  display: grid;
  grid-template-columns: minmax(0, 1fr) 84px;
  gap: 8px;
}

.wide-field {
  grid-column: 1 / -1;
}

.income-form-actions {
  grid-column: 1 / -1;
}

.income-form-actions button {
  height: 40px;
  min-height: 40px;
  margin: 0;
  padding: 0 22px;
  border-radius: 9px;
}

.ledger-filters {
  display: flex;
  gap: 8px;
}

.filter-button {
  height: 34px;
  min-height: 34px;
  margin: 0;
  padding: 0 16px;
  border: 1px solid #dfe6da;
  border-radius: 999px;
  color: #55705f;
  background: #f6f9f3;
  font-size: 13px;
  box-shadow: none;
}

.filter-button:hover {
  color: #245c39;
  background: #eef4e8;
  box-shadow: none;
}

.filter-button.active {
  border-color: #34784c;
  color: #fff;
  background: #34784c;
}

.ledger-empty {
  margin: 0;
  padding: 18px;
  border: 1px dashed #e3e9dd;
  border-radius: 12px;
  color: #738276;
  background: #f8faf5;
  font-size: 13px;
}

.ledger-error {
  color: #a94037;
}

.ledger-list {
  display: grid;
  grid-template-columns: 1fr;
  gap: 10px;
  margin: 0;
}

.ledger-list li.ledger-row {
  display: flex;
  flex-direction: row;
  align-items: center;
  justify-content: space-between;
  gap: 14px;
  padding: 13px 16px;
  border: 1px solid #edf0ea;
  border-radius: 12px;
  background: #fcfdfa;
}

.ledger-list li.ledger-row:hover {
  border-color: #d8e4d2;
  box-shadow: 0 8px 18px rgba(31, 57, 39, 0.05);
  transform: none;
}

.ledger-row-main {
  display: flex;
  min-width: 0;
  align-items: center;
  gap: 12px;
}

.entry-tag {
  flex: 0 0 auto;
  padding: 3px 10px;
  border-radius: 999px;
  font-size: 12px;
  font-weight: 700;
}

.tag-income {
  color: #2f7a4a;
  background: #e7f3e7;
}

.tag-expense {
  color: #9d4a41;
  background: #f8ece9;
}

.entry-copy {
  display: grid;
  min-width: 0;
  gap: 2px;
}

.entry-copy strong {
  color: #294333;
  font-size: 14px;
  overflow-wrap: anywhere;
}

.entry-copy small {
  color: #8a968b;
  font-size: 12px;
}

.ledger-row-side {
  display: flex;
  flex: 0 0 auto;
  align-items: center;
  gap: 10px;
}

.entry-amount {
  font-size: 15px;
  font-weight: 750;
}

.amount-income {
  color: #2f7a4a;
}

.amount-expense {
  color: #a94037;
}

.entry-status {
  padding: 2px 9px;
  border-radius: 999px;
  font-size: 12px;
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

.row-delete {
  height: 32px;
  min-height: 32px;
  margin: 0;
  padding: 0 14px;
  border-radius: 8px;
  font-size: 13px;
}

@media (max-width: 640px) {
  .income-form {
    grid-template-columns: 1fr;
  }

  /* 窄屏改为上下排列后必须让子项撑满整行，否则标题会被压成一字一行 */
  .ledger-list li.ledger-row {
    flex-direction: column;
    align-items: stretch;
  }

  .ledger-row-main {
    width: 100%;
    align-items: flex-start;
  }

  .entry-copy {
    flex: 1 1 auto;
    min-width: 0;
  }

  .ledger-row-side {
    width: 100%;
    flex-wrap: wrap;
    justify-content: space-between;
    gap: 8px;
  }
}

/* 手机端：压缩卡片留白，筛选改为三等分按钮，账单右侧信息可换行 */
@media (max-width: 480px) {
  .ledger-stats {
    gap: 10px;
    margin-bottom: 16px;
  }

  .stat-card {
    padding: 16px 18px;
  }

  .stat-card strong {
    font-size: 24px;
  }

  .ledger-panel {
    padding: 16px 14px;
    border-radius: 13px;
  }

  .ledger-list-heading {
    flex-direction: column;
    align-items: stretch;
  }

  .ledger-filters {
    display: grid;
    grid-template-columns: repeat(3, minmax(0, 1fr));
  }

  .filter-button {
    width: 100%;
    height: 36px;
    padding: 0;
  }

  .ledger-list li.ledger-row {
    gap: 10px;
    padding: 12px;
  }

  .ledger-row-main {
    width: 100%;
    align-items: flex-start;
  }

  .ledger-row-side {
    flex-wrap: wrap;
    gap: 8px;
  }

  .entry-copy strong {
    font-size: 13px;
  }

  .entry-copy small {
    font-size: 11px;
    line-height: 1.6;
  }

  .income-form input {
    min-height: 40px;
  }

  .quantity-field {
    grid-template-columns: minmax(0, 1fr) 72px;
  }

  .income-form-actions button {
    width: 100%;
  }
}
</style>
