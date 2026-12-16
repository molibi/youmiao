<template>
  <div class="adm-page">
    <!-- 标题区 -->
    <header class="page-head">
      <div class="head-main">
        <h1>订单管理</h1>
        <p>接单、拒单、派送、完成与取消，全流程跟进每一笔上门护理订单。</p>
      </div>
      <div class="head-actions">
        <button type="button" class="btn btn-ghost btn-sm" :disabled="loading" @click="refreshAll">
          <el-icon><Refresh /></el-icon>
          刷新列表
        </button>
      </div>
    </header>

    <section class="table-card">
      <!-- 状态 Tabs -->
      <div class="status-tabs" role="tablist" aria-label="订单状态">
        <button
          v-for="t in TABS"
          :key="t.key === null ? 'all' : t.key"
          type="button"
          role="tab"
          class="stab"
          :class="{ active: query.status === t.key }"
          :aria-selected="query.status === t.key"
          @click="selectTab(t.key)"
        >
          <span>{{ t.label }}</span>
          <span v-if="t.countKey" class="stab-count">{{ statistics[t.countKey] }}</span>
        </button>
      </div>

      <!-- 筛选区 -->
      <div class="filter-bar">
        <el-input
          v-model="query.number"
          class="filter-item"
          placeholder="订单号"
          clearable
          @keyup.enter="handleSearch"
          @clear="handleSearch"
        >
          <template #prefix><el-icon><Search /></el-icon></template>
        </el-input>

        <el-input
          v-model="query.phone"
          class="filter-item"
          placeholder="收货人手机号"
          clearable
          @keyup.enter="handleSearch"
          @clear="handleSearch"
        >
          <template #prefix><el-icon><Phone /></el-icon></template>
        </el-input>

        <el-date-picker
          v-model="query.timeRange"
          class="date-range"
          type="datetimerange"
          range-separator="至"
          start-placeholder="下单开始时间"
          end-placeholder="下单结束时间"
          value-format="YYYY-MM-DD HH:mm:ss"
          format="YYYY-MM-DD HH:mm"
          :default-time="defaultTime"
          unlink-panels
        />

        <div class="filter-actions">
          <button type="button" class="btn btn-primary btn-sm" @click="handleSearch">
            <el-icon><Search /></el-icon>
            查询
          </button>
          <button type="button" class="btn btn-ghost btn-sm" @click="handleReset">
            <el-icon><Refresh /></el-icon>
            重置
          </button>
        </div>
      </div>

      <div class="table-bar">
        <div class="bar-left">
          <span class="bar-title">{{ currentTabLabel }}订单</span>
          <span class="bar-count num">共 {{ total }} 笔</span>
        </div>
        <span class="bar-tip">待接单、待派送、服务中的订单可直接在操作列处理</span>
      </div>

      <div class="table-body">
        <el-table :data="rows" v-loading="loading" row-key="id" empty-text="暂无符合条件的订单">
          <el-table-column label="订单号" width="146">
            <template #default="{ row }">
              <button type="button" class="num-link" @click="openDetail(row)">{{ row.number }}</button>
            </template>
          </el-table-column>

          <el-table-column label="收货人 / 用户" min-width="140">
            <template #default="{ row }">
              <div class="cust">
                <strong>{{ row.consignee || '—' }}</strong>
                <small>{{ row.phone || '—' }}</small>
                <small class="sub">用户：{{ row.userName || row.consignee || '—' }}</small>
              </div>
            </template>
          </el-table-column>

          <el-table-column label="商品" min-width="220">
            <template #default="{ row }">
              <div class="dishes" :title="row._title">
                <span v-for="(line, i) in row._lines" :key="i" class="dish-line">{{ line }}</span>
                <span v-if="row._more > 0" class="dish-more">等 {{ row._lines.length + row._more }} 件</span>
                <span v-if="!row._lines.length" class="muted">—</span>
              </div>
            </template>
          </el-table-column>

          <el-table-column label="金额" width="106" align="right">
            <template #default="{ row }">
              <span class="amount">¥{{ money(row.amount) }}</span>
            </template>
          </el-table-column>

          <el-table-column label="状态" width="94">
            <template #default="{ row }">
              <span class="st" :class="'st-' + row.status"><i></i>{{ statusText(row.status) }}</span>
            </template>
          </el-table-column>

          <el-table-column label="下单时间" width="138">
            <template #default="{ row }">
              <span class="time-text">{{ fmtTime(row.orderTime) }}</span>
            </template>
          </el-table-column>

          <el-table-column label="操作" width="196" fixed="right">
            <template #default="{ row }">
              <div class="op-cell">
                <template v-if="row.status === 2">
                  <el-button link type="primary" :disabled="!!acting" @click="doConfirm(row)">
                    {{ isActing(row, 'confirm') ? '接单中…' : '接单' }}
                  </el-button>
                  <el-button link type="danger" :disabled="!!acting" @click="doReject(row)">拒单</el-button>
                  <el-button link class="op-view" @click="openDetail(row)">查看</el-button>
                </template>
                <template v-else-if="row.status === 3">
                  <el-button link type="primary" :disabled="!!acting" @click="doDeliver(row)">
                    {{ isActing(row, 'deliver') ? '处理中…' : '开始服务' }}
                  </el-button>
                  <el-button link type="danger" :disabled="!!acting" @click="doCancel(row)">取消</el-button>
                  <el-button link class="op-view" @click="openDetail(row)">查看</el-button>
                </template>
                <template v-else-if="row.status === 4">
                  <el-button link type="primary" :disabled="!!acting" @click="doComplete(row)">
                    {{ isActing(row, 'complete') ? '处理中…' : '完成订单' }}
                  </el-button>
                  <el-button link class="op-view" @click="openDetail(row)">查看</el-button>
                </template>
                <template v-else>
                  <el-button link class="op-view" @click="openDetail(row)">查看</el-button>
                  <el-button
                    v-if="row.status !== 5 && row.status !== 6"
                    link
                    type="danger"
                    :disabled="!!acting"
                    @click="doCancel(row)"
                  >
                    取消
                  </el-button>
                </template>
              </div>
            </template>
          </el-table-column>
        </el-table>
      </div>

      <div class="table-foot">
        <el-pagination
          layout="total, prev, pager, next, jumper"
          :total="total"
          :current-page="query.page"
          :page-size="query.pageSize"
          @current-change="onPageChange"
        />
      </div>
    </section>

    <!-- 订单详情抽屉 -->
    <el-drawer v-model="drawer.visible" title="订单详情" :size="drawer.size">
      <div class="drawer-wrap" v-loading="drawer.loading">
        <template v-if="drawer.order">
          <!-- 状态头部 -->
          <div class="od-head">
            <div class="od-head-top">
              <span class="st" :class="'st-' + drawer.order.status"><i></i>{{ statusText(drawer.order.status) }}</span>
              <span class="od-desc">{{ ORDER_STATUS[drawer.order.status]?.desc || '' }}</span>
            </div>
            <div class="od-num">
              <strong>#{{ drawer.order.number }}</strong>
              <button type="button" class="copy-btn" @click="copyNumber(drawer.order.number)">复制订单号</button>
            </div>
            <p class="od-time">下单时间：{{ fmtTime(drawer.order.orderTime) }}</p>
          </div>

          <!-- 收货 / 上门信息 -->
          <section class="od-sec">
            <h4><el-icon><Location /></el-icon>收货 / 上门信息</h4>
            <dl class="od-grid">
              <div>
                <dt>收货人</dt>
                <dd>{{ drawer.order.consignee || '—' }}</dd>
              </div>
              <div>
                <dt>联系电话</dt>
                <dd>{{ drawer.order.phone || '—' }}</dd>
              </div>
              <div>
                <dt>下单用户</dt>
                <dd>{{ drawer.order.userName || drawer.order.consignee || '—' }}</dd>
              </div>
              <div>
                <dt>预计上门</dt>
                <dd>{{ fmtTime(drawer.order.estimatedDeliveryTime) }}</dd>
              </div>
              <div class="full">
                <dt>服务地址</dt>
                <dd>{{ drawer.order.address || '—' }}</dd>
              </div>
              <div class="full">
                <dt>订单备注</dt>
                <dd>{{ drawer.order.remark || '—' }}</dd>
              </div>
            </dl>
          </section>

          <!-- 商品明细 -->
          <section class="od-sec">
            <h4><el-icon><Goods /></el-icon>商品明细</h4>
            <ul v-if="detailItems.length" class="od-items">
              <li v-for="item in detailItems" :key="item.id">
                <img v-if="item.image" :src="item.image" class="od-item-img" alt="" loading="lazy" />
                <span v-else class="od-item-img ph"><el-icon><Picture /></el-icon></span>
                <div class="od-item-main">
                  <strong>{{ item.name }}</strong>
                  <small>{{ item.dishFlavor || (item.setmealId ? '上门护理套餐' : '好物 / 单项护理') }}</small>
                </div>
                <div class="od-item-side">
                  <span>¥{{ money(item.amount) }}</span>
                  <small>× {{ item.number }}</small>
                </div>
              </li>
            </ul>
            <p v-else class="od-empty-line">暂无商品明细</p>
          </section>

          <!-- 金额与支付信息 -->
          <section class="od-sec">
            <h4><el-icon><Wallet /></el-icon>金额与支付信息</h4>
            <dl class="od-grid">
              <div>
                <dt>实付金额</dt>
                <dd class="strong primary">¥{{ money(drawer.order.amount) }}</dd>
              </div>
              <div>
                <dt>支付方式</dt>
                <dd>{{ drawer.order.payMethod ? PAY_METHOD[drawer.order.payMethod] || '—' : '—' }}</dd>
              </div>
              <div>
                <dt>支付状态</dt>
                <dd>{{ payStatusText(drawer.order.payStatus) }}</dd>
              </div>
              <div>
                <dt>支付时间</dt>
                <dd>{{ fmtTime(drawer.order.checkoutTime) }}</dd>
              </div>
              <div>
                <dt>开始服务时间</dt>
                <dd>{{ fmtTime(drawer.order.deliveryTime) }}</dd>
              </div>
              <div>
                <dt>取消时间</dt>
                <dd>{{ fmtTime(drawer.order.cancelTime) }}</dd>
              </div>
              <div v-if="drawer.order.rejectionReason" class="full">
                <dt>拒单原因</dt>
                <dd class="danger">{{ drawer.order.rejectionReason }}</dd>
              </div>
              <div v-if="drawer.order.cancelReason" class="full">
                <dt>取消原因</dt>
                <dd class="danger">{{ drawer.order.cancelReason }}</dd>
              </div>
            </dl>
          </section>

          <!-- 底部操作 -->
          <div class="od-actions">
            <template v-if="drawer.order.status === 2">
              <button type="button" class="btn btn-primary" :disabled="!!acting" @click="doConfirm(drawer.order)">
                {{ isActing(drawer.order, 'confirm') ? '接单中…' : '接单' }}
              </button>
              <button type="button" class="btn btn-ghost" :disabled="!!acting" @click="doReject(drawer.order)">拒单</button>
            </template>
            <template v-else-if="drawer.order.status === 3">
              <button type="button" class="btn btn-primary" :disabled="!!acting" @click="doDeliver(drawer.order)">
                {{ isActing(drawer.order, 'deliver') ? '处理中…' : '派送 / 开始服务' }}
              </button>
              <button type="button" class="btn btn-ghost" :disabled="!!acting" @click="doCancel(drawer.order)">取消订单</button>
            </template>
            <template v-else-if="drawer.order.status === 4">
              <button type="button" class="btn btn-primary" :disabled="!!acting" @click="doComplete(drawer.order)">
                {{ isActing(drawer.order, 'complete') ? '处理中…' : '完成订单' }}
              </button>
            </template>
            <template v-else-if="drawer.order.status !== 5 && drawer.order.status !== 6">
              <button type="button" class="btn btn-ghost" :disabled="!!acting" @click="doCancel(drawer.order)">取消订单</button>
            </template>
            <span v-else class="od-done">
              该订单已{{ drawer.order.status === 5 ? '完成' : '取消' }}，无需进一步处理
            </span>
          </div>
        </template>

        <div v-else-if="!drawer.loading" class="drawer-empty">
          <el-icon :size="30"><Warning /></el-icon>
          <p>订单详情加载失败，请稍后重试</p>
          <button type="button" class="btn btn-ghost btn-sm" @click="refreshDrawer">重新加载</button>
        </div>
      </div>
    </el-drawer>
  </div>
