<script setup>
import { computed, onMounted, ref } from 'vue'
import axios from 'axios'

const activeTab = ref('farmers')
const activeFarmerBusiness = ref('products')
const farmerSearch = ref('')
const farmerAddressFilter = ref('')
const productSearch = ref('')
const productAddressFilter = ref('')
const productItemFilter = ref('')
const productReviewFilter = ref('all')
const productStatusFilter = ref('all')
const toolSearch = ref('')
const toolAddressFilter = ref('')
const toolItemFilter = ref('')
const toolReviewFilter = ref('all')
const toolStatusFilter = ref('all')
const farmers = ref([])
const transactions = ref([])
const selectedFarmer = ref(null)
const farmerTransactions = ref([])
const farmerProductTransactions = computed(() =>
  farmerTransactions.value.filter((record) => record.recordType === '农资购买')
)
const farmerToolTransactions = computed(() =>
  farmerTransactions.value.filter((record) => record.recordType === '农具租借')
)
const productTransactions = computed(() =>
  transactions.value.filter((record) => record.recordType === '农资购买')
)
const toolTransactions = computed(() =>
  transactions.value.filter((record) => record.recordType === '农具租借')
)
const farmerAddressOptions = computed(() => distinctValues(farmers.value, 'address'))
const productAddressOptions = computed(() => distinctValues(productTransactions.value, 'farmerAddress'))
const productItemOptions = computed(() => distinctValues(productTransactions.value, 'itemName'))
const toolAddressOptions = computed(() => distinctValues(toolTransactions.value, 'farmerAddress'))
const toolItemOptions = computed(() => distinctValues(toolTransactions.value, 'itemName'))
const filteredFarmers = computed(() =>
  filterFarmers(farmers.value, farmerSearch.value, farmerAddressFilter.value)
)
const filteredProductTransactions = computed(() =>
  filterTransactions(productTransactions.value, {
    keyword: productSearch.value,
    fields: ['farmerName', 'itemName'],
    address: productAddressFilter.value,
    item: productItemFilter.value,
    review: productReviewFilter.value,
    completion: productStatusFilter.value
  })
)
const filteredToolTransactions = computed(() =>
  filterTransactions(toolTransactions.value, {
    keyword: toolSearch.value,
    fields: ['farmerName', 'itemName'],
    address: toolAddressFilter.value,
    item: toolItemFilter.value,
    review: toolReviewFilter.value,
    completion: toolStatusFilter.value
  })
)
const loading = ref(true)
const detailLoading = ref(false)
const error = ref('')
const detailError = ref('')

function distinctValues(records, field) {
  const values = records
    .map((record) => String(record[field] || '').trim())
    .filter((value) => value && value !== '未填写')
  return [...new Set(values)]
}

function filterFarmers(records, query, address) {
  const keyword = query.trim().toLocaleLowerCase()
  return records.filter((record) => {
    const matchesKeyword = !keyword || ['name', 'username'].some((field) =>
      String(record[field] || '').toLocaleLowerCase().includes(keyword)
    )
    const matchesAddress = !address || record.address === address
    return matchesKeyword && matchesAddress
  })
}

/**
 * 按关键字、地址、农资/农具名称、审核结果和完成状态叠加筛选业务记录。
 *
 * @param {Array} records 业务记录
 * @param {object} options 各筛选项
 * @returns {Array} 满足全部条件的记录
 */
function filterTransactions(records, options) {
  const keyword = options.keyword.trim().toLocaleLowerCase()
  return records.filter((record) => {
    if (keyword && !options.fields.some((field) =>
      String(record[field] || '').toLocaleLowerCase().includes(keyword)
    )) {
      return false
    }
    if (options.address && (record.farmerAddress || '未填写') !== options.address) {
      return false
    }
    if (options.item && record.itemName !== options.item) {
      return false
    }
    if (options.review !== 'all' && record.status !== options.review) {
      return false
    }
    if (options.completion === 'completed' && !record.completed) {
      return false
    }
    if (options.completion === 'pending' && record.completed) {
      return false
    }
    return true
  })
}

