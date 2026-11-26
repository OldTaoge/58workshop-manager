<template>
  <div class="access-control">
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
          <span style="font-weight: bold">门禁管理</span>
          <el-button type="primary" @click="showAddDialog">
            <el-icon><Plus /></el-icon>
            <span>接入门禁设备</span>
          </el-button>
        </div>
      </template>

      <p class="door-page-intro">
        为实体门禁设备配置通行人员：关联房间接入预约与工位人员，选择部门添加日常通行人员。配置保存后，由同步服务下发到设备。
      </p>
      <div class="toolbar">
        <el-input
          v-model="keyword"
          placeholder="搜索门禁名称、编号或位置"
          clearable
          aria-label="搜索门禁"
        /><el-button :loading="loading" @click="loadAccessControls"
          >刷新列表</el-button
        >
      </div>
      <el-alert
        v-if="listError"
        :title="listError"
        type="error"
        :closable="false"
      />
      <div class="task-cards mobile-list" v-loading="loading">
        <article v-for="row in filteredDoors" :key="row.id" class="task-card">
          <h3>
            {{ row.accessName }}
            <el-tag :type="row.active ? 'success' : 'info'">{{
              row.active ? '允许同步' : '暂停同步'
            }}</el-tag>
          </h3>
          <p>{{ row.accessCode }} · {{ row.location }}</p>
          <p>同步：{{ syncLabel(row) }}</p>
          <div class="card-actions">
            <el-button @click="openDetails(row)">详情与设置</el-button
            ><el-button
              type="primary"
              :disabled="
                !row.active ||
                !row.ipAddress ||
                syncingIds.includes(row.id) ||
                row.needSync
              "
              @click="handleTriggerSync(row)"
              >同步</el-button
            >
          </div>
        </article>
      </div>
      <el-table
        class="desktop-list"
        :data="filteredDoors"
        border
        stripe
        v-loading="loading"
        style="width: 100%"
      >
        <el-table-column prop="accessName" label="门禁名称" min-width="160" />
        <el-table-column prop="accessCode" label="编号" width="120" />
        <el-table-column prop="location" label="位置" min-width="150" />
        <el-table-column label="设备同步" width="105"
          ><template #default="{ row }"
            ><el-tag :type="row.active ? 'success' : 'info'">{{
              row.active ? '允许同步' : '暂停同步'
            }}</el-tag></template
          ></el-table-column
        >
        <el-table-column label="同步状态" min-width="160"
          ><template #default="{ row }"
            ><el-tag
              :type="syncSummaries[row.id]?.failed ? 'danger' : 'info'"
              >{{ syncLabel(row) }}</el-tag
            >
            <p class="help-text" v-if="row.lastSyncTime">
              上次同步 {{ formatTime(row.lastSyncTime) }}
            </p></template
          ></el-table-column
        >
        <el-table-column label="操作" width="220" fixed="right"
          ><template #default="{ row }"
            ><el-button size="small" @click="openDetails(row)"
              >详情与设置</el-button
            ><el-button
              size="small"
              type="primary"
              :loading="syncingIds.includes(row.id)"
              :disabled="!row.active || !row.ipAddress || row.needSync"
              @click="handleTriggerSync(row)"
              >同步</el-button
            ></template
          ></el-table-column
        >
      </el-table>
    </el-card>

    <el-drawer v-model="detailsVisible" title="门禁详情与同步结果" size="75%">
      <template v-if="selectedAccessControl">
        <h3>{{ selectedAccessControl.accessName }}</h3>
        <p class="help-text">
          {{ selectedAccessControl.location }} ·
          {{ selectedAccessControl.ipAddress || '未配置IP' }}
        </p>
        <div class="toolbar">
          <el-button @click="handleEdit(selectedAccessControl)"
            >编辑信息</el-button
          ><el-button @click="handleSetRooms(selectedAccessControl)"
            >关联房间</el-button
          ><el-button @click="handleSetDepartments(selectedAccessControl)"
            >部门通行</el-button
          ><DoorPeople
            :control="selectedAccessControl"
            @changed="reloadDoorAuthorization"
          /><el-button
            type="danger"
            @click="handleDelete(selectedAccessControl)"
            >删除门禁</el-button
          >
        </div>
        <el-descriptions :column="1" border
          ><el-descriptions-item label="关联房间">{{
            (selectedAccessControl.rooms || [])
              .map((r) => r.roomName)
              .join('、') || '无'
          }}</el-descriptions-item
          ><el-descriptions-item label="日常通行部门">{{
            (selectedAccessControl.allowedDepartments || [])
              .map((d) => d.deptName)
              .join('、') || '无'
          }}</el-descriptions-item
          ><el-descriptions-item label="同步状态">{{
            syncLabel(selectedAccessControl)
          }}</el-descriptions-item></el-descriptions
        >
        <p class="help-text">
          关联房间接入预约与工位通行；部门通行覆盖所选部门及启用的下级部门。多个来源合并授权，同一个人只同步一次。
        </p>
        <div class="toolbar" style="margin-top: 16px">
          <el-button :loading="detailLoading" @click="refreshDetails"
            >刷新结果</el-button
          ><el-button
            type="primary"
            :loading="syncingIds.includes(selectedAccessControl.id)"
            :disabled="
              !selectedAccessControl.active ||
              !selectedAccessControl.ipAddress ||
              selectedAccessControl.needSync
            "
            @click="handleTriggerSync(selectedAccessControl)"
            >提交同步任务</el-button
          >
        </div>
        <p class="help-text">
          任务提交后会短时自动刷新。超过90秒仍未完成，请手动刷新或检查设备连接；关闭详情后停止自动刷新。
        </p>
        <el-alert
          v-if="detailError"
          :title="detailError"
          type="error"
          :closable="false"
        />
        <p v-if="syncSummaries[selectedAccessControl.id]" class="help-text">
          成功 {{ syncSummaries[selectedAccessControl.id].success }} · 待处理
          {{
            syncSummaries[selectedAccessControl.id].pending +
            syncSummaries[selectedAccessControl.id].syncing +
            syncSummaries[selectedAccessControl.id].removed
          }}
          · 失败 {{ syncSummaries[selectedAccessControl.id].failed }}
        </p>
        <el-table :data="detailRecords" v-loading="detailLoading" border
          ><el-table-column
            prop="fullName"
            label="用户"
            min-width="120" /><el-table-column label="结果" width="120"
            ><template #default="{ row }"
              ><el-tag :type="getSyncStatusType(row.syncStatus)">{{
                getSyncStatusText(row.syncStatus)
              }}</el-tag></template
            ></el-table-column
          ><el-table-column
            prop="errorMessage"
            label="失败原因"
            min-width="200" /><el-table-column
            prop="retryCount"
            label="重试次数"
            width="90"
        /></el-table>
      </template>
    </el-drawer>

    <!-- 创建设备时一并配置通行规则；编辑基础信息保留单步。 -->
    <ManagementDialog
      class="door-setup-dialog"
      v-model="dialogVisible"
      :title="form.id ? '编辑设备信息' : '接入门禁设备'"
      :steps="form.id ? [] : creationSteps"
      :busy="actionSaving"
      :error="managementError || sourcesError"
      :validate-step="validateAccessControl"
      :summary="form.accessName || '新的门禁设备'"
      :summary-detail="`${form.accessCode || '待填写管理编号'} · ${form.location || '未填写安装位置'}`"
      :footer-hint="
        form.id
          ? '保存设备资料，通行规则在详情中调整'
          : '最后一步确认后，设备与通行规则一起保存'
      "
      description="修改设备资料；允许同步表示参与人员下发，不代表设备已经连接成功。"
      :submit-label="form.id ? '保存设备信息' : '确认创建设备'"
      @submit="handleSave"
    >
      <template #default="{ step }">
        <el-form
          v-if="step === 0"
          :model="form"
          label-position="top"
          @submit.prevent
        >
          <p v-if="!form.id" class="door-step-intro">
            将已有的实体门禁录入工坊系统。先给设备起一个容易辨认的名字，再填写连接信息。
          </p>
          <section class="management-grid">
            <el-form-item label="设备名称" required>
              <el-input
                v-model="form.accessName"
                maxlength="100"
                placeholder="例如 工坊正门"
              />
            </el-form-item>
            <el-form-item label="安装位置（选填）">
              <el-input
                v-model="form.location"
                maxlength="100"
                placeholder="例如 创新楼一层东侧入口"
              />
            </el-form-item>
            <el-form-item label="设备 IP 地址（选填）">
              <el-input
                v-model="form.ipAddress"
                maxlength="50"
                placeholder="例如 192.168.1.100"
              />
              <p class="management-help">
                填写同步服务能够访问的设备地址。暂时不知道可留空，稍后补充。
              </p>
            </el-form-item>
            <el-form-item label="管理编号" required>
              <el-input
                v-model="form.accessCode"
                maxlength="50"
                placeholder="例如 AC-001"
              />
              <p class="management-help">
                在本系统中唯一，可自行命名，无需填写设备序列号。
              </p>
            </el-form-item>
            <el-form-item
              v-if="form.id"
              label="参与设备同步"
              class="management-wide"
            >
              <el-switch
                v-model="form.active"
                active-text="允许同步"
                inactive-text="暂停同步"
              />
              <p class="management-help">
                暂停后不再下发人员；设备中已经保存的权限不会因此自动清除。
              </p>
            </el-form-item>
            <el-form-item label="备注（选填）" class="management-wide">
              <el-input
                v-model="form.description"
                maxlength="500"
                placeholder="例如 日常出入使用，位于前台旁"
                type="textarea"
                :rows="2"
              />
            </el-form-item>
          </section>
        </el-form>
        <section
          v-else-if="step === 1"
          class="door-rules"
          v-loading="sourcesLoading"
        >
          <p class="door-step-intro">
            选择这扇门服务哪些房间，以及哪些部门的成员可以日常通行。两类规则可同时使用，也可暂时留空。
          </p>
          <div v-if="sourcesError" class="door-source-error">
            <el-button
              :loading="sourcesLoading"
              @click="loadConfigurationOptions"
              >重新加载房间与部门</el-button
            >
          </div>
          <template v-else-if="!sourcesLoading">
            <section class="door-rule-section">
              <h3>
                关联房间 <span>已选 {{ form.roomIds.length }} 个</span>
              </h3>
              <p>
                接入这些房间的预约与工位人员。关联房间本身不会授权所有用户。
              </p>
              <ul class="door-rule-notes">
                <li>
                  预约进入使用中后，预约人及共同预约人获得临时权限，结束后移除。
                </li>
                <li>房间内工位当前分配的使用人获得工位通行权限。</li>
              </ul>
              <ResourcePicker
                v-model="form.roomIds"
                :original-ids="[]"
                :options="roomOptions"
              />
            </section>
            <section class="door-rule-section">
              <h3>
                日常通行部门
                <span>已选 {{ form.departmentIds.length }} 个</span>
              </h3>
              <p>
                所选部门及其启用的下级部门中，启用的账号可通行，无需预约。停用的部门不可新增选择。
              </p>
              <ResourcePicker
                v-model="form.departmentIds"
                :original-ids="[]"
                :options="departmentOptions"
              />
            </section>
            <p class="management-help">
              同一人有多个授权来源时合并通行；移除一个来源后，其他有效来源仍会保留。
            </p>
          </template>
        </section>
        <section v-else class="door-review">
          <h3>核对这扇门的配置</h3>
          <dl class="door-review-list">
            <div>
              <dt>安装位置</dt>
              <dd>{{ form.location.trim() || '未填写' }}</dd>
            </div>
            <div>
              <dt>设备 IP</dt>
              <dd>{{ form.ipAddress.trim() || '暂未填写，补充后才能同步' }}</dd>
            </div>
            <div>
              <dt>关联房间</dt>
              <dd>{{ selectedRoomNames || '暂不关联，之后可在详情中设置' }}</dd>
            </div>
            <div>
              <dt>日常通行部门</dt>
              <dd>
                {{ selectedDepartmentNames || '暂不授权，之后可在详情中设置' }}
              </dd>
            </div>
            <div v-if="form.description.trim()">
              <dt>备注</dt>
              <dd>{{ form.description.trim() }}</dd>
            </div>
          </dl>
          <el-form label-position="top" @submit.prevent>
            <el-form-item label="参与设备同步">
              <el-switch
                v-model="form.active"
                active-text="允许同步"
                inactive-text="暂不启用"
              />
            </el-form-item>
          </el-form>
          <el-alert
            :title="creationSyncHint"
            type="info"
            :closable="false"
            show-icon
          />
          <p
            v-if="!form.roomIds.length && !form.departmentIds.length"
            class="management-help"
          >
            当前未配置任何通行来源。创建设备不会自动让所有人获得权限。
          </p>
        </section>
      </template>
    </ManagementDialog>

    <!-- 设置房间对话框 -->
    <ManagementDialog
      v-model="roomsDialogVisible"
      title="关联房间"
      :busy="actionSaving"
      :error="managementError || sourcesError"
      :validate-step="validateSources"
      :summary="selectedAccessControl?.accessName"
      :summary-detail="`已选 ${selectedRoomIds.length} 个房间`"
      description="关联房间接入预约和工位人员：预约进入使用中后授予临时权限，结束后移除；工位当前使用人获得通行权限。关联房间不会授权所有用户。"
      submit-label="保存设置"
      @submit="handleSaveRooms"
    >
      <template #default="{ step }">
        <el-button v-if="sourcesError" @click="loadConfigurationOptions"
          >重新加载</el-button
        >
        <ResourcePicker
          v-if="!sourcesLoading && !sourcesError"
          v-model="selectedRoomIds"
          :options="roomOptions"
        />
      </template>
    </ManagementDialog>

    <!-- 设置部门对话框 -->
    <ManagementDialog
      v-model="departmentsDialogVisible"
      title="设置日常通行部门"
      :busy="actionSaving"
      :error="managementError || sourcesError"
      :validate-step="validateSources"
      :summary="selectedAccessControl?.accessName"
      :summary-detail="`已选 ${selectedDepartmentIds.length} 个部门`"
      description="所选部门及其启用的下级部门中，启用账号可日常通行，无需预约。移除部门后，其他有效的预约或工位权限仍会保留。"
      submit-label="保存设置"
      @submit="handleSaveDepartments"
    >
      <template #default="{ step }">
        <el-button v-if="sourcesError" @click="loadConfigurationOptions"
          >重新加载</el-button
        >
        <ResourcePicker
          v-if="!sourcesLoading && !sourcesError"
          v-model="selectedDepartmentIds"
          :options="departmentOptions"
        />
      </template>
    </ManagementDialog>
  </div>