</template>

<script setup>
import { computed, onMounted, reactive, ref, watch } from 'vue'
import { useRoute, useRouter } from 'vue-router'
import { ElMessage, ElMessageBox } from 'element-plus'
import {
  cancelOrderByAdmin,
  completeOrder,
  confirmOrder,
  deliverOrder,
  getAdminOrderDetail,
  getOrderStatistics,
  rejectOrder,
  searchOrders
} from '@/api/admin'
import { ORDER_STATUS, PAY_METHOD, money, statusText } from '@/utils/format'

const route = useRoute()
const router = useRouter()

const TABS = [
  { key: null, label: '全部' },
  { key: 2, label: '待接单', countKey: 'toBeConfirmed' },
  { key: 3, label: '待派送', countKey: 'confirmed' },
  { key: 4, label: '服务中', countKey: 'deliveryInProgress' },
  { key: 1, label: '待付款' },
  { key: 5, label: '已完成' },
  { key: 6, label: '已取消' }
]

const defaultTime = [new Date(2000, 1, 1, 0, 0, 0), new Date(2000, 1, 1, 23, 59, 59)]

const loading = ref(false)
const list = ref([])
const total = ref(0)
const acting = ref(null)
const statistics = reactive({ toBeConfirmed: 0, confirmed: 0, deliveryInProgress: 0 })

