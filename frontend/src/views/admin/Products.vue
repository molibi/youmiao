<template>
  <div class="adm-page">
    <!-- 页头 -->
    <header class="page-head">
      <div class="ph-main">
        <h1>商品管理</h1>
        <p>维护宠物好物与单项护理项目的名称、分类、价格、图片、规格与上下架状态。</p>
      </div>
      <div class="ph-actions">
        <button type="button" class="btn btn-primary btn-sm" @click="openAdd">
          <el-icon><Plus /></el-icon>
          新增商品
        </button>
      </div>
    </header>

    <!-- 列表卡片：筛选 + 表格 -->
    <section class="adm-card">
      <div class="filter-bar">
        <el-input
          v-model="query.name"
          class="filter-item wide"
          placeholder="商品名称"
          clearable
          @keyup.enter="handleSearch"
          @clear="handleSearch"
        >
          <template #prefix><el-icon><Search /></el-icon></template>
        </el-input>

        <el-select v-model="query.categoryId" class="filter-item" placeholder="全部分类" clearable @change="handleSearch">
          <el-option v-for="c in categories" :key="c.id" :label="c.name" :value="c.id" />
        </el-select>

        <el-select v-model="query.status" class="filter-item small" placeholder="全部状态" clearable @change="handleSearch">
          <el-option label="起售中" :value="1" />
          <el-option label="已停售" :value="0" />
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
          <span class="bar-title">商品列表</span>
          <span class="bar-count">共 {{ total }} 件</span>
        </div>
        <button
          type="button"
          class="btn-text danger"
          :disabled="!selectedIds.length || batchDeleting"
          @click="batchRemove"
        >
          <el-icon><Delete /></el-icon>
          批量删除{{ selectedIds.length ? `（${selectedIds.length}）` : '' }}
        </button>
      </div>

      <el-table
        :data="list"
        v-loading="loading"
        row-key="id"
        empty-text="暂无符合条件的商品"
        @selection-change="onSelectionChange"
      >
        <el-table-column type="selection" width="46" />

        <el-table-column label="图片" width="76">
          <template #default="{ row }">
            <el-image
              v-if="row.image"
              :src="row.image"
              fit="cover"
              class="cell-img"
              :preview-src-list="[row.image]"
              preview-teleported
              hide-on-click-modal
            >
              <template #error>
                <span class="img-ph"><el-icon><Picture /></el-icon></span>
              </template>
            </el-image>
            <span v-else class="cell-img img-ph"><el-icon><Picture /></el-icon></span>
          </template>
        </el-table-column>

        <el-table-column label="商品名称" min-width="200">
          <template #default="{ row }">
            <div class="name-cell">
              <strong>{{ row.name }}</strong>
              <small>ID #{{ row.id }}</small>
            </div>
          </template>
        </el-table-column>

        <el-table-column label="分类" min-width="120">
          <template #default="{ row }">
            <span class="cat-text">{{ categoryNameOf(row) }}</span>
          </template>
        </el-table-column>

        <el-table-column label="价格" width="112" align="right">
          <template #default="{ row }">
            <span class="price-cell">¥{{ money(row.price) }}</span>
          </template>
        </el-table-column>

        <el-table-column label="状态" width="108">
          <template #default="{ row }">
            <div class="status-cell">
              <el-switch
                :model-value="row.status === 1"
                :loading="switchingId === row.id"
                :disabled="switchingId !== null && switchingId !== row.id"
                :before-change="() => beforeStatusChange(row)"
              />
              <span class="status-text" :class="{ on: row.status === 1 }">{{ row.status === 1 ? '起售' : '停售' }}</span>
            </div>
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
      :title="dialogMode === 'edit' ? '编辑商品' : '新增商品'"
      :width="dialogWidth"
      :close-on-click-modal="false"
      destroy-on-close
      class="adm-dialog"
    >
      <div class="dlg-body" v-loading="detailLoading">
        <el-form ref="formRef" :model="form" :rules="rules" label-width="96px" @submit.prevent>
          <div class="dlg-group">
            <div class="dlg-group-title">基本信息</div>
            <el-form-item label="商品名称" prop="name">
              <el-input v-model="form.name" maxlength="40" show-word-limit placeholder="如：布偶猫专属·鲜肉冻干双拼粮" />
            </el-form-item>

            <div class="two-col">
              <el-form-item label="商品分类" prop="categoryId">
                <el-select v-model="form.categoryId" placeholder="请选择分类" class="w-full">
                  <el-option v-for="c in categories" :key="c.id" :label="c.name" :value="c.id" />
                </el-select>
              </el-form-item>
              <el-form-item label="价格" prop="price">
                <el-input-number v-model="form.price" :min="0.01" :max="99999" :precision="2" :step="1" controls-position="right" class="w-full" />
              </el-form-item>
            </div>
          </div>

          <div class="dlg-group">
            <div class="dlg-group-title">商品图片</div>
            <el-form-item label="图片地址" prop="image">
              <div class="image-field">
                <div class="image-row">
                  <el-input v-model="form.image" class="image-input" placeholder="/images/xxx.jpg 或上传后自动填入 /uploads/xxx.jpg" clearable />
                  <el-upload
                    class="uploader"
                    :action="UPLOAD_URL"
                    :headers="uploadHeaders"
                    :show-file-list="false"
                    :before-upload="beforeUpload"
                    :on-success="onUploadSuccess"
                    :on-error="onUploadError"
                    accept="image/*"
                  >
                    <el-button class="upload-btn" :loading="uploading">
                      <el-icon v-if="!uploading"><Upload /></el-icon>
                      上传图片
                    </el-button>
                  </el-upload>
                </div>

                <div v-if="form.image" class="image-preview">
                  <el-image :src="form.image" fit="cover" class="preview-img">
                    <template #error>
                      <span class="img-ph"><el-icon><Picture /></el-icon></span>
                    </template>
                  </el-image>
                </div>

                <div class="material-row">
                  <span class="mat-label">素材快选</span>
                  <button
                    v-for="m in MATERIALS"
                    :key="m"
                    type="button"
                    class="mat-item"
                    :class="{ active: form.image === m }"
                    :title="m"
                    @click="pickMaterial(m)"
                  >
                    <img :src="m" alt="素材图片" loading="lazy" />
                  </button>
                </div>
              </div>
            </el-form-item>
          </div>

          <div class="dlg-group">
            <div class="dlg-group-title">描述与状态</div>
            <el-form-item label="商品描述" prop="description">
              <el-input
                v-model="form.description"
                type="textarea"
                :rows="2"
                maxlength="200"
                show-word-limit
                placeholder="一句话介绍商品卖点、适用猫咪等（选填）"
              />
            </el-form-item>

            <el-form-item label="商品状态" prop="status">
              <el-radio-group v-model="form.status">
                <el-radio :value="1">起售</el-radio>
                <el-radio :value="0">停售</el-radio>
              </el-radio-group>
            </el-form-item>
          </div>

          <div class="dlg-group">
            <div class="dlg-group-title">规格</div>
            <div class="spec-bar">
              <small>选填。例如规格名「重量」，选项「1.5kg, 5kg」；或规格名「款式」，选项「鸡肉味, 鱼肉味」。</small>
              <button type="button" class="btn-text" @click="addSpec">
                <el-icon><Plus /></el-icon>
                添加规格组
              </button>
            </div>

            <div v-for="(spec, idx) in form.specs" :key="idx" class="spec-row">
              <el-input v-model="spec.name" class="spec-name" maxlength="20" placeholder="规格名，如 重量 / 款式" />
              <el-input v-model="spec.options" class="spec-opts" placeholder="选项，用逗号分隔，如 1.5kg, 5kg" />
              <el-button link type="danger" class="spec-remove" title="删除该规格组" @click="removeSpec(idx)">删除</el-button>
            </div>

            <p v-if="!form.specs.length" class="spec-empty">暂无规格组：无规格的商品在用户端会直接加入购物车。</p>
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
import { useRoute, useRouter } from 'vue-router'
import { ElMessage, ElMessageBox } from 'element-plus'
import {
  UPLOAD_URL,
  addDish,
  deleteDish,
  getAdminDish,
  getCategoryList,
  getDishPage,
  setDishStatus,
  updateDish
} from '@/api/admin'
import { money, parseFlavorGroups } from '@/utils/format'

