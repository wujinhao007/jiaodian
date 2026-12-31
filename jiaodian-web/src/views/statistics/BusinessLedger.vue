<script setup>
import { computed, onMounted, ref } from 'vue'
import axios from 'axios'
import { formatDateTime } from '../../utils/datetime'
import { moneyText, rangeOf } from '../../utils/statsRange'

const activeTab = ref('purchases')
const farmers = ref([])
const farmerFilter = ref('')
const varietyFilter = ref('')
const startTime = ref('')
const endTime = ref('')
const purchases = ref([])
const purchaseTotal = ref(0)
const purchasePage = ref(1)
const reliefs = ref([])
const reliefTotal = ref(0)
const reliefPage = ref(1)
const size = 10
const loading = ref(true)
const error = ref('')
const modalType = ref('')
const editingId = ref(null)
const form = ref({})
const formError = ref('')
const saving = ref(false)

const initial = rangeOf('year')
startTime.value = initial.start
endTime.value = initial.end
const purchasePageCount = computed(() => Math.max(Math.ceil(purchaseTotal.value / size), 1))
const reliefPageCount = computed(() => Math.max(Math.ceil(reliefTotal.value / size), 1))
const purchaseAmount = computed(() => {
  const weight = Number(form.value.weight)
  const price = Number(form.value.unitPrice)
  if (!Number.isFinite(weight) || !Number.isFinite(price)) return 0
  return Math.round(weight * price * 100) / 100
})

/**
 * 生成 yyyy-MM-ddTHH:mm 形式的本地时间输入值。
 * @param {string|number|Date|null} value 时间值
 * @returns {string} datetime-local 输入值
 */
function localInput(value) {
  const date = value ? new Date(value) : new Date()
  const pad = (item) => String(item).padStart(2, '0')
  return `${date.getFullYear()}-${pad(date.getMonth() + 1)}-${pad(date.getDate())}T${pad(date.getHours())}:${pad(date.getMinutes())}`
}

function rangeParams() {
  return { startTime: startTime.value, endTime: endTime.value }
}

async function loadFarmers() {
  try {
    const response = await axios.get('/api/admin/farmers')
    farmers.value = response.data.data
  } catch (err) {
    error.value = err.response?.data?.message || '农户名册加载失败'
  }
}

/**
 * 加载当前页收购记录。
 */
async function loadPurchases() {
  loading.value = true
  error.value = ''
  try {
    const response = await axios.get('/api/admin/purchases', {
      params: {
        farmerId: farmerFilter.value || undefined,
        varietyName: varietyFilter.value.trim() || undefined,
        ...rangeParams(),
        page: purchasePage.value,
        size
      }
    })
    purchases.value = response.data.data.list
    purchaseTotal.value = response.data.data.total
  } catch (err) {
    error.value = err.response?.data?.message || '收购记录加载失败'
  } finally {
    loading.value = false
  }
}

/**
 * 加载当前页救助金发放记录。
 */
async function loadReliefs() {
  loading.value = true
  error.value = ''
  try {
    const response = await axios.get('/api/admin/relief-fund', {
      params: {
        farmerId: farmerFilter.value || undefined,
        ...rangeParams(),
        page: reliefPage.value,
        size
      }
    })
    reliefs.value = response.data.data.list
    reliefTotal.value = response.data.data.total
  } catch (err) {
    error.value = err.response?.data?.message || '救助金记录加载失败'
  } finally {
    loading.value = false
  }
}

function reloadCurrent() {
  if (activeTab.value === 'purchases') {
    loadPurchases()
  } else {
    loadReliefs()
  }
}

function switchTab(tab) {
  activeTab.value = tab
  farmerFilter.value = ''
  varietyFilter.value = ''
  error.value = ''
  reloadCurrent()
}

function search() {
  if (activeTab.value === 'purchases') {
    purchasePage.value = 1
  } else {
    reliefPage.value = 1
  }
  reloadCurrent()
}

function changePage(nextPage) {
  if (activeTab.value === 'purchases') {
    if (nextPage < 1 || nextPage > purchasePageCount.value) return
    purchasePage.value = nextPage
    loadPurchases()
    return
  }
  if (nextPage < 1 || nextPage > reliefPageCount.value) return
  reliefPage.value = nextPage
  loadReliefs()
}

