import { createRouter,createWebHistory} from 'vue-router'
import Login from '../views/Login.vue'
import Register from '../views/Register.vue'
import ProductList from '../views/ProductList.vue'
import ProductDetail from '../views/ProductDetail.vue'
import ProductCreate from '../views/ProductCreate.vue'
import ProductManagement from '../views/ProductManagement.vue'
import ReviewList from '../views/ReviewList.vue'
import MyReservations from '../views/MyReservations.vue'
import MyRentals from '../views/MyRentals.vue'
import ToolList from '../views/ToolList.vue'
import ToolDetail from '../views/ToolDetail.vue'
import RentalReview from '../views/RentalReview.vue'
import BusinessCenter from '../views/BusinessCenter.vue'
import NewsCenter from '../views/NewsCenter.vue'
import NewsCategory from '../views/NewsCategory.vue'
import NoticeCreate from '../views/NoticeCreate.vue'
import Profile from '../views/Profile.vue'
import FarmerManagement from '../views/FarmerManagement.vue'
import AdminOrder from '../views/AdminOrder.vue'
import StatisticsDashboard from '../views/statistics/Dashboard.vue'
import StatisticsBusiness from '../views/statistics/BusinessAnalysis.vue'
import StatisticsRevenue from '../views/statistics/RevenueAnalysis.vue'
import StatisticsStock from '../views/statistics/StockWarning.vue'
import StatisticsLedger from '../views/statistics/BusinessLedger.vue'
import ProduceCenter from '../views/ProduceCenter.vue'
import ProduceCategory from '../views/ProduceCategory.vue'
import VarietyDetail from '../views/VarietyDetail.vue'
import ProduceCategoryCreate from '../views/ProduceCategoryCreate.vue'
import ProduceCategoryManagement from '../views/ProduceCategoryManagement.vue'
import GalleryManagement from '../views/GalleryManagement.vue'
import Ledger from '../views/Ledger.vue'
import Memo from '../views/Memo.vue'
import About from '../views/About.vue'

// 前端页面路由表：将浏览器路径映射到业务页面组件。
const routes = [
    {path: '/login',component: Login, meta: { guestOnly: true }},
    {path: '/register',component: Register, meta: { guestOnly: true }},
    {path: '/',component: () => import('../views/Home.vue')},
    { path: '/products', component: ProductList },
    { path: '/products/:id', component: ProductDetail },
    { path: '/product-create', component: ProductCreate, meta: { requiresAdmin: true }},
    { path: '/product-management', component: ProductManagement, meta: { requiresAdmin: true }},
    { path: '/review', component: ReviewList, meta: { requiresAdmin: true }},
    { path: '/mine', component: MyReservations, meta: { requiresAuth: true }},
    { path: '/my-rentals', component: MyRentals, meta: { requiresAuth: true }},
    { path: '/ledger', component: Ledger, meta: { requiresAuth: true }},
    { path: '/memo', component: Memo, meta: { requiresAuth: true }},
    { path: '/tools', component: ToolList },
    { path: '/tools/:id', component: ToolDetail },
    { path: '/business', component: BusinessCenter },
    { path: '/tool-create', redirect: { path: '/product-create', query: { type: 'tool' }}, meta: { requiresAdmin: true }},
    { path: '/rental-review', component: RentalReview, meta: { requiresAdmin: true }},
    { path: '/news', component: NewsCenter },
    { path: '/news/:category(company|industry)', component: NewsCategory },
    { path: '/produce-category-create', component: ProduceCategoryCreate, meta: { requiresAdmin: true }},
    { path: '/produce-category-management', component: ProduceCategoryManagement, meta: { requiresAdmin: true }},
    { path: '/produce', component: ProduceCenter },
    { path: '/produce/:category', component: ProduceCategory },
    { path: '/produce/:category/variety/:id', component: VarietyDetail },
    { path: '/about', component: About },
    { path: '/news-management', component: NoticeCreate, meta: { requiresAdmin: true }},
    { path: '/notice-create', component: NoticeCreate, meta: { requiresAdmin: true }},
    { path: '/profile', component: Profile, meta: { requiresAuth: true }},
    { path: '/admin', redirect: '/profile', meta: { requiresAdmin: true }},
    { path: '/farmer-management', component: FarmerManagement, meta: { requiresAdmin: true }},
    { path: '/admin-order', component: AdminOrder, meta: { requiresAdmin: true }},
    { path: '/gallery-management', component: GalleryManagement, meta: { requiresAdmin: true }},
    { path: '/statistics/dashboard', component: StatisticsDashboard, meta: { requiresAdmin: true }},
    { path: '/statistics/business', component: StatisticsBusiness, meta: { requiresAdmin: true }},
    { path: '/statistics/revenue', component: StatisticsRevenue, meta: { requiresAdmin: true }},
    { path: '/statistics/stock', component: StatisticsStock, meta: { requiresAdmin: true }},
    { path: '/statistics/ledger', component: StatisticsLedger, meta: { requiresAdmin: true }},
    { path: '/:pathMatch(.*)*', redirect: '/' },

]
// 使用 HTML5 history 路由，页面切换时由 Vue Router 处理，无需整页刷新。
const router = createRouter({
    history: createWebHistory(),
    scrollBehavior(to, from, savedPosition) {
        if (savedPosition) {
            return savedPosition
        }
        if (to.hash) {
            return { el: to.hash, behavior: 'smooth' }
        }
        return { top: 0 }
    },
    routes
})

router.beforeEach((to) => {
    const token = localStorage.getItem('token')
    let user = null
    try {
        user = JSON.parse(localStorage.getItem('user') || 'null')
    } catch {
        localStorage.removeItem('user')
        localStorage.removeItem('token')
    }

    if (to.meta.requiresAdmin && (!token || user?.role !== 'ADMIN')) {
        return token ? '/' : { path: '/login', query: { redirect: to.fullPath } }
    }
    if (to.meta.requiresAuth && !token) {
        return { path: '/login', query: { redirect: to.fullPath } }
    }
    if (to.meta.guestOnly && token) {
        return '/'
    }
    return true
})

export default router