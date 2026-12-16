<template>
  <div class="sd-page">
    <div class="page-container">
      <!-- 加载中 -->
      <div v-if="loading" class="loading-panel">
        <span class="spinner"></span>
        <p>正在准备护理套餐详情…</p>
      </div>

      <!-- 失败 / 不存在 -->
      <div v-else-if="failed || !detail" class="fail-wrap">
        <EmptyState
          title="没有找到这个护理套餐"
          desc="它可能已下架或暂时不可预约，去看看其他上门护理套餐吧。"
          image="/images/s-bubble-spa.jpg"
          action-text="查看全部护理套餐"
          @action="router.push('/user/services')"
        />
      </div>

      <template v-else>
        <!-- 顶部标题区 -->
        <header class="page-head">
          <nav class="crumb">
            <router-link to="/user/home">首页</router-link>
            <el-icon><ArrowRight /></el-icon>
            <router-link to="/user/services">护理套餐</router-link>
            <el-icon><ArrowRight /></el-icon>
            <router-link :to="{ path: '/user/services', query: { categoryId: detail.categoryId } }">{{ categoryName }}</router-link>
            <el-icon><ArrowRight /></el-icon>
            <span class="crumb-cur">{{ detail.name }}</span>
          </nav>
          <h1>{{ detail.name }}</h1>
          <p>{{ detail.description }}</p>
          <div class="head-meta">
            <span class="pill pill-accent">上门护理</span>
            <span class="meta-item"><i class="dot on"></i>今日可约</span>
            <span class="meta-item">含 {{ items.length }} 项护理</span>
            <span class="meta-item">约 60–90 分钟</span>
          </div>
        </header>

        <!-- 主区：左图右信息 -->
        <section class="main-grid">
          <div class="left-col">
            <div class="hero-photo">
              <img :src="detail.image || '/images/svc-ragdoll-spa.jpg'" :alt="detail.name" />
            </div>

            <ul class="assure-list">
              <li><el-icon><CircleCheckFilled /></el-icon>持证护理师一对一上门</li>
              <li><el-icon><CircleCheckFilled /></el-icon>服务不满意免费重做</li>
              <li><el-icon><CircleCheckFilled /></el-icon>全程保险</li>
              <li><el-icon><CircleCheckFilled /></el-icon>无隐形消费</li>
            </ul>
          </div>

          <div class="right-col">
            <div class="buy-panel">
              <div class="price-row">
                <div class="price"><small>¥</small><strong>{{ yuan(detail.price) }}</strong><span>/ 次</span></div>
                <span class="price-note">护理师自带全部洗护用品与消毒工具</span>
              </div>

              <div class="include-block">
                <div class="block-head">
                  <strong>套餐包含</strong>
                  <span>共 {{ items.length }} 项，均由护理师上门完成</span>
                </div>
                <ol v-if="items.length" class="include-list">
                  <li v-for="(it, idx) in items" :key="`${it.name}-${idx}`">
                    <span class="inc-no num">{{ String(idx + 1).padStart(2, '0') }}</span>
                    <div class="inc-info">
                      <strong>{{ it.name }}</strong>
                      <p>{{ it.description || '护理师将按标准流程为猫咪完成该项护理。' }}</p>
                    </div>
                    <span class="inc-copies num">×{{ it.copies || 1 }}</span>
                  </li>
                </ol>
                <p v-else class="include-empty">套餐项目以护理师上门确认为准，如有疑问可先咨询客服。</p>
              </div>

              <div class="qty-row">
                <span class="qty-label">预约数量</span>
                <QuantityStepper v-model="qty" :max="10" />
                <span class="qty-tip">多只猫咪可预约多份，护理师会依次完成护理。</span>
              </div>

              <div class="actions">
                <button type="button" class="btn btn-primary btn-lg act-btn" :disabled="adding || buying" @click="bookNow">
                  {{ buying ? '预约中…' : '立即预约' }}
                </button>
                <button type="button" class="btn btn-ghost btn-lg act-btn" :disabled="adding || buying" @click="addToCart">
                  <el-icon><ShoppingCart /></el-icon>
                  {{ adding ? '加入中…' : '加入购物车' }}
                </button>
              </div>

              <p class="order-tip">
                <el-icon><Phone /></el-icon>
                下单后护理师会在 30 分钟内电话与您确认上门时间
              </p>
            </div>
          </div>
        </section>

        <!-- 服务流程 -->
        <section class="section flow-section">
          <div class="section-head">
            <div>
              <span class="section-eyebrow">SERVICE FLOW</span>
              <h2 class="section-title">一次上门护理的<em>四个步骤</em></h2>
            </div>
          </div>
          <ol class="flow-grid">
            <li v-for="s in careFlow" :key="s.no" class="flow-step">
              <span class="flow-no num">{{ s.no }}</span>
              <strong>{{ s.title }}</strong>
              <p>{{ s.desc }}</p>
            </li>
          </ol>
        </section>

        <!-- 预约须知 -->
        <section class="section notice-section">
          <div class="notice-layout">
            <div class="notice-intro">
              <span class="section-eyebrow">BEFORE YOU BOOK</span>
              <h2 class="section-title">预约<em>须知</em></h2>
              <p class="section-sub">第一次预约？护理师会在电话里先了解猫咪的性格、毛况与过敏史，再调整护理方式。</p>
            </div>
            <ul class="notice-list">
              <li>
                <span class="n-title">提前预约</span>
                <span class="n-desc">可提前 2 小时预约，最早当天上门</span>
              </li>
              <li>
                <span class="n-title">免费改约</span>
                <span class="n-desc">每单可免费改约一次，联系客服即可</span>
              </li>
              <li>
                <span class="n-title">服务范围</span>
                <span class="n-desc">广州天河及周边 5km，超出范围请先咨询</span>
              </li>
              <li>
                <span class="n-title">工具自带</span>
                <span class="n-desc">洗护用品、工具与消毒用品均由护理师自带</span>
              </li>
            </ul>
          </div>
        </section>

        <!-- 更多护理套餐 -->
        <section v-if="recommend.length" class="section more-section">
          <div class="section-head">
            <div>
              <span class="section-eyebrow">MORE CARE</span>
              <h2 class="section-title">更多<em>护理套餐</em></h2>
              <p class="section-sub">不同毛况、年龄的猫咪适合的护理不一样，护理师也可以帮你一起挑选。</p>
            </div>
            <router-link to="/user/services" class="head-link">
              全部护理套餐
              <el-icon><ArrowRight /></el-icon>
            </router-link>
          </div>
          <div class="rec-grid">
            <ServiceCard v-for="m in recommend" :key="m.id" :service="m" :items="recItems[m.id] || []" />
          </div>
        </section>
      </template>
    </div>
  </div>
