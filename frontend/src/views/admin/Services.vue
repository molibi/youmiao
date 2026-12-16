<template>
  <div class="adm-page">
    <!-- 页头 -->
    <header class="page-head">
      <div class="ph-main">
        <h1>护理套餐管理</h1>
        <p>组合单项护理项目，设置套餐价格、份数与上下架状态，用户端可按套餐预约上门护理。</p>
      </div>
      <div class="ph-actions">
        <button type="button" class="btn btn-primary btn-sm" @click="openAdd">
          <el-icon><Plus /></el-icon>
          新增护理套餐
        </button>
      </div>
    </header>

    <!-- 列表卡片：筛选 + 表格 -->
    <section class="adm-card">
      <div class="filter-bar">
        <el-input
          v-model="query.name"
          class="filter-item wide"
          placeholder="套餐名称"
          clearable
          @keyup.enter="handleSearch"
          @clear="handleSearch"
        >
          <template #prefix><el-icon><Search /></el-icon></template>
        </el-input>

        <el-select v-model="query.categoryId" class="filter-item" placeholder="全部套餐分类" clearable @change="handleSearch">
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
          <span class="bar-title">护理套餐列表</span>
          <span class="bar-count">共 {{ total }} 个</span>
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
        empty-text="暂无符合条件的护理套餐"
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

        <el-table-column label="套餐名称" min-width="210">
          <template #default="{ row }">
            <div class="name-cell">
              <strong>{{ row.name }}</strong>
              <small>ID #{{ row.id }}</small>
            </div>
          </template>
        </el-table-column>

        <el-table-column label="套餐分类" min-width="130">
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
      :title="dialogMode === 'edit' ? '编辑护理套餐' : '新增护理套餐'"
      :width="dialogWidth"
      :close-on-click-modal="false"
      destroy-on-close
      class="adm-dialog"
    >
      <div class="dlg-body" v-loading="detailLoading">
        <el-form ref="formRef" :model="form" :rules="rules" label-width="100px" @submit.prevent>
          <div class="dlg-group">
            <div class="dlg-group-title">基本信息</div>
            <el-form-item label="套餐名称" prop="name">
              <el-input v-model="form.name" maxlength="40" show-word-limit placeholder="如：布偶猫全套 SPA 护理" />
            </el-form-item>

            <div class="two-col">
              <el-form-item label="套餐分类" prop="categoryId">
                <el-select v-model="form.categoryId" placeholder="请选择套餐分类" class="w-full">
                  <el-option v-for="c in categories" :key="c.id" :label="c.name" :value="c.id" />
                </el-select>
              </el-form-item>
              <el-form-item label="套餐价格" prop="price">
                <el-input-number v-model="form.price" :min="0.01" :max="99999" :precision="2" :step="10" controls-position="right" class="w-full" />
              </el-form-item>
            </div>
          </div>

          <div class="dlg-group">
            <div class="dlg-group-title">套餐图片</div>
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
            <el-form-item label="套餐描述" prop="description">
              <el-input
                v-model="form.description"
                type="textarea"
                :rows="2"
                maxlength="200"
                show-word-limit
                placeholder="介绍套餐适合的猫咪、服务流程与时长（选填）"
              />
            </el-form-item>

            <el-form-item label="套餐状态" prop="status">
              <el-radio-group v-model="form.status">
                <el-radio :value="1">起售</el-radio>
                <el-radio :value="0">停售</el-radio>
              </el-radio-group>
            </el-form-item>
          </div>
        </el-form>

        <!-- 包含护理项目 -->
        <div class="dlg-group picks" v-loading="dishLoading">
          <div class="picks-head">
            <div>
              <div class="dlg-group-title">包含护理项目</div>
              <small>来自「单项护理」分类的商品，勾选后设置每项份数（1-9 份）。</small>
            </div>
            <span class="picked-count">已选 {{ form.selected.length }} 项</span>
          </div>

          <div v-if="visibleDishes.length" class="pick-list">
            <div
              v-for="dish in visibleDishes"
              :key="dish.id"
              class="pick-row"
              :class="{ on: isPicked(dish.id) }"
              @click="togglePick(dish)"
            >
              <el-checkbox
                class="pick-check"
                :model-value="isPicked(dish.id)"
                @click.stop
                @change="(v) => setPicked(dish, v)"
              />
              <el-image :src="dish.image" fit="cover" class="pick-img" @click.stop>
                <template #error>
                  <span class="img-ph"><el-icon><Picture /></el-icon></span>
                </template>
              </el-image>
              <div class="pick-meta">
                <strong>{{ dish.name }}</strong>
                <small>
                  ¥{{ money(dish.price) }} / 项
                  <em v-if="dish._extra">· 已关联本套餐</em>
                </small>
              </div>
              <div class="pick-copies" @click.stop>
                <span class="copies-label">份数</span>
                <el-input-number
                  :model-value="copiesOf(dish.id)"
                  :min="1"
                  :max="9"
                  size="small"
                  controls-position="right"
                  class="copies-input"
                  @update:model-value="(v) => setCopies(dish.id, v)"
                />
              </div>
            </div>
          </div>
          <div v-else class="pick-empty">
            暂无可选的单项护理项目，请先在「商品管理」的「单项护理」分类下添加商品。
          </div>
        </div>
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
import { useRoute, useRouter } from 'vue-router'
import { ElMessage, ElMessageBox } from 'element-plus'
import {
  UPLOAD_URL,
  addSetmeal,
  deleteSetmeal,
  getAdminSetmeal,
  getCategoryList,
  getDishList,
  getSetmealPage,
  setSetmealStatus,
  updateSetmeal
} from '@/api/admin'
import { money } from '@/utils/format'

