<script setup>
import { onMounted, reactive, ref } from 'vue'
import axios from 'axios'
import { safeResourceUrl } from '../utils/richContent'

const products = ref([])
const tools = ref([])
const loading = ref(true)
const loadError = ref('')
const editingProductId = ref(null)
const editingToolId = ref(null)
const isUploadingImage = ref(false)
const productImageFileInput = ref(null)
const toolImageFileInput = ref(null)

const productForm = reactive({
  name: '',
  category: '',
  unit: '',
  price: '',
  stock: '',
  description: '',
  image: null
})

const toolForm = reactive({
  name: '',
  unit: '',
  price: '',
  stock: '',
  description: '',
  image: null
})

async function loadInventory() {
  loading.value = true
  loadError.value = ''
  const token = localStorage.getItem('token')
  const config = { headers: { Authorization: 'Bearer ' + token } }

  try {
    const [productResponse, toolResponse] = await Promise.all([
      axios.get('/api/products', config),
      axios.get('/api/tools', config)
    ])
    products.value = productResponse.data.data
    tools.value = toolResponse.data.data
  } catch (err) {
    loadError.value = err.response?.data?.message || '加载商品失败，请稍后重试'
  } finally {
    loading.value = false
  }
}

function editProduct(product) {
  editingProductId.value = product.id
  Object.assign(productForm, {
    name: product.name,
    category: product.category,
    unit: product.unit,
    price: product.price,
    stock: product.stock,
    description: product.description,
    image: product.image
  })
}

function editTool(tool) {
  editingToolId.value = tool.id
  Object.assign(toolForm, {
    name: tool.name,
    unit: tool.unit,
    price: tool.price,
    stock: tool.stock,
    description: tool.description,
    image: tool.image
  })
}

function openImagePicker(type) {
  const input = type === 'product' ? productImageFileInput.value : toolImageFileInput.value
  input?.click()
}

function setProductImageInput(element) {
  productImageFileInput.value = element
}

function setToolImageInput(element) {
  toolImageFileInput.value = element
}

async function uploadImage(event, type) {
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
    const imageUrl = safeResourceUrl(response.data.data)
    if (!imageUrl) throw new Error('图片上传接口返回了无效地址')
    if (type === 'product') {
      productForm.image = imageUrl
    } else {
      toolForm.image = imageUrl
    }
  } catch (err) {
    alert(err.response?.data?.message || err.message || '图片上传失败')
  } finally {
    isUploadingImage.value = false
    event.target.value = ''
  }
}

async function saveProduct(id) {
  const token = localStorage.getItem('token')
  const imageUrl = productForm.image?.trim() || ''
  if (imageUrl && !safeResourceUrl(imageUrl)) {
    alert('图片链接无效，请使用 http(s) 地址或站内路径')
    return
  }
  const request = {
    name: productForm.name,
    category: productForm.category,
    unit: productForm.unit,
    price: productForm.price,
    stock: productForm.stock,
    description: productForm.description,
    image: imageUrl || null
  }
  try {
    const response = await axios.put('/api/products/' + id, request, {
      headers: { Authorization: 'Bearer ' + token }
    })
    products.value = products.value.map(product =>
      product.id === id ? response.data.data : product
    )
    editingProductId.value = null
    alert('农资信息已更新')
  } catch (err) {
    alert(err.response?.data?.message || '更新农资失败')
  }
}

async function saveTool(id) {
  const token = localStorage.getItem('token')
  const imageUrl = toolForm.image?.trim() || ''
  if (imageUrl && !safeResourceUrl(imageUrl)) {
    alert('图片链接无效，请使用 http(s) 地址或站内路径')
    return
  }
  const request = {
    name: toolForm.name,
    unit: toolForm.unit,
    price: toolForm.price,
    stock: toolForm.stock,
    description: toolForm.description,
    image: imageUrl || null
  }
  try {
    const response = await axios.put('/api/tools/' + id, request, {
      headers: { Authorization: 'Bearer ' + token }
    })
    tools.value = tools.value.map(tool =>
      tool.id === id ? response.data.data : tool
    )
    editingToolId.value = null
    alert('农具信息已更新')
  } catch (err) {
    alert(err.response?.data?.message || '更新农具失败')
  }
}

async function deleteProduct(product) {
  if (!window.confirm('确定删除农资“' + product.name + '”？有关联预定或价格记录时无法删除。')) {
    return
  }

  const token = localStorage.getItem('token')
  try {
    await axios.delete('/api/products/' + product.id, {
      headers: { Authorization: 'Bearer ' + token }
    })
    products.value = products.value.filter(item => item.id !== product.id)
    alert('农资已删除')
  } catch (err) {
    alert(err.response?.data?.message || '删除农资失败')
  }
}

async function deleteTool(tool) {
  if (!window.confirm('确定删除农具“' + tool.name + '”？有关联租借记录时无法删除。')) {
    return
  }

  const token = localStorage.getItem('token')
  try {
    await axios.delete('/api/tools/' + tool.id, {
      headers: { Authorization: 'Bearer ' + token }
    })
    tools.value = tools.value.filter(item => item.id !== tool.id)
    alert('农具已删除')
  } catch (err) {
    alert(err.response?.data?.message || '删除农具失败')
  }
}

onMounted(loadInventory)
</script>