function authConfig() {
  return { headers: { Authorization: 'Bearer ' + localStorage.getItem('token') } }
}

async function loadManagementData() {
  loading.value = true
  error.value = ''
  try {
    const [farmerResponse, transactionResponse] = await Promise.all([
      axios.get('/api/admin/farmers', authConfig()),
      axios.get('/api/admin/transactions', authConfig())
    ])
    farmers.value = farmerResponse.data.data
    transactions.value = transactionResponse.data.data
  } catch (err) {
    error.value = err.response?.data?.message || '农户管理数据加载失败'
  } finally {
    loading.value = false
  }
}

async function showFarmer(farmer) {
  selectedFarmer.value = farmer
  activeFarmerBusiness.value = 'products'
  farmerTransactions.value = []
  detailLoading.value = true
  detailError.value = ''
  try {
    const response = await axios.get(
      `/api/admin/farmers/${farmer.id}/transactions`,
      authConfig()
    )
    selectedFarmer.value = response.data.data.farmer
    farmerTransactions.value = response.data.data.transactions
  } catch (err) {
    detailError.value = err.response?.data?.message || '农户业务明细加载失败'
  } finally {
    detailLoading.value = false
  }
}

function formatDate(value) {
  return value ? new Date(value).toLocaleString('zh-CN') : '—'
}

function statusLabel(status) {
  if (status === 'APPROVED') return '审核通过'
  if (status === 'REJECTED') return '审核未通过'
  return '待审核'
}

async function toggleCompletion(record, recordType, event) {
  const nextCompleted = !record.completed
  const confirmText = nextCompleted ? '确定勾选为已完成吗？' : '确定取消勾选为未完成吗？'
  if (!window.confirm(confirmText)) {
    event.target.checked = Boolean(record.completed)
    return
  }
  try {
    await axios.put(
      `/api/admin/transactions/${recordType}/${record.id}/completion`,
      { completed: nextCompleted },
      authConfig()
    )
    record.completed = nextCompleted
  } catch (err) {
    event.target.checked = Boolean(record.completed)
    alert(err.response?.data?.message || '完成状态更新失败，请稍后重试')
  }
}

/**
 * 删除指定农户账号；后端在存在预定或租借记录时会拒绝并返回提示。
 *
 * @param {object} farmer 待删除的农户
 */
async function deleteFarmer(farmer) {
  const label = farmer.name || farmer.username || '该农户'
  if (!window.confirm(`确定删除农户账号“${label}”吗？删除后无法恢复。`)) return
  try {
    await axios.delete(`/api/users/${farmer.id}`, authConfig())
    farmers.value = farmers.value.filter((item) => item.id !== farmer.id)
    transactions.value = transactions.value.filter((record) => record.farmerId !== farmer.id)
    if (selectedFarmer.value?.id === farmer.id) {
      selectedFarmer.value = null
      farmerTransactions.value = []
    }
    alert('农户账号已删除')
  } catch (err) {
    alert(err.response?.data?.message || '删除农户账号失败，请稍后重试')
  }
}

