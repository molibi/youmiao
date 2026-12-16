<template>
  <div class="services-page">
    <div class="page-container">
      <!-- 顶部标题区 -->
      <header class="page-head">
        <nav class="crumb">
          <router-link to="/user/home">首页</router-link>
          <el-icon><ArrowRight /></el-icon>
          <span>护理套餐</span>
        </nav>
        <h1>上门护理套餐</h1>
        <p>持证护理师带着消毒好的工具与洗护用品上门，一对一低应激护理。猫咪不用出门、不用面对陌生环境，在家就能完成一次安心洗护。</p>

        <ul class="head-facts">
          <li v-for="b in badges" :key="b">{{ b }}</li>
        </ul>

        <p class="shop-line">
          <i class="dot" :class="shopOpen ? 'on' : 'warn'"></i>
          {{ shopOpen ? '今日可约 · 上门时段 10:00 – 20:00' : '今日休息 · 可预约明日上门时段' }}
        </p>
      </header>

      <div class="layout">
        <!-- 左侧分类筛选 -->
        <aside class="sidebar">
          <h3 class="side-title">套餐分类</h3>
          <ul class="cat-list">
            <li>
              <button type="button" class="cat-btn" :class="{ active: activeCat === null }" @click="selectCategory(null)">
                <span>全部套餐</span>
                <em class="num">{{ setmeals.length }}</em>
              </button>
            </li>
            <li v-for="cat in categories" :key="cat.id">
              <button
                type="button"
                class="cat-btn"
                :class="{ active: activeCat === cat.id }"
                @click="selectCategory(cat.id)"
              >
                <span>{{ cat.name }}</span>
                <em class="num">{{ countOfCat(cat.id) }}</em>
              </button>
            </li>
          </ul>

          <div class="side-note">
            <strong>服务范围</strong>
            <p>广州天河及周边 5 公里，护理师自带全部洗护用品与消毒工具。</p>
            <span class="side-meta">上门护理 10:00 – 20:00</span>
          </div>
        </aside>

        <!-- 右侧套餐区 -->
        <main class="content">
          <div class="toolbar">
            <span class="result-count">
              共 <strong class="num">{{ filteredMeals.length }}</strong> 个可预约套餐
              <span v-if="activeCat !== null" class="result-tip">· {{ categoryNameOf(activeCat) }}</span>
            </span>
          </div>

          <!-- 加载骨架 -->
          <div v-if="loading" class="grid-skeleton" aria-hidden="true">
            <div v-for="n in 6" :key="n" class="sk-card">
              <span class="sk-img"></span>
              <span class="sk-line"></span>
              <span class="sk-line short"></span>
            </div>
          </div>

          <template v-else-if="filteredMeals.length">
            <!-- 本周推荐：细线信息条，非卡片 -->
            <section v-if="featured" class="quick-book">
              <div class="qb-main">
                <span class="section-eyebrow">本周推荐 · {{ categoryNameOf(featured.categoryId) }}</span>
                <h2>{{ featured.name }}</h2>
                <p class="qb-desc">{{ featured.description }}</p>
                <ul v-if="featuredItems.length" class="qb-items">
                  <li v-for="(it, idx) in featuredItems" :key="`${it.name}-${idx}`" class="pill pill-muted">
                    {{ it.name }}<template v-if="it.copies > 1"> ×{{ it.copies }}</template>
                  </li>
                </ul>
              </div>
              <div class="qb-side">
                <div class="price qb-price"><small>¥</small><strong>{{ yuan(featured.price) }}</strong><span>/ 次</span></div>
                <div class="qb-actions">
                  <button type="button" class="btn btn-primary" :disabled="booking" @click="bookNow(featured)">
                    {{ booking ? '预约中…' : '立即预约' }}
                  </button>
                  <router-link :to="`/user/service/${featured.id}`" class="btn btn-ghost">查看详情</router-link>
                </div>
                <span v-if="restMeals.length" class="qb-note">列表中另有 {{ restMeals.length }} 款套餐可对比</span>
              </div>
            </section>

            <div class="svc-grid">
              <ServiceCard v-for="m in filteredMeals" :key="m.id" :service="m" :items="itemMap[m.id] || []" />
            </div>
          </template>

          <div v-else class="empty-wrap">
            <EmptyState
              title="这个分类下还没有护理套餐"
              desc="换个分类看看，或者查看全部可预约的上门护理套餐。"
              image="/images/s-bubble-spa.jpg"
              action-text="查看全部套餐"
              @action="selectCategory(null)"
            />
          </div>
        </main>
      </div>

      <!-- 服务流程 -->
      <section class="section flow-section">
        <div class="section-head">
          <div>
            <span class="section-eyebrow">HOW IT WORKS</span>
            <h2 class="section-title">从下单到护理报告，只需<em>四步</em></h2>
          </div>
        </div>
        <ol class="flow-grid">
          <li v-for="s in flowSteps" :key="s.step" class="flow-step">
            <span class="flow-no num">{{ s.step }}</span>
            <strong>{{ s.title }}</strong>
            <p>{{ s.desc }}</p>
          </li>
        </ol>
      </section>

      <!-- 常见问题 -->
      <section class="section faq-section">
        <div class="faq-layout">
          <div class="faq-intro">
            <span class="section-eyebrow">FAQ</span>
            <h2 class="section-title">预约前，你可能<em>想知道</em></h2>
            <p class="section-sub">还有其他疑问？先看看下面的常见问题，或登录后在「我的订单」里查看预约进度。</p>
          </div>
          <div class="faq-list">
            <div v-for="(f, i) in faqs" :key="f.q" class="faq-item" :class="{ open: openFaq === i }">
              <button type="button" class="faq-q" :aria-expanded="openFaq === i" @click="toggleFaq(i)">
                <span>{{ f.q }}</span>
                <el-icon><ArrowDown /></el-icon>
              </button>
              <div v-show="openFaq === i" class="faq-a">{{ f.a }}</div>
            </div>
          </div>
        </div>
      </section>
    </div>
  </div>
