<script setup>
import { onMounted, reactive, ref } from 'vue'
import axios from 'axios'
import { safeResourceUrl } from '../utils/richContent'

const categories = ref([])
const loading = ref(true)
const loadError = ref('')
const editingId = ref(null)
const saving = ref(false)
const isUploadingImage = ref(false)
const imageFileInput = ref(null)
const form = reactive({ slug: '', name: '', description: '', image: '' })

async function loadCategories() {
  loading.value = true
  loadError.value = ''
  try {
    const response = await axios.get('/api/produce-categories')
    if (!Array.isArray(response.data?.data)) {
      throw new Error('产品中心返回数据格式异常')
    }
    categories.value = response.data.data
  } catch (error) {
    loadError.value = error.response?.data?.message || error.message || '产品品类加载失败'
  } finally {
    loading.value = false
  }
}

function editCategory(category) {
  editingId.value = category.id
  Object.assign(form, {
    slug: category.slug,
    name: category.name,
    description: category.description || '',
    image: category.image || ''
  })
}

function cancelEdit() {
  editingId.value = null
  Object.assign(form, { slug: '', name: '', description: '', image: '' })
}

async function uploadImage(event) {
  const file = event.target.files?.[0]
  if (!file) return
  if (file.size > 5 * 1024 * 1024) {
    alert('图片不能超过 5 MB')
    event.target.value = ''
    return
  }

  isUploadingImage.value = true
  try {
    const formData = new FormData()
    formData.append('file', file)
    const response = await axios.post('/api/products/images', formData, {
      headers: { Authorization: `Bearer ${localStorage.getItem('token')}` }
    })
    const imageUrl = safeResourceUrl(response.data.data)
    if (!imageUrl) throw new Error('图片上传接口返回了无效地址')
    form.image = imageUrl
  } catch (error) {
    alert(error.response?.data?.message || error.message || '图片上传失败')
  } finally {
    isUploadingImage.value = false
    event.target.value = ''
  }
}

async function saveCategory(id) {
  const imageUrl = form.image.trim()
  if (imageUrl && !safeResourceUrl(imageUrl)) {
    alert('图片链接无效，请使用 http(s) 地址或站内路径')
    return
  }

  saving.value = true
  try {
    const response = await axios.put(`/api/produce-categories/${id}`, {
      ...form,
      slug: form.slug.trim(),
      name: form.name.trim(),
      description: form.description.trim(),
      image: imageUrl || null
    }, {
      headers: { Authorization: `Bearer ${localStorage.getItem('token')}` }
    })
    categories.value = categories.value.map(category =>
      category.id === id ? response.data.data : category
    )
    window.dispatchEvent(new Event('produce-categories-updated'))
    cancelEdit()
    alert('产品品类已更新')
  } catch (error) {
    alert(error.response?.data?.message || '更新产品品类失败')
  } finally {
    saving.value = false
  }
}

async function deleteCategory(category) {
  if (!window.confirm(`确定删除产品品类“${category.name}”？`)) return
  try {
    await axios.delete(`/api/produce-categories/${category.id}`, {
      headers: { Authorization: `Bearer ${localStorage.getItem('token')}` }
    })
    categories.value = categories.value.filter(item => item.id !== category.id)
    window.dispatchEvent(new Event('produce-categories-updated'))
    if (editingId.value === category.id) cancelEdit()
    alert('产品品类已删除')
  } catch (error) {
    alert(error.response?.data?.message || '删除产品品类失败')
  }
}

onMounted(loadCategories)
</script>

<template>
  <section class="produce-management-page">
    <header class="produce-management-heading">
      <p>管理员功能 · 产品中心管理</p>
      <h1>管理农产品分类</h1>
      <span>产品中心导航根据这里的分类自动生成，可自由设置分类名称、介绍和图片。</span>
    </header>
    <nav class="produce-management-menu" aria-label="产品中心管理菜单">
      <router-link to="/produce-category-create">添加新分类</router-link>
      <router-link to="/produce-category-management">管理现有分类</router-link>
    </nav>

    <p v-if="loading" class="produce-state">正在加载产品品类…</p>
    <p v-else-if="loadError" class="produce-state produce-error" role="alert">{{ loadError }}</p>
    <p v-else-if="categories.length === 0" class="produce-state">尚未添加农产品分类，请先添加新分类。</p>
    <ul v-else class="produce-manage-list">
      <li v-for="category in categories" :key="category.id" class="produce-manage-card">
        <form
          v-if="editingId === category.id"
          class="produce-manage-edit-form"
          @submit.prevent="saveCategory(category.id)"
        >
          <h2>编辑农产品分类</h2>
          <label>
            分类页面标识
            <input
              v-model="form.slug"
              maxlength="60"
              pattern="[a-z0-9]+(-[a-z0-9]+)*"
              placeholder="例如：san-jing-tiao"
              required
            />
          </label>
          <label>
            分类名称
            <input v-model="form.name" maxlength="50" placeholder="例如：辣椒类、水果类、蔬菜类" required />
          </label>
          <label>
            分类介绍
            <textarea v-model="form.description" maxlength="2000" rows="4" placeholder="请输入分类介绍"></textarea>
          </label>
          <label>
            分类图片
            <span class="produce-image-hint">可粘贴图片链接，也可上传本地图片（PNG/JPG/GIF/WebP，最大 5 MB）。</span>
            <div class="produce-image-actions">
              <input
                v-model="form.image"
                type="text"
                maxlength="255"
                placeholder="图片链接（http(s) 或站内路径）"
              />
              <button
                type="button"
                class="produce-secondary-button"
                :disabled="isUploadingImage || saving"
                @click="imageFileInput?.click()"
              >{{ isUploadingImage ? '上传中…' : '本地上传' }}</button>
              <input
                ref="imageFileInput"
                class="produce-file-input"
                type="file"
                accept="image/png,image/jpeg,image/gif,image/webp"
                aria-label="选择要上传的分类图片"
                @change="uploadImage"
              />
            </div>
            <img
              v-if="safeResourceUrl(form.image)"
              :src="safeResourceUrl(form.image)"
              alt="分类图片预览"
              class="produce-image-preview"
            />
          </label>
          <div class="produce-card-actions">
            <button type="submit" :disabled="saving || isUploadingImage">
              {{ saving ? '保存中…' : '保存分类' }}
            </button>
            <button type="button" class="produce-secondary-button" :disabled="saving || isUploadingImage" @click="cancelEdit">
              取消
            </button>
          </div>
        </form>
        <template v-else>
          <img
            :src="safeResourceUrl(category.image) || '/images/home-banner-1.png'"
            :alt="`${category.name}分类展示`"
            class="produce-manage-image"
          />
          <div class="produce-manage-copy">
            <h2>{{ category.name }}</h2>
            <p class="produce-manage-slug">分类页面标识：{{ category.slug }}</p>
            <p>{{ category.description || '暂无分类介绍' }}</p>
            <div class="produce-card-actions">
              <button :disabled="isUploadingImage" @click="editCategory(category)">编辑</button>
              <button class="produce-delete-button" :disabled="isUploadingImage" @click="deleteCategory(category)">删除</button>
            </div>
          </div>
        </template>
      </li>
    </ul>
  </section>
