<template>
  <div class="room-reservation">
    <el-card>
      <template #header>
        <div style="display: flex; justify-content: space-between; align-items: center; flex-wrap: wrap; gap: 10px;">
          <span style="font-weight: bold">{{ isSystemAdmin ? '房间预约管理' : isReservationManager ? '预约管理' : '我的预约' }}</span>
          <div>
            <el-button type="primary" @click="showAddReservationDialog">
              <el-icon><Plus /></el-icon>
              <span>{{ isReservationUser ? '申报预约' : '新建预约' }}</span>
            </el-button>
          </div>
        </div>
      </template>

      <div class="toolbar">
        <el-select v-model="filters.status" aria-label="预约状态">
          <el-option label="当前预约" value="active" /><el-option label="待确认" value="PENDING" />
          <el-option label="待开始" value="CONFIRMED" /><el-option label="使用中" value="IN_USE" />
          <el-option label="历史预约" value="history" /><el-option label="已驳回/过期" value="closed" /><el-option label="全部预约" value="all" />
        </el-select>
        <el-input v-model="filters.keyword" placeholder="搜索房间、预约人或用途" clearable aria-label="搜索预约" />
        <el-date-picker v-model="filters.from" type="date" value-format="YYYY-MM-DD" placeholder="开始日期" aria-label="筛选开始日期" />
        <el-date-picker v-model="filters.to" type="date" value-format="YYYY-MM-DD" placeholder="结束日期" aria-label="筛选结束日期" />
        <el-button @click="resetFilters">清空筛选</el-button>
        <el-button :loading="listLoading" @click="loadReservations">刷新</el-button>
        <span class="help-text">共 {{ listLoading || listError || filterError ? '—' : filteredReservations.length }} 条</span>
      </div>
      <el-alert v-if="listError" :title="listError" type="error" :closable="false" show-icon />
      <el-alert v-if="filterError" :title="filterError" type="warning" :closable="false" show-icon />
      <div v-if="!listError && !filterError" class="task-cards mobile-list" v-loading="listLoading">
        <article v-for="row in pagedReservations" :key="row.id" class="task-card">
          <h3>{{ row.room?.roomName }} <el-tag :type="getStatusType(row)">{{ getStatusText(row) }}</el-tag></h3>
          <p>{{ formatDateTime(row.startTime) }} 至 {{ formatDateTime(row.endTime) }}</p>
          <p>主预约人：{{ row.user?.fullName || '—' }}<span v-if="row.coReservers?.length"> · 同行 {{ row.coReservers.length }} 人</span><span v-if="isReservationUser"> · {{ row.user?.id === currentUser?.id ? '本人发起' : '本人共同预约' }}</span></p>
          <div class="card-actions">
            <el-button @click="selectedReservation = row">详情</el-button>
            <el-button v-if="!isReservationUser && row.status === 'PENDING'" type="primary" :loading="busyIds.includes(row.id)" @click="handleConfirm(row)">确认预约</el-button>
            <el-button v-if="!isReservationUser && row.status === 'PENDING'" type="danger" plain :loading="busyIds.includes(row.id)" @click="handleReject(row)">驳回</el-button>
            <el-button v-if="canCancelReservation(row)" type="warning" :disabled="busyIds.includes(row.id)" @click="handleCancel(row)">取消预约</el-button>
            <el-button v-if="isCoReserver(row)" type="warning" plain :disabled="busyIds.includes(row.id)" @click="handleLeave(row)">退出共同预约</el-button>
          </div>
        </article>
        <el-empty v-if="!listLoading && !pagedReservations.length" description="没有符合条件的预约，可清空筛选或申报预约" />
      </div>
      <el-table v-if="!listError && !filterError" class="desktop-list" :data="pagedReservations" v-loading="listLoading" border stripe style="width: 100%" empty-text="没有符合条件的预约，可清空筛选或申报预约">
