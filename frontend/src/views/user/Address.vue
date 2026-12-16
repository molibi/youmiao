<template>
  <div class="address-page page-container">
    <header class="page-head">
      <nav class="crumb">
        <router-link to="/user/home">首页</router-link>
        <span>/</span>
        <span>收货地址</span>
      </nav>
      <div class="head-row">
        <div class="head-text">
          <h1>收货地址</h1>
          <p>管理常用的收货与上门地址，下单时可直接选择</p>
        </div>
        <button type="button" class="btn btn-primary btn-sm head-btn" @click="openAdd">
          <el-icon><Plus /></el-icon>新增地址
        </button>
      </div>
    </header>

    <div v-if="!loaded" class="state-card card">
      <el-icon class="is-loading" :size="18"><Loading /></el-icon>
      <span>正在加载地址…</span>
    </div>

    <template v-else>
      <div v-if="!addresses.length" class="state-card card">
        <EmptyState
          image="/images/p-cat-bed.jpg"
          title="还没有收货地址"
          desc="添加常用地址，下次预约上门护理时可以直接选择"
          action-text="新增地址"
          @action="openAdd"
        />
      </div>

      <div v-else class="addr-grid" :class="{ refreshing: loading }">
        <article
          v-for="a in addresses"
          :key="a.id"
          class="addr-card card"
          :class="{ 'is-default': Number(a.isDefault) === 1 }"
        >
          <div class="ac-head">
            <div class="ac-who">
              <strong>{{ a.consignee }}</strong>
              <span class="ac-sex">{{ sexText(a.sex) }}</span>
              <span class="ac-phone num">{{ a.phone }}</span>
            </div>
            <div class="ac-pills">
              <span v-if="Number(a.isDefault) === 1" class="pill pill-ink">默认</span>
              <span v-if="a.label" class="pill pill-line">{{ a.label }}</span>
            </div>
          </div>

          <p class="ac-full">{{ fullAddress(a) }}</p>

          <div class="ac-actions">
            <button
              v-if="Number(a.isDefault) !== 1"
              type="button"
              class="btn btn-text"
              :disabled="actingId === a.id"
              @click="handleSetDefault(a)"
            >
              {{ actingId === a.id ? '处理中…' : '设为默认' }}
            </button>
            <span v-else class="default-mark">下单优先使用</span>
            <span class="ac-spacer"></span>
            <button type="button" class="btn btn-text" :disabled="actingId === a.id" @click="openEdit(a)">
              编辑
            </button>
            <button
              type="button"
              class="btn btn-text danger"
              :disabled="actingId === a.id"
              @click="removeAddress(a)"
            >
              删除
            </button>
          </div>
        </article>
      </div>
    </template>

    <AddressFormDialog v-model="dialogVisible" :address="editing" @saved="onSaved" />
  </div>
</template>

<script setup>
import { onMounted, ref } from 'vue'
import { ElMessage, ElMessageBox } from 'element-plus'
import { deleteAddress, getAddresses, setDefaultAddress } from '@/api/user'
import AddressFormDialog from '@/components/AddressFormDialog.vue'
import EmptyState from '@/components/EmptyState.vue'

const addresses = ref([])
const loading = ref(false)
const loaded = ref(false)
const dialogVisible = ref(false)
const editing = ref(null)
const actingId = ref(null)

function sexText(sex) {
  return String(sex) === '1' ? '先生' : '女士'
}

function fullAddress(a) {
  if (!a) return ''
  return `${a.provinceName || ''}${a.cityName || ''}${a.districtName || ''}${a.detail || ''}` || '未填写详细地址'
}

async function load() {
  loading.value = true
  try {
    const list = await getAddresses()
    addresses.value = Array.isArray(list) ? list : []
  } catch (e) {
    addresses.value = []
  } finally {
    loading.value = false
    loaded.value = true
  }
}

function openAdd() {
  editing.value = null
  dialogVisible.value = true
}

