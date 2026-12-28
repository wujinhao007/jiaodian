<script setup>
import { onMounted, ref } from 'vue'
import axios from 'axios'
import { formatDateTime } from '../utils/datetime'

const memos = ref([])
const loading = ref(true)
const error = ref('')
const newContent = ref('')
const saving = ref(false)
const editingId = ref(null)
const editingContent = ref('')
const savingEdit = ref(false)

function authConfig() {
  return { headers: { Authorization: 'Bearer ' + localStorage.getItem('token') } }
}

async function loadMemos() {
  loading.value = true
  error.value = ''
  try {
    const res = await axios.get('/api/memos', authConfig())
    memos.value = res.data.data || []
  } catch (err) {
    error.value = err.response?.data?.message || '备忘记录暂时无法加载'
  } finally {
    loading.value = false
  }
}

async function addMemo() {
  const content = newContent.value.trim()
  if (!content) {
    alert('请先填写备忘内容')
    return
  }
  saving.value = true
  try {
    await axios.post('/api/memos', { content }, authConfig())
    newContent.value = ''
    await loadMemos()
  } catch (err) {
    alert(err.response?.data?.message || '保存失败，请稍后重试')
  } finally {
    saving.value = false
  }
}

function startEdit(memo) {
  editingId.value = memo.id
  editingContent.value = memo.content
}

function cancelEdit() {
  editingId.value = null
  editingContent.value = ''
}

async function saveEdit(id) {
  const content = editingContent.value.trim()
  if (!content) {
    alert('备忘内容不能为空')
    return
  }
  savingEdit.value = true
  try {
    await axios.put('/api/memos/' + id, { content }, authConfig())
    cancelEdit()
    await loadMemos()
  } catch (err) {
    alert(err.response?.data?.message || '保存失败，请稍后重试')
  } finally {
    savingEdit.value = false
  }
}

async function removeMemo(memo) {
  if (!window.confirm('确定删除这条备忘吗？')) {
    return
  }
  try {
    await axios.delete('/api/memos/' + memo.id, authConfig())
    if (editingId.value === memo.id) {
      cancelEdit()
    }
    await loadMemos()
  } catch (err) {
    alert(err.response?.data?.message || '删除失败，请稍后重试')
  }
}

// 页面挂载后加载当前用户的备忘记录。
onMounted(loadMemos)
</script>

<template>
  <section class="memo-page">
    <header class="memo-heading">
      <p class="memo-eyebrow">常用工具</p>
      <h1>备忘录</h1>
      <p>随手记录农事安排、收购提醒或待办事项，保存后随时回来查看。</p>
      <router-link to="/profile" class="memo-back">← 返回个人中心</router-link>
    </header>

    <section class="memo-panel">
      <div class="memo-panel-heading">
        <h2>新增备忘</h2>
      </div>
      <form class="memo-form" @submit.prevent="addMemo">
        <textarea
          v-model="newContent"
          maxlength="1000"
          rows="3"
          placeholder="例如：周六上午联系合作社确认小米辣收购价格"
        ></textarea>
        <div class="memo-form-actions">
          <button type="submit" :disabled="saving">{{ saving ? '保存中…' : '保存备忘' }}</button>
        </div>
      </form>
    </section>

    <section class="memo-panel">
      <div class="memo-panel-heading">
        <h2>我的备忘</h2>
        <p>共 {{ memos.length }} 条，按最近修改时间排列。</p>
      </div>

      <p v-if="loading" class="memo-empty">正在加载备忘…</p>
      <p v-else-if="error" class="memo-empty memo-error" role="alert">{{ error }}</p>
      <p v-else-if="memos.length === 0" class="memo-empty">还没有备忘，先在上方记录一条吧。</p>
      <ul v-else class="memo-list">
        <li v-for="memo in memos" :key="memo.id" class="memo-item">
          <template v-if="editingId === memo.id">
            <textarea v-model="editingContent" maxlength="1000" rows="3"></textarea>
            <div class="memo-item-actions">
              <button type="button" :disabled="savingEdit" @click="saveEdit(memo.id)">
                {{ savingEdit ? '保存中…' : '保存' }}
              </button>
              <button type="button" class="button-secondary" :disabled="savingEdit" @click="cancelEdit">
                取消
              </button>
            </div>
          </template>
          <template v-else>
            <p class="memo-content">{{ memo.content }}</p>
            <div class="memo-item-foot">
              <small>更新于 {{ formatDateTime(memo.updateTime) }}</small>
              <div class="memo-item-actions">
                <button type="button" class="memo-edit" @click="startEdit(memo)">编辑</button>
                <button type="button" class="button-danger" @click="removeMemo(memo)">删除</button>
              </div>
            </div>
          </template>
        </li>
      </ul>
    </section>
  </section>