<!--        <el-table-column prop="id" label="ID" width="60" />-->
        <el-table-column prop="room.roomName" label="房间名称" min-width="140" />
        <el-table-column label="预约人" width="100">
          <template #default="{ row }">
            {{ row.user?.fullName || '-' }}
          </template>
        </el-table-column>
        <el-table-column label="我的角色" v-if="isReservationUser" width="100">
          <template #default="{ row }">
            <el-tag v-if="row.user?.id === currentUser?.id" type="success" size="small">
              主预约人
            </el-tag>
            <el-tag v-else type="info" size="small">
              共同预约人
            </el-tag>
          </template>
        </el-table-column>
        <el-table-column label="共同预约人" min-width="180">
          <template #default="{ row }">
            <template v-if="row.coReservers && row.coReservers.length > 0">
              <el-tag
                v-for="coReserver in row.coReservers"
                :key="coReserver.id"
                size="small"
                style="margin-right: 4px; margin-bottom: 4px"
              >
                {{ coReserver.fullName || coReserver.username }}
              </el-tag>
            </template>
            <span v-else>-</span>
          </template>
        </el-table-column>
        <el-table-column label="联系方式" width="120" v-if="!isReservationUser">
          <template #default="{ row }">
            {{ row.user?.phone || '-' }}
          </template>
        </el-table-column>
        <el-table-column label="部门" v-if="!isReservationUser" min-width="160">
          <template #default="{ row }">
            <template v-if="row.user?.departments && Array.isArray(row.user.departments) && row.user.departments.length > 0">
              <el-tag
                v-for="dept in row.user.departments"
                :key="dept.id || dept"
                size="small"
                style="margin-right: 4px; margin-bottom: 4px"
              >
                {{ typeof dept === 'object' ? dept.deptName : dept }}
              </el-tag>
            </template>
            <template v-else-if="row.user?.department">
              <el-tag size="small">{{ typeof row.user.department === 'object' ? row.user.department.deptName : row.user.department }}</el-tag>
            </template>
            <span v-else>-</span>
          </template>
        </el-table-column>
        <el-table-column prop="startTime" label="开始时间" width="160">
          <template #default="{ row }">
            {{ formatDateTime(row.startTime) }}
          </template>
        </el-table-column>
        <el-table-column prop="endTime" label="结束时间" width="160">
          <template #default="{ row }">
            {{ formatDateTime(row.endTime) }}
          </template>
        </el-table-column>
        <el-table-column prop="purpose" label="用途" min-width="120" />
        <el-table-column prop="status" label="状态" width="100">
          <template #default="{ row }">
            <el-tag :type="getStatusType(row)">
              {{ getStatusText(row) }}
            </el-tag>
          </template>
        </el-table-column>
        <el-table-column label="操作" :width="isReservationUser ? '150' : '260'" fixed="right">
          <template #default="{ row }">
            <!-- 系统管理员和预约设备管理员：可以审批和删除所有预约 -->
            <template v-if="isSystemAdmin || isReservationManager">
              <el-button size="small" :loading="busyIds.includes(row.id)" @click="handleConfirm(row)" v-if="row.status === 'PENDING'">
                确认
              </el-button>
              <el-button size="small" type="danger" plain :loading="busyIds.includes(row.id)" @click="handleReject(row)" v-if="row.status === 'PENDING'">驳回</el-button>
              <el-button size="small" type="warning" :disabled="busyIds.includes(row.id)" @click="handleCancel(row)" v-if="canCancelReservation(row)">
                取消
              </el-button>
              <el-button size="small" type="warning" plain :disabled="busyIds.includes(row.id)" @click="handleLeave(row)" v-if="isCoReserver(row)">退出共同预约</el-button>
              <el-button size="small" type="danger" @click="handleDelete(row)">
                删除
              </el-button>
            </template>
            <!-- 预约使用用户：只能取消和查看自己的预约 -->
            <template v-else-if="isReservationUser && isMyReservation(row)">
              <el-button size="small" type="warning" :disabled="busyIds.includes(row.id)" @click="handleCancel(row)" v-if="canCancelReservation(row)">
                取消
              </el-button>
            </template>
            <el-button size="small" link type="primary" @click="selectedReservation = row">详情</el-button>
          </template>
        </el-table-column>
      </el-table>
      <div v-if="!listError && !filterError" class="pagination-row"><el-pagination v-model:current-page="filters.page" :page-size="20" :total="filteredReservations.length" layout="total, prev, pager, next" /></div>
    </el-card>

    <!-- 创建流程：先确定空间和时间，再填写预约信息 -->
    <el-dialog
      v-model="reservationDialogVisible"
      :title="isReservationUser ? '申报房间预约' : '新建房间预约'"
      :width="isMobile ? '100%' : '940px'" :fullscreen="isMobile"
      top="6vh" class="reservation-create-dialog" destroy-on-close
      :close-on-click-modal="false" :close-on-press-escape="!submitting" :show-close="!submitting"
      @closed="resetSearch"
    >
      <nav class="reservation-steps" aria-label="创建预约步骤">
        <button type="button" :class="{ active: creationStep === 0, complete: creationStep === 1 }" :aria-current="creationStep === 0 ? 'step' : undefined" :disabled="submitting" @click="creationStep = 0"><span>1</span><div>房间与时间<small>选择空间和使用时段</small></div></button>
        <span class="step-connector" />
        <button type="button" :class="{ active: creationStep === 1 }" :aria-current="creationStep === 1 ? 'step' : undefined" :disabled="submitting" @click="goToDetails"><span>2</span><div>预约信息<small>填写参与人和用途</small></div></button>
      </nav>
      <el-alert v-if="formError" :title="formError" type="error" :closable="false" show-icon />
      <el-form ref="reservationFormRef" :rules="reservationRules" :model="reservationForm" label-position="top" class="reservation-create-form" @submit.prevent>
        <div v-show="creationStep === 0" class="reservation-time-step">
          <section class="reservation-fields" aria-label="选择房间与时间">
            <h3>这次准备在哪里使用？</h3>
            <el-form-item label="预约房间" prop="room">
              <el-select v-model="reservationForm.room" placeholder="搜索房间名称或房间号" filterable value-key="id" style="width: 100%" no-data-text="暂无可预约房间">
                <el-option v-for="room in availableRooms" :key="room.id" :label="`${room.roomName} (${room.roomNumber})`" :value="room" />
              </el-select>
            </el-form-item>
            <p v-if="reservationForm.room" class="room-context">{{ reservationForm.room.location || '位置未填写' }}<span>可容纳 {{ reservationForm.room.capacity ?? '—' }} 人</span></p>
            <h3 class="time-heading">安排使用时间</h3>
            <p class="field-hint">{{ isMobile ? '填写起止时间，也可展开可选时段，切换日期后快速选择。' : '填写起止时间，或在旁边切换日期、选择可用时段。' }}</p>
            <el-form-item label="开始时间" prop="startTime">
              <el-date-picker v-model="reservationForm.startTime" type="datetime" format="YYYY-MM-DD HH:mm" placeholder="选择日期和开始时间" popper-class="reservation-time-picker" :disabled-date="disablePastDates" style="width: 100%" @change="handleStartChange" />
            </el-form-item>
            <div class="duration-field"><span>快捷时长</span><div><el-button v-for="minutes in [30, 60, 120]" :key="minutes" :type="(selectedDuration || preferredDuration) === minutes ? 'primary' : ''" :plain="(selectedDuration || preferredDuration) !== minutes" :aria-pressed="(selectedDuration || preferredDuration) === minutes" @click="setDuration(minutes)">{{ minutes === 30 ? '30 分钟' : `${minutes / 60} 小时` }}</el-button></div></div>
            <el-form-item label="结束时间" prop="endTime">
              <el-date-picker v-model="reservationForm.endTime" type="datetime" format="YYYY-MM-DD HH:mm" placeholder="选择结束日期和时间" popper-class="reservation-time-picker" :disabled-date="disablePastDates" style="width: 100%" @change="handleEndChange" />
            </el-form-item>
            <p v-if="durationLabel" class="duration-total">本次使用 <strong>{{ durationLabel }}</strong><span v-if="isOvernight"> · 跨天预约</span></p>
            <el-button v-if="isMobile && reservationForm.room" class="mobile-schedule-toggle" :aria-expanded="mobileScheduleOpen" aria-controls="creation-schedule" @click="mobileScheduleOpen = !mobileScheduleOpen">{{ mobileScheduleOpen ? '收起可选时段' : '查看可选时段 / 切换日期' }}</el-button>
          </section>
          <aside v-show="!isMobile || mobileScheduleOpen" id="creation-schedule" class="reservation-schedule-panel" aria-label="可选时段">
            <div class="schedule-panel-heading"><h3>房间时段</h3><span>可切换日期查看</span></div>
            <RoomSchedule v-if="reservationForm.room" :room-id="reservationForm.room.id" :date="reservationForm.startTime" disable-past-dates :selected-start="reservationForm.startTime" :duration-minutes="selectedDuration || preferredDuration" @select="applySlot" />
            <div v-else class="schedule-placeholder"><el-icon><Calendar /></el-icon><strong>先选择一个房间</strong><p>这里可按日期查看房间占用情况<br>选择可用时段即可预填时间</p></div>
          </aside>
        </div>
        <section v-show="creationStep === 1" class="reservation-details-step" aria-label="填写预约信息">
          <div class="booking-review"><div><span class="review-eyebrow">本次预约</span><h3>{{ reservationForm.room?.roomName }}</h3><p>{{ bookingTimeLabel }}</p><span class="review-duration">{{ durationLabel }}</span></div><el-button link type="primary" @click="creationStep = 0">修改房间 / 时间</el-button></div>
          <div class="reservation-details-fields">
            <el-form-item v-if="canSelectUser" label="主预约人" prop="user">
              <el-select v-model="reservationForm.user" placeholder="搜索并选择主预约人" filterable value-key="id" style="width: 100%">
                <el-option v-for="user in activeUsers" :key="user.id" :label="`${user.fullName || user.username} (${user.username})`" :value="user" />
              </el-select>
            </el-form-item>
            <div v-else class="self-reserver"><span>主预约人</span><strong>{{ currentUser?.fullName || currentUser?.username }}</strong><small>你本人</small></div>
            <el-form-item label="共同预约人（选填）">
              <el-select ref="coReserverSelectRef" v-model="reservationForm.coReservers" placeholder="输入完整姓名搜索，可多选" filterable remote :remote-method="searchCoReservers" :loading="searchLoading" no-data-text="未找到用户，请确认完整姓名且对方已登录过本系统" multiple value-key="id" style="width: 100%" @change="handleCoReserverChange">
                <el-option v-for="user in searchedCoReservers" :key="user.id" :label="getCoReserverLabel(user)" :value="user" />
              </el-select>
              <p class="field-hint co-reserver-hint">对方需登录过本系统才能被搜索到；独自使用可留空。</p>
            </el-form-item>
            <el-form-item label="预约用途（选填）">
              <el-input v-model="reservationForm.purpose" type="textarea" :rows="3" placeholder="例如：项目讨论、作品制作或小组活动" />
            </el-form-item>
            <p class="submission-hint">{{ isReservationUser ? '提交后等待管理员确认，可在“我的预约”中查看进度。' : '提交后可在预约管理中查看和确认。' }}</p>
          </div>
        </section>
      </el-form>
      <template #footer>
        <div class="reservation-create-footer">
          <div class="footer-selection" aria-live="polite"><strong>{{ reservationForm.room?.roomName || '尚未选择房间' }}</strong><span>{{ bookingTimeLabel || '选择起止时间后继续' }}</span></div>
          <div class="reservation-footer-actions">
            <el-button :disabled="submitting" @click="creationStep === 0 ? reservationDialogVisible = false : creationStep = 0">{{ creationStep === 0 ? '取消' : '上一步' }}</el-button>
            <el-button v-if="creationStep === 0" type="primary" @click="goToDetails">下一步：预约信息</el-button>
            <el-button v-else type="primary" :loading="submitting" @click="handleAddReservation">提交预约</el-button>
          </div>
        </div>
      </template>
    </el-dialog>

    <el-dialog :model-value="!!selectedReservation" title="预约详情" width="600px" @close="selectedReservation = null">
      <el-descriptions v-if="selectedReservation" :column="1" border>
        <el-descriptions-item label="房间">{{ selectedReservation.room?.roomName }}</el-descriptions-item>
        <el-descriptions-item label="时间">{{ formatDateTime(selectedReservation.startTime) }} 至 {{ formatDateTime(selectedReservation.endTime) }}</el-descriptions-item>
        <el-descriptions-item label="状态">{{ getStatusText(selectedReservation) }}</el-descriptions-item>
        <el-descriptions-item label="预约人">{{ selectedReservation.user?.fullName }}</el-descriptions-item>
        <el-descriptions-item label="共同预约人">{{ (selectedReservation.coReservers || []).map(u => u.fullName || u.username).join('、') || '无' }}</el-descriptions-item>
        <el-descriptions-item label="用途">{{ selectedReservation.purpose || '—' }}</el-descriptions-item>
      </el-descriptions>
    </el-dialog>

  </div>
