<template>
  <div class="adm-page">
    <!-- 页头 -->
    <header class="page-head">
      <div class="ph-main">
        <h1>分类管理</h1>
        <p>好物分类用于商品与单项护理，套餐分类用于上门护理套餐；排序数值越小越靠前。</p>
      </div>
      <div class="ph-actions">
        <button type="button" class="btn btn-primary btn-sm" @click="openAdd">
          <el-icon><Plus /></el-icon>
          新增分类
        </button>
      </div>
    </header>

    <!-- 类型 Tabs：细线 Tab，选中态墨色 -->
    <div class="type-tabs" role="tablist" aria-label="分类类型">
      <button
        v-for="t in TABS"
        :key="t.type"
        type="button"
        role="tab"
        class="type-tab"
        :class="{ active: activeType === t.type }"
        :aria-selected="activeType === t.type"
        @click="switchType(t.type)"
      >
        <span class="tab-label">{{ t.label }}</span>
        <span class="tab-hint">{{ t.hint }}</span>
      </button>
    </div>

    <!-- 列表卡片：筛选 + 表格 -->
    <section class="adm-card">
      <div class="filter-bar">
        <el-input
          v-model="query.name"
          class="filter-item wide"
          placeholder="分类名称"
          clearable
          @keyup.enter="handleSearch"
          @clear="handleSearch"
        >
          <template #prefix><el-icon><Search /></el-icon></template>
        </el-input>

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
          <span class="bar-title">{{ activeTab.label }}列表</span>
          <span class="bar-count">共 {{ total }} 个</span>
        </div>
        <span class="bar-tip">新增分类默认启用，可在列表中随时切换状态</span>
      </div>

      <el-table :data="list" v-loading="loading" row-key="id" empty-text="暂无分类数据">
        <el-table-column label="分类名称" min-width="190">
          <template #default="{ row }">
            <div class="name-cell">
              <strong>{{ row.name }}</strong>
              <small>ID #{{ row.id }}</small>
            </div>
          </template>
        </el-table-column>

        <el-table-column label="类型" width="132">
          <template #default="{ row }">
            <span class="pill" :class="row.type === 2 ? 'pill-accent' : 'pill-muted'">
              {{ row.type === 2 ? '套餐分类' : '好物分类' }}
            </span>
          </template>
        </el-table-column>

        <el-table-column label="排序" width="86" align="right">
          <template #default="{ row }">
            <span class="sort-num">{{ row.sort ?? '—' }}</span>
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
              <span class="status-text" :class="{ on: row.status === 1 }">{{ row.status === 1 ? '启用' : '禁用' }}</span>
            </div>
          </template>
        </el-table-column>

        <el-table-column label="创建时间" width="146">
          <template #default="{ row }">
            <span class="time-text">{{ fmtTime(row.createTime) }}</span>
          </template>
        </el-table-column>

        <el-table-column label="更新时间" width="146">
          <template #default="{ row }">
            <span class="time-text">{{ fmtTime(row.updateTime) }}</span>
          </template>
        </el-table-column>

        <el-table-column label="操作" width="124" fixed="right">
          <template #default="{ row }">
            <div class="op-cell">
              <el-button link type="primary" @click="openEdit(row)">编辑</el-button>
              <el-button link type="danger" @click="removeRow(row)">删除</el-button>
            </div>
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

    <!-- 新增 / 编辑弹窗 -->
    <el-dialog
      v-model="dialogVisible"
      :title="dialogMode === 'edit' ? '编辑分类' : '新增分类'"
      :width="dialogWidth"
      :close-on-click-modal="false"
      destroy-on-close
      class="adm-dialog"
    >
      <div class="dlg-body">
        <el-form ref="formRef" :model="form" :rules="rules" label-width="92px" @submit.prevent>
          <div class="dlg-group">
            <div class="dlg-group-title">分类信息</div>
            <el-form-item label="分类名称" prop="name">
              <el-input v-model="form.name" maxlength="20" show-word-limit placeholder="如：主粮罐罐 / 到家轻护理" />
            </el-form-item>

            <el-form-item label="分类类型" prop="type">
              <el-radio-group v-model="form.type">
                <el-radio :value="1">好物 / 单项护理分类</el-radio>
                <el-radio :value="2">护理套餐分类</el-radio>
              </el-radio-group>
            </el-form-item>

            <el-form-item label="排序" prop="sort">
              <el-input-number v-model="form.sort" :min="0" :max="999" controls-position="right" />
              <span class="field-tip">数值越小越靠前</span>
            </el-form-item>
          </div>

          <div class="dlg-group">
            <div class="dlg-note">
              <el-icon><Warning /></el-icon>
              <span v-if="dialogMode === 'add'">新增分类保存后默认为「启用」状态，可随时在列表中切换。</span>
              <span v-else>分类的启用 / 禁用请通过列表中的状态开关调整，这里仅修改名称、类型与排序。</span>
            </div>
          </div>
        </el-form>
      </div>

      <template #footer>
        <div class="dlg-foot">
          <button type="button" class="btn btn-ghost btn-sm" :disabled="submitting" @click="dialogVisible = false">取消</button>
          <button type="button" class="btn btn-primary btn-sm" :disabled="submitting" @click="submitForm">
            {{ submitting ? '提交中…' : dialogMode === 'edit' ? '保存修改' : '确认新增' }}
          </button>
        </div>
      </template>
    </el-dialog>
  </div>
