# 03 · 前端架构、路由与页面模块

[返回 Wiki 首页](README.md) · 前端根目录：[jiaodian-web](../../jiaodian-web)

## 1. 应用入口与初始化

### 1.1 HTML 与 Vue 入口

- [index.html](../../jiaodian-web/index.html)：声明 `zh-CN`、页面标题、描述、 favicon 和 `#app` 挂载点，加载 `/src/main.js`。
- [main.js](../../jiaodian-web/src/main.js)：引入全局样式和根组件，安装 Vue Router，最终执行 `createApp(App).use(router).mount('#app')`。
- [App.vue](../../jiaodian-web/src/App.vue)：全局导航、下拉菜单、产品分类导航、`router-view` 和页脚。

项目使用 Vue 3 `<script setup>` 组合式 API，没有 TypeScript、Pinia/Vuex、UI 组件库或独立前端测试框架。

### 1.2 axios 全局行为

[main.js](../../jiaodian-web/src/main.js) 直接配置 axios 默认值：

| 行为 | 实现 |
|---|---|
| 超时 | `axios.defaults.timeout = 10000`，即 10 秒 |
| 身份注入 | 请求拦截器从 `localStorage.token` 读取 token；调用方未显式设置 Authorization 时自动加入 `Bearer` |
| 401 处理 | 非登录/注册请求返回 401 且本地存在 token 时，清除 token 和 user |
| 401 跳转 | 当前路由需要认证或管理员权限时，跳转登录页并带 redirect；否则重新加载当前地址 |
| 错误传播 | 拦截器继续 `Promise.reject(error)`，由各页面显示后端 message 或默认提示 |

代码仍有一些页面显式传 Authorization；全局拦截器保证未显式传值的请求也能携带 token。

### 1.3 开发代理

[vite.config.js](../../jiaodian-web/vite.config.js) 将 `/api` 代理到 `http://localhost:8080`，并通过 `path.replace(/^\/api/, '')` 删除前缀。例如：

```text
浏览器 axios.get('/api/products/1')
        ↓ Vite
后端 GET http://localhost:8080/products/1
```

前端没有通过环境变量抽象 API baseURL；所有页面都直接使用 `/api/...`。

## 2. 全局布局与会话状态

### 2.1 localStorage 键

| 键 | 写入位置 | 内容 | 清除位置 |
|---|---|---|---|
| `token` | [Login.vue](../../jiaodian-web/src/views/Login.vue) | 后端 JWT 字符串 | 退出登录、401 处理、路由解析 user 失败 |
| `user` | 登录页、个人资料保存成功后 | 后端用户 JSON，含 id/username/role/name/phone/address 等 | 同上 |

没有单独的“当前用户 Store”。[App.vue](../../jiaodian-web/src/App.vue) 在组件 setup 时读取一次用户；登录和退出使用整页跳转，因此全局导航会重新初始化。

### 2.2 App.vue 关键函数

| 函数 | 作用 |
|---|---|
| `readUser()` | 安全解析 localStorage.user，异常时返回空对象 |
| `isAuthPage()` / `isHomePage()` | 控制认证页导航、首页特殊页面壳和页脚 |
| `loadProduceCategories()` | 请求 `/api/produce-categories`，生成产品中心动态下拉菜单 |
| `handleNavigationHover/Focus/Toggle/Close...` | 同时支持鼠标、触摸/指针和键盘焦点的下拉导航交互 |
| `produce-categories-updated` 事件监听 | 分类新增、编辑或删除后刷新全局导航 |

主导航包含：首页、新闻通知、产品中心、业务办理、关于我们，以及登录/个人中心入口。管理员业务菜单集中在个人中心，而不是全局顶部导航。

## 3. 完整路由表

路由定义与守卫见 [router/index.js](../../jiaodian-web/src/router/index.js)。项目使用 HTML5 `createWebHistory()`。

