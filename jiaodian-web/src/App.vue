<script setup>
import { useRoute } from "vue-router";

const route = useRoute();
function readUser() {
  try {
    const storedUser = JSON.parse(localStorage.getItem("user") || "{}");
    return storedUser && typeof storedUser === "object" ? storedUser : {};
  } catch {
    return {};
  }
}

const user = readUser();
const isAdmin = user.role === "ADMIN";

/**
 * 判断当前路由是否为不显示主导航的认证页面。
 * @returns 当前路径是登录或注册页时返回 true。
 */
function isAuthPage() {
  return route.path === "/login" || route.path === "/register";
}

</script>

<template>
  <div>
    <nav v-if="!isAuthPage()" class="app-nav">
      <router-link to="/" class="brand" aria-label="椒点首页">
        <span class="brand-mark">椒</span>
        <span class="brand-copy">
          <strong>椒点</strong>
          <small>农业合作社平台</small>
        </span>
      </router-link>
      <div class="nav-links">
        <router-link to="/">首页</router-link>
        <router-link to="/products">农资中心</router-link>
        <router-link to="/tools">农具中心</router-link>
        <router-link to="/notices">通知公告</router-link>
        <router-link v-if="user.id" to="/profile">个人中心</router-link>
        <router-link v-if="isAdmin" to="/admin">管理后台</router-link>
        <router-link v-if="!user.id" to="/login">登录</router-link>
        <router-link v-if="!user.id" to="/register">注册</router-link>
      </div>
    </nav>
    <main class="page-shell" :class="{ 'auth-shell': isAuthPage() }">
      <router-view></router-view>
    </main>
    <footer v-if="!isAuthPage()" class="app-footer">
      扎根田间 · 服务每一份耕耘
    </footer>
  </div>
</template>
