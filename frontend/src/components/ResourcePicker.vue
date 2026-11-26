<template>
  <div class="resource-picker">
    <div class="toolbar">
      <el-input
        v-model="keyword"
        placeholder="搜索名称或编号"
        clearable
        aria-label="搜索可选对象"
      /><el-checkbox v-model="onlySelected">只看已选</el-checkbox
      ><el-button @click="emit('update:modelValue', [])">清空选择</el-button>
    </div>
    <p class="help-text" aria-live="polite">
      已选 {{ modelValue.length }} 项 · 本次增加 {{ added }} 项，移除
      {{ removed }} 项。点击保存后生效。
    </p>
    <el-checkbox-group
      :model-value="modelValue"
      @update:model-value="(value) => emit('update:modelValue', value)"
    >
      <div class="picker-options">
        <el-checkbox
          v-for="option in visibleOptions"
          :key="option.id"
          :label="option.id"
          :disabled="option.disabled"
          >{{ option.label }}</el-checkbox
        >
      </div>
    </el-checkbox-group>
    <el-empty
      v-if="!visibleOptions.length"
      description="没有符合条件的对象"
      :image-size="60"
    />
  </div>
</template>
<script setup>
import {
  ElButton,
  ElCheckbox,
  ElCheckboxGroup,
  ElEmpty,
  ElInput
} from 'element-plus'
import { computed, ref } from 'vue'
const props = defineProps({
  modelValue: { type: Array, default: () => [] },
  options: { type: Array, default: () => [] },
  originalIds: { type: Array, default: undefined }
})
const emit = defineEmits(['update:modelValue'])
const original = [...(props.originalIds || props.modelValue)]
const keyword = ref('')
const onlySelected = ref(false)
const visibleOptions = computed(() =>
  props.options.filter(
    (option) =>
      option.label.toLowerCase().includes(keyword.value.trim().toLowerCase()) &&
      (!onlySelected.value || props.modelValue.includes(option.id))
  )
)
const added = computed(
  () => props.modelValue.filter((id) => !original.includes(id)).length
)
const removed = computed(
  () => original.filter((id) => !props.modelValue.includes(id)).length
)
</script>
<style scoped>
.picker-options {
  display: grid;
  grid-template-columns: repeat(auto-fit, minmax(230px, 1fr));
  max-height: 380px;
  overflow-y: auto;
  gap: 8px;
}
.picker-options .el-checkbox {
  margin: 0;
  height: auto;
  min-height: 36px;
  white-space: normal;
}
:deep(.el-checkbox__label) {
  white-space: normal;
  line-height: 1.5;
}
</style>