function todayStamp() {
  const now = new Date()
  const pad = (value) => String(value).padStart(2, '0')
  return `${now.getFullYear()}-${pad(now.getMonth() + 1)}-${pad(now.getDate())}`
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

function exportFarmers() {
  exportXlsx(
    `农户名册_${todayStamp()}.xlsx`,
    '农户名册',
    ['姓名', '账号', '电话', '地址'],
    filteredFarmers.value.map((farmer) => [
      farmer.name || '未填写',
      farmer.username || '—',
      farmer.phone || '未填写',
      farmer.address || '未填写'
    ]),
    [14, 16, 18, 32]
  )
}

function exportProductTransactions() {
  exportXlsx(
    `农资汇总_${todayStamp()}.xlsx`,
    '农资汇总',
    ['审核完成时间', '申购农户', '电话', '地址', '农资', '数量', '审核结果', '审核意见', '状态'],
    filteredProductTransactions.value.map((record) => [
      formatDate(record.transactionTime),
      record.farmerName || '未填写',
      record.farmerPhone || '未填写',
      record.farmerAddress || '未填写',
      record.itemName,
      `${record.quantity} ${record.unit || ''}`.trim(),
      statusLabel(record.status),
      record.reviewComment || '—',
      record.completed ? '已完成' : '未完成'
    ]),
    [21, 14, 16, 26, 16, 10, 12, 20, 10]
  )
}

function exportToolTransactions() {
  exportXlsx(
    `农具汇总_${todayStamp()}.xlsx`,
    '农具汇总',
    ['审核完成时间', '租借农户', '电话', '地址', '农具', '数量', '租期', '审核结果', '审核意见', '状态'],
    filteredToolTransactions.value.map((record) => [
      formatDate(record.transactionTime),
      record.farmerName || '未填写',
      record.farmerPhone || '未填写',
      record.farmerAddress || '未填写',
      record.itemName,
      `${record.quantity} ${record.unit || ''}`.trim(),
      `${formatDate(record.startTime)} 至 ${formatDate(record.endTime)}`,
      statusLabel(record.status),
      record.reviewComment || '—',
      record.completed ? '已完成' : '未完成'
    ]),
    [21, 14, 16, 26, 16, 10, 46, 12, 20, 10]
  )
}

onMounted(loadManagementData)
</script>

<template>
  <section class="farmer-management">
    <header class="page-heading">
      <div>
        <p class="eyebrow">合作社管理</p>
        <h1>农户与业务管理</h1>
        <p class="page-description">
          分别管理农户资料、已审核农资预定和已审核农具租借。
        </p>
      </div>
      <router-link to="/profile" class="back-link">返回个人中心</router-link>
    </header>

    <div class="management-tabs" role="tablist" aria-label="管理内容">
      <button
        type="button"
        role="tab"
        :aria-selected="activeTab === 'farmers'"
        :class="{ active: activeTab === 'farmers' }"
        @click="activeTab = 'farmers'"
      >农户名册</button>
      <button
        type="button"
        role="tab"
        :aria-selected="activeTab === 'products'"
        :class="{ active: activeTab === 'products' }"
        @click="activeTab = 'products'"
      >农资汇总</button>
      <button
        type="button"
        role="tab"
        :aria-selected="activeTab === 'tools'"
        :class="{ active: activeTab === 'tools' }"
        @click="activeTab = 'tools'"
      >农具汇总</button>
    </div>

    <p v-if="loading" class="state-message">正在加载管理数据…</p>
    <p v-else-if="error" class="state-message error" role="alert">{{ error }}</p>

    <template v-else>
      <section v-if="activeTab === 'farmers'" class="management-panel">
        <div class="section-heading">
          <div>
            <h2>农户名册</h2>
            <p>共 {{ filteredFarmers.length }} 位匹配农户；选择一位农户查看业务记录。</p>
          </div>
          <button class="export-button" type="button" @click="exportFarmers">
            一键导出表格
          </button>
        </div>
        <div class="filter-row">
          <input
            v-model="farmerSearch"
            class="management-search"
            type="search"
            aria-label="按农户姓名查询"
            placeholder="输入农户姓名或账号查询"
          />
          <label class="filter-field">
            地址
            <select v-model="farmerAddressFilter" aria-label="按农户地址筛选">
              <option value="">全部地址</option>
              <option v-for="address in farmerAddressOptions" :key="address" :value="address">
                {{ address }}
              </option>
            </select>
          </label>
        </div>
        <div class="table-scroll">
          <table>
            <thead>
              <tr><th>姓名</th><th>电话</th><th>地址</th><th>操作</th></tr>
            </thead>
            <tbody>
              <tr v-for="farmer in filteredFarmers" :key="farmer.id">
                <td>{{ farmer.name || farmer.username || '未填写' }}</td>
                <td>{{ farmer.phone || '未填写' }}</td>
                <td>{{ farmer.address || '未填写' }}</td>
                <td>
                  <button class="text-button" type="button" @click="showFarmer(farmer)">
                    查看业务
                  </button>
                  <button class="text-button danger-text" type="button" @click="deleteFarmer(farmer)">
                    删除账号
                  </button>
                </td>
              </tr>
              <tr v-if="filteredFarmers.length === 0">
                <td colspan="4" class="empty-cell">
                  {{ farmers.length === 0 ? '暂无农户信息。' : '没有找到匹配的农户。' }}
                </td>
              </tr>
            </tbody>
          </table>
        </div>

        <section v-if="selectedFarmer" class="farmer-detail">
          <div class="section-heading">
            <div>
              <p class="eyebrow">农户业务明细</p>
              <h2>{{ selectedFarmer.name || selectedFarmer.username }}</h2>
              <p>{{ selectedFarmer.phone || '未填写电话' }} · {{ selectedFarmer.address || '未填写地址' }}</p>
            </div>
          </div>
          <p v-if="detailLoading" class="state-message">正在加载该农户的业务明细…</p>
          <p v-else-if="detailError" class="state-message error" role="alert">{{ detailError }}</p>
          <template v-else>
            <div class="management-tabs farmer-business-tabs" role="tablist" aria-label="农户业务类型">
              <button
                type="button"
                role="tab"
                :aria-selected="activeFarmerBusiness === 'products'"
                :class="{ active: activeFarmerBusiness === 'products' }"
                @click="activeFarmerBusiness = 'products'"
              >农资购买</button>
              <button
                type="button"
                role="tab"
                :aria-selected="activeFarmerBusiness === 'tools'"
                :class="{ active: activeFarmerBusiness === 'tools' }"
                @click="activeFarmerBusiness = 'tools'"
              >农具租借</button>
            </div>
            <section v-if="activeFarmerBusiness === 'products'" class="farmer-transaction-section">
              <div class="table-scroll">
                <table>
                  <thead>
                    <tr><th>农资</th><th>数量</th><th>申请时间</th><th>审核时间</th><th>审核结果</th><th>审核意见</th></tr>
                  </thead>
                  <tbody>
                    <tr v-for="record in farmerProductTransactions" :key="record.id">
                      <td>{{ record.itemName }}</td>
                      <td>{{ record.quantity }} {{ record.unit || '' }}</td>
                      <td>{{ formatDate(record.applicationTime) }}</td>
                      <td>{{ formatDate(record.reviewTime) }}</td>
                      <td>{{ statusLabel(record.status) }}</td>
                      <td>{{ record.reviewComment || '—' }}</td>
                    </tr>
                    <tr v-if="farmerProductTransactions.length === 0">
                      <td colspan="6" class="empty-cell">暂无农资购买记录。</td>
                    </tr>
                  </tbody>
                </table>
              </div>
            </section>

            <section v-else class="farmer-transaction-section">
              <div class="table-scroll">
                <table>
                  <thead>
                    <tr><th>农具</th><th>数量</th><th>申请时间</th><th>租期</th><th>审核时间</th><th>审核结果</th><th>审核意见</th></tr>
                  </thead>
                  <tbody>
                    <tr v-for="record in farmerToolTransactions" :key="record.id">
                      <td>{{ record.itemName }}</td>
                      <td>{{ record.quantity }} {{ record.unit || '' }}</td>
                      <td>{{ formatDate(record.applicationTime) }}</td>
                      <td>{{ formatDate(record.startTime) }} 至 {{ formatDate(record.endTime) }}</td>
                      <td>{{ formatDate(record.reviewTime) }}</td>
                      <td>{{ statusLabel(record.status) }}</td>
                      <td>{{ record.reviewComment || '—' }}</td>
                    </tr>
                    <tr v-if="farmerToolTransactions.length === 0">
                      <td colspan="7" class="empty-cell">暂无农具租借记录。</td>
                    </tr>
                  </tbody>
                </table>
              </div>
            </section>
          </template>
        </section>
      </section>

      <section v-else-if="activeTab === 'products'" class="management-panel">
        <div class="section-heading">
          <div>
            <h2>农资汇总</h2>
            <p>按地址、农资、审核结果和状态叠加筛选；共 {{ filteredProductTransactions.length }} 条匹配记录。</p>
          </div>
          <button class="export-button" type="button" @click="exportProductTransactions">
            一键导出表格
          </button>
        </div>
        <div class="filter-row">
          <input
            v-model="productSearch"
            class="management-search"
            type="search"
            aria-label="按农户或农资名称查询"
            placeholder="输入农户姓名或农资名称查询"
          />
          <label class="filter-field">
            地址
            <select v-model="productAddressFilter" aria-label="按农户地址筛选农资记录">
              <option value="">全部地址</option>
              <option v-for="address in productAddressOptions" :key="address" :value="address">
                {{ address }}
              </option>
            </select>
          </label>
          <label class="filter-field">
            农资
            <select v-model="productItemFilter" aria-label="按农资筛选">
              <option value="">全部农资</option>
              <option v-for="item in productItemOptions" :key="item" :value="item">{{ item }}</option>
            </select>
          </label>
          <label class="filter-field">
            审核结果
            <select v-model="productReviewFilter" aria-label="按审核结果筛选农资记录">
              <option value="all">全部结果</option>
              <option value="APPROVED">审核通过</option>
              <option value="REJECTED">审核未通过</option>
            </select>
          </label>
          <label class="filter-field">
            状态
            <select v-model="productStatusFilter" aria-label="按完成状态筛选农资记录">
              <option value="all">全部状态</option>
              <option value="completed">已完成</option>
              <option value="pending">未完成</option>
            </select>
          </label>
        </div>
        <div class="table-scroll">
          <table>
            <thead>
              <tr><th>审核完成时间</th><th>申购农户</th><th>电话</th><th>地址</th><th>农资</th><th>数量</th><th>审核结果</th><th>审核意见</th><th>状态</th><th>勾选完成</th></tr>
            </thead>
            <tbody>
              <tr v-for="record in filteredProductTransactions" :key="record.id">
                <td>{{ formatDate(record.transactionTime) }}</td>
                <td>{{ record.farmerName || '未填写' }}</td>
                <td>{{ record.farmerPhone || '未填写' }}</td>
                <td>{{ record.farmerAddress || '未填写' }}</td>
                <td>{{ record.itemName }}</td>
                <td>{{ record.quantity }} {{ record.unit || '' }}</td>
                <td>
                  <span class="status-pill" :class="record.status === 'APPROVED' ? 'approved' : 'rejected'">
                    {{ statusLabel(record.status) }}
                  </span>
                </td>
                <td>{{ record.reviewComment || '—' }}</td>
                <td>
                  <span class="status-pill" :class="record.completed ? 'completed' : 'pending'">
                    {{ record.completed ? '已完成' : '未完成' }}
                  </span>
                </td>
                <td>
                  <input
                    class="completion-check"
                    type="checkbox"
                    :checked="Boolean(record.completed)"
                    :aria-label="`将 ${record.itemName} 的农资记录标记为已完成`"
                    @change="toggleCompletion(record, 'products', $event)"
                  />
                </td>
              </tr>
              <tr v-if="filteredProductTransactions.length === 0">
                <td colspan="10" class="empty-cell">没有找到匹配的农资记录。</td>
              </tr>
            </tbody>
          </table>
        </div>
      </section>

      <section v-else class="management-panel">
        <div class="section-heading">
          <div>
            <h2>农具汇总</h2>
            <p>按地址、农具、审核结果和状态叠加筛选；共 {{ filteredToolTransactions.length }} 条匹配记录。</p>
          </div>
          <button class="export-button" type="button" @click="exportToolTransactions">
            一键导出表格
          </button>
        </div>
        <div class="filter-row">
          <input
            v-model="toolSearch"
            class="management-search"
            type="search"
            aria-label="按农户或农具名称查询"
            placeholder="输入农户姓名或农具名称查询"
          />
          <label class="filter-field">
            地址
            <select v-model="toolAddressFilter" aria-label="按农户地址筛选农具记录">
              <option value="">全部地址</option>
              <option v-for="address in toolAddressOptions" :key="address" :value="address">
                {{ address }}
              </option>
            </select>
          </label>
          <label class="filter-field">
            农具
            <select v-model="toolItemFilter" aria-label="按农具筛选">
              <option value="">全部农具</option>
              <option v-for="item in toolItemOptions" :key="item" :value="item">{{ item }}</option>
            </select>
          </label>
          <label class="filter-field">
            审核结果
            <select v-model="toolReviewFilter" aria-label="按审核结果筛选农具记录">
              <option value="all">全部结果</option>
              <option value="APPROVED">审核通过</option>
              <option value="REJECTED">审核未通过</option>
            </select>
          </label>
          <label class="filter-field">
            状态
            <select v-model="toolStatusFilter" aria-label="按完成状态筛选农具记录">
              <option value="all">全部状态</option>
              <option value="completed">已完成</option>
              <option value="pending">未完成</option>
            </select>
          </label>
        </div>
        <div class="table-scroll">
          <table>
            <thead>
              <tr><th>审核完成时间</th><th>租借农户</th><th>电话</th><th>地址</th><th>农具</th><th>数量</th><th>租期</th><th>审核结果</th><th>审核意见</th><th>状态</th><th>勾选完成</th></tr>
            </thead>
            <tbody>
              <tr v-for="record in filteredToolTransactions" :key="record.id">
                <td>{{ formatDate(record.transactionTime) }}</td>
                <td>{{ record.farmerName || '未填写' }}</td>
                <td>{{ record.farmerPhone || '未填写' }}</td>
                <td>{{ record.farmerAddress || '未填写' }}</td>
                <td>{{ record.itemName }}</td>
                <td>{{ record.quantity }} {{ record.unit || '' }}</td>
                <td>{{ formatDate(record.startTime) }} 至 {{ formatDate(record.endTime) }}</td>
                <td>
                  <span class="status-pill" :class="record.status === 'APPROVED' ? 'approved' : 'rejected'">
                    {{ statusLabel(record.status) }}
                  </span>
                </td>
                <td>{{ record.reviewComment || '—' }}</td>
                <td>
                  <span class="status-pill" :class="record.completed ? 'completed' : 'pending'">
                    {{ record.completed ? '已完成' : '未完成' }}
                  </span>
                </td>
                <td>
                  <input
                    class="completion-check"
                    type="checkbox"
                    :checked="Boolean(record.completed)"
                    :aria-label="`将 ${record.itemName} 的农具记录标记为已完成`"
                    @change="toggleCompletion(record, 'tools', $event)"
                  />
                </td>
              </tr>
              <tr v-if="filteredToolTransactions.length === 0">
                <td colspan="11" class="empty-cell">没有找到匹配的农具记录。</td>
              </tr>
            </tbody>
          </table>
        </div>
      </section>
    </template>
  </section>
</template>

<style scoped>
.farmer-management {
  color: #52675a;
}

.page-heading,
.section-heading {
  display: flex;
  align-items: flex-start;
  justify-content: space-between;
  gap: 20px;
}

.page-heading {
  margin-bottom: 28px;
}

h1,
h2,
p {
  margin-top: 0;
}

h1,
h2 {
  color: #203b2b;
}

h1 {
  margin-bottom: 6px;
  font-size: clamp(26px, 4vw, 36px);
}

h2 {
  margin-bottom: 6px;
  font-size: 21px;
}

.eyebrow {
  margin-bottom: 6px;
  color: #47815a;
  font-size: 12px;
  font-weight: 700;
  letter-spacing: 0.08em;
}

.page-description,
.section-heading p {
  margin-bottom: 0;
  color: #738276;
}

.back-link,
.text-button {
  color: #34784c;
  font-weight: 650;
  white-space: nowrap;
}

.management-tabs {
  display: flex;
  gap: 8px;
  margin-bottom: 20px;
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

.management-panel {
  padding: clamp(16px, 3vw, 26px);
  border: 1px solid #e3e9dd;
  border-radius: 16px;
  background: #fff;
  box-shadow: 0 12px 32px rgba(31, 57, 39, 0.05);
}

.section-heading {
  align-items: center;
  margin-bottom: 18px;
}

.record-count {
  color: #637567;
  font-size: 14px;
  white-space: nowrap;
}

.table-scroll {
  overflow-x: auto;
  width: 100%;
}

.management-search {
  display: block;
  width: min(100%, 420px);
  min-height: 42px;
  margin: 0 0 18px;
  padding: 9px 13px;
  border: 1px solid #dbe4d8;
  border-radius: 10px;
  color: #46584b;
  background: #fff;
  font: inherit;
}

.management-search:focus {
  border-color: #6f9d79;
  outline: 3px solid rgba(52, 120, 76, 0.12);
}

.export-button {
  padding: 9px 16px;
  border: 1px solid #b9d3bd;
  border-radius: 10px;
  color: #245c39;
  background: #edf4e8;
  cursor: pointer;
  font: inherit;
  font-weight: 650;
  white-space: nowrap;
}

.export-button:hover {
  background: #e2eede;
}

.filter-row {
  display: flex;
  flex-wrap: wrap;
  align-items: flex-end;
  gap: 10px 14px;
  margin: 0 0 18px;
}

.filter-row .management-search {
  margin: 0;
}

.filter-field {
  display: grid;
  gap: 5px;
  color: #52675a;
  font-size: 13px;
  font-weight: 650;
  white-space: nowrap;
}

.filter-field select {
  min-height: 42px;
  padding: 7px 10px;
  border: 1px solid #dbe4d8;
  border-radius: 10px;
  color: #46584b;
  background: #fff;
  font: inherit;
  font-weight: 400;
}

.filter-field select:focus {
  border-color: #6f9d79;
  outline: 3px solid rgba(52, 120, 76, 0.12);
}

.danger-text {
  margin-left: 12px;
  color: #a94037;
}

.completion-check {
  width: 18px;
  height: 18px;
  accent-color: #34784c;
  cursor: pointer;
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

.text-button {
  padding: 0;
  border: 0;
  background: transparent;
  cursor: pointer;
  font: inherit;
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

.farmer-detail {
  margin-top: 28px;
  padding-top: 22px;
  border-top: 1px solid #e6ebe2;
}

.farmer-business-tabs {
  margin-top: 22px;
}

.status-pill {
  display: inline-flex;
  padding: 3px 9px;
  border-radius: 999px;
  font-size: 12px;
  font-weight: 650;
}

.status-pill.approved {
  color: #2c7042;
  background: #e8f4e9;
}

.status-pill.rejected {
  color: #a4473e;
  background: #fbefed;
}

.status-pill.completed {
  color: #2c7042;
  background: #e8f4e9;
}

.status-pill.pending {
  color: #8a6a2c;
  background: #fbf3e2;
}

@media (max-width: 640px) {
  .page-heading {
    flex-direction: column;
  }

  .section-heading {
    align-items: flex-start;
    flex-direction: column;
  }

  th,
  td {
    padding: 10px;
  }
}
</style>
