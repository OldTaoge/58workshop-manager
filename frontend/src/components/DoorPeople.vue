<template>
  <span class="door-people-actions">
    <el-button @click="open('effective')">通行人员与依据</el-button>
  </span>
  <el-dialog
    v-model="visible"
    :fullscreen="mobile"
    top="5vh"
    :title="`${contextName} · 人员与授权依据`"
    width="900px"
    class="door-people-dialog"
    :close-on-click-modal="false"
    :close-on-press-escape="!busy"
    :show-close="!busy"
  >
    <el-alert
      title="人员按有效来源合并；撤销一条依据后，其余有效依据继续保留。系统授权与设备下发结果分别展示。"
      type="info"
      :closable="false"
    />
    <el-alert
      v-if="loadError"
      :title="loadError"
      type="error"
      :closable="false"
    />
    <div class="toolbar">
      <el-button :loading="loading" :disabled="busy" @click="load"
        >刷新人员与结果</el-button
      ><el-button
        type="primary"
        :disabled="busy || loading"
        @click="prepareGrant"
        >新增个人授权</el-button
      >
    </div>
    <div v-loading="loading" :inert="busy || loading ? '' : undefined">
      <el-tabs v-model="tab">
        <el-tab-pane :label="`有效人员 ${people.length}`" name="effective">
          <el-empty
            v-if="!people.length && !loadError && !loading"
            description="当前没有有效通行人员"
            :image-size="65"
          />
          <article
            v-for="person in people"
            :key="person.id"
            class="door-person-card"
          >
            <div class="door-person-heading">
              <strong>{{ person.fullName || person.username }}</strong
              ><span>{{ person.username }} · 人员编号 {{ person.id }}</span
              ><el-tag size="small">{{ delivery(person.id) }}</el-tag>
            </div>
            <p class="help-text">{{ authorizationTypes(person) }}</p>
            <ul class="door-source-list">
              <li
                v-for="(source, index) in person.authorizationDetails"
                :key="index"
              >
                <strong>{{ source.label }}</strong
                ><span
                  >{{ sourcePeriod(source)
                  }}{{
                    source.participantRole ? ` · ${source.participantRole}` : ''
                  }}</span
                ><small v-if="source.reason">{{ source.reason }}</small>
              </li>
            </ul>
          </article>
        </el-tab-pane>
        <el-tab-pane :label="`个人授权 ${personal.length}`" name="personal">
          <el-empty
            v-if="!personal.length && !loadError && !loading"
            description="没有独立个人授权"
            :image-size="65"
          />
          <article
            v-for="grant in personal"
            :key="grant.id"
            class="door-person-card"
          >
            <div class="door-person-heading">
              <strong>{{ grant.fullName || grant.username }}</strong
              ><el-tag size="small">{{ grant.state }}</el-tag>
            </div>
            <p>{{ sourcePeriod({ ...grant, type: 'PERSONAL' }) }}</p>
            <p class="help-text">
              {{ grant.reason }} · 授权记录 #{{ grant.id }}
            </p>
            <el-button type="danger" plain size="small" @click="revoke(grant)"
              >撤销这一条授权</el-button
            >
          </article>
        </el-tab-pane>
        <el-tab-pane :label="`待移除 ${removals.length}`" name="removals">
          <p class="help-text">
            只展示已生成的移除任务。业务关系刚改变时，待重算任务由同步服务生成；失败会保留并重试。
          </p>
          <el-empty
            v-if="!removals.length && !loadError && !loading"
            description="没有待移除任务"
            :image-size="65"
          />
          <article
            v-for="record in removals"
            :key="record.id"
            class="door-person-card"
          >
            <strong>{{ record.fullName || record.username }}</strong>
            <p>系统已无有效来源，等待设备确认移除</p>
            <p v-if="record.errorMessage" class="door-error">
              {{ record.errorMessage }}
            </p>
          </article>
        </el-tab-pane>
      </el-tabs>
    </div>
    <template #footer
      ><el-button :disabled="busy" @click="visible = false"
        >关闭</el-button
      ></template
    >
  </el-dialog>
  <ManagementDialog
    v-model="grantVisible"
    title="新增个人授权"
    :summary="contextName"
    :busy="busy"
    :error="grantError"
    :validate-step="validateGrant"
    :description="'个人授权独立保存，预约结束不会删除它。请选择有效期并填写原因。'"
    submit-label="保存个人授权"
    @submit="saveGrant"
  >
    <el-form label-position="top" @submit.prevent>
      <el-form-item label="授权人员" required
        ><el-select
          v-model="selectedUserId"
          filterable
          placeholder="搜索姓名或用户名"
          :loading="usersLoading"
          ><el-option
            v-for="user in candidates"
            :key="user.id"
            :value="user.id"
            :label="`${user.fullName || user.username}（${user.username}）`"
            :disabled="!user.active" /></el-select
      ></el-form-item>
      <el-form-item label="授权开始时间（留空则立即开始）"
        ><el-date-picker
          v-model="validFrom"
          type="datetime"
          value-format="YYYY-MM-DDTHH:mm:ss"
          placeholder="立即开始"
          popper-class="management-date-picker"
      /></el-form-item>
      <el-form-item label="有效期" required
        ><el-radio-group v-model="duration"
          ><el-radio value="limited" label="limited">指定结束时间</el-radio
          ><el-radio value="indefinite" label="indefinite"
            >长期，直到撤销</el-radio
          ></el-radio-group
        ></el-form-item
      >
      <el-form-item v-if="duration === 'limited'" label="授权结束时间" required
        ><el-date-picker
          v-model="validUntil"
          type="datetime"
          value-format="YYYY-MM-DDTHH:mm:ss"
          placeholder="选择结束时间"
          popper-class="management-date-picker"
      /></el-form-item>
      <el-form-item label="授权原因" required
        ><el-input
          v-model="reason"
          type="textarea"
          maxlength="500"
          :rows="3"
          placeholder="例如 日常值班需要通行"
      /></el-form-item>
    </el-form>
  </ManagementDialog>