</template>

<script setup>
import { computed, onMounted, ref, watch } from 'vue'
import { useRoute, useRouter } from 'vue-router'
import { ElMessage } from 'element-plus'
import { getCategories, getSetmeals, getSetmealItems, getShopStatus } from '@/api/user'
import { useUserStore } from '@/stores/user'
import { useCartStore } from '@/stores/cart'
import { yuan } from '@/utils/format'
import ServiceCard from '@/components/ServiceCard.vue'
import EmptyState from '@/components/EmptyState.vue'

const route = useRoute()
const router = useRouter()
const userStore = useUserStore()
const cartStore = useCartStore()

const loading = ref(true)
const categories = ref([])
const setmeals = ref([])
const itemMap = ref({})
const shopOpen = ref(true)
const booking = ref(false)
const openFaq = ref(0)

const badges = ['持证护理师', '全程低应激', '自带消毒工具', '服务后护理报告']

const flowSteps = [
  { step: '01', title: '在线预约选时间', desc: '选好套餐与上门时段，最早可预约 2 小时后。' },
  { step: '02', title: '护理师提前电话确认', desc: '下单后 30 分钟内致电确认地址、猫咪情况与注意事项。' },
  { step: '03', title: '上门一对一护理', desc: '自带消毒工具与耗材，全程低应激操作，可随时沟通。' },
  { step: '04', title: '护理完成生成报告', desc: '服务结束后推送护理报告，记录皮肤、耳眼与毛况。' }
]

const faqs = [
  {
    q: '上门护理需要准备什么？',
    a: '只需要准备一块 1–2 平米的空地、一个电源插座和猫咪平时熟悉的毛巾即可。洗护露、吹水机、指甲剪、洁耳液与消毒用品都由护理师自带；建议提前关好门窗，让猫咪待在熟悉的房间里，减少紧张。'
  },
  {
    q: '猫咪怕水，还能做洗护吗？',
    a: '可以。护理师会先花 5–10 分钟陪猫咪熟悉气味与手法，再根据它的状态调整水温、水流和冲洗节奏。如果猫咪特别抗拒，可以改为免洗泡沫或局部清洁，或者只做去浮毛、指甲、耳眼口腔等低应激项目，我们不会强行保定。'
  },
  {
    q: '如何改约或取消？',
    a: '服务开始前 2 小时，可在「我的订单」中联系客服免费改约一次或取消订单；如护理师已经出发，改约将顺延至下一个可约时段，不额外收取费用。'
  },
  {
    q: '上门服务的范围是哪里？',
    a: '目前覆盖广州天河区及周边 5 公里（珠江新城、天河北、员村、棠下、车陂等）。超出范围可先联系客服，我们会根据距离为您安排护理师或建议到店护理。'
  }
]

