<template>
  <div class="usage-records">
    <el-card>
      <template #header>
        <div
          style="
            display: flex;
            justify-content: space-between;
            align-items: center;
            flex-wrap: wrap;
            gap: 10px;
          "
        >
          <span style="font-weight: bold">{{
            isReservationUser ? '我的使用记录' : '设备使用记录'
          }}</span>
          <el-button type="primary" @click="showAddDialog">
            <el-icon><Plus /></el-icon>
            <span>{{ isReservationUser ? '使用设备' : '新建使用记录' }}</span>
          </el-button>
        </div>
      </template>

      <div class="toolbar">
        <el-select v-model="filters.status" aria-label="使用记录状态"
          ><el-option label="进行中" value="IN_PROGRESS" /><el-option
            label="已完成"
            value="COMPLETED" /><el-option
            label="异常"
            value="ABNORMAL" /><el-option label="全部记录" value="all"
        /></el-select>
        <el-input
          v-model="filters.keyword"
          placeholder="搜索设备、使用人或用途"
          clearable
          aria-label="搜索使用记录"
        />
        <el-date-picker
          v-model="filters.from"
          type="date"
          value-format="YYYY-MM-DD"
          placeholder="开始日期"
          aria-label="使用开始日期"
        />
        <el-date-picker
          v-model="filters.to"
          type="date"
          value-format="YYYY-MM-DD"
          placeholder="结束日期"
          aria-label="使用结束日期"
        />
        <el-button
          @click="
            Object.assign(filters, {
              status: 'all',
              keyword: '',
              from: '',
              to: '',
              page: 1
            })
          "
          >清空筛选</el-button
        >
        <el-button :loading="listLoading" @click="loadUsageRecords"
          >刷新</el-button
        >
      </div>
      <el-alert
        v-if="listError"
        :title="listError"
        type="error"
        :closable="false"
        show-icon
      />
      <el-alert v-if="filterError" :title="filterError" type="warning" :closable="false" show-icon />
      <div
        v-if="!listError && !filterError"
        class="task-cards mobile-list"
        v-loading="listLoading"
      >
        <article v-for="row in pagedRecords" :key="row.id" class="task-card">
          <h3>
            {{ row.equipment?.equipmentName }}
            <el-tag :type="getStatusType(row.status)">{{
              getStatusText(row.status)
            }}</el-tag>
          </h3>
          <p>
            {{ formatDateTime(row.startTime) }} 至
            {{ row.endTime ? formatDateTime(row.endTime) : '使用中' }}
          </p>
          <p>{{ row.usagePurpose || '未填写用途' }}</p>
          <div class="card-actions">
            <el-button @click="handleViewDetails(row)">详情</el-button
            ><el-button
              v-if="row.status === 'IN_PROGRESS'"
              type="primary"
              @click="handleComplete(row)"
              >完成使用</el-button
            >
          </div>
        </article>
        <el-empty
          v-if="!pagedRecords.length && !listLoading"
          description="没有符合条件的记录，可清空筛选或使用设备"
        />
      </div>
      <el-table
        v-if="!listError && !filterError"
        class="desktop-list"
        :data="pagedRecords"
        v-loading="listLoading"
        border
        stripe
        style="width: 100%"
        empty-text="没有符合条件的使用记录"
      >
        <!--        <el-table-column prop="id" label="ID" width="60" />-->
        <el-table-column
          prop="equipment.equipmentName"
          label="设备名称"
          min-width="150"
        />
        <el-table-column
          prop="equipment.equipmentCode"
          label="设备编号"
          width="120"
        />
        <el-table-column label="使用人" width="140" v-if="!isReservationUser">
          <template #default="{ row }">
            {{ row.user?.fullName || '-' }}
          </template>
        </el-table-column>
        <el-table-column label="部门" width="200" v-if="!isReservationUser">
          <template #default="{ row }">
            <template
              v-if="
                row.user?.departments &&
                Array.isArray(row.user.departments) &&
                row.user.departments.length > 0
              "
            >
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
              <el-tag size="small">{{
                typeof row.user.department === 'object'
                  ? row.user.department.deptName
                  : row.user.department
              }}</el-tag>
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
        <el-table-column
          prop="usagePurpose"
          label="使用目的"
          show-overflow-tooltip
          min-width="150"
        />
        <el-table-column prop="status" label="状态" width="100">
          <template #default="{ row }">
            <el-tag :type="getStatusType(row.status)">
              {{ getStatusText(row.status) }}
            </el-tag>
          </template>
        </el-table-column>
        <el-table-column label="操作" width="220" fixed="right">
          <template #default="{ row }">
            <el-button
              size="small"
              type="primary"
              @click="handleViewDetails(row)"
            >
              详情
            </el-button>
            <!-- 系统管理员和预约设备管理员：可以完成和删除所有记录 -->
            <template v-if="!isReservationUser">
              <el-button
                size="small"
                type="success"
                @click="handleComplete(row)"
                v-if="row.status === 'IN_PROGRESS'"
              >
                完成
              </el-button>
              <el-button size="small" type="danger" @click="handleDelete(row)">
                删除
              </el-button>
            </template>
            <!-- 预约使用用户：只能完成自己的使用记录 -->
            <template v-else-if="isReservationUser && isMyUsageRecord(row)">
              <el-button
                size="small"
                type="success"
                @click="handleComplete(row)"
                v-if="row.status === 'IN_PROGRESS'"
              >
                完成
              </el-button>
            </template>
          </template>
        </el-table-column>
      </el-table>
      <div v-if="!listError && !filterError" class="pagination-row">
        <el-pagination
          v-model:current-page="filters.page"
          :total="filteredUsageRecords.length"
          :page-size="20"
          layout="total, prev, pager, next"
        />
      </div>
    </el-card>

    <!-- 新建使用记录对话框 -->
    <ManagementDialog
      v-model="dialogVisible"
      :title="isReservationUser ? '使用设备' : '新建使用记录'"
      :busy="saving"
      :error="formError"
      :validate-step="validateUsage"
      :summary="form.equipment?.equipmentName || '待选择设备'"
      :summary-detail="form.equipment?.equipmentCode"
      description="选择设备和使用人，核对开始时间后登记。"
      submit-label="登记使用"
      @submit="handleSave"
    >
      <template #default="{ step }">
        <el-form
          ref="formRef"
          :model="form"
          :rules="formRules"
          label-width="100px"
          label-position="top"
          @submit.prevent
        >
          <div class="management-grid">
            <el-form-item label="选择设备" prop="equipment">
              <el-select
                v-model="form.equipment"
                value-key="id"
                filterable
                placeholder="请选择设备"
                style="width: 100%"
              >
                <el-option
                  v-for="equipment in availableEquipment"
                  :key="equipment.id"
                  :label="`${equipment.equipmentName} (${equipment.equipmentCode})`"
                  :value="equipment"
                />
              </el-select>
            </el-form-item>
            <el-form-item
              label="使用用户"
              required
              v-if="!isReservationUser"
              prop="user"
            >
              <el-select
                v-model="form.user"
                placeholder="请选择用户"
                style="width: 100%"
                filterable
                value-key="id"
              >
                <el-option
                  v-for="user in activeUsers"
                  :key="user.id"
                  :label="`${user.fullName} (${user.username})`"
                  :value="user"
                />
              </el-select>
            </el-form-item>
            <el-form-item label="开始时间" prop="startTime">
              <el-date-picker
                v-model="form.startTime"
                type="datetime"
                format="YYYY-MM-DD HH:mm"
                popper-class="management-date-picker"
                placeholder="选择开始时间"
                style="width: 100%"
              />
            </el-form-item>
            <el-form-item label="使用目的（选填）" class="management-wide">
              <el-input
                v-model="form.usagePurpose"
                type="textarea"
                :rows="3"
                placeholder="请输入使用目的"
              />
            </el-form-item>
          </div>
        </el-form>
      </template>
    </ManagementDialog>

    <!-- 完成使用对话框 -->
    <ManagementDialog
      v-model="completeDialogVisible"
      title="完成使用记录"
      :busy="completing"
      :error="completeError"
      :summary="selectedRecord.equipment?.equipmentName"
      :summary-detail="`${selectedRecord.user?.fullName || selectedRecord.user?.username || '—'} · 开始于 ${formatDateTime(selectedRecord.startTime)}`"
      description="确认本次使用已结束，补充使用说明和异常情况。"
      submit-label="完成使用"
      @submit="handleConfirmComplete"
    >
      <template #default="{ step }">
        <el-form :model="completeForm" label-position="top" @submit.prevent>
          <el-form-item label="使用说明（选填）">
            <el-input
              v-model="completeForm.usageNotes"
              placeholder="补充本次使用情况或备注"
              type="textarea"
              :rows="3"
            />
          </el-form-item>
          <el-form-item label="异常情况（选填）">
            <el-input
              v-model="completeForm.issues"
              placeholder="如有故障或异常请说明，无则留空"
              type="textarea"
              :rows="3"
            />
          </el-form-item>
        </el-form>
      </template>
    </ManagementDialog>

    <!-- 详情对话框 -->
    <el-dialog
      v-model="detailsDialogVisible"
      title="使用记录详情"
      width="90%"
      style="max-width: 700px"
    >
      <el-descriptions :column="1" border direction="vertical">
        <el-descriptions-item label="记录ID">{{
          selectedRecord.id
        }}</el-descriptions-item>
        <el-descriptions-item label="状态">
          <el-tag :type="getStatusType(selectedRecord.status)">
            {{ getStatusText(selectedRecord.status) }}
          </el-tag>
        </el-descriptions-item>
        <el-descriptions-item label="设备名称">
          {{ selectedRecord.equipment?.equipmentName }}
        </el-descriptions-item>
        <el-descriptions-item label="设备编号">
          {{ selectedRecord.equipment?.equipmentCode }}
        </el-descriptions-item>
        <el-descriptions-item label="使用人">{{
          selectedRecord.user?.fullName
        }}</el-descriptions-item>
        <el-descriptions-item label="部门">{{
          (selectedRecord.user?.departments || [])
            .map((d) => d.deptName)
            .join('、') || '-'
        }}</el-descriptions-item>
        <el-descriptions-item label="开始时间">
          {{ formatDateTime(selectedRecord.startTime) }}
        </el-descriptions-item>
        <el-descriptions-item label="结束时间">
          {{ formatDateTime(selectedRecord.endTime) }}
        </el-descriptions-item>
        <el-descriptions-item label="使用目的">
          {{ selectedRecord.usagePurpose || '-' }}
        </el-descriptions-item>
        <el-descriptions-item label="使用说明">
          {{ selectedRecord.usageNotes || '-' }}
        </el-descriptions-item>
        <el-descriptions-item label="异常情况">
          <span :style="{ color: selectedRecord.issues ? 'red' : '' }">
            {{ selectedRecord.issues || '无' }}
          </span>
        </el-descriptions-item>
        <el-descriptions-item label="创建时间">
          {{ formatDateTime(selectedRecord.createdAt) }}
        </el-descriptions-item>
        <el-descriptions-item label="更新时间">
          {{ formatDateTime(selectedRecord.updatedAt) }}
        </el-descriptions-item>
      </el-descriptions>
    </el-dialog>
  </div>
