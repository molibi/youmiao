<template>
  <header class="site-header" :class="{ transparent: isHome && !scrolled, scrolled }">
    <!-- 顶部信息条：滚动后自动收起 -->
    <div class="announce">
      <div class="page-container announce-inner">
        <span class="announce-text">
          <i class="pulse" :class="{ off: !shopOpen }"></i>
          <b>{{ shopOpen ? '今日营业中' : '门店休息中 · 可下单' }}</b>
          <em class="seg"></em>
          <span class="seg">满 99 元免配送费</span>
          <em class="seg"></em>
          <span class="seg">广州天河仓 48 小时内发货</span>
        </span>
        <span class="announce-side">上门护理 10:00 – 20:00 · 广州市天河区珠江新城</span>
      </div>
    </div>

    <div class="nav-bar">
      <div class="page-container nav-inner">
        <router-link to="/user/home" class="brand" aria-label="友喵首页">
          <BrandLogo />
        </router-link>

        <nav class="nav-links" aria-label="主导航">
          <router-link
            v-for="link in navLinks"
            :key="link.to"
            :to="link.to"
            class="nav-link"
            :class="{ active: isActive(link) }"
          >
            {{ link.label }}
          </router-link>
        </nav>

        <div class="nav-right">
          <label class="nav-search">
            <el-icon class="search-icon"><Search /></el-icon>
            <input
              v-model="keyword"
              type="text"
              placeholder="搜索猫粮、冻干、洗护套餐"
              aria-label="搜索商品或护理套餐"
              @keyup.enter="doSearch"
            />
          </label>

          <router-link to="/user/orders" class="icon-action hide-md" title="我的订单" aria-label="我的订单">
            <el-icon :size="19"><Tickets /></el-icon>
          </router-link>

          <router-link to="/user/cart" class="icon-action" title="购物车" aria-label="购物车">
            <el-badge :value="cartStore.count" :hidden="cartStore.count === 0" :max="99">
              <el-icon :size="19"><ShoppingCart /></el-icon>
            </el-badge>
          </router-link>

          <ThemeToggle />

          <template v-if="userStore.isLogin">
            <el-dropdown trigger="click" @command="onCommand">
              <div class="user-chip" tabindex="0">
                <img :src="avatar" alt="" class="avatar" />
                <span class="nickname">{{ userStore.info?.name || '喵友' }}</span>
                <el-icon class="chip-arrow"><ArrowDown /></el-icon>
              </div>
              <template #dropdown>
                <el-dropdown-menu>
                  <el-dropdown-item command="profile">个人中心</el-dropdown-item>
                  <el-dropdown-item command="orders">我的订单</el-dropdown-item>
                  <el-dropdown-item command="address">收货地址</el-dropdown-item>
                  <el-dropdown-item divided command="logout">退出登录</el-dropdown-item>
                </el-dropdown-menu>
              </template>
            </el-dropdown>
          </template>
          <router-link v-else class="login-link" :to="{ path: '/user/login', query: { redirect: route.fullPath } }">
            <el-icon :size="16"><User /></el-icon>
            <span>登录</span>
          </router-link>

          <router-link to="/user/services" class="nav-book">预约护理</router-link>
        </div>
      </div>
    </div>
  </header>
</template>

<script setup>
import { computed, onMounted, onUnmounted, ref, watch } from 'vue'
import { useRoute, useRouter } from 'vue-router'
import { ElMessage } from 'element-plus'
import { useCartStore } from '@/stores/cart'
import { useUserStore } from '@/stores/user'
import { getShopStatus } from '@/api/user'
import BrandLogo from '@/components/BrandLogo.vue'
import ThemeToggle from '@/components/ThemeToggle.vue'

const route = useRoute()
const router = useRouter()
const cartStore = useCartStore()
const userStore = useUserStore()

const keyword = ref('')
const scrolled = ref(false)
const shopOpen = ref(true)

const navLinks = [
  { label: '首页', to: '/user/home' },
  { label: '宠物好物', to: '/user/products' },
  { label: '护理套餐', to: '/user/services' },
  { label: '关于友喵', to: '/user/home#story' }
]

const avatar = computed(() => userStore.info?.avatar || '/images/p-teaser.jpg')
const isHome = computed(() => route.path === '/user/home')

const isActive = (link) => {
  if (link.to.includes('#')) return false
  if (link.to === '/user/home') return route.path === '/user/home'
  if (link.to === '/user/products') return route.path.startsWith('/user/product')
  if (link.to === '/user/services') return route.path.startsWith('/user/service')
  return route.path.startsWith(link.to)
}

watch(
  () => route.query.keyword,
  (val) => {
    keyword.value = typeof val === 'string' ? val : ''
  },
  { immediate: true }
)

function doSearch() {
  const kw = keyword.value.trim()
  router.push({ path: '/user/products', query: kw ? { keyword: kw } : {} })
}

