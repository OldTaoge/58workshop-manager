<template>
  <el-dialog
    :model-value="modelValue"
    :title="title"
    :width="width"
    :fullscreen="mobile"
    top="6vh"
    class="management-dialog"
    destroy-on-close
    :close-on-click-modal="false"
    :close-on-press-escape="!busy"
    :show-close="!busy"
    @update:model-value="close"
  >
    <div ref="contentRef">
      <nav
        v-if="steps.length > 1"
        class="management-steps"
        :aria-label="`${title}步骤`"
      >
        <template v-for="(item, index) in steps" :key="index">
          <span v-if="index" class="management-connector" />
          <button
            type="button"
            :disabled="busy || checking"
            :class="{ active: step === index, complete: step > index }"
            :aria-current="step === index ? 'step' : undefined"
            @click="go(index)"
          >
            <span>{{ index + 1 }}</span>
            <div>
              {{ item.title }}<small>{{ item.description }}</small>
            </div>
          </button>
        </template>
      </nav>
      <el-alert
        v-if="error || localError"
        :title="localError || error"
        type="error"
        :closable="false"
        show-icon
      />
      <div
        v-if="summary && (step > 0 || steps.length < 2)"
        class="management-review"
      >
        <div>
          <small>当前{{ steps.length > 1 ? '填写' : '操作' }}对象</small
          ><strong>{{ summary }}</strong>
          <p v-if="summaryDetail">{{ summaryDetail }}</p>
        </div>
        <el-button
          v-if="step > 0"
          link
          type="primary"
          :disabled="busy"
          @click="go(0)"
          >返回修改</el-button
        >
      </div>
      <div
        v-if="steps[step]?.description || description"
        class="management-intro"
        :class="{ 'management-step-intro': steps.length > 1 }"
      >
        <p>{{ steps[step]?.description || description }}</p>
      </div>
      <div :inert="busy || checking ? '' : undefined">
        <slot :step="step" />
      </div>
    </div>
    <template #footer>
      <div class="management-footer">
        <div class="management-footer-summary" aria-live="polite">
          <strong>{{ summary || title }}</strong
          ><span>{{
            footerHint ||
            summaryDetail ||
            (steps.length > 1
              ? `第 ${step + 1} 步，共 ${steps.length} 步`
              : '填写后保存生效')
          }}</span>
        </div>
        <div class="management-actions">
          <el-button
            :disabled="busy || checking"
            @click="step ? go(step - 1) : close(false)"
            >{{ step ? '上一步' : '取消' }}</el-button
          >
          <el-button
            v-if="step < steps.length - 1"
            type="primary"
            :loading="checking"
            :disabled="busy"
            @click="go(step + 1)"
            >下一步：{{ steps[step + 1].title }}</el-button
          >
          <el-button
            v-else
            type="primary"
            :loading="busy || checking"
            @click="submit"
            >{{ submitLabel }}</el-button
          >
        </div>
      </div>
    </template>
  </el-dialog>
</template>

