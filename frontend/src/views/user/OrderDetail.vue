<template>
  <div class="detail-page page-container">
    <nav class="crumb-bar">
      <button type="button" class="btn btn-text back-btn" @click="router.push('/user/orders')">
        <el-icon><ArrowLeft /></el-icon>返回订单列表
      </button>
    </nav>

    <div v-if="loading && !order" class="state-card card">
      <el-icon class="is-loading" :size="18"><Loading /></el-icon>
      <span>正在加载订单详情…</span>
    </div>

    <div v-else-if="!order" class="state-card card">
      <EmptyState
        image="/images/p-teaser.jpg"
        title="没有找到这个订单"
        desc="订单可能已被删除，或链接不太对，回订单列表看看吧"
        action-text="返回订单列表"
        @action="router.push('/user/orders')"
      />
    </div>

    <div v-else class="detail-body" :class="{ refreshing: loading }">
      <!-- 状态区 -->
      <section class="panel status-card">
        <div class="status-top">
          <div class="status-info">
            <div class="status-line">
              <i class="dot" :class="statusDot"></i>
              <h1 class="status-title">{{ statusMeta.text }}</h1>
            </div>
            <p class="status-desc">{{ statusMeta.desc }}</p>
            <p class="status-no num">订单号 {{ order.number || '—' }}</p>
          </div>
          <div class="status-side">
            <span class="status-amount-label">实付金额</span>
            <span class="price status-amount"><small>¥</small><strong>{{ money(order.amount) }}</strong></span>
            <button
              v-if="order.status === 1"
              type="button"
              class="btn btn-primary btn-sm status-pay"
              :disabled="acting"
              @click="openPay"
            >
              去支付
            </button>
          </div>
        </div>

        <div v-if="showSteps" class="steps" role="list">
          <div
            v-for="(s, i) in steps"
            :key="s.status"
            class="step"
            :class="{ done: i <= stepIndex, current: i === stepIndex, passed: i < stepIndex }"
            role="listitem"
          >
            <div class="step-track">
              <span class="step-dot">
                <el-icon v-if="i < stepIndex" :size="11"><Check /></el-icon>
              </span>
              <span v-if="i < steps.length - 1" class="step-line"></span>
            </div>
            <span class="step-label">{{ s.label }}</span>
          </div>
        </div>

        <div v-else-if="order.status === 6" class="cancel-banner">
          <strong>订单已取消</strong>
          <p>{{ cancelInfo }}</p>
        </div>
      </section>

      <!-- 信息区 -->
      <div class="info-grid">
        <section class="panel info-card">
          <div class="panel-head">
            <h3>{{ hasService ? '上门服务信息' : '收货信息' }}</h3>
          </div>
          <dl class="info-list">
            <div class="info-row">
              <dt>收货人</dt>
              <dd>
                {{ order.consignee || '—' }}
                <span v-if="order.phone" class="phone num">{{ order.phone }}</span>
              </dd>
            </div>
            <div class="info-row">
              <dt>地址</dt>
              <dd>{{ order.address || '—' }}</dd>
            </div>
            <div class="info-row">
              <dt>备注</dt>
              <dd>{{ order.remark || '无' }}</dd>
            </div>
          </dl>
        </section>

        <section class="panel info-card">
          <div class="panel-head">
            <h3>订单信息</h3>
          </div>
          <dl class="info-list">
            <div class="info-row">
              <dt>订单号</dt>
              <dd class="num">{{ order.number || '—' }}</dd>
            </div>
            <div class="info-row">
              <dt>下单时间</dt>
              <dd class="num">{{ order.orderTime || '—' }}</dd>
            </div>
            <div class="info-row">
              <dt>支付时间</dt>
              <dd class="num">{{ order.checkoutTime || '—' }}</dd>
            </div>
            <div class="info-row">
              <dt>支付方式</dt>
              <dd>{{ PAY_METHOD[order.payMethod] || '—' }}</dd>
            </div>
            <div class="info-row">
              <dt>支付状态</dt>
              <dd>
                <span v-if="payStatusText" class="pay-state">
                  <i class="dot" :class="payStatusDot"></i>{{ payStatusText }}
                </span>
                <template v-else>—</template>
              </dd>
            </div>
            <div class="info-row">
              <dt>{{ hasService ? '预计上门时间' : '预计送达时间' }}</dt>
              <dd class="num">{{ estimatedText }}</dd>
            </div>
            <div class="info-row">
              <dt>{{ hasService ? '服务完成时间' : '送达时间' }}</dt>
              <dd class="num">{{ order.deliveryTime || '—' }}</dd>
            </div>
          </dl>
        </section>
      </div>

      <!-- 商品明细 -->
      <section class="panel items-card">
        <div class="panel-head">
          <h3>商品清单</h3>
          <span class="items-count num">共 {{ totalCount }} 件</span>
        </div>

        <ul v-if="details.length" class="items">
          <li v-for="(d, i) in details" :key="d.id != null ? d.id : i" class="item">
            <img :src="d.image || '/images/p-cat-bed.jpg'" :alt="d.name" class="item-img" loading="lazy" />
            <div class="item-main">
              <span class="item-name">{{ d.name }}</span>
              <p v-if="d.setmealId != null || d.dishFlavor" class="item-spec">
                <span v-if="d.setmealId != null">上门护理 · 套餐</span>
                <span v-if="d.dishFlavor">规格：{{ d.dishFlavor }}</span>
              </p>
            </div>
            <div class="item-side num">
              <span class="item-qty">×{{ d.number }}</span>
              <span class="item-amount">¥{{ money((Number(d.amount) || 0) * (Number(d.number) || 0)) }}</span>
            </div>
          </li>
        </ul>
        <p v-else class="items-empty">{{ order.orderDishes || '商品明细暂不可用' }}</p>

        <div class="items-foot">
          <span>商品合计（实付）</span>
          <span class="price foot-price"><small>¥</small><strong>{{ money(order.amount) }}</strong></span>
        </div>
      </section>

      <!-- 底部操作 -->
      <section class="action-bar card">
        <button type="button" class="btn btn-text" @click="router.push('/user/orders')">
          <el-icon><ArrowLeft /></el-icon>返回订单列表
        </button>
        <span class="action-spacer"></span>

        <template v-if="order.status === 1">
          <button type="button" class="btn btn-text" :disabled="acting" @click="handleCancel(false)">取消订单</button>
          <button type="button" class="btn btn-primary" :disabled="acting || paying" @click="openPay">
            去支付 ¥{{ money(order.amount) }}
          </button>
        </template>

        <template v-else-if="order.status === 2">
          <button type="button" class="btn btn-text" :disabled="acting" @click="handleCancel(true)">取消订单</button>
          <button type="button" class="btn btn-primary" :disabled="acting" @click="handleRepeat">
            {{ acting ? '处理中…' : '再来一单' }}
          </button>
        </template>

        <template v-else-if="order.status >= 3 && order.status <= 5">
          <button type="button" class="btn btn-primary" :disabled="acting" @click="handleRepeat">
            {{ acting ? '处理中…' : '再来一单' }}
          </button>
        </template>
      </section>
    </div>

    <PaymentDialog
      v-model="payVisible"
      :order-number="order?.number || ''"
      :amount="order?.amount || 0"
      :paying="paying"
      @confirm="handlePay"
    />
  </div>