function openEdit(a) {
  editing.value = { ...a }
  dialogVisible.value = true
}

function onSaved() {
  load()
}

async function handleSetDefault(a) {
  if (actingId.value != null || Number(a.isDefault) === 1) return
  actingId.value = a.id
  try {
    await setDefaultAddress({ id: a.id })
    ElMessage.success('已设为默认地址')
    await load()
  } catch (e) {
    // 请求拦截器已提示错误
  } finally {
    actingId.value = null
  }
}

async function removeAddress(a) {
  if (actingId.value != null) return
  try {
    await ElMessageBox.confirm(
      `确定删除「${a.consignee}」的这条收货地址吗？删除后不可恢复。`,
      '删除地址',
      { confirmButtonText: '确定删除', cancelButtonText: '再想想', type: 'warning' }
    )
  } catch (e) {
    return
  }
  actingId.value = a.id
  try {
    await deleteAddress(a.id)
    ElMessage.success('地址已删除')
    await load()
  } catch (e) {
    // 请求拦截器已提示错误
  } finally {
    actingId.value = null
  }
}

onMounted(load)
</script>

<style scoped>
.address-page {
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
.head-btn {
  flex-shrink: 0;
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

/* ---------- 地址卡 ---------- */
.addr-grid {
  display: grid;
  grid-template-columns: repeat(2, minmax(0, 1fr));
  gap: 20px;
  transition: opacity 0.2s ease;
}
.addr-grid.refreshing {
  opacity: 0.6;
}

.addr-card {
  display: flex;
  flex-direction: column;
  padding: 20px 22px 14px;
  transition: border-color 0.2s ease, box-shadow 0.2s ease;
}
.addr-card:hover {
  border-color: var(--c-line-strong);
  box-shadow: var(--shadow-sm);
}
.addr-card.is-default {
  border-color: var(--c-line-strong);
}

.ac-head {
  display: flex;
  align-items: flex-start;
  justify-content: space-between;
  gap: 12px;
  flex-wrap: wrap;
}
.ac-who {
  display: flex;
  align-items: baseline;
  flex-wrap: wrap;
  gap: 4px 10px;
  min-width: 0;
}
.ac-who strong {
  font-size: 16px;
  font-weight: 800;
  line-height: 1.35;
  color: var(--c-ink);
}
.ac-sex {
  font-size: 12px;
  color: var(--c-muted);
}
.ac-phone {
  font-size: 13.5px;
  font-weight: 600;
  color: var(--c-ink-2);
}
.ac-pills {
  display: flex;
  align-items: center;
  flex-wrap: wrap;
  gap: 6px;
}

.ac-full {
  margin-top: 12px;
  font-size: 13.5px;
  line-height: 1.7;
  color: var(--c-ink-2);
  word-break: break-all;
  min-height: 46px;
}

.ac-actions {
  display: flex;
  align-items: center;
  gap: 18px;
  margin-top: 14px;
  padding-top: 12px;
  border-top: 1px solid var(--c-line);
}
.ac-spacer {
  flex: 1;
}
.ac-actions .btn-text {
  font-size: 13px;
  color: var(--c-ink-2);
}
.ac-actions .btn-text.danger:hover:not(:disabled) {
  color: var(--c-danger);
}
.ac-actions .btn-text:disabled {
  opacity: 0.45;
  cursor: not-allowed;
}
.default-mark {
  font-size: 12px;
  font-weight: 600;
  color: var(--c-muted);
}

@media (max-width: 860px) {
  .addr-grid {
    grid-template-columns: minmax(0, 1fr);
  }
}
@media (max-width: 768px) {
  .page-head {
    margin-bottom: 24px;
  }
}
@media (max-width: 640px) {
  .address-page {
    padding-bottom: 48px;
  }
  .addr-card {
    padding: 16px 16px 12px;
  }
  .ac-full {
    min-height: 0;
  }
  .ac-actions {
    gap: 14px;
  }
}
</style>
