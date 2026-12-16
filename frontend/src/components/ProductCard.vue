<template>
  <article class="product-card" @click="goDetail">
    <div class="thumb">
      <img :src="product.image" :alt="product.name" loading="lazy" />
      <button class="quick-add" type="button" aria-label="加入购物车" @click.stop="$emit('add', product)">
        <el-icon :size="15"><Plus /></el-icon>
        <span>加购</span>
      </button>
    </div>
    <div class="body">
      <span class="tag">{{ tag }}</span>
      <h3 class="name">{{ product.name }}</h3>
      <p class="desc">{{ product.description }}</p>
      <div class="foot">
        <div class="price"><small>¥</small><strong>{{ yuan(product.price) }}</strong></div>
        <span class="sold">已售 {{ sold }}</span>
      </div>
    </div>
  </article>
</template>

<script setup>
import { computed } from 'vue'
import { useRouter } from 'vue-router'
import { seeded, yuan } from '@/utils/format'

const props = defineProps({
  product: { type: Object, required: true }
})
defineEmits(['add'])

const router = useRouter()

const CATEGORY_TAG = {
  11: '主粮',
  12: '零食',
  13: '清洁',
  14: '洗护',
  15: '出行',
  16: '上门护理'
}
const tag = computed(() => CATEGORY_TAG[props.product.categoryId] || '好物')
const sold = computed(() => seeded(props.product.id, 120, 1860))

function goDetail() {
  router.push(`/user/product/${props.product.id}`)
}
</script>

<style scoped>
.product-card {
  position: relative;
  display: flex;
  flex-direction: column;
  height: 100%;
  background: var(--c-surface);
  border: 1px solid var(--c-line);
  border-radius: 18px;
  overflow: hidden;
  cursor: pointer;
  transition: transform 0.28s cubic-bezier(0.2, 0.7, 0.2, 1), border-color 0.2s ease, box-shadow 0.28s ease;
}
.product-card:hover {
  transform: translateY(-4px);
  border-color: var(--c-line-strong);
  box-shadow: var(--shadow-md);
}
.thumb {
  position: relative;
  aspect-ratio: 1 / 1;
  overflow: hidden;
  background: var(--c-bg-soft);
}
.thumb img {
  width: 100%;
  height: 100%;
  object-fit: cover;
  transition: transform 0.6s cubic-bezier(0.2, 0.7, 0.2, 1);
}
.product-card:hover .thumb img {
  transform: scale(1.05);
}
.quick-add {
  position: absolute;
  right: 12px;
  bottom: 12px;
  height: 34px;
  padding: 0 14px;
  display: inline-flex;
  align-items: center;
  gap: 4px;
  border-radius: var(--radius-pill);
  border: none;
  background: var(--c-primary);
  color: var(--c-on-primary);
  font-size: 12.5px;
  font-weight: 700;
  cursor: pointer;
  box-shadow: 0 8px 18px rgba(8, 24, 40, 0.18);
  opacity: 0;
  transform: translateY(6px);
  transition: opacity 0.22s ease, transform 0.22s ease, background 0.18s ease;
}
.product-card:hover .quick-add {
  opacity: 1;
  transform: translateY(0);
}
.quick-add:hover {
  background: var(--c-primary-strong);
}
.body {
  display: flex;
  flex-direction: column;
  gap: 4px;
  padding: 14px 16px 16px;
  flex: 1;
}
.tag {
  font-size: 11.5px;
  font-weight: 700;
  letter-spacing: 0.06em;
  color: var(--c-primary);
}
.name {
  font-size: 15px;
  font-weight: 700;
  line-height: 1.45;
  color: var(--c-ink);
  display: -webkit-box;
  -webkit-line-clamp: 1;
  -webkit-box-orient: vertical;
  overflow: hidden;
}
.desc {
  font-size: 12.5px;
  line-height: 1.65;
  color: var(--c-muted);
  display: -webkit-box;
  -webkit-line-clamp: 2;
  -webkit-box-orient: vertical;
  overflow: hidden;
  min-height: 41px;
}
.foot {
  margin-top: auto;
  padding-top: 12px;
  display: flex;
  align-items: baseline;
  justify-content: space-between;
  gap: 8px;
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
  font-size: 20px;
  font-weight: 800;
  letter-spacing: -0.025em;
  font-variant-numeric: tabular-nums;
}
.sold {
  font-size: 11.5px;
  color: var(--c-faint);
  white-space: nowrap;
}

@media (hover: none) {
  .quick-add {
    opacity: 1;
    transform: none;
  }
}
</style>
