<template>
  <div class="login-page">
    <!-- 左侧品牌 + 图片 -->
    <section class="login-visual">
      <router-link to="/user/home" class="visual-brand" aria-label="返回友喵首页">
        <BrandLogo />
      </router-link>

      <figure class="visual-figure">
        <img src="/images/login-cat.jpg" alt="友喵护理中心的猫咪" loading="lazy" />
      </figure>
    </section>

    <!-- 右侧登录卡 -->
    <section class="login-panel">
      <div class="login-theme"><ThemeToggle /></div>
      <div class="panel-inner">
        <router-link to="/user/home" class="mobile-brand">
          <BrandLogo />
          <span class="mobile-role">运营后台</span>
        </router-link>

        <div class="login-card">
          <div class="card-head">
            <span class="eyebrow">运营后台登录</span>
            <h2>欢迎回来</h2>
            <p>使用管理员账号登录，开始今天的门店运营工作。</p>
          </div>

          <el-form ref="formRef" :model="form" :rules="rules" label-position="top" class="login-form" @submit.prevent="submit">
            <el-form-item label="用户名" prop="username">
              <el-input
                v-model="form.username"
                size="large"
                placeholder="请输入用户名（演示：admin）"
                autocomplete="username"
                @keyup.enter="submit"
              >
                <template #prefix><el-icon><User /></el-icon></template>
              </el-input>
            </el-form-item>

            <el-form-item label="密码" prop="password">
              <el-input
                v-model="form.password"
                type="password"
                size="large"
                show-password
                placeholder="请输入密码（演示：123456）"
                autocomplete="current-password"
                @keyup.enter="submit"
              >
                <template #prefix><el-icon><Lock /></el-icon></template>
              </el-input>
            </el-form-item>

            <div class="form-assist">
              <button type="button" class="fill-btn" @click="fillDemo">填入演示账号</button>
              <span class="assist-tip">演示账号 admin / 123456</span>
            </div>

            <button type="button" class="btn btn-primary btn-lg btn-block submit-btn" :disabled="submitting" @click="submit">
              <span v-if="submitting" class="spinner" aria-hidden="true"></span>
              <span>{{ submitting ? '正在登录…' : '登录运营后台' }}</span>
              <el-icon v-if="!submitting"><ArrowRight /></el-icon>
            </button>
          </el-form>

          <div class="card-foot">
            <router-link to="/user/home" class="foot-link">
              <el-icon><ArrowLeft /></el-icon>
              返回用户端商城
            </router-link>
            <span class="foot-note">仅限门店管理员使用</span>
          </div>
        </div>
      </div>
    </section>
  </div>
</template>

<script setup>
import { onMounted, reactive, ref } from 'vue'
import { useRoute, useRouter } from 'vue-router'
import { ElMessage } from 'element-plus'
import { useAdminStore } from '@/stores/admin'
import BrandLogo from '@/components/BrandLogo.vue'
import ThemeToggle from '@/components/ThemeToggle.vue'

const route = useRoute()
const router = useRouter()
const adminStore = useAdminStore()

const formRef = ref(null)
const submitting = ref(false)
const form = reactive({ username: '', password: '' })

const rules = {
  username: [{ required: true, message: '请输入用户名', trigger: 'blur' }],
  password: [{ required: true, message: '请输入密码', trigger: 'blur' }]
}

function redirectTarget() {
  const r = route.query.redirect
  if (typeof r === 'string' && r.startsWith('/admin') && !r.startsWith('/admin/login')) {
    return r
  }
  return '/admin/dashboard'
}

onMounted(() => {
  // 已登录时直接进入工作台
  if (adminStore.isLogin) {
    router.replace(redirectTarget())
  }
})

function fillDemo() {
  form.username = 'admin'
  form.password = '123456'
  formRef.value?.clearValidate()
}

async function submit() {
  if (submitting.value) return
  try {
    await formRef.value.validate()
  } catch (e) {
    return
  }
  submitting.value = true
  try {
    await adminStore.login({ username: form.username.trim(), password: form.password })
    ElMessage.success('登录成功')
    router.replace(redirectTarget())
  } catch (e) {
    // 错误提示由请求拦截器统一处理
  } finally {
    submitting.value = false
  }
}
</script>

<style scoped>
.login-page {
  min-height: 100vh;
  display: grid;
  grid-template-columns: minmax(0, 1fr) minmax(0, 1fr);
  background: var(--c-bg);
  color: var(--c-ink);
}