<template>
  <div>
    <h2>管理已有产品</h2>
    <p>管理已上架的农资与农具。有关联预定、租借或价格记录的商品不能删除。</p>
    <nav class="product-management-menu" aria-label="产品管理菜单">
      <router-link to="/product-create">发布新产品</router-link>
      <router-link to="/product-management">管理已有产品</router-link>
    </nav>

    <p v-if="loading">正在加载商品…</p>
    <p v-else-if="loadError" class="management-error" role="alert">{{ loadError }}</p>
    <div v-else class="inventory-sections">
      <section class="inventory-section">
        <div class="inventory-heading">
          <h3>农资</h3>
          <span>{{ products.length }} 项</span>
        </div>
        <p v-if="products.length === 0" class="inventory-empty">暂无已上架农资</p>
        <ul v-else class="inventory-grid">
          <li v-for="product in products" :key="product.id" class="inventory-card">
            <template v-if="editingProductId === product.id">
              <h4>编辑农资</h4>
              <input v-model="productForm.name" placeholder="名称" />
              <input v-model="productForm.category" placeholder="类别" />
              <input v-model="productForm.unit" placeholder="单位" />
              <input v-model="productForm.price" type="number" min="0" max="99999999.99" step="0.01" placeholder="价格" />
              <label>
                库存（由预定与审核自动调整）
                <input :value="productForm.stock" type="number" readonly />
              </label>
              <textarea v-model="productForm.description" placeholder="描述"></textarea>
              <label class="inventory-image-field">
                图片链接
                <div class="inventory-image-actions">
                  <input v-model="productForm.image" type="text" maxlength="255" placeholder="粘贴图片链接或站内路径" />
                  <button
                    type="button"
                    class="button-secondary"
                    :disabled="isUploadingImage"
                    @click="openImagePicker('product')"
                  >本地上传</button>
                  <input
                    :ref="setProductImageInput"
                    class="inventory-image-file-input"
                    type="file"
                    accept="image/png,image/jpeg,image/gif,image/webp"
                    aria-label="选择农资图片"
                    @change="uploadImage($event, 'product')"
                  />
                </div>
              </label>
              <img
                v-if="safeResourceUrl(productForm.image)"
                :src="safeResourceUrl(productForm.image)"
                alt="农资图片预览"
                class="management-image-preview"
              />
              <div class="inventory-actions">
                <button :disabled="isUploadingImage" @click="saveProduct(product.id)">保存修改</button>
                <button class="button-secondary" @click="editingProductId = null">取消</button>
              </div>
            </template>
            <template v-else>
              <img
                v-if="safeResourceUrl(product.image)"
                :src="safeResourceUrl(product.image)"
                :alt="product.name"
                class="management-image-preview"
              />
              <h4>{{ product.name }}</h4>
              <p>{{ product.category }} · {{ product.price }} 元/{{ product.unit }}</p>
              <p>库存：{{ product.stock }}</p>
              <p>{{ product.description || '暂无描述' }}</p>
              <div class="inventory-actions">
                <button @click="editProduct(product)">编辑</button>
                <button class="button-danger" @click="deleteProduct(product)">删除</button>
              </div>
            </template>
          </li>
        </ul>
      </section>

      <section class="inventory-section">
        <div class="inventory-heading">
          <h3>农具</h3>
          <span>{{ tools.length }} 项</span>
        </div>
        <p v-if="tools.length === 0" class="inventory-empty">暂无已上架农具</p>
        <ul v-else class="inventory-grid">
          <li v-for="tool in tools" :key="tool.id" class="inventory-card">
            <template v-if="editingToolId === tool.id">
              <h4>编辑农具</h4>
              <input v-model="toolForm.name" placeholder="工具名" />
              <input v-model="toolForm.unit" placeholder="单位" />
              <input v-model="toolForm.price" type="number" min="0" max="99999999.99" step="0.01" placeholder="租金" />
              <input v-model="toolForm.stock" type="number" placeholder="库存" />
              <textarea v-model="toolForm.description" placeholder="描述"></textarea>
              <label class="inventory-image-field">
                图片链接
                <div class="inventory-image-actions">
                  <input v-model="toolForm.image" type="text" maxlength="255" placeholder="粘贴图片链接或站内路径" />
                  <button
                    type="button"
                    class="button-secondary"
                    :disabled="isUploadingImage"
                    @click="openImagePicker('tool')"
                  >本地上传</button>
                  <input
                    :ref="setToolImageInput"
                    class="inventory-image-file-input"
                    type="file"
                    accept="image/png,image/jpeg,image/gif,image/webp"
                    aria-label="选择农具图片"
                    @change="uploadImage($event, 'tool')"
                  />
                </div>
              </label>
              <img
                v-if="safeResourceUrl(toolForm.image)"
                :src="safeResourceUrl(toolForm.image)"
                alt="农具图片预览"
                class="management-image-preview"
              />
              <div class="inventory-actions">
                <button :disabled="isUploadingImage" @click="saveTool(tool.id)">保存修改</button>
                <button class="button-secondary" @click="editingToolId = null">取消</button>
              </div>
            </template>
            <template v-else>
              <img
                v-if="safeResourceUrl(tool.image)"
                :src="safeResourceUrl(tool.image)"
                :alt="tool.name"
                class="management-image-preview"
              />
              <h4>{{ tool.name }}</h4>
              <p>{{ tool.price }} 元/{{ tool.unit }}</p>
              <p>库存：{{ tool.stock }}</p>
              <p>{{ tool.description || '暂无描述' }}</p>
              <div class="inventory-actions">
                <button @click="editTool(tool)">编辑</button>
                <button class="button-danger" @click="deleteTool(tool)">删除</button>
              </div>
            </template>
          </li>
        </ul>
      </section>
    </div>
  </div>
</template>
