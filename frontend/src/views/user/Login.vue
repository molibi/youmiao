<template>
  <div class="login-page">
    <!-- ============ 左：整幅品牌视觉 ============ -->
    <aside class="login-visual">
      <img class="visual-img" src="/images/login-cat.jpg" alt="友喵护理中心的白色长毛猫" />
      <div class="visual-scrim" aria-hidden="true"></div>

      <router-link to="/user/home" class="visual-brand" aria-label="返回友喵首页">
        <BrandLogo tone="light" />
      </router-link>

      <span class="visual-rail" aria-hidden="true">GUANGZHOU · TIANHE</span>

      <div class="visual-bottom">
        <div class="visual-copy">
          <p class="visual-kicker"><span class="k-dot"></span>友喵 · 猫咪专属护理商城</p>
          <h1>把每一次洗护，<br />变成猫咪的小假期</h1>
          <p class="visual-sub">持证护理师带工具上门，一对一低应激洗护；主粮、零食与清洁好物，从广州天河仓 48 小时内发出。</p>
        </div>

        <ul class="visual-stats">
          <li>
            <strong class="num">4.9</strong>
            <span>喵友评分</span>
          </li>
          <li>
            <strong class="num">3,200+</strong>
            <span>服务猫咪</span>
          </li>
          <li>
            <strong class="num">12<i>位</i></strong>
            <span>持证护理师</span>
          </li>
        </ul>
      </div>
    </aside>

    <!-- ============ 右：登录表单 ============ -->
    <main class="login-panel">
      <header class="panel-top">
        <router-link to="/user/home" class="back-link">
          <el-icon><ArrowLeft /></el-icon>
          返回商城首页
        </router-link>
        <div class="panel-top-right">
          <ThemeToggle with-label />
          <span class="panel-env">演示环境</span>
        </div>
      </header>

      <div class="panel-inner">
        <div class="login-head">
          <span class="panel-label">登录 / 注册</span>
          <h2>欢迎回来</h2>
          <p class="card-sub">登录后即可预约上门护理、同步购物车，并随时查看订单与护理记录。</p>
        </div>

        <form class="form" novalidate @submit.prevent="submit">
          <div class="field">
            <label class="field-label" for="login-phone">手机号</label>
            <div class="input-line">
              <span class="dial" aria-hidden="true">+86</span>
              <input
                id="login-phone"
                v-model="phone"
                class="line-input"
                type="tel"
                inputmode="numeric"
                maxlength="11"
                autocomplete="tel"
                placeholder="请输入 11 位手机号"
                @input="onPhoneInput($event.target.value)"
              />
            </div>
          </div>

          <div class="field">
            <label class="field-label" for="login-code">验证码</label>
            <div class="code-row">
              <div class="input-line">
                <input
                  id="login-code"
                  v-model="code"
                  class="line-input code-input"
                  type="text"
                  inputmode="numeric"
                  maxlength="6"
                  autocomplete="one-time-code"
                  placeholder="请输入 6 位验证码"
                  @input="onCodeInput($event.target.value)"
                  @keyup.enter="submit"
                />
              </div>
              <button type="button" class="code-btn" :disabled="countdown > 0" @click="sendCode">
                {{ countdown > 0 ? `${countdown}s 后重发` : '获取验证码' }}
              </button>
            </div>
            <div class="code-hint">
              <span>演示环境不发送真实短信</span>
              <button type="button" class="text-link" @click="fillDemoCode">填入演示验证码</button>
            </div>
          </div>

          <button type="submit" class="submit-btn" :disabled="loading">
            <span>{{ loading ? '登录中…' : '登录 / 注册' }}</span>
            <el-icon v-if="!loading"><ArrowRight /></el-icon>
          </button>
        </form>

        <div class="or"><span>或</span></div>

        <div class="demo-block">
          <button type="button" class="demo-btn" :disabled="loading" @click="demoLogin">
            使用演示账号一键登录
          </button>
          <p class="demo-tip">演示账号 <b class="num">13800138000</b> · 验证码 <b class="num">123456</b></p>
        </div>

        <div class="card-foot">
          <p class="foot-note">未注册的手机号将自动创建友喵账号</p>
          <router-link to="/user/home" class="foot-link">
            先逛逛
            <el-icon><ArrowRight /></el-icon>
          </router-link>
        </div>
      </div>

      <footer class="panel-foot">
        <span>© 2026 友喵 YOUMIAO</span>
        <span>猫咪专属的一站式宠物护理商城</span>
      </footer>
    </main>
  </div>