function parseCat(v) {
  const raw = Array.isArray(v) ? v[0] : v
  const n = Number(raw)
  return Number.isFinite(n) && n > 0 ? n : null
}

const activeCat = ref(parseCat(route.query.categoryId))

watch(
  () => route.query.categoryId,
  (val) => {
    activeCat.value = parseCat(val)
  }
)

const categoryNameMap = computed(() => {
  const map = {}
  categories.value.forEach((c) => {
    map[c.id] = c.name
  })
  return map
})
const categoryNameOf = (id) => categoryNameMap.value[id] || '上门护理'

const filteredMeals = computed(() => {
  if (activeCat.value === null) return setmeals.value
  return setmeals.value.filter((m) => m.categoryId === activeCat.value)
})

const featured = computed(() => {
  const list = filteredMeals.value
  return list.find((m) => m.id === 201) || list[0] || null
})

const featuredItems = computed(() => {
  if (!featured.value) return []
  return itemMap.value[featured.value.id] || []
})

const restMeals = computed(() => {
  const fid = featured.value?.id
  return filteredMeals.value.filter((m) => m.id !== fid)
})

const countOfCat = (id) => setmeals.value.filter((m) => m.categoryId === id).length

function selectCategory(id) {
  const query = id === null || id === undefined ? {} : { categoryId: String(id) }
  router.push({ path: '/user/services', query })
}

function toggleFaq(i) {
  openFaq.value = openFaq.value === i ? -1 : i
}

async function loadData() {
  loading.value = true
  try {
    const [cats, meals, status] = await Promise.all([
      getCategories(2).catch(() => []),
      getSetmeals().catch(() => []),
      getShopStatus().catch(() => 1)
    ])
    categories.value = (Array.isArray(cats) ? cats : [])
      .slice()
      .sort((a, b) => (Number(b.sort) || 0) - (Number(a.sort) || 0))
    setmeals.value = (Array.isArray(meals) ? meals : [])
      .slice()
      .sort((a, b) => Number(a.id) - Number(b.id))
    shopOpen.value = status === 1

    if (setmeals.value.length) {
      const results = await Promise.all(setmeals.value.map((m) => getSetmealItems(m.id).catch(() => [])))
      const map = {}
      setmeals.value.forEach((m, i) => {
        map[m.id] = Array.isArray(results[i]) ? results[i] : []
      })
      itemMap.value = map
    }
  } finally {
    loading.value = false
  }
}

async function bookNow(meal) {
  if (!meal || booking.value) return
  if (!userStore.isLogin) {
    ElMessage.warning('请先登录后再预约护理')
    router.push({ path: '/user/login', query: { redirect: route.fullPath } })
    return
  }
  booking.value = true
  try {
    await cartStore.add({ setmealId: meal.id }, 1)
    ElMessage.success(`已为您预留「${meal.name}」，请确认订单信息`)
    router.push('/user/checkout')
  } catch (e) {
    // 请求拦截器已统一提示
  } finally {
    booking.value = false
  }
}

onMounted(loadData)
</script>

<style scoped>
.services-page {
  padding-bottom: 24px;
}

/* ---------- 顶部 ---------- */
.head-facts {
  margin-top: 20px;
  display: flex;
  flex-wrap: wrap;
  gap: 8px 22px;
  font-size: 13px;
  font-weight: 600;
  color: var(--c-ink-2);
}
.head-facts li {
  display: inline-flex;
  align-items: center;
  gap: 8px;
}
.head-facts li::before {
  content: '';
  width: 4px;
  height: 4px;
  border-radius: 50%;
  background: var(--c-accent);
}
.shop-line {
  margin-top: 14px;
  display: inline-flex;
  align-items: center;
  gap: 8px;
  font-size: 13px;
  font-weight: 700;
  color: var(--c-ink-2);
}

