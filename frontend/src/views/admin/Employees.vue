<template>
  <div class="adm-page">
    <!-- 页头 -->
    <header class="page-head">
      <div class="ph-main">
        <h1>员工管理</h1>
        <p>维护门店员工与护理师账号，可新增员工或启用 / 禁用账号；新增员工默认密码为 123456。</p>
      </div>
      <div class="ph-actions">
        <button type="button" class="btn btn-primary btn-sm" @click="openAdd">
          <el-icon><Plus /></el-icon>
          新增员工
        </button>
      </div>
    </header>

    <!-- 列表卡片：筛选 + 表格 -->
    <section class="adm-card">
      <div class="filter-bar">
        <el-input
          v-model="query.name"
          class="filter-item wide"
          placeholder="员工姓名"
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
          <span class="bar-title">员工列表</span>
          <span class="bar-count">共 {{ total }} 位</span>
        </div>
        <span class="bar-tip">新增员工默认密码 123456，账号默认启用</span>
      </div>

      <el-table :data="list" v-loading="loading" row-key="id" empty-text="暂无符合条件的员工">
        <el-table-column label="ID" width="70">
          <template #default="{ row }">
            <span class="id-text">#{{ row.id }}</span>
          </template>
        </el-table-column>

        <el-table-column label="用户名" min-width="130">
          <template #default="{ row }">
            <span class="username-text">{{ row.username || '—' }}</span>
          </template>
        </el-table-column>

        <el-table-column label="姓名" min-width="120">
          <template #default="{ row }">
            <div class="name-cell">
              <strong>{{ row.name || '—' }}</strong>
              <small>{{ row.id === ownEmployeeId ? '当前登录账号' : '门店员工' }}</small>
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

        <el-table-column label="状态" width="118">
          <template #default="{ row }">
            <div class="status-cell">
              <el-switch
                :model-value="row.status === 1"
                :loading="switchingId === row.id"
                :disabled="(switchingId !== null && switchingId !== row.id) || row.id === ownEmployeeId"
                :before-change="() => beforeStatusChange(row)"
              />
              <span class="status-text" :class="{ on: row.status === 1 }">{{ row.status === 1 ? '启用' : '禁用' }}</span>
            </div>
          </template>
        </el-table-column>

        <el-table-column label="更新时间" width="146">
          <template #default="{ row }">
            <span class="time-text">{{ fmtTime(row.updateTime) }}</span>
          </template>
        </el-table-column>

        <el-table-column label="操作" width="96" fixed="right">
          <template #default="{ row }">
            <el-button link type="primary" @click="openEdit(row)">编辑</el-button>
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
      :title="dialogMode === 'edit' ? '编辑员工' : '新增员工'"
      :width="dialogWidth"
      :close-on-click-modal="false"
      destroy-on-close
      class="adm-dialog"
    >
      <div class="dlg-body" v-loading="detailLoading">
        <el-form ref="formRef" :model="form" :rules="rules" label-width="92px" @submit.prevent>
          <div class="dlg-group">
            <div class="dlg-group-title">账号信息</div>
            <el-form-item label="用户名" prop="username">
              <el-input
                v-model="form.username"
                :disabled="dialogMode === 'edit'"
                maxlength="20"
                placeholder="登录账号，3-20 位字母、数字或下划线"
                autocomplete="off"
              />
              <p v-if="dialogMode === 'edit'" class="field-tip">用户名是登录账号，创建后不可修改</p>
            </el-form-item>

            <el-form-item label="姓名" prop="name">
              <el-input v-model="form.name" maxlength="20" placeholder="员工真实姓名" />
            </el-form-item>
          </div>

          <div class="dlg-group">
            <div class="dlg-group-title">联系方式与资料</div>
            <el-form-item label="手机号" prop="phone">
              <el-input v-model="form.phone" maxlength="11" placeholder="1 开头的 11 位手机号" />
            </el-form-item>

            <el-form-item label="性别" prop="sex">
              <el-radio-group v-model="form.sex">
                <el-radio value="1">先生</el-radio>
                <el-radio value="0">女士</el-radio>
              </el-radio-group>
            </el-form-item>

            <el-form-item label="身份证号" prop="idNumber">
              <el-input v-model="form.idNumber" maxlength="18" placeholder="18 位身份证号" />
            </el-form-item>
          </div>

          <div class="dlg-group">
            <div class="dlg-note">
              <el-icon><Warning /></el-icon>
              <span v-if="dialogMode === 'add'">新增员工默认密码为 123456，账号保存后默认为「启用」状态，可直接登录后台。</span>
              <span v-else>账号的启用 / 禁用请通过列表中的状态开关调整；修改资料不会影响登录密码。</span>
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
import { nextTick, onMounted, reactive, ref } from 'vue'
import { ElMessage } from 'element-plus'
import {
  addEmployee,
  getEmployee,
  getEmployees,
  setEmployeeStatus,
  updateEmployee
} from '@/api/admin'
import { useAdminStore } from '@/stores/admin'

const adminStore = useAdminStore()
const ownEmployeeId = Number(adminStore.profile?.id) || null