function openPurchaseModal(record) {
  modalType.value = 'purchase'
  editingId.value = record ? record.id : null
  formError.value = ''
  form.value = record
    ? {
        userId: String(record.userId),
        varietyName: record.varietyName,
        weight: String(record.weight),
        unitPrice: String(record.unitPrice),
        purchaseTime: localInput(record.purchaseTime),
        operator: record.operator || '',
        remark: record.remark || ''
      }
    : {
        userId: '',
        varietyName: '',
        weight: '',
        unitPrice: '',
        purchaseTime: localInput(),
        operator: '',
        remark: ''
      }
}

function openReliefModal() {
  modalType.value = 'relief'
  editingId.value = null
  formError.value = ''
  form.value = {
    userId: '',
    amount: '',
    grantTime: localInput(),
    reason: '',
    operator: '',
    remark: ''
  }
}

function closeModal() {
  modalType.value = ''
  editingId.value = null
  formError.value = ''
}

/**
 * 校验最多两位小数的正数金额或数量。
 * @param {string} value 输入值
 * @returns {boolean} 是否合法
 */
function isPositiveAmount(value) {
  const text = String(value ?? '').trim()
  if (!/^\d+(\.\d{1,2})?$/.test(text)) return false
  return Number(text) > 0
}

async function submitPurchase() {
  const userId = form.value.userId
  if (!userId) {
    formError.value = '请选择收购农户'
    return
  }
  if (!form.value.varietyName.trim()) {
    formError.value = '请填写农产品品种'
    return
  }
  if (!isPositiveAmount(form.value.weight)) {
    formError.value = '收购重量必须是大于 0、最多两位小数的数字'
    return
  }
  if (!isPositiveAmount(form.value.unitPrice)) {
    formError.value = '收购单价必须是大于 0、最多两位小数的数字'
    return
  }
  if (!form.value.purchaseTime) {
    formError.value = '请选择收购时间'
    return
  }
  const payload = {
    userId: Number(userId),
    varietyName: form.value.varietyName.trim(),
    weight: Number(form.value.weight),
    unitPrice: Number(form.value.unitPrice),
    purchaseTime: new Date(form.value.purchaseTime).getTime(),
    operator: form.value.operator.trim() || null,
    remark: form.value.remark.trim() || null
  }
  saving.value = true
  formError.value = ''
  try {
    if (editingId.value) {
      await axios.put(`/api/admin/purchases/${editingId.value}`, payload)
    } else {
      await axios.post('/api/admin/purchases', payload)
    }
    closeModal()
    loadPurchases()
  } catch (err) {
    formError.value = err.response?.data?.message || '收购记录保存失败'
  } finally {
    saving.value = false
  }
}

async function submitRelief() {
  if (!form.value.userId) {
    formError.value = '请选择发放农户'
    return
  }
  if (!isPositiveAmount(form.value.amount)) {
    formError.value = '发放金额必须是大于 0、最多两位小数的数字'
    return
  }
  if (!form.value.grantTime) {
    formError.value = '请选择发放时间'
    return
  }
  const payload = {
    userId: Number(form.value.userId),
    amount: Number(form.value.amount),
    grantTime: new Date(form.value.grantTime).getTime(),
    reason: form.value.reason.trim() || null,
    operator: form.value.operator.trim() || null,
    remark: form.value.remark.trim() || null
  }
  saving.value = true
  formError.value = ''
  try {
    await axios.post('/api/admin/relief-fund', payload)
    closeModal()
    loadReliefs()
  } catch (err) {
    formError.value = err.response?.data?.message || '救助金记录保存失败'
  } finally {
    saving.value = false
  }
}

async function deletePurchase(record) {
  if (!window.confirm(`确定删除 ${record.farmerName || '该农户'} 的 ${record.varietyName} 收购记录吗？删除后无法恢复。`)) {
    return
  }
  try {
    await axios.delete(`/api/admin/purchases/${record.id}`)
    if (purchases.value.length === 1 && purchasePage.value > 1) {
      purchasePage.value -= 1
    }
    loadPurchases()
  } catch (err) {
    window.alert(err.response?.data?.message || '删除收购记录失败')
  }
}