</template>

<script setup>
import { ElAlert, ElButton, ElCard, ElDatePicker, ElDescriptions, ElDescriptionsItem, ElDialog, ElEmpty, ElForm, ElFormItem, ElIcon, ElInput, ElOption, ElPagination, ElSelect, ElTable, ElTableColumn, ElTag } from 'element-plus'
import { Calendar } from '@element-plus/icons-vue'
import { formatDateTime, toApiDate } from '@/utils/ux'
import { ref, onMounted, onUnmounted, computed, nextTick, watch } from 'vue'
import RoomSchedule from '@/components/RoomSchedule.vue'
import { useRouteFilters } from '@/composables/useRouteFilters'
import { usePagedList } from '@/composables/usePagedList'
import { dateRangeError, matchesDateRange } from '@/utils/listFilters'
import { createLatestRequest } from '@/utils/directory'
import { canCancelReservation, errorText, notifyError } from '@/utils/ux'
import { ElMessage, ElMessageBox } from 'element-plus'
import { getRooms } from '@/api/rooms'
import { getReservations, createReservation, deleteReservation, cancelReservation, confirmReservation, rejectReservation, leaveReservation } from '@/api/reservations'
import { useAuthStore } from '@/stores/auth'
import { getUsers, searchUsers } from '@/api/users'
import { useRouter, useRoute } from 'vue-router'