const drawer = reactive({
  visible: false,
  loading: false,
  order: null,
  size: '520px'
})
const drawerOrderId = ref(null)

function firstQuery(v) {
  if (Array.isArray(v)) return typeof v[0] === 'string' ? v[0] : ''
  return typeof v === 'string' ? v : ''
}

function parseStatus(v) {
  const raw = firstQuery(v)
  if (!raw) return null
  const n = Number(raw)
  return [1, 2, 3, 4, 5, 6].includes(n) ? n : null
}

const query = reactive({
  page: 1,
  pageSize: 10,
  number: firstQuery(route.query.number),
  phone: firstQuery(route.query.phone),
  status: parseStatus(route.query.status),
  timeRange: null
})

const currentTabLabel = computed(() => {
  const hit = TABS.find((t) => t.key === query.status)
  return hit && hit.key !== null ? hit.label : '全部'
})

const rows = computed(() =>
  list.value.map((row) => {
    const raw = String(row.orderDishes || '').replace(/；/g, ';')
    const parts = raw
      .split(';')
      .map((s) => s.trim())
      .filter(Boolean)
    return {
      ...row,
      _lines: parts.slice(0, 2),
      _more: Math.max(0, parts.length - 2),
      _title: parts.length ? parts.join('；') : '—'
    }
  })
)

