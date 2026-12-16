<template>
  <div class="orders-page page-container">
    <header class="page-head">
      <nav class="crumb">
        <router-link to="/user/home">首页</router-link>
        <span>/</span>
        <span>我的订单</span>
      </nav>
      <div class="head-row">
        <div class="head-text">
          <h1>我的订单</h1>
          <p>查看护理进度、完成支付，或把喜欢的商品再来一单</p>
        </div>
        <router-link to="/user/products" class="head-link head-btn">继续逛逛</router-link>
      </div>
    </header>

    <div ref="tabsRef" class="tabs-wrap">
      <div class="tabs" role="tablist" aria-label="订单状态">
        <button
          v-for="t in tabs"
          :key="t.value"
          type="button"
          class="tab"
          :class="{ active: activeStatus === t.value }"
          role="tab"
          :aria-selected="activeStatus === t.value"
          @click="switchTab(t.value)"
        >
          {{ t.label }}
        </button>
      </div>
    </div>

    <div v-if="loading && !loaded" class="state-card card">
      <el-icon class="is-loading" :size="18"><Loading /></el-icon>
      <span>正在查询订单…</span>
    </div>

    <template v-else>
      <div v-if="!orders.length" class="state-card card">
        <EmptyState
          image="/images/p-cat-bed.jpg"
          title="还没有相关订单"
          desc="去给猫咪挑点好东西，或预约一次上门护理吧"
          action-text="去逛逛"
          @action="router.push('/user/products')"
        >
          <router-link to="/user/services" class="btn btn-ghost btn-sm empty-extra">看看护理套餐</router-link>
        </EmptyState>
      </div>

      <div v-else class="order-list" :class="{ refreshing: loading }">
        <article
          v-for="order in orders"
          :key="order.id"
          class="order-card card"
          role="button"
          tabindex="0"
          @click="goDetail(order)"
          @keydown.enter.self="goDetail(order)"
        >
          <header class="oc-head">
            <div class="oc-meta">
              <span class="oc-time num">{{ order.orderTime || '—' }}</span>
              <span class="oc-no num">订单号 {{ order.number }}</span>
            </div>
            <span class="oc-status">
              <i class="dot" :class="dotClass(order.status)"></i>
              {{ statusInfo(order.status).text }}
            </span>
          </header>

          <div class="oc-body">
            <template v-if="order.orderDetailList && order.orderDetailList.length">
              <div v-for="(d, i) in order.orderDetailList" :key="d.id != null ? d.id : i" class="oc-item">
                <img :src="d.image || '/images/p-cat-bed.jpg'" :alt="d.name" class="oc-img" loading="lazy" />
                <div class="oc-item-main">
                  <span class="oc-name">{{ d.name }}</span>
                  <p v-if="d.setmealId != null || d.dishFlavor" class="oc-spec">
                    <span v-if="d.setmealId != null">上门护理 · 套餐</span>
                    <span v-if="d.dishFlavor">规格：{{ d.dishFlavor }}</span>
                  </p>
                </div>
                <div class="oc-item-side num">
                  <span class="oc-qty">×{{ d.number }}</span>
                  <span class="oc-amount">¥{{ money((Number(d.amount) || 0) * (Number(d.number) || 0)) }}</span>
                </div>
              </div>
            </template>
            <p v-else class="oc-dishes">{{ order.orderDishes || '商品明细暂不可用，点击查看详情' }}</p>
          </div>

          <footer class="oc-foot">
            <div class="oc-total">
              <span class="oc-total-label">{{ countText(order) }}实付</span>
              <span class="price"><small>¥</small><strong>{{ money(order.amount) }}</strong></span>
            </div>

            <div class="oc-actions">
              <template v-if="order.status === 1">
                <button
                  type="button"
                  class="btn btn-text"
                  :disabled="actingId === order.id"
                  @click.stop="handleCancel(order, false)"
                >
                  取消订单
                </button>
                <button type="button" class="btn btn-text" @click.stop="goDetail(order)">查看详情</button>
                <button
                  type="button"
                  class="btn btn-primary btn-sm"
                  :disabled="actingId === order.id"
                  @click.stop="openPay(order)"
                >
                  去支付
                </button>
              </template>

              <template v-else-if="order.status === 2">
                <button
                  type="button"
                  class="btn btn-text"
                  :disabled="actingId === order.id"
                  @click.stop="handleCancel(order, true)"
                >
                  取消订单
                </button>
                <button
                  type="button"
                  class="btn btn-text"
                  :disabled="actingId === order.id"
                  @click.stop="handleRepeat(order)"
                >
                  再来一单
                </button>
                <button type="button" class="btn btn-primary btn-sm" @click.stop="goDetail(order)">查看详情</button>
              </template>

              <template v-else-if="order.status === 3 || order.status === 4">
                <button
                  type="button"
                  class="btn btn-text"
                  :disabled="actingId === order.id"
                  @click.stop="handleRepeat(order)"
                >
                  再来一单
                </button>
                <button type="button" class="btn btn-primary btn-sm" @click.stop="goDetail(order)">查看详情</button>
              </template>

              <template v-else-if="order.status === 5">
                <button type="button" class="btn btn-text" @click.stop="goDetail(order)">查看详情</button>
                <button
                  type="button"
                  class="btn btn-primary btn-sm"
                  :disabled="actingId === order.id"
                  @click.stop="handleRepeat(order)"
                >
                  再来一单
                </button>
              </template>

              <template v-else>
                <button type="button" class="btn btn-primary btn-sm" @click.stop="goDetail(order)">查看详情</button>
              </template>
            </div>
          </footer>
        </article>
      </div>

      <div v-if="total > pageSize" class="pager">
        <el-pagination
          background
          layout="prev, pager, next"
          :total="total"
          :current-page="page"
          :page-size="pageSize"
          @current-change="onPageChange"
        />
      </div>
      <p v-else-if="total > 0" class="pager-hint">已显示全部 {{ total }} 笔订单</p>
    </template>

    <PaymentDialog
      v-model="payVisible"
      :order-number="payTarget?.number || ''"
      :amount="payTarget?.amount || 0"
      :paying="paying"
      @confirm="handlePay"
    />
  </div>
