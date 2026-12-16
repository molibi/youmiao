<template>
  <div class="profile-page page-container">
    <header class="page-head">
      <nav class="crumb">
        <router-link to="/user/home">首页</router-link>
        <span>/</span>
        <span>个人中心</span>
      </nav>
      <div class="head-text">
        <h1>个人中心</h1>
        <p>管理个人资料，快速查看订单与常用功能</p>
      </div>
    </header>

    <div class="profile-layout">
      <!-- 左侧信息卡 -->
      <aside class="panel side">
        <div class="panel-body">
          <div class="me">
            <div class="me-avatar">
              <img :src="info.avatar || '/images/p-teaser.jpg'" :alt="info.name || '喵友'" loading="lazy" />
            </div>
            <div class="me-name">
              <h2>{{ info.name || '友喵喵友' }}</h2>
              <span v-if="sexTag" class="pill pill-line">{{ sexTag }}</span>
            </div>
          </div>

          <dl class="me-list">
            <div class="me-row">
              <dt>手机号</dt>
              <dd class="num">{{ maskedPhone }}</dd>
            </div>
            <div v-if="joinedText" class="me-row">
              <dt>注册于</dt>
              <dd>{{ joinedText }}</dd>
            </div>
            <div class="me-row">
              <dt>累计订单</dt>
              <dd class="num">{{ statsLoaded ? stats.all : '—' }}</dd>
            </div>
          </dl>

          <button type="button" class="btn btn-primary btn-block" @click="openEdit">编辑资料</button>
          <button type="button" class="btn btn-text logout-btn" @click="handleLogout">退出登录</button>
        </div>
      </aside>

      <!-- 右侧内容 -->
      <div class="main">
        <section class="panel">
          <div class="panel-head">
            <h3>基本资料</h3>
            <button type="button" class="btn btn-text panel-action" @click="openEdit">编辑</button>
          </div>
          <dl class="form-list">
            <div class="form-row">
              <dt>昵称</dt>
              <dd>{{ info.name || '未填写' }}</dd>
            </div>
            <div class="form-row">
              <dt>称呼</dt>
              <dd>{{ sexTag || '未设置' }}</dd>
            </div>
            <div class="form-row">
              <dt>手机号</dt>
              <dd class="num">{{ maskedPhone }}</dd>
            </div>
            <div class="form-row">
              <dt>头像</dt>
              <dd>
                <span class="form-avatar">
                  <img :src="info.avatar || '/images/p-teaser.jpg'" alt="" loading="lazy" />
                </span>
              </dd>
            </div>
          </dl>
        </section>

        <section class="panel">
          <div class="panel-head">
            <h3>订单概览</h3>
            <router-link to="/user/orders" class="head-link panel-action">全部订单</router-link>
          </div>
          <div class="panel-body">
            <div class="stat-grid">
              <router-link :to="{ path: '/user/orders', query: { status: '1' } }" class="stat card">
                <strong class="num">{{ statsLoaded ? stats.pending : '—' }}</strong>
                <small>待付款</small>
              </router-link>

              <router-link :to="{ path: '/user/orders', query: { status: '2' } }" class="stat card">
                <strong class="num">{{ statsLoaded ? stats.toConfirm : '—' }}</strong>
                <small>待接单</small>
              </router-link>

              <router-link to="/user/orders" class="stat card">
                <strong class="num">{{ statsLoaded ? stats.inProgress : '—' }}</strong>
                <small>进行中</small>
              </router-link>

              <router-link :to="{ path: '/user/orders', query: { status: '5' } }" class="stat card">
                <strong class="num">{{ statsLoaded ? stats.done : '—' }}</strong>
                <small>已完成</small>
              </router-link>
            </div>
          </div>
        </section>

        <section class="panel">
          <div class="panel-head">
            <h3>常用功能</h3>
          </div>
          <div class="func-list">
            <router-link to="/user/orders" class="func-row">
              <span class="func-text">
                <strong>我的订单</strong>
                <small>查看订单进度、支付与历史订单</small>
              </span>
              <el-icon class="func-arrow"><ArrowRight /></el-icon>
            </router-link>

            <router-link to="/user/address" class="func-row">
              <span class="func-text">
                <strong>收货地址</strong>
                <small>管理常用收货与上门地址</small>
              </span>
              <el-icon class="func-arrow"><ArrowRight /></el-icon>
            </router-link>

            <router-link to="/user/cart" class="func-row">
              <span class="func-text">
                <strong>购物车</strong>
                <small>{{ cartStore.count ? `已加购 ${cartStore.count} 件商品 / 服务` : '去挑选猫咪喜欢的商品与服务' }}</small>
              </span>
              <el-icon class="func-arrow"><ArrowRight /></el-icon>
            </router-link>
          </div>
        </section>
      </div>
    </div>

    <!-- 编辑资料 -->
    <el-dialog v-model="editVisible" title="编辑资料" width="520px" align-center :close-on-click-modal="!saving">
      <el-form ref="editFormRef" :model="editForm" :rules="rules" label-position="top" class="edit-form">
        <el-form-item label="昵称" prop="name">
          <el-input
            v-model="editForm.name"
            placeholder="给自己起个猫咪喜欢的名字"
            maxlength="20"
            show-word-limit
            clearable
          />
        </el-form-item>

        <el-form-item label="称呼" prop="sex">
          <el-radio-group v-model="editForm.sex">
            <el-radio-button value="0">女士</el-radio-button>
            <el-radio-button value="1">先生</el-radio-button>
          </el-radio-group>
        </el-form-item>

        <el-form-item label="头像" prop="avatar">
          <div class="avatar-picker">
            <button
              v-for="url in presetAvatars"
              :key="url"
              type="button"
              class="avatar-opt"
              :class="{ active: editForm.avatar === url }"
              :aria-label="'选择头像'"
              @click="editForm.avatar = url"
            >
              <img :src="url" alt="头像选项" loading="lazy" />
              <span class="avatar-check"><el-icon :size="11"><Check /></el-icon></span>
            </button>
          </div>
          <p class="avatar-hint">从友喵的猫咪相册里挑一张当头像吧</p>
        </el-form-item>
      </el-form>

      <template #footer>
        <div class="dialog-foot">
          <button type="button" class="btn btn-ghost btn-sm" :disabled="saving" @click="editVisible = false">取消</button>
          <button type="button" class="btn btn-primary btn-sm" :disabled="saving" @click="saveProfile">
            {{ saving ? '保存中…' : '保存修改' }}
          </button>
        </div>
      </template>
    </el-dialog>
  </div>