</template>

<script setup>
import ManagementDialog from '@/components/ManagementDialog.vue'
import DoorPeople from '@/components/DoorPeople.vue'
const managementError = ref('')
import {
  ElAlert,
  ElButton,
  ElCard,
  ElDescriptions,
  ElDescriptionsItem,
  ElDialog,
  ElDrawer,
  ElForm,
  ElFormItem,
  ElIcon,
  ElInput,
  ElSwitch,
  ElTable,
  ElTableColumn,
  ElTag
} from 'element-plus'
import { useSingleFlight } from '@/composables/useSingleFlight'
const { busy: actionSaving, guard: guardAction } = useSingleFlight()
import { notifyError } from '@/utils/ux'
import ResourcePicker from '@/components/ResourcePicker.vue'
import { ref, onMounted, onBeforeUnmount, computed, watch } from 'vue'
import { errorText } from '@/utils/ux'
import { ElMessage, ElMessageBox } from 'element-plus'
import { Plus } from '@element-plus/icons-vue'
import {
  getAccessControls,
  createAccessControl,
  updateAccessControl,
  deleteAccessControl,
  setAccessControlRooms,
  setAccessControlDepartments,
  triggerDoorSync,
  getDoorSyncRecords,
  getDoorSyncStatus
} from '@/api/accessControls'
import { getRooms } from '@/api/rooms'
import { getDepartmentTree } from '@/api/departments'

