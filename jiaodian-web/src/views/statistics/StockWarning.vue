<script setup>
import { computed, onMounted, ref } from 'vue'
import axios from 'axios'

const activeType = ref('all')
const page = ref(1)
const size = 20
const warnings = ref([])
const total = ref(0)
const loading = ref(true)
const error = ref('')

const typeOptions = [
  { key: 'all', label: '全部' },
  { key: 'product', label: '农资' },
  { key: 'tool', label: '农具' }
]
const pageCount = computed(() => Math.max(Math.ceil(total.value / size), 1))

/**
 * 按当前分类加载库存预警分页列表。
 */
async function loadWarnings() {
  loading.value = true
  error.value = ''
  try {
    const response = await axios.get('/api/admin/statistics/stock-warning', {
      params: { type: activeType.value, page: page.value, size }
    })
    warnings.value = response.data.data.list
    total.value = response.data.data.total
  } catch (err) {
    error.value = err.response?.data?.message || '库存预警加载失败'
  } finally {
    loading.value = false
  }
}

function switchType(key) {
  activeType.value = key
  page.value = 1
  loadWarnings()
}

function changePage(nextPage) {
  if (nextPage < 1 || nextPage > pageCount.value) return
  page.value = nextPage
  loadWarnings()
}

function typeLabel(itemType) {
  return itemType === 'tool' ? '农具' : '农资'
}

function rowClass(item) {
  if (Number(item.stock) <= 0) return 'out-of-stock'
  return Number(item.gap) >= Number(item.threshold) / 2 ? 'critical' : 'warning'
}

onMounted(loadWarnings)
</script>

<template>
  <section class="stats-page">
    <header class="page-heading">
      <div>
        <p class="eyebrow">数据统计</p>
        <h1>库存预警</h1>
        <p class="page-description">
          库存低于预警阈值的农资与农具会出现在这里，缺口越大越靠前，请及时补货。
        </p>
      </div>
      <router-link to="/profile" class="back-link">返回个人中心</router-link>
    </header>

    <div class="management-tabs" role="tablist" aria-label="库存分类">
      <button
        v-for="item in typeOptions"
        :key="item.key"
        type="button"
        role="tab"
        :aria-selected="activeType === item.key"
        :class="{ active: activeType === item.key }"
        @click="switchType(item.key)"
      >{{ item.label }}</button>
    </div>

    <section class="content-panel">
      <div class="panel-heading">
        <h2>预警清单</h2>
        <p>共 {{ total }} 项库存低于阈值</p>
      </div>

      <p v-if="loading" class="state-message">正在加载库存预警…</p>
      <p v-else-if="error" class="state-message error" role="alert">{{ error }}</p>

      <template v-else>
        <div class="table-scroll">
          <table>
            <thead>
              <tr><th>类型</th><th>名称</th><th>当前库存</th><th>预警阈值</th><th>缺口数量</th></tr>
            </thead>
            <tbody>
              <tr v-for="item in warnings" :key="`${item.itemType}-${item.itemId}`" :class="rowClass(item)">
                <td>
                  <span class="type-pill" :class="item.itemType === 'tool' ? 'tool' : 'product'">
                    {{ typeLabel(item.itemType) }}
                  </span>
                </td>
                <td>{{ item.name }}</td>
                <td class="stock-cell">{{ item.stock }} {{ item.unit || '' }}</td>
                <td>{{ item.threshold }} {{ item.unit || '' }}</td>
                <td class="gap-cell">{{ item.gap }} {{ item.unit || '' }}</td>
              </tr>
              <tr v-if="warnings.length === 0">
                <td colspan="5" class="empty-cell">当前没有库存预警，库存状态良好。</td>
              </tr>
            </tbody>
          </table>
        </div>
        <div class="pagination">
          <button type="button" :disabled="page <= 1" @click="changePage(page - 1)">上一页</button>
          <span>第 {{ page }} / {{ pageCount }} 页</span>
          <button type="button" :disabled="page >= pageCount" @click="changePage(page + 1)">下一页</button>
        </div>
      </template>
    </section>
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
  gap: 10px;
  margin-bottom: 16px;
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

.type-pill {
  display: inline-flex;
  padding: 3px 10px;
  border-radius: 999px;
  font-size: 12px;
  font-weight: 650;
}

.type-pill.product {
  color: #2c7042;
  background: #e8f4e9;
}

.type-pill.tool {
  color: #3f6a8a;
  background: #e9f1f7;
}

tr.warning .stock-cell {
  color: #8a5a00;
  font-weight: 650;
}

tr.critical .stock-cell,
tr.critical .gap-cell {
  color: #a94037;
  font-weight: 700;
}

tr.out-of-stock {
  background: #fdf1ef;
}

tr.out-of-stock .stock-cell,
tr.out-of-stock .gap-cell {
  color: #a94037;
  font-weight: 750;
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

@media (max-width: 640px) {
  .page-heading {
    flex-direction: column;
  }
}
</style>