</template>

<script setup>
import { onMounted, onUnmounted, ref } from 'vue'
import { useRoute, useRouter } from 'vue-router'
import { ElMessage } from 'element-plus'
import { useUserStore } from '@/stores/user'
import BrandLogo from '@/components/BrandLogo.vue'
import ThemeToggle from '@/components/ThemeToggle.vue'

const route = useRoute()
const router = useRouter()
const userStore = useUserStore()

const PHONE_RE = /^1\d{10}$/
const DEMO_PHONE = '13800138000'
const DEMO_CODE = '123456'

const phone = ref('')
const code = ref('')
const loading = ref(false)
const countdown = ref(0)
let timer = null

function resolveRedirect() {
  const target = route.query.redirect
  if (typeof target === 'string' && target.startsWith('/user') && !target.startsWith('/user/login')) {
    return target
  }
  return '/user/home'
}

function onPhoneInput(val) {
  const next = String(val || '').replace(/\D/g, '').slice(0, 11)
  if (next !== phone.value) phone.value = next
}

function onCodeInput(val) {
  const next = String(val || '').replace(/\D/g, '').slice(0, 6)
  if (next !== code.value) code.value = next
}

function stopTimer() {
  if (timer) {
    clearInterval(timer)
    timer = null
  }
}

function sendCode() {
  if (countdown.value > 0) return
  if (!PHONE_RE.test(phone.value)) {
    ElMessage.warning('请输入正确的 11 位手机号')
    return
  }
  ElMessage.success('演示验证码已发送：123456')
  countdown.value = 60
  stopTimer()
  timer = setInterval(() => {
    countdown.value -= 1
    if (countdown.value <= 0) {
      countdown.value = 0
      stopTimer()
    }
  }, 1000)
}

function fillDemoCode() {
  code.value = DEMO_CODE
  ElMessage.success('已填入演示验证码 123456')
}

async function doLogin() {
  if (loading.value) return
  loading.value = true
  try {
    await userStore.login({ phone: phone.value, code: code.value })
    ElMessage.success('登录成功，欢迎回到友喵')
    router.replace(resolveRedirect())
  } catch (e) {
    // 错误提示已由请求拦截器统一处理
  } finally {
    loading.value = false
  }
}

function submit() {
  if (loading.value) return
  if (!PHONE_RE.test(phone.value)) {
    ElMessage.warning('请输入正确的 11 位手机号')
    return
  }
  if (!code.value) {
    ElMessage.warning('请输入验证码（演示验证码 123456）')
    return
  }
  doLogin()
}

function demoLogin() {
  if (loading.value) return
  phone.value = DEMO_PHONE
  code.value = DEMO_CODE
  doLogin()
}

onMounted(() => {
  if (userStore.isLogin) {
    router.replace(resolveRedirect())
  }
})

onUnmounted(stopTimer)
</script>

<style scoped>
/* ============================================================
   页面骨架：左整幅影像 + 右纯白表单，铺满视口
   ============================================================ */
.login-page {
  display: grid;
  grid-template-columns: minmax(0, 1.08fr) minmax(460px, 0.92fr);
  min-height: 100vh;
  background: var(--c-bg);
  color: var(--c-ink);
}

/* ============================================================
   左：品牌视觉
   ============================================================ */