const accessControlList = ref([])
const keyword = ref('')
const listError = ref('')
const filteredDoors = computed(() =>
  accessControlList.value.filter((r) =>
    `${r.accessName} ${r.accessCode} ${r.location}`
      .toLowerCase()
      .includes(keyword.value.trim().toLowerCase())
  )
)
const detailsVisible = ref(false)
const detailLoading = ref(false)
const detailError = ref('')
const detailRecords = ref([])
const syncSummaries = ref({})
let pollTimer
let pollDeadline = 0
let detailVersion = 0
let disposed = false
const syncLabel = (row) => {
  const state = syncSummaries.value[row.id]
  if (!row.active) return row.needSync ? '暂停同步，配置已保存' : '暂停同步'
  if (!row.ipAddress) return '待填写设备 IP'
  if (row.authorizationDirty) return '配置已保存，等待下发'
  if (row.needSync) return '已提交 / 待同步'
  if (!row.lastSyncTime && !state?.total) return '尚未同步'
  if (!state) return '结果未读取'
  if (state.pending + state.syncing + state.removed > 0) return '处理中'
  if (state.failed > 0) return state.success > 0 ? '部分失败' : '同步失败'
  return state.total > 0 ? '已同步' : '无待处理用户'
}
const stopPolling = () => {
  clearTimeout(pollTimer)
  detailVersion++
  detailLoading.value = false
}
const refreshDetails = async () => {
  clearTimeout(pollTimer)
  if (
    !detailsVisible.value ||
    !selectedAccessControl.value ||
    detailLoading.value
  )
    return
  const version = ++detailVersion
  const id = selectedAccessControl.value.id
  detailLoading.value = true
  detailError.value = ''
  try {
    const [summary, records, doors] = await Promise.all([
      getDoorSyncStatus(id),
      getDoorSyncRecords(id),
      getAccessControls()
    ])
    if (disposed || version !== detailVersion) return
    syncSummaries.value[id] = summary.data
    detailRecords.value = records.data || []
    accessControlList.value = doors.data || []
    selectedAccessControl.value =
      accessControlList.value.find((row) => row.id === id) ||
      selectedAccessControl.value
    const state = summary.data
    if (
      detailsVisible.value &&
      Date.now() < pollDeadline &&
      (selectedAccessControl.value.needSync ||
        state.pending + state.syncing + state.removed > 0)
    )
      pollTimer = setTimeout(refreshDetails, 3000)
  } catch (error) {
    if (version === detailVersion)
      detailError.value = errorText(error, '同步结果加载失败，请手动刷新')
  } finally {
    if (version === detailVersion) detailLoading.value = false
  }
}
const openDetails = (row) => {
  stopPolling()
  detailLoading.value = false
  selectedAccessControl.value = row
  detailRecords.value = []
  detailsVisible.value = true
  pollDeadline = Date.now() + 90000
  refreshDetails()
}
watch(detailsVisible, (value) => {
  if (!value) {
    stopPolling()
    detailLoading.value = false
  }
})
onBeforeUnmount(() => {
  disposed = true
  stopPolling()
})
const rooms = ref([])
const departments = ref([])
const sourcesLoading = ref(false)
const sourcesError = ref('')
const loading = ref(false)
const dialogVisible = ref(false)
const roomsDialogVisible = ref(false)
const departmentsDialogVisible = ref(false)