</template>

<script setup>
import ManagementDialog from '@/components/ManagementDialog.vue'
import {
  ElAlert,
  ElButton,
  ElCard,
  ElDatePicker,
  ElDescriptions,
  ElDescriptionsItem,
  ElDialog,
  ElEmpty,
  ElForm,
  ElFormItem,
  ElIcon,
  ElInput,
  ElOption,
  ElPagination,
  ElSelect,
  ElTable,
  ElTableColumn,
  ElTag
} from 'element-plus'
import { formatDateTime, toApiDate } from '@/utils/ux'
import { notifyError } from '@/utils/ux'
import { ref, onMounted, onBeforeUnmount, computed, watch, nextTick } from 'vue'
import { useRoute, useRouter } from 'vue-router'
import { useRouteFilters } from '@/composables/useRouteFilters'
import { usePagedList } from '@/composables/usePagedList'
import { dateRangeError, matchesDateRange } from '@/utils/listFilters'
import { createLatestRequest } from '@/utils/directory'
import { errorText } from '@/utils/ux'
import { ElMessage, ElMessageBox } from 'element-plus'
import {
  getUsageRecords,
  createUsageRecord,
  deleteUsageRecord,
  completeUsageRecord
} from '@/api/usageRecords'
import { getEquipment } from '@/api/equipment'
import { getUsers } from '@/api/users'
import { useAuthStore } from '@/stores/auth'