const detailItems = computed(() => {
  const items = drawer.order?.orderDetailList
  return Array.isArray(items) ? items : []
})

function isBlank(v) {
  return v === null || v === undefined || v === ''
}

function fmtTime(v) {
  if (isBlank(v)) return '—'
  let d
  if (Array.isArray(v)) {
    d = new Date(v[0], (v[1] || 1) - 1, v[2] || 1, v[3] || 0, v[4] || 0, v[5] || 0)
  } else if (typeof v === 'number') {
    d = new Date(v)
  } else {
    d = new Date(String(v).replace(' ', 'T'))
  }
  if (Number.isNaN(d.getTime())) return String(v).replace('T', ' ').slice(0, 16)
  const pad = (n) => String(n).padStart(2, '0')
  return `${d.getFullYear()}-${pad(d.getMonth() + 1)}-${pad(d.getDate())} ${pad(d.getHours())}:${pad(d.getMinutes())}`
}

function payStatusText(s) {
  if (s === 1) return '已支付'
  if (s === 0) return '未支付'
  if (s === 2) return '已退款'
  return '—'
}

function buildParams() {
  const params = { page: query.page, pageSize: query.pageSize }
  const number = (query.number || '').trim()
  const phone = (query.phone || '').trim()
  if (number) params.number = number
  if (phone) params.phone = phone
  if (!isBlank(query.status)) params.status = Number(query.status)
  if (
    Array.isArray(query.timeRange) &&
    query.timeRange.length === 2 &&
    query.timeRange[0] &&
    query.timeRange[1]
  ) {
    params.beginTime = query.timeRange[0]
    params.endTime = query.timeRange[1]
  }
  return params
}

async function load() {
  loading.value = true
  try {
    const data = await searchOrders(buildParams())
    const records = Array.isArray(data?.records) ? data.records : []
    const totalNum = Number(data?.total || 0)
    total.value = totalNum
    if (!records.length && totalNum > 0 && query.page > 1) {
      query.page = Math.max(1, Math.ceil(totalNum / query.pageSize))
      return load()
    }
    list.value = records
  } catch (e) {
    list.value = []
    total.value = 0
  } finally {
    loading.value = false
  }
}

async function loadStats() {
  try {
    const data = await getOrderStatistics()
    statistics.toBeConfirmed = Number(data?.toBeConfirmed || 0)
    statistics.confirmed = Number(data?.confirmed || 0)
    statistics.deliveryInProgress = Number(data?.deliveryInProgress || 0)
  } catch (e) {
    // 统计失败不阻断列表展示
  }
}