<script setup>
import { ElAlert, ElButton, ElDialog } from 'element-plus'
import { nextTick, onMounted, onUnmounted, ref, watch } from 'vue'
const props = defineProps({
  modelValue: Boolean,
  title: String,
  description: String,
  steps: { type: Array, default: () => [] },
  summary: String,
  summaryDetail: String,
  footerHint: String,
  width: { type: String, default: '800px' },
  busy: Boolean,
  error: String,
  submitLabel: { type: String, default: '保存' },
  validateStep: Function
})
const emit = defineEmits(['update:modelValue', 'submit'])
const mobile = ref(window.innerWidth < 768)
const step = ref(0)
const checking = ref(false)
const localError = ref('')
const contentRef = ref()
let version = 0
const resize = () => {
  mobile.value = window.innerWidth < 768
}
onMounted(() => window.addEventListener('resize', resize))
onUnmounted(() => {
  ++version
  window.removeEventListener('resize', resize)
})
watch(
  () => props.modelValue,
  (visible) => {
    ++version
    checking.value = false
    if (visible) {
      step.value = 0
      localError.value = ''
    }
  }
)
watch(step, async () => {
  await nextTick()
  contentRef.value?.closest('.el-dialog__body')?.scrollTo({ top: 0 })
})
watch(
  () => props.error,
  async (value) => {
    if (!value) localError.value = ''
    if (value) {
      await nextTick()
      contentRef.value?.closest('.el-dialog__body')?.scrollTo({ top: 0 })
    }
  }
)
const close = (value) => {
  if (!props.busy) emit('update:modelValue', value)
}
const validate = async (index) => {
  const currentVersion = version
  try {
    const result = await props.validateStep?.(index)
    if (currentVersion !== version) return false
    if (result === false || typeof result === 'string') {
      localError.value =
        typeof result === 'string' ? result : '请检查当前步骤的必填信息'
      step.value = index
      await nextTick()
      contentRef.value?.closest('.el-dialog__body')?.scrollTo({ top: 0 })
      return false
    }
    return true
  } catch (error) {
    localError.value = error?.message || '请检查填写的信息'
    return false
  }
}
const go = async (target) => {
  if (props.busy || checking.value || target === step.value) return
  if (target < step.value) {
    step.value = target
    localError.value = ''
    return
  }
  const currentVersion = version
  checking.value = true
  localError.value = ''
  try {
    if (
      (await validate(step.value)) &&
      props.modelValue &&
      currentVersion === version
    )
      step.value = target
  } finally {
    if (currentVersion === version) checking.value = false
  }
}
const submit = async () => {
  if (props.busy || checking.value) return
  const currentVersion = version
  checking.value = true
  localError.value = ''
  try {
    for (let index = 0; index < Math.max(1, props.steps.length); index++) {
      if (
        !(await validate(index)) ||
        currentVersion !== version ||
        !props.modelValue
      )
        return
    }
    emit('submit')
  } finally {
    if (currentVersion === version) checking.value = false
  }
}
</script>

