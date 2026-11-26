<template>
  <div class="workstation-management">
    <el-card>
      <template #header>
        <div class="header-row">
          <span class="header-title">{{
            canManage ? '工位管理' : '工位查看'
          }}</span>
          <el-button v-if="canManage" type="primary" @click="showCreateDialog">
            <el-icon><Plus /></el-icon>
            <span>添加工位</span>
          </el-button>
        </div>
      </template>

      <div class="filter-row">
        <el-select
          v-model="filters.roomId"
          placeholder="全部房间"
          clearable
          style="width: 180px"
        >
          <el-option
            v-for="room in rooms"
            :key="room.id"
            :label="`${room.roomName} (${room.roomNumber})`"
            :value="room.id"
          />
        </el-select>
        <el-select
          v-model="filters.status"
          placeholder="全部状态"
          clearable
          style="width: 140px"
        >
          <el-option label="可用" value="AVAILABLE" />
          <el-option label="已占用" value="OCCUPIED" disabled />
          <el-option label="维护中" value="MAINTENANCE" />
          <el-option label="不可用" value="UNAVAILABLE" />
        </el-select>
        <el-input
          v-model="filters.keyword"
          placeholder="搜索工位编号或名称"
          clearable
          style="width: 240px"
          @keyup.enter="applyFilters"
        />
        <el-button type="primary" @click="applyFilters">查询</el-button>
        <el-button @click="resetFilters">重置</el-button>
      </div>

      <el-alert
        v-if="listError"
        :title="listError"
        type="error"
        :closable="false"
        show-icon
      />
      <div class="task-cards mobile-list" v-loading="loading">
        <article v-for="row in workstations" :key="row.id" class="task-card">
          <h3>
            {{ row.workstationName }}
            <el-tag :type="statusType(row.status)">{{
              statusText(row.status)
            }}</el-tag>
          </h3>
          <p>
            {{ row.workstationCode }} · {{ row.room?.roomName }} ·
            {{ row.location }}
          </p>
          <p>使用人：{{ row.assignedUser?.fullName || '无' }}</p>
          <div v-if="canManage" class="card-actions">
            <el-button @click="showEditDialog(row)">编辑</el-button
            ><el-button
              v-if="!row.assignedUser && row.status === 'AVAILABLE'"
              type="primary"
              @click="showAssignDialog(row)"
              >分配</el-button
            ><el-button
              v-if="row.assignedUser"
              type="warning"
              @click="handleRelease(row)"
              >释放</el-button
            >
          </div>
        </article>
        <el-empty
          v-if="!workstations.length && !loading && !listError"
          description="没有符合条件的工位，可清空筛选"
        />
      </div>
      <el-table
        class="desktop-list"
        :data="workstations"
        border
        stripe
        v-loading="loading"
        style="width: 100%"
      >
        <el-table-column prop="workstationCode" label="工位编号" width="130" />
        <el-table-column
          prop="workstationName"
          label="工位名称"
          min-width="140"
        />
        <el-table-column label="所属房间" min-width="180">
          <template #default="{ row }">
            {{ row.room?.roomName || '-' }}
            <span v-if="row.room?.roomNumber" class="muted"
              >（{{ row.room.roomNumber }}）</span
            >
          </template>
        </el-table-column>
        <el-table-column prop="location" label="位置" min-width="140" />
        <el-table-column label="状态" width="100">
          <template #default="{ row }">
            <el-tag :type="statusType(row.status)">{{
              statusText(row.status)
            }}</el-tag>
          </template>
        </el-table-column>
        <el-table-column label="当前使用人" min-width="140">
          <template #default="{ row }">
            {{
              row.assignedUser?.fullName || row.assignedUser?.username || '-'
            }}
          </template>
        </el-table-column>
        <el-table-column label="归属部门" min-width="140">
          <template #default="{ row }">{{
            row.department?.deptName || '-'
          }}</template>
        </el-table-column>
        <el-table-column
          prop="description"
          label="备注"
          min-width="180"
          show-overflow-tooltip
        />
        <el-table-column
          v-if="canManage"
          label="操作"
          width="260"
          fixed="right"
        >
          <template #default="{ row }">
            <el-button size="small" @click="showEditDialog(row)"
              >编辑</el-button
            >
            <el-button
              v-if="!row.assignedUser && row.status === 'AVAILABLE'"
              size="small"
              type="primary"
              @click="showAssignDialog(row)"
              >分配</el-button
            >
            <el-button
              v-else-if="row.assignedUser"
              size="small"
              type="warning"
              @click="handleRelease(row)"
              >释放</el-button
            >
            <el-button size="small" type="danger" @click="handleDelete(row)"
              >删除</el-button
            >
          </template>
        </el-table-column>
      </el-table>

      <div class="pagination-row">
        <el-pagination
          v-model:current-page="page"
          v-model:page-size="size"
          layout="total, prev, pager, next"
          :total="total"
          @current-change="loadWorkstations"
        />
      </div>
    </el-card>

    <ManagementDialog
      v-model="dialogVisible"
      :title="form.id ? '编辑工位' : '添加工位'"
      :steps="workstationSteps"
      :validate-step="validateWorkstationStep"
      :busy="saving"
      :error="formError"
      :summary="form.workstationName || '未命名工位'"
      :summary-detail="`${form.workstationCode || '待填写编号'} · ${rooms.find((room) => room.id === form.roomId)?.roomName || '待选择房间'}`"
      submit-label="保存工位"
      @submit="handleSave"
    >
      <template #default="{ step }">
        <el-form
          :model="form"
          label-position="top"
          @submit.prevent
          ref="formRef"
          :rules="rules"
        >
          <section class="management-grid" v-show="step === 0">
            <el-form-item label="工位编号" prop="workstationCode">
              <el-input
                v-model="form.workstationCode"
                placeholder="例如 WS-001"
              />
            </el-form-item>
            <el-form-item label="工位名称" prop="workstationName">
              <el-input
                v-model="form.workstationName"
                placeholder="例如 靠窗工位 1"
              />
            </el-form-item>
            <el-form-item label="所属房间" prop="roomId">
              <el-select
                v-model="form.roomId"
                placeholder="搜索并选择房间"
                filterable
              >
                <el-option
                  v-for="room in rooms"
                  :key="room.id"
                  :label="`${room.roomName} (${room.roomNumber})`"
                  :value="room.id"
                />
              </el-select>
            </el-form-item>
            <el-form-item label="具体位置（选填）">
              <el-input v-model="form.location" placeholder="例如 第二排靠窗" />
            </el-form-item>
          </section>
          <section class="management-grid" v-show="step === 1">
            <el-form-item label="当前使用人（选填）">
              <el-select
                v-model="form.assignedUserId"
                placeholder="暂不分配"
                clearable
                filterable
              >
                <el-option
                  v-for="user in users"
                  :key="user.id"
                  :label="`${user.fullName || user.username} (${user.username})`"
                  :value="user.id"
                />
              </el-select>
            </el-form-item>
            <el-form-item label="归属部门（选填）">
              <el-select
                v-model="form.departmentId"
                placeholder="暂不指定"
                clearable
                filterable
              >
                <el-option
                  v-for="department in departments"
                  :key="department.id"
                  :label="department.deptName"
                  :value="department.id"
                />
              </el-select>
            </el-form-item>
            <el-form-item label="状态">
              <el-select
                v-model="workstationFormStatus"
                :disabled="!!form.assignedUserId"
              >
                <el-option label="可用" value="AVAILABLE" />
                <el-option label="已占用" value="OCCUPIED" disabled />
                <el-option label="维护中" value="MAINTENANCE" />
                <el-option label="不可用" value="UNAVAILABLE" />
              </el-select>
            </el-form-item>
            <p v-if="form.assignedUserId" class="management-help">
              已选择使用人，保存后工位将显示为已占用。
            </p>
            <el-form-item label="备注（选填）" class="management-wide">
              <el-input
                v-model="form.description"
                placeholder="补充工位使用说明"
                type="textarea"
                :rows="3"
              />
            </el-form-item>
          </section>
        </el-form>
      </template>
    </ManagementDialog>

    <ManagementDialog
      v-model="assignDialogVisible"
      title="分配工位"
      :busy="assigning"
      :error="managementError"
      :validate-step="validateAssignment"
      :summary="selectedWorkstation?.workstationName"
      :summary-detail="`${selectedWorkstation?.workstationCode || ''} · ${selectedWorkstation?.room?.roomName || ''}`"
      description="核对工位和使用人后保存分配。"
      submit-label="分配工位"
      width="640px"
      @submit="handleAssign"
    >
      <template #default="{ step }">
        <el-form label-position="top">
          <el-form-item label="使用人" required>
            <el-select
              v-model="assignUserId"
              filterable
              placeholder="搜索并选择使用人"
            >
              <el-option
                v-for="user in users"
                :key="user.id"
                :label="`${user.fullName || user.username} (${user.username})`"
                :value="user.id"
              />
            </el-select>
          </el-form-item>
        </el-form>
      </template>
    </ManagementDialog>
  </div>