const route = useRoute()
const router = useRouter()

const MATERIALS = [
  '/images/svc-ragdoll-spa.jpg',
  '/images/svc-longhair-spa.jpg',
  '/images/svc-basic-clean.jpg',
  '/images/svc-multi-cat.jpg',
  '/images/svc-senior.jpg',
  '/images/svc-kitten.jpg',
  '/images/svc-lite.jpg'
]

const loading = ref(false)
const list = ref([])
const total = ref(0)
const selectedIds = ref([])
const categories = ref([])
const switchingId = ref(null)
const batchDeleting = ref(false)

const dishOptions = ref([])
const dishLoading = ref(false)

const query = reactive({
  page: 1,
  pageSize: 10,
  name: '',
  categoryId: null,
  status: null
})

const dialogVisible = ref(false)
const dialogMode = ref('add')
const dialogWidth = ref('800px')
const detailLoading = ref(false)
const submitting = ref(false)
const uploading = ref(false)
const formRef = ref(null)
const uploadHeaders = { token: localStorage.getItem('youmiao_admin_token') || '' }

const form = reactive({
  id: null,
  name: '',
  categoryId: null,
  price: 99,
  image: '',
  description: '',
  status: 1,
  selected: [],
  copies: {}
})

const rules = {
  name: [
    { required: true, message: '请输入套餐名称', trigger: 'blur' },
    { min: 2, max: 40, message: '名称长度为 2-40 个字符', trigger: 'blur' }
  ],
  categoryId: [{ required: true, message: '请选择套餐分类', trigger: 'change' }],
  price: [{ required: true, message: '请输入套餐价格', trigger: 'blur' }],
  image: [{ required: true, message: '请填写图片地址或上传图片', trigger: 'change' }]
}

const visibleDishes = computed(() =>
  dishOptions.value.filter((d) => !d._extra || form.selected.includes(d.id))
)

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
    const data = await getCategoryList(2)
    categories.value = Array.isArray(data) ? data : []
  } catch (e) {
    categories.value = []
  }
}

async function loadDishOptions() {
  dishLoading.value = true
  try {
    let arr = await getDishList(16)
    if (!Array.isArray(arr)) arr = []
    if (!arr.length) {
      // 兜底：按名称查找「单项护理」分类后重新拉取
      let cats = []
      try {
        cats = await getCategoryList(1)
      } catch (e) {
        cats = []
      }
      const target = (Array.isArray(cats) ? cats : []).find((c) => c.name === '单项护理' || c.id === 16)
      if (target && target.id !== 16) {
        const more = await getDishList(target.id)
        arr = Array.isArray(more) ? more : []
      }
    }
    dishOptions.value = arr
  } catch (e) {
    dishOptions.value = []
  } finally {
    dishLoading.value = false
  }
}

