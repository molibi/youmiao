<template>
  <div class="adm-page">
    <!-- 页头 -->
    <header class="page-head">
      <div class="ph-main">
        <h1>用户管理</h1>
        <p>查看商城注册用户资料，按昵称、手机号与账号状态筛选，可启用或禁用用户账号。</p>
      </div>
      <div class="ph-actions">
        <button type="button" class="btn btn-ghost btn-sm" :disabled="loading" @click="load">
          <el-icon><Refresh /></el-icon>
          刷新列表
        </button>
      </div>
    </header>

    <!-- 列表卡片：筛选 + 表格 -->
    <section class="adm-card">
      <div class="filter-bar">
        <el-input
          v-model="query.name"
          class="filter-item"
          placeholder="昵称 / 姓名"
          clearable
          @keyup.enter="handleSearch"
          @clear="handleSearch"
        >
          <template #prefix><el-icon><Search /></el-icon></template>
        </el-input>

        <el-input
          v-model="query.phone"
          class="filter-item"
          placeholder="手机号"
          clearable
          @keyup.enter="handleSearch"
          @clear="handleSearch"
        >
          <template #prefix><el-icon><Phone /></el-icon></template>
        </el-input>

        <el-select v-model="query.status" class="filter-item small" placeholder="全部状态" clearable @change="handleSearch">
          <el-option label="正常" :value="1" />
          <el-option label="已禁用" :value="0" />
        </el-select>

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
          <span class="bar-title">用户列表</span>
          <span class="bar-count">共 {{ total }} 位</span>
        </div>
        <span class="bar-tip">禁用后该用户将无法正常登录与下单，请谨慎操作</span>
      </div>

      <el-table :data="list" v-loading="loading" row-key="id" empty-text="暂无符合条件的用户">
        <el-table-column label="ID" width="70">
          <template #default="{ row }">
            <span class="id-text">#{{ row.id }}</span>
          </template>
        </el-table-column>

        <el-table-column label="头像" width="76">
          <template #default="{ row }">
            <el-avatar :size="40" :src="row.avatar || '/images/p-teaser.jpg'" class="u-avatar">
              <el-icon><UserFilled /></el-icon>
            </el-avatar>
          </template>
        </el-table-column>

        <el-table-column label="昵称" min-width="150">
          <template #default="{ row }">
            <div class="name-cell">
              <strong>{{ row.name || '喵友' }}</strong>
              <small>{{ row.idNumber ? '已实名认证' : '普通会员' }}</small>
            </div>
          </template>
        </el-table-column>

        <el-table-column label="手机号" width="136">
          <template #default="{ row }">
            <span class="phone-text">{{ row.phone || '—' }}</span>
          </template>
        </el-table-column>

        <el-table-column label="性别" width="84">
          <template #default="{ row }">
            <span class="sex-text" :class="sexClass(row.sex)">{{ sexText(row.sex) }}</span>
          </template>
        </el-table-column>

        <el-table-column label="注册时间" width="146">
          <template #default="{ row }">
            <span class="time-text">{{ fmtTime(row.createTime) }}</span>
          </template>
        </el-table-column>

        <el-table-column label="状态" width="118">
          <template #default="{ row }">
            <div class="status-cell">
              <el-switch
                :model-value="row.status === 1"
                :loading="switchingId === row.id"
                :disabled="switchingId !== null && switchingId !== row.id"
                :before-change="() => beforeStatusChange(row)"
              />
              <span class="status-text" :class="{ on: row.status === 1 }">{{ row.status === 1 ? '正常' : '已禁用' }}</span>
            </div>
          </template>
        </el-table-column>

        <el-table-column label="操作" width="96" fixed="right">
          <template #default="{ row }">
            <el-button link type="primary" @click="openDetail(row)">查看</el-button>
          </template>
        </el-table-column>
      </el-table>

      <div class="table-foot">
        <el-pagination
          background
          layout="total, prev, pager, next, jumper"
          :total="total"
          :current-page="query.page"
          :page-size="query.pageSize"
          @current-change="onPageChange"
        />
      </div>
    </section>

    <!-- 用户详情弹窗 -->
    <el-dialog v-model="detailVisible" title="用户详情" :width="dialogWidth" :close-on-click-modal="false">
      <div class="detail-body" v-if="currentUser">
        <div class="u-card">
          <el-avatar :size="56" :src="currentUser.avatar || '/images/p-teaser.jpg'" class="u-card-avatar">
            <el-icon :size="22"><UserFilled /></el-icon>
          </el-avatar>
          <div class="u-card-main">
            <strong>{{ currentUser.name || '喵友' }}</strong>
            <span class="u-card-phone">
              <el-icon><Phone /></el-icon>
              {{ currentUser.phone || '未绑定手机号' }}
            </span>
            <div class="u-card-tags">
              <span class="sex-text" :class="sexClass(currentUser.sex)">{{ sexText(currentUser.sex) }}</span>
              <span class="dot" :class="currentUser.status === 1 ? 'on' : 'off'"></span>
              <span class="status-text" :class="{ on: currentUser.status === 1 }">
                {{ currentUser.status === 1 ? '账号正常' : '账号已禁用' }}
              </span>
            </div>
          </div>
        </div>

        <dl class="u-grid">
          <div>
            <dt>用户 ID</dt>
            <dd>#{{ currentUser.id }}</dd>
          </div>
          <div>
            <dt>手机号</dt>
            <dd>{{ currentUser.phone || '—' }}</dd>
          </div>
          <div>
            <dt>性别</dt>
            <dd>{{ sexText(currentUser.sex) }}</dd>
          </div>
          <div>
            <dt>账号状态</dt>
            <dd>{{ currentUser.status === 1 ? '正常' : '已禁用' }}</dd>
          </div>
          <div class="full">
            <dt>注册时间</dt>
            <dd>{{ fmtTime(currentUser.createTime) }}</dd>
          </div>
          <div class="full">
            <dt>头像地址</dt>
            <dd class="break">{{ currentUser.avatar || '—' }}</dd>
          </div>
        </dl>

        <div class="detail-tip">
          <el-icon><Warning /></el-icon>
          <span>用户订单可在订单管理中按手机号 {{ currentUser.phone || '（用户手机号）' }} 检索。</span>
        </div>
      </div>

      <template #footer>
        <div class="dlg-foot">
          <button type="button" class="btn btn-ghost btn-sm" @click="detailVisible = false">关闭</button>
          <button
            type="button"
            class="btn btn-primary btn-sm"
            :disabled="!currentUser || !currentUser.phone"
            @click="goUserOrders"
          >
            查看 TA 的订单
          </button>
        </div>
      </template>
    </el-dialog>
  </div>