.login-visual {
  position: relative;
  min-height: 100vh;
  overflow: hidden;
  background: #0d2b38;
  color: var(--c-ink);
  isolation: isolate;
}
.visual-img {
  position: absolute;
  inset: 0;
  width: 100%;
  height: 100%;
  object-fit: cover;
  object-position: 62% 30%;
  z-index: -2;
  animation: kenburns 2.2s cubic-bezier(0.2, 0.7, 0.2, 1) both;
}
@keyframes kenburns {
  from { transform: scale(1.08); }
  to { transform: scale(1); }
}
.visual-scrim {
  position: absolute;
  inset: 0;
  z-index: -1;
  background:
    linear-gradient(180deg, rgba(6, 19, 27, 0.52) 0%, rgba(6, 19, 27, 0) 22%, rgba(6, 19, 27, 0.1) 40%, rgba(6, 19, 27, 0.58) 60%, rgba(6, 19, 27, 0.9) 82%, rgba(6, 19, 27, 0.97) 100%),
    linear-gradient(90deg, rgba(6, 19, 27, 0.3) 0%, rgba(6, 19, 27, 0) 48%);
}
.visual-brand {
  position: absolute;
  top: 36px;
  left: 44px;
  display: inline-flex;
  z-index: 2;
}
.visual-rail {
  position: absolute;
  top: 44px;
  right: 38px;
  writing-mode: vertical-rl;
  font-family: var(--font-num);
  font-size: 10.5px;
  font-weight: 700;
  letter-spacing: 0.34em;
  color: rgba(240, 233, 218, 0.55);
  z-index: 2;
}

.visual-bottom {
  position: absolute;
  left: 44px;
  right: 44px;
  bottom: 44px;
  z-index: 2;
}
.visual-kicker {
  display: inline-flex;
  align-items: center;
  gap: 9px;
  font-size: 13px;
  font-weight: 600;
  letter-spacing: 0.04em;
  color: rgba(243, 236, 224, 0.84);
  animation: rise 0.9s cubic-bezier(0.2, 0.7, 0.2, 1) 0.1s both;
}
.k-dot {
  width: 7px;
  height: 7px;
  border-radius: 50%;
  background: var(--c-cyan);
  box-shadow: 0 0 0 4px rgba(111, 208, 224, 0.24);
}
.visual-copy h1 {
  margin-top: 18px;
  font-family: var(--font-display);
  font-size: clamp(34px, 3.5vw, 54px);
  font-weight: 800;
  line-height: 1.14;
  letter-spacing: -0.03em;
  color: #f6efe1;
  animation: rise 0.9s cubic-bezier(0.2, 0.7, 0.2, 1) 0.18s both;
}
.visual-sub {
  margin-top: 18px;
  max-width: 42ch;
  font-size: 14.5px;
  line-height: 1.85;
  color: rgba(240, 233, 218, 0.76);
  animation: rise 0.9s cubic-bezier(0.2, 0.7, 0.2, 1) 0.26s both;
}
.visual-stats {
  margin-top: 36px;
  padding-top: 24px;
  border-top: 1px solid rgba(231, 214, 178, 0.24);
  display: flex;
  gap: 0;
  animation: rise 0.9s cubic-bezier(0.2, 0.7, 0.2, 1) 0.34s both;
}
.visual-stats li {
  flex: 1;
  min-width: 0;
  padding-left: 24px;
  border-left: 1px solid rgba(231, 214, 178, 0.2);
}
.visual-stats li:first-child {
  padding-left: 0;
  border-left: none;
}
.visual-stats strong {
  display: block;
  font-family: var(--font-num);
  font-size: 30px;
  font-weight: 700;
  line-height: 1.1;
  letter-spacing: -0.01em;
  color: var(--c-on-visual-strong);
}
.visual-stats strong i {
  margin-left: 3px;
  font-style: normal;
  font-family: var(--font-sans);
  font-size: 13px;
  font-weight: 600;
  color: rgba(240, 233, 218, 0.72);
}
.visual-stats span {
  display: block;
  margin-top: 5px;
  font-size: 12.5px;
  color: rgba(240, 233, 218, 0.62);
}