</template>

<script setup>
import { computed, onMounted, ref } from 'vue'
import { useRoute, useRouter } from 'vue-router'
import { ElMessage, ElMessageBox } from 'element-plus'
import { cancelOrder, getOrderDetail, payOrder, repetitionOrder } from '@/api/user'
import { useCartStore } from '@/stores/cart'
import EmptyState from '@/components/EmptyState.vue'
import PaymentDialog from '@/components/PaymentDialog.vue'
import { ORDER_STATUS, PAY_METHOD, money } from '@/utils/format'

const route = useRoute()
const router = useRouter()
const cartStore = useCartStore()

const steps = [
  { status: 1, label: '待付款' },
  { status: 2, label: '待接单' },
  { status: 3, label: '已接单' },
  { status: 4, label: '服务中' },
  { status: 5, label: '已完成' }
]

const order = ref(null)
const loading = ref(false)
const acting = ref(false)
const payVisible = ref(false)
const paying = ref(false)

const statusMeta = computed(() => ORDER_STATUS[order.value?.status] || { text: '未知状态', tone: 'muted', desc: '' })
const stepIndex = computed(() => {
  const s = Number(order.value?.status)
  return s >= 1 && s <= 5 ? s - 1 : -1
})
const showSteps = computed(() => stepIndex.value >= 0)

