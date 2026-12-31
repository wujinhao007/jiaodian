<script setup>
/**
 * 访客页面通用页脚；与首页页脚保持同一套版式与导航。
 */
</script>

<template>
  <footer class="home-footer">
    <router-link to="/" class="home-footer-brand"><span>八零</span><b>纳雍县八零版种养殖农民专业合作社</b></router-link>
    <p>扎根田间 · 服务每一份耕耘</p>
    <nav aria-label="页脚导航">
      <router-link to="/news">新闻通知</router-link>
      <router-link to="/produce">产品中心</router-link>
      <router-link to="/business">业务办理</router-link>
      <router-link to="/about">关于我们</router-link>
    </nav>
    <small>具体库存与办理安排以合作社审核结果为准</small>
  </footer>
</template>
