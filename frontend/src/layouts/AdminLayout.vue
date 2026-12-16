<template>
  <div class="admin-shell">
    <!-- 浅色侧边栏 -->
    <aside class="admin-side" :class="{ open: drawerOpen }">
      <router-link to="/admin/dashboard" class="side-brand" @click="drawerOpen = false">
        <span class="brand-mark">
          <svg viewBox="0 0 64 64" width="26" height="26" aria-hidden="true">
            <g fill="currentColor">
              <ellipse cx="20" cy="24" rx="6" ry="8" transform="rotate(-20 20 24)" />
              <ellipse cx="32" cy="17" rx="6" ry="8.5" />
              <ellipse cx="44" cy="24" rx="6" ry="8" transform="rotate(20 44 24)" />
              <path d="M32 28c-9 0-15 7-15 14 0 5 4 8 9 8 3 0 4-1.5 6-1.5s3 1.5 6 1.5c5 0 9-3 9-8 0-7-6-14-15-14z" />
            </g>
          </svg>
        </span>
        <span class="brand-text">
          <strong>友喵</strong>
          <small>运营后台</small>
        </span>
      </router-link>

      <nav class="side-nav" aria-label="管理端导航">
        <router-link
          v-for="item in navItems"
          :key="item.to"
          :to="item.to"
          class="side-item"
          :class="{ active: isActive(item.to) }"
          @click="drawerOpen = false"
        >
          <el-icon class="side-ico"><component :is="item.icon" /></el-icon>
          <span class="side-label">{{ item.label }}</span>
        </router-link>
      </nav>

      <div class="side-foot">
        <router-link to="/user/home" class="side-link" @click="drawerOpen = false">
          <el-icon><Shop /></el-icon>
          <span>返回商城</span>
        </router-link>
        <button type="button" class="side-link" @click="handleLogout">
          <el-icon><SwitchButton /></el-icon>
          <span>退出登录</span>
        </button>
      </div>
    </aside>

    <div v-if="drawerOpen" class="side-mask" @click="drawerOpen = false"></div>

    <!-- 右侧内容区 -->
    <div class="admin-main">
      <header class="admin-top">
        <button type="button" class="top-menu" aria-label="打开导航菜单" @click="drawerOpen = true">
          <el-icon :size="18"><Menu /></el-icon>
        </button>

        <div class="top-title">
          <span class="crumb-root">运营后台</span>
          <el-icon class="crumb-sep"><ArrowRight /></el-icon>
          <span class="crumb-cur">{{ pageTitle }}</span>
        </div>

        <div class="top-right">
          <div class="shop-switch" :class="{ off: shopOpen === false }">
            <span class="shop-dot"></span>
            <span class="shop-text">{{ shopLabel }}</span>
            <el-switch
              :model-value="shopOpen === true"
              :loading="shopPending"
              :disabled="shopOpen === null || shopPending"
              :before-change="beforeShopChange"
            />
          </div>

          <ThemeToggle />

          <el-dropdown trigger="click" @command="onCommand">
            <div class="admin-chip" tabindex="0">
              <span class="admin-avatar">{{ (adminStore.displayName || 'A').slice(0, 1) }}</span>
              <span class="admin-name">{{ adminStore.displayName }}</span>
              <el-icon class="chip-arrow"><ArrowDown /></el-icon>
            </div>
            <template #dropdown>
              <el-dropdown-menu>
                <el-dropdown-item command="home">返回商城首页</el-dropdown-item>
                <el-dropdown-item divided command="logout">退出登录</el-dropdown-item>
              </el-dropdown-menu>
            </template>
          </el-dropdown>
        </div>
      </header>

      <main class="admin-content">
        <router-view v-slot="{ Component }">
          <transition name="page" mode="out-in">
            <component :is="Component" :key="route.path" />
          </transition>
        </router-view>
      </main>
    </div>
  </div>
</template>

<script setup>
import { computed, onMounted, ref, watch } from 'vue'
import { useRoute, useRouter } from 'vue-router'
import { ElMessage, ElMessageBox } from 'element-plus'
import { useAdminStore } from '@/stores/admin'
import ThemeToggle from '@/components/ThemeToggle.vue'
import { getAdminShopStatus, setAdminShopStatus } from '@/api/admin'

const route = useRoute()
const router = useRouter()
const adminStore = useAdminStore()

const drawerOpen = ref(false)
const shopOpen = ref(null)
const shopPending = ref(false)

const navItems = [
  { to: '/admin/dashboard', label: '工作台', icon: 'Odometer' },
  { to: '/admin/orders', label: '订单管理', icon: 'List' },
  { to: '/admin/products', label: '商品管理', icon: 'Goods' },
  { to: '/admin/services', label: '护理套餐', icon: 'MagicStick' },
  { to: '/admin/categories', label: '分类管理', icon: 'CollectionTag' },
  { to: '/admin/users', label: '用户管理', icon: 'User' },
  { to: '/admin/employees', label: '员工管理', icon: 'Avatar' }
]