async function deleteRelief(record) {
  if (!window.confirm(`确定删除 ${record.farmerName || '该农户'} 的救助金记录吗？删除后无法恢复。`)) {
    return
  }
  try {
    await axios.delete(`/api/admin/relief-fund/${record.id}`)
    if (reliefs.value.length === 1 && reliefPage.value > 1) {
      reliefPage.value -= 1
    }
    loadReliefs()
  } catch (err) {
    window.alert(err.response?.data?.message || '删除救助金记录失败')
  }
}

/**
 * 拉取筛选条件下的全部记录，供导出使用。
 * @param {string} url 列表接口
 * @param {object} extraParams 额外筛选参数
 * @returns {Promise<Array>} 全部记录
 */
async function fetchAll(url, extraParams) {
  const collected = []
  let currentPage = 1
  while (true) {
    const response = await axios.get(url, {
      params: { ...rangeParams(), ...extraParams, page: currentPage, size: 100 }
    })
    const { list, total } = response.data.data
    collected.push(...list)
    if (collected.length >= total || list.length === 0) break
    currentPage += 1
  }
  return collected
}

async function exportXlsx(filename, sheetName, headers, rows, widths) {
  const module = await import('xlsx')
  const xlsx = module.default ?? module
  const worksheet = xlsx.utils.aoa_to_sheet([headers, ...rows])
  worksheet['!cols'] = widths.map((wch) => ({ wch }))
  const workbook = xlsx.utils.book_new()
  xlsx.utils.book_append_sheet(workbook, worksheet, sheetName)
  const writeFile = xlsx.writeFileXLSX || xlsx.writeFile
  writeFile(workbook, filename)
}

async function exportPurchases() {
  try {
    const rows = await fetchAll('/api/admin/purchases', {
      farmerId: farmerFilter.value || undefined,
      varietyName: varietyFilter.value.trim() || undefined
    })
    await exportXlsx(
      `农产品收购台账_${startTime.value}_${endTime.value}.xlsx`,
      '农产品收购',
      ['收购时间', '农户', '电话', '品种', '重量(公斤)', '单价(元/公斤)', '总金额(元)', '经办人', '备注'],
      rows.map((item) => [
        formatDateTime(item.purchaseTime),
        item.farmerName || '未填写',
        item.farmerPhone || '未填写',
        item.varietyName,
        Number(item.weight).toFixed(2),
        Number(item.unitPrice).toFixed(2),
        Number(item.totalAmount).toFixed(2),
        item.operator || '—',
        item.remark || '—'
      ]),
      [18, 14, 16, 16, 12, 14, 12, 12, 26]
    )
  } catch (err) {
    window.alert(err.response?.data?.message || '导出收购台账失败')
  }
}

async function exportReliefs() {
  try {
    const rows = await fetchAll('/api/admin/relief-fund', {
      farmerId: farmerFilter.value || undefined
    })
    await exportXlsx(
      `救助金发放台账_${startTime.value}_${endTime.value}.xlsx`,
      '救助金发放',
      ['发放时间', '农户', '电话', '发放金额(元)', '发放原因', '经办人', '备注'],
      rows.map((item) => [
        formatDateTime(item.grantTime),
        item.farmerName || '未填写',
        item.farmerPhone || '未填写',
        Number(item.amount).toFixed(2),
        item.reason || '—',
        item.operator || '—',
        item.remark || '—'
      ]),
      [18, 14, 16, 14, 24, 12, 26]
    )
  } catch (err) {
    window.alert(err.response?.data?.message || '导出救助金台账失败')
  }
}

onMounted(async () => {
  await loadFarmers()
  await loadPurchases()
})
</script>

