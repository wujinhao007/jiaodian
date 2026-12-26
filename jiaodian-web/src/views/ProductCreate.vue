<script setup>
import { ref } from 'vue'
import axios from 'axios'
import { useRoute } from 'vue-router'
import { safeResourceUrl } from '../utils/richContent'

const route = useRoute()
const productType = ref(route.query.type === 'tool' ? 'TOOL' : 'PRODUCT')
const name = ref('')
const category = ref('')
const unit = ref('')
const price = ref('')
const stock = ref('')
const description = ref('')
const image = ref('')
const imageFileInput = ref(null)
const isPublishing = ref(false)
const isUploadingImage = ref(false)

async function publishProduct() {
  const imageUrl = image.value.trim()
  if (imageUrl && !safeResourceUrl(imageUrl)) {
    alert('图片链接无效，请使用 http(s) 地址或站内路径')
    return
  }

  const token = localStorage.getItem('token')
  isPublishing.value = true
  try {
    const request = {
      name: name.value,
      unit: unit.value,
      price: Number(price.value),
      stock: Number(stock.value),
      description: description.value,
      image: imageUrl || null
    }
    if (productType.value === 'PRODUCT') {
      request.category = category.value
    }
    await axios.post(productType.value === 'PRODUCT' ? '/api/products' : '/api/tools', request, {
      headers: { Authorization: 'Bearer ' + token }
    })
    alert(productType.value === 'PRODUCT' ? '农资上架成功' : '农具上架成功')
    name.value = ''
    category.value = ''
    unit.value = ''
    price.value = ''
    stock.value = ''
    description.value = ''
    image.value = ''
  } catch (err) {
    alert(err.response?.data?.message || '上架失败，请稍后重试')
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
      headers: { Authorization: 'Bearer ' + localStorage.getItem('token') }
    })
    const uploadedUrl = safeResourceUrl(response.data.data)
    if (!uploadedUrl) throw new Error('图片上传接口返回了无效地址')
    image.value = uploadedUrl
  } catch (err) {
    alert(err.response?.data?.message || err.message || '图片上传失败')
  } finally {
    isUploadingImage.value = false
    event.target.value = ''
  }
}
</script>

<template>
  <section class="product-create-page">
    <header class="product-create-heading">
      <p>管理员功能</p>
      <h1>发布新产品</h1>
      <span>选择产品类型并填写信息，发布农资或农具。</span>
    </header>
    <nav class="product-management-menu" aria-label="产品管理菜单">
      <router-link to="/product-create">发布新产品</router-link>
      <router-link to="/product-management">管理已有产品</router-link>
    </nav>
    <form class="product-create-form" @submit.prevent="publishProduct">
      <label>
        产品类型
        <select v-model="productType">
          <option value="PRODUCT">农资</option>
          <option value="TOOL">农具</option>
        </select>
      </label>
      <label>
        {{ productType === 'PRODUCT' ? '农资名称' : '农具名称' }}
        <input v-model="name" maxlength="50" placeholder="请输入名称" required />
      </label>
      <label v-if="productType === 'PRODUCT'">
        农资类别
        <input v-model="category" maxlength="10" placeholder="请输入类别" required />
      </label>
      <label>
        {{ productType === 'PRODUCT' ? '计量单位' : '租借单位' }}
        <input v-model="unit" maxlength="10" placeholder="例如：袋、件、天" required />
      </label>
      <label>
        {{ productType === 'PRODUCT' ? '单价（元）' : '租金（元）' }}
        <input v-model="price" type="number" min="0" max="99999999.99" step="0.01" placeholder="请输入价格" required />
      </label>
      <label>
        库存
        <input v-model="stock" type="number" min="0" step="1" placeholder="请输入库存" required />
      </label>
      <label>
        产品描述
        <textarea v-model="description" maxlength="2000" rows="5" placeholder="请输入产品描述"></textarea>
      </label>
      <label>
        产品图片
        <span class="product-image-hint">可粘贴图片链接，也可从本地上传（PNG/JPG/GIF/WebP，最大 5 MB）。</span>
        <div class="product-image-actions">
          <input
            v-model="image"
            type="text"
            maxlength="255"
            placeholder="图片链接（http(s) 或站内路径）"
          />
          <button
            type="button"
            class="image-upload-button"
            :disabled="isUploadingImage || isPublishing"
            @click="imageFileInput?.click()"
          >{{ isUploadingImage ? '上传中…' : '本地上传' }}</button>
          <input
            ref="imageFileInput"
            class="product-image-file-input"
            type="file"
            accept="image/png,image/jpeg,image/gif,image/webp"
            aria-label="选择要上传的产品图片"
            @change="uploadImage"
          />
        </div>
        <img v-if="safeResourceUrl(image)" :src="safeResourceUrl(image)" alt="产品图片预览" class="product-image-preview" />
      </label>
      <div class="product-create-actions">
        <router-link to="/profile">返回个人中心</router-link>
        <button type="submit" :disabled="isPublishing || isUploadingImage">
          {{ isPublishing ? '发布中…' : isUploadingImage ? '图片上传中…' : '发布产品' }}
        </button>
      </div>
    </form>
  </section>
</template>

<style scoped>
.product-create-page {
  width: min(100%, 760px);
  margin: 0 auto;
}

.product-create-heading {
  display: grid;
  gap: 5px;
  margin-bottom: 22px;
}

.product-create-heading p {
  margin: 0;
  color: #47815a;
  font-size: 12px;
  font-weight: 700;
}

.product-create-heading h1 {
  margin: 0;
  color: #203b2b;
  font-size: clamp(26px, 4vw, 34px);
}

.product-create-heading span {
  color: #738276;
}

.product-create-form {
  display: grid;
  gap: 16px;
  padding: clamp(18px, 3vw, 28px);
  border: 1px solid #e3e9dd;
  border-radius: 16px;
  background: #fff;
}

.product-create-form label {
  display: grid;
  gap: 7px;
  color: #46584b;
  font-size: 14px;
  font-weight: 650;
}

.product-create-form input,
.product-create-form select,
.product-create-form textarea {
  width: 100%;
  padding: 11px 12px;
  border: 1px solid #dbe4d8;
  border-radius: 9px;
  color: #46584b;
  background: #fff;
  font: inherit;
}

.product-image-hint {
  color: #738276;
  font-size: 12px;
  font-weight: 400;
}

.product-image-actions {
  display: flex;
  align-items: center;
  gap: 9px;
}

.product-image-actions input[type='text'] {
  min-width: 0;
  flex: 1;
}

.product-create-form .product-image-file-input {
  display: none;
}

.product-image-actions .image-upload-button {
  flex: 0 0 auto;
  min-height: 42px;
  padding: 8px 14px;
  border: 1px solid #dbe4d8;
  color: #34784c;
  background: #f7f9f5;
  font-size: 13px;
}

.product-image-actions .image-upload-button:disabled {
  cursor: wait;
  opacity: 0.65;
}

.product-image-preview {
  display: block;
  width: min(100%, 360px);
  max-height: 240px;
  margin-top: 8px;
  border-radius: 10px;
  object-fit: contain;
}

.product-create-form textarea {
  resize: vertical;
}

.product-create-form input:focus,
.product-create-form select:focus,
.product-create-form textarea:focus {
  border-color: #6f9d79;
  outline: 3px solid rgba(52, 120, 76, 0.12);
}

.product-create-actions {
  display: flex;
  flex-wrap: wrap;
  align-items: center;
  justify-content: space-between;
  gap: 12px;
}

.product-create-actions button {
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

.product-create-actions button:disabled {
  cursor: wait;
  opacity: 0.65;
}
</style>
