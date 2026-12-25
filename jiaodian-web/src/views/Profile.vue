<script setup>
import { onMounted, ref } from 'vue'
import axios from 'axios'

const name = ref('')
const phone = ref('')
const address = ref('')

onMounted(() => {
  const user = JSON.parse(localStorage.getItem('user') || '{}')
  name.value = user.name || ''
  phone.value = user.phone || ''
  address.value = user.address || ''
})

async function saveProfile() {
  const token = localStorage.getItem('token')
  try {
    const res = await axios.put('/api/users/me', {
      name: name.value,
      phone: phone.value,
      address: address.value
    }, {
      headers: { Authorization: 'Bearer ' + token }
    })
    localStorage.setItem('user', JSON.stringify(res.data.data))
    alert('保存成功')
  } catch (err) {
    const message = err.response?.data?.message || err.message || '保存失败'
    alert('保存失败：' + message)
  }
}

function logout() {
  localStorage.removeItem('token')
  localStorage.removeItem('user')
  location.href = '/login'
}
</script>

<template>
  <div>
    <h2>个人中心</h2>
    <h3>个人资料</h3>
    <input v-model="name" placeholder="姓名" />
    <input v-model="phone" type="tel" placeholder="电话" />
    <input v-model="address" placeholder="地址" />
    <button @click="saveProfile">保存</button>

    <h3>个人功能</h3>
    <router-link to="/mine">我的预定</router-link>
    <router-link to="/my-rentals">我的租借</router-link>
    <button @click="logout">退出登录</button>
  </div>
</template>