const route = useRoute()
const router = useRouter()
const authStore = useAuthStore()

const usageRecords = ref([])
const equipmentList = ref([])
const users = ref([])
const dialogVisible = ref(false)
const completeDialogVisible = ref(false)
const detailsDialogVisible = ref(false)
const selectedRecord = ref({})

const userRole = computed(() => authStore.state.user?.role)
const isReservationUser = computed(() => userRole.value === 'RESERVATION_USER')
const currentUser = computed(() => authStore.state.user)
const filters = useRouteFilters({
  status: 'IN_PROGRESS',
  keyword: '',
  from: '',
  to: '',
  page: 1
})
const listLoading = ref(false)
const listError = ref('')
const formError = ref('')
const completeError = ref('')
const saving = ref(false)
const completing = ref(false)
const ready = ref(false)
const formRef = ref()
const formRules = {
  equipment: [{ required: true, message: '请选择设备', trigger: 'change' }],
  user: [
    {
      validator: (_, value, done) =>
        done(
          !isReservationUser.value && !value
            ? new Error('请选择使用用户')
            : undefined
        ),
      trigger: 'change'
    }
  ],
  startTime: [{ required: true, message: '请选择开始时间', trigger: 'change' }]
}

const form = ref({
  equipment: null,
  user: null,
  startTime: new Date(),
  usagePurpose: ''
})

