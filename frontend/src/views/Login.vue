<template>
  <div class="login-page">
    <el-card class="login-card">
      <div class="title">资源管理系统</div>
      <el-tabs v-if="isAdminLogin" v-model="loginType" class="login-tabs">
        <el-tab-pane label="统一认证登录" name="external"></el-tab-pane>
        <el-tab-pane label="管理员登录" name="admin"></el-tab-pane>
      </el-tabs>
      <div v-if="loginType === 'external'" class="sso-login">
        <el-alert v-if="route.query.error === 'oidc'" title="统一认证未完成，请检查网络后重试" type="error" :closable="false" show-icon />
        <el-alert v-if="route.query.error === 'disabled'" title="账号已停用，请联系管理员" type="error" :closable="false" show-icon />
        <el-alert v-if="route.query.error === 'conflict'" title="账号或学工号关联冲突，请联系管理员处理" type="error" :closable="false" show-icon />
        <p>使用 ITStudio 统一身份认证登录</p>
        <el-button type="primary" :loading="loading" style="width: 100%" @click="startOidcLogin">
          {{ route.query.error === 'oidc' ? '重试统一认证' : '跳转统一认证' }}
        </el-button>
      </div>
      <el-form v-else :model="form" @keyup.enter="handleLogin">
        <el-form-item>
          <el-input
            v-model="form.username"
            placeholder="用户名"
            prefix-icon="User"
            autocomplete="username"
            aria-label="用户名"
          />
        </el-form-item>
        <el-form-item>
          <el-input
            v-model="form.password"
            placeholder="密码"
            type="password"
            show-password
            prefix-icon="Lock"
            autocomplete="current-password"
            aria-label="密码"
          />
        </el-form-item>
        <el-form-item>
          <el-button type="primary" :loading="loading" style="width: 100%" @click="handleLogin">
            登录
          </el-button>
        </el-form-item>
        <small v-if="loginType === 'admin'">管理员账号用于系统维护；普通用户请使用统一身份认证。</small>
      </el-form>
    </el-card>
  </div>
</template>

<script setup>
import { ElAlert, ElButton, ElCard, ElForm, ElFormItem, ElInput, ElTabPane, ElTabs } from 'element-plus'
import { reactive, ref, computed, onMounted } from 'vue'
import { useRouter, useRoute } from 'vue-router'
import { useAuthStore } from '@/stores/auth'
import { ElMessage } from 'element-plus'
import { safeRedirect } from '@/utils/ux'

const router = useRouter()
const route = useRoute()
const auth = useAuthStore()

const isAdminLogin = computed(() => route.meta.adminLogin === true)
const loginType = ref(isAdminLogin.value ? 'admin' : 'external')

const form = reactive({
  username: '',
  password: ''
})

const loading = ref(false)

onMounted(() => {
  if (!isAdminLogin.value && !route.query.error) {
    startOidcLogin()
    return
  }
})

const startOidcLogin = () => {
  sessionStorage.setItem('loginRedirect', safeRedirect(route.query.redirect || sessionStorage.getItem('loginRedirect') || '/'))
  loading.value = true
  window.location.assign('/api/oauth2/authorization/oidc')
}

const handleLogin = async () => {
  if (loading.value) return
  if (!form.username || !form.password) {
    ElMessage.warning('请输入用户名和密码')
    return
  }
  loading.value = true
  try {
    const params = new URLSearchParams()
    params.append('username', form.username)
    params.append('password', form.password)
    await auth.login(params)
    const redirect = safeRedirect(route.query.redirect || '/')
    router.replace(redirect)
  } catch (error) {
    // 错误提示由拦截器处理
  } finally {
    loading.value = false
  }
}
</script>

<style scoped>
.login-tabs {
  margin-bottom: 20px;
}

.sso-login {
  text-align: center;
  color: #606266;
}

.login-page {
  min-height: 100vh;
  display: flex;
  align-items: center;
  justify-content: center;
  background: linear-gradient(135deg, #4facfe 0%, #00f2fe 100%);
}

.login-card {
  width: 90%;
  max-width: 360px;
  padding: 20px;
}

.title {
  text-align: center;
  font-size: 22px;
  font-weight: bold;
  margin-bottom: 20px;
}
</style>