const pageTitle = computed(() => route.meta?.title || '运营后台')

const shopLabel = computed(() => {
  if (shopOpen.value === null) return '状态未知'
  return shopOpen.value ? '营业中' : '休息中'
})

const isActive = (to) => route.path === to || route.path.startsWith(`${to}/`)

async function loadShopStatus() {
  try {
    const status = await getAdminShopStatus()
    shopOpen.value = Number(status) === 1
  } catch (e) {
    shopOpen.value = null
  }
}

async function beforeShopChange() {
  if (shopOpen.value === null || shopPending.value) return false
  const next = shopOpen.value ? 0 : 1
  shopPending.value = true
  try {
    await setAdminShopStatus(next)
    shopOpen.value = next === 1
    ElMessage.success(next === 1 ? '已切换为营业中' : '已切换为休息中')
    return true
  } catch (e) {
    return false
  } finally {
    shopPending.value = false
  }
}

async function handleLogout() {
  try {
    await ElMessageBox.confirm('退出后需要重新登录才能进入运营后台，确定退出吗？', '退出登录', {
      confirmButtonText: '退出登录',
      cancelButtonText: '取消',
      type: 'warning'
    })
  } catch (e) {
    return
  }
  adminStore.logout()
  ElMessage.success('已退出登录')
  router.replace('/admin/login')
}

function onCommand(cmd) {
  if (cmd === 'home') {
    router.push('/user/home')
  } else if (cmd === 'logout') {
    handleLogout()
  }
}

watch(
  () => route.path,
  () => {
    drawerOpen.value = false
  }
)

onMounted(loadShopStatus)
</script>

<style scoped>
.admin-shell {
  min-height: 100vh;
  background: var(--c-bg);
  color: var(--c-ink);
}

/* ---------------- 侧边栏 ---------------- */
.admin-side {
  position: fixed;
  top: 0;
  left: 0;
  bottom: 0;
  width: var(--sidebar-w);
  z-index: 60;
  display: flex;
  flex-direction: column;
  padding: 16px 12px 14px;
  overflow-y: auto;
  background: var(--c-surface);
  border-right: 1px solid var(--c-line);
}
.admin-side::-webkit-scrollbar {
  width: 6px;
}
.admin-side::-webkit-scrollbar-thumb {
  background: var(--c-line-strong);
  border: none;
}

.side-brand {
  display: flex;
  align-items: center;
  gap: 9px;
  padding: 6px 10px 18px;
  color: var(--c-primary);
}
.brand-text {
  display: flex;
  align-items: baseline;
  gap: 7px;
  line-height: 1;
  min-width: 0;
}
.brand-text strong {
  font-size: 18px;
  font-weight: 800;
  letter-spacing: 0.02em;
  color: var(--c-ink);
}
.brand-text small {
  font-size: 11px;
  font-weight: 600;
  color: var(--c-muted);
  white-space: nowrap;
}

.side-nav {
  display: flex;
  flex-direction: column;
  gap: 2px;
}
.side-item {
  position: relative;
  display: flex;
  align-items: center;
  gap: 10px;
  height: 40px;
  padding: 0 12px;
  border-radius: var(--radius-sm);
  color: var(--c-ink-2);
  font-size: 14px;
  font-weight: 600;
  transition: background 0.16s ease, color 0.16s ease;
}
.side-item:hover {
  background: var(--c-bg-soft);
  color: var(--c-ink);
}
.side-item.active {
  background: var(--c-bg-soft);
  color: var(--c-ink);
  font-weight: 800;
}
.side-item.active::before {
  content: '';
  position: absolute;
  left: 0;
  top: 10px;
  bottom: 10px;
  width: 3px;
  border-radius: 0 3px 3px 0;
  background: var(--c-primary);
}
.side-ico {
  font-size: 17px;
  flex-shrink: 0;
  color: var(--c-muted);
}
.side-item.active .side-ico {
  color: var(--c-primary);
}
.side-label {
  flex: 1;
  white-space: nowrap;
  overflow: hidden;
  text-overflow: ellipsis;
}