/* ---------- 布局 ---------- */
.layout {
  display: grid;
  grid-template-columns: var(--sidebar-w) minmax(0, 1fr);
  gap: 48px;
  align-items: start;
  padding-top: 36px;
}
.sidebar {
  position: sticky;
  top: calc(var(--header-h) + 24px);
  min-width: 0;
}
.side-title {
  padding-bottom: 12px;
  border-bottom: 1px solid var(--c-line);
  font-size: 12px;
  font-weight: 700;
  letter-spacing: 0.14em;
  color: var(--c-muted);
}
.cat-list {
  margin-top: 8px;
}
.cat-btn {
  width: 100%;
  display: flex;
  align-items: center;
  justify-content: space-between;
  gap: 12px;
  padding: 11px 4px 11px 14px;
  border: none;
  border-left: 2px solid transparent;
  background: transparent;
  text-align: left;
  font-size: 14px;
  font-weight: 600;
  color: var(--c-ink-2);
  cursor: pointer;
  transition: color 0.16s ease, border-color 0.16s ease;
}
.cat-btn em {
  font-style: normal;
  font-size: 12px;
  font-weight: 600;
  color: var(--c-faint);
}
.cat-btn:hover {
  color: var(--c-ink);
}
.cat-btn.active {
  border-left-color: var(--c-primary);
  color: var(--c-primary);
  font-weight: 800;
}
.cat-btn.active em {
  color: var(--c-primary);
}
.side-note {
  margin-top: 28px;
  padding-top: 18px;
  border-top: 1px solid var(--c-line);
}
.side-note strong {
  display: block;
  font-size: 13px;
  font-weight: 800;
  color: var(--c-ink);
}
.side-note p {
  margin-top: 6px;
  font-size: 12.5px;
  line-height: 1.7;
  color: var(--c-muted);
}
.side-meta {
  display: block;
  margin-top: 10px;
  font-size: 12.5px;
  font-weight: 700;
  color: var(--c-ink-2);
}

.content {
  min-width: 0;
}
.toolbar {
  display: flex;
  align-items: center;
  justify-content: space-between;
  gap: 12px;
  padding-bottom: 14px;
  border-bottom: 1px solid var(--c-line);
  margin-bottom: 24px;
}
.result-count {
  font-size: 13px;
  color: var(--c-muted);
}
.result-count strong {
  font-size: 15px;
  font-weight: 800;
  color: var(--c-ink);
}
.result-tip {
  color: var(--c-ink-2);
  font-weight: 600;
}

/* ---------- 本周推荐（细线信息条） ---------- */
.quick-book {
  display: grid;
  grid-template-columns: minmax(0, 1fr) auto;
  gap: 32px;
  align-items: end;
  padding: 4px 0 24px;
  margin-bottom: 28px;
  border-bottom: 1px solid var(--c-line);
}
.qb-main {
  min-width: 0;
}
.qb-main h2 {
  margin-top: 10px;
  font-family: var(--font-display);
  font-size: 24px;
  font-weight: 800;
  line-height: 1.3;
  letter-spacing: -0.02em;
  color: var(--c-ink);
}
.qb-desc {
  margin-top: 8px;
  max-width: 56ch;
  font-size: 13.5px;
  line-height: 1.75;
  color: var(--c-ink-2);
}
.qb-items {
  margin-top: 14px;
  display: flex;
  flex-wrap: wrap;
  gap: 6px;
}
.qb-side {
  display: flex;
  flex-direction: column;
  align-items: flex-end;
  gap: 12px;
  flex-shrink: 0;
}
.qb-price strong {
  font-size: 32px;
  line-height: 1;
}
.qb-price span {
  margin-left: 4px;
  font-size: 12px;
  font-weight: 600;
  color: var(--c-muted);
}
.qb-actions {
  display: flex;
  gap: 10px;
  flex-wrap: wrap;
  justify-content: flex-end;
}
.qb-note {
  font-size: 12px;
  color: var(--c-muted);
}

/* ---------- 套餐网格 ---------- */
.svc-grid {
  display: grid;
  grid-template-columns: repeat(auto-fill, minmax(280px, 1fr));
  gap: 24px;
}

/* 骨架 */
.grid-skeleton {
  display: grid;
  grid-template-columns: repeat(auto-fill, minmax(280px, 1fr));
  gap: 24px;
}
.sk-card {
  display: flex;
  flex-direction: column;
  gap: 10px;
  padding-bottom: 20px;
  border: 1px solid var(--c-line);
  border-radius: var(--radius-lg);
  overflow: hidden;
}
.sk-img,
.sk-line {
  display: block;
  background: var(--c-bg-soft);
  animation: pulse 1.4s ease-in-out infinite;
}
.sk-img {
  aspect-ratio: 16 / 10;
}
.sk-line {
  height: 12px;
  margin: 0 20px;
  border-radius: var(--radius-xs);
}
.sk-line.short {
  width: 40%;
}
@keyframes pulse {
  0%,
  100% {
    opacity: 1;
  }
  50% {
    opacity: 0.45;
  }
}