const route = useRoute()
const router = useRouter()

const MATERIALS = [
  '/images/p-ragdoll-food.jpg',
  '/images/p-chicken-dry.jpg',
  '/images/p-foam.jpg',
  '/images/p-sunglasses.jpg',
  '/images/p-can-chicken.jpg',
  '/images/p-cat-bed.jpg'
]

const loading = ref(false)
const list = ref([])
const total = ref(0)
const selectedIds = ref([])
const categories = ref([])
const switchingId = ref(null)
const batchDeleting = ref(false)

const query = reactive({
  page: 1,
  pageSize: 10,
  name: '',
  categoryId: null,
  status: null
})

const dialogVisible = ref(false)
const dialogMode = ref('add')
const dialogWidth = ref('760px')
const detailLoading = ref(false)
const submitting = ref(false)
const uploading = ref(false)
const formRef = ref(null)
const uploadHeaders = { token: localStorage.getItem('youmiao_admin_token') || '' }

const form = reactive({
  id: null,
  name: '',
  categoryId: null,
  price: 49,
  image: '',
  description: '',
  status: 1,
  specs: []
})

const rules = {
  name: [
    { required: true, message: '请输入商品名称', trigger: 'blur' },
    { min: 2, max: 40, message: '名称长度为 2-40 个字符', trigger: 'blur' }
  ],
  categoryId: [{ required: true, message: '请选择商品分类', trigger: 'change' }],
  price: [{ required: true, message: '请输入商品价格', trigger: 'blur' }],
  image: [{ required: true, message: '请填写图片地址或上传图片', trigger: 'change' }]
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

function categoryNameOf(row) {
  if (row.categoryName) return row.categoryName
  const hit = categories.value.find((c) => c.id === row.categoryId)
  return hit ? hit.name : '未分类'
}

function buildParams() {
  const params = { page: query.page, pageSize: query.pageSize }
  const name = (query.name || '').trim()
  if (name) params.name = name
  if (!isBlank(query.categoryId)) params.categoryId = Number(query.categoryId)
  if (!isBlank(query.status)) params.status = Number(query.status)
  return params
}

async function loadCategories() {
  try {
    const data = await getCategoryList(1)
    categories.value = Array.isArray(data) ? data : []
  } catch (e) {
    categories.value = []
  }
}

async function load() {
  loading.value = true
  try {
    const data = await getDishPage(buildParams())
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
  query.categoryId = null
  query.status = null
  query.page = 1
  load()
}

function onPageChange(p) {
  query.page = p
  load()
}

function onSelectionChange(rows) {
  selectedIds.value = rows.map((r) => r.id)
}

async function beforeStatusChange(row) {
  if (switchingId.value !== null) return false
  const next = row.status === 1 ? 0 : 1
  switchingId.value = row.id
  try {
    await setDishStatus(next, row.id)
    row.status = next
    ElMessage.success(next === 1 ? `已起售「${row.name}」` : `已停售「${row.name}」`)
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
      `确定删除商品「${row.name}」吗？起售中或已被护理套餐关联的商品无法删除。`,
      '删除商品',
      { confirmButtonText: '确认删除', cancelButtonText: '取消', type: 'warning' }
    )
  } catch (e) {
    return
  }
  try {
    await deleteDish(row.id)
    ElMessage.success('商品已删除')
  } catch (e) {
    // 业务限制与错误提示由拦截器统一处理
  }
  selectedIds.value = []
  load()
}

async function batchRemove() {
  const ids = [...selectedIds.value]
  if (!ids.length || batchDeleting.value) return
  try {
    await ElMessageBox.confirm(
      `确定批量删除选中的 ${ids.length} 件商品吗？起售中或已被护理套餐关联的商品会被后端拒绝。`,
      '批量删除商品',
      { confirmButtonText: '确认删除', cancelButtonText: '取消', type: 'warning' }
    )
  } catch (e) {
    return
  }
  batchDeleting.value = true
  try {
    await deleteDish(ids)
    ElMessage.success('批量删除已完成')
  } catch (e) {
    // 拦截器已提示
  } finally {
    batchDeleting.value = false
  }
  selectedIds.value = []
  load()
}

/* ---------------- 弹窗 ---------------- */
function resetForm() {
  Object.assign(form, {
    id: null,
    name: '',
    categoryId: null,
    price: 49,
    image: '',
    description: '',
    status: 1,
    specs: []
  })
}

function refreshDialogWidth() {
  dialogWidth.value = typeof window !== 'undefined' && window.innerWidth < 820 ? '94%' : '760px'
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
  dialogVisible.value = true
  detailLoading.value = true
  try {
    const detail = await getAdminDish(row.id)
    const d = detail || row
    form.id = d.id
    form.name = d.name || ''
    form.categoryId = isBlank(d.categoryId) ? null : Number(d.categoryId)
    form.price = Number(d.price ?? 0)
    form.image = d.image || ''
    form.description = d.description || ''
    form.status = d.status === 0 ? 0 : 1
    form.specs = parseFlavorGroups(d.flavors).map((g) => ({
      name: g.name || '',
      options: g.options.join(', ')
    }))
    nextTick(() => formRef.value?.clearValidate())
  } catch (e) {
    dialogVisible.value = false
  } finally {
    detailLoading.value = false
  }
}

function addSpec() {
  form.specs.push({ name: '', options: '' })
}

function removeSpec(idx) {
  form.specs.splice(idx, 1)
}

function collectFlavors() {
  const flavors = []
  for (let i = 0; i < form.specs.length; i += 1) {
    const spec = form.specs[i]
    const name = (spec.name || '').trim()
    const options = [
      ...new Set(
        String(spec.options || '')
          .split(/[,，]/)
          .map((s) => s.trim())
          .filter(Boolean)
      )
    ]
    if (!name && !options.length) continue
    if (!name) {
      ElMessage.warning(`第 ${i + 1} 个规格组请填写规格名称`)
      return null
    }
    if (!options.length) {
      ElMessage.warning(`规格组「${name}」请至少填写一个选项`)
      return null
    }
    flavors.push({ name, value: JSON.stringify(options) })
  }
  return flavors
}

function pickMaterial(src) {
  form.image = src
  nextTick(() => formRef.value?.clearValidate('image'))
}

function beforeUpload(file) {
  if (!file.type || !file.type.startsWith('image/')) {
    ElMessage.error('请选择图片类型的文件')
    return false
  }
  if (file.size > 5 * 1024 * 1024) {
    ElMessage.error('图片大小不能超过 5MB')
    return false
  }
  uploading.value = true
  return true
}

function onUploadSuccess(res) {
  uploading.value = false
  if (res && res.code === 1 && res.data) {
    form.image = res.data
    ElMessage.success('图片上传成功')
    nextTick(() => formRef.value?.clearValidate('image'))
  } else {
    ElMessage.error(res?.msg || '图片上传失败，请稍后重试')
  }
}

function onUploadError() {
  uploading.value = false
  ElMessage.error('图片上传失败，请检查网络或后端服务')
}

async function submitForm() {
  if (submitting.value) return
  try {
    await formRef.value.validate()
  } catch (e) {
    return
  }
  if (isBlank(form.categoryId)) {
    ElMessage.warning('请选择商品分类')
    return
  }
  const flavors = collectFlavors()
  if (!flavors) return
  const image = (form.image || '').trim()
  if (!image) {
    ElMessage.warning('请填写图片地址或上传图片')
    return
  }

  const payload = {
    name: (form.name || '').trim(),
    categoryId: Number(form.categoryId),
    price: Number(form.price),
    image,
    description: (form.description || '').trim(),
    status: Number(form.status),
    flavors
  }

  submitting.value = true
  try {
    if (dialogMode.value === 'edit' && form.id) {
      await updateDish({ ...payload, id: form.id })
      ElMessage.success('商品已更新')
    } else {
      await addDish(payload)
      ElMessage.success('商品已新增')
    }
    dialogVisible.value = false
    load()
  } catch (e) {
    // 拦截器已提示
  } finally {
    submitting.value = false
  }
}

onMounted(() => {
  loadCategories()
  load()
  if (route.query.action === 'add') {
    openAdd()
    const { action, ...rest } = route.query
    router.replace({ path: route.path, query: rest })
  }
})
</script>

<style scoped>
.adm-page {
  display: flex;
  flex-direction: column;
  gap: 20px;
  min-width: 0;
}

/* 页头：标题 + 说明 + 主操作 */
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

/* 卡片：白底 + 1px 细线 */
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
  width: 240px;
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
.btn-text.danger {
  display: inline-flex;
  align-items: center;
  gap: 5px;
  color: var(--c-danger);
}
.btn-text.danger:disabled {
  opacity: 0.4;
  cursor: not-allowed;
}
.table-foot {
  display: flex;
  justify-content: flex-end;
  padding: 14px 20px 16px;
  border-top: 1px solid var(--c-line);
}

/* 单元格 */
.cell-img {
  width: 44px;
  height: 44px;
  border-radius: var(--radius-sm);
  overflow: hidden;
  background: var(--c-bg-soft);
  border: 1px solid var(--c-line);
  display: block;
}
.img-ph {
  width: 100%;
  height: 100%;
  display: grid;
  place-items: center;
  color: var(--c-faint);
  font-size: 18px;
  background: var(--c-bg-soft);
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
  font-variant-numeric: tabular-nums;
}
.cat-text {
  font-size: 13px;
  color: var(--c-ink-2);
}
.price-cell {
  font-size: 14px;
  font-weight: 800;
  color: var(--c-primary-strong);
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

/* 弹窗：分组小标题 + 细线 */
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
.two-col {
  display: grid;
  grid-template-columns: repeat(2, minmax(0, 1fr));
  column-gap: 18px;
}
.w-full {
  width: 100%;
}
.image-field {
  width: 100%;
}
.image-row {
  display: flex;
  align-items: center;
  gap: 10px;
  width: 100%;
}
.image-input {
  flex: 1;
  min-width: 0;
}
.uploader {
  flex-shrink: 0;
}
.upload-btn {
  border-radius: var(--radius-sm);
  font-weight: 600;
}
.image-preview {
  margin-top: 10px;
  width: 88px;
  height: 88px;
  border-radius: var(--radius-sm);
  overflow: hidden;
  border: 1px solid var(--c-line);
  background: var(--c-bg-soft);
}
.preview-img {
  width: 100%;
  height: 100%;
  display: block;
}
.material-row {
  margin-top: 10px;
  display: flex;
  align-items: center;
  flex-wrap: wrap;
  gap: 8px;
}
.mat-label {
  font-size: 12px;
  color: var(--c-muted);
  font-weight: 600;
}
.mat-item {
  width: 44px;
  height: 44px;
  padding: 0;
  border-radius: var(--radius-sm);
  overflow: hidden;
  border: 1px solid var(--c-line);
  background: var(--c-bg-soft);
  cursor: pointer;
  transition: border-color 0.15s ease;
}
.mat-item img {
  width: 100%;
  height: 100%;
  object-fit: cover;
}
.mat-item:hover {
  border-color: var(--c-line-strong);
}
.mat-item.active {
  border-color: var(--c-primary);
  box-shadow: 0 0 0 1px var(--c-primary);
}

/* 规格组：细线行 + 文字按钮 */
.spec-bar {
  display: flex;
  align-items: flex-start;
  justify-content: space-between;
  gap: 12px;
  flex-wrap: wrap;
  margin-bottom: 4px;
}
.spec-bar small {
  font-size: 12px;
  color: var(--c-muted);
  line-height: 1.6;
}
.spec-bar .btn-text {
  display: inline-flex;
  align-items: center;
  gap: 4px;
  white-space: nowrap;
}
.spec-row {
  display: flex;
  align-items: center;
  gap: 8px;
  padding: 10px 0;
  border-top: 1px solid var(--c-line);
}
.spec-name {
  width: 170px;
  flex-shrink: 0;
}
.spec-opts {
  flex: 1;
  min-width: 0;
}
.spec-remove {
  flex-shrink: 0;
}
.spec-empty {
  padding: 10px 0 4px;
  border-top: 1px solid var(--c-line);
  font-size: 12px;
  color: var(--c-muted);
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
  .filter-item.wide,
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
  .two-col {
    grid-template-columns: minmax(0, 1fr);
  }
  .image-row {
    flex-wrap: wrap;
  }
  .image-input {
    flex: 1 1 100%;
  }
  .spec-name {
    width: 110px;
  }
}
</style>