</template>

<script setup>
import { computed, nextTick, onMounted, reactive, ref } from 'vue'
import { useRouter } from 'vue-router'
import { ElMessage, ElMessageBox } from 'element-plus'
import { getOrders, updateUserInfo } from '@/api/user'
import { useUserStore } from '@/stores/user'
import { useCartStore } from '@/stores/cart'

const router = useRouter()
const userStore = useUserStore()
const cartStore = useCartStore()

const presetAvatars = [
  '/images/p-teaser.jpg',
  '/images/p-can-chicken.jpg',
  '/images/p-foam.jpg',
  '/images/p-sunglasses.jpg',
  '/images/p-cat-bed.jpg',
  '/images/p-ragdoll-food.jpg'
]

const info = computed(() => userStore.info || {})

const maskedPhone = computed(() => {
  const phone = String(info.value.phone || '')
  if (phone.length >= 11) return `${phone.slice(0, 3)}****${phone.slice(-4)}`
  return phone || '未绑定手机号'
})

const sexTag = computed(() => {
  const s = info.value.sex
  if (s == null || s === '') return ''
  return String(s) === '1' ? '先生' : '女士'
})

const joinedText = computed(() => {
  const t = info.value.createTime
  if (!t) return ''
  const d = new Date(String(t).replace(' ', 'T'))
  if (Number.isNaN(d.getTime())) return String(t).slice(0, 10)
  return `${d.getFullYear()} 年 ${d.getMonth() + 1} 月 ${d.getDate()} 日`
})

// 订单统计
const stats = reactive({ all: 0, pending: 0, toConfirm: 0, inProgress: 0, done: 0 })
const statsLoaded = ref(false)

async function loadStats() {
  try {
    const results = await Promise.allSettled([
      getOrders({ page: 1, pageSize: 1 }),
      getOrders({ page: 1, pageSize: 1, status: 1 }),
      getOrders({ page: 1, pageSize: 1, status: 2 }),
      getOrders({ page: 1, pageSize: 1, status: 3 }),
      getOrders({ page: 1, pageSize: 1, status: 4 }),
      getOrders({ page: 1, pageSize: 1, status: 5 })
    ])
    const totalOf = (r) => (r.status === 'fulfilled' ? Number(r.value?.total || 0) : 0)
    stats.all = totalOf(results[0])
    stats.pending = totalOf(results[1])
    stats.toConfirm = totalOf(results[2])
    stats.inProgress = totalOf(results[3]) + totalOf(results[4])
    stats.done = totalOf(results[5])
  } catch (e) {
    // 统计失败不阻塞页面
  } finally {
    statsLoaded.value = true
  }
}