const router = useRouter()
const route = useRoute()
const authStore = useAuthStore()

const reservations = ref([])
const rooms = ref([])
const users = ref([])
const reservationDialogVisible = ref(false)
const searchLoading = ref(false)
const searchedCoReservers = ref([])
const coReserverSelectRef = ref(null)
const isMobile = ref(false)

const reservationForm = ref({
  room: null,
  user: null,
  coReservers: [],
  startTime: null,
  endTime: null,
  purpose: ''
})

const currentUser = computed(() => authStore.state.user)
const userRole = computed(() => currentUser.value?.role)
const isSystemAdmin = computed(() => userRole.value === 'SYSTEM_ADMIN')
const isReservationManager = computed(() => userRole.value === 'RESERVATION_MANAGER')
const isReservationUser = computed(() => userRole.value === 'RESERVATION_USER')
const filters = useRouteFilters({ status: isReservationUser.value ? 'active' : 'PENDING', keyword: '', from: '', to: '', page: 1 })
const listLoading = ref(false)
const listError = ref('')
const formError = ref('')
const submitting = ref(false)
const busyIds = ref([])
const selectedReservation = ref(null)
const reservationFormRef = ref()
const creationStep = ref(0)
const preferredDuration = ref(60)
const mobileScheduleOpen = ref(false)
const reservationRules = {
  room: [{ required: true, message: '请选择房间', trigger: 'change' }],
  user: [{ required: true, validator: (_, value, done) => done(canSelectUser.value && !value ? new Error('请选择预约用户') : undefined), trigger: 'change' }],
  startTime: [{ required: true, validator: (_, value, done) => done(!value || !Number.isFinite(new Date(value).getTime()) || new Date(value) <= new Date() ? new Error('请选择未来的开始时间') : undefined), trigger: 'change' }],
  endTime: [{ required: true, validator: (_, value, done) => done(!value || !Number.isFinite(new Date(value).getTime()) || new Date(value) <= new Date(reservationForm.value.startTime) ? new Error('结束时间必须晚于开始时间') : undefined), trigger: 'change' }]
}
const resetFilters = () => Object.assign(filters, { status: 'all', keyword: '', from: '', to: '', page: 1 })
const selectedDuration = computed(() => {
  const { startTime, endTime } = reservationForm.value
  if (!startTime || !endTime) return null
  const minutes = (new Date(endTime) - new Date(startTime)) / 60000
  return Number.isFinite(minutes) && minutes > 0 ? minutes : null
})
const durationLabel = computed(() => {
  const minutes = selectedDuration.value
  if (!minutes) return ''
  const hours = Math.floor(minutes / 60), rest = Math.round(minutes % 60)
  return [hours ? `${hours} 小时` : '', rest ? `${rest} 分钟` : ''].filter(Boolean).join(' ')
})
const isOvernight = computed(() => reservationForm.value.startTime && reservationForm.value.endTime
  && new Date(reservationForm.value.startTime).toDateString() !== new Date(reservationForm.value.endTime).toDateString())
