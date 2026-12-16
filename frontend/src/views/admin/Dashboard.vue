<template>
  <div class="dash">
    <!-- 标题区 -->
    <header class="page-head">
      <div class="head-main">
        <h1>{{ greeting }}，{{ adminStore.displayName }}</h1>
        <p>{{ dateText }} · 友喵护理中心（广州天河）今日运营概览</p>
      </div>
      <div class="head-actions">
        <router-link to="/admin/orders?status=2" class="btn btn-primary btn-sm">处理待接单</router-link>
        <button type="button" class="btn btn-ghost btn-sm" :disabled="loading" @click="loadAll">
          <el-icon><Refresh /></el-icon>
          刷新数据
        </button>
      </div>
    </header>

    <!-- 门店状态行 -->
    <div class="shop-line" :class="{ off: shopOpen === false }">
      <span class="dot" :class="shopOpen === null ? '' : shopOpen ? 'on' : 'off'"></span>
      <strong>{{ shopOpen === null ? '店铺状态读取中' : shopOpen ? '店铺营业中' : '店铺休息中' }}</strong>
      <span class="shop-note">{{
        shopOpen === false ? '用户可照常浏览下单，护理师上线后接单' : '用户端正常接单，护理师可安排上门服务'
      }}</span>
      <router-link to="/admin/orders?status=2" class="shop-go">
        待接单 {{ stats.toBeConfirmed }} 单
        <el-icon><ArrowRight /></el-icon>
      </router-link>
    </div>

    <div v-if="loadError" class="load-tip">
      <el-icon><Warning /></el-icon>
      <span>部分数据加载失败，可能后端服务暂时不可用。</span>
      <button type="button" class="btn btn-ghost btn-sm" @click="loadAll">重新加载</button>
    </div>

    <!-- 统计卡片 -->
    <section class="kpi-grid">
      <article v-for="k in kpis" :key="k.key" class="kpi-card">
        <span class="kpi-label">{{ k.label }}</span>
        <strong class="kpi-value num">{{ k.value }}</strong>
        <span class="kpi-desc">{{ k.desc }}</span>
      </article>
    </section>

    <!-- 最近订单 + 侧栏 -->
    <section class="dash-grid">
      <div class="panel recent-panel">
        <div class="panel-head">
          <div>
            <h3>最近订单</h3>
            <p>最新 6 笔订单 · 点击订单号或「查看」可定位到订单管理</p>
          </div>
          <router-link to="/admin/orders" class="head-link">
            全部订单
            <el-icon><ArrowRight /></el-icon>
          </router-link>
        </div>

        <el-table :data="recentRows" v-loading="loading" row-key="id" empty-text="暂无订单数据">
          <el-table-column label="订单号 / 时间" min-width="120">
            <template #default="{ row }">
              <div class="cust">
                <button type="button" class="num-link" @click="goOrderNumber(row.number)">{{ row.number }}</button>
                <small>{{ fmtTime(row.orderTime) }}</small>
              </div>
            </template>
          </el-table-column>
          <el-table-column label="收货人" width="92">
            <template #default="{ row }">
              <div class="cust">
                <strong>{{ row.consignee || row.userName || '—' }}</strong>
                <small>{{ row.phone || '—' }}</small>
              </div>
            </template>
          </el-table-column>
          <el-table-column label="商品 / 服务" min-width="130">
            <template #default="{ row }">
              <div class="dishes" :title="row._title">
                <span v-for="(line, i) in row._lines" :key="i" class="dish-line">{{ line }}</span>
                <span v-if="row._more > 0" class="dish-more">等 {{ row._lines.length + row._more }} 件</span>
                <span v-if="!row._lines.length" class="muted">—</span>
              </div>
            </template>
          </el-table-column>
          <el-table-column label="金额" width="84" align="right">
            <template #default="{ row }">
              <span class="amount">¥{{ money(row.amount) }}</span>
            </template>
          </el-table-column>
          <el-table-column label="状态" width="80">
            <template #default="{ row }">
              <span class="st" :class="'st-' + row.status"><i></i>{{ statusText(row.status) }}</span>
            </template>
          </el-table-column>
          <el-table-column label="操作" width="60" align="right">
            <template #default="{ row }">
              <el-button link type="primary" @click="goOrderNumber(row.number)">查看</el-button>
            </template>
          </el-table-column>
        </el-table>
      </div>

      <div class="side-col">
        <!-- 待处理事项 -->
        <div class="panel">
          <div class="panel-head">
            <div>
              <h3>待处理事项</h3>
              <p>点击即可进入对应状态的订单列表</p>
            </div>
          </div>
          <div class="todo-list">
            <button type="button" class="todo-item" @click="goOrders(2)">
              <span class="todo-txt">
                <strong>待接单</strong>
                <small>用户已支付，等待门店确认接单</small>
              </span>
              <span class="todo-num num">{{ stats.toBeConfirmed }}</span>
              <el-icon class="todo-arrow"><ArrowRight /></el-icon>
            </button>
            <button type="button" class="todo-item" @click="goOrders(3)">
              <span class="todo-txt">
                <strong>待派送 / 已接单</strong>
                <small>已接单，等待安排护理师出发</small>
              </span>
              <span class="todo-num num">{{ stats.confirmed }}</span>
              <el-icon class="todo-arrow"><ArrowRight /></el-icon>
            </button>
            <button type="button" class="todo-item" @click="goOrders(4)">
              <span class="todo-txt">
                <strong>服务中</strong>
                <small>护理师上门服务进行中</small>
              </span>
              <span class="todo-num num">{{ stats.deliveryInProgress }}</span>
              <el-icon class="todo-arrow"><ArrowRight /></el-icon>
            </button>
          </div>
        </div>

        <!-- 快捷操作 -->
        <div class="panel">
          <div class="panel-head">
            <div>
              <h3>快捷操作</h3>
              <p>常用运营入口</p>
            </div>
          </div>
          <div class="quick-grid">
            <router-link to="/admin/products?action=add" class="quick-item">
              <el-icon><Plus /></el-icon>
              <span>新增商品</span>
            </router-link>
            <router-link to="/admin/services?action=add" class="quick-item">
              <el-icon><MagicStick /></el-icon>
              <span>新增护理套餐</span>
            </router-link>
            <router-link to="/admin/categories" class="quick-item">
              <el-icon><CollectionTag /></el-icon>
              <span>分类管理</span>
            </router-link>
            <router-link to="/admin/users" class="quick-item">
              <el-icon><User /></el-icon>
              <span>用户管理</span>
            </router-link>
          </div>
        </div>

        <!-- 小贴士 -->
        <div class="panel">
          <div class="panel-head">
            <div>
              <h3>运营小贴士</h3>
            </div>
          </div>
          <ul class="note-list">
            <li>演示环境为模拟支付，用户付款后订单进入「待接单」。</li>
            <li>订单流转：待接单 → 已接单 → 服务中 → 已完成。</li>
            <li>起售中的商品或套餐需先停售才能删除；新增分类与员工默认启用，可在列表中随时启用或禁用。</li>
          </ul>
        </div>
      </div>
    </section>
  </div>
