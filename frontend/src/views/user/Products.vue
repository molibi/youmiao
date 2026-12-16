<template>
  <div class="products-page">
    <div class="page-container">
      <header class="page-head">
        <nav class="crumb">
          <router-link to="/user/home">首页</router-link>
          <el-icon><ArrowRight /></el-icon>
          <span>宠物好物</span>
        </nav>
        <h1>宠物好物</h1>
        <p>主粮、零食、清洁、洗护与出行好物，每一件都经过友喵团队与护理师的挑选和试用。</p>
        <div v-if="keyword" class="search-note">
          <span>搜索 “<strong>{{ keyword }}</strong>” 的结果</span>
          <button type="button" class="clear-search" @click="clearKeyword">
            <el-icon><Close /></el-icon>
            清除搜索
          </button>
        </div>
      </header>

      <div class="layout">
        <!-- 左侧分类栏：纯文字 + 计数 -->
        <aside class="sidebar">
          <h3 class="side-title">好物分类</h3>
          <ul class="cat-list">
            <li>
              <button
                type="button"
                class="cat-btn"
                :class="{ active: activeCategoryId === null }"
                @click="selectCategory(null)"
              >
                <span>全部好物</span>
                <em class="num">{{ dishes.length }}</em>
              </button>
            </li>
            <li v-for="cat in categories" :key="cat.id">
              <button
                type="button"
                class="cat-btn"
                :class="{ active: activeCategoryId === cat.id }"
                @click="selectCategory(cat.id)"
              >
                <span>{{ cat.name }}</span>
                <em class="num">{{ categoryCount[cat.id] || 0 }}</em>
              </button>
            </li>
          </ul>

          <router-link to="/user/services" class="side-note">
            <span class="side-eyebrow">YOUMIAO CARE</span>
            <strong>不知道选什么？试试上门护理套餐</strong>
            <p>持证护理师带工具上门，猫咪在家就能做 SPA。</p>
            <span class="side-link">查看护理套餐 <el-icon><ArrowRight /></el-icon></span>
          </router-link>
        </aside>

        <!-- 右侧商品区 -->
        <main class="content">
          <div class="toolbar">
            <div class="quick-pills">
              <button
                type="button"
                class="q-pill"
                :class="{ active: activeCategoryId === null }"
                @click="selectCategory(null)"
              >
                全部
              </button>
              <button
                v-for="cat in categories"
                :key="cat.id"
                type="button"
                class="q-pill"
                :class="{ active: activeCategoryId === cat.id }"
                @click="selectCategory(cat.id)"
              >
                {{ cat.name }}
              </button>
            </div>

            <div class="result-count">
              共 <strong class="num">{{ filtered.length }}</strong> 件
              <span class="result-total num">/ 全部 {{ dishes.length }} 件</span>
              <span v-if="isFiltered" class="result-tip">· 已按条件筛选</span>
            </div>

            <div class="sort-group" role="group" aria-label="排序方式">
              <button
                v-for="opt in sortOptions"
                :key="opt.value"
                type="button"
                class="sort-btn"
                :class="{ active: sort === opt.value }"
                @click="sort = opt.value"
              >
                {{ opt.label }}
              </button>
            </div>
          </div>

          <div v-if="loading" class="grid-skeleton" aria-hidden="true">
            <div v-for="n in 9" :key="n" class="sk-card">
              <span class="sk-img"></span>
              <span class="sk-line"></span>
              <span class="sk-line short"></span>
            </div>
          </div>

          <template v-else>
            <div v-if="filtered.length" class="product-grid">
              <ProductCard v-for="p in filtered" :key="p.id" :product="p" @add="handleAdd" />
            </div>

            <div v-else class="empty-wrap">
              <EmptyState
                title="没有找到相关商品"
                :desc="emptyDesc"
                image="/images/p-cat-bed.jpg"
                action-text="查看全部好物"
                @action="resetAll"
              />
            </div>
          </template>
        </main>
      </div>
    </div>

    <SpecDialog v-model="specVisible" :product="specProduct" />
  </div>
</template>

<script setup>
import { computed, onMounted, ref, watch } from 'vue'
import { useRoute, useRouter } from 'vue-router'
import { ElMessage } from 'element-plus'
import { getCategories, getDishes } from '@/api/user'
import { useUserStore } from '@/stores/user'
import { useCartStore } from '@/stores/cart'
import { parseFlavorGroups } from '@/utils/format'
import ProductCard from '@/components/ProductCard.vue'
import SpecDialog from '@/components/SpecDialog.vue'
import EmptyState from '@/components/EmptyState.vue'

