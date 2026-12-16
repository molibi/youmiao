<template>
  <div class="cart-page page-container">
    <header class="page-head">
      <nav class="crumb">
        <router-link to="/user/home">首页</router-link>
        <span>/</span>
        <span>购物车</span>
      </nav>
      <div class="head-row">
        <div class="head-text">
          <h1>购物车</h1>
          <p>
            {{
              cartStore.items.length
                ? `已选 ${cartStore.count} 件${cartStore.hasService ? '，含上门护理服务' : ''}`
                : '好物与上门护理，一起装进购物袋'
            }}
          </p>
        </div>
        <button
          v-if="cartStore.items.length"
          type="button"
          class="btn btn-text clear-btn"
          :disabled="cleaning"
          @click="handleClean"
        >
          {{ cleaning ? '清空中…' : '清空购物车' }}
        </button>
      </div>
    </header>

    <div v-if="!ready" class="state-card card">
      <el-icon class="is-loading" :size="18"><Loading /></el-icon>
      <span>正在整理购物车…</span>
    </div>

    <template v-else>
      <div v-if="!cartStore.items.length" class="state-card card">
        <EmptyState
          image="/images/p-cat-bed.jpg"
          title="购物车还是空的"
          desc="去挑点猫咪喜欢的，或者预约一次上门护理吧"
          action-text="去逛逛好物"
          @action="router.push('/user/products')"
        >
          <router-link to="/user/services" class="btn btn-ghost btn-sm empty-extra">看看护理套餐</router-link>
        </EmptyState>
      </div>

      <div v-else class="cart-layout">
        <section class="panel goods">
          <div class="panel-head">
            <h3>商品清单</h3>
            <span class="head-count num">共 {{ cartStore.count }} 件</span>
          </div>

          <ul class="rows">
            <li v-for="item in cartStore.items" :key="item.id" class="row" :class="{ busy: busyId === item.id }">
              <router-link :to="itemLink(item)" class="thumb">
                <img :src="item.image || '/images/p-cat-bed.jpg'" :alt="item.name" loading="lazy" />
              </router-link>

              <div class="row-main">
                <router-link :to="itemLink(item)" class="row-name">{{ item.name }}</router-link>
                <p v-if="item.setmealId != null || item.dishFlavor" class="row-spec">
                  <span v-if="item.setmealId != null">上门护理 · 套餐</span>
                  <span v-if="item.dishFlavor">规格：{{ item.dishFlavor }}</span>
                </p>
                <p class="row-unit num">单价 ¥{{ money(item.amount) }}</p>
              </div>

              <div class="row-step">
                <QuantityStepper
                  :model-value="item.number"
                  :min="0"
                  :max="99"
                  @change="(n) => onStep(item, n)"
                />
              </div>

              <div class="row-sub">
                <span class="sub-label">小计</span>
                <span class="price"><small>¥</small><strong>{{ money(item.amount * item.number) }}</strong></span>
              </div>

              <button
                type="button"
                class="btn btn-text row-del"
                :disabled="busyId === item.id"
                @click="handleRemove(item)"
              >
                删除
              </button>
            </li>
          </ul>
        </section>

        <aside class="summary panel">
          <div class="panel-head">
            <h3>订单摘要</h3>
          </div>
          <div class="panel-body">
            <dl class="sum-rows">
              <div class="sum-row">
                <dt>商品 / 服务件数</dt>
                <dd class="num">{{ cartStore.count }} 件</dd>
              </div>
              <div class="sum-row">
                <dt>商品金额</dt>
                <dd class="num">¥{{ money(cartStore.amount) }}</dd>
              </div>
              <div class="sum-row">
                <dt>配送费</dt>
                <dd class="num">¥0 <em>会员免运费</em></dd>
              </div>
            </dl>

            <p v-if="cartStore.hasService" class="note">
              含上门护理服务，护理师将提前电话联系，请保持手机畅通。
            </p>

            <div class="sum-total">
              <span>合计</span>
              <span class="price total-price"><small>¥</small><strong>{{ money(cartStore.amount) }}</strong></span>
            </div>

            <button type="button" class="btn btn-primary btn-lg btn-block" @click="router.push('/user/checkout')">
              去结算（{{ cartStore.count }}）
            </button>

            <ul class="notes">
              <li>正品保障，假一赔十</li>
              <li>未拆封商品 7 天无理由退换</li>
              <li>演示环境为模拟支付，不会产生真实扣款</li>
            </ul>

            <router-link to="/user/products" class="head-link continue-link">继续逛逛</router-link>
          </div>
        </aside>
      </div>
    </template>
  </div>
</template>

<script setup>
import { onMounted, ref } from 'vue'
import { useRouter } from 'vue-router'
import { ElMessage, ElMessageBox } from 'element-plus'
import { useCartStore } from '@/stores/cart'
import EmptyState from '@/components/EmptyState.vue'
import QuantityStepper from '@/components/QuantityStepper.vue'
import { money } from '@/utils/format'

const router = useRouter()
const cartStore = useCartStore()

const ready = ref(false)
const busyId = ref(null)
const cleaning = ref(false)

function itemLink(item) {
  if (item.dishId != null) return `/user/product/${item.dishId}`
  if (item.setmealId != null) return `/user/service/${item.setmealId}`
  return '/user/products'
}

// 只保留有值的字段，避免把 null / 空串传给后端影响匹配
function buildPayload(item) {
  const payload = {}
  if (item.dishId != null) payload.dishId = item.dishId
  if (item.setmealId != null) payload.setmealId = item.setmealId
  if (item.dishFlavor) payload.dishFlavor = item.dishFlavor
  return payload
}