function onCommand(cmd) {
  if (cmd === 'logout') {
    userStore.logout()
    ElMessage.success('已退出登录')
    router.push('/user/home')
    return
  }
  router.push(`/user/${cmd}`)
}

const onScroll = () => {
  scrolled.value = window.scrollY > 8
}

onMounted(async () => {
  window.addEventListener('scroll', onScroll, { passive: true })
  try {
    const status = await getShopStatus()
    shopOpen.value = status === 1
  } catch (e) {
    shopOpen.value = true
  }
})

onUnmounted(() => window.removeEventListener('scroll', onScroll))
</script>

<style scoped>
.site-header {
  position: sticky;
  top: 0;
  z-index: 1000;
  background: var(--c-header-bg);
  backdrop-filter: saturate(140%) blur(18px);
  -webkit-backdrop-filter: saturate(160%) blur(18px);
  border-bottom: 1px solid var(--c-line);
  transition: background 0.25s ease, border-color 0.25s ease, box-shadow 0.25s ease;
}
.site-header.transparent {
  background: transparent;
  backdrop-filter: none;
  -webkit-backdrop-filter: none;
  border-bottom-color: transparent;
}
.site-header.transparent .announce {
  background: var(--c-announce-bg);
  border-bottom-color: var(--c-line);
}
.site-header.scrolled {
  box-shadow: var(--c-header-shadow);
}

/* ---------- 顶部信息条 ---------- */
.announce {
  height: 34px;
  overflow: hidden;
  background: var(--c-announce-bg);
  color: var(--c-muted);
  border-bottom: 1px solid var(--c-line);
  transition: height 0.28s ease, opacity 0.2s ease;
}
.site-header.scrolled .announce {
  height: 0;
  opacity: 0;
}
.announce-inner {
  height: 34px;
  display: flex;
  align-items: center;
  justify-content: space-between;
  gap: 16px;
  font-size: 12px;
  letter-spacing: 0.01em;
  white-space: nowrap;
}
.announce-text {
  display: inline-flex;
  align-items: center;
  gap: 8px;
  min-width: 0;
  white-space: nowrap;
}
.announce-text b {
  font-weight: 600;
  color: var(--c-announce-strong);
}
.announce-text em {
  width: 1px;
  height: 10px;
  background: var(--c-line-strong);
}
.announce-side {
  color: var(--c-faint);
  flex-shrink: 0;
}
.pulse {
  width: 6px;
  height: 6px;
  border-radius: 50%;
  background: var(--c-cyan);
  box-shadow: 0 0 0 0 rgba(111, 208, 224, 0.5);
  animation: pulse 2.4s ease-out infinite;
  flex-shrink: 0;
}
.pulse.off {
  background: var(--c-sun);
  animation: none;
}
@keyframes pulse {
  0% { box-shadow: 0 0 0 0 rgba(111, 208, 224, 0.5); }
  70% { box-shadow: 0 0 0 6px rgba(111, 208, 224, 0); }
  100% { box-shadow: 0 0 0 0 rgba(111, 208, 224, 0); }
}

/* ---------- 主导航 ---------- */
.nav-bar {
  height: var(--header-h);
}
.nav-inner {
  height: 100%;
  display: flex;
  align-items: center;
  gap: 32px;
}
.brand {
  display: inline-flex;
  align-items: center;
  flex-shrink: 0;
}

.nav-links {
  display: flex;
  align-items: center;
  gap: 30px;
  flex-shrink: 0;
}
.nav-link {
  position: relative;
  height: var(--header-h);
  display: inline-flex;
  align-items: center;
  font-size: 14.5px;
  font-weight: 600;
  color: var(--c-ink-2);
  transition: color 0.18s ease;
  white-space: nowrap;
}
.nav-link::after {
  content: '';
  position: absolute;
  left: 50%;
  bottom: 0;
  width: 20px;
  height: 2px;
  border-radius: 2px 2px 0 0;
  background: var(--c-primary);
  transform: translateX(-50%) scaleX(0);
  transition: transform 0.24s cubic-bezier(0.2, 0.7, 0.2, 1);
}
.nav-link:hover {
  color: var(--c-ink);
}
.nav-link.active {
  color: var(--c-ink);
  font-weight: 700;
}
.nav-link.active::after {
  transform: translateX(-50%) scaleX(1);
}

.nav-right {
  margin-left: auto;
  display: flex;
  align-items: center;
  gap: 6px;
  min-width: 0;
}