const route = useRoute()
const router = useRouter()
const userStore = useUserStore()
const cartStore = useCartStore()

const loading = ref(true)
const categories = ref([])
const dishes = ref([])
const sort = ref('default')
const specVisible = ref(false)
const specProduct = ref(null)

const sortOptions = [
  { label: '综合推荐', value: 'default' },
  { label: '价格从低到高', value: 'priceAsc' },
  { label: '价格从高到低', value: 'priceDesc' }
]

const activeCategoryId = computed(() => {
  const raw = Array.isArray(route.query.categoryId) ? route.query.categoryId[0] : route.query.categoryId
  const n = Number(raw)
  return Number.isFinite(n) && n > 0 ? n : null
})

const keyword = computed(() => {
  const raw = Array.isArray(route.query.keyword) ? route.query.keyword[0] : route.query.keyword
  return typeof raw === 'string' ? raw.trim() : ''
})

const isFiltered = computed(() => activeCategoryId.value !== null || !!keyword.value)

const categoryCount = computed(() => {
  const map = {}
  dishes.value.forEach((d) => {
    map[d.categoryId] = (map[d.categoryId] || 0) + 1
  })
  return map
})

const filtered = computed(() => {
  let list = dishes.value.slice()
  if (activeCategoryId.value !== null) {
    list = list.filter((d) => d.categoryId === activeCategoryId.value)
  }
  if (keyword.value) {
    const kw = keyword.value.toLowerCase()
    list = list.filter((d) => {
      const name = String(d.name || '').toLowerCase()
      const desc = String(d.description || '').toLowerCase()
      return name.includes(kw) || desc.includes(kw)
    })
  }
  if (sort.value === 'priceAsc') {
    list.sort((a, b) => Number(a.price || 0) - Number(b.price || 0) || Number(a.id) - Number(b.id))
  } else if (sort.value === 'priceDesc') {
    list.sort((a, b) => Number(b.price || 0) - Number(a.price || 0) || Number(a.id) - Number(b.id))
  } else {
    list.sort((a, b) => Number(a.id) - Number(b.id))
  }
  return list
})

const emptyDesc = computed(() => {
  if (keyword.value) return `没有与 “${keyword.value}” 匹配的好物，换个关键词，或者看看全部商品吧。`
  return '这个分类下暂时没有上架的商品，去其他分类逛逛吧。'
})

// 路由 query 变化时同步状态
watch(
  () => [route.query.categoryId, route.query.keyword],
  () => {
    sort.value = 'default'
  }
)

function selectCategory(id) {
  const query = {}
  if (keyword.value) query.keyword = keyword.value
  if (id !== null && id !== undefined) query.categoryId = String(id)
  router.push({ path: '/user/products', query })
}

function clearKeyword() {
  const query = {}
  if (activeCategoryId.value !== null) query.categoryId = String(activeCategoryId.value)
  router.push({ path: '/user/products', query })
}

function resetAll() {
  router.push({ path: '/user/products' })
}

async function loadData() {
  loading.value = true
  try {
    const [cats, dishList] = await Promise.all([
      getCategories(1).catch(() => []),
      getDishes().catch(() => [])
    ])
    categories.value = (Array.isArray(cats) ? cats : [])
      .slice()
      .sort((a, b) => (Number(b.sort) || 0) - (Number(a.sort) || 0))
    dishes.value = (Array.isArray(dishList) ? dishList : [])
      .slice()
      .sort((a, b) => Number(a.id) - Number(b.id))
  } finally {
    loading.value = false
  }
}

function requireLogin() {
  if (userStore.isLogin) return true
  ElMessage.warning('请先登录后再加入购物车')
  router.push({ path: '/user/login', query: { redirect: route.fullPath } })
  return false
}

async function addDirect(product) {
  try {
    await cartStore.add({ dishId: product.id }, 1)
    ElMessage.success(`已将 ${product.name} 加入购物车`)
  } catch (e) {
    // 请求拦截器已统一提示
  }
}

function handleAdd(product) {
  if (!product) return
  if (!requireLogin()) return
  if (parseFlavorGroups(product.flavors).length > 0) {
    specProduct.value = product
    specVisible.value = true
    return
  }
  addDirect(product)
}

