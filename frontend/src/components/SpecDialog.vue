<template>
  <el-dialog :model-value="modelValue" width="520px" title="选择规格" align-center @update:model-value="$emit('update:modelValue', $event)">
    <div v-if="product" class="spec-dialog">
      <div class="head">
        <img :src="product.image" :alt="product.name" class="cover" />
        <div class="head-info">
          <h4>{{ product.name }}</h4>
          <p>{{ product.description }}</p>
          <div class="price"><small>¥</small><strong>{{ yuan(product.price) }}</strong></div>
        </div>
      </div>

      <div v-for="group in groups" :key="group.name" class="group">
        <div class="group-name">{{ group.name }}</div>
        <div class="options">
          <button
            v-for="opt in group.options"
            :key="opt"
            type="button"
            class="opt"
            :class="{ active: selected[group.name] === opt }"
            @click="selected[group.name] = opt"
          >
            {{ opt }}
          </button>
        </div>
      </div>

      <div class="qty-row">
        <span class="group-name">数量</span>
        <QuantityStepper v-model="qty" :max="20" />
      </div>
    </div>

    <template #footer>
      <div class="dialog-foot">
        <div class="sum">合计 <strong>¥{{ yuan(total) }}</strong></div>
        <div class="btns">
          <button class="btn btn-ghost btn-sm" type="button" @click="$emit('update:modelValue', false)">取消</button>
          <button class="btn btn-primary btn-sm" type="button" :disabled="adding" @click="confirmAdd">
            {{ adding ? '加入中…' : '加入购物车' }}
          </button>
        </div>
      </div>
    </template>
  </el-dialog>
</template>

<script setup>
import { computed, reactive, ref, watch } from 'vue'
import { ElMessage } from 'element-plus'
import QuantityStepper from './QuantityStepper.vue'
import { parseFlavorGroups, yuan } from '@/utils/format'
import { useCartStore } from '@/stores/cart'

const props = defineProps({
  modelValue: { type: Boolean, default: false },
  product: { type: Object, default: null }
})
const emit = defineEmits(['update:modelValue', 'added'])

const cartStore = useCartStore()
const selected = reactive({})
const qty = ref(1)
const adding = ref(false)

const groups = computed(() => parseFlavorGroups(props.product?.flavors))
const total = computed(() => Number(props.product?.price || 0) * qty.value)

watch(
  () => [props.modelValue, props.product],
  ([visible, product]) => {
    if (visible && product) {
      qty.value = 1
      groups.value.forEach((g) => {
        selected[g.name] = g.options[0]
      })
    }
  },
  { immediate: true }
)

async function confirmAdd() {
  if (!props.product) return
  adding.value = true
  try {
    const flavorValues = groups.value.map((g) => selected[g.name]).filter(Boolean)
    const payload = {
      dishId: props.product.id,
      ...(flavorValues.length ? { dishFlavor: flavorValues.join(' / ') } : {})
    }
    await cartStore.add(payload, qty.value)
    ElMessage.success(`已将 ${props.product.name} ×${qty.value} 加入购物车`)
    emit('added', props.product)
    emit('update:modelValue', false)
  } finally {
    adding.value = false
  }
}
</script>

<style scoped>
.spec-dialog {
  display: flex;
  flex-direction: column;
  gap: 20px;
}
.head {
  display: flex;
  gap: 16px;
  align-items: center;
  padding-bottom: 18px;
  border-bottom: 1px solid var(--c-line);
}
.cover {
  width: 84px;
  height: 84px;
  border-radius: var(--radius);
  object-fit: cover;
  flex-shrink: 0;
}
.head-info h4 {
  font-size: 16px;
  font-weight: 800;
  margin-bottom: 4px;
}
.head-info p {
  font-size: 12.5px;
  color: var(--c-muted);
  display: -webkit-box;
  -webkit-line-clamp: 2;
  -webkit-box-orient: vertical;
  overflow: hidden;
  margin-bottom: 6px;
}
.head-info .price strong {
  font-size: 20px;
  font-weight: 800;
  color: var(--c-ink);
  font-variant-numeric: tabular-nums;
}
.head-info .price small {
  color: var(--c-primary);
  font-weight: 700;
}
.group-name {
  font-size: 13px;
  font-weight: 700;
  color: var(--c-ink-2);
  margin-bottom: 10px;
}
.options {
  display: flex;
  flex-wrap: wrap;
  gap: 8px;
}
.opt {
  height: 36px;
  padding: 0 14px;
  border-radius: var(--radius-sm);
  border: 1px solid var(--c-line-strong);
  background: var(--c-surface);
  color: var(--c-ink-2);
  font-size: 13px;
  font-weight: 600;
  cursor: pointer;
  transition: border-color 0.16s ease, color 0.16s ease, background 0.16s ease;
}
.opt:hover {
  border-color: var(--c-ink);
  color: var(--c-ink);
}
.opt.active {
  border-color: var(--c-ink);
  background: var(--c-primary);
  color: var(--c-on-primary);
}
.qty-row {
  display: flex;
  align-items: center;
  justify-content: space-between;
}
.qty-row .group-name {
  margin-bottom: 0;
}
.dialog-foot {
  display: flex;
  align-items: center;
  justify-content: space-between;
  gap: 12px;
  width: 100%;
}
.sum {
  font-size: 13px;
  color: var(--c-muted);
}
.sum strong {
  font-size: 20px;
  font-weight: 800;
  color: var(--c-ink);
  margin-left: 4px;
  font-variant-numeric: tabular-nums;
}
.btns {
  display: flex;
  gap: 10px;
}
</style>