.side-foot {
  margin-top: auto;
  padding-top: 12px;
  display: flex;
  flex-direction: column;
  gap: 2px;
  border-top: 1px solid var(--c-line);
}
.side-link {
  display: flex;
  align-items: center;
  gap: 10px;
  width: 100%;
  height: 38px;
  padding: 0 12px;
  border: none;
  border-radius: var(--radius-sm);
  background: transparent;
  color: var(--c-muted);
  font-size: 13px;
  font-weight: 600;
  font-family: inherit;
  cursor: pointer;
  text-align: left;
  transition: background 0.16s ease, color 0.16s ease;
}
.side-link .el-icon {
  font-size: 16px;
}
.side-link:hover {
  background: var(--c-bg-soft);
  color: var(--c-ink);
}
.side-mask {
  display: none;
}

/* ---------------- 主区域 ---------------- */
.admin-main {
  margin-left: var(--sidebar-w);
  min-height: 100vh;
  min-width: 0;
  display: flex;
  flex-direction: column;
}
.admin-top {
  position: sticky;
  top: 0;
  z-index: 40;
  display: flex;
  align-items: center;
  gap: 14px;
  height: 60px;
  padding: 0 32px;
  background: var(--c-header-bg);
  backdrop-filter: blur(14px);
  border-bottom: 1px solid var(--c-line);
}
.top-menu {
  display: none;
  width: 36px;
  height: 36px;
  border-radius: var(--radius-sm);
  border: 1px solid var(--c-line-strong);
  background: var(--c-surface);
  color: var(--c-ink);
  cursor: pointer;
  place-items: center;
  flex-shrink: 0;
}
.top-title {
  min-width: 0;
  flex: 1;
  display: flex;
  align-items: center;
  gap: 6px;
  font-size: 13px;
  color: var(--c-muted);
  white-space: nowrap;
  overflow: hidden;
}
.crumb-sep {
  font-size: 12px;
  color: var(--c-faint);
}
.crumb-cur {
  font-weight: 700;
  color: var(--c-ink);
  overflow: hidden;
  text-overflow: ellipsis;
}
.top-right {
  display: flex;
  align-items: center;
  gap: 10px;
  flex-shrink: 0;
}
.shop-switch {
  display: flex;
  align-items: center;
  gap: 8px;
  height: 36px;
  padding: 0 10px 0 12px;
  border-radius: var(--radius-sm);
  background: var(--c-surface);
  border: 1px solid var(--c-line);
}
.shop-switch .shop-dot {
  width: 7px;
  height: 7px;
  border-radius: 50%;
  background: var(--c-success);
  flex-shrink: 0;
}
.shop-switch.off .shop-dot {
  background: var(--c-faint);
}
.shop-text {
  font-size: 12.5px;
  font-weight: 700;
  color: var(--c-ink-2);
  white-space: nowrap;
}
.admin-chip {
  display: inline-flex;
  align-items: center;
  gap: 8px;
  height: 36px;
  padding: 0 10px 0 4px;
  border-radius: 999px;
  border: 1px solid var(--c-line);
  background: var(--c-surface);
  cursor: pointer;
  outline: none;
  transition: border-color 0.16s ease;
}
.admin-chip:hover,
.admin-chip:focus-visible {
  border-color: var(--c-ink);
}
.admin-avatar {
  width: 28px;
  height: 28px;
  border-radius: 50%;
  display: grid;
  place-items: center;
  background: var(--c-primary);
  color: var(--c-on-primary);
  font-size: 13px;
  font-weight: 800;
}
.admin-name {
  max-width: 96px;
  font-size: 13px;
  font-weight: 700;
  color: var(--c-ink);
  white-space: nowrap;
  overflow: hidden;
  text-overflow: ellipsis;
}
.chip-arrow {
  font-size: 12px;
  color: var(--c-muted);
}

.admin-content {
  flex: 1;
  width: 100%;
  max-width: 1440px;
  margin: 0 auto;
  padding: 28px 32px 56px;
}

@media (max-width: 1100px) {
  .admin-top {
    padding: 0 20px;
  }
  .admin-content {
    padding: 22px 20px 44px;
  }
}

@media (max-width: 900px) {
  .admin-side {
    width: 248px;
    transform: translateX(-105%);
    transition: transform 0.26s ease;
    box-shadow: var(--shadow-lg);
  }
  .admin-side.open {
    transform: translateX(0);
  }
  .side-mask {
    display: block;
    position: fixed;
    inset: 0;
    z-index: 55;
    background: rgba(8, 20, 31, 0.45);
  }
  .admin-main {
    margin-left: 0;
  }
  .top-menu {
    display: inline-grid;
  }
  .admin-top {
    height: 56px;
    padding: 0 16px;
    gap: 10px;
  }
  .top-title .crumb-root,
  .top-title .crumb-sep {
    display: none;
  }
  .admin-name {
    display: none;
  }
  .admin-chip {
    padding: 0 6px 0 4px;
  }
  .admin-content {
    padding: 18px 16px 36px;
  }
}

@media (max-width: 560px) {
  .shop-text {
    display: none;
  }
}
</style>