</template>

<script setup>
import { computed, nextTick, onMounted, reactive, ref } from 'vue'
import { ElMessage, ElMessageBox } from 'element-plus'
import {
  addCategory,
  deleteCategory,
  getCategoryPage,
  setCategoryStatus,
  updateCategory
} from '@/api/admin'

const TABS = [
  { type: 1, label: '好物 / 单项护理分类', hint: '用于商品与单项护理', icon: 'Goods' },
  { type: 2, label: '护理套餐分类', hint: '用于上门护理套餐', icon: 'MagicStick' }
]

const loading = ref(false)
const list = ref([])
const total = ref(0)
const activeType = ref(1)
const switchingId = ref(null)

const query = reactive({
  page: 1,
  pageSize: 10,
  name: ''
})

const dialogVisible = ref(false)
const dialogMode = ref('add')
const dialogWidth = ref('520px')
const submitting = ref(false)
const formRef = ref(null)

const form = reactive({
  id: null,
  name: '',
  type: 1,
  sort: 10
})

const rules = {
  name: [
    { required: true, message: '请输入分类名称', trigger: 'blur' },
    { min: 2, max: 20, message: '名称长度为 2-20 个字符', trigger: 'blur' }
  ],
  type: [{ required: true, message: '请选择分类类型', trigger: 'change' }],
  sort: [{ required: true, message: '请输入排序值', trigger: 'change' }]
}

const activeTab = computed(() => TABS.find((t) => t.type === activeType.value) || TABS[0])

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

function buildParams() {
  const params = { page: query.page, pageSize: query.pageSize, type: activeType.value }
  const name = (query.name || '').trim()
  if (name) params.name = name
  return params
}

