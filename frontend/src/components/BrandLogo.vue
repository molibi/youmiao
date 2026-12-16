<template>
  <span class="brand-logo" :class="[`tone-${tone}`, { compact }]">
    <span class="mark" aria-hidden="true">
      <svg viewBox="0 0 40 40">
        <rect width="40" height="40" rx="11" fill="var(--mark-bg)" />
        <path
          d="M10.6 18.2 11.2 8.8l6 4.3c1.9-.5 3.7-.7 5.6-.7s3.7.2 5.6.7l6-4.3.6 9.4c1.1 1.7 1.8 3.7 1.8 5.8 0 5.6-4.9 9.3-11.6 9.3s-11.6-3.7-11.6-9.3c0-2.1.7-4.1 1.8-5.8Z"
          fill="var(--mark-fg)"
        />
        <circle cx="15.8" cy="23.4" r="1.95" fill="var(--mark-eye)" />
        <circle cx="24.2" cy="23.4" r="1.95" fill="var(--mark-eye)" />
      </svg>
    </span>
    <span class="word">
      <strong>{{ zh }}</strong>
      <small v-if="!compact">{{ en }}</small>
    </span>
  </span>
</template>

<script setup>
defineProps({
  tone: { type: String, default: 'ink' }, // ink | light
  zh: { type: String, default: '友喵' },
  en: { type: String, default: 'YOUMIAO' },
  compact: { type: Boolean, default: false }
})
</script>

<style scoped>
.brand-logo {
  display: inline-flex;
  align-items: center;
  gap: 10px;
  line-height: 1;
}
.mark {
  display: inline-grid;
  place-items: center;
  width: 34px;
  height: 34px;
  flex-shrink: 0;
  --mark-bg: var(--c-primary);
  --mark-fg: var(--c-mark-fg);
  --mark-eye: var(--c-primary);
}
.mark svg {
  width: 100%;
  height: 100%;
  display: block;
}
.word {
  display: inline-flex;
  align-items: baseline;
  gap: 8px;
}
.word strong {
  font-family: var(--font-display);
  font-size: 20px;
  font-weight: 800;
  letter-spacing: 0.04em;
  color: var(--c-ink);
}
.word small {
  font-family: var(--font-num);
  font-size: 10px;
  font-weight: 700;
  letter-spacing: 0.24em;
  color: var(--c-muted);
}
/* 深色底上的反白版本 */
.tone-light .mark {
  --mark-bg: var(--c-logo-light-bg);
  --mark-fg: var(--c-logo-light-fg);
  --mark-eye: var(--c-logo-light-eye);
}
.tone-light .word strong {
  color: var(--c-on-dark);
}
.tone-light .word small {
  color: var(--c-on-dark-3);
}
</style>
