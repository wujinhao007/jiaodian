<script setup>
import { computed, onMounted, ref } from 'vue'
import axios from 'axios'

const activeTab = ref('farmers')
const activeFarmerBusiness = ref('products')
const farmerSearch = ref('')
const productSearch = ref('')
const toolSearch = ref('')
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
const filteredFarmers = computed(() =>
  filterByName(farmers.value, farmerSearch.value, ['name', 'username'])
)
const filteredProductTransactions = computed(() =>
  filterByName(productTransactions.value, productSearch.value, ['farmerName', 'itemName'])
)
const filteredToolTransactions = computed(() =>
  filterByName(toolTransactions.value, toolSearch.value, ['farmerName', 'itemName'])
)
const loading = ref(true)
const detailLoading = ref(false)
const error = ref('')
const detailError = ref('')

function filterByName(records, query, fields) {
  const keyword = query.trim().toLocaleLowerCase()
  if (!keyword) return records
  return records.filter((record) =>
    fields.some((field) => String(record[field] || '').toLocaleLowerCase().includes(keyword))
  )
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
        </div>
        <input
          v-model="farmerSearch"
          class="management-search"
          type="search"
          aria-label="按农户姓名查询"
          placeholder="输入农户姓名查询"
        />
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
            <p>按申购农户或农资名称查询；共 {{ filteredProductTransactions.length }} 条匹配记录。</p>
          </div>
        </div>
        <input
          v-model="productSearch"
          class="management-search"
          type="search"
          aria-label="按农户或农资名称查询"
          placeholder="输入农户姓名或农资名称查询"
        />
        <div class="table-scroll">
          <table>
            <thead>
              <tr><th>审核完成时间</th><th>申购农户</th><th>电话</th><th>农资</th><th>数量</th><th>审核结果</th><th>审核意见</th></tr>
            </thead>
            <tbody>
              <tr v-for="record in filteredProductTransactions" :key="record.id">
                <td>{{ formatDate(record.transactionTime) }}</td>
                <td>{{ record.farmerName || '未填写' }}</td>
                <td>{{ record.farmerPhone || '未填写' }}</td>
                <td>{{ record.itemName }}</td>
                <td>{{ record.quantity }} {{ record.unit || '' }}</td>
                <td>
                  <span class="status-pill" :class="record.status === 'APPROVED' ? 'approved' : 'rejected'">
                    {{ statusLabel(record.status) }}
                  </span>
                </td>
                <td>{{ record.reviewComment || '—' }}</td>
              </tr>
              <tr v-if="filteredProductTransactions.length === 0">
                <td colspan="7" class="empty-cell">没有找到匹配的农资记录。</td>
              </tr>
            </tbody>
          </table>
        </div>
      </section>

      <section v-else class="management-panel">
        <div class="section-heading">
          <div>
            <h2>农具汇总</h2>
            <p>按租借农户或农具名称查询；共 {{ filteredToolTransactions.length }} 条匹配记录。</p>
          </div>
        </div>
        <input
          v-model="toolSearch"
          class="management-search"
          type="search"
          aria-label="按农户或农具名称查询"
          placeholder="输入农户姓名或农具名称查询"
        />
        <div class="table-scroll">
          <table>
            <thead>
              <tr><th>审核完成时间</th><th>租借农户</th><th>电话</th><th>农具</th><th>数量</th><th>租期</th><th>审核结果</th><th>审核意见</th></tr>
            </thead>
            <tbody>
              <tr v-for="record in filteredToolTransactions" :key="record.id">
                <td>{{ formatDate(record.transactionTime) }}</td>
                <td>{{ record.farmerName || '未填写' }}</td>
                <td>{{ record.farmerPhone || '未填写' }}</td>
                <td>{{ record.itemName }}</td>
                <td>{{ record.quantity }} {{ record.unit || '' }}</td>
                <td>{{ formatDate(record.startTime) }} 至 {{ formatDate(record.endTime) }}</td>
                <td>
                  <span class="status-pill" :class="record.status === 'APPROVED' ? 'approved' : 'rejected'">
                    {{ statusLabel(record.status) }}
                  </span>
                </td>
                <td>{{ record.reviewComment || '—' }}</td>
              </tr>
              <tr v-if="filteredToolTransactions.length === 0">
                <td colspan="8" class="empty-cell">没有找到匹配的农具记录。</td>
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