@keyframes rise {
  from { opacity: 0; transform: translateY(18px); }
  to { opacity: 1; transform: none; }
}

/* ============================================================
   右：表单面板
   ============================================================ */
.login-panel {
  display: flex;
  flex-direction: column;
  min-width: 0;
  min-height: 100vh;
  padding: 28px 48px 22px;
  background: var(--c-bg);
}
.panel-top {
  display: flex;
  align-items: center;
  justify-content: space-between;
  gap: 16px;
  flex-shrink: 0;
}
.back-link {
  display: inline-flex;
  align-items: center;
  gap: 6px;
  font-size: 13px;
  font-weight: 600;
  color: var(--c-ink-2);
  transition: color 0.18s ease;
}
.back-link .el-icon {
  font-size: 13px;
  transition: transform 0.2s ease;
}
.back-link:hover {
  color: var(--c-primary);
}
.back-link:hover .el-icon {
  transform: translateX(-3px);
}
.panel-top-right {
  display: inline-flex;
  align-items: center;
  gap: 8px;
}
.panel-env {
  display: inline-flex;
  align-items: center;
  height: 26px;
  padding: 0 11px;
  border-radius: var(--radius-pill);
  border: 1px solid var(--c-line-strong);
  background: var(--c-surface-2);
  font-size: 12px;
  font-weight: 600;
  letter-spacing: 0.02em;
  color: var(--c-ink-2);
  white-space: nowrap;
}

.panel-inner {
  width: 100%;
  max-width: 384px;
  margin: auto;
  padding: 24px 0 18px;
}

.panel-label {
  display: inline-flex;
  align-items: center;
  gap: 9px;
  font-size: 12.5px;
  font-weight: 700;
  letter-spacing: 0.04em;
  color: var(--c-primary);
}
.panel-label::before {
  content: '';
  width: 18px;
  height: 2px;
  border-radius: 2px;
  background: currentColor;
}
.login-head h2 {
  margin-top: 12px;
  font-family: var(--font-display);
  font-size: 38px;
  font-weight: 800;
  letter-spacing: -0.03em;
  line-height: 1.15;
  color: var(--c-ink);
}
.card-sub {
  margin-top: 10px;
  font-size: 14px;
  line-height: 1.75;
  color: var(--c-muted);
}

/* ---------- 表单：底线式输入 ---------- */
.form {
  margin-top: 30px;
}
.field + .field {
  margin-top: 22px;
}
.field-label {
  display: block;
  margin-bottom: 2px;
  font-size: 12.5px;
  font-weight: 700;
  letter-spacing: 0.04em;
  color: var(--c-muted);
  transition: color 0.18s ease;
}
.field:focus-within .field-label {
  color: var(--c-primary);
}
.input-line {
  position: relative;
  display: flex;
  align-items: center;
  gap: 12px;
  height: 52px;
  border-bottom: 1px solid var(--c-line-strong);
}
.input-line::after {
  content: '';
  position: absolute;
  left: 0;
  right: 0;
  bottom: -1px;
  height: 2px;
  background: var(--c-primary);
  transform: scaleX(0);
  transform-origin: left center;
  transition: transform 0.3s cubic-bezier(0.2, 0.7, 0.2, 1);
}
.input-line:focus-within::after {
  transform: scaleX(1);
}
.dial {
  flex-shrink: 0;
  padding-right: 12px;
  border-right: 1px solid var(--c-line-strong);
  font-family: var(--font-num);
  font-size: 15px;
  font-weight: 700;
  line-height: 1;
  color: var(--c-ink);
}
.line-input {
  flex: 1;
  min-width: 0;
  height: 100%;
  border: none;
  outline: none;
  background: transparent;
  font-family: var(--font-sans);
  font-size: 17px;
  font-weight: 600;
  letter-spacing: 0.02em;
  color: var(--c-ink);
  font-variant-numeric: tabular-nums;
}
.line-input::placeholder {
  font-size: 14.5px;
  font-weight: 400;
  letter-spacing: 0;
  color: var(--c-faint);
}
.code-input {
  letter-spacing: 0.14em;
}

