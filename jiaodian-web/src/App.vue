<script setup>
import { computed, onMounted, onUnmounted, ref } from "vue";
import axios from "axios";
import { useRoute } from "vue-router";

const route = useRoute();
const produceCategories = ref([]);
const produceCategoriesError = ref("");
const produceCategoriesLoading = ref(true);
const openedNavigationMenu = ref("");
const hoveredNavigationMenu = ref("");
const pointerActivatedMenu = ref("");
const focusOpenedMenu = ref("");
function readUser() {
  try {
    const storedUser = JSON.parse(localStorage.getItem("user") || "{}");
    return storedUser && typeof storedUser === "object" ? storedUser : {};
  } catch {
    return {};
  }
}

const user = readUser();
/**
 * 判断当前路由是否为不显示主导航的认证页面。
 * @returns 当前路径是登录或注册页时返回 true。
 */
function isAuthPage() {
  return route.path === "/login" || route.path === "/register";
}

function isHomePage() {
  return route.path === "/";
}

/**
 * 判断当前路由是否为与首页同一版式的满宽访客页面。
 * @returns 首页、新闻通知、产品中心、业务办理与关于我们页面返回 true。
 */
function isFullBleedPage() {
  return [
    "/news",
    "/produce",
    "/business",
    "/about"
  ].some((path) => route.path === path)
    || route.path.startsWith("/news/")
    || route.path.startsWith("/produce/");
}

const systemEntry = "/profile";
const systemEntryLabel = "个人中心";

const isNewsSectionActive = computed(() => (
  route.path.startsWith("/news")
));
const isProduceSectionActive = computed(() => (
  route.path === "/produce" || route.path.startsWith("/produce/")
));
const isBusinessSectionActive = computed(() => (
  route.path === "/business" || route.path.startsWith("/products") || route.path.startsWith("/tools")
));
const isAboutSectionActive = computed(() => (
  route.path === "/about"
));

async function loadProduceCategories() {
  produceCategoriesLoading.value = true;
  produceCategoriesError.value = "";
  try {
    const response = await axios.get("/api/produce-categories");
    if (!Array.isArray(response.data?.data)) {
      throw new Error("产品中心返回数据格式异常");
    }
    produceCategories.value = response.data.data;
  } catch (error) {
    produceCategoriesError.value = error.response?.data?.message || "产品分类暂时无法加载";
  } finally {
    produceCategoriesLoading.value = false;
  }
}

function handleNavigationFocus(name) {
  if (pointerActivatedMenu.value === name) {
    pointerActivatedMenu.value = "";
    return;
  }
  if (openedNavigationMenu.value !== name) {
    openedNavigationMenu.value = name;
    focusOpenedMenu.value = name;
  }
}

function handleNavigationHover(name) {
  hoveredNavigationMenu.value = name;
  openedNavigationMenu.value = name;
}

function markPointerInteraction(name) {
  pointerActivatedMenu.value = name;
}

function toggleNavigationMenu(name, event) {
  pointerActivatedMenu.value = "";
  if (hoveredNavigationMenu.value === name) {
    openedNavigationMenu.value = name;
    return;
  }
  if (event.detail === 0 && focusOpenedMenu.value === name) {
    focusOpenedMenu.value = "";
    return;
  }
  focusOpenedMenu.value = "";
  openedNavigationMenu.value = openedNavigationMenu.value === name ? "" : name;
}

function closeNavigationMenu(name, event) {
  if (event?.currentTarget.contains(event.relatedTarget)) {
    return;
  }
  if (hoveredNavigationMenu.value === name) {
    hoveredNavigationMenu.value = "";
  }
  if (openedNavigationMenu.value === name) {
    openedNavigationMenu.value = "";
  }
  if (focusOpenedMenu.value === name) {
    focusOpenedMenu.value = "";
  }
}

function closeAllNavigationMenus() {
  openedNavigationMenu.value = "";
  hoveredNavigationMenu.value = "";
  pointerActivatedMenu.value = "";
  focusOpenedMenu.value = "";
}

onMounted(() => {
  loadProduceCategories();
  window.addEventListener("produce-categories-updated", loadProduceCategories);
});
onUnmounted(() => {
  window.removeEventListener("produce-categories-updated", loadProduceCategories);
});

</script>