const selectedAccessControl = ref(null)
const selectedRoomIds = ref([])
const selectedDepartmentIds = ref([])
const syncingIds = ref([]) // 正在同步的门禁ID列表

const emptyForm = () => ({
  id: null,
  accessCode: '',
  accessName: '',
  location: '',
  ipAddress: '',
  description: '',
  active: true,
  roomIds: [],
  departmentIds: []
})
const form = ref(emptyForm())
const creationSteps = [
  { title: '设备信息', description: '这是什么设备' },
  { title: '通行规则', description: '谁可以通过这扇门' },
  { title: '核对创建', description: '确认配置与同步方式' }
]
const roomOptions = computed(() =>
  rooms.value.map((room) => ({
    id: room.id,
    label: `${room.roomName}（${room.roomNumber}）`
  }))
)
const departmentOptions = computed(() =>
  departments.value.map((department) => ({
    id: department.id,
    label: `${department.pickerLabel}${department.effectiveActive ? '' : '（已停用）'}`,
    disabled:
      !department.effectiveActive &&
      !(
        departmentsDialogVisible.value &&
        selectedDepartmentIds.value.includes(department.id)
      )
  }))
)
const selectedRoomNames = computed(() =>
  roomOptions.value
    .filter((option) => form.value.roomIds.includes(option.id))
    .map((option) => option.label)
    .join('、')
)
const selectedDepartmentNames = computed(() =>
  departmentOptions.value
    .filter((option) => form.value.departmentIds.includes(option.id))
    .map((option) => option.label)
    .join('、')
)
const creationSyncHint = computed(() => {
  if (!form.value.active)
    return '创建后先保存配置，暂不下发人员。之后可在设备详情中允许同步。'
  if (!form.value.ipAddress.trim())
    return '创建后先保存配置；补充设备 IP 并允许同步后，才会下发通行人员。'
  return '创建后自动排队下发通行人员。保存成功不代表设备已连接，实际结果请在设备详情中查看。'
})