async function refreshAll() {
  await Promise.all([load(), loadStats()])
}

function syncUrl() {
  const nextQuery = {}
  if (query.status !== null) nextQuery.status = String(query.status)
  router.replace({ path: '/admin/orders', query: nextQuery })
}

function selectTab(key) {
  if (query.status === key) return
  query.status = key
  query.page = 1
  syncUrl()
  refreshAll()
}

function handleSearch() {
  query.page = 1
  load()
}

function handleReset() {
  query.number = ''
  query.phone = ''
  query.timeRange = null
  query.page = 1
  syncUrl()
  load()
}

function onPageChange(p) {
  query.page = p
  load()
}

/* ---------------- 订单操作 ---------------- */
function isActing(row, action) {
  return acting.value === `${row.id}-${action}`
}

function validReason(v) {
  const s = String(v ?? '').trim()
  if (!s) return '请填写原因'
  if (s.length > 100) return '原因请控制在 100 字以内'
  return true
}

async function runAction(row, action, fn) {
  if (acting.value) return false
  acting.value = `${row.id}-${action}`
  let ok = false
  try {
    await fn()
    ok = true
  } catch (e) {
    ok = false
  } finally {
    acting.value = null
  }
  if (ok) {
    const tasks = [load(), loadStats()]
    if (drawer.visible && drawer.order && drawer.order.id === row.id) {
      tasks.push(refreshDrawer())
    }
    await Promise.all(tasks)
  }
  return ok
}

async function doConfirm(row) {
  await runAction(row, 'confirm', async () => {
    await confirmOrder(row.id)
    ElMessage.success('已接单，请及时安排护理师上门')
  })
}

async function doReject(row) {
  let reason = ''
  try {
    const res = await ElMessageBox.prompt('请输入拒单原因，将同步展示给用户', '拒单', {
      confirmButtonText: '确认拒单',
      cancelButtonText: '再想想',
      inputPlaceholder: '如：护理师排班已满 / 地址超出服务范围',
      inputValidator: validReason
    })
    reason = String(res.value || '').trim()
  } catch (e) {
    return
  }
  await runAction(row, 'reject', async () => {
    await rejectOrder({ id: row.id, rejectionReason: reason })
    ElMessage.success('订单已拒绝')
  })
}

async function doDeliver(row) {
  await runAction(row, 'deliver', async () => {
    await deliverOrder(row.id)
    ElMessage.success('订单已进入服务中，请护理师及时上门')
  })
}

async function doComplete(row) {
  await runAction(row, 'complete', async () => {
    await completeOrder(row.id)
    ElMessage.success('订单已完成')
  })
}

async function doCancel(row) {
  let reason = ''
  try {
    const res = await ElMessageBox.prompt('请输入取消原因，将同步展示给用户', '取消订单', {
      confirmButtonText: '确认取消',
      cancelButtonText: '再想想',
      inputPlaceholder: '如：用户要求取消 / 门店临时闭店',
      inputValidator: validReason
    })
    reason = String(res.value || '').trim()
  } catch (e) {
    return
  }
  await runAction(row, 'cancel', async () => {
    await cancelOrderByAdmin({ id: row.id, cancelReason: reason })
    ElMessage.success('订单已取消')
  })
}

/* ---------------- 详情抽屉 ---------------- */
async function loadDetail(id) {
  drawer.loading = true
  try {
    const data = await getAdminOrderDetail(id)
    if (drawerOrderId.value === id) {
      drawer.order = data || null
    }
  } catch (e) {
    // 拦截器已提示；保留原有详情或展示失败态
  } finally {
    drawer.loading = false
  }
}

async function refreshDrawer() {
  if (drawerOrderId.value === null) return
  await loadDetail(drawerOrderId.value)
}

async function openDetail(row) {
  drawerOrderId.value = row.id
  drawer.order = null
  drawer.size = typeof window !== 'undefined' && window.innerWidth < 620 ? '92%' : '520px'
  drawer.visible = true
  await loadDetail(row.id)
}