onMounted(loadData)
</script>

<style scoped>
.products-page {
  padding-bottom: 72px;
}

/* ---------- 顶部标题区 ---------- */
.page-head .crumb .el-icon {
  font-size: 11px;
}
.search-note {
  margin-top: 18px;
  display: inline-flex;
  align-items: center;
  flex-wrap: wrap;
  gap: 12px;
  padding: 8px 8px 8px 14px;
  border-radius: var(--radius-sm);
  background: var(--c-surface);
  border: 1px solid var(--c-line-strong);
  font-size: 13.5px;
  color: var(--c-ink-2);
}
.search-note strong {
  color: var(--c-ink);
  font-weight: 800;
}
.clear-search {
  display: inline-flex;
  align-items: center;
  gap: 4px;
  height: 28px;
  padding: 0 10px;
  border: 1px solid var(--c-line-strong);
  border-radius: var(--radius-xs);
  background: var(--c-surface);
  color: var(--c-ink);
  font-size: 12.5px;
  font-weight: 700;
  cursor: pointer;
  transition: border-color 0.18s ease, color 0.18s ease;
}
.clear-search:hover {
  border-color: var(--c-ink);
  color: var(--c-primary);
}

/* ---------- 两栏布局 ---------- */
.layout {
  display: grid;
  grid-template-columns: var(--sidebar-w) minmax(0, 1fr);
  gap: 48px;
  align-items: start;
  padding-top: 36px;
}

/* ---------- 侧栏 ---------- */
.sidebar {
  position: sticky;
  top: calc(var(--header-h) + 24px);
  min-width: 0;
}
.side-title {
  padding-bottom: 12px;
  border-bottom: 1px solid var(--c-line);
  font-size: 11.5px;
  font-weight: 700;
  letter-spacing: 0.18em;
  text-transform: uppercase;
  color: var(--c-muted);
}
.cat-list {
  display: flex;
  flex-direction: column;
}
.cat-btn {
  position: relative;
  width: 100%;
  display: flex;
  align-items: center;
  justify-content: space-between;
  gap: 10px;
  height: 42px;
  padding: 0 4px 0 14px;
  border: none;
  background: transparent;
  font-size: 14px;
  font-weight: 500;
  color: var(--c-ink-2);
  text-align: left;
  cursor: pointer;
  transition: color 0.16s ease;
}
.cat-btn::before {
  content: '';
  position: absolute;
  left: 0;
  top: 11px;
  bottom: 11px;
  width: 2px;
  background: transparent;
  transition: background 0.16s ease;
}
.cat-btn span {
  min-width: 0;
  white-space: nowrap;
  overflow: hidden;
  text-overflow: ellipsis;
}
.cat-btn em {
  flex-shrink: 0;
  font-style: normal;
  font-size: 12px;
  font-weight: 600;
  color: var(--c-faint);
  transition: color 0.16s ease;
}
.cat-btn:hover {
  color: var(--c-ink);
}
.cat-btn.active {
  color: var(--c-primary);
  font-weight: 800;
}
.cat-btn.active::before {
  background: var(--c-primary);
}
.cat-btn.active em {
  color: var(--c-primary);
}

.side-note {
  display: block;
  margin-top: 28px;
  padding-top: 20px;
  border-top: 1px solid var(--c-line);
}
.side-eyebrow {
  display: block;
  font-size: 11px;
  font-weight: 700;
  letter-spacing: 0.18em;
  color: var(--c-accent);
}
.side-note strong {
  display: block;
  margin-top: 8px;
  font-size: 15px;
  font-weight: 800;
  line-height: 1.5;
  color: var(--c-ink);
}
.side-note p {
  margin-top: 6px;
  font-size: 12.5px;
  line-height: 1.7;
  color: var(--c-muted);
}
.side-link {
  margin-top: 10px;
  display: inline-flex;
  align-items: center;
  gap: 4px;
  font-size: 12.5px;
  font-weight: 700;
  color: var(--c-ink);
  padding-bottom: 2px;
  border-bottom: 1px solid var(--c-line-strong);
  transition: color 0.18s ease, border-color 0.18s ease;
}
.side-note:hover .side-link {
  color: var(--c-primary);
  border-color: var(--c-primary);
}