<template>
  <div>
    <nav v-if="!isAuthPage()" class="app-nav">
      <router-link to="/" class="brand" aria-label="纳雍县八零版种养殖农民专业合作社首页">
        <img class="brand-logo" src="/images/logo.png" alt="纳雍县八零版种养殖农民专业合作社标志" />
        <span class="brand-copy">
          <strong>纳雍县八零版种养殖农民专业合作社</strong>
          <small>农业合作社服务平台</small>
        </span>
      </router-link>
      <div class="nav-links">
        <router-link to="/" @click="closeAllNavigationMenus">网站首页</router-link>
        <div
          class="nav-dropdown"
          :class="{ 'is-open': openedNavigationMenu === 'news' }"
          @mouseenter="handleNavigationHover('news')"
          @mouseleave="closeNavigationMenu('news', $event)"
          @focusin="handleNavigationFocus('news')"
          @focusout="closeNavigationMenu('news', $event)"
        >
          <router-link
            to="/news"
            :class="{ 'nav-section-active': isNewsSectionActive }"
            @click="closeAllNavigationMenus"
          >新闻通知</router-link>
          <button
            class="nav-dropdown-toggle"
            type="button"
            aria-label="展开新闻通知分类"
            :aria-expanded="openedNavigationMenu === 'news'"
            @pointerdown.stop="markPointerInteraction('news')"
            @click.stop="toggleNavigationMenu('news', $event)"
          >⌄</button>
          <div class="nav-dropdown-menu">
            <router-link to="/news/company" @click="closeAllNavigationMenus">合作社通知</router-link>
            <router-link to="/news/industry" @click="closeAllNavigationMenus">行业新闻</router-link>
          </div>
        </div>
        <div
          class="nav-dropdown"
          :class="{ 'is-open': openedNavigationMenu === 'produce' }"
          @mouseenter="handleNavigationHover('produce')"
          @mouseleave="closeNavigationMenu('produce', $event)"
          @focusin="handleNavigationFocus('produce')"
          @focusout="closeNavigationMenu('produce', $event)"
        >
          <router-link
            to="/produce"
            :class="{ 'nav-section-active': isProduceSectionActive }"
            @click="closeAllNavigationMenus"
          >产品中心</router-link>
          <button
            class="nav-dropdown-toggle"
            type="button"
            aria-label="展开农产品分类"
            :aria-expanded="openedNavigationMenu === 'produce'"
            @pointerdown.stop="markPointerInteraction('produce')"
            @click.stop="toggleNavigationMenu('produce', $event)"
          >⌄</button>
          <div class="nav-dropdown-menu">
            <router-link
              v-for="category in produceCategories"
              :key="category.id"
              :to="`/produce/${category.slug}`"
              @click="closeAllNavigationMenus"
            >{{ category.name }}</router-link>
            <span v-if="produceCategoriesError" class="nav-dropdown-message" role="alert">
              {{ produceCategoriesError }}
            </span>
            <span v-else-if="produceCategoriesLoading" class="nav-dropdown-message">
              分类加载中…
            </span>
            <span v-else-if="produceCategories.length === 0" class="nav-dropdown-message">
              暂无产品分类
            </span>
          </div>
        </div>
        <div
          class="nav-dropdown"
          :class="{ 'is-open': openedNavigationMenu === 'business', 'nav-section-active': isBusinessSectionActive }"
          @mouseenter="handleNavigationHover('business')"
          @mouseleave="closeNavigationMenu('business', $event)"
          @focusin="handleNavigationFocus('business')"
          @focusout="closeNavigationMenu('business', $event)"
        >
          <router-link
            to="/business"
            class="nav-dropdown-heading"
            :class="{ 'nav-section-active': isBusinessSectionActive }"
            @click="closeAllNavigationMenus"
          >业务办理</router-link>
          <button
            class="nav-dropdown-toggle"
            type="button"
            aria-label="展开业务办理"
            :aria-expanded="openedNavigationMenu === 'business'"
            @pointerdown.stop="markPointerInteraction('business')"
            @click.stop="toggleNavigationMenu('business', $event)"
          >⌄</button>
          <div class="nav-dropdown-menu">
            <router-link to="/products" @click="closeAllNavigationMenus">农资预定</router-link>
            <router-link to="/tools" @click="closeAllNavigationMenus">农具租借</router-link>
          </div>
        </div>
        <div
          class="nav-dropdown"
          :class="{ 'is-open': openedNavigationMenu === 'about', 'nav-section-active': isAboutSectionActive }"
          @mouseenter="handleNavigationHover('about')"
          @mouseleave="closeNavigationMenu('about', $event)"
          @focusin="handleNavigationFocus('about')"
          @focusout="closeNavigationMenu('about', $event)"
        >
          <router-link
            to="/about"
            :class="{ 'nav-section-active': isAboutSectionActive }"
            @click="closeAllNavigationMenus"
          >关于我们</router-link>
          <button
            class="nav-dropdown-toggle"
            type="button"
            aria-label="展开关于我们"
            :aria-expanded="openedNavigationMenu === 'about'"
            @pointerdown.stop="markPointerInteraction('about')"
            @click.stop="toggleNavigationMenu('about', $event)"
          >⌄</button>
          <div class="nav-dropdown-menu">
            <router-link to="/about#about" @click="closeAllNavigationMenus">合作社简介</router-link>
            <router-link to="/about#contact" @click="closeAllNavigationMenus">联系我们</router-link>
            <router-link to="/about#gallery" @click="closeAllNavigationMenus">精美图集</router-link>
          </div>
        </div>
        <router-link
          v-if="user.id"
          :to="systemEntry"
          class="nav-login"
          @click="closeAllNavigationMenus"
        >{{ systemEntryLabel }}</router-link>
        <router-link v-else to="/login" class="nav-login" @click="closeAllNavigationMenus">进入系统</router-link>
      </div>
    </nav>
    <main
      class="page-shell"
      :class="{ 'auth-shell': isAuthPage(), 'home-shell': isHomePage() || isFullBleedPage() }"
    >
      <router-view></router-view>
    </main>
    <footer v-if="!isAuthPage() && !isHomePage() && !isFullBleedPage()" class="app-footer">
      扎根田间 · 服务每一份耕耘
    </footer>
  </div>
</template>