async function onStep(item, next) {
  if (busyId.value != null) return
  const payload = buildPayload(item)
  busyId.value = item.id
  try {
    if (next > item.number) {
      await cartStore.add(payload)
    } else {
      // 数量减到 0 时后端会移除该条记录，load() 后列表自动刷新
      await cartStore.sub(payload)
    }
  } catch (e) {
    // 请求拦截器已提示错误
  } finally {
    busyId.value = null
  }
}

async function handleRemove(item) {
  if (busyId.value != null) return
  busyId.value = item.id
  try {
    await cartStore.remove(item.id)
    ElMessage.success('已移除')
  } catch (e) {
    // 请求拦截器已提示错误
  } finally {
    busyId.value = null
  }
}

async function handleClean() {
  try {
    await ElMessageBox.confirm('确定要清空购物车里的全部商品吗？清空后需要重新挑选。', '清空购物车', {
      confirmButtonText: '清空',
      cancelButtonText: '再想想',
      type: 'warning'
    })
  } catch (e) {
    return
  }
  cleaning.value = true
  try {
    await cartStore.clean()
    ElMessage.success('购物车已清空')
  } catch (e) {
    // 请求拦截器已提示错误
  } finally {
    cleaning.value = false
  }
}

onMounted(async () => {
  await cartStore.load()
  ready.value = true
})
</script>

<style scoped>
.cart-page {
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
.clear-btn {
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
.empty-extra {
  margin-top: 2px;
}

/* ---------- 两栏 ---------- */
.cart-layout {
  display: grid;
  grid-template-columns: minmax(0, 1fr) 340px;
  gap: 32px;
  align-items: start;
}

.head-count {
  font-size: 12.5px;
  font-weight: 600;
  color: var(--c-muted);
}

/* ---------- 商品行 ---------- */
.rows {
  padding: 0 20px;
}
.row {
  display: grid;
  grid-template-columns: 88px minmax(0, 1fr) auto 104px auto;
  align-items: center;
  gap: 20px;
  padding: 20px 0;
  transition: opacity 0.2s ease;
}
.row + .row {
  border-top: 1px solid var(--c-line);
}
.row.busy {
  opacity: 0.5;
  pointer-events: none;
}
.thumb {
  width: 88px;
  height: 88px;
  border-radius: var(--radius);
  overflow: hidden;
  background: var(--c-bg-soft);
  border: 1px solid var(--c-line);
}
.thumb img {
  width: 100%;
  height: 100%;
  object-fit: cover;
  transition: transform 0.4s ease;
}
.thumb:hover img {
  transform: scale(1.04);
}
.row-main {
  min-width: 0;
  display: flex;
  flex-direction: column;
  gap: 5px;
}
.row-name {
  font-size: 15px;
  font-weight: 700;
  line-height: 1.45;
  color: var(--c-ink);
  display: -webkit-box;
  -webkit-line-clamp: 2;
  -webkit-box-orient: vertical;
  overflow: hidden;
  transition: color 0.18s ease;
}
.row-name:hover {
  color: var(--c-primary-strong);
}
.row-spec {
  display: flex;
  flex-wrap: wrap;
  gap: 4px 14px;
  font-size: 12.5px;
  color: var(--c-muted);
}
.row-spec span + span {
  padding-left: 14px;
  border-left: 1px solid var(--c-line);
}
.row-spec span:only-child {
  padding-left: 0;
  border-left: none;
}
.row-unit {
  font-size: 12.5px;
  color: var(--c-muted);
}
.row-step {
  flex-shrink: 0;
}
.row-sub {
  display: flex;
  flex-direction: column;
  align-items: flex-end;
  gap: 2px;
}
.sub-label {
  font-size: 12px;
  color: var(--c-muted);
}
.row-sub .price strong {
  font-size: 16px;
}
.row-del {
  font-size: 13px;
  color: var(--c-muted);
}
.row-del:hover:not(:disabled) {
  color: var(--c-danger);
}
.row-del:disabled {
  opacity: 0.45;
  cursor: not-allowed;
}

/* ---------- 摘要 ---------- */
.summary {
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
.notes {
  margin-top: 18px;
  display: flex;
  flex-direction: column;
  gap: 6px;
}
.notes li {
  position: relative;
  padding-left: 14px;
  font-size: 12px;
  line-height: 1.6;
  color: var(--c-muted);
}
.notes li::before {
  content: '';
  position: absolute;
  left: 0;
  top: 8px;
  width: 5px;
  height: 1px;
  background: var(--c-faint);
}
.continue-link {
  margin-top: 18px;
  font-size: 13px;
}

@media (max-width: 1024px) {
  .cart-layout {
    grid-template-columns: minmax(0, 1fr);
    gap: 24px;
  }
  .summary {
    position: static;
  }
}
@media (max-width: 768px) {
  .page-head {
    margin-bottom: 24px;
  }
  .row {
    grid-template-columns: 72px minmax(0, 1fr) auto;
    grid-template-areas:
      'thumb main del'
      'thumb step sub';
    gap: 12px 14px;
    padding: 18px 0;
  }
  .thumb {
    grid-area: thumb;
    align-self: start;
    width: 72px;
    height: 72px;
  }
  .row-main {
    grid-area: main;
  }
  .row-step {
    grid-area: step;
  }
  .row-sub {
    grid-area: sub;
  }
  .row-del {
    grid-area: del;
    align-self: start;
    justify-self: end;
  }
}
@media (max-width: 640px) {
  .cart-page {
    padding-bottom: 48px;
  }
  .rows {
    padding: 0 16px;
  }
  .row {
    grid-template-columns: 64px minmax(0, 1fr) auto;
  }
  .thumb {
    width: 64px;
    height: 64px;
  }
}
</style>