</template>

<script setup>
import { computed, onMounted, ref } from 'vue'
import { useRoute, useRouter } from 'vue-router'
import { ElMessage } from 'element-plus'
import { getSetmeal, getSetmealItems, getSetmeals, getCategories } from '@/api/user'
import { useUserStore } from '@/stores/user'
import { useCartStore } from '@/stores/cart'
import { yuan } from '@/utils/format'
import ServiceCard from '@/components/ServiceCard.vue'
import QuantityStepper from '@/components/QuantityStepper.vue'
import EmptyState from '@/components/EmptyState.vue'

const route = useRoute()
const router = useRouter()
const userStore = useUserStore()
const cartStore = useCartStore()

const loading = ref(true)
const failed = ref(false)
const detail = ref(null)
const items = ref([])
const categoryName = ref('上门护理')
const recommend = ref([])
const recItems = ref({})
const qty = ref(1)
const adding = ref(false)
const buying = ref(false)

const careFlow = [
  { no: '01', title: '预约确认', desc: '下单后 30 分钟内，护理师电话与您确认上门时间与猫咪情况。' },
  { no: '02', title: '上门准备', desc: '护理师自带消毒后的工具与耗材，进门前后完成手部与工具消毒。' },
  { no: '03', title: '一对一护理', desc: '按套餐项目逐项护理，全程观察猫咪情绪，低应激、不强行保定。' },
  { no: '04', title: '护理报告', desc: '服务完成后生成护理报告，记录皮肤、耳眼、指甲与毛况并给出居家建议。' }
]

