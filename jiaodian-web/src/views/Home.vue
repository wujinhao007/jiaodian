<template>
  <div class="home-page">
    <section class="home-hero">
      <p class="home-eyebrow">椒点 · 农业合作社线上平台</p>
      <h1>让农事服务办理更清晰</h1>
      <p>在线查看农资与农具信息，提交申请并跟踪审核结果。</p>
      <div class="home-actions">
        <router-link class="home-primary" to="/products">浏览农资</router-link>
        <router-link class="home-secondary" to="/tools">查看农具</router-link>
      </div>
    </section>
    <section class="home-services" aria-label="平台服务">
      <router-link to="/products" class="home-service-card">
        <span>01</span>
        <h2>农资预定</h2>
        <p>查看目录与库存信息，登录后提交预定申请。</p>
      </router-link>
      <router-link to="/tools" class="home-service-card">
        <span>02</span>
        <h2>农具租借</h2>
        <p>选择租借时间，提交申请并等待合作社审核。</p>
      </router-link>
      <router-link to="/notices" class="home-service-card">
        <span>03</span>
        <h2>通知公告</h2>
        <p>查看合作社发布的供给与办理信息。</p>
      </router-link>
    </section>
    <p class="home-note">具体库存、租期及办理安排以页面信息和合作社审核结果为准。</p>
  </div>
</template>