async function copyNumber(number) {
  const text = String(number || '')
  if (!text) return
  try {
    if (navigator.clipboard && window.isSecureContext) {
      await navigator.clipboard.writeText(text)
    } else {
      const ta = document.createElement('textarea')
      ta.value = text
      ta.style.position = 'fixed'
      ta.style.opacity = '0'
      document.body.appendChild(ta)
      ta.select()
      document.execCommand('copy')
      document.body.removeChild(ta)
    }
    ElMessage.success('订单号已复制')
  } catch (e) {
    ElMessage.warning('复制失败，请手动选择订单号')
  }
}

// 浏览器前进 / 后退或外部跳转改变 ?status= 时同步 tab
watch(
  () => route.query.status,
  (val) => {
    if (route.path !== '/admin/orders') return
    const parsed = parseStatus(val)
    if (parsed !== query.status) {
      query.status = parsed
      query.page = 1
      refreshAll()
    }
  }
)

onMounted(() => {
  refreshAll()
})
</script>

<style scoped>
.adm-page {
  display: flex;
  flex-direction: column;
  gap: 20px;
  min-width: 0;
}

/* ---------- 标题区 ---------- */
.page-head {
  display: flex;
  align-items: flex-end;
  justify-content: space-between;
  gap: 16px;
  flex-wrap: wrap;
  padding: 0 0 20px;
  border-bottom: 1px solid var(--c-line);
}
.head-main {
  min-width: 0;
}
.page-head h1 {
  font-family: var(--font-display);
  font-size: 28px;
  font-weight: 800;
  letter-spacing: -0.02em;
  color: var(--c-ink);
  line-height: 1.2;
}
.page-head p {
  margin-top: 8px;
  color: var(--c-muted);
  font-size: 13.5px;
}
.head-actions {
  display: flex;
  align-items: center;
  gap: 8px;
  flex-shrink: 0;
}

/* ---------- 表格卡片 ---------- */
.table-card {
  background: var(--c-surface);
  border: 1px solid var(--c-line);
  border-radius: var(--radius-lg);
  min-width: 0;
  overflow: hidden;
}

/* 状态 Tabs：细线 Tab */
.status-tabs {
  display: flex;
  align-items: center;
  gap: 22px;
  padding: 0 20px;
  border-bottom: 1px solid var(--c-line);
  overflow-x: auto;
  scrollbar-width: none;
}
.status-tabs::-webkit-scrollbar {
  display: none;
}
.stab {
  position: relative;
  display: inline-flex;
  align-items: center;
  gap: 6px;
  height: 48px;
  padding: 0;
  border: none;
  background: transparent;
  color: var(--c-muted);
  font-size: 13.5px;
  font-weight: 600;
  font-family: inherit;
  cursor: pointer;
  white-space: nowrap;
  transition: color 0.16s ease;
}
.stab:hover {
  color: var(--c-ink);
}
.stab.active {
  color: var(--c-ink);
  font-weight: 800;
}
.stab.active::after {
  content: '';
  position: absolute;
  left: 0;
  right: 0;
  bottom: -1px;
  height: 2px;
  background: var(--c-primary);
}
.stab-count {
  font-size: 11.5px;
  font-weight: 700;
  color: var(--c-faint);
  font-variant-numeric: tabular-nums;
}
.stab.active .stab-count {
  color: var(--c-ink-2);
}

/* 筛选区 */
.filter-bar {
  display: flex;
  flex-wrap: wrap;
  align-items: center;
  gap: 10px 12px;
  padding: 16px 20px;
  border-bottom: 1px solid var(--c-line);
}
.filter-item {
  width: 180px;
}
.date-range {
  width: 360px !important;
}
.filter-actions {
  display: flex;
  align-items: center;
  gap: 8px;
  margin-left: auto;
}

.table-bar {
  display: flex;
  align-items: center;
  justify-content: space-between;
  gap: 12px;
  padding: 14px 20px 6px;
  flex-wrap: wrap;
}
.bar-left {
  display: flex;
  align-items: baseline;
  gap: 10px;
}
.bar-title {
  font-size: 15px;
  font-weight: 800;
  color: var(--c-ink);
}
.bar-count {
  font-size: 12px;
  font-weight: 600;
  color: var(--c-muted);
}
.bar-tip {
  font-size: 12px;
  color: var(--c-muted);
}
.table-body {
  padding: 0 12px;
}
.table-foot {
  display: flex;
  justify-content: flex-end;
  padding: 14px 20px 18px;
}