| 路径 | 页面组件 / 行为 | 权限 meta |
|---|---|---|
| `/login` | `Login` | `guestOnly` |
| `/register` | `Register` | `guestOnly` |
| `/` | 懒加载 `Home` | 公开 |
| `/products` | `ProductList` | 公开 |
| `/products/:id` | `ProductDetail` | 公开；提交预定时要求登录 |
| `/product-create` | `ProductCreate`，农资/农具共用 | `requiresAdmin` |
| `/product-management` | `ProductManagement` | `requiresAdmin` |
| `/review` | `ReviewList` | `requiresAdmin` |
| `/mine` | `MyReservations` | `requiresAuth` |
| `/my-rentals` | `MyRentals` | `requiresAuth` |
| `/tools` | `ToolList` | 公开 |
| `/tools/:id` | `ToolDetail` | 公开；提交租借时要求登录 |
| `/business` | `BusinessCenter` | 公开 |
| `/tool-create` | 重定向到 `/product-create?type=tool` | 声明 `requiresAdmin`，目标页也要求 ADMIN |
| `/rental-review` | `RentalReview` | `requiresAdmin` |
| `/news` | `NewsCenter` | 公开 |
| `/news/:category(company\|industry)` | `NewsCategory` | 公开，仅允许两个分类参数 |
| `/produce-category-create` | `ProduceCategoryCreate` | `requiresAdmin` |
| `/produce-category-management` | `ProduceCategoryManagement` | `requiresAdmin` |
| `/produce` | `ProduceCenter` | 公开 |
| `/produce/:category` | `ProduceCategory`，参数对应后端 slug | 公开 |
| `/news-management` | `NoticeCreate` 管理模式 | `requiresAdmin` |
| `/notice-create` | `NoticeCreate` 发布模式 | `requiresAdmin` |
| `/profile` | `Profile` | `requiresAuth` |
| `/admin` | 重定向 `/profile` | 声明 `requiresAdmin` |
| `/farmer-management` | `FarmerManagement` | `requiresAdmin` |
| `/gallery-management` | `GalleryManagement` | `requiresAdmin` |
| `/:pathMatch(.*)*` | 未知路径重定向 `/` | — |

路由没有设置 `name`，页面间跳转均使用 path。

### 3.1 导航守卫规则

`router.beforeEach` 每次先读取 token 和 user：

1. user JSON 解析失败时同时清除 user 与 token。
2. `requiresAdmin`：无 token 跳 `/login?redirect=目标`；有 token 但不是 ADMIN 返回首页。
3. `requiresAuth`：无 token 跳登录并保留 redirect。
4. `guestOnly`：已登录用户访问登录或注册页时返回首页。
5. 其他路由直接放行。

滚动行为：浏览器前进/后退恢复 savedPosition；有 hash 时平滑滚动到元素；其他情况回顶部。

## 4. 页面模块与关键函数

### 4.1 认证与个人中心

| 文件 | 页面职责 | 关键方法与 API |
|---|---|---|
| [Login.vue](../../jiaodian-web/src/views/Login.vue) | 登录、保存会话、安全回跳 | `handleLogin()` → `POST /auth/login`；只接受同源、以 `/` 开头的 redirect，默认 `/profile` |
| [Register.vue](../../jiaodian-web/src/views/Register.vue) | 农户自助注册 | `handleRegister()` → `POST /auth/register`；成功回登录页 |
| [Profile.vue](../../jiaodian-web/src/views/Profile.vue) | 查看/编辑资料、个人与管理员功能入口、退出 | `saveProfile()` → `PUT /users/me`；`logout()` 清会话并回首页 |
| [MyReservations.vue](../../jiaodian-web/src/views/MyReservations.vue) | 我的农资预定和审核意见 | `loadMine()` → `GET /reservations/mine`；状态文案含“库存暂占/待领取” |
| [MyRentals.vue](../../jiaodian-web/src/views/MyRentals.vue) | 我的农具租借与审核意见 | `loadMine()` → `GET /rentals/mine`；状态文案含“该时段暂占资源/待办理” |

### 4.2 首页与综合展示

| 文件 | 页面职责 | 数据与行为 |
|---|---|---|
| [Home.vue](../../jiaodian-web/src/views/Home.vue) | 首页 Banner、服务入口、农资精选、关于我们、图集、新闻、联系方式和页脚 | 并行加载 `/products`（前 4 条）、`/notifications`（前 3 条）、`/gallery-photos`；5 秒自动轮播，悬停/聚焦暂停 |
| [BusinessCenter.vue](../../jiaodian-web/src/views/BusinessCenter.vue) | 农资与农具综合业务入口、轮播和精选卡片 | 加载 `/products`、`/tools`；最多展示各 3 条，轮播各取前 2 条，空数据有默认 slide |
| [NewsCenter.vue](../../jiaodian-web/src/views/NewsCenter.vue) | 新闻分类入口和动态推荐轮播 | 两个固定分类 slide + 最新 3 条新闻 slide；从正文提取摘要和第一张图片 |
| [ProduceCenter.vue](../../jiaodian-web/src/views/ProduceCenter.vue) | 农产品分类目录 | `loadCategories()` → `GET /produce-categories` |
| [ProduceCategory.vue](../../jiaodian-web/src/views/ProduceCategory.vue) | 单一农产品分类详情 | 监听路由 slug，`GET /produce-categories/{slug}` |
| [NewsCategory.vue](../../jiaodian-web/src/views/NewsCategory.vue) | 合作社通知或行业新闻列表 | slug 转大写作为查询参数，`GET /notifications?category=...`；解析正文图片和链接 |