</template>

<script setup>
import { computed, onMounted, reactive, ref } from 'vue'
import { useRouter } from 'vue-router'
import {
  getAdminShopStatus,
  getDishPage,
  getOrderStatistics,
  getSetmealPage,
  getUserPage,
  searchOrders
} from '@/api/admin'
import { useAdminStore } from '@/stores/admin'
import { money, statusText } from '@/utils/format'

const router = useRouter()
const adminStore = useAdminStore()

const loading = ref(true)
const loadError = ref(false)
const shopOpen = ref(null)
const recentOrders = ref([])
const stats = reactive({ toBeConfirmed: 0, confirmed: 0, deliveryInProgress: 0 })
const counts = reactive({ orders: 0, users: 0, dishes: 0, setmeals: 0 })

const greeting = computed(() => {
  const h = new Date().getHours()
  if (h < 6) return '夜深了'
  if (h < 12) return '早上好'
  if (h < 18) return '下午好'
  return '晚上好'
})

const dateText = (() => {
  const d = new Date()
  const weekdays = ['星期日', '星期一', '星期二', '星期三', '星期四', '星期五', '星期六']
  return `${d.getFullYear()}年${d.getMonth() + 1}月${d.getDate()}日 ${weekdays[d.getDay()]}`
})()

const kpis = computed(() => [
  {
    key: 'orders',
    label: '订单总数',
    value: counts.orders,
    desc: '全部状态订单累计，含待付款与已完成'
  },
  {
    key: 'users',
    label: '注册用户',
    value: counts.users,
    desc: '已注册的友喵会员'
  },
  {
    key: 'dishes',
    label: '在售商品',
    value: counts.dishes,
    desc: '含宠物好物与单项护理'
  },
  {
    key: 'setmeals',
    label: '护理套餐',
    value: counts.setmeals,
    desc: '可预约的上门护理组合'
  }
])