const bookingTimeLabel = computed(() => {
  if (!selectedDuration.value) return ''
  const start = new Date(reservationForm.value.startTime), end = new Date(reservationForm.value.endTime)
  const date = value => value.toLocaleDateString('zh-CN', { month: '2-digit', day: '2-digit' })
  const time = value => value.toLocaleTimeString('zh-CN', { hour12: false, hour: '2-digit', minute: '2-digit' })
  return `${date(start)} ${time(start)} – ${isOvernight.value ? `${date(end)} ` : ''}${time(end)}`
})
const disablePastDates = date => { const today = new Date(); today.setHours(0, 0, 0, 0); return date < today }
const applySlot = slot => { Object.assign(reservationForm.value, slot); formError.value = ''; reservationFormRef.value?.clearValidate(['startTime', 'endTime']) }
const setDuration = minutes => {
  preferredDuration.value = minutes
  if (reservationForm.value.startTime) {
    reservationForm.value.endTime = new Date(new Date(reservationForm.value.startTime).getTime() + minutes * 60000)
    reservationFormRef.value?.clearValidate('endTime')
  }
}
const handleStartChange = value => {
  if (!value) return
  // 保留已选时长，使修改日期/开始时间后不必重新选择结束时间。
  setDuration(preferredDuration.value)
}
const handleEndChange = () => { if (selectedDuration.value) preferredDuration.value = selectedDuration.value }
const goToDetails = async () => {
  if (submitting.value || creationStep.value === 1) return
  const valid = await reservationFormRef.value?.validateField(['room', 'startTime', 'endTime']).catch(() => false)
  if (valid) { creationStep.value = 1; formError.value = '' }
}
const resetSearch = () => { ++searchVersion; searchLoading.value = false; searchedCoReservers.value = [] }
watch(creationStep, async () => {
  await nextTick()
  reservationFormRef.value?.$el?.closest('.el-dialog__body')?.scrollTo({ top: 0 })
})
watch(() => [reservationForm.value.room?.id, reservationForm.value.startTime, reservationForm.value.endTime], () => { formError.value = '' })
watch(() => reservationForm.value.user?.id, id => {
  reservationForm.value.coReservers = reservationForm.value.coReservers.filter(user => user.id !== id)
  searchedCoReservers.value = searchedCoReservers.value.filter(user => user.id !== id)
})

const canSelectUser = computed(() => {
  return isSystemAdmin.value || isReservationManager.value
})

const myReservations = computed(() => {
  if (isReservationUser.value) {
    return reservations.value.filter(r => {
      if (r.user?.id === currentUser.value?.id) {
        return true
      }
      if (r.coReservers && Array.isArray(r.coReservers)) {
        return r.coReservers.some(coReserver => coReserver.id === currentUser.value?.id)
      }
      return false
    })
  }
  return reservations.value
})
const filterError = computed(() => dateRangeError(filters.from, filters.to))
const filteredReservations = computed(() => myReservations.value.filter(row => {
  const statusMatches = filters.status === 'all' || (filters.status === 'active' ? canCancelReservation(row) : filters.status === 'history' ? !canCancelReservation(row) : filters.status === 'closed' ? ['EXPIRED', 'REJECTED'].includes(row.status) : row.status === filters.status)
  const keyword = filters.keyword.trim().toLowerCase()
  return statusMatches && (!keyword || [row.room?.roomName, row.user?.fullName, row.purpose].some(v => v?.toLowerCase().includes(keyword)))
    && matchesDateRange(row.startTime, row.endTime, filters.from, filters.to)
}).sort((a, b) => filters.status === 'history' ? new Date(b.startTime) - new Date(a.startTime) : new Date(a.startTime) - new Date(b.startTime)))
const pagedReservations = usePagedList(filteredReservations, filters, listLoading)

const isMyReservation = (reservation) => {
  if (reservation.user?.id === currentUser.value?.id) {
    return true
  }
  if (reservation.coReservers && Array.isArray(reservation.coReservers)) {
    return reservation.coReservers.some(coReserver => coReserver.id === currentUser.value?.id)
  }
  return false
}
const isCoReserver = reservation => isReservationUser.value && reservation?.user?.id !== currentUser.value?.id && reservation?.coReservers?.some(user => user.id === currentUser.value?.id)

const availableRooms = computed(() => rooms.value.filter(room => room.status === 'AVAILABLE'))
const activeUsers = computed(() => users.value.filter(user => user.active))

let searchVersion = 0
const searchCoReservers = async (query) => {
  const version = ++searchVersion
  searchLoading.value = !!query?.trim()
  await new Promise(resolve => setTimeout(resolve, 300))
  if (version !== searchVersion) return
  if (!query || query.trim().length === 0) {
    searchedCoReservers.value = [...(reservationForm.value.coReservers || [])]
    return
  }

  searchLoading.value = true
  try {
    const res = await searchUsers(query.trim())
    if (version !== searchVersion) return
    const mainUserId = canSelectUser.value
      ? reservationForm.value.user?.id
      : currentUser.value?.id

    const searchResults = (res.data || []).filter(user =>
      user.active && user.id !== mainUserId
    )

    const selectedUsers = reservationForm.value.coReservers || []
    const selectedIds = new Set(selectedUsers.map(u => u.id))
    const newResults = searchResults.filter(u => !selectedIds.has(u.id))
    searchedCoReservers.value = [...selectedUsers, ...newResults]
  } catch (error) {
    if (version !== searchVersion) return
    console.error('搜索用户失败', error)
    searchedCoReservers.value = [...(reservationForm.value.coReservers || [])]
  } finally {
    if (version === searchVersion) searchLoading.value = false
  }
}