<style>
.el-dialog.management-dialog {
  max-width: calc(100vw - 48px);
  max-height: 88dvh;
  padding: 0;
  border-radius: 14px;
  display: flex;
  flex-direction: column;
  overflow: hidden;
}
.management-dialog .el-dialog__header {
  margin: 0;
  padding: 22px 26px 18px;
  flex-shrink: 0;
}
.management-dialog .el-dialog__title {
  color: #2e394a;
  font-size: 19px;
  font-weight: 600;
}
.management-dialog .el-dialog__headerbtn {
  top: 17px;
  right: 16px;
}
.management-dialog .el-dialog__body {
  flex: 1;
  min-height: 0;
  overflow-y: auto;
  padding: 0 26px 20px;
  overscroll-behavior: contain;
}
.management-dialog .el-dialog__footer {
  position: static;
  flex-shrink: 0;
  border-top: 1px solid #edf0f4;
  padding: 17px 26px;
}
.management-steps {
  display: flex;
  align-items: center;
  gap: 18px;
  padding-bottom: 22px;
  margin-bottom: 22px;
  border-bottom: 1px solid #edf0f4;
}
.management-steps button {
  display: flex;
  align-items: center;
  gap: 10px;
  padding: 0;
  background: none;
  border: 0;
  color: #8992a0;
  cursor: pointer;
  font: inherit;
  text-align: left;
}
.management-steps button > span {
  display: grid;
  place-items: center;
  width: 30px;
  height: 30px;
  flex-shrink: 0;
  background: #eff2f6;
  border-radius: 50%;
  font-weight: 600;
}
.management-steps button > div {
  font-size: 14px;
  font-weight: 600;
}
.management-steps small {
  display: block;
  font-size: 11px;
  font-weight: 400;
  margin-top: 5px;
}
.management-steps .active {
  color: #2463bd;
}
.management-steps .active > span {
  background: #3377d0;
  color: white;
}
.management-steps .complete > span {
  background: #eaf2fd;
  color: #3377d0;
}
.management-connector {
  width: 55px;
  height: 1px;
  background: #e4e9f0;
  flex-shrink: 1;
}
.management-intro {
  margin-bottom: 22px;
}
.management-step-intro {
  display: none;
}
.management-intro h3 {
  margin: 0 0 8px;
  font-size: 15px;
  color: #35445a;
}
.management-intro p,
.management-help {
  color: #7b8797;
  font-size: 12px;
  line-height: 1.7;
  margin: 6px 0;
}
.management-dialog .el-form-item {
  margin-bottom: 21px;
}
.management-dialog .el-select,
.management-dialog .el-date-editor.el-input,
.management-dialog .el-input-number {
  width: 100%;
  min-width: 0;
}
.management-grid {
  display: grid;
  grid-template-columns: repeat(2, minmax(0, 1fr));
  gap: 0 22px;
  min-width: 0;
}
.management-grid > * {
  min-width: 0;
}
.management-wide {
  grid-column: 1 / -1;
}
.management-section-title {
  grid-column: 1 / -1;
  margin: 8px 0 16px;
  padding-top: 17px;
  border-top: 1px solid #edf0f4;
  color: #46566d;
  font-size: 14px;
  font-weight: 600;
}
.management-review {
  display: flex;
  align-items: center;
  justify-content: space-between;
  gap: 16px;
  margin-bottom: 22px;
  padding: 16px 20px;
  border: 1px solid #e0ebfa;
  border-radius: 10px;
  background: #f1f6fd;
}
.management-review small {
  display: block;
  color: #7a90ab;
  font-size: 11px;
  margin-bottom: 7px;
}
.management-review strong {
  display: block;
  color: #294a74;
  font-size: 16px;
  overflow-wrap: anywhere;
}
.management-review p {
  margin: 7px 0 0;
  color: #6e83a0;
  font-size: 12px;
  line-height: 1.6;
  overflow-wrap: anywhere;
}
.management-review > .el-button {
  flex-shrink: 0;
}
.management-footer {
  display: flex;
  align-items: center;
  justify-content: space-between;
  gap: 18px;
  text-align: left;
}
.management-footer-summary {
  display: flex;
  flex-direction: column;
  gap: 5px;
  min-width: 0;
}
.management-footer-summary strong {
  font-size: 13px;
  font-weight: 500;
  color: #445269;
  overflow-wrap: anywhere;
}
.management-footer-summary > span {
  color: #8490a1;
  font-size: 12px;
  overflow-wrap: anywhere;
}
.management-actions {
  display: flex;
  flex-shrink: 0;
  gap: 10px;
}
.management-actions .el-button {
  margin-left: 0;
}
.management-selection-list {
  display: grid;
  gap: 8px;
  max-height: 380px;
  overflow-y: auto;
  padding: 3px;
}
.management-selection-item {
  display: flex;
  align-items: center;
  justify-content: space-between;
  padding: 11px 14px;
  border: 1px solid #e7ebf1;
  border-radius: 7px;
}
.management-selection-item p {
  margin: 3px 0 0;
  color: #8590a1;
  font-size: 12px;
}
@media (max-width: 767px) {
  .management-step-intro {
    display: block;
  }
  .el-dialog.management-dialog.is-fullscreen {
    max-width: 100vw;
    height: 100dvh;
    max-height: 100dvh;
    border-radius: 0;
  }
  .management-dialog .el-dialog__header {
    padding: 20px 18px 18px;
  }
  .management-dialog .el-dialog__body {
    padding: 0 18px 24px;
  }
  .management-dialog .el-dialog__footer {
    padding: 13px 18px max(13px, env(safe-area-inset-bottom));
  }
  .management-steps {
    gap: 10px;
  }
  .management-steps button {
    gap: 7px;
  }
  .management-steps button > span {
    width: 26px;
    height: 26px;
  }
  .management-steps button > div {
    font-size: 13px;
  }
  .management-steps small {
    display: none;
  }
  .management-connector {
    flex: 1;
    min-width: 10px;
    max-width: 40px;
  }
  .management-grid {
    grid-template-columns: minmax(0, 1fr);
  }
  .management-footer {
    align-items: stretch;
    flex-direction: column;
    gap: 12px;
  }
  .management-footer-summary {
    flex-direction: row;
    align-items: center;
    flex-wrap: wrap;
    gap: 5px 12px;
  }
  .management-footer-summary > span {
    font-size: 11px;
  }
  .management-actions .el-button:first-child {
    flex: 1;
  }
  .management-actions .el-button:last-child {
    flex: 2;
  }
  .management-review {
    align-items: flex-start;
    padding: 15px;
  }
  .management-date-picker {
    position: fixed !important;
    inset: 50% auto auto 50% !important;
    transform: translate(-50%, -50%) !important;
    max-width: calc(100vw - 16px);
    max-height: calc(100dvh - 24px);
    overflow-y: auto;
    overflow-x: hidden;
  }
  .management-date-picker .el-date-picker {
    max-width: calc(100vw - 18px);
  }
  .management-date-picker .el-date-picker .el-picker-panel__content {
    width: auto;
  }
  .management-date-picker .el-popper__arrow {
    display: none;
  }
}
</style>