</template>

<script setup>
import { computed, ref, watch } from 'vue'
import { useRoute, useRouter } from 'vue-router'
import { ElMessage, ElMessageBox } from 'element-plus'
import { cancelOrder, getOrders, payOrder, repetitionOrder } from '@/api/user'
import { useCartStore } from '@/stores/cart'
import EmptyState from '@/components/EmptyState.vue'
import PaymentDialog from '@/components/PaymentDialog.vue'
import { ORDER_STATUS, money } from '@/utils/format'

const route = useRoute()
const router = useRouter()
const cartStore = useCartStore()

const tabs = [
  { label: '全部', value: '' },
  { label: '待付款', value: '1' },
  { label: '待接单', value: '2' },
  { label: '已接单', value: '3' },
  { label: '服务中', value: '4' },
  { label: '已完成', value: '5' },
  { label: '已取消', value: '6' }
]
const pageSize = 5

const activeStatus = computed(() => {
  const raw = Array.isArray(route.query.status) ? route.query.status[0] : route.query.status
  const val = raw == null ? '' : String(raw)
  return tabs.some((t) => t.value === val) ? val : ''
})

const orders = ref([])
const total = ref(0)
const page = ref(1)
const loading = ref(false)
const loaded = ref(false)
const actingId = ref(null)
const tabsRef = ref(null)

const payVisible = ref(false)
const paying = ref(false)
const payTarget = ref(null)

const DOT_TONE = {
  warn: 'warn',
  primary: 'ink',
  accent: 'ink',
  success: 'on',
  muted: 'off'
}
const statusInfo = (status) => ORDER_STATUS[status] || { text: '未知状态', tone: 'muted', desc: '' }
const dotClass = (status) => DOT_TONE[statusInfo(status).tone] || 'off'

function countText(order) {
  const list = order.orderDetailList || []
  if (!list.length) return ''
  const n = list.reduce((sum, d) => sum + (Number(d.number) || 0), 0)
  return `共 ${n} 件 · `
}

async function loadOrders() {
  loading.value = true
  try {
    let res = await getOrders({
      page: page.value,
      pageSize,
      status: activeStatus.value || undefined
    })
    let list = Array.isArray(res?.records) ? res.records : []
    let count = Number(res?.total || 0)
    // 取消 / 支付后当前页可能为空，自动回退到有数据的最后一页
    if (!list.length && count > 0 && page.value > 1) {
      page.value = Math.max(1, Math.ceil(count / pageSize))
      res = await getOrders({
        page: page.value,
        pageSize,
        status: activeStatus.value || undefined
      })
      list = Array.isArray(res?.records) ? res.records : []
      count = Number(res?.total || 0)
    }
    orders.value = list
    total.value = count
  } catch (e) {
    orders.value = []
    total.value = 0
  } finally {
    loading.value = false
    loaded.value = true
  }
}

