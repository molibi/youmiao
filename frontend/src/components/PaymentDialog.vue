<template>
  <el-dialog
    :model-value="modelValue"
    width="460px"
    align-center
    :show-close="!paying"
    :close-on-click-modal="!paying"
    @update:model-value="$emit('update:modelValue', $event)"
  >
    <template #header>
      <div class="pay-head">
        <span class="pay-title">确认支付</span>
        <span class="pay-sub">演示环境为模拟支付，不会产生真实扣款</span>
      </div>
    </template>

    <div class="pay-body">
      <div class="amount-box">
        <span class="label">应付金额</span>
        <div class="amount"><small>¥</small>{{ money(amount) }}</div>
        <span class="order-no">订单号 {{ orderNumber }}</span>
      </div>

      <div class="methods">
        <button type="button" class="method" :class="{ active: method === 1 }" @click="method = 1">
          <span class="method-info">
            <strong>微信支付</strong>
            <small>推荐</small>
          </span>
          <span class="radio" :class="{ on: method === 1 }"></span>
        </button>
        <button type="button" class="method" :class="{ active: method === 2 }" @click="method = 2">
          <span class="method-info">
            <strong>支付宝</strong>
            <small>花呗 / 余额宝可用</small>
          </span>
          <span class="radio" :class="{ on: method === 2 }"></span>
        </button>
      </div>
    </div>

    <template #footer>
      <div class="pay-foot">
        <button type="button" class="btn btn-ghost btn-sm" :disabled="paying" @click="$emit('cancel')">稍后支付</button>
        <button type="button" class="btn btn-primary btn-sm" :disabled="paying" @click="$emit('confirm', method)">
          {{ paying ? '支付确认中…' : `确认支付 ¥${money(amount)}` }}
        </button>
      </div>
    </template>
  </el-dialog>
</template>

<script setup>
import { ref } from 'vue'
import { money } from '@/utils/format'

defineProps({
  modelValue: { type: Boolean, default: false },
  orderNumber: { type: String, default: '' },
  amount: { type: [Number, String], default: 0 },
  paying: { type: Boolean, default: false }
})
defineEmits(['update:modelValue', 'confirm', 'cancel'])

const method = ref(1)
</script>

<style scoped>
.pay-head {
  display: flex;
  flex-direction: column;
  gap: 3px;
}
.pay-title {
  font-size: 17px;
  font-weight: 800;
  color: var(--c-ink);
}
.pay-sub {
  font-size: 12px;
  color: var(--c-muted);
  font-weight: 400;
}
.pay-body {
  display: flex;
  flex-direction: column;
  gap: 18px;
}
.amount-box {
  display: flex;
  flex-direction: column;
  align-items: flex-start;
  gap: 2px;
  padding-bottom: 18px;
  border-bottom: 1px solid var(--c-line);
}
.amount-box .label {
  font-size: 12px;
  color: var(--c-muted);
  font-weight: 600;
}
.amount-box .amount {
  font-size: 34px;
  font-weight: 800;
  color: var(--c-ink);
  letter-spacing: -0.02em;
  line-height: 1.25;
  font-variant-numeric: tabular-nums;
}
.amount-box .amount small {
  font-size: 17px;
  margin-right: 3px;
  font-weight: 700;
  color: var(--c-primary);
}
.amount-box .order-no {
  font-size: 12px;
  color: var(--c-faint);
  font-variant-numeric: tabular-nums;
}
.methods {
  display: flex;
  flex-direction: column;
  gap: 8px;
}
.method {
  display: flex;
  align-items: center;
  gap: 12px;
  width: 100%;
  padding: 12px 14px;
  border-radius: var(--radius);
  border: 1px solid var(--c-line);
  background: var(--c-surface);
  cursor: pointer;
  text-align: left;
  transition: border-color 0.16s ease, background 0.16s ease;
}
.method:hover {
  border-color: var(--c-line-strong);
}
.method.active {
  border-color: var(--c-ink);
  background: var(--c-surface-2);
}
.method-info {
  display: flex;
  flex-direction: column;
  gap: 1px;
  flex: 1;
}
.method-info strong {
  font-size: 14px;
  font-weight: 700;
  color: var(--c-ink);
}
.method-info small {
  font-size: 12px;
  color: var(--c-muted);
}
.radio {
  width: 16px;
  height: 16px;
  border-radius: 50%;
  border: 1.5px solid var(--c-line-strong);
  position: relative;
  flex-shrink: 0;
}
.radio.on {
  border-color: var(--c-ink);
}
.radio.on::after {
  content: '';
  position: absolute;
  inset: 3px;
  border-radius: 50%;
  background: var(--c-primary);
}
.pay-foot {
  display: flex;
  justify-content: flex-end;
  gap: 10px;
  width: 100%;
}
</style>