const completeForm = ref({
  usageNotes: '',
  issues: ''
})

const availableEquipment = computed(() =>
  equipmentList.value.filter((eq) => eq.status === 'AVAILABLE')
)
const activeUsers = computed(() => users.value.filter((user) => user.active))

// 过滤使用记录：预约使用用户只能看到自己的记录
const visibleUsageRecords = computed(() => {
  if (isReservationUser.value) {
    return usageRecords.value.filter(
      (r) => r.user?.id === currentUser.value?.id
    )
  }
  return usageRecords.value
})
const filterError = computed(() => dateRangeError(filters.from, filters.to))
const filteredUsageRecords = computed(() =>
  visibleUsageRecords.value
    .filter((row) => {
      const keyword = filters.keyword.trim().toLowerCase()
      return (
        (filters.status === 'all' || row.status === filters.status) &&
        (!keyword ||
          [
            row.equipment?.equipmentName,
            row.equipment?.equipmentCode,
            row.user?.fullName,
            row.usagePurpose
          ].some((v) => v?.toLowerCase().includes(keyword))) &&
        matchesDateRange(row.startTime, row.endTime, filters.from, filters.to)
      )
    })
    .sort((a, b) => new Date(b.startTime) - new Date(a.startTime))
)
const pagedRecords = usePagedList(filteredUsageRecords, filters, listLoading)

// 判断是否是自己的使用记录
const isMyUsageRecord = (record) => {
  return record.user?.id === currentUser.value?.id
}

const usageRequests = createLatestRequest()
onBeforeUnmount(() => usageRequests.invalidate())
const loadUsageRecords = async () => {
  const token = usageRequests.next()
  listLoading.value = true
  listError.value = ''
  try {
    const res = await getUsageRecords()
    if (!usageRequests.current(token)) return
    usageRecords.value = res.data || []
  } catch (error) {
    if (usageRequests.current(token)) listError.value = errorText(error, '加载使用记录失败')
  } finally {
    if (usageRequests.current(token)) listLoading.value = false
  }
}

const loadEquipment = async () => {
  try {
    const res = await getEquipment()
    equipmentList.value = res.data || []
  } catch (error) {
    notifyError(error, '加载设备列表失败')
  }
}

const loadUsers = async () => {
  try {
    const res = await getUsers()
    users.value = res.data || []
  } catch (error) {
    notifyError(error, '加载用户列表失败')
  }
}

