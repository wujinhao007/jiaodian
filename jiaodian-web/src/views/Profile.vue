<script setup>
import { onMounted, ref } from 'vue'
import axios from 'axios'
import { useRoute, useRouter } from 'vue-router'

const route = useRoute()
const router = useRouter()
const name = ref('')
const phone = ref('')
const address = ref('')
const isAdmin = ref(false)
const isEditingProfile = ref(false)
const isSavingProfile = ref(false)
const profilePrompt = ref(false)
const savedProfile = ref({ name: '', phone: '', address: '' })
const openAdminGroup = ref('review')
const adminMenus = [
  {
    key: 'stats',
    label: '数据统计',
    hint: '经营看板、业务分析与业务台账',
    items: [
      { to: '/statistics/dashboard', title: '数据概览', hint: '农户规模、待审核、库存预警与本期收支' },
      { to: '/statistics/business', title: '业务分析', hint: '完成进度、审核效率与热度排行' },
      { to: '/statistics/revenue', title: '经营营收', hint: '收支总览、月度趋势与农户盈利排行' },
      { to: '/statistics/stock', title: '库存预警', hint: '库存低于阈值的农资与农具清单' },
      { to: '/statistics/ledger', title: '业务台账', hint: '农产品收购与救助金发放记录' }
    ]
  },
  {
    key: 'review',
    label: '审核管理',
    hint: '农资与农具申请的审核入口',
    items: [
      { to: '/review', title: '农资审核', hint: '审核农资预订申请' },
      { to: '/rental-review', title: '农具审核', hint: '审核农具租借申请' }
    ]
  },
  {
    key: 'content',
    label: '内容与商品管理',
    hint: '新闻通知、图集与农资农具资料',
    items: [
      { to: '/news-management', title: '新闻通知管理', hint: '发布新通知，或管理已发布的新闻通知' },
      { to: '/product-management', title: '农资与农具管理', hint: '发布新产品，或管理已上架的农资和农具' },
      { to: '/produce-category-management', title: '产品中心管理', hint: '自由设置产品中心分类、介绍及图片' },
      { to: '/gallery-management', title: '精美图集管理', hint: '新增、编辑或删除首页图集照片' }
    ]
  },
  {
    key: 'farmer',
    label: '农户与订单',
    hint: '农户名册、业务汇总与代下单',
    items: [
      { to: '/farmer-management', title: '用户与业务管理', hint: '查看农户资料及农资、农具业务' },
      { to: '/admin-order', title: '为农户代下单', hint: '替指定农户提交农资预定或农具租借' }
    ]
  }
]

/**
 * 展开或收起管理员二级菜单。
 * @param {string} key 分组标识
 */
function toggleAdminGroup(key) {
  openAdminGroup.value = openAdminGroup.value === key ? '' : key
}

onMounted(() => {
  const user = JSON.parse(localStorage.getItem('user') || '{}')
  name.value = user.name || ''
  phone.value = user.phone || ''
  address.value = user.address || ''
  savedProfile.value = {
    name: name.value,
    phone: phone.value,
    address: address.value
  }
  isAdmin.value = user.role === 'ADMIN'
  if (route.query.edit === '1') {
    isEditingProfile.value = true
    profilePrompt.value = true
  }
})

async function saveProfile() {
  if (!name.value.trim() || !phone.value.trim() || !address.value.trim()) {
    alert('请填写完整的姓名、电话和地址')
    return
  }
  const token = localStorage.getItem('token')
  isSavingProfile.value = true
  try {
    const res = await axios.put('/api/users/me', {
      name: name.value.trim(),
      phone: phone.value.trim(),
      address: address.value.trim()
    }, {
      headers: { Authorization: 'Bearer ' + token }
    })
    localStorage.setItem('user', JSON.stringify(res.data.data))
    savedProfile.value = {
      name: name.value,
      phone: phone.value,
      address: address.value
    }
    isEditingProfile.value = false
    profilePrompt.value = false
    alert('保存成功')
    if (route.query.redirect) {
      await router.push(String(route.query.redirect))
    }
  } catch (err) {
    const message = err.response?.data?.message || err.message || '保存失败'
    alert('保存失败：' + message)
  } finally {
    isSavingProfile.value = false
  }
}