</template>

<script setup>
import ManagementDialog from '@/components/ManagementDialog.vue'
const managementError = ref('')
import {
  ElAlert,
  ElButton,
  ElCard,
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
import { computed, onMounted, ref, watch } from 'vue'
import { errorText, notifyError } from '@/utils/ux'
import { useRoute } from 'vue-router'
import { ElMessage, ElMessageBox } from 'element-plus'
import { Plus } from '@element-plus/icons-vue'
import { useAuthStore } from '@/stores/auth'
import { getRooms } from '@/api/rooms'
import { getUsers } from '@/api/users'
import { getDepartments } from '@/api/departments'
import {
  getWorkstations,
  createWorkstation,
  updateWorkstation,
  deleteWorkstation,
  assignWorkstation,
  releaseWorkstation
} from '@/api/workstations'

const authStore = useAuthStore()
const role = computed(() => authStore.state.user?.role)
const canManage = computed(() =>
  ['SYSTEM_ADMIN', 'RESERVATION_MANAGER'].includes(role.value)
)

const loading = ref(false)
const route = useRoute()
const listError = ref('')
const formError = ref('')
const saving = ref(false)
const assigning = ref(false)
const formRef = ref()
const rules = {
  workstationCode: [
    {
      required: true,
      whitespace: true,
      message: '请输入工位编号',
      trigger: 'blur'
    }
  ],
  workstationName: [
    {
      required: true,
      whitespace: true,
      message: '请输入工位名称',
      trigger: 'blur'
    }
  ],
  roomId: [{ required: true, message: '请选择所属房间', trigger: 'change' }]
}
const workstations = ref([])
const rooms = ref([])
const users = ref([])
const departments = ref([])
const page = ref(1)
const size = ref(20)
const total = ref(0)
const filters = ref({
  roomId: null,
  status: route.query.status || null,
  keyword: ''
})
const applyFilters = () => {
  page.value = 1
  loadWorkstations()
}

const dialogVisible = ref(false)
const assignDialogVisible = ref(false)
const assignUserId = ref(null)
const selectedWorkstation = ref(null)
const form = ref(emptyForm())

function emptyForm() {
  return {
    id: null,
    workstationCode: '',
    workstationName: '',
    roomId: null,
    location: '',
    status: 'AVAILABLE',
    assignedUserId: null,
    departmentId: null,
    description: ''
  }
}

const statusText = (status) =>
  ({
    AVAILABLE: '可用',
    OCCUPIED: '已占用',
    MAINTENANCE: '维护中',
    UNAVAILABLE: '不可用'
  })[status] || status

const statusType = (status) =>
  ({
    AVAILABLE: 'success',
    OCCUPIED: 'primary',
    MAINTENANCE: 'warning',
    UNAVAILABLE: 'danger'
  })[status] || 'info'

const loadBaseData = async () => {
  const [roomResult, userResult, departmentResult] = await Promise.all([
    getRooms(),
    canManage.value ? getUsers() : Promise.resolve({ data: [] }),
    canManage.value ? getDepartments() : Promise.resolve({ data: [] })
  ])
  rooms.value = roomResult.data || []
  users.value = (userResult.data || []).filter((user) => user.active)
  departments.value = departmentResult.data || []
}

let workstationRequestId = 0
const loadWorkstations = async () => {
  const requestId = ++workstationRequestId
  loading.value = true
  listError.value = ''
  try {
    const result = await getWorkstations({
      roomId: filters.value.roomId || undefined,
      status: filters.value.status || undefined,
      keyword: filters.value.keyword || undefined,
      page: page.value - 1,
      size: size.value
    })
    if (requestId !== workstationRequestId) return
    workstations.value = result.data?.content || []
    total.value = result.data?.totalElements || 0
    const lastPage = Math.max(1, Math.ceil(total.value / size.value))
    if (page.value > lastPage) {
      page.value = lastPage
      return await loadWorkstations()
    }
  } catch (error) {
    if (requestId === workstationRequestId) listError.value = errorText(error)
  } finally {
    if (requestId === workstationRequestId) loading.value = false
  }
}

const resetFilters = () => {
  filters.value = { roomId: null, status: null, keyword: '' }
  page.value = 1
  loadWorkstations()
}

const showCreateDialog = () => {
  formError.value = ''
  formRef.value?.clearValidate()
  form.value = emptyForm()
  dialogVisible.value = true
}

const showEditDialog = (row) => {
  formError.value = ''
  formRef.value?.clearValidate()
  form.value = {
    id: row.id,
    workstationCode: row.workstationCode,
    workstationName: row.workstationName,
    roomId: row.room?.id || null,
    location: row.location || '',
    status: row.status,
    assignedUserId: row.assignedUser?.id || null,
    departmentId: row.department?.id || null,
    description: row.description || ''
  }
  dialogVisible.value = true
}

const toPayload = () => ({
  workstationCode: form.value.workstationCode,
  workstationName: form.value.workstationName,
  room: { id: form.value.roomId },
  location: form.value.location,
  status: form.value.status,
  assignedUser: form.value.assignedUserId
    ? { id: form.value.assignedUserId }
    : null,
  department: form.value.departmentId ? { id: form.value.departmentId } : null,
  description: form.value.description
})

const handleSave = async () => {
  if (saving.value || !(await formRef.value.validate().catch(() => false)))
    return
  if (saving.value) return
  saving.value = true
  formError.value = ''
  try {
    if (form.value.id) {
      await updateWorkstation(form.value.id, toPayload())
      ElMessage.success('工位更新成功')
    } else {
      await createWorkstation(toPayload())
      ElMessage.success('工位创建成功')
    }
    dialogVisible.value = false
    await loadWorkstations()
  } catch (error) {
    formError.value = errorText(error)
  } finally {
    saving.value = false
  }
}

const showAssignDialog = (row) => {
  selectedWorkstation.value = row
  assignUserId.value = null
  assignDialogVisible.value = true
}

const handleAssign = async () => {
  managementError.value = ''
  if (assigning.value) return
  if (!assignUserId.value) {
    ElMessage.warning('请选择使用人')
    return
  }
  assigning.value = true
  try {
    await assignWorkstation(selectedWorkstation.value.id, assignUserId.value)
    ElMessage.success('工位分配成功')
    assignDialogVisible.value = false
    await loadWorkstations()
  } catch (error) {
    managementError.value = errorText(error, '保存失败，请稍后重试')
    notifyError(error)
  } finally {
    assigning.value = false
  }
}

const handleRelease = async (row) => {
  try {
    await ElMessageBox.confirm(
      `确定释放工位“${row.workstationName}”吗？`,
      '提示',
      { type: 'warning' }
    )
    await releaseWorkstation(row.id)
    ElMessage.success('工位已释放')
    await loadWorkstations()
  } catch (error) {
    // 取消不提示
  }
}

const handleDelete = async (row) => {
  try {
    await ElMessageBox.confirm(
      `确定删除工位“${row.workstationName}”吗？`,
      '提示',
      { type: 'warning' }
    )
    await deleteWorkstation(row.id)
    ElMessage.success('工位删除成功')
    await loadWorkstations()
  } catch (error) {
    // 取消不提示
  }
}

const workstationSteps = [
  { title: '工位信息', description: '填写工位编号、名称和所在房间' },
  { title: '使用与归属', description: '设置使用人、部门和当前状态' }
]
const workstationFormStatus = computed({
  get: () =>
    form.value.assignedUserId
      ? 'OCCUPIED'
      : form.value.status === 'OCCUPIED'
        ? 'AVAILABLE'
        : form.value.status,
  set: (value) => {
    form.value.status = value
  }
})
const validateWorkstationStep = async (step) =>
  step === 0
    ? await formRef.value
        ?.validateField(['workstationCode', 'workstationName', 'roomId'])
        .catch(() => false)
    : true
const validateAssignment = () => !!assignUserId.value || '请选择使用人'

watch(
  () => [assignDialogVisible.value],
  () => {
    managementError.value = ''
  }
)

onMounted(async () => {
  await Promise.allSettled([loadBaseData(), loadWorkstations()])
})
</script>

<style scoped>
.workstation-management {
  padding: 20px;
}

.header-row,
.filter-row,
.pagination-row {
  display: flex;
  align-items: center;
  gap: 10px;
  flex-wrap: wrap;
}

.header-row {
  justify-content: space-between;
}

.header-title {
  font-weight: bold;
}

.filter-row {
  margin-bottom: 16px;
}

.pagination-row {
  justify-content: flex-end;
  margin-top: 16px;
}

.muted {
  color: #999;
}
</style>