// 状态点颜色（纯展示）
const STATUS_DOT = { warn: 'warn', primary: 'ink', accent: 'ink', success: 'on', muted: 'off' }
const statusDot = computed(() => STATUS_DOT[statusMeta.value.tone] || 'off')

const details = computed(() => order.value?.orderDetailList || [])
const totalCount = computed(() => details.value.reduce((sum, d) => sum + (Number(d.number) || 0), 0))
const hasService = computed(() => details.value.some((d) => d.setmealId != null))

const payStatusText = computed(() => {
  const map = { 0: '未支付', 1: '已支付', 2: '已退款' }
  const v = order.value?.payStatus
  return v == null ? '' : map[Number(v)] || ''
})
const payStatusDot = computed(() => {
  const p = Number(order.value?.payStatus)
  if (p === 1) return 'on'
  if (p === 2) return 'off'
  return 'warn'
})

const estimatedText = computed(() => {
  const o = order.value
  if (!o) return '—'
  if (o.estimatedDeliveryTime) return o.estimatedDeliveryTime
  if (Number(o.deliveryStatus) === 1) return '尽快安排（预计 1 小时内）'
  return '—'
})

const cancelInfo = computed(() => {
  const o = order.value
  if (!o) return ''
  const parts = []
  const reason = o.cancelReason || o.rejectionReason
  parts.push(reason ? `取消原因：${reason}` : '订单已取消')
  if (Number(o.payStatus) === 2) parts.push('已支付金额已原路退回（模拟退款）')
  if (o.cancelTime) parts.push(`取消时间：${o.cancelTime}`)
  return parts.join(' · ')
})

async function load() {
  loading.value = true
  try {
    order.value = await getOrderDetail(route.params.id)
  } catch (e) {
    order.value = null
  } finally {
    loading.value = false
  }
}

function openPay() {
  if (acting.value || paying.value) return
  payVisible.value = true
}

async function handlePay(method) {
  if (paying.value || !order.value) return
  paying.value = true
  try {
    await payOrder({ orderNumber: order.value.number, payMethod: method })
    payVisible.value = false
    ElMessage.success('支付成功，护理师马上为您接单')
    await load()
  } catch (e) {
    // 支付失败：保持弹窗，可重试
  } finally {
    paying.value = false
  }
}

async function handleCancel(isPaid) {
  const o = order.value
  if (!o || acting.value) return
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
  acting.value = true
  try {
    await cancelOrder(o.id)
    ElMessage.success('订单已取消')
    await load()
  } catch (e) {
    // 请求拦截器已提示错误
  } finally {
    acting.value = false
  }
}

async function handleRepeat() {
  const o = order.value
  if (!o || acting.value) return
  acting.value = true
  try {
    await repetitionOrder(o.id)
    await cartStore.load()
    ElMessage.success('已加入购物车')
    router.push('/user/cart')
  } catch (e) {
    // 请求拦截器已提示错误
  } finally {
    acting.value = false
  }
}

onMounted(load)
</script>

<style scoped>
.detail-page {
  padding-top: 24px;
  padding-bottom: 72px;
}