/* ---------- 单元格 ---------- */
.num-link {
  border: none;
  background: transparent;
  padding: 0;
  font-family: inherit;
  font-size: 13px;
  font-weight: 700;
  color: var(--c-ink);
  cursor: pointer;
  font-variant-numeric: tabular-nums;
  text-align: left;
}
.num-link:hover {
  color: var(--c-primary);
  text-decoration: underline;
}
.cust {
  display: flex;
  flex-direction: column;
  line-height: 1.4;
  min-width: 0;
}
.cust strong {
  font-size: 13.5px;
  font-weight: 700;
  color: var(--c-ink);
  white-space: nowrap;
  overflow: hidden;
  text-overflow: ellipsis;
}
.cust small {
  font-size: 12px;
  color: var(--c-ink-2);
  font-variant-numeric: tabular-nums;
  white-space: nowrap;
  overflow: hidden;
  text-overflow: ellipsis;
}
.cust small.sub {
  font-size: 11.5px;
  color: var(--c-muted);
}
.dishes {
  display: flex;
  flex-direction: column;
  gap: 1px;
  min-width: 0;
}
.dish-line {
  font-size: 12.5px;
  color: var(--c-ink-2);
  white-space: nowrap;
  overflow: hidden;
  text-overflow: ellipsis;
  max-width: 100%;
}
.dish-more {
  font-size: 11.5px;
  color: var(--c-muted);
  font-weight: 600;
}
.muted {
  color: var(--c-muted);
}
.amount {
  font-weight: 700;
  color: var(--c-ink);
  font-variant-numeric: tabular-nums;
}
.time-text {
  font-size: 12.5px;
  color: var(--c-ink-2);
  white-space: nowrap;
  font-variant-numeric: tabular-nums;
}

/* 订单状态：圆点 + 文字 */
.st {
  display: inline-flex;
  align-items: center;
  gap: 6px;
  font-size: 12.5px;
  font-weight: 600;
  color: var(--c-ink-2);
  white-space: nowrap;
}
.st i {
  width: 6px;
  height: 6px;
  border-radius: 50%;
  background: var(--c-muted);
  flex-shrink: 0;
}
.st-1 i { background: var(--c-sun); }
.st-2 i { background: var(--c-primary); }
.st-3 i { background: var(--c-info); }
.st-4 i { background: var(--c-accent); }
.st-5 i { background: var(--c-success); }
.st-6 i { background: var(--c-faint); }

/* 操作列：文字按钮 */
.op-cell {
  display: flex;
  align-items: center;
  gap: 12px;
  flex-wrap: nowrap;
}
.op-cell :deep(.el-button) {
  height: auto;
  padding: 0;
  margin: 0;
  font-size: 13px;
  font-weight: 700;
}
.op-cell :deep(.el-button.is-disabled) {
  opacity: 0.45;
}
.op-cell :deep(.el-button.op-view) {
  color: var(--c-ink-2);
}
.op-cell :deep(.el-button.op-view:hover) {
  color: var(--c-ink);
}

/* ---------- 详情抽屉 ---------- */
.drawer-wrap {
  display: flex;
  flex-direction: column;
  gap: 16px;
  min-height: 220px;
}
.od-head {
  padding: 16px 0 18px;
  border-bottom: 1px solid var(--c-line);
}
.od-head-top {
  display: flex;
  align-items: center;
  gap: 10px;
  flex-wrap: wrap;
}
.od-desc {
  font-size: 12px;
  color: var(--c-muted);
  line-height: 1.5;
}
.od-num {
  display: flex;
  align-items: center;
  gap: 12px;
  flex-wrap: wrap;
  margin-top: 12px;
}
.od-num strong {
  font-size: 20px;
  font-weight: 800;
  letter-spacing: -0.01em;
  color: var(--c-ink);
  font-variant-numeric: tabular-nums;
}
.copy-btn {
  height: 28px;
  padding: 0 10px;
  border-radius: var(--radius-sm);
  border: 1px solid var(--c-line-strong);
  background: var(--c-surface);
  color: var(--c-ink-2);
  font-size: 12px;
  font-weight: 700;
  font-family: inherit;
  cursor: pointer;
  transition: border-color 0.16s ease, color 0.16s ease;
}
.copy-btn:hover {
  border-color: var(--c-ink);
  color: var(--c-ink);
}
.od-time {
  margin-top: 8px;
  font-size: 12px;
  color: var(--c-muted);
  font-variant-numeric: tabular-nums;
}

