<template>
  <div class="announcement-management">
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
          <span style="font-weight: bold">公告管理</span>
          <el-button type="primary" @click="showAddDialog">
            <el-icon><Plus /></el-icon>
            <span>发布公告</span>
          </el-button>
        </div>
      </template>

      <el-table
        :data="announcements"
        border
        stripe
        v-loading="loading"
        style="width: 100%"
      >
        <!--        <el-table-column prop="id" label="ID" width="60" />-->
        <el-table-column prop="title" label="标题" min-width="200" />
        <el-table-column
          prop="content"
          label="内容"
          min-width="300"
          show-overflow-tooltip
        />
        <el-table-column label="发布者" width="120">
          <template #default="{ row }">
            {{ row.author?.fullName || row.author?.username || '-' }}
          </template>
        </el-table-column>
        <el-table-column label="优先级" width="100">
          <template #default="{ row }">
            <el-tag :type="getPriorityType(row.priority)" size="small">
              {{ getPriorityText(row.priority) }}
            </el-tag>
          </template>
        </el-table-column>
        <el-table-column label="状态" width="100">
          <template #default="{ row }">
            <el-tag
              :type="row.status === 'PUBLISHED' ? 'success' : 'info'"
              size="small"
            >
              {{ row.status === 'PUBLISHED' ? '已发布' : '草稿' }}
            </el-tag>
          </template>
        </el-table-column>
        <el-table-column prop="publishTime" label="发布时间" width="160">
          <template #default="{ row }">
            {{ formatDateTime(row.publishTime) }}
          </template>
        </el-table-column>
        <el-table-column prop="expireTime" label="过期时间" width="160">
          <template #default="{ row }">
            {{ row.expireTime ? formatDateTime(row.expireTime) : '-' }}
          </template>
        </el-table-column>
        <el-table-column label="操作" width="150">
          <template #default="{ row }">
            <el-button size="small" @click="handleEdit(row)">编辑</el-button>
            <el-button size="small" type="danger" @click="handleDelete(row)"
              >删除</el-button
            >
          </template>
        </el-table-column>
      </el-table>
    </el-card>

    <!-- 添加/编辑公告对话框 -->
    <ManagementDialog
      v-model="dialogVisible"
      :title="form.id ? '编辑公告' : '发布公告'"
      :steps="announcementSteps"
      :validate-step="validateAnnouncementStep"
      :busy="actionSaving"
      :error="managementError"
      :summary="form.title || '未填写标题'"
      :summary-detail="`${getPriorityText(form.priority)} · ${form.status === 'DRAFT' ? '草稿' : '已发布'}`"
      :submit-label="form.status === 'DRAFT' ? '保存草稿' : '保存公告'"
      @submit="handleSave"
    >
      <template #default="{ step }">
        <el-form :model="form" label-position="top" @submit.prevent>
          <section v-show="step === 0">
            <el-form-item label="公告标题" required>
              <el-input v-model="form.title" placeholder="请输入公告标题" />
            </el-form-item>
            <el-form-item label="公告内容" required>
              <el-input
                v-model="form.content"
                placeholder="请输入公告正文"
                type="textarea"
                :rows="8"
              />
            </el-form-item>
          </section>
          <section v-show="step === 1">
            <section class="management-grid">
              <el-form-item label="优先级">
                <el-select v-model="form.priority">
                  <el-option label="重要" value="HIGH" />
                  <el-option label="普通" value="NORMAL" />
                  <el-option label="一般" value="LOW" />
                </el-select>
              </el-form-item>
              <el-form-item label="保存状态">
                <el-select v-model="form.status">
                  <el-option label="已发布" value="PUBLISHED" />
                  <el-option label="草稿" value="DRAFT" />
                </el-select>
              </el-form-item>
              <el-form-item label="发布时间">
                <el-date-picker
                  v-model="form.publishTime"
                  type="datetime"
                  format="YYYY-MM-DD HH:mm"
                  placeholder="选择发布时间"
                  popper-class="management-date-picker"
                />
              </el-form-item>
              <el-form-item label="过期时间（选填）">
                <el-date-picker
                  v-model="form.expireTime"
                  type="datetime"
                  format="YYYY-MM-DD HH:mm"
                  placeholder="留空则不过期"
                  popper-class="management-date-picker"
                  clearable
                />
              </el-form-item>
            </section>
            <article class="announcement-preview">
              <div>
                <el-tag :type="getPriorityType(form.priority)" size="small">{{
                  getPriorityText(form.priority)
                }}</el-tag>
                <span>{{
                  form.status === 'DRAFT' ? '草稿预览' : '发布预览'
                }}</span>
              </div>
              <h3>{{ form.title }}</h3>
              <p>{{ form.content }}</p>
            </article>
            <p class="management-help">
              {{
                form.status === 'DRAFT'
                  ? '保存为草稿后不会展示在首页。'
                  : '保存后按所选发布时间展示，过期后不再展示。'
              }}
            </p>
          </section>
        </el-form>
      </template>
    </ManagementDialog>
  </div>
</template>