const loadAccessControls = async () => {
  listError.value = ''
  try {
    loading.value = true
    const res = await getAccessControls()
    accessControlList.value = res.data || []
    if (selectedAccessControl.value) {
      selectedAccessControl.value =
        accessControlList.value.find(
          (row) => row.id === selectedAccessControl.value.id
        ) || selectedAccessControl.value
    }
    return true
  } catch (error) {
    listError.value = errorText(error, '加载门禁列表失败')
    return false
  } finally {
    loading.value = false
  }
}

const loadConfigurationOptions = async () => {
  if (sourcesLoading.value) return
  sourcesLoading.value = true
  sourcesError.value = ''
  try {
    const [roomResult, departmentResult] = await Promise.all([
      getRooms(),
      getDepartmentTree()
    ])
    // 将树形结构扁平化
    const flatten = (nodes, parent = '', parentActive = true) => {
      let result = []
      nodes.forEach((node) => {
        const pickerLabel = parent
          ? `${parent} / ${node.deptName}`
          : node.deptName
        const effectiveActive = parentActive && node.active
        result.push({ ...node, pickerLabel, effectiveActive })
        if (node.childDepartments && node.childDepartments.length > 0) {
          result = result.concat(
            flatten(node.childDepartments, pickerLabel, effectiveActive)
          )
        }
      })
      return result
    }
    rooms.value = roomResult.data || []
    departments.value = flatten(departmentResult.data || [])
  } catch (error) {
    sourcesError.value = errorText(
      error,
      '房间与部门加载失败，请重试后配置通行规则'
    )
  } finally {
    sourcesLoading.value = false
  }
}