### 4.3 农资预定

| 文件 | 页面职责 | 关键方法与规则 |
|---|---|---|
| [ProductList.vue](../../jiaodian-web/src/views/ProductList.vue) | 农资名称、单价与详情入口 | `loadProducts()` → `GET /products`；包含加载、空列表和错误状态 |
| [ProductDetail.vue](../../jiaodian-web/src/views/ProductDetail.vue) | 图片、价格、库存、描述、数量与合计、提交预定 | `increase/decreaseQuantity()` 限制 1～stock；`reserveProduct()` 未登录则带 redirect 回登录；`POST /reservations` 后跳 `/mine` |

合计金额由前端 `Number(price) * quantity` 计算并格式化为两位小数，仅用于展示；预定请求不提交价格或总金额。

### 4.4 农具租借

| 文件 | 页面职责 | 关键方法与规则 |
|---|---|---|
| [ToolList.vue](../../jiaodian-web/src/views/ToolList.vue) | 农具卡片目录、租金、描述与可租库存 | `loadTools()` → `GET /tools`；图片通过 `safeResourceUrl` 校验 |
| [ToolDetail.vue](../../jiaodian-web/src/views/ToolDetail.vue) | 农具详情、数量、日期和半小时时间选择、提交申请 | `rentTool()` 检查完整时间、数量与结束时间顺序；组装 `yyyy-MM-ddTHH:mm:00`；`POST /rentals` 后跳 `/my-rentals` |

`timeOptions` 生成每天 48 个半小时选项；开始日期最小为浏览器本地当天，归还日期不早于开始日期。watch 路由 ID 可在组件复用时重新加载。

### 4.5 审核与库存管理

| 文件 | 页面职责 | 关键方法与 API |
|---|---|---|
| [ReviewList.vue](../../jiaodian-web/src/views/ReviewList.vue) | 管理员待审农资预定 | `loadPending()`；`review(id,status)` 提交审核，拒绝时 prompt 必填原因；成功刷新列表 |
| [RentalReview.vue](../../jiaodian-web/src/views/RentalReview.vue) | 管理员待审农具租借 | 对应 `/rentals/pending` 和 `/rentals/{id}/review` |
| [ProductCreate.vue](../../jiaodian-web/src/views/ProductCreate.vue) | 农资/农具共用上架表单 | query.type=tool 时切换到 TOOL；农资增加 category；统一上传 catalog 图片后 POST 对应 API |
| [ProductManagement.vue](../../jiaodian-web/src/views/ProductManagement.vue) | 并行加载、编辑和删除农资及农具 | `loadInventory()`；`saveProduct/saveTool()`；`deleteProduct/deleteTool()`；`uploadImage()` |

管理表单发送 stock，但后端农资更新会忽略该字段，农具更新会应用该字段。删除前显示确认框，并提示关联历史可能阻止删除。

### 4.6 新闻、分类与图集管理

| 文件 | 页面职责 | 关键方法与 API |
|---|---|---|
| [NoticeCreate.vue](../../jiaodian-web/src/views/NoticeCreate.vue) | 同一组件实现新闻发布与管理 | `/news-management` 加载列表并支持编辑删除；`/notice-create` 用于发布；支持分类筛选 |
| [ProduceCategoryCreate.vue](../../jiaodian-web/src/views/ProduceCategoryCreate.vue) | 新增 slug 分类、介绍与图片 | `publishCategory()`；成功后发送全局更新事件并跳管理页 |
| [ProduceCategoryManagement.vue](../../jiaodian-web/src/views/ProduceCategoryManagement.vue) | 分类列表、编辑、删除、图片上传 | `loadCategories/saveCategory/deleteCategory`；写操作后刷新 App 导航 |
| [GalleryManagement.vue](../../jiaodian-web/src/views/GalleryManagement.vue) | 图集新增、编辑、删除和本地图片上传 | `createPhoto/savePhoto/deletePhoto`；新增记录插入列表头部，与后端 ID 倒序一致 |

`NoticeCreate.vue` 的编辑器不是完整富文本组件，而是向 textarea 光标位置插入 Markdown 子集：