.crumb-bar {
  margin-bottom: 16px;
}
.back-btn {
  font-size: 13px;
  color: var(--c-muted);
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

.detail-body {
  display: flex;
  flex-direction: column;
  gap: 20px;
  transition: opacity 0.2s ease;
}
.detail-body.refreshing {
  opacity: 0.6;
}

/* ---------- 状态区 ---------- */
.status-card {
  padding: 26px 28px;
}
.status-top {
  display: flex;
  align-items: flex-start;
  justify-content: space-between;
  gap: 24px;
  flex-wrap: wrap;
}
.status-info {
  min-width: 0;
  flex: 1;
}
.status-line {
  display: flex;
  align-items: center;
  gap: 10px;
}
.status-line .dot {
  width: 8px;
  height: 8px;
}
.status-line .dot.ink {
  background: var(--c-primary);
}
.status-title {
  font-family: var(--font-display);
  font-size: 26px;
  font-weight: 800;
  line-height: 1.25;
  letter-spacing: -0.02em;
  color: var(--c-ink);
}
.status-desc {
  margin-top: 8px;
  font-size: 14px;
  line-height: 1.7;
  color: var(--c-ink-2);
}
.status-no {
  margin-top: 8px;
  font-size: 12px;
  color: var(--c-muted);
  word-break: break-all;
}
.status-side {
  display: flex;
  flex-direction: column;
  align-items: flex-end;
  gap: 4px;
  flex-shrink: 0;
}
.status-amount-label {
  font-size: 12px;
  font-weight: 600;
  color: var(--c-muted);
}
.status-amount strong {
  font-size: 30px;
}
.status-pay {
  margin-top: 10px;
}

/* ---------- 进度步骤 ---------- */
.steps {
  display: flex;
  align-items: flex-start;
  margin-top: 24px;
  padding-top: 22px;
  border-top: 1px solid var(--c-line);
  overflow-x: auto;
  scrollbar-width: none;
}
.steps::-webkit-scrollbar {
  display: none;
}
.step {
  flex: 1;
  min-width: 96px;
  display: flex;
  flex-direction: column;
  gap: 10px;
}
.step-track {
  display: flex;
  align-items: center;
}
.step-dot {
  width: 14px;
  height: 14px;
  border-radius: 50%;
  border: 1px solid var(--c-line-strong);
  background: var(--c-surface);
  color: var(--c-on-primary);
  display: grid;
  place-items: center;
  flex-shrink: 0;
  transition: background 0.2s ease, border-color 0.2s ease;
}
.step-line {
  flex: 1;
  height: 1px;
  min-width: 12px;
  margin: 0 8px;
  background: var(--c-line);
}
.step.done .step-dot {
  background: var(--c-primary);
  border-color: var(--c-primary-strong);
}
.step.passed .step-line {
  background: var(--c-primary);
}
.step.current .step-dot {
  box-shadow: 0 0 0 4px var(--c-bg-soft);
}
.step-label {
  font-size: 12.5px;
  font-weight: 600;
  color: var(--c-faint);
  white-space: nowrap;
}
.step.done .step-label {
  color: var(--c-ink-2);
}
.step.current .step-label {
  color: var(--c-ink);
  font-weight: 800;
}

/* ---------- 取消说明 ---------- */
.cancel-banner {
  margin-top: 22px;
  padding-top: 18px;
  border-top: 1px solid var(--c-line);
}
.cancel-banner strong {
  display: block;
  font-size: 14px;
  font-weight: 800;
  color: var(--c-ink);
}
.cancel-banner p {
  margin-top: 4px;
  font-size: 12.5px;
  line-height: 1.7;
  color: var(--c-ink-2);
  word-break: break-all;
}

/* ---------- 信息 ---------- */
.info-grid {
  display: grid;
  grid-template-columns: repeat(2, minmax(0, 1fr));
  gap: 20px;
  align-items: start;
}
.info-list {
  margin: 0;
  padding: 4px 20px 10px;
  display: flex;
  flex-direction: column;
}
.info-row {
  display: flex;
  align-items: flex-start;
  gap: 16px;
  padding: 11px 0;
  font-size: 13.5px;
}
.info-row + .info-row {
  border-top: 1px solid var(--c-line);
}
.info-row dt {
  width: 104px;
  flex-shrink: 0;
  color: var(--c-muted);
  font-weight: 500;
}
.info-row dd {
  margin: 0;
  flex: 1;
  min-width: 0;
  color: var(--c-ink);
  font-weight: 600;
  line-height: 1.65;
  word-break: break-all;
}
.phone {
  margin-left: 10px;
  color: var(--c-ink-2);
  font-weight: 600;
}
.pay-state {
  display: inline-flex;
  align-items: center;
  gap: 7px;
}

/* ---------- 商品明细 ---------- */
.items-count {
  font-size: 12.5px;
  font-weight: 600;
  color: var(--c-muted);
}
.items {
  padding: 0 20px;
}
.item {
  display: flex;
  align-items: center;
  gap: 16px;
  padding: 16px 0;
}
.item + .item {
  border-top: 1px solid var(--c-line);
}
.item-img {
  width: 60px;
  height: 60px;
  border-radius: var(--radius);
  object-fit: cover;
  flex-shrink: 0;
  background: var(--c-bg-soft);
  border: 1px solid var(--c-line);
}
.item-main {
  flex: 1;
  min-width: 0;
  display: flex;
  flex-direction: column;
  gap: 5px;
}
.item-name {
  font-size: 14.5px;
  font-weight: 700;
  color: var(--c-ink);
  overflow: hidden;
  text-overflow: ellipsis;
  white-space: nowrap;
}
.item-spec {
  display: flex;
  flex-wrap: wrap;
  gap: 4px 14px;
  font-size: 12.5px;
  color: var(--c-muted);
}
.item-spec span + span {
  padding-left: 14px;
  border-left: 1px solid var(--c-line);
}
.item-spec span:only-child {
  padding-left: 0;
  border-left: none;
}
.item-side {
  display: flex;
  flex-direction: column;
  align-items: flex-end;
  gap: 3px;
  flex-shrink: 0;
}
.item-qty {
  font-size: 12.5px;
  font-weight: 600;
  color: var(--c-muted);
}
.item-amount {
  font-size: 14px;
  font-weight: 700;
  color: var(--c-ink);
}
.items-empty {
  padding: 16px 20px;
  font-size: 13px;
  line-height: 1.7;
  color: var(--c-ink-2);
}
.items-foot {
  display: flex;
  align-items: baseline;
  justify-content: flex-end;
  gap: 14px;
  margin: 0 20px;
  padding: 16px 0 18px;
  border-top: 1px solid var(--c-line);
  font-size: 13.5px;
  font-weight: 600;
  color: var(--c-ink-2);
}
.foot-price strong {
  font-size: 26px;
}

/* ---------- 底部操作 ---------- */
.action-bar {
  display: flex;
  align-items: center;
  flex-wrap: wrap;
  gap: 20px;
  padding: 16px 22px;
}
.action-bar .btn-text {
  font-size: 13.5px;
  color: var(--c-ink-2);
}
.action-bar .btn-text:disabled {
  opacity: 0.45;
  cursor: not-allowed;
}
.action-spacer {
  flex: 1;
}

@media (max-width: 860px) {
  .info-grid {
    grid-template-columns: minmax(0, 1fr);
  }
}
@media (max-width: 768px) {
  .status-card {
    padding: 20px 18px;
  }
  .status-side {
    align-items: flex-start;
  }
  .info-list,
  .items {
    padding-left: 16px;
    padding-right: 16px;
  }
  .items-foot {
    margin: 0 16px;
  }
  .item-name {
    white-space: normal;
    display: -webkit-box;
    -webkit-line-clamp: 2;
    -webkit-box-orient: vertical;
  }
}
@media (max-width: 640px) {
  .detail-page {
    padding-bottom: 48px;
  }
  .status-title {
    font-size: 22px;
  }
  .info-row dt {
    width: 88px;
  }
  .item-img {
    width: 52px;
    height: 52px;
  }
  .action-bar {
    padding: 14px 16px;
    gap: 14px;
  }
  .action-spacer {
    display: none;
  }
  .action-bar .btn-primary {
    flex: 1 1 auto;
  }
}
</style>