</template>

<script setup>
import { computed, onBeforeUnmount, onMounted, ref, watch } from 'vue'
import {
  ElAlert,
  ElButton,
  ElDatePicker,
  ElDialog,
  ElEmpty,
  ElForm,
  ElFormItem,
  ElInput,
  ElMessage,
  ElMessageBox,
  ElOption,
  ElRadio,
  ElRadioGroup,
  ElSelect,
  ElTabs,
  ElTabPane,
  ElTag
} from 'element-plus'
import ManagementDialog from './ManagementDialog.vue'
import { useSingleFlight } from '@/composables/useSingleFlight'
import { authorizationTypes, sourcePeriod } from '@/utils/doorAuthorization'
import { errorText } from '@/utils/ux'
import { getUsers } from '@/api/users'
import {
  getAccessControlAllowedUsers,
  getDoorSyncRecords,
  getPersonalDoorGrants,
  createPersonalDoorGrant,
  revokePersonalDoorGrant
} from '@/api/accessControls'
const props = defineProps({ control: Object })
const emit = defineEmits(['changed'])
const mobile = ref(window.innerWidth < 768)
const resize = () => {
  mobile.value = window.innerWidth < 768
}
onMounted(() => window.addEventListener('resize', resize))
const { busy, guard } = useSingleFlight()
const visible = ref(false),
  tab = ref('effective'),
  loading = ref(false),
  loadError = ref('')
const people = ref([]),
  records = ref([]),
  personal = ref([])
const contextId = ref(null),
  contextName = ref(''),
  grantVisible = ref(false),
  grantError = ref('')
const candidates = ref([]),
  usersLoading = ref(false),
  selectedUserId = ref(null)
const duration = ref('limited'),
  validFrom = ref(null),
  validUntil = ref(null),
  reason = ref('')
let version = 0,
  disposed = false
