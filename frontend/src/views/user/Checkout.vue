<template>
  <div class="checkout-page page-container">
    <header class="page-head">
      <nav class="crumb">
        <router-link to="/user/home">首页</router-link>
        <span>/</span>
        <router-link to="/user/cart">购物车</router-link>
        <span>/</span>
        <span>确认订单</span>
      </nav>
      <div class="head-row">
        <div class="head-text">
          <h1>确认订单</h1>
          <p>核对{{ displayHasService ? '上门地址与' : '' }}商品清单，选择方便接收的时间</p>
        </div>
        <router-link to="/user/cart" class="head-link back-cart">返回购物车</router-link>
      </div>
    </header>

    <div v-if="!ready" class="state-card card">
      <el-icon class="is-loading" :size="18"><Loading /></el-icon>
      <span>正在核对订单信息…</span>
    </div>

    <div v-else class="co-layout">
      <div class="co-main">
        <!-- 01 地址 -->
        <section class="panel block">
          <div class="panel-head">
            <div class="block-title">
              <span class="step-no">01</span>
              <h3>{{ displayHasService ? '上门地址' : '收货地址' }}</h3>
              <span v-if="displayHasService" class="block-note">护理师将按此地址上门服务</span>
            </div>
            <button type="button" class="btn btn-text block-action" @click="openAddAddress">新增地址</button>
          </div>

          <div class="panel-body">
            <div v-if="addrLoading && !addresses.length" class="addr-loading">
              <el-icon class="is-loading"><Loading /></el-icon>
              <span>正在加载地址…</span>
            </div>

            <template v-else>
              <div v-if="addresses.length" class="addr-grid">
                <div
                  v-for="a in addresses"
                  :key="a.id"
                  class="addr-item"
                  :class="{ active: selectedId === a.id }"
                  role="button"
                  tabindex="0"
                  @click="selectedId = a.id"
                  @keydown.enter.prevent="selectedId = a.id"
                >
                  <div class="addr-who">
                    <strong>{{ a.consignee }}</strong>
                    <span class="addr-sex">{{ sexText(a.sex) }}</span>
                    <span class="addr-phone num">{{ a.phone }}</span>
                    <span v-if="Number(a.isDefault) === 1" class="pill pill-ink">默认</span>
                    <span v-if="a.label" class="pill pill-line">{{ a.label }}</span>
                  </div>
                  <p class="addr-full">{{ fullAddress(a) }}</p>
                  <span class="addr-check"><el-icon :size="12"><Check /></el-icon></span>
                </div>
              </div>

              <div v-else class="addr-empty">
                <p>还没有收货地址</p>
                <button type="button" class="btn btn-primary btn-sm" @click="openAddAddress">新增收货地址</button>
              </div>

              <div class="block-foot">
                <span class="foot-hint">
                  {{
                    selectedAddress
                      ? `已选：${selectedAddress.consignee} · ${fullAddress(selectedAddress)}`
                      : '请选择一个地址，或先新增地址'
                  }}
                </span>
                <router-link to="/user/address" class="head-link manage-link">管理地址</router-link>
              </div>
            </template>
          </div>
        </section>

        <!-- 02 商品清单 -->
        <section class="panel block">
          <div class="panel-head">
            <div class="block-title">
              <span class="step-no">02</span>
              <h3>商品清单</h3>
            </div>
            <span class="block-count num">共 {{ displayCount }} 件</span>
          </div>

          <ul class="items">
            <li
              v-for="(item, idx) in displayItems"
              :key="item.id != null ? item.id : `snap-${idx}`"
              class="item-row"
            >
              <img :src="item.image || '/images/p-cat-bed.jpg'" :alt="item.name" class="item-img" loading="lazy" />
              <div class="item-main">
                <span class="item-name">{{ item.name }}</span>
                <p v-if="item.setmealId != null || item.dishFlavor" class="item-spec">
                  <span v-if="item.setmealId != null">上门护理 · 套餐</span>
                  <span v-if="item.dishFlavor">规格：{{ item.dishFlavor }}</span>
                </p>
              </div>
              <span class="item-qty num">×{{ item.number }}</span>
              <span class="item-price num">¥{{ money(item.amount * item.number) }}</span>
            </li>
          </ul>
        </section>

        <!-- 03 预约与备注 -->
        <section class="panel block">
          <div class="panel-head">
            <div class="block-title">
              <span class="step-no">03</span>
              <h3>预约与备注</h3>
            </div>
            <span class="block-count num">预计 {{ estimatePreview }}</span>
          </div>

          <div class="panel-body">
            <div class="options-grid">
              <button type="button" class="option" :class="{ active: deliveryStatus === 1 }" @click="deliveryStatus = 1">
                <span class="option-info">
                  <strong>尽快安排</strong>
                  <small>预计 1 小时内{{ displayHasService ? '上门' : '送达' }}</small>
                </span>
                <span class="radio" :class="{ on: deliveryStatus === 1 }"></span>
              </button>
              <button type="button" class="option" :class="{ active: deliveryStatus === 0 }" @click="deliveryStatus = 0">
                <span class="option-info">
                  <strong>预约时间</strong>
                  <small>挑选方便在家的日期与时段</small>
                </span>
                <span class="radio" :class="{ on: deliveryStatus === 0 }"></span>
              </button>
            </div>

            <div v-if="deliveryStatus === 0" class="field-row">
              <label class="field-label">预约{{ displayHasService ? '上门' : '送达' }}时间</label>
              <el-date-picker
                v-model="reserveTime"
                type="datetime"
                value-format="YYYY-MM-DD HH:mm:ss"
                format="YYYY-MM-DD HH:mm"
                :disabled-date="disabledDate"
                placeholder="请选择日期与时间"
                style="width: 100%"
              />
              <p class="field-hint">建议预约当前时间 2 小时之后，方便护理师提前排班。</p>
            </div>

            <div class="field-row">
              <label class="field-label">备注<span>（选填，最多 100 字）</span></label>
              <el-input
                v-model="remark"
                type="textarea"
                :rows="3"
                maxlength="100"
                show-word-limit
                :placeholder="displayHasService ? '猫咪性格、怕不怕吹风、进门注意事项…' : '例如：放门口快递柜、送达前电话联系…'"
              />
            </div>
          </div>
        </section>

        <!-- 04 支付方式 -->
        <section class="panel block">
          <div class="panel-head">
            <div class="block-title">
              <span class="step-no">04</span>
              <h3>支付方式</h3>
            </div>
            <span class="block-count">演示环境模拟支付</span>
          </div>

          <div class="panel-body">
            <div class="options-grid">
              <button type="button" class="option" :class="{ active: payMethod === 1 }" @click="payMethod = 1">
                <span class="option-info">
                  <strong>微信支付</strong>
                  <small>推荐</small>
                </span>
                <span class="radio" :class="{ on: payMethod === 1 }"></span>
              </button>
              <button type="button" class="option" :class="{ active: payMethod === 2 }" @click="payMethod = 2">
                <span class="option-info">
                  <strong>支付宝</strong>
                  <small>花呗 / 余额宝均可使用</small>
                </span>
                <span class="radio" :class="{ on: payMethod === 2 }"></span>
              </button>
            </div>
          </div>
        </section>
      </div>

      <!-- 右侧结算摘要 -->
      <aside class="co-side">
        <div class="panel summary">
          <div class="panel-head">
            <h3>结算摘要</h3>
          </div>
          <div class="panel-body">
            <dl class="sum-rows">
              <div class="sum-row">
                <dt>商品金额</dt>
                <dd class="num">¥{{ money(displayAmount) }}</dd>
              </div>
              <div class="sum-row">
                <dt>配送费</dt>
                <dd class="num">¥0 <em>会员免运费</em></dd>
              </div>
            </dl>

            <p v-if="displayHasService" class="note">
              含上门护理服务，护理师将按所选地址上门，并提前电话联系。
            </p>

            <div class="sum-total">
              <span>合计</span>
              <span class="price total-price"><small>¥</small><strong>{{ money(displayAmount) }}</strong></span>
            </div>

            <button
              type="button"
              class="btn btn-primary btn-lg btn-block"
              :disabled="submitting || paying"
              @click="submit"
            >
              {{ submitting ? '提交中…' : '提交订单' }}
            </button>

            <p class="agreement">点击即表示同意《友喵服务协议》，演示环境为模拟支付，不会产生真实扣款。</p>
          </div>
        </div>
      </aside>
    </div>

    <AddressFormDialog v-model="addrDialogVisible" :address="null" @saved="onAddressSaved" />

    <PaymentDialog
      v-model="payVisible"
      :order-number="submitted?.orderNumber || ''"
      :amount="payAmount"
      :paying="paying"
      @confirm="handlePay"
      @cancel="handleDefer"
    />
  </div>
