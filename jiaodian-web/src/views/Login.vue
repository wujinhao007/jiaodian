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
 * 登录成功后保存服务端凭证，并进入原目标页面或默认个人中心。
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
    const fallback = "/profile";
    const requested = typeof route.query.redirect === "string" ? route.query.redirect : fallback;
    let destination = fallback;
    try {
      const target = new URL(requested, window.location.origin);
      if (requested.startsWith("/") && target.origin === window.location.origin) {
        destination = `${target.pathname}${target.search}${target.hash}`;
      }
    } catch {
      destination = fallback;
    }
    window.location.assign(destination);
  } catch (err) {
    errorMessage.value = err.response?.data?.message || "登录失败，请稍后重试";
  } finally {
    submitting.value = false;
  }
}
</script>

<template>
  <section class="login-page">
    <router-link to="/" class="login-back">← 返回平台首页</router-link>
    <div class="login-card">
      <router-link to="/" class="login-brand" aria-label="纳雍县八零版种养殖农民专业合作社首页">
        <img class="login-brand-logo" src="/images/logo.png" alt="纳雍县八零版种养殖农民专业合作社标志" />
        <span class="brand-copy">
          <strong>纳雍县八零版种养殖农民专业合作社</strong>
          <small>农业合作社服务平台</small>
        </span>
      </router-link>
      <p class="login-eyebrow">WELCOME BACK</p>
      <h2>登录合作社平台</h2>
      <p class="login-intro">登录后即可办理农资预定、农具租借并查看申请进度。</p>
      <form class="login-form" @submit.prevent="handleLogin">
        <label>用户名<input v-model.trim="username" autocomplete="username" required maxlength="50" placeholder="请输入用户名" /></label>
        <label>密码<input v-model="password" type="password" autocomplete="current-password" required maxlength="72" placeholder="请输入密码" /></label>
        <p v-if="errorMessage" class="login-error" role="alert">{{ errorMessage }}</p>
        <button type="submit" :disabled="submitting">{{ submitting ? "登录中…" : "登录并进入系统" }}</button>
      </form>
      <p class="login-register">还没有账号？<router-link to="/register">立即注册</router-link></p>
    </div>
  </section>
</template>