const canBook = computed(() => !!detail.value && !adding.value && !buying.value)
const payloadId = computed(() => (detail.value ? Number(detail.value.id) : null))

async function loadData() {
  loading.value = true
  failed.value = false
  try {
    const id = route.params.id
    const [vo, itemList, meals, cats] = await Promise.all([
      getSetmeal(id).catch(() => null),
      getSetmealItems(id).catch(() => []),
      getSetmeals().catch(() => []),
      getCategories(2).catch(() => [])
    ])
    if (!vo) {
      failed.value = true
      detail.value = null
      return
    }

    detail.value = vo

    const list = Array.isArray(itemList) ? itemList : []
    if (list.length) {
      items.value = list
    } else {
      items.value = (vo.setmealDishes || []).map((d) => ({
        name: d.name,
        copies: d.copies,
        image: '',
        description: ''
      }))
    }

    const catList = Array.isArray(cats) ? cats : []
    const matched = catList.find((c) => c.id === vo.categoryId)
    categoryName.value = vo.categoryName || matched?.name || '上门护理'

    const others = (Array.isArray(meals) ? meals : [])
      .filter((m) => m.id !== vo.id)
      .slice()
      .sort((a, b) => Number(a.id) - Number(b.id))
      .slice(0, 3)
    recommend.value = others

    if (others.length) {
      const res = await Promise.all(others.map((m) => getSetmealItems(m.id).catch(() => [])))
      const map = {}
      others.forEach((m, i) => {
        map[m.id] = Array.isArray(res[i]) ? res[i] : []
      })
      recItems.value = map
    }
  } finally {
    loading.value = false
  }
}

function requireLogin() {
  if (userStore.isLogin) return true
  ElMessage.warning('请先登录后再预约护理')
  router.push({ path: '/user/login', query: { redirect: route.fullPath } })
  return false
}

async function addToCart() {
  if (!canBook.value || payloadId.value === null) return
  if (!requireLogin()) return
  adding.value = true
  try {
    await cartStore.add({ setmealId: payloadId.value }, qty.value)
    ElMessage.success(`已将「${detail.value.name}」×${qty.value} 加入购物车`)
  } catch (e) {
    // 请求拦截器已统一提示
  } finally {
    adding.value = false
  }
}

async function bookNow() {
  if (!canBook.value || payloadId.value === null) return
  if (!requireLogin()) return
  buying.value = true
  try {
    await cartStore.add({ setmealId: payloadId.value }, qty.value)
    ElMessage.success('已为您预留上门时段，请确认订单信息')
    router.push('/user/checkout')
  } catch (e) {
    // 请求拦截器已统一提示
  } finally {
    buying.value = false
  }
}

onMounted(loadData)
</script>

<style scoped>
.sd-page {
  padding-bottom: 24px;
}

/* ---------- 加载 / 失败 ---------- */
.loading-panel {
  min-height: 420px;
  display: flex;
  flex-direction: column;
  align-items: center;
  justify-content: center;
  gap: 14px;
  color: var(--c-muted);
  font-size: 13.5px;
}
.spinner {
  width: 30px;
  height: 30px;
  border-radius: 50%;
  border: 2px solid var(--c-line-strong);
  border-top-color: var(--c-ink);
  animation: spin 0.8s linear infinite;
}
@keyframes spin {
  to {
    transform: rotate(360deg);
  }
}
.fail-wrap {
  margin-top: 32px;
  border: 1px solid var(--c-line);
  border-radius: var(--radius-lg);
  background: var(--c-surface);
}