function cancelProfileEdit() {
  name.value = savedProfile.value.name
  phone.value = savedProfile.value.phone
  address.value = savedProfile.value.address
  isEditingProfile.value = false
}

function logout() {
  localStorage.removeItem('token')
  localStorage.removeItem('user')
  location.href = '/'
}
</script>

<template>
  <section class="profile-page">
    <header class="profile-heading">
      <p class="profile-eyebrow">账户管理</p>
      <h1>个人中心</h1>
      <p>管理个人资料，快速进入常用功能。</p>
    </header>

    <p v-if="profilePrompt" class="profile-hint" role="status">
      提交农资预定或农具租借前需要先填写完整的姓名、电话和地址；保存后将自动返回刚才的页面继续办理。
    </p>

    <section class="profile-panel">
      <div class="profile-panel-heading">
        <h2>个人资料</h2>
        <p>{{ isEditingProfile ? '编辑您的联系信息。' : '当前资料仅供查看，点击编辑资料后可修改。' }}</p>
      </div>
      <form class="profile-form" @submit.prevent="saveProfile">
        <template v-if="isEditingProfile">
          <label>
            姓名
            <input v-model="name" autocomplete="name" placeholder="请输入姓名" />
          </label>
          <label>
            电话
            <input v-model="phone" type="tel" autocomplete="tel" placeholder="请输入联系电话" />
          </label>
          <label>
            地址
            <input v-model="address" autocomplete="street-address" placeholder="请输入联系地址" />
          </label>
        </template>
        <template v-else>
          <div class="profile-value">
            <span>姓名</span>
            <strong>{{ name || '未填写' }}</strong>
          </div>
          <div class="profile-value">
            <span>电话</span>
            <strong>{{ phone || '未填写' }}</strong>
          </div>
          <div class="profile-value">
            <span>地址</span>
            <strong>{{ address || '未填写' }}</strong>
          </div>
        </template>
        <div class="profile-form-actions">
          <button
            v-if="!isEditingProfile"
            type="button"
            class="profile-save"
            @click="isEditingProfile = true"
          >编辑资料</button>
          <template v-else>
            <button type="submit" class="profile-save" :disabled="isSavingProfile">
              {{ isSavingProfile ? '保存中…' : '保存资料' }}
            </button>
            <button type="button" class="profile-cancel" :disabled="isSavingProfile" @click="cancelProfileEdit">
              取消
            </button>
          </template>
        </div>
      </form>
    </section>

    <nav class="profile-menu" aria-label="个人中心菜单">
      <router-link to="/mine" class="profile-menu-item">
        <span class="menu-item-copy">
          <strong>我的预订</strong>
          <small>查看农资预订和审核进度</small>
        </span>
        <span class="menu-arrow" aria-hidden="true">›</span>
      </router-link>
      <router-link to="/my-rentals" class="profile-menu-item">
        <span class="menu-item-copy">
          <strong>我的租借</strong>
          <small>查看农具租借记录和审核状态</small>
        </span>
        <span class="menu-arrow" aria-hidden="true">›</span>
      </router-link>

      <div class="profile-menu-group">
        <p class="profile-menu-label">常用工具</p>
        <router-link to="/ledger" class="profile-menu-item">
          <span class="menu-item-copy">
            <strong>记账本</strong>
            <small>查看预定与租借支出、收购收入，统计收支金额</small>
          </span>
          <span class="menu-arrow" aria-hidden="true">›</span>
        </router-link>
        <router-link to="/memo" class="profile-menu-item">
          <span class="menu-item-copy">
            <strong>备忘录</strong>
            <small>记录农事安排和待办提醒</small>
          </span>
          <span class="menu-arrow" aria-hidden="true">›</span>
        </router-link>
      </div>

      <div v-if="isAdmin" class="profile-menu-group">
        <p class="profile-menu-label">管理员功能</p>
        <div v-for="group in adminMenus" :key="group.key" class="profile-submenu">
          <button
            type="button"
            class="profile-submenu-toggle"
            :aria-expanded="openAdminGroup === group.key"
            @click="toggleAdminGroup(group.key)"
          >
            <span class="menu-item-copy">
              <strong>{{ group.label }}</strong>
              <small>{{ group.hint }}</small>
            </span>
            <span class="menu-arrow" :class="{ expanded: openAdminGroup === group.key }" aria-hidden="true">›</span>
          </button>
          <div v-if="openAdminGroup === group.key" class="profile-submenu-items">
            <router-link
              v-for="item in group.items"
              :key="item.to"
              :to="item.to"
              class="profile-menu-item profile-submenu-item"
            >
              <span class="menu-item-copy">
                <strong>{{ item.title }}</strong>
                <small>{{ item.hint }}</small>
              </span>
              <span class="menu-arrow" aria-hidden="true">›</span>
            </router-link>
          </div>
        </div>
      </div>

      <button type="button" class="profile-menu-item logout-item" @click="logout">
        <span class="menu-item-copy">
          <strong>退出登录</strong>
          <small>安全退出当前账户</small>
        </span>
        <span class="menu-arrow" aria-hidden="true">›</span>
      </button>
    </nav>
  </section>
