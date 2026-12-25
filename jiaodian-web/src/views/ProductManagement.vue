<script setup>
import { onMounted, reactive, ref } from 'vue'
import axios from 'axios'

const products = ref([])
const tools = ref([])
const loading = ref(true)
const loadError = ref('')
const editingProductId = ref(null)
const editingToolId = ref(null)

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

async function saveProduct(id) {
  const token = localStorage.getItem('token')
  const request = {
    name: productForm.name,
    category: productForm.category,
    unit: productForm.unit,
    price: productForm.price,
    stock: productForm.stock,
    description: productForm.description,
    image: productForm.image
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
  const request = {
    name: toolForm.name,
    unit: toolForm.unit,
    price: toolForm.price,
    stock: toolForm.stock,
    description: toolForm.description,
    image: toolForm.image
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
    <h2>商品管理</h2>
    <p>管理已上架的农资与农具。有关联预定、租借或价格记录的商品不能删除。</p>
    <div class="management-actions">
      <router-link class="management-add" to="/product-create">+ 上架农资</router-link>
      <router-link class="management-add" to="/tool-create">+ 上架农具</router-link>
    </div>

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
              <input v-model="productForm.price" type="number" step="0.01" placeholder="价格" />
              <input v-model="productForm.stock" type="number" placeholder="库存" />
              <textarea v-model="productForm.description" placeholder="描述"></textarea>
              <input
                v-model="productForm.image"
                type="text"
                placeholder="图片地址（URL，可留空以移除图片）"
              />
              <img
                v-if="productForm.image"
                :src="productForm.image"
                alt="农资图片预览"
                class="management-image-preview"
              />
              <div class="inventory-actions">
                <button @click="saveProduct(product.id)">保存修改</button>
                <button class="button-secondary" @click="editingProductId = null">取消</button>
              </div>
            </template>
            <template v-else>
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
              <input v-model="toolForm.price" type="number" step="0.01" placeholder="租金" />
              <input v-model="toolForm.stock" type="number" placeholder="库存" />
              <textarea v-model="toolForm.description" placeholder="描述"></textarea>
              <div class="inventory-actions">
                <button @click="saveTool(tool.id)">保存修改</button>
                <button class="button-secondary" @click="editingToolId = null">取消</button>
              </div>
            </template>
            <template v-else>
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