const showAddDialog = async () => {
  formError.value = ''
  if (!authStore.state.initialized) {
    await authStore.ensureInitialized()
  }

  if (isReservationUser.value && !currentUser.value?.id) {
    ElMessage.error('当前用户信息未加载，请重新登录后重试')
    return
  }

  form.value = {
    equipment: null,
    user: isReservationUser.value ? currentUser.value : null,
    startTime: new Date(),
    usagePurpose: ''
  }

  // 如果从设备页面跳转过来，自动选择设备
  if (route.query.equipmentId) {
    const equipmentId = Number(route.query.equipmentId)
    const equipment = equipmentList.value.find((eq) => eq.id === equipmentId)
    if (equipment) {
      form.value.equipment = equipment
    }
  }

  dialogVisible.value = true
  nextTick(() => formRef.value?.clearValidate())
}

const openFromRoute = async () => {
  if (!ready.value || !route.query.equipmentId) return
  const equipment = availableEquipment.value.find(
    (e) => e.id === Number(route.query.equipmentId)
  )
  if (equipment) {
    await showAddDialog()
    form.value.equipment = equipment
  } else ElMessage.warning('所选设备已不可用，请重新选择设备')
  const query = { ...route.query }
  delete query.equipmentId
  await router.replace({ query })
}
watch(() => route.query.equipmentId, openFromRoute)

const handleSave = async () => {
  if (saving.value || !(await formRef.value.validate().catch(() => false)))
    return
  if (saving.value) return
  formError.value = ''
  if (!form.value.equipment) {
    ElMessage.warning('请选择设备')
    return
  }

  // 预约使用用户只能为自己创建使用记录
  const userId = isReservationUser.value
    ? currentUser.value?.id
    : form.value.user?.id
  if (!userId) {
    ElMessage.warning('请选择使用用户')
    return
  }

  saving.value = true
  try {
    await createUsageRecord({
      equipment: { id: form.value.equipment.id },
      user: { id: userId },
      startTime: toApiDate(form.value.startTime),
      usagePurpose: form.value.usagePurpose
    })
    ElMessage.success('使用记录创建成功')
    dialogVisible.value = false
    loadUsageRecords()
    loadEquipment()
  } catch (error) {
    const message = error.response?.data?.message || '创建失败'
    formError.value = message
  } finally {
    saving.value = false
  }
}

const handleComplete = (row) => {
  completeError.value = ''
  selectedRecord.value = row
  completeForm.value = {
    usageNotes: '',
    issues: ''
  }
  completeDialogVisible.value = true
}

const handleConfirmComplete = async () => {
  if (completing.value) return
  completing.value = true
  completeError.value = ''
  try {
    await completeUsageRecord(
      selectedRecord.value.id,
      completeForm.value.usageNotes,
      completeForm.value.issues
    )
    ElMessage.success('使用记录已完成')
    completeDialogVisible.value = false
    loadUsageRecords()
    loadEquipment()
  } catch (error) {
    completeError.value = errorText(error)
  } finally {
    completing.value = false
  }
}

const handleViewDetails = (row) => {
  selectedRecord.value = row
  detailsDialogVisible.value = true
}

const handleDelete = async (row) => {
  try {
    await ElMessageBox.confirm('确定要删除此使用记录吗？', '提示', {
      type: 'warning'
    })
    await deleteUsageRecord(row.id)
    ElMessage.success('删除成功')
    loadUsageRecords()
  } catch (error) {
    if (error !== 'cancel') {
      notifyError(error, '删除失败')
    }
  }
}

const getStatusType = (status) => {
  const types = {
    IN_PROGRESS: 'primary',
    COMPLETED: 'success',
    ABNORMAL: 'danger'
  }
  return types[status] || ''
}

const getStatusText = (status) => {
  const texts = {
    IN_PROGRESS: '进行中',
    COMPLETED: '已完成',
    ABNORMAL: '异常'
  }
  return texts[status] || status
}

const validateUsage = async () =>
  await formRef.value?.validate().catch(() => false)

onMounted(async () => {
  await Promise.all([
    loadUsageRecords(),
    loadEquipment(),
    !isReservationUser.value ? loadUsers() : Promise.resolve()
  ])
  ready.value = true
  await openFromRoute()
})
</script>

<style scoped>
.usage-records {
  padding: 20px;
}
</style>