.od-sec {
  padding: 0 0 18px;
  border-bottom: 1px solid var(--c-line);
}
.od-sec:last-of-type {
  border-bottom: none;
}
.od-sec h4 {
  display: flex;
  align-items: center;
  gap: 6px;
  margin-bottom: 12px;
  font-size: 13.5px;
  font-weight: 800;
  color: var(--c-ink);
}
.od-sec h4 .el-icon {
  color: var(--c-muted);
  font-size: 15px;
}
.od-grid {
  display: grid;
  grid-template-columns: repeat(2, minmax(0, 1fr));
  gap: 12px 16px;
  margin: 0;
}
.od-grid > div {
  min-width: 0;
}
.od-grid .full {
  grid-column: 1 / -1;
}
.od-grid dt {
  font-size: 11.5px;
  color: var(--c-muted);
  font-weight: 600;
  margin-bottom: 2px;
}
.od-grid dd {
  margin: 0;
  font-size: 13px;
  color: var(--c-ink);
  word-break: break-all;
  line-height: 1.5;
}
.od-grid dd.strong {
  font-weight: 800;
  font-variant-numeric: tabular-nums;
}
.od-grid dd.primary {
  color: var(--c-primary-strong);
  font-size: 15px;
}
.od-grid dd.danger {
  color: var(--c-danger);
}

.od-items {
  display: flex;
  flex-direction: column;
}
.od-items li {
  display: flex;
  align-items: center;
  gap: 12px;
  padding: 10px 0;
  border-top: 1px solid var(--c-line);
}
.od-items li:first-child {
  border-top: none;
  padding-top: 0;
}
.od-item-img {
  width: 48px;
  height: 48px;
  border-radius: var(--radius-sm);
  object-fit: cover;
  flex-shrink: 0;
  background: var(--c-bg-soft);
  border: 1px solid var(--c-line);
}
.od-item-img.ph {
  display: grid;
  place-items: center;
  color: var(--c-faint);
  font-size: 18px;
}
.od-item-main {
  flex: 1;
  min-width: 0;
  display: flex;
  flex-direction: column;
  line-height: 1.4;
}
.od-item-main strong {
  font-size: 13px;
  font-weight: 700;
  color: var(--c-ink);
  word-break: break-all;
}
.od-item-main small {
  margin-top: 2px;
  font-size: 11.5px;
  color: var(--c-muted);
}
.od-item-side {
  display: flex;
  flex-direction: column;
  align-items: flex-end;
  line-height: 1.4;
  flex-shrink: 0;
}
.od-item-side span {
  font-size: 13px;
  font-weight: 700;
  color: var(--c-ink);
  font-variant-numeric: tabular-nums;
}
.od-item-side small {
  font-size: 11.5px;
  color: var(--c-muted);
}
.od-empty-line {
  font-size: 12.5px;
  color: var(--c-muted);
  padding: 6px 0;
}

.od-actions {
  position: sticky;
  bottom: 0;
  z-index: 2;
  display: flex;
  align-items: center;
  gap: 10px;
  margin-top: 2px;
  padding: 14px 0 6px;
  background: var(--c-surface);
}
.od-actions .btn {
  flex: 1;
}
.od-done {
  width: 100%;
  text-align: center;
  padding: 10px 12px;
  border: 1px solid var(--c-line);
  border-radius: var(--radius-sm);
  background: var(--c-surface-2);
  color: var(--c-muted);
  font-size: 12.5px;
  font-weight: 600;
}

.drawer-empty {
  display: flex;
  flex-direction: column;
  align-items: center;
  gap: 10px;
  padding: 48px 0;
  color: var(--c-muted);
  font-size: 13px;
}
.drawer-empty .el-icon {
  color: var(--c-faint);
}

@media (max-width: 900px) {
  .date-range {
    width: 100% !important;
  }
  .filter-item {
    flex: 1 1 150px;
    width: auto;
  }
  .filter-actions {
    margin-left: 0;
    width: 100%;
  }
  .filter-actions .btn {
    flex: 1;
  }
  .table-foot {
    justify-content: center;
    padding: 12px 12px 16px;
  }
  .page-head h1 {
    font-size: 24px;
  }
  .head-actions {
    width: 100%;
  }
  .head-actions .btn {
    flex: 1;
  }
}
@media (max-width: 560px) {
  .od-grid {
    grid-template-columns: minmax(0, 1fr);
  }
  .status-tabs {
    gap: 18px;
    padding: 0 16px;
  }
  .filter-bar {
    padding: 14px 16px;
  }
  .table-bar {
    padding: 12px 16px 4px;
  }
  .table-body {
    padding: 0 4px;
  }
}
</style>