async function load() {
  loading.value = true
  try {
    const data = await getSetmealPage(buildParams())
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
    await setSetmealStatus(next, row.id)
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
      `确定删除护理套餐「${row.name}」吗？起售中的套餐需先停售才能删除。`,
      '删除护理套餐',
      { confirmButtonText: '确认删除', cancelButtonText: '取消', type: 'warning' }
    )
  } catch (e) {
    return
  }
  try {
    await deleteSetmeal(row.id)
    ElMessage.success('护理套餐已删除')
  } catch (e) {
    // 拦截器已提示
  }
  selectedIds.value = []
  load()
}

async function batchRemove() {
  const ids = [...selectedIds.value]
  if (!ids.length || batchDeleting.value) return
  try {
    await ElMessageBox.confirm(
      `确定批量删除选中的 ${ids.length} 个护理套餐吗？起售中的套餐会被后端拒绝。`,
      '批量删除护理套餐',
      { confirmButtonText: '确认删除', cancelButtonText: '取消', type: 'warning' }
    )
  } catch (e) {
    return
  }
  batchDeleting.value = true
  try {
    await deleteSetmeal(ids)
    ElMessage.success('批量删除已完成')
  } catch (e) {
    // 拦截器已提示
  } finally {
    batchDeleting.value = false
  }
  selectedIds.value = []
  load()
}

/* ---------------- 护理项目勾选 ---------------- */
function isPicked(id) {
  return form.selected.includes(id)
}

function copiesOf(id) {
  const n = Number(form.copies[id])
  return Number.isFinite(n) && n >= 1 ? Math.min(9, Math.round(n)) : 1
}

function setCopies(id, v) {
  const n = Number(v)
  const safe = Number.isFinite(n) ? Math.min(9, Math.max(1, Math.round(n))) : 1
  form.copies = { ...form.copies, [id]: safe }
}

function setPicked(dish, checked) {
  const id = dish.id
  if (checked) {
    if (!form.selected.includes(id)) {
      form.selected = [...form.selected, id]
    }
    if (!form.copies[id]) {
      form.copies = { ...form.copies, [id]: 1 }
    }
  } else {
    form.selected = form.selected.filter((x) => x !== id)
  }
}

function togglePick(dish) {
  setPicked(dish, !isPicked(dish.id))
}

/* ---------------- 弹窗 ---------------- */
function resetForm() {
  Object.assign(form, {
    id: null,
    name: '',
    categoryId: null,
    price: 99,
    image: '',
    description: '',
    status: 1,
    selected: [],
    copies: {}
  })
}

