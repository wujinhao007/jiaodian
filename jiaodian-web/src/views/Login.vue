<script setup>
import { ref } from "vue";
import axios from "axios";
import { useRoute } from "vue-router";

const username = ref("");
const password = ref("");
const submitting = ref(false);
const errorMessage = ref("");
const route = useRoute();

/**
 * 提交用户名和密码进行登录；成功后保存服务端返回的 token 与 user，
 * 再整页跳转到通知中心，使 App.vue 重新读取用户角色并刷新导航。
 */
async function handleLogin() {
  if (!username.value.trim() || !password.value) {
    errorMessage.value = "请输入用户名和密码";
    return;
  }
  submitting.value = true;
  errorMessage.value = "";
  try {
    const res = await axios.post("/api/auth/login", {
      username: username.value,
      password: password.value,
    });
    localStorage.setItem("token", res.data.data.token);
    localStorage.setItem("user", JSON.stringify(res.data.data.user));
    const redirect = typeof route.query.redirect === "string" ? route.query.redirect : "/";
    window.location.assign(redirect.startsWith("/") && !redirect.startsWith("//") ? redirect : "/");
  } catch (err) {
    errorMessage.value = err.response?.data?.message || "登录失败，请稍后重试";
  } finally {
    submitting.value = false;
  }
}
</script>

<template>
  <div>
    <h2>登录</h2>
    <form @submit.prevent="handleLogin">
      <label>用户名<input v-model.trim="username" autocomplete="username" required maxlength="50" /></label>
      <label>密码<input v-model="password" type="password" autocomplete="current-password" required maxlength="72" /></label>
      <p v-if="errorMessage" role="alert">{{ errorMessage }}</p>
      <button type="submit" :disabled="submitting">{{ submitting ? "登录中…" : "登录" }}</button>
    </form>
    <p>还没有账号？<router-link to="/register">立即注册</router-link></p>
  </div>
</template>