</template>

<style scoped>
.profile-page {
  max-width: 820px;
  margin: 0 auto;
  color: #52675a;
}

.profile-heading {
  margin-bottom: 24px;
}

.profile-eyebrow {
  margin: 0 0 5px;
  color: #47815a;
  font-size: 12px;
  font-weight: 700;
  letter-spacing: 0.08em;
}

.profile-heading h1 {
  margin: 0 0 6px;
  color: #203b2b;
  font-size: clamp(26px, 4vw, 34px);
}

.profile-heading > p:last-child,
.profile-panel-heading p {
  margin: 0;
  color: #738276;
}

.profile-hint {
  margin: 0 0 20px;
  padding: 14px 16px;
  border: 1px solid #cfe0c7;
  border-radius: 12px;
  color: #2f5b3c;
  background: #eef5e6;
  font-size: 13px;
  line-height: 1.7;
}

.profile-menu {
  overflow: hidden;
  border: 1px solid #e3e9dd;
  border-radius: 15px;
  background: #fff;
}

.profile-menu-item {
  display: flex;
  width: 100%;
  min-height: 68px;
  align-items: center;
  justify-content: space-between;
  gap: 16px;
  padding: 12px 18px;
  border: 0;
  border-bottom: 1px solid #edf0ea;
  color: #52675a;
  background: #fff;
  cursor: pointer;
  text-align: left;
  text-decoration: none;
  font: inherit;
  transition: background 150ms ease, color 150ms ease;
}

.profile-menu-item:last-child {
  border-bottom: 0;
}

.profile-menu-item:hover,
.profile-menu-item.active {
  color: #245c39;
  background: #f3f7f0;
}

.menu-item-copy {
  display: grid;
  gap: 2px;
}

.menu-item-copy strong {
  color: #294333;
  font-size: 15px;
}

.menu-item-copy small {
  color: #7a887c;
  font-size: 12px;
}

.menu-arrow {
  flex: 0 0 auto;
  color: #829183;
  font-size: 25px;
  line-height: 1;
}

.profile-menu-group {
  padding-top: 6px;
  border-bottom: 1px solid #edf0ea;
}

.profile-menu-label {
  margin: 12px 18px 7px;
  color: #47815a;
  font-size: 12px;
  font-weight: 700;
  letter-spacing: 0.06em;
}

.profile-menu-group .profile-menu-item {
  padding-left: 26px;
}

.profile-menu-group .profile-menu-item:last-child {
  border-bottom: 0;
}

.profile-submenu {
  border-top: 1px solid #edf0ea;
}