watch(
  activeStatus,
  () => {
    page.value = 1
    loadOrders()
  },
  { immediate: true }
)

function switchTab(value) {
  if (value === activeStatus.value) return
  router.replace({ path: '/user/orders', query: value ? { status: value } : {} })
}

async function onPageChange(p) {
  if (loading.value || p === page.value) return
  page.value = p
  const anchor = tabsRef.value
  if (anchor) {
    const top = anchor.getBoundingClientRect().top + window.scrollY - 96
    window.scrollTo({ top: Math.max(top, 0), behavior: 'smooth' })
  }
  await loadOrders()
}

function goDetail(order) {
  router.push(`/user/order/${order.id}`)
}

function openPay(order) {
  payTarget.value = order
  payVisible.value = true
}

async function handlePay(method) {
  if (paying.value || !payTarget.value) return
  paying.value = true
  try {
    await payOrder({ orderNumber: payTarget.value.number, payMethod: method })
    payVisible.value = false
    ElMessage.success('支付成功，护理师马上为您接单')
    await loadOrders()
  } catch (e) {
    // 支付失败：保持弹窗打开，可重试
  } finally {
    paying.value = false
  }
}

async function handleCancel(order, isPaid) {
  if (actingId.value != null) return
  const message = isPaid
    ? '取消后，已支付金额将原路退回（演示环境为模拟退款，不会产生真实扣款）。确定取消该订单吗？'
    : '取消后该订单将无法恢复，需要重新下单。确定取消该订单吗？'
  try {
    await ElMessageBox.confirm(message, '取消订单', {
      confirmButtonText: '确定取消',
      cancelButtonText: '再想想',
      type: 'warning'
    })
  } catch (e) {
    return
  }
  actingId.value = order.id
  try {
    await cancelOrder(order.id)
    ElMessage.success('订单已取消')
    await loadOrders()
  } catch (e) {
    // 请求拦截器已提示错误
  } finally {
    actingId.value = null
  }
}

async function handleRepeat(order) {
  if (actingId.value != null) return
  actingId.value = order.id
  try {
    await repetitionOrder(order.id)
    await cartStore.load()
    ElMessage.success('已加入购物车')
    router.push('/user/cart')
  } catch (e) {
    // 请求拦截器已提示错误
  } finally {
    actingId.value = null
  }
}
</script>

<style scoped>
.orders-page {
  padding-bottom: 72px;
}

.page-head {
  margin-bottom: 8px;
}
.head-row {
  display: flex;
  align-items: flex-end;
  justify-content: space-between;
  gap: 20px;
  flex-wrap: wrap;
}
.head-text {
  min-width: 0;
}
.head-btn {
  flex-shrink: 0;
}

/* ---------- 状态 Tab（细线） ---------- */
.tabs-wrap {
  margin-bottom: 28px;
  overflow-x: auto;
  scrollbar-width: none;
  -ms-overflow-style: none;
}
.tabs-wrap::-webkit-scrollbar {
  display: none;
}
.tabs {
  display: flex;
  align-items: center;
  gap: 28px;
  min-width: max-content;
  border-bottom: 1px solid var(--c-line);
}
.tab {
  position: relative;
  height: 46px;
  padding: 0;
  border: none;
  background: transparent;
  color: var(--c-muted);
  font-size: 14px;
  font-weight: 600;
  white-space: nowrap;
  cursor: pointer;
  transition: color 0.18s ease;
}
.tab:hover {
  color: var(--c-ink);
}
.tab.active {
  color: var(--c-ink);
  font-weight: 800;
}
.tab.active::after {
  content: '';
  position: absolute;
  left: 0;
  right: 0;
  bottom: -1px;
  height: 2px;
  background: var(--c-primary);
}

.state-card {
  display: flex;
  align-items: center;
  justify-content: center;
  gap: 10px;
  min-height: 260px;
  padding: 12px 16px 28px;
  color: var(--c-muted);
  font-size: 13.5px;
  font-weight: 600;
}
.empty-extra {
  margin-top: 2px;
}

/* ---------- 订单卡 ---------- */
.order-list {
  display: flex;
  flex-direction: column;
  gap: 20px;
  transition: opacity 0.2s ease;
}
.order-list.refreshing {
  opacity: 0.6;
  pointer-events: none;
}
.order-card {
  cursor: pointer;
  outline: none;
  transition: border-color 0.2s ease, box-shadow 0.2s ease;
}
.order-card:hover {
  border-color: var(--c-line-strong);
  box-shadow: var(--shadow-sm);
}
.order-card:focus-visible {
  border-color: var(--c-ink);
}