const getCoReserverLabel = (user) => {
  const sameNameUsers = searchedCoReservers.value.filter(u => u.fullName === user.fullName)
  if (sameNameUsers.length > 1) {
    return `${user.fullName || user.username} (${user.username})`
  }
  return user.fullName || user.username
}

const handleCoReserverChange = () => {
  if (coReserverSelectRef.value) {
    coReserverSelectRef.value.query = ''
  }
  searchedCoReservers.value = [...(reservationForm.value.coReservers || [])]
}

const reservationRequests = createLatestRequest()
const loadReservations = async () => {
  const token = reservationRequests.next()
  listLoading.value = true; listError.value = ''
  try {
    const res = await getReservations()
    if (!reservationRequests.current(token)) return
    reservations.value = res.data || []
  } catch (error) {
    if (reservationRequests.current(token)) listError.value = errorText(error, '加载预约列表失败')
  } finally {
    if (reservationRequests.current(token)) listLoading.value = false
  }
}

const loadRooms = async () => {
  try {
    const res = await getRooms()
    rooms.value = res.data || []
  } catch (error) {
    notifyError(error, '加载房间列表失败')
  }
}

const loadUsers = async () => {
  if (!canSelectUser.value) return
  try {
    const res = await getUsers()
    users.value = res.data || []
  } catch (error) {
    notifyError(error, '加载用户列表失败')
  }
}



const showAddReservationDialog = () => {
  if (!currentUser.value) {
    ElMessage.warning('当前未登录，无法创建预约')
    return
  }
  reservationForm.value = {
    room: null,
    user: canSelectUser.value ? null : currentUser.value,
    coReservers: [],
    startTime: null,
    endTime: null,
    purpose: ''
  }
  resetSearch()
  creationStep.value = 0
  preferredDuration.value = 60
  mobileScheduleOpen.value = false
  formError.value = ''
  reservationDialogVisible.value = true
  nextTick(() => reservationFormRef.value?.clearValidate())
}

const handleAddReservation = async () => {
  if (submitting.value) return
  if (!await reservationFormRef.value.validateField(['room', 'startTime', 'endTime']).catch(() => false)) { creationStep.value = 0; return }
  if (!await reservationFormRef.value.validate().catch(() => false)) return
  if (submitting.value) return
  formError.value = ''
  if (!currentUser.value) {
    ElMessage.error('当前用户信息缺失，请重新登录后再试')
    return
  }
  if (!reservationForm.value.room) {
    ElMessage.warning('请选择房间')
    return
  }
  if (canSelectUser.value && !reservationForm.value.user) {
    ElMessage.warning('请选择预约用户')
    return
  }

  const userId = canSelectUser.value
    ? reservationForm.value.user.id
    : currentUser.value.id

  submitting.value = true
  try {
    const reservationData = {
      room: { id: reservationForm.value.room.id },
      user: { id: userId },
      startTime: toApiDate(reservationForm.value.startTime),
      endTime: toApiDate(reservationForm.value.endTime),
      purpose: reservationForm.value.purpose
    }

    if (reservationForm.value.coReservers && reservationForm.value.coReservers.length > 0) {
      reservationData.coReservers = reservationForm.value.coReservers.map(user => ({ id: user.id }))
    }

    await createReservation(reservationData)
    ElMessage.success('预约创建成功')
    reservationDialogVisible.value = false
    loadReservations()
  } catch (error) {
    formError.value = errorText(error, '预约创建失败')
  } finally {
    submitting.value = false
  }
}

const handleConfirm = async (row) => {
  if (busyIds.value.includes(row.id)) return
  busyIds.value.push(row.id)
  try {
    await confirmReservation(row.id)
    ElMessage.success('预约已确认')
    loadReservations()
  } catch (error) {
    notifyError(error, '操作失败')
  } finally {
    busyIds.value = busyIds.value.filter(id => id !== row.id)
  }
}

const handleReject = async row => {
  if (busyIds.value.includes(row.id)) return
  try {
    const { value } = await ElMessageBox.prompt('请输入驳回原因，原因会保留在预约记录中。', '驳回预约', { inputPlaceholder: '例如：房间维护，无法提供', inputValidator: value => value?.trim() ? true : '请填写驳回原因' })
    busyIds.value.push(row.id)
    await rejectReservation(row.id, value.trim())
    ElMessage.success('预约已驳回')
    loadReservations()
  } catch (error) {
    if (error !== 'cancel' && error !== 'close') notifyError(error, '驳回失败')
  } finally { busyIds.value = busyIds.value.filter(id => id !== row.id) }
}

const handleLeave = async row => {
  if (!isCoReserver(row) || busyIds.value.includes(row.id)) return
  busyIds.value.push(row.id)
  try { await leaveReservation(row.id); ElMessage.success('已退出共同预约'); loadReservations() }
  catch (error) { notifyError(error, '退出失败') }
  finally { busyIds.value = busyIds.value.filter(id => id !== row.id) }
}

const handleCancel = async (row) => {
  if (!canCancelReservation(row) || busyIds.value.includes(row.id)) return
  busyIds.value.push(row.id)
  try {
    await ElMessageBox.confirm('确定要取消此预约吗？', '提示', { type: 'warning' })
    await cancelReservation(row.id)
    ElMessage.success('预约已取消')
    loadReservations()
  } catch (error) {
    if (error !== 'cancel') {
      notifyError(error, '操作失败')
    }
  } finally { busyIds.value = busyIds.value.filter(id => id !== row.id) }
}