.profile-submenu-toggle {
  display: flex;
  width: 100%;
  min-height: 60px;
  align-items: center;
  justify-content: space-between;
  gap: 16px;
  padding: 10px 18px;
  border: 0;
  color: #52675a;
  background: #f7f9f5;
  cursor: pointer;
  font: inherit;
  text-align: left;
}

.profile-submenu-toggle:hover {
  background: #f1f5ed;
}

.profile-submenu-toggle .menu-arrow {
  transition: transform 160ms ease;
}

.profile-submenu-toggle .menu-arrow.expanded {
  transform: rotate(90deg);
}

.profile-submenu-items {
  display: grid;
  background: #fbfcf9;
}

.profile-submenu-item {
  padding-left: 30px;
  background: #fbfcf9;
}

.profile-submenu-item strong {
  font-size: 14px;
}

.logout-item .menu-item-copy strong {
  color: #9d4a41;
}

.profile-panel {
  margin: 0 0 22px;
  padding: clamp(18px, 3vw, 28px);
  border: 1px solid #e3e9dd;
  border-radius: 15px;
  background: #fff;
}

.profile-panel-heading {
  margin-bottom: 20px;
}

.profile-panel-heading h2 {
  margin: 0 0 5px;
  color: #203b2b;
  font-size: 21px;
}

.profile-form {
  display: grid;
  grid-template-columns: repeat(2, minmax(0, 1fr));
  gap: 16px;
}

.profile-form label {
  display: grid;
  gap: 6px;
  color: #46584b;
  font-size: 14px;
  font-weight: 600;
}

.profile-value {
  display: grid;
  min-height: 54px;
  align-content: center;
  gap: 3px;
  padding: 8px 0;
}

.profile-value span {
  color: #788679;
  font-size: 12px;
}

.profile-value strong {
  overflow-wrap: anywhere;
  color: #294333;
  font-size: 15px;
  font-weight: 600;
}

.profile-value:nth-child(3) {
  grid-column: 1 / -1;
}

.profile-form label:nth-child(3) {
  grid-column: 1 / -1;
}

.profile-form input {
  width: 100%;
  min-height: 42px;
  padding: 9px 12px;
  border: 1px solid #dbe4d8;
  border-radius: 9px;
  color: #46584b;
  background: #fff;
  font: inherit;
}

.profile-form input:focus {
  border-color: #6f9d79;
  outline: 3px solid rgba(52, 120, 76, 0.12);
}

.profile-save {
  justify-self: start;
  min-height: 42px;
  padding: 9px 18px;
  border: 0;
  border-radius: 9px;
  color: #fff;
  background: #34784c;
  cursor: pointer;
  font: inherit;
  font-weight: 700;
}

.profile-save:hover {
  background: #245c39;
}

.profile-save:disabled,
.profile-cancel:disabled {
  cursor: not-allowed;
  opacity: 0.65;
}

.profile-form-actions {
  display: flex;
  flex-wrap: wrap;
  grid-column: 1 / -1;
  gap: 10px;
}

.profile-cancel {
  min-height: 42px;
  padding: 9px 18px;
  border: 1px solid #dbe4d8;
  border-radius: 9px;
  color: #52675a;
  background: #fff;
  cursor: pointer;
  font: inherit;
  font-weight: 650;
}

@media (max-width: 600px) {
  .profile-form {
    grid-template-columns: 1fr;
  }

  .profile-form label:nth-child(3) {
    grid-column: auto;
  }

  .profile-form-actions {
    grid-column: auto;
  }
}

/* 手机端：收紧资料卡与菜单留白，保证菜单项点击区域足够 */
@media (max-width: 480px) {
  .profile-panel {
    padding: 16px 14px;
    border-radius: 13px;
  }

  .profile-menu-item {
    min-height: 62px;
    padding: 10px 14px;
  }

  .profile-menu-group .profile-menu-item {
    padding-left: 20px;
  }

  .profile-menu-label {
    margin: 10px 14px 6px;
  }
}
</style>