const showAddDialog = () => {
  form.value = emptyForm()
  managementError.value = ''
  dialogVisible.value = true
  loadConfigurationOptions()
}

const handleEdit = (row) => {
  stopPolling()
  sourcesError.value = ''
  form.value = { ...emptyForm(), ...row }
  dialogVisible.value = true
}

const handleSave = guardAction(async () => {
  managementError.value = ''
  if (!form.value.accessCode.trim() || !form.value.accessName.trim()) {
    ElMessage.warning('请填写门禁编号和名称')
    return
  }
  try {
    const fields = Object.fromEntries(
      ['accessName', 'accessCode', 'location', 'ipAddress', 'description'].map(
        (key) => [key, (form.value[key] || '').trim()]
      )
    )
    fields.active = form.value.active
    let saved
    const creating = !form.value.id
    if (!creating) {
      saved = await updateAccessControl(form.value.id, fields)
    } else {
      saved = await createAccessControl({
        ...fields,
        roomIds: [...form.value.roomIds],
        departmentIds: [...form.value.departmentIds]
      })
    }
    dialogVisible.value = false
    ElMessage.success(
      creating
        ? '设备和通行规则已保存，可在详情中查看同步结果'
        : '设备信息已保存'
    )
    const refreshed = await loadAccessControls()
    if (!refreshed) ElMessage.warning('配置已保存，但列表刷新失败，请手动刷新')
    if (saved.data?.id)
      openDetails(
        accessControlList.value.find((row) => row.id === saved.data.id) ||
          saved.data
      )
  } catch (error) {
    managementError.value = errorText(error, '保存失败，请稍后重试')
    notifyError(error, '操作失败')
  }
})