/* ---------- 顶部 ---------- */
.crumb-cur {
  color: var(--c-ink);
  font-weight: 700;
  max-width: 100%;
  overflow: hidden;
  text-overflow: ellipsis;
  white-space: nowrap;
}
.head-meta {
  margin-top: 18px;
  display: flex;
  flex-wrap: wrap;
  align-items: center;
  gap: 8px 18px;
  font-size: 12.5px;
  font-weight: 600;
  color: var(--c-ink-2);
}
.meta-item {
  display: inline-flex;
  align-items: center;
  gap: 6px;
}

/* ---------- 主区 ---------- */
.main-grid {
  display: grid;
  grid-template-columns: minmax(0, 1.05fr) minmax(0, 0.95fr);
  gap: 48px;
  align-items: start;
  padding-top: 36px;
}
.left-col,
.right-col {
  min-width: 0;
}
.hero-photo {
  aspect-ratio: 4 / 3;
  border-radius: var(--radius-lg);
  border: 1px solid var(--c-line);
  overflow: hidden;
  background: var(--c-accent-soft);
}
.hero-photo img {
  width: 100%;
  height: 100%;
  object-fit: cover;
  transition: transform 0.6s cubic-bezier(0.2, 0.7, 0.2, 1);
}
.hero-photo:hover img {
  transform: scale(1.04);
}
.assure-list {
  margin-top: 18px;
  display: flex;
  flex-wrap: wrap;
  gap: 8px 20px;
}
.assure-list li {
  display: inline-flex;
  align-items: center;
  gap: 6px;
  font-size: 12.5px;
  font-weight: 600;
  color: var(--c-ink-2);
}
.assure-list .el-icon {
  color: var(--c-accent);
  font-size: 14px;
}

/* ---------- 购买面板 ---------- */
.buy-panel {
  display: flex;
  flex-direction: column;
  gap: 22px;
}
.price-row {
  display: flex;
  align-items: baseline;
  justify-content: space-between;
  flex-wrap: wrap;
  gap: 8px 16px;
  padding-bottom: 18px;
  border-bottom: 1px solid var(--c-line);
}
.price strong {
  font-size: 34px;
  line-height: 1;
}
.price span {
  margin-left: 4px;
  font-size: 12px;
  font-weight: 600;
  color: var(--c-muted);
}
.price-note {
  font-size: 12.5px;
  color: var(--c-muted);
}

.include-block {
  min-width: 0;
}
.block-head {
  display: flex;
  align-items: baseline;
  justify-content: space-between;
  gap: 10px;
  margin-bottom: 4px;
}
.block-head strong {
  font-size: 14px;
  font-weight: 800;
  color: var(--c-ink);
}
.block-head span {
  font-size: 12px;
  color: var(--c-muted);
}
.include-list {
  border-top: 1px solid var(--c-line);
}
.include-list li {
  display: flex;
  align-items: flex-start;
  gap: 14px;
  padding: 14px 0;
  border-bottom: 1px solid var(--c-line);
}
.inc-no {
  flex-shrink: 0;
  width: 24px;
  font-family: var(--font-serif);
  font-size: 13px;
  font-weight: 700;
  line-height: 1.7;
  color: var(--c-faint);
}
.inc-info {
  flex: 1;
  min-width: 0;
}
.inc-info strong {
  display: block;
  font-size: 14px;
  font-weight: 700;
  line-height: 1.5;
  color: var(--c-ink);
}
.inc-info p {
  margin-top: 2px;
  font-size: 12.5px;
  line-height: 1.65;
  color: var(--c-muted);
}
.inc-copies {
  flex-shrink: 0;
  font-size: 13px;
  font-weight: 700;
  line-height: 1.7;
  color: var(--c-ink-2);
}
.include-empty {
  padding: 14px 0;
  border-top: 1px solid var(--c-line);
  border-bottom: 1px solid var(--c-line);
  font-size: 12.5px;
  line-height: 1.75;
  color: var(--c-muted);
}