function refreshDialogWidth() {
  dialogWidth.value = typeof window !== 'undefined' && window.innerWidth < 860 ? '94%' : '800px'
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
    const detail = await getAdminSetmeal(row.id)
    const d = detail || row
    form.id = d.id
    form.name = d.name || ''
    form.categoryId = isBlank(d.categoryId) ? null : Number(d.categoryId)
    form.price = Number(d.price ?? 0)
    form.image = d.image || ''
    form.description = d.description || ''
    form.status = d.status === 0 ? 0 : 1

    const items = Array.isArray(d.setmealDishes) ? d.setmealDishes : []
    const picked = []
    const copies = {}
    items.forEach((item) => {
      const did = item.dishId
      if (isBlank(did)) return
      if (!picked.includes(did)) picked.push(did)
      const c = Number(item.copies)
      copies[did] = Number.isFinite(c) && c > 0 ? Math.min(9, Math.max(1, Math.round(c))) : 1
      const exists = dishOptions.value.some((x) => x.id === did)
      if (!exists) {
        // 兜底：原关联项目不在「单项护理」列表中时，用套餐明细里的名称/价格补一条
        dishOptions.value.push({
          id: did,
          name: item.name || `护理项目 #${did}`,
          price: Number(item.price ?? 0),
          image: '',
          _extra: true
        })
      }
    })
    form.selected = picked
    form.copies = copies
    nextTick(() => formRef.value?.clearValidate())
  } catch (e) {
    dialogVisible.value = false
  } finally {
    detailLoading.value = false
  }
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
    ElMessage.warning('请选择套餐分类')
    return
  }
  const image = (form.image || '').trim()
  if (!image) {
    ElMessage.warning('请填写图片地址或上传图片')
    return
  }

  const setmealDishes = form.selected
    .map((id) => {
      const dish = dishOptions.value.find((d) => d.id === id)
      if (!dish) return null
      return {
        dishId: dish.id,
        name: dish.name,
        price: Number(dish.price || 0),
        copies: copiesOf(dish.id)
      }
    })
    .filter(Boolean)

  if (!setmealDishes.length) {
    ElMessage.warning('请至少勾选一个包含的护理项目')
    return
  }

  const payload = {
    categoryId: Number(form.categoryId),
    name: (form.name || '').trim(),
    price: Number(form.price),
    status: Number(form.status),
    description: (form.description || '').trim(),
    image,
    setmealDishes
  }

  submitting.value = true
  try {
    if (dialogMode.value === 'edit' && form.id) {
      await updateSetmeal({ ...payload, id: form.id })
      ElMessage.success('护理套餐已更新')
    } else {
      await addSetmeal(payload)
      ElMessage.success('护理套餐已新增')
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
  loadDishOptions()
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

/* 包含护理项目：细线行 */
.picks-head {
  display: flex;
  align-items: flex-start;
  justify-content: space-between;
  gap: 12px;
  margin-bottom: 8px;
}
.picks-head .dlg-group-title {
  margin-bottom: 4px;
}
.picks-head small {
  display: block;
  font-size: 12px;
  color: var(--c-muted);
  line-height: 1.6;
}
.picked-count {
  flex-shrink: 0;
  font-size: 12px;
  font-weight: 700;
  color: var(--c-ink-2);
  font-variant-numeric: tabular-nums;
  white-space: nowrap;
}
.pick-list {
  display: flex;
  flex-direction: column;
  max-height: 282px;
  overflow-y: auto;
  border-top: 1px solid var(--c-line);
}
.pick-row {
  display: flex;
  align-items: center;
  gap: 10px;
  padding: 10px 4px;
  border-bottom: 1px solid var(--c-line);
  cursor: pointer;
  transition: background 0.15s ease;
}
.pick-row:hover {
  background: var(--c-surface-2);
}
.pick-row.on {
  background: var(--c-surface-2);
}
.pick-check {
  flex-shrink: 0;
  margin-right: 0;
  height: auto;
}
.pick-img {
  width: 36px;
  height: 36px;
  border-radius: var(--radius-sm);
  overflow: hidden;
  flex-shrink: 0;
  background: var(--c-bg-soft);
  border: 1px solid var(--c-line);
}
.pick-img .img-ph {
  font-size: 15px;
}
.pick-meta {
  flex: 1;
  min-width: 0;
  display: flex;
  flex-direction: column;
  line-height: 1.4;
}
.pick-meta strong {
  font-size: 13px;
  font-weight: 700;
  color: var(--c-ink);
  white-space: nowrap;
  overflow: hidden;
  text-overflow: ellipsis;
}
.pick-meta small {
  font-size: 11.5px;
  color: var(--c-muted);
  font-variant-numeric: tabular-nums;
}
.pick-meta em {
  font-style: normal;
  color: var(--c-accent);
}
.pick-copies {
  display: flex;
  align-items: center;
  gap: 6px;
  flex-shrink: 0;
}
.copies-label {
  font-size: 12px;
  color: var(--c-muted);
  font-weight: 600;
}
.copies-input {
  width: 96px;
}
.pick-empty {
  padding: 18px 12px;
  text-align: center;
  font-size: 12.5px;
  color: var(--c-muted);
  border-top: 1px solid var(--c-line);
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
  .pick-row {
    flex-wrap: wrap;
  }
  .pick-copies {
    margin-left: auto;
  }
}
</style>