</template>

<script setup>
import { computed, onMounted, ref, watch } from 'vue'
import { useRouter } from 'vue-router'
import { ElMessage } from 'element-plus'
import { useCartStore } from '@/stores/cart'
import PaymentDialog from '@/components/PaymentDialog.vue'
import AddressFormDialog from '@/components/AddressFormDialog.vue'
import { getAddresses, submitOrder, payOrder } from '@/api/user'
import { formatDateTime, money } from '@/utils/format'

const router = useRouter()
const cartStore = useCartStore()

const ready = ref(false)
const addrLoading = ref(false)
const addresses = ref([])
const selectedId = ref(null)
const addrDialogVisible = ref(false)

const deliveryStatus = ref(1)
const reserveTime = ref(formatDateTime(new Date(Date.now() + 2 * 60 * 60 * 1000)))
const remark = ref('')
const payMethod = ref(1)

const submitting = ref(false)
const payVisible = ref(false)
const paying = ref(false)
const submitted = ref(null)
const paidDone = ref(false)

// 提交后购物车会被后端清空，这里保留一份快照用于支付弹窗期间的页面展示
const snapItems = ref([])
const snapAmount = ref(0)

const displayItems = computed(() => (submitted.value ? snapItems.value : cartStore.items))
const displayAmount = computed(() => {
  if (submitted.value) return Number(submitted.value.orderAmount ?? snapAmount.value)
  return Number(cartStore.amount || 0)
})
const displayCount = computed(() => displayItems.value.reduce((sum, item) => sum + (Number(item.number) || 0), 0))
const displayHasService = computed(() => displayItems.value.some((item) => item.setmealId != null))
const payAmount = computed(() => Number(submitted.value?.orderAmount ?? displayAmount.value))

