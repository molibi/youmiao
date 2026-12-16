<template>
  <footer class="site-footer">
    <div class="page-container">
      <div class="footer-top">
        <div class="footer-brand">
          <BrandLogo />
        </div>

        <div class="footer-cols">
          <div class="footer-col">
            <h4>逛友喵</h4>
            <router-link to="/user/home">首页</router-link>
            <router-link to="/user/products">宠物好物</router-link>
            <router-link to="/user/services">护理套餐</router-link>
            <router-link to="/user/home#story">关于友喵</router-link>
          </div>
          <div class="footer-col">
            <h4>我的</h4>
            <router-link to="/user/orders">我的订单</router-link>
            <router-link to="/user/cart">购物车</router-link>
            <router-link to="/user/address">收货地址</router-link>
            <router-link to="/user/profile">个人中心</router-link>
          </div>
          <div class="footer-col">
            <h4>服务</h4>
            <span>周一至周日 9:00 – 21:30</span>
            <span>上门护理 10:00 – 20:00</span>
            <span>广州市天河区珠江新城</span>
            <span>广州天河仓 48h 内发货</span>
          </div>
        </div>
      </div>

      <div class="footer-bottom">
        <span>© 2026 友喵 YOUMIAO · 宠物护理商城</span>
        <span class="footer-meta">
          <router-link to="/admin/login">管理端入口</router-link>
          <i></i>
          <span>支付为演示环境模拟支付</span>
        </span>
      </div>
    </div>
  </footer>
</template>

<script setup>
import BrandLogo from '@/components/BrandLogo.vue'
</script>

<style scoped>
.site-footer {
  background: var(--c-dark);
  color: var(--c-muted);
  padding: 60px 0 26px;
  border-top: 1px solid var(--c-line);
}
.footer-top {
  display: grid;
  grid-template-columns: minmax(0, 1fr) minmax(0, 1.15fr);
  gap: 64px;
  padding-bottom: 44px;
}
.footer-cols {
  display: grid;
  grid-template-columns: repeat(3, 1fr);
  gap: 32px;
  padding-top: 6px;
}
.footer-col {
  display: flex;
  flex-direction: column;
  gap: 11px;
  font-size: 13.5px;
  color: var(--c-muted);
}
.footer-col h4 {
  margin: 0 0 6px;
  font-size: 12px;
  font-weight: 700;
  color: var(--c-primary);
  letter-spacing: 0.12em;
}
.footer-col a {
  width: fit-content;
  transition: color 0.18s ease;
}
.footer-col a:hover {
  color: var(--c-primary-strong);
}

.footer-bottom {
  display: flex;
  justify-content: space-between;
  align-items: center;
  flex-wrap: wrap;
  gap: 12px;
  padding-top: 24px;
  border-top: 1px solid var(--c-dark-line);
  font-size: 12px;
  color: var(--c-faint);
}
.footer-meta {
  display: inline-flex;
  align-items: center;
  gap: 10px;
}
.footer-meta i {
  width: 3px;
  height: 3px;
  border-radius: 50%;
  background: currentColor;
}
.footer-meta a {
  color: var(--c-ink-2);
  transition: color 0.18s ease;
}
.footer-meta a:hover {
  color: var(--c-primary);
}

@media (max-width: 900px) {
  .site-footer { padding: 56px 0 24px; }
  .footer-top {
    grid-template-columns: 1fr;
    gap: 36px;
    padding-bottom: 36px;
  }
}
@media (max-width: 640px) {
  .footer-cols { grid-template-columns: 1fr 1fr; gap: 28px 20px; }
}
</style>
