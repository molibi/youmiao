<template>
  <div class="notfound-page">
    <div class="nf-inner">
      <router-link to="/user/home" class="nf-brand">
        <svg viewBox="0 0 64 64" width="24" height="24" aria-hidden="true">
          <g fill="currentColor">
            <ellipse cx="20" cy="24" rx="6" ry="8" transform="rotate(-20 20 24)" />
            <ellipse cx="32" cy="17" rx="6" ry="8.5" />
            <ellipse cx="44" cy="24" rx="6" ry="8" transform="rotate(20 44 24)" />
            <path d="M32 28c-9 0-15 7-15 14 0 5 4 8 9 8 3 0 4-1.5 6-1.5s3 1.5 6 1.5c5 0 9-3 9-8 0-7-6-14-15-14z" />
          </g>
        </svg>
        <strong>友喵 YOUMIAO</strong>
      </router-link>

      <div class="nf-art">
        <span class="nf-code">404</span>
        <img src="/images/p-teaser.jpg" alt="" />
      </div>

      <h1>这个页面被猫咪叼走了</h1>
      <p>你访问的页面可能已经搬走、改了名字，或者链接输错了一点点。好物与上门护理都还在原地等你。</p>

      <div class="nf-actions">
        <router-link to="/user/home" class="btn btn-primary">回到首页</router-link>
        <router-link to="/user/products" class="btn btn-ghost">逛逛好物</router-link>
      </div>

      <div class="nf-links">
        <router-link to="/user/services">护理套餐</router-link>
        <i></i>
        <router-link to="/user/orders">我的订单</router-link>
        <i></i>
        <router-link to="/admin/login">管理端入口</router-link>
      </div>
    </div>
  </div>
</template>

<script setup></script>

<style scoped>
.notfound-page {
  min-height: 100vh;
  display: grid;
  place-items: center;
  padding: 48px 20px;
  background: var(--c-bg);
}
.nf-inner {
  width: 100%;
  max-width: 460px;
  text-align: center;
}
.nf-brand {
  display: inline-flex;
  align-items: center;
  gap: 8px;
  color: var(--c-primary);
  margin-bottom: 40px;
}
.nf-brand strong {
  font-size: 15px;
  font-weight: 800;
  color: var(--c-ink);
  letter-spacing: 0.04em;
}
.nf-art {
  position: relative;
  width: 160px;
  height: 160px;
  margin: 0 auto 28px;
}
.nf-art img {
  width: 100%;
  height: 100%;
  border-radius: 50%;
  object-fit: cover;
  border: 1px solid var(--c-line);
}
.nf-code {
  position: absolute;
  top: -18px;
  left: -26px;
  font-family: var(--font-serif);
  font-style: italic;
  font-size: 40px;
  font-weight: 700;
  color: var(--c-primary);
  letter-spacing: -0.02em;
}
h1 {
  font-family: var(--font-display);
  font-size: 26px;
  font-weight: 800;
  letter-spacing: -0.02em;
  color: var(--c-ink);
}
p {
  margin-top: 12px;
  font-size: 14px;
  line-height: 1.8;
  color: var(--c-muted);
}
.nf-actions {
  margin-top: 28px;
  display: flex;
  justify-content: center;
  gap: 10px;
  flex-wrap: wrap;
}
.nf-links {
  margin-top: 32px;
  display: inline-flex;
  align-items: center;
  gap: 12px;
  font-size: 13px;
  color: var(--c-muted);
}
.nf-links a:hover {
  color: var(--c-primary);
}
.nf-links i {
  width: 3px;
  height: 3px;
  border-radius: 50%;
  background: var(--c-line-strong);
}
</style>