<script setup>
import { errorText } from '@/utils/ux'
import ManagementDialog from '@/components/ManagementDialog.vue'
const managementError = ref('')
import {
  ElButton,
  ElCard,
  ElDatePicker,
  ElDialog,
  ElForm,
  ElFormItem,
  ElIcon,
  ElInput,
  ElOption,
  ElSelect,
  ElTable,
  ElTableColumn,
  ElTag
} from 'element-plus'
import { formatDateTime, toApiDate } from '@/utils/ux'
import { useSingleFlight } from '@/composables/useSingleFlight'
const { busy: actionSaving, guard: guardAction } = useSingleFlight()
import { notifyError } from '@/utils/ux'
import { ref, onMounted, computed, watch } from 'vue'
import { ElMessage, ElMessageBox } from 'element-plus'
import { Plus } from '@element-plus/icons-vue'
import {
  getAllAnnouncements,
  createAnnouncement,
  updateAnnouncement,
  deleteAnnouncement
} from '@/api/announcements'
import { useAuthStore } from '@/stores/auth'

const authStore = useAuthStore()
const currentUser = computed(() => authStore.state.user)

const announcements = ref([])
const loading = ref(false)
const dialogVisible = ref(false)

const form = ref({
  id: null,
  title: '',
  content: '',
  priority: 'NORMAL',
  status: 'PUBLISHED',
  publishTime: null,
  expireTime: null
})

const getPriorityType = (priority) => {
  const types = {
    HIGH: 'danger',
    NORMAL: 'info',
    LOW: ''
  }
  return types[priority] || 'info'
}

const getPriorityText = (priority) => {
  const texts = {
    HIGH: '重要',
    NORMAL: '普通',
    LOW: '一般'
  }
  return texts[priority] || priority
}

const loadAnnouncements = async () => {
  try {
    loading.value = true
    const res = await getAllAnnouncements()
    announcements.value = res.data || []
  } catch (error) {
    notifyError(error, '加载公告列表失败')
  } finally {
    loading.value = false
  }
}

const showAddDialog = () => {
  form.value = {
    id: null,
    title: '',
    content: '',
    priority: 'NORMAL',
    status: 'PUBLISHED',
    publishTime: new Date(),
    expireTime: null
  }
  dialogVisible.value = true
}

const handleEdit = (row) => {
  form.value = {
    id: row.id,
    title: row.title,
    content: row.content,
    priority: row.priority,
    status: row.status,
    publishTime: row.publishTime ? new Date(row.publishTime) : new Date(),
    expireTime: row.expireTime ? new Date(row.expireTime) : null
  }
  dialogVisible.value = true
}

const handleSave = guardAction(async () => {
  managementError.value = ''
  if (
    form.value.expireTime &&
    new Date(form.value.expireTime) <=
      new Date(form.value.publishTime || new Date())
  ) {
    ElMessage.warning('过期时间必须晚于发布时间')
    return
  }
  if (!form.value.title.trim()) {
    ElMessage.warning('请输入公告标题')
    return
  }
  if (!form.value.content.trim()) {
    ElMessage.warning('请输入公告内容')
    return
  }

  try {
    const payload = {
      title: form.value.title,
      content: form.value.content,
      priority: form.value.priority,
      status: form.value.status,
      publishTime: toApiDate(form.value.publishTime),
      expireTime: form.value.expireTime
        ? toApiDate(form.value.expireTime)
        : null
    }

    if (form.value.id) {
      await updateAnnouncement(form.value.id, payload)
      ElMessage.success('公告更新成功')
    } else {
      await createAnnouncement(payload)
      ElMessage.success(
        form.value.status === 'DRAFT' ? '草稿已保存' : '公告发布成功'
      )
    }
    dialogVisible.value = false
    loadAnnouncements()
  } catch (error) {
    managementError.value = errorText(error, '保存失败，请稍后重试')
    notifyError(error, '操作失败')
  }
})

const handleDelete = async (row) => {
  try {
    await ElMessageBox.confirm('确定要删除此公告吗？', '提示', {
      type: 'warning'
    })
    await deleteAnnouncement(row.id)
    ElMessage.success('删除成功')
    loadAnnouncements()
  } catch (error) {
    if (error !== 'cancel') {
      notifyError(error, '删除失败')
    }
  }
}

const announcementSteps = [
  { title: '标题与正文', description: '先写清楚需要通知的内容' },
  { title: '发布设置', description: '设置优先级、发布时间并核对预览' }
]
const validateAnnouncementStep = (step) => {
  if (step === 0 && (!form.value.title?.trim() || !form.value.content?.trim()))
    return '请填写公告标题和正文'
  if (step === 1) {
    const start = form.value.publishTime
      ? new Date(form.value.publishTime).getTime()
      : Date.now()
    const end = form.value.expireTime
      ? new Date(form.value.expireTime).getTime()
      : null
    if (!Number.isFinite(start) || (end !== null && !Number.isFinite(end)))
      return '请选择有效的发布时间和过期时间'
    if (end !== null && end <= start) return '过期时间必须晚于发布时间'
  }
  return true
}

watch(
  () => [dialogVisible.value],
  () => {
    managementError.value = ''
  }
)

onMounted(() => {
  loadAnnouncements()
})
</script>

<style scoped>
.announcement-management {
  padding: 20px;
}
.announcement-preview {
  padding: 18px;
  background: #f8fafc;
  border: 1px solid #e7ecf2;
  border-radius: 8px;
}
.announcement-preview > div {
  display: flex;
  align-items: center;
  gap: 10px;
  color: #8792a3;
  font-size: 12px;
}
.announcement-preview h3 {
  margin: 14px 0;
  color: #35445a;
  font-size: 16px;
  overflow-wrap: anywhere;
}
.announcement-preview p {
  white-space: pre-wrap;
  overflow-wrap: anywhere;
  font-size: 13px;
  line-height: 1.8;
  max-height: 200px;
  overflow-y: auto;
  color: #5e6b7e;
  margin-bottom: 0;
}
</style>