const selectedAddress = computed(() => addresses.value.find((a) => a.id === selectedId.value) || null)

const estimatePreview = computed(() => {
  if (deliveryStatus.value === 1) return '1 小时内'
  if (!reserveTime.value) return '待选择时间'
  return String(reserveTime.value).slice(5, 16)
})

const todayStart = new Date()
todayStart.setHours(0, 0, 0, 0)
const disabledDate = (time) => time.getTime() < todayStart.getTime()

function sexText(sex) {
  return String(sex) === '1' ? '先生' : '女士'
}

function fullAddress(a) {
  if (!a) return ''
  return `${a.provinceName || ''}${a.cityName || ''}${a.districtName || ''}${a.detail || ''}` || '未填写详细地址'
}

async function loadAddresses() {
  addrLoading.value = true
  try {
    const list = await getAddresses()
    addresses.value = Array.isArray(list) ? list : []
  } catch (e) {
    addresses.value = []
  } finally {
    addrLoading.value = false
  }
  if (!addresses.value.length) {
    selectedId.value = null
    return
  }
  const exists = (id) => id != null && addresses.value.some((a) => a.id === id)
  if (exists(selectedId.value)) return
  const def = addresses.value.find((a) => Number(a.isDefault) === 1)
  selectedId.value = (def || addresses.value[0]).id
}