/* ---------- 内容区 ---------- */
.content {
  min-width: 0;
}
.toolbar {
  display: flex;
  align-items: center;
  justify-content: space-between;
  gap: 16px;
  flex-wrap: wrap;
  padding-bottom: 16px;
  margin-bottom: 24px;
  border-bottom: 1px solid var(--c-line);
}
.quick-pills {
  display: none;
}
.result-count {
  font-size: 13px;
  color: var(--c-muted);
}
.result-count strong {
  color: var(--c-ink);
  font-weight: 800;
}
.result-total {
  margin-left: 4px;
  color: var(--c-faint);
}
.result-tip {
  margin-left: 6px;
  color: var(--c-ink-2);
  font-weight: 600;
}
.sort-group {
  margin-left: auto;
  display: inline-flex;
  align-items: center;
  gap: 4px;
}
.sort-btn {
  height: 32px;
  padding: 0 12px;
  border: 1px solid var(--c-line-strong);
  border-radius: var(--radius-sm);
  background: var(--c-surface);
  font-size: 12.5px;
  font-weight: 600;
  color: var(--c-ink-2);
  white-space: nowrap;
  cursor: pointer;
  transition: border-color 0.16s ease, color 0.16s ease, background 0.16s ease;
}
.sort-btn:hover {
  border-color: var(--c-ink);
  color: var(--c-ink);
}
.sort-btn.active {
  border-color: var(--c-ink);
  background: var(--c-primary);
  color: var(--c-on-primary);
}

.product-grid {
  display: grid;
  grid-template-columns: repeat(auto-fill, minmax(220px, 1fr));
  gap: 20px;
}

.empty-wrap {
  background: var(--c-surface);
  border: 1px solid var(--c-line);
  border-radius: var(--radius-lg);
  padding: 12px 0;
}

.grid-skeleton {
  display: grid;
  grid-template-columns: repeat(auto-fill, minmax(220px, 1fr));
  gap: 20px;
}
.sk-card {
  padding-bottom: 18px;
  background: var(--c-surface);
  border: 1px solid var(--c-line);
  border-radius: var(--radius-lg);
  overflow: hidden;
}
.sk-img {
  display: block;
  aspect-ratio: 1 / 1;
  background: var(--c-bg-soft);
}
.sk-line {
  display: block;
  height: 12px;
  width: 68%;
  margin: 16px 16px 0;
  border-radius: var(--radius-xs);
  background: var(--c-bg-soft);
}
.sk-line.short {
  width: 42%;
  margin-top: 10px;
}

/* ---------- 响应式 ---------- */
@media (max-width: 960px) {
  .layout {
    grid-template-columns: minmax(0, 1fr);
    gap: 20px;
    padding-top: 24px;
  }
  .sidebar {
    display: none;
  }
  .toolbar {
    flex-direction: column;
    align-items: stretch;
    gap: 12px;
  }
  .quick-pills {
    display: flex;
    gap: 8px;
    width: 100%;
    max-width: 100%;
    min-width: 0;
    overflow-x: auto;
    padding-bottom: 2px;
    scrollbar-width: none;
    -webkit-overflow-scrolling: touch;
  }
  .quick-pills::-webkit-scrollbar {
    display: none;
  }
  .q-pill {
    flex-shrink: 0;
    height: 34px;
    padding: 0 14px;
    border-radius: var(--radius-sm);
    border: 1px solid var(--c-line-strong);
    background: var(--c-surface);
    font-size: 13px;
    font-weight: 600;
    color: var(--c-ink-2);
    white-space: nowrap;
    cursor: pointer;
    transition: border-color 0.16s ease, color 0.16s ease, background 0.16s ease;
  }
  .q-pill.active {
    border-color: var(--c-ink);
    background: var(--c-primary);
    color: var(--c-on-primary);
  }
  .sort-group {
    margin-left: 0;
    align-self: flex-start;
    width: 100%;
    max-width: 100%;
    min-width: 0;
    overflow-x: auto;
  }
}
@media (max-width: 640px) {
  .products-page {
    padding-bottom: 48px;
  }
  .sort-btn {
    padding: 0 10px;
    font-size: 12px;
  }
  .product-grid,
  .grid-skeleton {
    grid-template-columns: repeat(2, minmax(0, 1fr));
    gap: 12px;
  }
}
@media (max-width: 360px) {
  .product-grid,
  .grid-skeleton {
    grid-template-columns: 1fr;
  }
}
</style>