const recentRows = computed(() =>
  recentOrders.value.map((row) => {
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

function fmtTime(v) {
  if (v === null || v === undefined || v === '') return '—'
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

function goOrders(status) {
  router.push({ path: '/admin/orders', query: { status: String(status) } })
}

function goOrderNumber(number) {
  router.push({ path: '/admin/orders', query: { number: String(number) } })
}

async function loadAll() {
  loading.value = true
  loadError.value = false
  const results = await Promise.allSettled([
    getOrderStatistics(),
    searchOrders({ page: 1, pageSize: 6 }),
    getDishPage({ page: 1, pageSize: 1 }),
    getSetmealPage({ page: 1, pageSize: 1 }),
    getUserPage({ page: 1, pageSize: 1 }),
    getAdminShopStatus()
  ])
  const [st, recent, dish, setmeal, user, shop] = results
  let failed = 0

  if (st.status === 'fulfilled' && st.value) {
    stats.toBeConfirmed = Number(st.value.toBeConfirmed || 0)
    stats.confirmed = Number(st.value.confirmed || 0)
    stats.deliveryInProgress = Number(st.value.deliveryInProgress || 0)
  } else {
    failed += 1
  }

  if (recent.status === 'fulfilled' && recent.value) {
    recentOrders.value = Array.isArray(recent.value.records) ? recent.value.records : []
    counts.orders = Number(recent.value.total || 0)
  } else {
    recentOrders.value = []
    failed += 1
  }

  if (dish.status === 'fulfilled' && dish.value) {
    counts.dishes = Number(dish.value.total || 0)
  } else {
    failed += 1
  }

  if (setmeal.status === 'fulfilled' && setmeal.value) {
    counts.setmeals = Number(setmeal.value.total || 0)
  } else {
    failed += 1
  }

  if (user.status === 'fulfilled' && user.value) {
    counts.users = Number(user.value.total || 0)
  } else {
    failed += 1
  }

  if (shop.status === 'fulfilled') {
    shopOpen.value = Number(shop.value) === 1
  } else {
    shopOpen.value = null
    failed += 1
  }

  loadError.value = failed > 0
  loading.value = false
}

onMounted(loadAll)
</script>

<style scoped>
.dash {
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
  line-height: 1.2;
  color: var(--c-ink);
}
.page-head p {
  margin-top: 8px;
  font-size: 13.5px;
  color: var(--c-muted);
}
.head-actions {
  display: flex;
  align-items: center;
  gap: 8px;
  flex-shrink: 0;
}

/* ---------- 门店状态行 ---------- */
.shop-line {
  display: flex;
  align-items: center;
  gap: 10px;
  flex-wrap: wrap;
  padding: 12px 16px;
  background: var(--c-surface);
  border: 1px solid var(--c-line);
  border-radius: var(--radius);
}
.shop-line strong {
  font-size: 13.5px;
  font-weight: 800;
  color: var(--c-ink);
}
.shop-note {
  font-size: 12.5px;
  color: var(--c-muted);
  min-width: 0;
}
.shop-go {
  display: inline-flex;
  align-items: center;
  gap: 4px;
  margin-left: auto;
  font-size: 12.5px;
  font-weight: 700;
  color: var(--c-ink);
  white-space: nowrap;
  transition: color 0.16s ease;
}
.shop-go:hover {
  color: var(--c-primary);
}

.load-tip {
  display: flex;
  align-items: center;
  gap: 10px;
  flex-wrap: wrap;
  padding: 12px 16px;
  border: 1px solid var(--c-line);
  border-radius: var(--radius);
  background: var(--c-surface-2);
  color: var(--c-ink-2);
  font-size: 13px;
  font-weight: 600;
}
.load-tip .btn {
  margin-left: auto;
}

/* ---------- 统计卡片 ---------- */
.kpi-grid {
  display: grid;
  grid-template-columns: repeat(4, minmax(0, 1fr));
  gap: 12px;
}
.kpi-card {
  display: flex;
  flex-direction: column;
  gap: 6px;
  padding: 18px 20px;
  background: var(--c-surface);
  border: 1px solid var(--c-line);
  border-radius: var(--radius-lg);
  min-width: 0;
}
.kpi-label {
  font-size: 12px;
  font-weight: 700;
  letter-spacing: 0.02em;
  color: var(--c-muted);
}
.kpi-value {
  font-size: 30px;
  font-weight: 800;
  line-height: 1.1;
  letter-spacing: -0.02em;
  color: var(--c-ink);
  font-variant-numeric: tabular-nums;
}
.kpi-desc {
  font-size: 11.5px;
  line-height: 1.5;
  color: var(--c-muted);
}

/* ---------- 主栅格 ---------- */
.dash-grid {
  display: grid;
  grid-template-columns: minmax(0, 2fr) minmax(0, 1fr);
  gap: 16px;
  align-items: start;
}
.side-col {
  display: flex;
  flex-direction: column;
  gap: 16px;
  min-width: 0;
}
.panel {
  background: var(--c-surface);
  border: 1px solid var(--c-line);
  border-radius: var(--radius-lg);
  min-width: 0;
  overflow: hidden;
}
.panel-head {
  display: flex;
  align-items: flex-start;
  justify-content: space-between;
  gap: 12px;
  padding: 16px 20px;
  border-bottom: 1px solid var(--c-line);
}
.panel-head h3 {
  font-size: 15px;
  font-weight: 800;
  color: var(--c-ink);
  line-height: 1.3;
}
.panel-head p {
  margin-top: 3px;
  font-size: 12px;
  color: var(--c-muted);
}
.panel-head .head-link {
  flex-shrink: 0;
  font-size: 12.5px;
}

/* 最近订单表格单元 */
.recent-panel :deep(.el-table) {
  padding: 4px 8px 8px;
}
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
  color: var(--c-muted);
  font-variant-numeric: tabular-nums;
  white-space: nowrap;
  overflow: hidden;
  text-overflow: ellipsis;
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

/* 待处理事项 */
.todo-list {
  display: flex;
  flex-direction: column;
}
.todo-item {
  display: flex;
  align-items: center;
  gap: 12px;
  width: 100%;
  padding: 14px 20px;
  border: none;
  border-bottom: 1px solid var(--c-line);
  background: transparent;
  text-align: left;
  font-family: inherit;
  cursor: pointer;
  transition: background 0.16s ease;
}
.todo-item:last-child {
  border-bottom: none;
}
.todo-item:hover {
  background: var(--c-surface-2);
}
.todo-txt {
  flex: 1;
  min-width: 0;
  display: flex;
  flex-direction: column;
  line-height: 1.4;
}
.todo-txt strong {
  font-size: 13.5px;
  font-weight: 700;
  color: var(--c-ink);
}
.todo-txt small {
  font-size: 12px;
  color: var(--c-muted);
  white-space: nowrap;
  overflow: hidden;
  text-overflow: ellipsis;
}
.todo-num {
  font-size: 20px;
  font-weight: 800;
  line-height: 1;
  color: var(--c-ink);
  font-variant-numeric: tabular-nums;
  flex-shrink: 0;
  min-width: 26px;
  text-align: right;
}
.todo-arrow {
  font-size: 13px;
  color: var(--c-faint);
  flex-shrink: 0;
}
.todo-item:hover .todo-arrow {
  color: var(--c-ink);
}

/* 快捷操作 */
.quick-grid {
  display: grid;
  grid-template-columns: repeat(2, minmax(0, 1fr));
  gap: 8px;
  padding: 16px 20px 20px;
}
.quick-item {
  display: flex;
  align-items: center;
  gap: 8px;
  height: 42px;
  padding: 0 12px;
  border: 1px solid var(--c-line);
  border-radius: var(--radius-sm);
  background: var(--c-surface);
  font-size: 13px;
  font-weight: 600;
  color: var(--c-ink-2);
  transition: border-color 0.16s ease, color 0.16s ease, background 0.16s ease;
}
.quick-item .el-icon {
  font-size: 15px;
  color: var(--c-muted);
  flex-shrink: 0;
}
.quick-item:hover {
  border-color: var(--c-ink);
  color: var(--c-ink);
  background: var(--c-surface-2);
}

/* 小贴士 */
.note-list {
  display: flex;
  flex-direction: column;
  gap: 8px;
  padding: 16px 20px 20px;
}
.note-list li {
  position: relative;
  padding-left: 14px;
  font-size: 12.5px;
  line-height: 1.65;
  color: var(--c-ink-2);
}
.note-list li::before {
  content: '';
  position: absolute;
  left: 0;
  top: 8px;
  width: 4px;
  height: 4px;
  border-radius: 50%;
  background: var(--c-faint);
}

@media (max-width: 1180px) {
  .kpi-grid {
    grid-template-columns: repeat(2, minmax(0, 1fr));
  }
  .dash-grid {
    grid-template-columns: minmax(0, 1fr);
  }
  .side-col {
    display: grid;
    grid-template-columns: repeat(2, minmax(0, 1fr));
    align-items: start;
  }
  .side-col .panel:last-child {
    grid-column: 1 / -1;
  }
}
@media (max-width: 760px) {
  .page-head h1 {
    font-size: 24px;
  }
  .head-actions {
    width: 100%;
  }
  .head-actions .btn {
    flex: 1;
  }
  .shop-go {
    margin-left: 0;
  }
  .side-col {
    grid-template-columns: minmax(0, 1fr);
  }
}
@media (max-width: 520px) {
  .kpi-grid {
    grid-template-columns: minmax(0, 1fr);
  }
  .quick-grid {
    grid-template-columns: minmax(0, 1fr);
  }
}
</style>