function openAddAddress() {
  addrDialogVisible.value = true
}

async function onAddressSaved() {
  const prevIds = new Set(addresses.value.map((a) => a.id))
  await loadAddresses()
  const fresh = addresses.value.find((a) => !prevIds.has(a.id))
  if (fresh) selectedId.value = fresh.id
}

async function submit() {
  if (submitting.value || paying.value) return
  if (!selectedId.value || !selectedAddress.value) {
    ElMessage.warning('请先选择收货地址')
    return
  }

  let estimated = ''
  if (deliveryStatus.value === 1) {
    estimated = formatDateTime(new Date(Date.now() + 60 * 60 * 1000))
  } else {
    if (!reserveTime.value) {
      ElMessage.warning('请选择预约时间')
      return
    }
    const picked = new Date(String(reserveTime.value).replace(/-/g, '/'))
    if (Number.isNaN(picked.getTime())) {
      ElMessage.warning('预约时间格式有误，请重新选择')
      return
    }
    estimated = formatDateTime(picked)
  }

  snapItems.value = cartStore.items.map((item) => ({ ...item }))
  snapAmount.value = Number(Number(cartStore.amount || 0).toFixed(2))

  submitting.value = true
  try {
    const res = await submitOrder({
      addressBookId: selectedId.value,
      payMethod: payMethod.value,
      remark: remark.value.trim(),
      estimatedDeliveryTime: estimated,
      deliveryStatus: deliveryStatus.value,
      tablewareNumber: 0,
      tablewareStatus: 1,
      packAmount: 0,
      amount: snapAmount.value
    })
    if (!res || res.id == null) {
      ElMessage.warning('下单结果异常，请到我的订单中查看')
      router.replace('/user/orders')
      return
    }
    submitted.value = res
    paidDone.value = false
    payVisible.value = true
    // 下单成功后后端会清空购物车，这里同步刷新
    await cartStore.load()
  } catch (e) {
    // 请求拦截器已提示错误，保留在结算页
  } finally {
    submitting.value = false
  }
}

function handleDefer() {
  if (!submitted.value || paidDone.value) return
  paidDone.value = true
  payVisible.value = false
  ElMessage.info('订单已提交，您可以在订单详情中继续支付')
  router.replace('/user/order/' + submitted.value.id)
}

async function handlePay(method) {
  if (paying.value || !submitted.value) return
  paying.value = true
  try {
    await payOrder({ orderNumber: submitted.value.orderNumber, payMethod: method })
    paidDone.value = true
    payVisible.value = false
    ElMessage.success('支付成功，护理师马上为您接单')
    router.replace('/user/order/' + submitted.value.id)
  } catch (e) {
    // 支付失败：停留在页面，可重试或稍后支付
  } finally {
    paying.value = false
  }
}

// 关闭弹窗（右上角 / 点击遮罩 / ESC）且尚未支付时，视为稍后支付
watch(payVisible, (visible) => {
  if (!visible) handleDefer()
})

onMounted(async () => {
  await cartStore.load()
  if (!cartStore.items.length) {
    ElMessage.info('购物车是空的')
    router.replace('/user/cart')
    return
  }
  ready.value = true
  loadAddresses()
})
</script>

<style scoped>
.checkout-page {
  padding-bottom: 72px;
}