// 编辑资料
const editVisible = ref(false)
const saving = ref(false)
const editFormRef = ref(null)
const editForm = reactive({ name: '', sex: '0', avatar: presetAvatars[0] })

const rules = {
  name: [
    { required: true, message: '请填写昵称', trigger: 'blur' },
    {
      validator: (rule, value, callback) => {
        const v = String(value || '').trim()
        if (!v) callback(new Error('请填写昵称'))
        else if (v.length > 20) callback(new Error('昵称最多 20 个字'))
        else callback()
      },
      trigger: 'blur'
    }
  ]
}

function openEdit() {
  const cur = userStore.info || {}
  editForm.name = cur.name || ''
  editForm.sex = String(cur.sex) === '1' ? '1' : '0'
  editForm.avatar = cur.avatar || presetAvatars[0]
  editVisible.value = true
  nextTick(() => editFormRef.value?.clearValidate?.())
}

async function saveProfile() {
  if (saving.value || !editFormRef.value) return
  try {
    await editFormRef.value.validate()
  } catch (e) {
    return
  }
  const name = editForm.name.trim()
  const payload = {
    name,
    sex: editForm.sex,
    avatar: editForm.avatar || presetAvatars[0]
  }
  saving.value = true
  try {
    await updateUserInfo(payload)
    userStore.setInfo(payload)
    ElMessage.success('资料已更新')
    editVisible.value = false
  } catch (e) {
    // 请求拦截器已提示错误
  } finally {
    saving.value = false
  }
}

async function handleLogout() {
  try {
    await ElMessageBox.confirm('退出后需要重新登录才能查看订单、购物车与地址，确定退出吗？', '退出登录', {
      confirmButtonText: '退出登录',
      cancelButtonText: '再想想',
      type: 'warning'
    })
  } catch (e) {
    return
  }
  userStore.logout()
  ElMessage.success('已退出登录，期待下次再见')
  router.push('/user/home')
}

onMounted(async () => {
  await userStore.fetchInfo()
  loadStats()
})
</script>

<style scoped>
.profile-page {
  padding-bottom: 72px;
}

.page-head {
  margin-bottom: 32px;
}
.head-text {
  min-width: 0;
}

/* ---------- 两栏 ---------- */
.profile-layout {
  display: grid;
  grid-template-columns: 300px minmax(0, 1fr);
  gap: 32px;
  align-items: start;
}
.side {
  position: sticky;
  top: calc(var(--header-h) + 24px);
}
.main {
  min-width: 0;
  display: flex;
  flex-direction: column;
  gap: 20px;
}

/* ---------- 信息卡 ---------- */
.me {
  display: flex;
  align-items: center;
  gap: 16px;
}
.me-avatar {
  width: 72px;
  height: 72px;
  border-radius: 50%;
  overflow: hidden;
  flex-shrink: 0;
  border: 1px solid var(--c-line);
  background: var(--c-bg-soft);
}
.me-avatar img {
  width: 100%;
  height: 100%;
  object-fit: cover;
}
.me-name {
  min-width: 0;
  display: flex;
  flex-direction: column;
  align-items: flex-start;
  gap: 6px;
}
.me-name h2 {
  font-size: 20px;
  font-weight: 800;
  line-height: 1.3;
  letter-spacing: -0.01em;
  color: var(--c-ink);
  word-break: break-all;
}
.me-list {
  margin: 20px 0 22px;
  border-top: 1px solid var(--c-line);
}
.me-row {
  display: flex;
  align-items: baseline;
  justify-content: space-between;
  gap: 12px;
  padding: 11px 0;
  border-bottom: 1px solid var(--c-line);
  font-size: 13.5px;
}
.me-row dt {
  color: var(--c-muted);
}
.me-row dd {
  margin: 0;
  font-weight: 600;
  color: var(--c-ink);
  text-align: right;
}
.logout-btn {
  margin-top: 14px;
  width: 100%;
  font-size: 13px;
  color: var(--c-muted);
}
.logout-btn:hover {
  color: var(--c-danger);
}

/* ---------- 基本资料 ---------- */
.panel-action {
  font-size: 13px;
}
.form-list {
  margin: 0;
  padding: 4px 20px 10px;
}
.form-row {
  display: flex;
  align-items: center;
  gap: 20px;
  padding: 12px 0;
  font-size: 13.5px;
}
.form-row + .form-row {
  border-top: 1px solid var(--c-line);
}
.form-row dt {
  width: 72px;
  flex-shrink: 0;
  color: var(--c-muted);
}
.form-row dd {
  margin: 0;
  min-width: 0;
  font-weight: 600;
  color: var(--c-ink);
  word-break: break-all;
}
.form-avatar {
  display: block;
  width: 36px;
  height: 36px;
  border-radius: 50%;
  overflow: hidden;
  border: 1px solid var(--c-line);
}
.form-avatar img {
  width: 100%;
  height: 100%;
  object-fit: cover;
}

