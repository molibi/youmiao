<template>
  <button
    type="button"
    class="theme-toggle"
    :class="{ labeled: withLabel }"
    :title="label"
    :aria-label="label"
    :aria-pressed="isDark"
    @click="toggleTheme"
  >
    <el-icon class="ico"><component :is="isDark ? Sunny : Moon" /></el-icon>
    <span v-if="withLabel" class="txt">{{ label }}</span>
  </button>
</template>

<script setup>
import { computed } from 'vue'
import { Moon, Sunny } from '@element-plus/icons-vue'
import { useTheme } from '@/composables/useTheme'

defineProps({
  withLabel: { type: Boolean, default: false }
})

const { theme, toggleTheme } = useTheme()
const isDark = computed(() => theme.value === 'dark')
// 文案表达「点击后会进入的模式」
const label = computed(() => (isDark.value ? '日间模式' : '护眼模式'))
</script>

<style scoped>
.theme-toggle {
  display: inline-flex;
  align-items: center;
  justify-content: center;
  gap: 6px;
  flex-shrink: 0;
  width: 40px;
  height: 40px;
  padding: 0;
  border: 1px solid transparent;
  border-radius: 50%;
  background: transparent;
  color: var(--c-ink-2);
  font-family: inherit;
  font-size: 12.5px;
  font-weight: 600;
  cursor: pointer;
  transition: background 0.18s ease, color 0.18s ease, border-color 0.18s ease;
}
.theme-toggle:hover {
  background: var(--c-fill-1);
  color: var(--c-ink);
}
.theme-toggle .ico {
  font-size: 18px;
  transition: transform 0.35s cubic-bezier(0.2, 0.7, 0.2, 1);
}
.theme-toggle:hover .ico {
  transform: rotate(16deg);
}
/* 带文字的胶囊形态（登录页 / 后台顶栏等） */
.theme-toggle.labeled {
  width: auto;
  height: 36px;
  padding: 0 14px;
  border-radius: var(--radius-pill);
  border-color: var(--c-line-strong);
  background: var(--c-surface);
  color: var(--c-ink);
}
.theme-toggle.labeled .ico {
  font-size: 15px;
}
.theme-toggle.labeled:hover {
  border-color: var(--c-primary);
  background: var(--c-primary-tint);
  color: var(--c-primary);
}
@media (max-width: 640px) {
  .theme-toggle {
    width: 36px;
    height: 36px;
  }
}
</style>