.code-row {
  display: flex;
  align-items: center;
  gap: 18px;
}
.code-row .input-line {
  flex: 1;
  min-width: 0;
}
.code-btn {
  flex-shrink: 0;
  height: 52px;
  padding: 0;
  border: none;
  background: transparent;
  font-size: 13.5px;
  font-weight: 700;
  color: var(--c-primary);
  white-space: nowrap;
  cursor: pointer;
  transition: color 0.18s ease;
}
.code-btn:hover:not(:disabled) {
  color: var(--c-primary-strong);
}
.code-btn:disabled {
  color: var(--c-faint);
  cursor: not-allowed;
}

.code-hint {
  margin-top: 10px;
  display: flex;
  align-items: center;
  justify-content: space-between;
  gap: 10px;
  font-size: 12px;
  color: var(--c-faint);
}
.text-link {
  border: none;
  background: transparent;
  padding: 0;
  font-size: 12px;
  font-weight: 700;
  color: var(--c-ink-2);
  cursor: pointer;
  text-decoration: underline;
  text-underline-offset: 3px;
  text-decoration-color: var(--c-line-strong);
  transition: color 0.16s ease, text-decoration-color 0.16s ease;
}
.text-link:hover {
  color: var(--c-primary);
  text-decoration-color: var(--c-primary);
}

.submit-btn {
  width: 100%;
  height: 54px;
  margin-top: 28px;
  display: inline-flex;
  align-items: center;
  justify-content: center;
  gap: 8px;
  border: none;
  border-radius: var(--radius-pill);
  background: var(--c-primary);
  color: var(--c-on-primary);
  font-size: 16px;
  font-weight: 700;
  letter-spacing: 0.04em;
  cursor: pointer;
  transition: background 0.2s ease, box-shadow 0.2s ease, transform 0.2s ease;
}
.submit-btn .el-icon {
  font-size: 15px;
  transition: transform 0.22s ease;
}
.submit-btn:hover:not(:disabled) {
  background: var(--c-primary-strong);
  box-shadow: 0 12px 28px var(--c-primary-glow);
}
.submit-btn:hover:not(:disabled) .el-icon {
  transform: translateX(4px);
}
.submit-btn:active:not(:disabled) {
  transform: translateY(1px);
}
.submit-btn:disabled {
  opacity: 0.6;
  cursor: not-allowed;
}

.or {
  display: flex;
  align-items: center;
  gap: 14px;
  margin: 20px 0 16px;
  font-size: 12px;
  color: var(--c-faint);
}
.or::before,
.or::after {
  content: '';
  flex: 1;
  height: 1px;
  background: var(--c-line);
}

.demo-btn {
  width: 100%;
  height: 50px;
  display: inline-flex;
  align-items: center;
  justify-content: center;
  border-radius: var(--radius-pill);
  border: 1px solid var(--c-line-strong);
  background: transparent;
  color: var(--c-ink);
  font-size: 14px;
  font-weight: 700;
  cursor: pointer;
  transition: border-color 0.18s ease, background 0.18s ease, color 0.18s ease;
}
.demo-btn:hover:not(:disabled) {
  border-color: var(--c-primary);
  color: var(--c-primary);
  background: var(--c-primary-tint);
}
.demo-btn:disabled {
  opacity: 0.55;
  cursor: not-allowed;
}
.demo-tip {
  margin-top: 12px;
  text-align: center;
  font-size: 12px;
  color: var(--c-faint);
}
.demo-tip b {
  font-family: var(--font-num);
  font-weight: 700;
  letter-spacing: 0.03em;
  color: var(--c-muted);
}

