<template>
  <el-card class="profile-card">
    <template #header>
      <div class="card-header">
        <span>个人资料</span>
      </div>
    </template>

    <el-alert v-if="formError" :title="formError" type="error" :closable="false" show-icon />
    <el-button v-if="loadFailed" @click="loadProfile">重新加载</el-button>
    <div class="profile-content" v-loading="loading">
      <!-- 头像区域 -->
      <div class="avatar-section">
        <el-avatar :size="120" :src="currentUser?.avatarUrl" />
        <el-upload
          :action="uploadUrl"
          :show-file-list="false"
          :on-success="handleAvatarSuccess"
          :on-error="handleAvatarError"
          :before-upload="beforeAvatarUpload"
          accept="image/*"
        >
          <el-button type="primary" style="margin-top: 16px">上传头像</el-button>
        </el-upload>
      </div>

      <!-- 基本信息 -->
      <el-form ref="formRef" :model="profileForm" :rules="rules" label-width="100px" class="profile-form">
        <el-form-item label="用户名">
          <el-input :model-value="currentUser?.username || ''" disabled />
        </el-form-item>

        <el-form-item v-if="currentUser?.oucId" label="学工号">
          <el-input :model-value="currentUser.oucId" disabled />
        </el-form-item>

        <el-form-item label="姓名" prop="fullName">
          <el-input v-model="profileForm.fullName" :disabled="identityManaged" maxlength="100" />
        </el-form-item>

        <el-form-item label="邮箱" prop="email">
          <el-input v-model="profileForm.email" :disabled="identityManaged" />
        </el-form-item>

        <p v-if="identityManaged" class="help-text">姓名和邮箱由统一身份认证维护，登录时同步。电话可在这里修改。</p>
        <el-form-item label="电话" prop="phone">
          <el-input v-model="profileForm.phone" maxlength="20" />
        </el-form-item>

        <el-form-item label="角色">
          <el-input :value="roleLabel" disabled />
        </el-form-item>

        <el-form-item label="所属部门">
          <el-tag
            v-for="dept in currentUser?.departments || []"
            :key="dept.id"
            style="margin-right: 8px"
          >
            {{ dept.deptName }}
          </el-tag>
          <span v-if="!currentUser?.departments || currentUser.departments.length === 0">未分配</span>
        </el-form-item>

        <el-form-item>
          <el-button type="primary" :loading="saving" :disabled="loadFailed || loading" @click="handleSave">保存资料</el-button>
          <el-button @click="handleReset">重置</el-button>
        </el-form-item>
      </el-form>
    </div>
  </el-card>
</template>

<script setup>
import { ElAlert, ElAvatar, ElButton, ElCard, ElForm, ElFormItem, ElInput, ElTag, ElUpload } from 'element-plus'
import { ref, computed, onMounted } from 'vue'
import { ElMessage } from 'element-plus'
import { useAuthStore } from '@/stores/auth'
import { getOwnProfile, updateOwnProfile } from '@/api/users'
import { errorText } from '@/utils/ux'

const authStore = useAuthStore()
const currentUser = computed(() => authStore.state.user)
const identityManaged = computed(() => !!currentUser.value?.authProvider && currentUser.value.authProvider.toUpperCase() !== 'LOCAL')
const loading = ref(false)
const saving = ref(false)
const loadFailed = ref(false)
const formError = ref('')
const formRef = ref()
const rules = {
  fullName: [{ required: true, whitespace: true, message: '请输入姓名', trigger: 'blur' }],
  email: [{ type: 'email', message: '请输入有效的邮箱', trigger: 'blur' }],
  phone: [{ max: 20, message: '电话最多20个字符', trigger: 'blur' }]
}
const loadProfile = async () => {
  loading.value = true; formError.value = ''; loadFailed.value = false
  try { const result = await getOwnProfile(); authStore.state.user = result.data; initForm() }
  catch (error) { loadFailed.value = true; formError.value = errorText(error) }
  finally { loading.value = false }
}

const profileForm = ref({
  fullName: '',
  email: '',
  phone: ''
})

// 上传URL
const uploadUrl = computed(() =>
  currentUser.value?.id ? `/api/users/${currentUser.value.id}/avatar` : ''
)

// 角色标签
const roleLabel = computed(() => {
  const roleMap = {
    SYSTEM_ADMIN: '系统管理员',
    RESERVATION_MANAGER: '预约与使用管理员',
    RESERVATION_USER: '预约使用用户'
  }
  return roleMap[currentUser.value?.role] || currentUser.value?.role || '未知角色'
})

// 初始化表单
const initForm = () => {
  if (currentUser.value) {
    profileForm.value = {
      fullName: currentUser.value.fullName || '',
      email: currentUser.value.email || '',
      phone: currentUser.value.phone || ''
    }
  }
}

// 头像上传前的验证
const beforeAvatarUpload = (rawFile) => {
  const isImage = rawFile.type.startsWith('image/')
  const isLt2M = rawFile.size / 1024 / 1024 < 2

  if (!isImage) {
    ElMessage.error('只能上传图片文件！')
    return false
  }
  if (!isLt2M) {
    ElMessage.error('图片大小不能超过 2MB！')
    return false
  }
  return true
}

// 头像上传成功
const handleAvatarSuccess = (response) => {
  if (response && response.success && response.data) {
    ElMessage.success(response.message || '头像上传成功')
    // 重新加载当前用户信息
    authStore.loadCurrentUser()
  } else {
    ElMessage.error((response && response.message) || '头像上传失败')
  }
}

// 头像上传失败
const handleAvatarError = () => {
  ElMessage.error('头像上传失败')
}

// 保存个人信息
const handleSave = async () => {
  if (saving.value || loadFailed.value || !await formRef.value.validate().catch(() => false)) return
  if (saving.value) return
  saving.value = true; formError.value = ''
  try {
    const data = {
      fullName: profileForm.value.fullName,
      email: profileForm.value.email,
      phone: profileForm.value.phone
    }

    const response = await updateOwnProfile(data)
    authStore.state.user = response.data
    initForm()
    ElMessage.success('个人信息保存成功')

    // 重新加载当前用户信息
    formRef.value.clearValidate()
  } catch (error) {
    formError.value = errorText(error, '保存失败')
  } finally {
    saving.value = false
  }
}

// 重置表单
const handleReset = () => {
  initForm()
  ElMessage.info('已重置')
}

onMounted(() => {
  loadProfile()
})
</script>

<style scoped>
.profile-card {
  max-width: 800px;
  margin: 0 auto;
}

.card-header {
  display: flex;
  justify-content: space-between;
  align-items: center;
  font-size: 18px;
  font-weight: bold;
}

.profile-content {
  padding: 20px;
}

.avatar-section {
  display: flex;
  flex-direction: column;
  align-items: center;
  margin-bottom: 40px;
  padding: 20px;
  border-bottom: 1px solid #eee;
}

.profile-form {
  max-width: 600px;
  margin: 0 auto;
}

@media screen and (max-width: 768px) {
  .profile-content {
    padding: 10px;
  }
  
  .profile-form {
    width: 100%;
  }
}
</style>