.page-head {
  margin-bottom: 32px;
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
.back-cart {
  flex-shrink: 0;
  font-size: 13.5px;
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

/* ---------- 两栏 ---------- */
.co-layout {
  display: grid;
  grid-template-columns: minmax(0, 1fr) 340px;
  gap: 32px;
  align-items: start;
}
.co-main {
  min-width: 0;
  display: flex;
  flex-direction: column;
  gap: 20px;
}

.block-title {
  display: flex;
  align-items: center;
  flex-wrap: wrap;
  gap: 10px;
  min-width: 0;
}
.step-no {
  font-family: var(--font-serif);
  font-style: italic;
  font-size: 14px;
  font-weight: 700;
  color: var(--c-faint);
}
.block-note {
  font-size: 12px;
  font-weight: 600;
  color: var(--c-muted);
}
.block-count {
  font-size: 12.5px;
  font-weight: 600;
  color: var(--c-muted);
  white-space: nowrap;
}
.block-action {
  font-size: 13px;
  color: var(--c-ink-2);
}

/* ---------- 地址 ---------- */
.addr-loading {
  display: flex;
  align-items: center;
  gap: 8px;
  padding: 8px 0;
  color: var(--c-muted);
  font-size: 13px;
}
.addr-grid {
  display: grid;
  grid-template-columns: repeat(2, minmax(0, 1fr));
  gap: 12px;
}
.addr-item {
  position: relative;
  display: flex;
  flex-direction: column;
  gap: 6px;
  padding: 14px 16px;
  border-radius: var(--radius);
  border: 1px solid var(--c-line);
  background: var(--c-surface);
  cursor: pointer;
  outline: none;
  transition: border-color 0.18s ease, background 0.18s ease;
}
.addr-item:hover {
  border-color: var(--c-line-strong);
}
.addr-item:focus-visible {
  border-color: var(--c-ink);
}
.addr-item.active {
  border-color: var(--c-ink);
  background: var(--c-surface-2);
}
.addr-who {
  display: flex;
  align-items: center;
  flex-wrap: wrap;
  gap: 6px 8px;
  padding-right: 24px;
}
.addr-who strong {
  font-size: 15px;
  font-weight: 800;
  color: var(--c-ink);
}
.addr-sex {
  font-size: 12px;
  color: var(--c-muted);
}
.addr-phone {
  font-size: 13px;
  font-weight: 600;
  color: var(--c-ink-2);
}
.addr-full {
  font-size: 13px;
  line-height: 1.65;
  color: var(--c-ink-2);
  word-break: break-all;
}
.addr-check {
  position: absolute;
  top: 14px;
  right: 14px;
  width: 18px;
  height: 18px;
  border-radius: var(--radius-xs);
  background: var(--c-primary);
  color: var(--c-on-primary);
  display: none;
  place-items: center;
}
.addr-item.active .addr-check {
  display: grid;
}
.addr-empty {
  display: flex;
  flex-direction: column;
  align-items: flex-start;
  gap: 12px;
  padding: 20px 0 4px;
}
.addr-empty p {
  font-size: 13.5px;
  font-weight: 600;
  color: var(--c-ink-2);
}
.block-foot {
  display: flex;
  align-items: center;
  justify-content: space-between;
  gap: 16px;
  margin-top: 16px;
  padding-top: 14px;
  border-top: 1px solid var(--c-line);
}
.foot-hint {
  min-width: 0;
  flex: 1;
  font-size: 12.5px;
  color: var(--c-muted);
  overflow: hidden;
  text-overflow: ellipsis;
  white-space: nowrap;
}
.manage-link {
  flex-shrink: 0;
  font-size: 13px;
}

/* ---------- 商品清单 ---------- */
.items {
  padding: 0 20px;
}
.item-row {
  display: flex;
  align-items: center;
  gap: 16px;
  padding: 16px 0;
}
.item-row + .item-row {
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
  white-space: nowrap;
  overflow: hidden;
  text-overflow: ellipsis;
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
.item-qty {
  flex-shrink: 0;
  font-size: 13px;
  font-weight: 600;
  color: var(--c-muted);
}
.item-price {
  flex-shrink: 0;
  min-width: 76px;
  text-align: right;
  font-size: 14px;
  font-weight: 700;
  color: var(--c-ink);
}

/* ---------- 选项（描边方块，选中墨色） ---------- */
.options-grid {
  display: grid;
  grid-template-columns: repeat(2, minmax(0, 1fr));
  gap: 12px;
}
.option {
  display: flex;
  align-items: center;
  gap: 12px;
  width: 100%;
  padding: 14px 16px;
  border-radius: var(--radius);
  border: 1px solid var(--c-line);
  background: var(--c-surface);
  cursor: pointer;
  text-align: left;
  transition: border-color 0.18s ease, background 0.18s ease;
}
.option:hover {
  border-color: var(--c-line-strong);
}
.option.active {
  border-color: var(--c-ink);
  background: var(--c-surface-2);
}
.option-info {
  flex: 1;
  min-width: 0;
  display: flex;
  flex-direction: column;
  gap: 2px;
}
.option-info strong {
  font-size: 14px;
  font-weight: 700;
  color: var(--c-ink);
}
.option-info small {
  font-size: 12px;
  color: var(--c-muted);
}
.radio {
  width: 16px;
  height: 16px;
  border-radius: 50%;
  border: 1px solid var(--c-line-strong);
  position: relative;
  flex-shrink: 0;
  transition: border-color 0.18s ease;
}
.radio.on {
  border-color: var(--c-ink);
}
.radio.on::after {
  content: '';
  position: absolute;
  inset: 3px;
  border-radius: 50%;
  background: var(--c-primary);
}

.field-row {
  margin-top: 18px;
  display: flex;
  flex-direction: column;
  gap: 7px;
}
.field-label {
  font-size: 13px;
  font-weight: 700;
  color: var(--c-ink-2);
}
.field-label span {
  font-size: 12px;
  font-weight: 500;
  color: var(--c-muted);
}
.field-hint {
  font-size: 12px;
  line-height: 1.6;
  color: var(--c-muted);
}

/* ---------- 摘要 ---------- */
.co-side {
  position: sticky;
  top: calc(var(--header-h) + 24px);
}
.sum-rows {
  display: flex;
  flex-direction: column;
  gap: 12px;
}
.sum-row {
  display: flex;
  align-items: baseline;
  justify-content: space-between;
  gap: 12px;
  font-size: 13.5px;
}
.sum-row dt {
  color: var(--c-muted);
}
.sum-row dd {
  margin: 0;
  font-weight: 700;
  color: var(--c-ink);
}
.sum-row em {
  font-style: normal;
  margin-left: 6px;
  font-size: 12px;
  font-weight: 600;
  color: var(--c-muted);
}
.note {
  margin-top: 16px;
  padding-top: 14px;
  border-top: 1px solid var(--c-line);
  font-size: 12.5px;
  line-height: 1.7;
  color: var(--c-ink-2);
}
.sum-total {
  display: flex;
  align-items: baseline;
  justify-content: space-between;
  gap: 12px;
  margin: 18px 0 20px;
  padding-top: 18px;
  border-top: 1px solid var(--c-line);
  font-size: 14px;
  font-weight: 700;
  color: var(--c-ink);
}
.total-price strong {
  font-size: 28px;
}
.agreement {
  margin-top: 14px;
  font-size: 12px;
  line-height: 1.7;
  color: var(--c-muted);
}

@media (max-width: 1024px) {
  .co-layout {
    grid-template-columns: minmax(0, 1fr);
    gap: 24px;
  }
  .co-side {
    position: static;
  }
}
@media (max-width: 768px) {
  .page-head {
    margin-bottom: 24px;
  }
  .items {
    padding: 0 16px;
  }
}
@media (max-width: 640px) {
  .checkout-page {
    padding-bottom: 48px;
  }
  .addr-grid,
  .options-grid {
    grid-template-columns: minmax(0, 1fr);
  }
  .item-price {
    min-width: 0;
  }
  .item-row {
    gap: 12px;
  }
  .item-name {
    white-space: normal;
    display: -webkit-box;
    -webkit-line-clamp: 2;
    -webkit-box-orient: vertical;
  }
  .foot-hint {
    white-space: normal;
  }
}
</style>