<template>
  <section class="stats-page">
    <header class="page-heading">
      <div>
        <p class="eyebrow">数据统计</p>
        <h1>业务台账</h1>
        <p class="page-description">
          记录合作社向农户收购农产品的流水，以及向农户发放的救助金，收支自动计入经营统计。
        </p>
      </div>
      <router-link to="/profile" class="back-link">返回个人中心</router-link>
    </header>

    <div class="management-tabs" role="tablist" aria-label="台账类型">
      <button
        type="button"
        role="tab"
        :aria-selected="activeTab === 'purchases'"
        :class="{ active: activeTab === 'purchases' }"
        @click="switchTab('purchases')"
      >农产品收购</button>
      <button
        type="button"
        role="tab"
        :aria-selected="activeTab === 'reliefs'"
        :class="{ active: activeTab === 'reliefs' }"
        @click="switchTab('reliefs')"
      >救助金发放</button>
    </div>

    <section v-if="activeTab === 'purchases'" class="content-panel">
      <div class="panel-heading">
        <div>
          <h2>农产品收购</h2>
          <p>共 {{ purchaseTotal }} 条记录；总金额按重量乘以单价自动计算。</p>
        </div>
        <div class="heading-actions">
          <button type="button" class="export-button" @click="exportPurchases">一键导出</button>
          <button type="button" class="primary-button" @click="openPurchaseModal()">新增收购</button>
        </div>
      </div>

      <div class="filter-row">
        <label class="inline-field">
          农户
          <select v-model="farmerFilter">
            <option value="">全部农户</option>
            <option v-for="farmer in farmers" :key="farmer.id" :value="String(farmer.id)">
              {{ farmer.name || farmer.username }}
            </option>
          </select>
        </label>
        <label class="inline-field">
          品种
          <input v-model="varietyFilter" type="search" placeholder="品种名称" />
        </label>
        <label class="inline-field">
          开始
          <input v-model="startTime" type="date" />
        </label>
        <label class="inline-field">
          结束
          <input v-model="endTime" type="date" />
        </label>
        <button type="button" class="filter-button" @click="search">查询</button>
      </div>

      <p v-if="loading" class="state-message">正在加载收购记录…</p>
      <p v-else-if="error" class="state-message error" role="alert">{{ error }}</p>

      <template v-else>
        <div class="table-scroll">
          <table>
            <thead>
              <tr>
                <th>收购时间</th><th>农户</th><th>电话</th><th>品种</th><th>重量</th>
                <th>单价</th><th>总金额</th><th>经办人</th><th>备注</th><th>操作</th>
              </tr>
            </thead>
            <tbody>
              <tr v-for="record in purchases" :key="record.id">
                <td>{{ formatDateTime(record.purchaseTime) }}</td>
                <td>{{ record.farmerName || '未填写' }}</td>
                <td>{{ record.farmerPhone || '未填写' }}</td>
                <td>{{ record.varietyName }}</td>
                <td>{{ moneyText(record.weight) }} 公斤</td>
                <td>¥{{ moneyText(record.unitPrice) }}</td>
                <td class="income">¥{{ moneyText(record.totalAmount) }}</td>
                <td>{{ record.operator || '—' }}</td>
                <td class="remark-cell">{{ record.remark || '—' }}</td>
                <td>
                  <button type="button" class="text-button" @click="openPurchaseModal(record)">编辑</button>
                  <button type="button" class="text-button danger-text" @click="deletePurchase(record)">删除</button>
                </td>
              </tr>
              <tr v-if="purchases.length === 0">
                <td colspan="10" class="empty-cell">没有找到符合筛选条件的收购记录。</td>
              </tr>
            </tbody>
          </table>
        </div>
        <div class="pagination">
          <button type="button" :disabled="purchasePage <= 1" @click="changePage(purchasePage - 1)">上一页</button>
          <span>第 {{ purchasePage }} / {{ purchasePageCount }} 页</span>
          <button type="button" :disabled="purchasePage >= purchasePageCount" @click="changePage(purchasePage + 1)">下一页</button>
        </div>
      </template>
    </section>

    <section v-else class="content-panel">
      <div class="panel-heading">
        <div>
          <h2>救助金发放</h2>
          <p>共 {{ reliefTotal }} 条记录；发放金额计入合作社总支出。</p>
        </div>
        <div class="heading-actions">
          <button type="button" class="export-button" @click="exportReliefs">一键导出</button>
          <button type="button" class="primary-button" @click="openReliefModal">新增发放</button>
        </div>
      </div>

      <div class="filter-row">
        <label class="inline-field">
          农户
          <select v-model="farmerFilter">
            <option value="">全部农户</option>
            <option v-for="farmer in farmers" :key="farmer.id" :value="String(farmer.id)">
              {{ farmer.name || farmer.username }}
            </option>
          </select>
        </label>
        <label class="inline-field">
          开始
          <input v-model="startTime" type="date" />
        </label>
        <label class="inline-field">
          结束
          <input v-model="endTime" type="date" />
        </label>
        <button type="button" class="filter-button" @click="search">查询</button>
      </div>

      <p v-if="loading" class="state-message">正在加载救助金记录…</p>
      <p v-else-if="error" class="state-message error" role="alert">{{ error }}</p>

      <template v-else>
        <div class="table-scroll">
          <table>
            <thead>
              <tr><th>发放时间</th><th>农户</th><th>电话</th><th>发放金额</th><th>发放原因</th><th>经办人</th><th>备注</th><th>操作</th></tr>
            </thead>
            <tbody>
              <tr v-for="record in reliefs" :key="record.id">
                <td>{{ formatDateTime(record.grantTime) }}</td>
                <td>{{ record.farmerName || '未填写' }}</td>
                <td>{{ record.farmerPhone || '未填写' }}</td>
                <td class="expense">¥{{ moneyText(record.amount) }}</td>
                <td>{{ record.reason || '—' }}</td>
                <td>{{ record.operator || '—' }}</td>
                <td class="remark-cell">{{ record.remark || '—' }}</td>
                <td>
                  <button type="button" class="text-button danger-text" @click="deleteRelief(record)">删除</button>
                </td>
              </tr>
              <tr v-if="reliefs.length === 0">
                <td colspan="8" class="empty-cell">没有找到符合筛选条件的救助金记录。</td>
              </tr>
            </tbody>
          </table>
        </div>
        <div class="pagination">
          <button type="button" :disabled="reliefPage <= 1" @click="changePage(reliefPage - 1)">上一页</button>
          <span>第 {{ reliefPage }} / {{ reliefPageCount }} 页</span>
          <button type="button" :disabled="reliefPage >= reliefPageCount" @click="changePage(reliefPage + 1)">下一页</button>
        </div>
      </template>
    </section>

    <div v-if="modalType" class="modal-mask" role="dialog" aria-modal="true" @click.self="closeModal">
      <div class="modal-card">
        <header class="modal-heading">
          <h2>
            {{ modalType === 'purchase' ? (editingId ? '编辑收购记录' : '新增收购记录') : '新增救助金发放' }}
          </h2>
          <button type="button" class="close-button" aria-label="关闭" @click="closeModal">×</button>
        </header>

        <form class="ledger-form" @submit.prevent="modalType === 'purchase' ? submitPurchase() : submitRelief()">
          <label>
            农户
            <select v-model="form.userId" required>
              <option value="" disabled>请选择农户</option>
              <option v-for="farmer in farmers" :key="farmer.id" :value="String(farmer.id)">
                {{ farmer.name || farmer.username }}{{ farmer.phone ? `（${farmer.phone}）` : '' }}
              </option>
            </select>
          </label>

          <template v-if="modalType === 'purchase'">
            <label>
              农产品品种
              <input v-model="form.varietyName" type="text" placeholder="如：小米辣、二荆条" />
            </label>
            <label>
              收购重量（公斤）
              <input v-model="form.weight" type="text" inputmode="decimal" placeholder="如：120.5" />
            </label>
            <label>
              收购单价（元/公斤）
              <input v-model="form.unitPrice" type="text" inputmode="decimal" placeholder="如：3.5" />
            </label>
            <label>
              收购总金额（元）
              <input :value="moneyText(purchaseAmount)" type="text" readonly class="readonly-input" />
            </label>
            <label>
              收购时间
              <input v-model="form.purchaseTime" type="datetime-local" />
            </label>
          </template>

          <template v-else>
            <label>
              发放金额（元）
              <input v-model="form.amount" type="text" inputmode="decimal" placeholder="如：500" />
            </label>
            <label>
              发放时间
              <input v-model="form.grantTime" type="datetime-local" />
            </label>
            <label>
              发放原因
              <input v-model="form.reason" type="text" placeholder="如：因病致困帮扶" />
            </label>
          </template>

          <label>
            经办人
            <input v-model="form.operator" type="text" placeholder="选填" />
          </label>
          <label class="full-field">
            备注
            <textarea v-model="form.remark" rows="2" placeholder="选填"></textarea>
          </label>

          <p v-if="formError" class="form-error" role="alert">{{ formError }}</p>

          <div class="form-actions">
            <button type="submit" class="primary-button" :disabled="saving">
              {{ saving ? '保存中…' : '保存' }}
            </button>
            <button type="button" class="filter-button" :disabled="saving" @click="closeModal">取消</button>
          </div>
        </form>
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
  gap: 12px;
  margin-bottom: 16px;
}