const handleDelete = async (row) => {
  try {
    await ElMessageBox.confirm('确定要删除此门禁吗？', '提示', {
      type: 'warning'
    })
    await deleteAccessControl(row.id)
    ElMessage.success('删除成功')
    detailsVisible.value = false
    loadAccessControls()
  } catch (error) {
    if (error !== 'cancel') {
      notifyError(error, '删除失败')
    }
  }
}

const handleSetRooms = (row) => {
  stopPolling()
  selectedAccessControl.value = row
  selectedRoomIds.value = (row.rooms || []).map((room) => room.id)
  roomsDialogVisible.value = true
  loadConfigurationOptions()
}

const handleSaveRooms = guardAction(async () => {
  managementError.value = ''
  try {
    await setAccessControlRooms(
      selectedAccessControl.value.id,
      selectedRoomIds.value
    )
    ElMessage.success('房间规则已保存，实际下发结果请查看设备详情')
    roomsDialogVisible.value = false
    await loadAccessControls()
    if (detailsVisible.value) openDetails(selectedAccessControl.value)
  } catch (error) {
    managementError.value = errorText(error, '保存失败，请稍后重试')
    notifyError(error, '操作失败')
  }
})

const handleSetDepartments = (row) => {
  stopPolling()
  selectedAccessControl.value = row
  selectedDepartmentIds.value = (row.allowedDepartments || []).map(
    (dept) => dept.id
  )
  departmentsDialogVisible.value = true
  loadConfigurationOptions()
}

const handleSaveDepartments = guardAction(async () => {
  managementError.value = ''
  try {
    await setAccessControlDepartments(
      selectedAccessControl.value.id,
      selectedDepartmentIds.value
    )
    ElMessage.success('部门通行规则已保存，实际下发结果请查看设备详情')
    departmentsDialogVisible.value = false
    await loadAccessControls()
    if (detailsVisible.value) openDetails(selectedAccessControl.value)
  } catch (error) {
    managementError.value = errorText(error, '保存失败，请稍后重试')
    notifyError(error, '操作失败')
  }
})

const reloadDoorAuthorization = async () => {
  await loadAccessControls()
  if (detailsVisible.value) openDetails(selectedAccessControl.value)
}

const getSyncStatusText = (status) => {
  const statusMap = {
    PENDING: '待同步',
    SYNCING: '同步中',
    SUCCESS: '已同步',
    FAILED: '同步失败',
    REMOVED: '待移除'
  }
  return statusMap[status] || status
}

const getSyncStatusType = (status) => {
  const typeMap = {
    PENDING: 'warning',
    SYNCING: 'info',
    SUCCESS: 'success',
    FAILED: 'danger',
    REMOVED: 'info'
  }
  return typeMap[status] || 'info'
}

const handleTriggerSync = async (row) => {
  if (syncingIds.value.includes(row.id) || row.needSync) return
  if (!row.ipAddress) {
    ElMessage.warning('请先配置门禁设备的IP地址')
    return
  }

  if (!row.active) {
    ElMessage.warning('门禁设备已停用，无法同步')
    return
  }

  try {
    syncingIds.value.push(row.id)
    await triggerDoorSync(row.id)
    ElMessage.success('同步任务已提交，可在详情中查看结果')
    // The request only queues work; completion comes from subsequent status reads.
    await loadAccessControls()
    openDetails(accessControlList.value.find((r) => r.id === row.id) || row)
  } catch (error) {
    notifyError(error, '触发同步失败')
  } finally {
    syncingIds.value = syncingIds.value.filter((id) => id !== row.id)
  }
}

