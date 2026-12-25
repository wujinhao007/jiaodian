<script setup>
import { ref } from 'vue'
import axios from 'axios'

const title = ref('')
const content = ref('')

/**
 * 将标题和正文发布到通知 API；JWT 随请求发送，管理员权限由后端确认。
 * 成功时提示并重置输入，失败时提示用户且保留已填写内容。
 */
async function publish() {
  const token = localStorage.getItem('token')
  try {
    await axios.post('/api/notifications', {
      title: title.value,
      content: content.value
    }, {
      headers: { Authorization: 'Bearer ' + token }
    })
    alert('发布成功')
    title.value = ''
    content.value = ''
  } catch (err) {
    alert('发布失败')
  }
}
</script>

<template>
  <div>
    <h2>发布通知</h2>
    <router-link to="/admin">← 返回管理后台</router-link>
    <input v-model="title" placeholder="通知标题" />
    <textarea v-model="content" placeholder="通知内容"></textarea>
    <button @click="publish">发布</button>
  </div>
</template>
