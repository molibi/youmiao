<template>
  <article class="service-card" @click="goDetail">
    <div class="thumb">
      <img :src="service.image" :alt="service.name" loading="lazy" />
      <span class="badge">上门护理</span>
    </div>
    <div class="body">
      <h3>{{ service.name }}</h3>
      <p class="desc">{{ service.description }}</p>
      <ul v-if="items && items.length" class="items">
        <li v-for="item in items.slice(0, 3)" :key="item.name">
          {{ item.name }}<template v-if="item.copies > 1"> ×{{ item.copies }}</template>
        </li>
        <li v-if="items.length > 3" class="more">+{{ items.length - 3 }}</li>
      </ul>
      <div class="foot">
        <div class="price"><small>¥</small><strong>{{ yuan(service.price) }}</strong><span>/ 次</span></div>
        <span class="detail-link">查看<el-icon><ArrowRight /></el-icon></span>
      </div>
    </div>
  </article>
</template>

<script setup>
import { useRouter } from 'vue-router'
import { yuan } from '@/utils/format'

const props = defineProps({
  service: { type: Object, required: true },
  items: { type: Array, default: () => [] }
})

const router = useRouter()
const goDetail = () => router.push(`/user/service/${props.service.id}`)
</script>

<style scoped>
.service-card {
  display: flex;
  flex-direction: column;
  height: 100%;
  background: var(--c-surface);
  border: 1px solid var(--c-line);
  border-radius: 20px;
  overflow: hidden;
  cursor: pointer;
  transition: transform 0.28s cubic-bezier(0.2, 0.7, 0.2, 1), border-color 0.2s ease, box-shadow 0.28s ease;
}
.service-card:hover {
  transform: translateY(-4px);
  border-color: var(--c-line-strong);
  box-shadow: var(--shadow-md);
}
.thumb {
  position: relative;
  aspect-ratio: 16 / 10;
  overflow: hidden;
  background: var(--c-primary-soft);
}
.thumb img {
  width: 100%;
  height: 100%;
  object-fit: cover;
  transition: transform 0.6s cubic-bezier(0.2, 0.7, 0.2, 1);
}
.service-card:hover .thumb img {
  transform: scale(1.05);
}
.badge {
  position: absolute;
  top: 14px;
  left: 14px;
  display: inline-flex;
  align-items: center;
  gap: 6px;
  height: 28px;
  padding: 0 12px;
  border-radius: var(--radius-pill);
  background: var(--c-glass-bg);
  border: 1px solid var(--c-glass-border);
  color: var(--c-ink);
  font-size: 11.5px;
  font-weight: 700;
  letter-spacing: 0.03em;
}
.badge::before {
  content: '';
  width: 5px;
  height: 5px;
  border-radius: 50%;
  background: var(--c-cyan);
}
.body {
  display: flex;
  flex-direction: column;
  gap: 8px;
  padding: 20px 22px 22px;
  flex: 1;
}
.body h3 {
  font-size: 18px;
  font-weight: 800;
  letter-spacing: -0.015em;
  color: var(--c-ink);
}
.desc {
  font-size: 13px;
  line-height: 1.7;
  color: var(--c-muted);
  display: -webkit-box;
  -webkit-line-clamp: 2;
  -webkit-box-orient: vertical;
  overflow: hidden;
}
.items {
  display: flex;
  flex-wrap: wrap;
  gap: 6px;
  margin-top: 2px;
}
.items li {
  padding: 4px 9px;
  border-radius: var(--radius-xs);
  background: var(--c-bg-soft);
  font-size: 12px;
  font-weight: 600;
  color: var(--c-ink-2);
}
.items .more {
  background: transparent;
  color: var(--c-faint);
  padding-left: 0;
}
.foot {
  margin-top: auto;
  padding-top: 14px;
  display: flex;
  align-items: center;
  justify-content: space-between;
  border-top: 1px solid var(--c-line);
}
.price {
  display: inline-flex;
  align-items: baseline;
  gap: 2px;
  color: var(--c-ink);
}
.price small {
  font-size: 12px;
  font-weight: 700;
  color: var(--c-hot);
}
.price strong {
  font-size: 24px;
  font-weight: 800;
  letter-spacing: -0.03em;
  font-variant-numeric: tabular-nums;
}
.price span {
  margin-left: 3px;
  font-size: 12px;
  color: var(--c-faint);
}
.detail-link {
  display: inline-flex;
  align-items: center;
  gap: 3px;
  font-size: 13px;
  font-weight: 700;
  color: var(--c-ink);
  transition: color 0.18s ease;
}
.detail-link .el-icon {
  font-size: 12px;
  transition: transform 0.2s ease;
}
.service-card:hover .detail-link {
  color: var(--c-primary);
}
.service-card:hover .detail-link .el-icon {
  transform: translateX(3px);
}
</style>