.heading-actions {
  display: flex;
  flex-wrap: wrap;
  gap: 10px;
}

.primary-button,
.export-button,
.filter-button {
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

.filter-button {
  border: 1px solid #dbe4d8;
  color: #245c39;
  background: #fff;
}

.filter-row {
  display: flex;
  flex-wrap: wrap;
  align-items: flex-end;
  gap: 10px 14px;
  margin-bottom: 16px;
}

.inline-field {
  display: flex;
  align-items: center;
  gap: 8px;
  color: #52675a;
  font-size: 13px;
  font-weight: 650;
  white-space: nowrap;
}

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

.inline-field input[type='search'] {
  width: 140px;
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

.remark-cell {
  max-width: 220px;
  overflow: hidden;
  text-overflow: ellipsis;
}

.income {
  color: #245c39;
  font-weight: 650;
}

.expense {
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

.danger-text {
  margin-left: 12px;
  color: #a94037;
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
  width: min(640px, 100%);
  max-height: 88vh;
  overflow-y: auto;
  padding: clamp(18px, 3vw, 26px);
  border-radius: 18px;
  background: #fff;
  box-shadow: 0 24px 60px rgba(20, 36, 26, 0.28);
}

.modal-heading {
  display: flex;
  align-items: center;
  justify-content: space-between;
  gap: 16px;
  margin-bottom: 16px;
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

.ledger-form {
  display: grid;
  grid-template-columns: repeat(auto-fit, minmax(220px, 1fr));
  gap: 14px 16px;
}

.ledger-form label {
  display: grid;
  gap: 6px;
  color: #52675a;
  font-size: 13px;
  font-weight: 650;
}

.ledger-form input,
.ledger-form select,
.ledger-form textarea {
  min-height: 44px;
  padding: 9px 12px;
  border: 1px solid #dbe4d8;
  border-radius: 10px;
  color: #46584b;
  background: #fff;
  font: inherit;
  font-weight: 400;
}

.ledger-form textarea {
  min-height: 70px;
  resize: vertical;
}

.ledger-form input:focus,
.ledger-form select:focus,
.ledger-form textarea:focus {
  border-color: #6f9d79;
  outline: 3px solid rgba(52, 120, 76, 0.12);
}

.readonly-input {
  background: #f5f8f2;
  color: #245c39;
  font-weight: 700;
}

.full-field {
  grid-column: 1 / -1;
}

.form-error {
  grid-column: 1 / -1;
  margin: 0;
  padding: 10px 12px;
  border: 1px solid #f0c9c3;
  border-radius: 10px;
  color: #a94037;
  background: #fdf1ef;
  font-size: 14px;
}

.form-actions {
  grid-column: 1 / -1;
  display: flex;
  gap: 10px;
  justify-content: flex-end;
}

@media (max-width: 640px) {
  .page-heading {
    flex-direction: column;
  }

  .panel-heading {
    align-items: flex-start;
    flex-direction: column;
  }

  .filter-row {
    align-items: stretch;
    flex-direction: column;
  }

  .inline-field {
    justify-content: space-between;
  }

  .inline-field select,
  .inline-field input {
    flex: 1;
  }

  .ledger-form {
    grid-template-columns: 1fr;
  }
}
</style>