const loading = ref(false)
const list = ref([])
const total = ref(0)
const switchingId = ref(null)

const query = reactive({
  page: 1,
  pageSize: 10,
  name: ''
})

const dialogVisible = ref(false)
const dialogMode = ref('add')
const dialogWidth = ref('560px')
const detailLoading = ref(false)
const submitting = ref(false)
const formRef = ref(null)

const form = reactive({
  id: null,
  username: '',
  name: '',
  phone: '',
  sex: '1',
  idNumber: ''
})

const rules = {
  username: [
    { required: true, message: '请输入用户名', trigger: 'blur' },
    { pattern: /^[a-zA-Z0-9_]{3,20}$/, message: '3-20 位字母、数字或下划线', trigger: 'blur' }
  ],
  name: [
    { required: true, message: '请输入姓名', trigger: 'blur' },
    { min: 2, max: 20, message: '姓名为 2-20 个字符', trigger: 'blur' }
  ],
  phone: [
    { required: true, message: '请输入手机号', trigger: 'blur' },
    { pattern: /^1\d{10}$/, message: '请输入 1 开头的 11 位手机号', trigger: 'blur' }
  ],
  sex: [{ required: true, message: '请选择性别', trigger: 'change' }],
  idNumber: [
    { required: true, message: '请输入身份证号', trigger: 'blur' },
    { pattern: /^\d{17}[\dXx]$/, message: '请输入 18 位身份证号', trigger: 'blur' }
  ]
}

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
  if (name) params.name = name
  return params
}

async function load() {
  loading.value = true
  try {
    const data = await getEmployees(buildParams())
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
  query.page = 1
  load()
}

function onPageChange(p) {
  query.page = p
  load()
}

async function beforeStatusChange(row) {
  if (switchingId.value !== null) return false
  if (row.id === ownEmployeeId) {
    ElMessage.warning('不能停用当前登录的账号')
    return false
  }
  const next = row.status === 1 ? 0 : 1
  switchingId.value = row.id
  try {
    await setEmployeeStatus(next, row.id)
    row.status = next
    ElMessage.success(next === 1 ? `已启用员工「${row.name || row.username}」` : `已禁用员工「${row.name || row.username}」`)
    return true
  } catch (e) {
    return false
  } finally {
    switchingId.value = null
  }
}

/* ---------------- 弹窗 ---------------- */
function resetForm() {
  Object.assign(form, {
    id: null,
    username: '',
    name: '',
    phone: '',
    sex: '1',
    idNumber: ''
  })
}

function refreshDialogWidth() {
  dialogWidth.value = typeof window !== 'undefined' && window.innerWidth < 640 ? '94%' : '560px'
}

function openAdd() {
  resetForm()
  dialogMode.value = 'add'
  refreshDialogWidth()
  dialogVisible.value = true
  nextTick(() => formRef.value?.clearValidate())
}

async function openEdit(row) {
  resetForm()
  dialogMode.value = 'edit'
  refreshDialogWidth()
  Object.assign(form, {
    id: row.id,
    username: row.username || '',
    name: row.name || '',
    phone: row.phone || '',
    sex: String(row.sex) === '0' ? '0' : '1',
    idNumber: row.idNumber || ''
  })
  dialogVisible.value = true
  detailLoading.value = true
  try {
    const data = await getEmployee(row.id)
    if (data) {
      form.id = data.id ?? row.id
      form.username = data.username || row.username || ''
      form.name = data.name || ''
      form.phone = data.phone || ''
      form.sex = String(data.sex) === '0' ? '0' : '1'
      form.idNumber = data.idNumber || ''
    }
    nextTick(() => formRef.value?.clearValidate())
  } catch (e) {
    // 拉取失败时沿用行数据回显
    nextTick(() => formRef.value?.clearValidate())
  } finally {
    detailLoading.value = false
  }
}

async function submitForm() {
  if (submitting.value) return
  try {
    await formRef.value.validate()
  } catch (e) {
    return
  }

  const payload = {
    username: (form.username || '').trim(),
    name: (form.name || '').trim(),
    phone: (form.phone || '').trim(),
    sex: String(form.sex),
    idNumber: (form.idNumber || '').trim().toUpperCase()
  }

  submitting.value = true
  try {
    if (dialogMode.value === 'edit' && form.id) {
      await updateEmployee({ ...payload, id: form.id })
      ElMessage.success('员工信息已更新')
    } else {
      await addEmployee(payload)
      ElMessage.success('新增成功，默认密码 123456')
    }
    dialogVisible.value = false
    load()
  } catch (e) {
    // 拦截器已提示（如用户名已存在）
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
  width: 200px;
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
.id-text {
  font-size: 12.5px;
  font-weight: 700;
  color: var(--c-muted);
  font-variant-numeric: tabular-nums;
}
.username-text {
  font-family: ui-monospace, SFMono-Regular, Menlo, Consolas, monospace;
  font-size: 13px;
  font-weight: 700;
  color: var(--c-ink);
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

/* 弹窗 */
.dlg-body {
  min-height: 120px;
}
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
  margin: 4px 0 0;
  font-size: 12px;
  color: var(--c-muted);
  line-height: 1.5;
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
}
</style>