const handleDelete = async (row) => {
  try {
    await ElMessageBox.confirm('确定要删除此预约吗？', '提示', { type: 'warning' })
    await deleteReservation(row.id)
    ElMessage.success('删除成功')
    loadReservations()
  } catch (error) {
    if (error !== 'cancel') {
      notifyError(error, '删除失败')
    }
  }
}

const handleCancelForUser = async (row) => {
  if (!isMyReservation(row)) {
    ElMessage.warning('您只能取消自己的预约')
    return
  }
  await handleCancel(row)
}



const getStatusMeta = (row) => {
  const status = row?.status || 'PENDING'
  const now = new Date()
  const startTime = row?.startTime ? new Date(row.startTime) : null

  if (status === 'CONFIRMED' && startTime && startTime > now) {
    return { type: 'info', text: '待开始' }
  }

  const mapping = {
    PENDING: { type: 'warning', text: '待确认' },
    CONFIRMED: { type: 'success', text: '已确认' },
    IN_USE: { type: 'primary', text: '使用中' },
    CANCELLED: { type: 'info', text: '已取消' },
    COMPLETED: { type: 'success', text: '已完成' },
    EXPIRED: { type: 'info', text: '已过期' },
    REJECTED: { type: 'danger', text: '已驳回' }
  }

  return mapping[status] || { type: 'info', text: status || '未知' }
}

const getStatusType = (row) => getStatusMeta(row).type
const getStatusText = (row) => getStatusMeta(row).text

const checkMobile = () => {
  isMobile.value = window.innerWidth < 768
}

onMounted(async () => {
  checkMobile()
  window.addEventListener('resize', checkMobile)
  
  await Promise.all([loadReservations(), loadRooms(), canSelectUser.value ? loadUsers() : Promise.resolve()])

  if (route.query.action === 'create') showAddReservationDialog()
  if (route.query.roomId) {
    const roomId = Number(route.query.roomId)
    const room = rooms.value.find(r => r.id === roomId)
    if (room) {
      if (room.status !== 'AVAILABLE') {
        ElMessage.warning('该房间当前不可预约')
      } else {
        showAddReservationDialog()
        reservationForm.value.room = room
        if (route.query.start && route.query.end) {
          reservationForm.value.startTime = new Date(route.query.start)
          reservationForm.value.endTime = new Date(route.query.end)
          if (selectedDuration.value) preferredDuration.value = selectedDuration.value
        }
      }
    }
  }
  if (route.query.roomId || route.query.action) {
    const query = { ...route.query }; delete query.roomId; delete query.action; delete query.start; delete query.end
    await router.replace({ query })
  }
})

onUnmounted(() => {
  reservationRequests.invalidate()
  resetSearch()
  window.removeEventListener('resize', checkMobile)
})
</script>

