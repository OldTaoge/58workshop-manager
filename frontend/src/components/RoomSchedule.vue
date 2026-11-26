<template>
  <section class="room-schedule" aria-label="房间时段占用预览">
    <div class="schedule-toolbar">
      <div v-if="showDatePicker" class="schedule-date-navigation" aria-label="切换时段日期">
        <el-button :icon="ArrowLeft" circle aria-label="查看前一天" title="前一天" :disabled="previousDayDisabled" @click="moveDay(-1)" />
        <el-date-picker v-model="day" type="date" format="YYYY-MM-DD" placeholder="选择日期" :clearable="false" :editable="false" :disabled-date="isDateDisabled" popper-class="room-schedule-date-picker" aria-label="查看预约日期" />
        <el-button :icon="ArrowRight" circle aria-label="查看后一天" title="后一天" @click="moveDay(1)" />
        <el-button :disabled="isToday" @click="showToday">今天</el-button>
      </div>
      <strong v-else>{{ dayLabel }}</strong>
      <el-button v-if="!showDatePicker" size="small" :loading="loading" @click="load">刷新时段</el-button>
    </div>
    <div v-if="showDatePicker" class="schedule-day-heading">
      <strong aria-live="polite">{{ dayLabel }}</strong>
      <el-button size="small" :loading="loading" @click="load">刷新时段</el-button>
    </div>
    <div class="schedule-legend"><span><i class="free-dot" />可选</span><span><i class="busy-dot" />已占用</span><span v-if="selectedStart"><i class="selected-dot" />已选开始</span></div>
    <p class="schedule-help">{{ durationMinutes }} 分钟预约 · 点击可选时段设置开始时间</p>
    <el-alert v-if="error" :title="error" type="error" :closable="false" show-icon />
    <div v-else v-loading="loading" class="schedule-slots">
      <el-button v-for="slot in slots" :key="slot.label"
        :disabled="loading || slot.busy || slot.past || slot.tooShort"
        :type="isSelected(slot) ? 'primary' : ''"
        :class="{ 'slot-busy': slot.busy, 'slot-selected': isSelected(slot) }"
        :aria-label="`${slot.label} ${slotState(slot)}`" :aria-pressed="isSelected(slot)"
        @click="select(slot)">
        <span>{{ slot.label }}</span><small>{{ slotState(slot) }}</small>
      </el-button>
    </div>
    <p class="schedule-help schedule-note">快捷选择展示 08:00–22:00；其他时间或跨天时段可在预约表单中填写。待确认的预约也占用时段，提交时再次检查冲突。</p>
  </section>