/* ---------- 订单概览 ---------- */
.stat-grid {
  display: grid;
  grid-template-columns: repeat(4, minmax(0, 1fr));
  gap: 12px;
}
.stat {
  display: flex;
  flex-direction: column;
  gap: 4px;
  padding: 16px 18px;
  min-width: 0;
  transition: border-color 0.2s ease, box-shadow 0.2s ease;
}
.stat:hover {
  border-color: var(--c-line-strong);
  box-shadow: var(--shadow-sm);
}
.stat strong {
  font-size: 28px;
  font-weight: 800;
  line-height: 1.15;
  letter-spacing: -0.02em;
  color: var(--c-ink);
}
.stat small {
  font-size: 12.5px;
  font-weight: 600;
  color: var(--c-muted);
  white-space: nowrap;
  overflow: hidden;
  text-overflow: ellipsis;
}

/* ---------- 常用功能 ---------- */
.func-list {
  padding: 0 20px;
}
.func-row {
  display: flex;
  align-items: center;
  gap: 16px;
  padding: 16px 0;
}
.func-row + .func-row {
  border-top: 1px solid var(--c-line);
}
.func-text {
  display: flex;
  flex-direction: column;
  gap: 3px;
  min-width: 0;
  flex: 1;
}
.func-text strong {
  font-size: 14.5px;
  font-weight: 700;
  color: var(--c-ink);
  transition: color 0.18s ease;
}
.func-text small {
  font-size: 12.5px;
  color: var(--c-muted);
}
.func-row:hover .func-text strong {
  color: var(--c-primary-strong);
}
.func-arrow {
  flex-shrink: 0;
  color: var(--c-faint);
  font-size: 15px;
  transition: color 0.18s ease;
}
.func-row:hover .func-arrow {
  color: var(--c-ink);
}

/* ---------- 编辑资料弹窗 ---------- */
.edit-form {
  display: flex;
  flex-direction: column;
  gap: 2px;
}
:deep(.el-form-item__label) {
  font-weight: 700;
  color: var(--c-ink-2);
  font-size: 13px;
  margin-bottom: 4px !important;
}
.avatar-picker {
  display: grid;
  grid-template-columns: repeat(6, 1fr);
  gap: 10px;
  width: 100%;
  padding-top: 4px;
}
.avatar-opt {
  position: relative;
  padding: 0;
  aspect-ratio: 1 / 1;
  border-radius: 50%;
  border: 1px solid transparent;
  background: transparent;
  cursor: pointer;
  overflow: visible;
  transition: border-color 0.18s ease;
}
.avatar-opt img {
  width: 100%;
  height: 100%;
  border-radius: 50%;
  object-fit: cover;
  border: 1px solid var(--c-line);
  display: block;
}
.avatar-opt.active {
  border-color: var(--c-ink);
}
.avatar-check {
  position: absolute;
  right: -3px;
  bottom: -3px;
  width: 18px;
  height: 18px;
  border-radius: 50%;
  background: var(--c-primary);
  color: var(--c-on-primary);
  display: none;
  place-items: center;
  border: 2px solid var(--c-surface);
  box-sizing: content-box;
}
.avatar-opt.active .avatar-check {
  display: grid;
}
.avatar-hint {
  margin-top: 10px;
  font-size: 12px;
  line-height: 1.6;
  color: var(--c-muted);
}
.dialog-foot {
  display: flex;
  justify-content: flex-end;
  gap: 10px;
}

@media (max-width: 1024px) {
  .profile-layout {
    grid-template-columns: minmax(0, 1fr);
    gap: 24px;
  }
  .side {
    position: static;
  }
  .stat-grid {
    grid-template-columns: repeat(2, minmax(0, 1fr));
  }
}
@media (max-width: 768px) {
  .page-head {
    margin-bottom: 24px;
  }
  .form-list,
  .func-list {
    padding-left: 16px;
    padding-right: 16px;
  }
}
@media (max-width: 640px) {
  .profile-page {
    padding-bottom: 48px;
  }
  .stat {
    padding: 14px 14px;
  }
  .stat strong {
    font-size: 24px;
  }
  .avatar-picker {
    gap: 7px;
  }
}
</style>