.oc-head {
  display: flex;
  align-items: flex-start;
  justify-content: space-between;
  gap: 16px;
  padding: 18px 22px 14px;
}
.oc-meta {
  display: flex;
  flex-direction: column;
  gap: 3px;
  min-width: 0;
}
.oc-time {
  font-size: 13.5px;
  font-weight: 700;
  color: var(--c-ink);
}
.oc-no {
  font-size: 12px;
  color: var(--c-muted);
  word-break: break-all;
}
.oc-status {
  display: inline-flex;
  align-items: center;
  gap: 7px;
  flex-shrink: 0;
  font-size: 13px;
  font-weight: 700;
  color: var(--c-ink);
}
.oc-status .dot.ink {
  background: var(--c-primary);
}

.oc-body {
  padding: 0 22px;
  border-top: 1px solid var(--c-line);
}
.oc-item {
  display: flex;
  align-items: center;
  gap: 16px;
  padding: 16px 0;
}
.oc-item + .oc-item {
  border-top: 1px solid var(--c-line);
}
.oc-img {
  width: 60px;
  height: 60px;
  border-radius: var(--radius);
  object-fit: cover;
  flex-shrink: 0;
  background: var(--c-bg-soft);
  border: 1px solid var(--c-line);
}
.oc-item-main {
  flex: 1;
  min-width: 0;
  display: flex;
  flex-direction: column;
  gap: 5px;
}
.oc-name {
  font-size: 14.5px;
  font-weight: 700;
  color: var(--c-ink);
  overflow: hidden;
  text-overflow: ellipsis;
  white-space: nowrap;
}
.oc-spec {
  display: flex;
  flex-wrap: wrap;
  gap: 4px 14px;
  font-size: 12.5px;
  color: var(--c-muted);
}
.oc-spec span + span {
  padding-left: 14px;
  border-left: 1px solid var(--c-line);
}
.oc-spec span:only-child {
  padding-left: 0;
  border-left: none;
}
.oc-item-side {
  display: flex;
  flex-direction: column;
  align-items: flex-end;
  gap: 3px;
  flex-shrink: 0;
}
.oc-qty {
  font-size: 12.5px;
  font-weight: 600;
  color: var(--c-muted);
}
.oc-amount {
  font-size: 14px;
  font-weight: 700;
  color: var(--c-ink);
}
.oc-dishes {
  padding: 16px 0;
  font-size: 13px;
  line-height: 1.7;
  color: var(--c-ink-2);
}

.oc-foot {
  display: flex;
  align-items: center;
  justify-content: space-between;
  gap: 16px;
  flex-wrap: wrap;
  padding: 14px 22px 16px;
  border-top: 1px solid var(--c-line);
}
.oc-total {
  display: flex;
  align-items: baseline;
  gap: 10px;
}
.oc-total-label {
  font-size: 13px;
  color: var(--c-muted);
}
.oc-actions {
  display: flex;
  align-items: center;
  justify-content: flex-end;
  flex-wrap: wrap;
  gap: 20px;
  cursor: default;
}
.oc-actions .btn-text {
  font-size: 13px;
  color: var(--c-ink-2);
}
.oc-actions .btn-text:disabled {
  opacity: 0.45;
  cursor: not-allowed;
}

.pager {
  display: flex;
  justify-content: center;
  margin-top: 32px;
}
.pager-hint {
  margin-top: 24px;
  text-align: center;
  font-size: 12.5px;
  color: var(--c-muted);
}

@media (max-width: 768px) {
  .page-head {
    margin-bottom: 4px;
  }
  .tabs {
    gap: 22px;
  }
  .oc-head {
    padding: 16px 16px 12px;
  }
  .oc-body {
    padding: 0 16px;
  }
  .oc-foot {
    padding: 12px 16px 14px;
  }
  .oc-actions {
    width: 100%;
    justify-content: flex-start;
    gap: 16px;
  }
  .oc-name {
    white-space: normal;
    display: -webkit-box;
    -webkit-line-clamp: 2;
    -webkit-box-orient: vertical;
  }
}
@media (max-width: 640px) {
  .orders-page {
    padding-bottom: 48px;
  }
  .oc-img {
    width: 52px;
    height: 52px;
  }
}
</style>
