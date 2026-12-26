<script setup>
import { reactive, ref } from 'vue'
import axios from 'axios'
import { useRouter } from 'vue-router'
import { safeResourceUrl } from '../utils/richContent'

const router = useRouter()
const form = reactive({ slug: '', name: '', description: '', image: '' })
const imageFileInput = ref(null)
const isPublishing = ref(false)
const isUploadingImage = ref(false)

async function publishCategory() {
  const imageUrl = form.image.trim()
  if (imageUrl && !safeResourceUrl(imageUrl)) {
    alert('图片链接无效，请使用 http(s) 地址或站内路径')
    return
  }

  isPublishing.value = true
  try {
    await axios.post('/api/produce-categories', {
      ...form,
      slug: form.slug.trim(),
      name: form.name.trim(),
      description: form.description.trim(),
      image: imageUrl || null
    }, {
      headers: { Authorization: `Bearer ${localStorage.getItem('token')}` }
    })
    window.dispatchEvent(new Event('produce-categories-updated'))
    alert('产品品类添加成功')
    await router.push('/produce-category-management')
  } catch (error) {
    alert(error.response?.data?.message || '添加产品品类失败')
  } finally {
    isPublishing.value = false
  }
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
</script>

<template>
  <section class="produce-management-page">
    <header class="produce-management-heading">
      <p>管理员功能 · 产品中心管理</p>
      <h1>添加农产品分类</h1>
      <span>分类名称可按合作社需要设置；分类图片支持粘贴链接或本地上传。</span>
    </header>
    <nav class="produce-management-menu" aria-label="产品中心管理菜单">
      <router-link to="/produce-category-create">添加新分类</router-link>
      <router-link to="/produce-category-management">管理现有分类</router-link>
    </nav>

    <form class="produce-category-form" @submit.prevent="publishCategory">
      <label>
        分类页面标识
        <input
          v-model="form.slug"
          maxlength="60"
          pattern="[a-z0-9]+(-[a-z0-9]+)*"
          placeholder="例如：san-jing-tiao"
          required
        />
        <small>用于产品详情页地址，只能使用小写字母、数字和连字符。</small>
      </label>
      <label>
        分类名称
        <input v-model="form.name" maxlength="50" placeholder="例如：辣椒类、水果类、蔬菜类" required />
      </label>
      <label>
        分类介绍
        <textarea v-model="form.description" maxlength="2000" rows="5" placeholder="请输入分类介绍"></textarea>
      </label>
      <label>
        分类图片
        <span class="produce-image-hint">支持 PNG/JPG/GIF/WebP，最大 5 MB。</span>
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
            :disabled="isUploadingImage || isPublishing"
            @click="imageFileInput?.click()"
          >{{ isUploadingImage ? '上传中…' : '本地上传' }}</button>
          <input
            ref="imageFileInput"
            class="produce-file-input"
            type="file"
            accept="image/png,image/jpeg,image/gif,image/webp"
            aria-label="选择要上传的产品图片"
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
      <div class="produce-form-actions">
        <router-link to="/profile">返回个人中心</router-link>
        <button type="submit" :disabled="isPublishing || isUploadingImage">
          {{ isPublishing ? '保存中…' : isUploadingImage ? '图片上传中…' : '添加分类' }}
        </button>
      </div>
    </form>
  </section>
</template>

<style scoped>
.produce-management-page {
  width: min(100%, 760px);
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
.produce-category-form small,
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

.produce-category-form {
  display: grid;
  gap: 16px;
  padding: clamp(18px, 3vw, 28px);
  border: 1px solid #e3e9dd;
  border-radius: 16px;
  background: #fff;
}

.produce-category-form label {
  display: grid;
  gap: 7px;
  color: #46584b;
  font-size: 14px;
  font-weight: 650;
}

.produce-category-form input,
.produce-category-form textarea {
  width: 100%;
  padding: 11px 12px;
  border: 1px solid #dbe4d8;
  border-radius: 9px;
  color: #46584b;
  background: #fff;
  font: inherit;
}

.produce-image-hint,
.produce-category-form small {
  font-size: 12px;
  font-weight: 400;
}

.produce-image-actions {
  display: flex;
  gap: 9px;
}

.produce-secondary-button {
  flex: 0 0 auto;
  padding: 9px 14px;
  border: 1px solid #dbe4d8;
  border-radius: 9px;
  color: #52675a;
  background: #fff;
  cursor: pointer;
  font: inherit;
}

.produce-secondary-button:disabled,
.produce-form-actions button:disabled {
  cursor: not-allowed;
  opacity: 0.6;
}

.produce-file-input {
  display: none;
}

.produce-image-preview {
  width: min(100%, 320px);
  max-height: 220px;
  border-radius: 10px;
  object-fit: cover;
}

.produce-form-actions {
  display: flex;
  flex-wrap: wrap;
  align-items: center;
  justify-content: space-between;
  gap: 12px;
}

.produce-form-actions a {
  color: #34784c;
}

.produce-form-actions button {
  min-height: 42px;
  padding: 9px 18px;
  border: 0;
  border-radius: 9px;
  color: #fff;
  background: #34784c;
  cursor: pointer;
  font: inherit;
  font-weight: 700;
}

@media (max-width: 520px) {
  .produce-image-actions {
    flex-direction: column;
  }
}
</style>
