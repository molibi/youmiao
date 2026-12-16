<template>
  <div class="stepper">
    <button type="button" class="step-btn" :disabled="modelValue <= min" aria-label="减少数量" @click="change(-1)">
      <el-icon><Minus /></el-icon>
    </button>
    <span class="num">{{ modelValue }}</span>
    <button type="button" class="step-btn" :disabled="modelValue >= max" aria-label="增加数量" @click="change(1)">
      <el-icon><Plus /></el-icon>
    </button>
  </div>
</template>

<script setup>
const props = defineProps({
  modelValue: { type: Number, default: 1 },
  min: { type: Number, default: 1 },
  max: { type: Number, default: 99 }
})
const emit = defineEmits(['update:modelValue', 'change'])

function change(delta) {
  const next = props.modelValue + delta
  if (next < props.min || next > props.max) return
  emit('update:modelValue', next)
  emit('change', next)
}
</script>

<style scoped>
.stepper {
  display: inline-flex;
  align-items: center;
  height: 34px;
  border-radius: var(--radius-sm);
  border: 1px solid var(--c-line-strong);
  background: var(--c-surface);
}
.step-btn {
  width: 32px;
  height: 32px;
  border: none;
  background: transparent;
  color: var(--c-ink-2);
  display: grid;
  place-items: center;
  cursor: pointer;
  transition: background 0.16s ease, color 0.16s ease;
}
.step-btn:hover:not(:disabled) {
  background: var(--c-bg-soft);
  color: var(--c-ink);
}
.step-btn:disabled {
  opacity: 0.3;
  cursor: not-allowed;
}
.num {
  min-width: 34px;
  text-align: center;
  font-size: 13.5px;
  font-weight: 700;
  font-variant-numeric: tabular-nums;
  user-select: none;
  border-left: 1px solid var(--c-line);
  border-right: 1px solid var(--c-line);
  line-height: 32px;
}
</style>