const removals = computed(() =>
  records.value.filter((record) => record.syncStatus === 'REMOVED')
)
const delivery = (id) => {
  if (!props.control?.active) return '设备暂停同步'
  if (!props.control?.ipAddress) return '待配置设备地址'
  if (props.control?.authorizationDirty) return '权限变化待下发'
  const record = records.value.find((record) => record.userId === id)
  return (
    {
      SUCCESS: '设备已确认',
      FAILED: '下发失败',
      REMOVED: '权限恢复待下发',
      PENDING: '待下发',
      SYNCING: '下发中'
    }[record?.syncStatus] || '尚未下发'
  )
}
const load = async () => {
  const id = contextId.value,
    token = ++version
  loading.value = true
  loadError.value = ''
  try {
    const result = await Promise.all([
      getAccessControlAllowedUsers(id),
      getDoorSyncRecords(id),
      getPersonalDoorGrants(id)
    ])
    if (disposed || token !== version) return
    ;[people.value, records.value, personal.value] = result.map(
      (item) => item.data || []
    )
  } catch (error) {
    if (token === version)
      loadError.value = errorText(error, '人员与授权加载失败，请重试')
  } finally {
    if (token === version) loading.value = false
  }
}
const open = (name) => {
  if (!props.control || busy.value) return
  contextId.value = props.control.id
  contextName.value = props.control.accessName
  tab.value = name
  people.value = []
  records.value = []
  personal.value = []
  visible.value = true
  load()
}
const prepareGrant = async () => {
  selectedUserId.value = null
  validFrom.value = null
  validUntil.value = null
  duration.value = 'limited'
  reason.value = ''
  grantError.value = ''
  grantVisible.value = true
  {
    usersLoading.value = true
    try {
      candidates.value = (await getUsers()).data || []
    } catch (error) {
      grantError.value = errorText(error, '人员加载失败')
    } finally {
      usersLoading.value = false
    }
  }
}
const validateGrant = () => {
  if (usersLoading.value) return '正在加载人员，请稍候'
  if (!selectedUserId.value) return '请选择授权人员'
  if (!reason.value.trim()) return '请填写授权原因'
  if (duration.value === 'limited' && !validUntil.value)
    return '请选择授权结束时间'
  if (
    duration.value === 'limited' &&
    (new Date(validUntil.value) <= new Date() ||
      (validFrom.value && validUntil.value <= validFrom.value))
  )
    return '结束时间必须晚于当前时间与开始时间'
  return true
}
const saved = async () => {
  emit('changed')
  await load()
}
const saveGrant = guard(async () => {
  grantError.value = ''
  try {
    const data = {
      userIds: [selectedUserId.value],
      validFrom: validFrom.value,
      validUntil: duration.value === 'limited' ? validUntil.value : null,
      reason: reason.value.trim()
    }
    await createPersonalDoorGrant(contextId.value, data)
    grantVisible.value = false
    ElMessage.success('个人授权已保存，实际设备结果请查看下发状态')
    await saved()
  } catch (error) {
    grantError.value = errorText(error, '保存失败，请重试')
  }
})
const revoke = guard(async (grant) => {
  try {
    await ElMessageBox.confirm(
      `撤销“${grant.fullName || grant.username}”的个人授权 #${grant.id}？其他有效来源继续保留。`,
      '撤销个人授权',
      { type: 'warning' }
    )
    await revokePersonalDoorGrant(contextId.value, grant.id)
    ElMessage.success('该条个人授权已撤销')
    await saved()
  } catch (error) {
    if (error !== 'cancel' && error !== 'close')
      loadError.value = errorText(error, '撤销失败')
  }
})
watch(visible, (value) => {
  if (!value) {
    ++version
    grantVisible.value = false
  }
})
onBeforeUnmount(() => {
  window.removeEventListener('resize', resize)
  disposed = true
  ++version
})
</script>

<style scoped>
:global(.el-dialog.door-people-dialog) {
  display: flex;
  flex-direction: column;
  max-height: 90dvh;
  padding: 0;
  overflow: hidden;
  margin-bottom: 0;
}
:global(.door-people-dialog .el-dialog__header) {
  flex-shrink: 0;
  margin: 0;
  padding: 20px 24px;
}
:global(.door-people-dialog .el-dialog__body) {
  flex: 1;
  min-height: 0;
  overflow-y: auto;
  padding: 0 24px 20px;
}
:global(.door-people-dialog .el-dialog__footer) {
  position: static;
  flex-shrink: 0;
  padding: 14px 24px;
  border-top: 1px solid #e7edf5;
}
:global(.el-dialog.door-people-dialog.is-fullscreen) {
  max-height: 100dvh;
  height: 100dvh;
  max-width: 100vw;
}
.door-people-actions {
  display: inline-flex;
  flex-wrap: wrap;
  gap: 8px;
}
.door-people-actions .el-button {
  margin: 0;
}
.door-person-card {
  padding: 16px;
  border: 1px solid #e4eaf2;
  border-radius: 8px;
  margin: 0 0 12px;
  overflow-wrap: anywhere;
}
.door-person-card p {
  font-size: 13px;
  line-height: 1.7;
}
.door-person-heading {
  display: flex;
  align-items: center;
  flex-wrap: wrap;
  gap: 8px 14px;
}
.door-person-heading > span {
  color: #64748b;
  font-size: 12px;
}
.door-source-list {
  list-style: none;
  margin: 12px 0 0;
  padding: 0;
  display: grid;
  gap: 10px;
}
.door-source-list li {
  padding-left: 12px;
  border-left: 3px solid #dbeafe;
  display: grid;
  gap: 5px;
  font-size: 13px;
}
.door-source-list li span,
.door-source-list small {
  color: #64748b;
  line-height: 1.6;
}
.door-error {
  color: #dc2626;
}
</style>
