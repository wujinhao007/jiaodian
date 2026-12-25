<script setup>
import { ref } from "vue";
import axios from "axios";
import { useRouter } from "vue-router";

const username = ref("");
const password = ref("");
const router = useRouter();
const submitting = ref(false);
const errorMessage = ref("");

/**
 * 将用户填写的用户名和密码提交到注册 API；成功后使用客户端路由返回登录页，
 * 服务端负责重复用户名检查及密码哈希。
 */
async function handleRegister() {
  if (username.value.trim().length < 3 || password.value.length < 8) {
    errorMessage.value = "用户名至少 3 个字符，密码至少 8 个字符";
    return;
  }
  submitting.value = true;
  errorMessage.value = "";
  try {
    const res = await axios.post("/api/auth/register", {
      username: username.value,
      password: password.value,
    });
    router.push("/login");
  } catch (err) {
    errorMessage.value = err.response?.data?.message || "注册失败，请稍后重试";
  } finally {
    submitting.value = false;
  }
}
</script>

<template>
  <div>
    <h2>注册</h2>
    <form @submit.prevent="handleRegister">
      <label>用户名<input v-model.trim="username" autocomplete="username" required minlength="3" maxlength="50" /></label>
      <label>密码<input v-model="password" type="password" autocomplete="new-password" required minlength="8" maxlength="72" /></label>
      <p v-if="errorMessage" role="alert">{{ errorMessage }}</p>
      <button type="submit" :disabled="submitting">{{ submitting ? "注册中…" : "注册" }}</button>
    </form>
    <p>已有账号？<router-link to="/login">返回登录</router-link></p>
  </div>
</template>