async function load() {
  loading.value = true
  try {
    const data = await getCategoryPage(buildParams())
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

function switchType(type) {
  if (activeType.value === type) return
  activeType.value = type
  query.page = 1
  load()
}

function handleSearch() {
  query.page = 1
  load()
}

function handleReset() {
  query.name = ''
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
    await setCategoryStatus(next, row.id)
    row.status = next
    ElMessage.success(next === 1 ? `分类「${row.name}」已启用` : `分类「${row.name}」已禁用`)
    return true
  } catch (e) {
    return false
  } finally {
    switchingId.value = null
  }
}

async function removeRow(row) {
  try {
    await ElMessageBox.confirm(
      `确定删除分类「${row.name}」吗？分类下若有关联的商品或护理套餐将无法删除。`,
      '删除分类',
      { confirmButtonText: '确认删除', cancelButtonText: '取消', type: 'warning' }
    )
  } catch (e) {
    return
  }
  try {
    await deleteCategory(row.id)
    ElMessage.success('分类已删除')
  } catch (e) {
    // 拦截器已提示
  }
  load()
}

/* ---------------- 弹窗 ---------------- */
function resetForm() {
  Object.assign(form, {
    id: null,
    name: '',
    type: activeType.value,
    sort: 10
  })
}

function refreshDialogWidth() {
  dialogWidth.value = typeof window !== 'undefined' && window.innerWidth < 600 ? '94%' : '520px'
}

function openAdd() {
  resetForm()
  dialogMode.value = 'add'
  refreshDialogWidth()
  dialogVisible.value = true
  nextTick(() => formRef.value?.clearValidate())
}

function openEdit(row) {
  resetForm()
  dialogMode.value = 'edit'
  refreshDialogWidth()
  Object.assign(form, {
    id: row.id,
    name: row.name || '',
    type: row.type === 2 ? 2 : 1,
    sort: Number.isFinite(Number(row.sort)) ? Number(row.sort) : 10
  })
  dialogVisible.value = true
  nextTick(() => formRef.value?.clearValidate())
}

async function submitForm() {
  if (submitting.value) return
  try {
    await formRef.value.validate()
  } catch (e) {
    return
  }
  const name = (form.name || '').trim()
  if (!name) {
    ElMessage.warning('请输入分类名称')
    return
  }
  const payload = {
    name,
    type: Number(form.type),
    sort: Number.isFinite(Number(form.sort)) ? Number(form.sort) : 10
  }

  submitting.value = true
  try {
    if (dialogMode.value === 'edit' && form.id) {
      await updateCategory({ ...payload, id: form.id })
      ElMessage.success('分类已更新')
      if (payload.type !== activeType.value) {
        activeType.value = payload.type
        query.page = 1
      }
    } else {
      await addCategory(payload)
      ElMessage.success('分类已新增，默认启用')
      if (payload.type !== activeType.value) {
        activeType.value = payload.type
        query.page = 1
      }
    }
    dialogVisible.value = false
    load()
  } catch (e) {
    // 拦截器已提示
  } finally {
    submitting.value = false
  }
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

/* 类型 Tab：细线 + 墨色选中 */
.type-tabs {
  display: flex;
  gap: 28px;
  flex-wrap: wrap;
  border-bottom: 1px solid var(--c-line);
}
.type-tab {
  position: relative;
  display: flex;
  flex-direction: column;
  gap: 2px;
  padding: 0 0 12px;
  border: none;
  background: transparent;
  text-align: left;
  font-family: inherit;
  cursor: pointer;
  color: var(--c-muted);
  transition: color 0.16s ease;
}
.type-tab:hover {
  color: var(--c-ink-2);
}
.tab-label {
  font-size: 14px;
  font-weight: 700;
  color: inherit;
}
.tab-hint {
  font-size: 12px;
  color: var(--c-faint);
}
.type-tab.active {
  color: var(--c-ink);
}
.type-tab.active .tab-label {
  font-weight: 800;
}
.type-tab.active .tab-hint {
  color: var(--c-muted);
}
.type-tab.active::after {
  content: '';
  position: absolute;
  left: 0;
  right: 0;
  bottom: -1px;
  height: 2px;
  background: var(--c-primary);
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
  width: 180px;
}
.filter-item.wide {
  width: 260px;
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
  font-variant-numeric: tabular-nums;
}
.sort-num {
  font-size: 13px;
  font-weight: 700;
  color: var(--c-ink-2);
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
.time-text {
  font-size: 12.5px;
  color: var(--c-muted);
  white-space: nowrap;
  font-variant-numeric: tabular-nums;
}
.op-cell {
  display: flex;
  align-items: center;
  gap: 4px;
}

/* 弹窗 */
.dlg-group {
  padding: 16px 0 4px;
  border-top: 1px solid var(--c-line);
}
.dlg-group:first-child {
  padding-top: 4px;
  border-top: none;
}
.dlg-group-title {
  margin-bottom: 12px;
  font-size: 12px;
  font-weight: 700;
  letter-spacing: 0.06em;
  color: var(--c-muted);
}
.field-tip {
  margin-left: 10px;
  font-size: 12px;
  color: var(--c-muted);
}
.dlg-note {
  display: flex;
  align-items: flex-start;
  gap: 8px;
  font-size: 12.5px;
  line-height: 1.6;
  color: var(--c-muted);
}
.dlg-note .el-icon {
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
  .type-tabs {
    gap: 18px;
  }
  .filter-item,
  .filter-item.wide {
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
  .field-tip {
    display: block;
    margin-left: 0;
    width: 100%;
  }
}
</style>