</template>

<style scoped>
.produce-management-page {
  width: min(100%, 900px);
  margin: 0 auto;
}

.produce-management-heading {
  display: grid;
  gap: 5px;
  margin-bottom: 20px;
}

.produce-management-heading p {
  margin: 0;
  color: #47815a;
  font-size: 12px;
  font-weight: 700;
}

.produce-management-heading h1 {
  margin: 0;
  color: #203b2b;
  font-size: clamp(26px, 4vw, 34px);
}

.produce-management-heading span,
.produce-manage-slug,
.produce-image-hint {
  color: #738276;
}

.produce-management-menu {
  display: flex;
  flex-wrap: wrap;
  gap: 10px;
  margin-bottom: 18px;
}

.produce-management-menu a {
  padding: 9px 14px;
  border: 1px solid #dbe4d8;
  border-radius: 999px;
  color: #52675a;
  text-decoration: none;
}

.produce-management-menu a.router-link-active {
  border-color: #34784c;
  color: #fff;
  background: #34784c;
}

.produce-state {
  padding: 22px;
  color: #738276;
  text-align: center;
}

.produce-error {
  color: #a94037;
}

.produce-manage-list {
  display: grid;
  grid-template-columns: repeat(auto-fit, minmax(min(100%, 340px), 1fr));
  gap: 16px;
  margin: 0;
  padding: 0;
  list-style: none;
}

.produce-manage-card {
  min-width: 0;
  display: grid;
  grid-template-columns: minmax(0, 1fr);
  align-content: start;
  overflow: hidden;
  border: 1px solid #e3e9dd;
  border-radius: 15px;
  background: #fff;
}

.produce-manage-edit-form {
  display: grid;
  gap: 2px;
  padding: 20px;
  min-width: 0;
}

.produce-manage-image {
  width: 100%;
  height: 220px;
  object-fit: cover;
}

.produce-manage-copy {
  min-width: 0;
  padding: 18px 20px 20px;
}

.produce-manage-copy h2,
.produce-manage-edit-form > h2 {
  margin: 0 0 8px;
  color: #203b2b;
  font-size: 20px;
}

.produce-manage-copy > p {
  color: #66776c;
  line-height: 1.7;
  white-space: pre-wrap;
}

.produce-manage-slug {
  font-size: 13px;
}

.produce-manage-card label {
  display: grid;
  gap: 6px;
  margin-bottom: 12px;
  color: #46584b;
  font-size: 14px;
  font-weight: 650;
}

.produce-manage-card input,
.produce-manage-card textarea {
  width: 100%;
  padding: 10px 12px;
  border: 1px solid #dbe4d8;
  border-radius: 9px;
  color: #46584b;
  font: inherit;
}

.produce-image-hint {
  font-size: 12px;
  font-weight: 400;
}

.produce-image-actions {
  display: flex;
  gap: 8px;
}

.produce-secondary-button,
.produce-card-actions button {
  min-height: 38px;
  padding: 8px 14px;
  border: 1px solid #dbe4d8;
  border-radius: 9px;
  color: #52675a;
  background: #fff;
  cursor: pointer;
  font: inherit;
}

.produce-card-actions {
  display: flex;
  flex-wrap: wrap;
  gap: 9px;
  margin-top: 14px;
}

.produce-card-actions button:first-child {
  border-color: #34784c;
  color: #fff;
  background: #34784c;
}

.produce-card-actions .produce-delete-button {
  border-color: #ecd7d4;
  color: #a94037;
  background: #fff;
}

.produce-secondary-button:disabled,
.produce-card-actions button:disabled {
  cursor: not-allowed;
  opacity: 0.6;
}

.produce-file-input {
  display: none;
}

.produce-image-preview {
  width: min(100%, 280px);
  max-height: 180px;
  border-radius: 10px;
  object-fit: cover;
}

@media (max-width: 620px) {
  .produce-manage-list {
    grid-template-columns: 1fr;
  }

  .produce-manage-image {
    height: 210px;
  }

  .produce-image-actions {
    flex-direction: column;
  }
}
</style>