- 图片：`![说明](URL)`，可粘贴 URL 或调用 `/notifications/images` 上传。
- 链接：`[文字](URL)`。
- `insertAtCursor` 保留选区位置并恢复焦点。
- 编辑和发布共用 `editorInput/editorContent/setEditorContent` 抽象。

### 4.7 农户与业务管理

[FarmerManagement.vue](../../jiaodian-web/src/views/FarmerManagement.vue) 包含农户名册、单个农户业务明细、全社已审核农资/农具汇总：

- `loadManagementData()` 并行请求 `/admin/farmers` 和 `/admin/transactions`。
- `showFarmer(farmer)` 请求 `/admin/farmers/{id}/transactions`，并按 `recordType` 分为农资购买与农具租借。
- `filteredFarmers/filteredProductTransactions/filteredToolTransactions` 在前端按姓名、用户名、农户或项目名称模糊搜索。
- `statusLabel` 和 `formatDate` 负责中文状态与本地时间显示。

## 5. 可复用组件、配置与工具

### 5.1 HeroCarousel

[HeroCarousel.vue](../../jiaodian-web/src/components/HeroCarousel.vue) 是 `BusinessCenter` 和 `NewsCenter` 共用的轮播组件。

| API / 方法 | 说明 |
|---|---|
| `props.slides` | 必填数组；每项支持 id/image/alt/title/description/buttonText/href/imagePosition |
| `props.label` | 无障碍区域名称，默认“内容推荐” |
| `props.eyebrow` | 顶部品牌文案 |
| `showSlide(index)` | 循环计算有效索引 |
| `startAutoplay/stopAutoplay` | 5 秒轮播；鼠标和焦点交互时暂停 |
| `selectSlide(index)` | 手动切换并重置定时器 |
| `watch(slides.length)` | 异步数据改变后修正索引并重启轮播 |

首页 `Home.vue` 另有一套相似的轮播逻辑，并未复用该组件。

### 5.2 配置文件

- [homeBanners.js](../../jiaodian-web/src/config/homeBanners.js)：三张首页轮播图配置；`enabled` 控制启用，`order` 控制顺序。
- [newsCategories.js](../../jiaodian-web/src/config/newsCategories.js)：固定 `company` 与 `industry` 两个 slug，展示时转大写映射后端 `COMPANY` / `INDUSTRY`。

### 5.3 richContent 工具

[richContent.js](../../jiaodian-web/src/utils/richContent.js)：

- `safeResourceUrl(value)`：只接受 HTTP/HTTPS URL 或不以 `//` 开头的站内绝对路径，其他值返回 null。
- `parseRichContent(value)`：用正则把纯文本、Markdown 图片和 Markdown 链接转换为 `{type,text,url?}` 片段；不安全 URL 保留为普通文本。
- 该函数不是完整 Markdown 解析器，不支持标题、列表、表格等语法。Vue 插值负责文本转义，页面没有直接注入完整 HTML 正文。

## 6. 样式与静态资源

- [style.css](../../jiaodian-web/src/style.css)：全局设计样式、导航、首页、目录和共享组件风格。
- 多数复杂页面额外使用 `<style scoped>` 定义本页面布局和响应式规则。
- [public/images](../../jiaodian-web/public/images)：logo、三张首页 Banner、三类农产品示例图片，构建时按原路径复制。
- [src/assets](../../jiaodian-web/src/assets)：Vite/Vue 示例资源及 hero 图片，业务代码主要使用 `public` 路径。
- `HeroCarousel` 与 Home 使用 Vue `<Transition>` 实现图片和文案过渡，并提供箭头、指示器、计数和 aria 属性。

## 7. 未接入当前路由的源码

- [ToolCreate.vue](../../jiaodian-web/src/views/ToolCreate.vue)：早期独立农具上架页；当前 `/tool-create` 已重定向到共用 `ProductCreate.vue`，此文件没有被路由或组件引用。
- [HelloWorld.vue](../../jiaodian-web/src/components/HelloWorld.vue)：脚手架示例组件，不属于当前业务流程。

阅读或维护时应以路由实际引用为准，避免把上述文件误认为线上功能入口。

## 8. 前端依赖关系摘要

```text
main.js
 ├── App.vue ── axios ── /produce-categories
 ├── router/index.js ── views/*
 └── style.css

views/BusinessCenter.vue ── HeroCarousel.vue + richContent.js + /products + /tools
views/NewsCenter.vue ───── HeroCarousel.vue + newsCategories.js + /notifications
views/Home.vue ─────────── homeBanners.js + richContent.js + 三类公开 API
views/*Detail.vue ──────── Vue Router + axios + 对应申请 API
管理员 views/* ─────────── localStorage token + 对应管理 API
```