<style scoped>
.room-reservation {
  padding: 20px;
}
.reservation-steps { display: flex; align-items: center; gap: 20px; padding: 0 0 22px; margin-bottom: 24px; border-bottom: 1px solid #edf0f4; }
.reservation-steps button { display: flex; align-items: center; gap: 10px; border: 0; background: transparent; color: #8992a0; padding: 0; cursor: pointer; text-align: left; font: inherit; }
.reservation-steps button > span { display: grid; place-items: center; width: 30px; height: 30px; border-radius: 50%; background: #eff2f6; font-weight: 600; flex-shrink: 0; }
.reservation-steps button > div { font-size: 14px; font-weight: 600; }
.reservation-steps small { display: block; margin-top: 5px; font-size: 12px; font-weight: 400; }
.reservation-steps button.active { color: #2463bd; }
.reservation-steps button.active > span { color: white; background: #3377d0; }
.reservation-steps button.complete > span { color: #3377d0; background: #eaf2fd; }
.step-connector { height: 1px; width: 72px; background: #e4e9f0; }
.reservation-time-step { display: grid; grid-template-columns: minmax(0, .9fr) minmax(0, 1.1fr); gap: 28px; }
.reservation-fields h3, .reservation-schedule-panel h3 { margin: 0 0 18px; font-size: 15px; color: #303846; }
.reservation-fields .time-heading { margin: 26px 0 8px; }
.reservation-create-form .el-form-item { margin-bottom: 21px; }
.room-context { display: flex; flex-wrap: wrap; gap: 8px 16px; margin: -9px 0 0; color: #6a7687; font-size: 12px; }
.room-context span { color: #37618c; }
.field-hint { margin: 0 0 16px; font-size: 12px; color: #7b8492; line-height: 1.6; }
.duration-field { margin: -4px 0 19px; }
.duration-field > span { display: block; font-size: 12px; color: #758093; margin-bottom: 9px; }
.duration-field > div { display: flex; gap: 8px; }
.duration-field .el-button { flex: 1; margin-left: 0; padding-left: 8px; padding-right: 8px; }
.duration-total { color: #697587; font-size: 13px; margin: -5px 0 0; }
.duration-total strong { color: #295f9d; }
.reservation-schedule-panel { padding: 18px; border-radius: 10px; background: #f7f9fc; border: 1px solid #edf0f4; min-width: 0; }
.schedule-panel-heading { display: flex; align-items: center; justify-content: space-between; gap: 8px; margin-bottom: 16px; }
.schedule-panel-heading h3 { margin: 0; }
.schedule-panel-heading > span { font-size: 11px; color: #8691a1; }
.schedule-placeholder { min-height: 300px; display: flex; flex-direction: column; justify-content: center; align-items: center; color: #94a1b3; text-align: center; }
.schedule-placeholder .el-icon { font-size: 36px; margin-bottom: 18px; }
.schedule-placeholder strong { color: #66748a; font-weight: 500; }
.schedule-placeholder p { line-height: 1.9; font-size: 12px; }
.booking-review { display: flex; align-items: center; justify-content: space-between; gap: 16px; padding: 18px 22px; border-radius: 10px; background: #f1f6fd; border: 1px solid #e0ebfa; }
.review-eyebrow { color: #6f86a4; font-size: 12px; }
.booking-review h3 { margin: 7px 0; color: #294a74; font-size: 17px; }
.booking-review p { margin: 6px 0; color: #4a6487; font-size: 14px; }
.review-duration { font-size: 12px; color: #758aa5; }
.reservation-details-fields { max-width: 600px; margin: 25px auto 0; }
.self-reserver { display: flex; align-items: center; flex-wrap: wrap; gap: 12px; padding-bottom: 24px; font-size: 14px; }
.self-reserver > span { color: #687587; }
.self-reserver strong { font-weight: 500; color: #344258; }
.self-reserver small { font-size: 11px; border-radius: 4px; background: #f1f4f8; padding: 3px 6px; color: #7b8799; }
.co-reserver-hint { margin: 7px 0 0; }
.submission-hint { color: #7b8797; font-size: 12px; line-height: 1.7; margin: 0 0 8px; }
.reservation-create-footer { display: flex; align-items: center; justify-content: space-between; gap: 18px; text-align: left; }
.footer-selection { min-width: 0; display: flex; flex-direction: column; gap: 6px; }
.footer-selection strong { font-size: 13px; font-weight: 500; color: #445269; overflow-wrap: anywhere; }
.footer-selection > span { font-size: 12px; color: #8490a1; }
.reservation-footer-actions { display: flex; flex-shrink: 0; gap: 10px; }
.reservation-footer-actions .el-button { margin: 0; }
.mobile-schedule-toggle { width: 100%; margin-top: 18px; }
@media (max-width: 767px) {
  .reservation-steps { gap: 12px; margin-bottom: 20px; padding-bottom: 18px; }
  .reservation-steps button { gap: 8px; }
  .reservation-steps button > div { font-size: 13px; }
  .reservation-steps button > span { width: 26px; height: 26px; }
  .reservation-steps small { font-size: 10px; }
  .step-connector { flex: 1; min-width: 10px; max-width: 45px; }
  .reservation-time-step { grid-template-columns: minmax(0, 1fr); gap: 20px; }
  .reservation-schedule-panel { padding: 14px; }
  .field-hint { font-size: 12px; }
  .booking-review { align-items: flex-start; padding: 16px; flex-direction: column; gap: 8px; }
  .booking-review .el-button { padding: 0; }
  .reservation-details-fields { margin-top: 22px; }
  .reservation-create-footer { flex-direction: column; align-items: stretch; gap: 12px; }
  .footer-selection { flex-direction: row; flex-wrap: wrap; align-items: center; gap: 5px 12px; }
  .footer-selection > span { font-size: 11px; }
  .reservation-footer-actions .el-button:first-child { flex: 1; }
  .reservation-footer-actions .el-button:last-child { flex: 2; }
}
</style>
<style>
.el-dialog.reservation-create-dialog { max-width: calc(100vw - 48px); max-height: 88dvh; display: flex; flex-direction: column; overflow: hidden; padding: 0; border-radius: 14px; }
.reservation-create-dialog .el-dialog__header { padding: 22px 26px 16px; margin: 0; flex-shrink: 0; }
.reservation-create-dialog .el-dialog__title { font-size: 19px; font-weight: 600; color: #2e394a; }
.reservation-create-dialog .el-dialog__headerbtn { top: 17px; right: 16px; }
.reservation-create-dialog .el-dialog__body { padding: 4px 26px 14px; overflow-y: auto; flex: 1; min-height: 0; overscroll-behavior: contain; }
.reservation-create-dialog .el-dialog__footer { position: static; padding: 17px 26px; border-top: 1px solid #edf0f4; flex-shrink: 0; }
@media (max-width: 767px) {
  .el-dialog.reservation-create-dialog.is-fullscreen { max-width: 100vw; height: 100dvh; max-height: 100dvh; border-radius: 0; }
  .reservation-create-dialog .el-dialog__header { padding: 20px 18px 18px; }
  .reservation-create-dialog .el-dialog__body { padding: 0 18px 24px; }
  .reservation-create-dialog .el-dialog__footer { padding: 13px 18px max(13px, env(safe-area-inset-bottom)); }
  .reservation-time-picker { position: fixed !important; inset: 50% auto auto 50% !important; transform: translate(-50%, -50%) !important; max-width: calc(100vw - 16px); max-height: calc(100dvh - 24px); overflow-y: auto; overflow-x: hidden; }
  .reservation-time-picker .el-date-picker { max-width: calc(100vw - 18px); }
  .reservation-time-picker .el-date-picker .el-picker-panel__content { width: auto; }
  .reservation-time-picker .el-popper__arrow { display: none; }
}
</style>