/* 搜索：胶囊输入，聚焦时展开 */
.nav-search {
  display: flex;
  align-items: center;
  gap: 8px;
  width: 216px;
  height: 40px;
  padding: 0 14px;
  margin-right: 6px;
  border-radius: var(--radius-pill);
  background: var(--c-fill-1);
  border: 1px solid transparent;
  transition: width 0.3s cubic-bezier(0.2, 0.7, 0.2, 1), background 0.2s ease, border-color 0.2s ease, box-shadow 0.2s ease;
}
.nav-search:focus-within {
  width: 272px;
  background: var(--c-surface-2);
  border-color: var(--c-primary);
  box-shadow: 0 0 0 4px var(--c-focus-ring);
}
.search-icon {
  color: var(--c-muted);
  font-size: 15px;
  flex-shrink: 0;
}
.nav-search input {
  flex: 1;
  min-width: 0;
  height: 100%;
  border: none;
  outline: none;
  background: transparent;
  font-size: 13px;
  color: var(--c-ink);
}
.nav-search input::placeholder {
  color: var(--c-faint);
}

.icon-action {
  display: inline-grid;
  place-items: center;
  width: 40px;
  height: 40px;
  border-radius: 50%;
  color: var(--c-ink-2);
  transition: background 0.18s ease, color 0.18s ease;
  flex-shrink: 0;
}
.icon-action:hover {
  background: var(--c-fill-1);
  color: var(--c-ink);
}
.icon-action :deep(.el-badge__content) {
  border: 2px solid var(--c-bg);
  background: var(--c-hot);
  color: var(--c-on-hot);
  font-weight: 700;
  font-size: 10px;
  height: 17px;
  line-height: 13px;
  padding: 0 4px;
  top: 2px;
  right: 4px;
}

.login-link {
  display: inline-flex;
  align-items: center;
  gap: 6px;
  height: 40px;
  padding: 0 16px;
  border-radius: var(--radius-pill);
  border: 1px solid var(--c-line-strong);
  background: transparent;
  font-size: 13.5px;
  font-weight: 700;
  color: var(--c-ink);
  transition: border-color 0.18s ease, color 0.18s ease, background 0.18s ease;
  white-space: nowrap;
  flex-shrink: 0;
}
.login-link:hover {
  border-color: var(--c-primary);
  color: var(--c-primary);
}

.user-chip {
  display: inline-flex;
  align-items: center;
  gap: 8px;
  height: 40px;
  padding: 0 12px 0 5px;
  margin-left: 2px;
  border-radius: var(--radius-pill);
  background: var(--c-fill-1);
  border: 1px solid transparent;
  cursor: pointer;
  outline: none;
  font-size: 13px;
  font-weight: 700;
  color: var(--c-ink);
  transition: border-color 0.18s ease, background 0.18s ease;
  flex-shrink: 0;
}
.user-chip:hover,
.user-chip:focus-visible {
  background: var(--c-surface-2);
  border-color: var(--c-line-strong);
}
.avatar {
  width: 30px;
  height: 30px;
  border-radius: 50%;
  object-fit: cover;
}
.nickname {
  max-width: 72px;
  overflow: hidden;
  text-overflow: ellipsis;
  white-space: nowrap;
}
.chip-arrow {
  font-size: 12px;
  color: var(--c-muted);
}

.nav-book {
  margin-left: 6px;
  height: 40px;
  padding: 0 20px;
  display: inline-flex;
  align-items: center;
  border-radius: var(--radius-pill);
  background: var(--c-primary);
  color: var(--c-on-primary);
  font-size: 13.5px;
  font-weight: 700;
  letter-spacing: 0.01em;
  white-space: nowrap;
  flex-shrink: 0;
  transition: background 0.18s ease, box-shadow 0.18s ease;
}
.nav-book:hover {
  background: var(--c-primary-strong);
  box-shadow: 0 8px 18px var(--c-primary-glow);
}

@media (max-width: 1240px) {
  .nav-inner { gap: 22px; }
  .nav-links { gap: 20px; }
  .nav-search { width: 176px; margin-right: 2px; }
  .nav-search:focus-within { width: 220px; }
  .hide-md { display: none; }
}
@media (max-width: 1040px) {
  .nav-links { display: none; }
  .announce-side { display: none; }
  .nav-search { width: 220px; }
  .nav-search:focus-within { width: 240px; }
}
@media (max-width: 760px) {
  .announce { height: 30px; }
  .announce-inner { height: 30px; font-size: 11.5px; }
  .nav-bar { height: 60px; }
  .nav-inner { gap: 10px; }
  .nav-right { gap: 2px; }
  .nav-search {
    width: auto;
    flex: 1;
    min-width: 0;
    height: 36px;
    padding: 0 11px;
    margin-right: 0;
  }
  .nav-search:focus-within { width: auto; }
  .nav-search input::placeholder { color: transparent; }
  .nav-book { display: none; }
  .icon-action { width: 36px; height: 36px; }
  .login-link { height: 36px; padding: 0 12px; }
  .login-link span { display: none; }
  .user-chip { padding: 0 5px; height: 36px; }
  .nickname, .chip-arrow { display: none; }
}
@media (max-width: 520px) {
  .brand :deep(.word small) { display: none; }
  .brand :deep(.mark) { width: 30px; height: 30px; }
  .brand :deep(.word strong) { font-size: 18px; }
  .announce-text .seg { display: none; }
}
</style>