.qty-row {
  display: flex;
  align-items: center;
  flex-wrap: wrap;
  gap: 10px 12px;
}
.qty-label {
  font-size: 13px;
  font-weight: 800;
  color: var(--c-ink);
}
.qty-tip {
  flex-basis: 100%;
  font-size: 12px;
  color: var(--c-muted);
}

.actions {
  display: grid;
  grid-template-columns: 1fr 1fr;
  gap: 12px;
}
.act-btn {
  width: 100%;
  padding: 0 16px;
}
.order-tip {
  display: flex;
  align-items: center;
  gap: 7px;
  padding-top: 16px;
  border-top: 1px solid var(--c-line);
  font-size: 12.5px;
  line-height: 1.6;
  color: var(--c-ink-2);
}
.order-tip .el-icon {
  color: var(--c-muted);
  font-size: 15px;
  flex-shrink: 0;
}

/* ---------- 服务流程 ---------- */
.flow-section {
  margin-top: 24px;
  border-top: 1px solid var(--c-line);
}
.flow-grid {
  display: grid;
  grid-template-columns: repeat(4, minmax(0, 1fr));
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

/* ---------- 预约须知 ---------- */
.notice-section {
  border-top: 1px solid var(--c-line);
}
.notice-layout {
  display: grid;
  grid-template-columns: minmax(0, 0.78fr) minmax(0, 1.22fr);
  gap: 56px;
  align-items: start;
}
.notice-list {
  border-top: 1px solid var(--c-line);
}
.notice-list li {
  display: flex;
  align-items: baseline;
  gap: 24px;
  padding: 16px 0;
  border-bottom: 1px solid var(--c-line);
}
.n-title {
  flex-shrink: 0;
  width: 96px;
  font-size: 14px;
  font-weight: 800;
  color: var(--c-ink);
}
.n-desc {
  font-size: 13.5px;
  line-height: 1.7;
  color: var(--c-ink-2);
}

/* ---------- 更多套餐 ---------- */
.more-section {
  border-top: 1px solid var(--c-line);
}
.rec-grid {
  display: grid;
  grid-template-columns: repeat(3, minmax(0, 1fr));
  gap: 24px;
}

/* ---------- 响应式 ---------- */
@media (max-width: 1024px) {
  .main-grid {
    grid-template-columns: 1fr;
    gap: 28px;
    padding-top: 24px;
  }
  .flow-grid {
    grid-template-columns: repeat(2, minmax(0, 1fr));
    gap: 28px 0;
  }
  .flow-step:nth-child(3) {
    padding-left: 0;
    border-left: none;
  }
  .notice-layout {
    grid-template-columns: 1fr;
    gap: 20px;
  }
  .rec-grid {
    grid-template-columns: repeat(2, minmax(0, 1fr));
  }
}
@media (max-width: 640px) {
  .price strong {
    font-size: 30px;
  }
  .actions {
    grid-template-columns: 1fr;
  }
  .block-head {
    flex-direction: column;
    gap: 2px;
  }
  .notice-list li {
    flex-direction: column;
    gap: 4px;
  }
  .n-title {
    width: auto;
  }
  .flow-grid {
    grid-template-columns: 1fr;
  }
  .flow-step {
    padding: 18px 0 0;
    border-left: none;
    border-top: 1px solid var(--c-line);
  }
  .flow-step:first-child {
    padding-top: 0;
    border-top: none;
  }
  .rec-grid {
    grid-template-columns: 1fr;
    gap: 16px;
  }
}
</style>