</template>

<script setup>
import { onMounted, reactive, ref } from 'vue'
import { useRouter } from 'vue-router'
import { ElMessage } from 'element-plus'
import { getUserPage, setUserStatus } from '@/api/admin'

const router = useRouter()

const loading = ref(false)
const list = ref([])
const total = ref(0)
const switchingId = ref(null)

const query = reactive({
  page: 1,
  pageSize: 10,
  name: '',
  phone: '',
  status: null
})

const detailVisible = ref(false)
const dialogWidth = ref('520px')
const currentUser = ref(null)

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

function sexText(sex) {
  const s = String(sex)
  if (s === '1') return '男'
  if (s === '0') return '女'
  return '未知'
}

function sexClass(sex) {
  const s = String(sex)
  if (s === '1') return 'male'
  if (s === '0') return 'female'
  return 'unknown'
}

function buildParams() {
  const params = { page: query.page, pageSize: query.pageSize }
  const name = (query.name || '').trim()
  const phone = (query.phone || '').trim()
  if (name) params.name = name
  if (phone) params.phone = phone
  if (!isBlank(query.status)) params.status = Number(query.status)
  return params
}

async function load() {
  loading.value = true
  try {
    const data = await getUserPage(buildParams())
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

function handleSearch() {
  query.page = 1
  load()
}

function handleReset() {
  query.name = ''
  query.phone = ''
  query.status = null
  query.page = 1
  load()
}

function onPageChange(p) {
  query.page = p
  load()
}

async function beforeStatusChange(row) {
  if (switchingId.value !== null) return false
  const next = row.status === 1 ? 0 : 1
  switchingId.value = row.id
  try {
    await setUserStatus(next, row.id)
    row.status = next
    ElMessage.success(next === 1 ? `已启用该用户（${row.name || row.phone || '喵友'}）` : `已禁用该用户（${row.name || row.phone || '喵友'}）`)
    return true
  } catch (e) {
    return false
  } finally {
    switchingId.value = null
  }
}

function openDetail(row) {
  currentUser.value = { ...row }
  dialogWidth.value = typeof window !== 'undefined' && window.innerWidth < 600 ? '94%' : '520px'
  detailVisible.value = true
}

function goUserOrders() {
  const phone = currentUser.value?.phone
  if (!phone) return
  detailVisible.value = false
  router.push({ path: '/admin/orders', query: { phone } })
}

onMounted(load)
</script>

<style scoped>
.adm-page {
  display: flex;
  flex-direction: column;
  gap: 20px;
  min-width: 0;
}

/* 页头 */
.page-head {
  display: flex;
  align-items: flex-end;
  justify-content: space-between;
  gap: 16px;
  flex-wrap: wrap;
  padding: 0 0 20px;
  border-bottom: 1px solid var(--c-line);
}
.ph-main {
  min-width: 0;
}
.page-head h1 {
  font-family: var(--font-display);
  font-size: 28px;
  font-weight: 800;
  letter-spacing: -0.02em;
  line-height: 1.25;
  color: var(--c-ink);
}
.page-head p {
  margin-top: 8px;
  max-width: 60ch;
  font-size: 13.5px;
  line-height: 1.7;
  color: var(--c-muted);
}
.ph-actions {
  display: flex;
  align-items: center;
  gap: 10px;
  flex-shrink: 0;
}

.adm-card {
  min-width: 0;
  background: var(--c-surface);
  border: 1px solid var(--c-line);
  border-radius: var(--radius-lg);
  overflow: hidden;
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
  width: 190px;
}
.filter-item.small {
  width: 140px;
}
.filter-actions {
  display: flex;
  align-items: center;
  gap: 8px;
  margin-left: auto;
}

/* 表格头栏 */
.table-bar {
  display: flex;
  align-items: center;
  justify-content: space-between;
  gap: 12px;
  flex-wrap: wrap;
  padding: 14px 20px 10px;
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
  color: var(--c-muted);
  font-variant-numeric: tabular-nums;
}
.bar-tip {
  font-size: 12px;
  color: var(--c-muted);
}
.table-foot {
  display: flex;
  justify-content: flex-end;
  padding: 14px 20px 16px;
  border-top: 1px solid var(--c-line);
}

/* 单元格 */
.id-text {
  font-size: 12.5px;
  font-weight: 700;
  color: var(--c-muted);
  font-variant-numeric: tabular-nums;
}
.u-avatar {
  border: 1px solid var(--c-line);
  background: var(--c-bg-soft);
  color: var(--c-faint);
  font-size: 17px;
}
.name-cell {
  display: flex;
  flex-direction: column;
  gap: 2px;
  min-width: 0;
  line-height: 1.4;
}
.name-cell strong {
  font-size: 13.5px;
  font-weight: 700;
  color: var(--c-ink);
  white-space: nowrap;
  overflow: hidden;
  text-overflow: ellipsis;
}
.name-cell small {
  font-size: 11.5px;
  color: var(--c-muted);
}
.phone-text {
  font-size: 13px;
  color: var(--c-ink-2);
  font-variant-numeric: tabular-nums;
}
.sex-text {
  font-size: 13px;
  color: var(--c-ink-2);
}
.sex-text.unknown {
  color: var(--c-muted);
}
.time-text {
  font-size: 12.5px;
  color: var(--c-muted);
  white-space: nowrap;
  font-variant-numeric: tabular-nums;
}
.status-cell {
  display: flex;
  align-items: center;
  gap: 8px;
}
.status-text {
  font-size: 12px;
  font-weight: 600;
  color: var(--c-muted);
  white-space: nowrap;
}
.status-text.on {
  color: var(--c-ink-2);
}

/* 详情弹窗 */
.detail-body {
  display: flex;
  flex-direction: column;
  gap: 16px;
}
.u-card {
  display: flex;
  align-items: center;
  gap: 14px;
  padding-bottom: 16px;
  border-bottom: 1px solid var(--c-line);
}
.u-card-avatar {
  flex-shrink: 0;
  border: 1px solid var(--c-line);
  background: var(--c-bg-soft);
  color: var(--c-faint);
}
.u-card-main {
  min-width: 0;
  display: flex;
  flex-direction: column;
  gap: 4px;
}
.u-card-main strong {
  font-size: 18px;
  font-weight: 800;
  color: var(--c-ink);
  line-height: 1.25;
  word-break: break-all;
}
.u-card-phone {
  display: inline-flex;
  align-items: center;
  gap: 4px;
  font-size: 13px;
  color: var(--c-ink-2);
  font-variant-numeric: tabular-nums;
}
.u-card-tags {
  display: flex;
  align-items: center;
  gap: 6px;
  flex-wrap: wrap;
  margin-top: 2px;
}
.u-grid {
  display: grid;
  grid-template-columns: repeat(2, minmax(0, 1fr));
  gap: 12px 18px;
  margin: 0;
}
.u-grid > div {
  min-width: 0;
  padding-bottom: 10px;
  border-bottom: 1px solid var(--c-line);
}
.u-grid .full {
  grid-column: 1 / -1;
}
.u-grid dt {
  font-size: 11.5px;
  color: var(--c-muted);
  font-weight: 600;
  margin-bottom: 2px;
}
.u-grid dd {
  margin: 0;
  font-size: 13px;
  color: var(--c-ink);
  line-height: 1.5;
  font-variant-numeric: tabular-nums;
}
.u-grid dd.break {
  word-break: break-all;
  font-size: 12.5px;
  color: var(--c-ink-2);
}
.detail-tip {
  display: flex;
  align-items: flex-start;
  gap: 8px;
  font-size: 12.5px;
  line-height: 1.6;
  color: var(--c-muted);
}
.detail-tip .el-icon {
  font-size: 15px;
  margin-top: 2px;
  flex-shrink: 0;
}
.dlg-foot {
  display: flex;
  justify-content: flex-end;
  gap: 10px;
}

@media (max-width: 760px) {
  .page-head h1 {
    font-size: 22px;
  }
  .filter-item,
  .filter-item.small {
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
  .filter-bar,
  .table-bar,
  .table-foot {
    padding-left: 14px;
    padding-right: 14px;
  }
  .table-foot {
    justify-content: center;
  }
}
@media (max-width: 480px) {
  .u-grid {
    grid-template-columns: minmax(0, 1fr);
  }
}
</style>