.empty-wrap {
  border: 1px solid var(--c-line);
  border-radius: var(--radius-lg);
  background: var(--c-surface);
}

/* ---------- 服务流程 ---------- */
.flow-section {
  margin-top: 24px;
  border-top: 1px solid var(--c-line);
}
.flow-grid {
  display: grid;
  grid-template-columns: repeat(4, minmax(0, 1fr));
  gap: 0;
}
.flow-step {
  padding: 0 24px;
  border-left: 1px solid var(--c-line);
}
.flow-step:first-child {
  padding-left: 0;
  border-left: none;
}
.flow-no {
  display: block;
  font-family: var(--font-serif);
  font-size: 22px;
  font-weight: 700;
  line-height: 1;
  color: var(--c-faint);
}
.flow-step strong {
  display: block;
  margin-top: 14px;
  font-size: 15px;
  font-weight: 800;
  line-height: 1.45;
  color: var(--c-ink);
}
.flow-step p {
  margin-top: 6px;
  font-size: 12.5px;
  line-height: 1.7;
  color: var(--c-muted);
}

/* ---------- FAQ ---------- */
.faq-section {
  border-top: 1px solid var(--c-line);
}
.faq-layout {
  display: grid;
  grid-template-columns: minmax(0, 0.78fr) minmax(0, 1.22fr);
  gap: 56px;
  align-items: start;
}
.faq-list {
  min-width: 0;
  border-top: 1px solid var(--c-line);
}
.faq-item {
  border-bottom: 1px solid var(--c-line);
}
.faq-q {
  width: 100%;
  display: flex;
  align-items: center;
  justify-content: space-between;
  gap: 16px;
  padding: 18px 0;
  border: none;
  background: transparent;
  text-align: left;
  font-size: 15px;
  font-weight: 700;
  color: var(--c-ink);
  cursor: pointer;
  transition: color 0.18s ease;
}
.faq-q .el-icon {
  flex-shrink: 0;
  font-size: 14px;
  color: var(--c-faint);
  transition: transform 0.22s ease, color 0.18s ease;
}
.faq-q:hover {
  color: var(--c-primary-strong);
}
.faq-item.open .faq-q .el-icon {
  transform: rotate(180deg);
  color: var(--c-ink);
}
.faq-a {
  padding: 0 40px 20px 0;
  font-size: 13.5px;
  line-height: 1.85;
  color: var(--c-ink-2);
}

/* ---------- 响应式 ---------- */
@media (max-width: 1024px) {
  .layout {
    grid-template-columns: 1fr;
    gap: 24px;
    padding-top: 24px;
  }
  .sidebar {
    position: static;
  }
  .cat-list {
    display: flex;
    flex-wrap: wrap;
    gap: 4px 8px;
  }
  .cat-btn {
    width: auto;
    padding: 8px 12px;
    border-left: none;
    border-bottom: 2px solid transparent;
  }
  .cat-btn.active {
    border-bottom-color: var(--c-primary);
  }
  .side-note {
    display: none;
  }
  .flow-grid {
    grid-template-columns: repeat(2, minmax(0, 1fr));
    gap: 28px 0;
  }
  .flow-step:nth-child(3) {
    padding-left: 0;
    border-left: none;
  }
  .faq-layout {
    grid-template-columns: 1fr;
    gap: 20px;
  }
}
@media (max-width: 640px) {
  .quick-book {
    grid-template-columns: 1fr;
    gap: 18px;
    align-items: start;
  }
  .qb-side {
    align-items: flex-start;
  }
  .qb-actions {
    width: 100%;
    justify-content: flex-start;
  }
  .qb-actions .btn {
    flex: 1;
  }
  .flow-grid {
    grid-template-columns: 1fr;
  }
  .flow-step {
    padding: 0;
    border-left: none;
    border-top: 1px solid var(--c-line);
    padding-top: 18px;
  }
  .flow-step:first-child {
    border-top: none;
    padding-top: 0;
  }
  .svc-grid,
  .grid-skeleton {
    grid-template-columns: 1fr;
    gap: 16px;
  }
  .faq-a {
    padding-right: 0;
  }
}
</style>