</template>
<script setup>
import { ElAlert, ElButton, ElDatePicker } from 'element-plus'
import { ArrowLeft, ArrowRight } from '@element-plus/icons-vue'
import { computed, onUnmounted, ref, watch } from 'vue'
import { getRoomOccupancy } from '@/api/rooms'
import { errorText, toApiDate } from '@/utils/ux'
import { buildScheduleSlots } from '@/utils/reservationTime'
const props = defineProps({
  roomId: [Number, String], date: [Date, String, Number],
  showDatePicker: { type: Boolean, default: true },
  disablePastDates: { type: Boolean, default: false },
  selectedStart: [Date, String, Number], durationMinutes: { type: Number, default: 30 }
})
const emit = defineEmits(['select'])
const day = ref(props.date ? new Date(props.date) : new Date())
const records = ref([])
const loading = ref(false)
const error = ref('')
let requestId = 0
const clock = ref(Date.now())
const timer = setInterval(() => { clock.value = Date.now() }, 30000)
const dayKey = value => {
  const date = new Date(value)
  return Number.isFinite(date.getTime()) ? `${date.getFullYear()}-${date.getMonth()}-${date.getDate()}` : ''
}
watch(() => props.date, value => { if (value && dayKey(value) !== dayKey(day.value)) day.value = new Date(value) })
const dayLabel = computed(() => day.value.toLocaleDateString('zh-CN', { month: 'long', day: 'numeric', weekday: 'long' }))
const isToday = computed(() => dayKey(day.value) === dayKey(clock.value))
const isDateDisabled = value => {
  if (!props.disablePastDates) return false
  const today = new Date(clock.value); today.setHours(0, 0, 0, 0)
  return new Date(value) < today
}
const adjacentDay = offset => {
  const next = new Date(day.value); next.setHours(0, 0, 0, 0); next.setDate(next.getDate() + offset)
  return next
}
const previousDayDisabled = computed(() => isDateDisabled(adjacentDay(-1)))
// 浏览日期独立于已选起止时间，只有点击时段才通知预约表单。
const moveDay = offset => { const next = adjacentDay(offset); if (!isDateDisabled(next)) day.value = next }
const showToday = () => { day.value = new Date(clock.value) }
const load = async () => {
  const id = ++requestId
  error.value = ''; records.value = []; loading.value = false
  if (!props.roomId || !day.value) return
  loading.value = true
  const start = new Date(day.value); start.setHours(0, 0, 0, 0)
  const end = new Date(start); end.setDate(end.getDate() + 1)
  try {
    const response = await getRoomOccupancy({ startTime: toApiDate(start), endTime: toApiDate(end) })
    if (id === requestId) records.value = (response.data || []).filter(r => Number(r.roomId) === Number(props.roomId))
  } catch (e) { if (id === requestId) error.value = errorText(e, '时段加载失败，请刷新重试') }
  finally { if (id === requestId) loading.value = false }
}
watch([() => props.roomId, () => dayKey(day.value)], load, { immediate: true })
const slots = computed(() => buildScheduleSlots(day.value, records.value, props.durationMinutes, clock.value))
const isSelected = slot => !!props.selectedStart && slot.start.getTime() === new Date(props.selectedStart).getTime()
const slotState = slot => slot.busy ? '已占用' : slot.past ? '已过时' : isSelected(slot) ? '已选开始' : slot.tooShort ? '时长不足' : '可选'
const select = slot => { if (!loading.value && !error.value && !slot.busy && !slot.past && !slot.tooShort) emit('select', { startTime: slot.start, endTime: slot.end }) }
onUnmounted(() => { ++requestId; clearInterval(timer) })
defineExpose({ refresh: load })
</script>
<style scoped>
.schedule-toolbar, .schedule-day-heading { display: flex; align-items: center; justify-content: space-between; gap: 12px; }
.schedule-date-navigation { display: flex; align-items: center; gap: 6px; width: 100%; min-width: 0; }
.schedule-date-navigation .el-date-editor { flex: 1; min-width: 0; width: 0; }
.schedule-date-navigation .el-button { flex-shrink: 0; margin: 0; }
.schedule-date-navigation .el-button:last-child { padding-inline: 10px; }
.schedule-day-heading { margin-top: 12px; }
.schedule-toolbar strong, .schedule-day-heading strong { font-size: 13px; color: #303133; }
.schedule-legend { display: flex; flex-wrap: wrap; gap: 16px; margin-top: 16px; font-size: 12px; color: #606266; }
.schedule-legend span { display: inline-flex; align-items: center; gap: 5px; }
.schedule-legend i { width: 8px; height: 8px; border-radius: 2px; background: #fff; border: 1px solid #bcc9dc; }
.schedule-legend .busy-dot { background: #dce1e8; border-color: #dce1e8; }
.schedule-legend .selected-dot { background: var(--el-color-primary); border-color: var(--el-color-primary); }
.schedule-help { color: #737d8c; font-size: 12px; line-height: 1.7; margin: 10px 0; }
.schedule-slots { display: grid; grid-template-columns: repeat(4, minmax(0, 1fr)); gap: 7px; }
.schedule-slots .el-button { display: flex; flex-direction: column; gap: 4px; margin: 0; height: 40px; padding: 5px 2px; border-radius: 6px; }
.schedule-slots .el-button :deep(> span) { display: flex; flex-direction: column; gap: 4px; }
.schedule-slots small { font-size: 10px; font-weight: normal; }
.schedule-slots .is-disabled { background: #f5f6f8; border-color: #e9ecf1; color: #8a929f; }
.schedule-slots .slot-busy { background: #e6e9ef; border-color: #e0e4eb; color: #687282; }
.schedule-slots .slot-selected { box-shadow: 0 0 0 2px var(--el-color-primary-light-8); }
.schedule-note { margin-bottom: 0; }
@media (max-width: 767px) { .schedule-slots .el-button { height: 46px; } }
@media (max-width: 359px) {
  .schedule-slots { grid-template-columns: repeat(3, minmax(0, 1fr)); }
  .schedule-date-navigation { gap: 4px; }
  .schedule-date-navigation .el-button:last-child { padding-inline: 6px; }
}
</style>
<style>
@media (max-width: 767px) {
  .room-schedule-date-picker { max-width: calc(100vw - 16px); }
  .room-schedule-date-picker .el-date-picker { max-width: calc(100vw - 18px); }
  .room-schedule-date-picker .el-picker-panel__content { width: auto; }
}
</style>
