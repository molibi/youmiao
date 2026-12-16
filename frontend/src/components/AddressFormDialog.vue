<template>
  <el-dialog
    :model-value="modelValue"
    :title="isEdit ? '编辑收货地址' : '新增收货地址'"
    width="560px"
    align-center
    @update:model-value="$emit('update:modelValue', $event)"
  >
    <el-form ref="formRef" :model="form" :rules="rules" label-position="top" class="addr-form">
      <div class="row-2">
        <el-form-item label="收货人 / 联系人" prop="consignee">
          <el-input v-model="form.consignee" placeholder="请输入姓名" maxlength="20" />
        </el-form-item>
        <el-form-item label="手机号" prop="phone">
          <el-input v-model="form.phone" placeholder="11 位手机号" maxlength="11" />
        </el-form-item>
      </div>

      <div class="row-2">
        <el-form-item label="称呼">
          <el-radio-group v-model="form.sex">
            <el-radio-button value="0">女士</el-radio-button>
            <el-radio-button value="1">先生</el-radio-button>
          </el-radio-group>
        </el-form-item>
        <el-form-item label="地址标签">
          <el-select v-model="form.label" placeholder="选择标签" style="width: 100%">
            <el-option label="家" value="家" />
            <el-option label="公司" value="公司" />
            <el-option label="学校" value="学校" />
            <el-option label="其他" value="其他" />
          </el-select>
        </el-form-item>
      </div>

      <div class="row-3">
        <el-form-item label="省" prop="provinceName">
          <el-input v-model="form.provinceName" placeholder="广东省" />
        </el-form-item>
        <el-form-item label="市" prop="cityName">
          <el-input v-model="form.cityName" placeholder="广州市" />
        </el-form-item>
        <el-form-item label="区" prop="districtName">
          <el-input v-model="form.districtName" placeholder="天河区" />
        </el-form-item>
      </div>

      <el-form-item label="详细地址" prop="detail">
        <el-input
          v-model="form.detail"
          type="textarea"
          :rows="2"
          maxlength="120"
          show-word-limit
          placeholder="街道、门牌号、小区、楼栋、单元室等"
        />
      </el-form-item>

      <el-form-item label="设为默认地址">
        <el-switch v-model="form.isDefault" :active-value="1" :inactive-value="0" />
        <span class="hint">下单时会优先选择默认地址</span>
      </el-form-item>
    </el-form>

    <template #footer>
      <div class="foot">
        <button type="button" class="btn btn-ghost btn-sm" @click="$emit('update:modelValue', false)">取消</button>
        <button type="button" class="btn btn-primary btn-sm" :disabled="saving" @click="submit">
          {{ saving ? '保存中…' : '保存地址' }}
        </button>
      </div>
    </template>
  </el-dialog>
</template>

<script setup>
import { computed, reactive, ref, watch } from 'vue'
import { ElMessage } from 'element-plus'
import { addAddress, updateAddress } from '@/api/user'

const props = defineProps({
  modelValue: { type: Boolean, default: false },
  address: { type: Object, default: null }
})
const emit = defineEmits(['update:modelValue', 'saved'])

const formRef = ref(null)
const saving = ref(false)

const emptyForm = () => ({
  id: null,
  consignee: '',
  phone: '',
  sex: '0',
  provinceName: '广东省',
  cityName: '广州市',
  districtName: '天河区',
  detail: '',
  label: '家',
  isDefault: 0
})

const form = reactive(emptyForm())
const isEdit = computed(() => !!form.id)

const rules = {
  consignee: [{ required: true, message: '请填写收货人', trigger: 'blur' }],
  phone: [
    { required: true, message: '请填写手机号', trigger: 'blur' },
    { pattern: /^1\d{10}$/, message: '手机号格式不正确', trigger: 'blur' }
  ],
  provinceName: [{ required: true, message: '请填写省份', trigger: 'blur' }],
  cityName: [{ required: true, message: '请填写城市', trigger: 'blur' }],
  districtName: [{ required: true, message: '请填写区县', trigger: 'blur' }],
  detail: [{ required: true, message: '请填写详细地址', trigger: 'blur' }]
}

watch(
  () => [props.modelValue, props.address],
  ([visible, address]) => {
    if (!visible) return
    Object.assign(form, emptyForm(), address ? { ...address } : {})
    if (address?.id) form.id = address.id
    formRef.value?.clearValidate?.()
  },
  { immediate: true, deep: true }
)

async function submit() {
  if (!formRef.value) return
  try {
    await formRef.value.validate()
  } catch (e) {
    return
  }
  saving.value = true
  try {
    const payload = { ...form }
    if (payload.id) {
      await updateAddress(payload)
      ElMessage.success('地址已更新')
    } else {
      delete payload.id
      await addAddress(payload)
      ElMessage.success('地址已添加')
    }
    emit('saved')
    emit('update:modelValue', false)
  } finally {
    saving.value = false
  }
}
</script>

<style scoped>
.addr-form {
  display: flex;
  flex-direction: column;
  gap: 2px;
}
.row-2 {
  display: grid;
  grid-template-columns: 1fr 1fr;
  gap: 14px;
}
.row-3 {
  display: grid;
  grid-template-columns: repeat(3, 1fr);
  gap: 12px;
}
.hint {
  margin-left: 10px;
  font-size: 12px;
  color: var(--c-muted);
}
.foot {
  display: flex;
  justify-content: flex-end;
  gap: 10px;
}
:deep(.el-form-item__label) {
  font-weight: 700;
  color: var(--c-ink-2);
  font-size: 13px;
  margin-bottom: 4px !important;
}
</style>