/* ---------- 左侧品牌面板：只留 Logo 与一张图 ---------- */
.login-visual {
  display: flex;
  flex-direction: column;
  gap: 28px;
  min-width: 0;
  min-height: 100vh;
  padding: 40px 48px 48px;
  background: var(--c-bg-soft);
  border-right: 1px solid var(--c-line);
}
.visual-brand {
  display: inline-flex;
  align-items: center;
  align-self: flex-start;
  flex-shrink: 0;
}
.visual-figure {
  position: relative;
  flex: 1;
  margin: 0;
  width: 100%;
  min-height: 0;
  border-radius: 24px;
  overflow: hidden;
  background: var(--c-surface);
}
.visual-figure img {
  position: absolute;
  inset: 0;
  width: 100%;
  height: 100%;
  object-fit: cover;
  object-position: 62% 32%;
}

/* ---------- 右侧登录卡 ---------- */
.login-panel {
  position: relative;
  display: flex;
  align-items: center;
  justify-content: center;
  padding: 48px 32px;
  min-width: 0;
}
.login-theme {
  position: absolute;
  top: 28px;
  right: 32px;
  z-index: 5;
}
.panel-inner {
  width: 100%;
  max-width: 400px;
}

.mobile-brand {
  display: none;
  align-items: center;
  gap: 12px;
  margin-bottom: 20px;
}
.mobile-role {
  padding-left: 12px;
  border-left: 1px solid var(--c-line-strong);
  font-size: 13px;
  font-weight: 700;
  color: var(--c-muted);
}

.login-card {
  padding: 36px 36px 28px;
  background: var(--c-surface);
  border: 1px solid var(--c-line);
  border-radius: var(--radius-lg);
}
.eyebrow {
  display: inline-flex;
  align-items: center;
  gap: 8px;
  font-size: 11.5px;
  font-weight: 700;
  letter-spacing: 0.16em;
  color: var(--c-muted);
}
.eyebrow::before {
  content: '';
  width: 14px;
  height: 1.5px;
  background: currentColor;
}
.card-head h2 {
  margin-top: 10px;
  font-family: var(--font-display);
  font-size: 28px;
  font-weight: 800;
  letter-spacing: -0.02em;
  color: var(--c-ink);
  line-height: 1.2;
}
.card-head p {
  margin-top: 8px;
  font-size: 13.5px;
  color: var(--c-muted);
}

.login-form {
  margin-top: 24px;
}
.login-form :deep(.el-form-item) {
  margin-bottom: 18px;
}
.login-form :deep(.el-form-item__label) {
  padding-bottom: 6px;
  font-size: 13px;
  font-weight: 700;
  color: var(--c-ink-2);
  line-height: 1.4;
}
.login-form :deep(.el-input__wrapper) {
  min-height: 46px;
  background: var(--c-surface);
}
.login-form :deep(.el-input__inner) {
  font-size: 14px;
}
.login-form :deep(.el-input__prefix) {
  font-size: 15px;
  color: var(--c-muted);
}

.form-assist {
  display: flex;
  align-items: center;
  justify-content: space-between;
  gap: 10px;
  margin: -2px 0 18px;
}
.fill-btn {
  height: 30px;
  padding: 0 12px;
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
.fill-btn:hover {
  border-color: var(--c-ink);
  color: var(--c-ink);
}
.assist-tip {
  font-size: 12px;
  color: var(--c-muted);
}

.submit-btn {
  gap: 8px;
  font-size: 15px;
}
.spinner {
  width: 15px;
  height: 15px;
  border-radius: 50%;
  border: 2px solid color-mix(in srgb, var(--c-on-primary) 32%, transparent);
  border-top-color: var(--c-on-primary);
  animation: spin 0.7s linear infinite;
}
@keyframes spin {
  to {
    transform: rotate(360deg);
  }
}

.card-foot {
  margin-top: 24px;
  padding-top: 16px;
  border-top: 1px solid var(--c-line);
  display: flex;
  align-items: center;
  justify-content: space-between;
  gap: 10px;
  flex-wrap: wrap;
}
.foot-link {
  display: inline-flex;
  align-items: center;
  gap: 5px;
  font-size: 13px;
  font-weight: 700;
  color: var(--c-ink-2);
  transition: color 0.16s ease;
}
.foot-link:hover {
  color: var(--c-primary);
}
.foot-note {
  font-size: 12px;
  color: var(--c-muted);
}

@media (max-width: 1024px) {
  .login-visual {
    padding: 32px 32px 36px;
  }
}

@media (max-width: 900px) {
  .login-page {
    grid-template-columns: minmax(0, 1fr);
  }
  .login-visual {
    display: none;
  }
  .mobile-brand {
    display: inline-flex;
  }
  .login-panel {
    padding: 32px 18px 40px;
    align-items: flex-start;
  }
  .panel-inner {
    max-width: 420px;
    margin: 0 auto;
  }
  .login-card {
    padding: 28px 22px 22px;
  }
  .card-head h2 {
    font-size: 24px;
  }
}
</style>
