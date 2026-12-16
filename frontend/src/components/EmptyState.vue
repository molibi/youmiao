<template>
  <div class="empty-state">
    <div class="empty-art">
      <img :src="image || '/images/p-cat-bed.jpg'" alt="" />
    </div>
    <h3>{{ title || '这里还没有内容' }}</h3>
    <p v-if="desc">{{ desc }}</p>
    <slot />
    <button v-if="actionText" type="button" class="btn btn-primary btn-sm" @click="$emit('action')">
      {{ actionText }}
    </button>
  </div>
</template>

<script setup>
defineProps({
  title: { type: String, default: '' },
  desc: { type: String, default: '' },
  image: { type: String, default: '' },
  actionText: { type: String, default: '' }
})
defineEmits(['action'])
</script>

<style scoped>
.empty-state {
  display: flex;
  flex-direction: column;
  align-items: center;
  gap: 10px;
  padding: 64px 20px;
  text-align: center;
}
.empty-art {
  width: 96px;
  height: 96px;
  margin-bottom: 8px;
  border-radius: 50%;
  overflow: hidden;
  border: 1px solid var(--c-line);
}
.empty-art img {
  width: 100%;
  height: 100%;
  object-fit: cover;
  filter: saturate(0.85);
}
h3 {
  font-size: 17px;
  font-weight: 800;
  color: var(--c-ink);
}
p {
  max-width: 36ch;
  font-size: 13.5px;
  color: var(--c-muted);
  line-height: 1.7;
}
</style>