.card-foot {
  margin-top: 26px;
  padding-top: 18px;
  border-top: 1px solid var(--c-line);
  display: flex;
  align-items: center;
  justify-content: space-between;
  gap: 12px;
  flex-wrap: wrap;
}
.foot-note {
  font-size: 12.5px;
  color: var(--c-muted);
}
.foot-link {
  display: inline-flex;
  align-items: center;
  gap: 4px;
  font-size: 12.5px;
  font-weight: 700;
  color: var(--c-ink-2);
  transition: color 0.18s ease;
}
.foot-link .el-icon {
  font-size: 11px;
  transition: transform 0.2s ease;
}
.foot-link:hover {
  color: var(--c-primary);
}
.foot-link:hover .el-icon {
  transform: translateX(3px);
}

.panel-foot {
  flex-shrink: 0;
  display: flex;
  justify-content: space-between;
  gap: 12px;
  flex-wrap: wrap;
  font-size: 11.5px;
  color: var(--c-faint);
}

/* 入场节奏 */
.login-head { animation: rise 0.75s cubic-bezier(0.2, 0.7, 0.2, 1) 0.06s both; }
.form { animation: rise 0.75s cubic-bezier(0.2, 0.7, 0.2, 1) 0.14s both; }
.or,
.demo-block { animation: rise 0.75s cubic-bezier(0.2, 0.7, 0.2, 1) 0.22s both; }
.card-foot { animation: rise 0.75s cubic-bezier(0.2, 0.7, 0.2, 1) 0.3s both; }

/* ============================================================
   响应式
   ============================================================ */
@media (max-width: 1080px) {
  .login-page {
    grid-template-columns: minmax(0, 0.95fr) minmax(0, 1fr);
  }
  .visual-bottom { left: 32px; right: 32px; bottom: 32px; }
  .visual-brand { top: 28px; left: 32px; }
  .visual-stats strong { font-size: 24px; }
  .visual-stats li { padding-left: 16px; }
  .login-panel { padding: 28px 36px 22px; }
}

@media (max-width: 900px) {
  .login-page {
    grid-template-columns: minmax(0, 1fr);
    min-height: 100vh;
  }
  .login-visual {
    min-height: 0;
    height: 36vh;
    min-height: 270px;
    max-height: 360px;
  }
  .visual-img { object-position: 60% 28%; }
  .visual-rail { display: none; }
  .visual-brand { top: 20px; left: 22px; }
  .visual-brand :deep(.mark) { width: 30px; height: 30px; }
  .visual-brand :deep(.word strong) { font-size: 18px; }
  .visual-bottom { left: 22px; right: 22px; bottom: 22px; }
  .visual-kicker { font-size: 12px; }
  .visual-copy h1 { margin-top: 10px; font-size: 26px; line-height: 1.2; }
  .visual-sub,
  .visual-stats { display: none; }
  .login-panel {
    min-height: 0;
    flex: 1;
    padding: 20px 24px 28px;
  }
  .panel-env { display: none; }
  .panel-inner {
    margin: 0 auto;
    padding: 28px 0 24px;
    max-width: 440px;
  }
  .login-head h2 { font-size: 30px; }
  .form { margin-top: 28px; }
  .panel-foot { justify-content: center; }
  .panel-foot span:last-child { display: none; }
}

@media (max-width: 380px) {
  .login-panel { padding: 18px 18px 24px; }
  .login-head h2 { font-size: 27px; }
  .code-row { gap: 12px; }
  .code-btn { font-size: 13px; }
}

@media (prefers-reduced-motion: reduce) {
  .visual-img,
  .visual-kicker,
  .visual-copy h1,
  .visual-sub,
  .visual-stats,
  .login-head,
  .form,
  .or,
  .demo-block,
  .card-foot {
    animation: none;
  }
}
</style>