</template>

<style scoped>
.memo-page {
  max-width: 820px;
  margin: 0 auto;
  color: #52675a;
}

.memo-heading {
  margin-bottom: 24px;
}

.memo-eyebrow {
  margin: 0 0 5px;
  color: #47815a;
  font-size: 12px;
  font-weight: 700;
  letter-spacing: 0.08em;
}

.memo-heading h1 {
  margin: 0 0 6px;
  color: #203b2b;
  font-size: clamp(26px, 4vw, 34px);
}

.memo-heading p {
  margin: 0 0 10px;
  color: #738276;
}

.memo-back {
  font-size: 13px;
  font-weight: 650;
}

.memo-panel {
  margin-bottom: 22px;
  padding: clamp(18px, 3vw, 26px);
  border: 1px solid #e3e9dd;
  border-radius: 15px;
  background: #fff;
}

.memo-panel-heading {
  margin-bottom: 14px;
}

.memo-panel-heading h2 {
  margin: 0 0 4px;
  color: #203b2b;
  font-size: 20px;
}

.memo-panel-heading p {
  margin: 0;
  color: #738276;
  font-size: 13px;
}

.memo-form textarea {
  width: 100%;
  min-height: 96px;
  margin: 0;
  padding: 11px 14px;
  font-size: 14px;
  line-height: 1.7;
}

.memo-form-actions {
  margin-top: 12px;
}

.memo-form-actions button {
  height: 40px;
  min-height: 40px;
  margin: 0;
  padding: 0 22px;
  border-radius: 9px;
}

.memo-empty {
  margin: 0;
  padding: 18px;
  border: 1px dashed #e3e9dd;
  border-radius: 12px;
  color: #738276;
  background: #f8faf5;
  font-size: 13px;
}

.memo-error {
  color: #a94037;
}

.memo-list {
  display: grid;
  grid-template-columns: 1fr;
  gap: 12px;
  margin: 0;
}

.memo-list li.memo-item {
  display: grid;
  gap: 10px;
  padding: 16px 18px;
  border: 1px solid #edf0ea;
  border-radius: 12px;
  background: #fcfdfa;
  transition: border-color 160ms ease;
}

.memo-list li.memo-item:hover {
  border-color: #d8e4d2;
  box-shadow: none;
  transform: none;
}

.memo-content {
  margin: 0;
  color: #294333;
  font-size: 14px;
  line-height: 1.75;
  white-space: pre-wrap;
  overflow-wrap: anywhere;
}

.memo-item-foot {
  display: flex;
  flex-wrap: wrap;
  align-items: center;
  justify-content: space-between;
  gap: 10px;
}

.memo-item-foot small {
  color: #8a968b;
  font-size: 12px;
}

.memo-item-actions {
  display: flex;
  gap: 10px;
}

.memo-item-actions button {
  height: 34px;
  min-height: 34px;
  margin: 0;
  padding: 0 16px;
  border-radius: 8px;
  font-size: 13px;
}

.memo-item textarea {
  width: 100%;
  min-height: 96px;
  margin: 0;
  padding: 11px 14px;
  font-size: 14px;
  line-height: 1.7;
}

/* 手机端：压缩面板留白，操作按钮铺满一行便于点击 */
@media (max-width: 480px) {
  .memo-panel {
    padding: 16px 14px;
    border-radius: 13px;
  }

  .memo-list li.memo-item {
    padding: 14px;
  }

  .memo-form textarea,
  .memo-item textarea {
    min-height: 84px;
  }

  .memo-form-actions button {
    width: 100%;
  }

  .memo-item-actions {
    width: 100%;
  }

  .memo-item-actions button {
    flex: 1;
    padding: 0 12px;
  }
}
</style>