const formatTime = (timeStr) => {
  if (!timeStr) return ''
  try {
    // Spring serializes LocalDateTime without an offset. Production runs in
    // UTC, while the application displays China Standard Time (UTC+08:00).
    // Treat this specific backend field as Asia/Shanghai to avoid an 8-hour
    // relative-time drift.
    const normalized =
      typeof timeStr === 'string' &&
      /^\d{4}-\d{2}-\d{2}T\d{2}:\d{2}:\d{2}(?:\.\d+)?$/.test(timeStr)
        ? `${timeStr}+08:00`
        : timeStr
    const date = new Date(normalized)
    const now = new Date()
    const diff = now - date
    const minutes = Math.floor(diff / 60000)
    const hours = Math.floor(minutes / 60)
    const days = Math.floor(hours / 24)

    if (days > 0) {
      return `${days}天前`
    } else if (hours > 0) {
      return `${hours}小时前`
    } else if (minutes > 0) {
      return `${minutes}分钟前`
    } else {
      return '刚刚'
    }
  } catch (e) {
    return timeStr
  }
}

const validateSources = () =>
  sourcesLoading.value
    ? '正在加载房间与部门，请稍候'
    : sourcesError.value || true
const validateAccessControl = (step) => {
  if (step === 0)
    return form.value.accessCode?.trim() && form.value.accessName?.trim()
      ? true
      : '请填写设备名称和管理编号'
  if (step === 1 && !form.value.id) return validateSources()
  return true
}

watch(
  form,
  () => {
    managementError.value = ''
  },
  { deep: true }
)

watch(
  () => [
    dialogVisible.value,
    roomsDialogVisible.value,
    departmentsDialogVisible.value
  ],
  () => {
    managementError.value = ''
  }
)

onMounted(() => {
  loadAccessControls()
})
</script>

<style scoped>
.access-control {
  padding: 20px;
}
.door-page-intro {
  margin: 0 0 20px;
  max-width: 850px;
  color: #64748b;
  font-size: 13px;
  line-height: 1.8;
}
.door-step-intro {
  margin: 0 0 22px;
  color: #64748b;
  line-height: 1.8;
  font-size: 13px;
}
.door-rule-section + .door-rule-section {
  margin-top: 24px;
  padding-top: 22px;
  border-top: 1px solid #e7edf5;
}
.door-rule-section h3,
.door-review h3 {
  margin: 0 0 10px;
  color: #34465e;
  font-size: 15px;
}
.door-rule-section h3 span {
  color: #3377d0;
  font-size: 12px;
  font-weight: 400;
  margin-left: 10px;
}
.door-rule-section > p,
.door-rule-notes {
  margin: 8px 0 14px;
  font-size: 12px;
  color: #64748b;
  line-height: 1.8;
}
.door-rule-notes {
  padding-left: 20px;
}
.door-source-error {
  display: grid;
  gap: 14px;
}
.door-review-list {
  margin: 16px 0 24px;
}
.door-review-list > div {
  display: grid;
  grid-template-columns: 110px minmax(0, 1fr);
  gap: 16px;
  padding: 12px 0;
  border-bottom: 1px solid #edf0f4;
  font-size: 13px;
  line-height: 1.7;
}
.door-review-list dt {
  color: #7b8797;
}
.door-review-list dd {
  margin: 0;
  color: #34465e;
  overflow-wrap: anywhere;
}
@media (max-width: 767px) {
  .access-control {
    padding: 12px;
  }
  .door-review-list > div {
    grid-template-columns: minmax(0, 1fr);
    gap: 4px;
  }
}
@media (max-width: 480px) {
  :global(.door-setup-dialog .management-steps) {
    gap: 6px;
  }
  :global(.door-setup-dialog .management-steps button) {
    gap: 5px;
  }
  :global(.door-setup-dialog .management-steps button > span) {
    width: 22px;
    height: 22px;
  }
  :global(.door-setup-dialog .management-steps button > div) {
    font-size: 12px;
    white-space: nowrap;
  }
  :global(.door-setup-dialog .management-connector) {
    min-width: 2px;
    max-width: 12px;
  }
}
</style>
