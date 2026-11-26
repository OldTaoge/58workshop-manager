<template>
  <div id="app">
    <router-view v-if="isLoginPage || route.meta.displayLayout" />
    <el-container v-else style="height: 100vh">
      <!-- Desktop Sidebar -->
      <el-aside width="200px" style="background-color: #304156" v-if="!isMobile">
        <div style="color: white; text-align: center; padding: 20px; font-size: 18px; font-weight: bold;">
          资源管理系统
        </div>
        <el-menu
          :default-active="activeMenu"
          router
          background-color="#304156"
          text-color="#bfcbd9"
          active-text-color="#409eff"
        >
          <template v-for="item in menuItems" :key="item.index">
            <el-menu-item :index="item.index" v-if="showMenuItem(item)">
              <el-icon><component :is="item.icon" /></el-icon>
              <span>{{ item.title }}</span>
            </el-menu-item>
          </template>
        </el-menu>
      </el-aside>

      <!-- Mobile Sidebar (Drawer) -->
      <el-drawer
        v-model="drawer"
        :with-header="false"
        direction="ltr"
        size="240px"
        style="background-color: #304156"
      >
         <div style="color: #304156; text-align: center; padding: 20px; font-size: 18px; font-weight: bold; background-color: #fff; margin-bottom: 10px;">
          资源管理系统
        </div>
        <el-menu
          :default-active="activeMenu"
          router
          background-color="#fff"
          text-color="#303133"
          active-text-color="#409eff"
          @select="drawer = false"
        >
          <template v-for="item in menuItems" :key="item.index">
            <el-menu-item :index="item.index" v-if="showMenuItem(item)">
              <el-icon><component :is="item.icon" /></el-icon>
              <span>{{ item.title }}</span>
            </el-menu-item>
          </template>
        </el-menu>
      </el-drawer>

      <el-container>
        <el-header style="background-color: #fff; box-shadow: 0 1px 4px rgba(0,21,41,.08); padding: 0 20px;">
          <div style="display: flex; align-items: center; justify-content: space-between; height: 100%">
            <div style="display: flex; align-items: center;">
              <el-button v-if="isMobile" aria-label="打开导航菜单" @click="drawer = true" type="text" style="margin-right: 10px; padding: 0; color: #606266;">
                 <el-icon :size="24"><Expand /></el-icon>
              </el-button>
              
              <h2 style="margin: 0; display: inline-block; margin-right: 12px; font-size: 18px;">{{ pageTitle }}</h2>
              <el-tag v-if="authStore.state.user && !isMobile" :type="getRoleTagType(authStore.state.user.role)">
                {{ getRoleText(authStore.state.user.role) }}
              </el-tag>
            </div>
            <div class="user-info" v-if="authStore.state.user">
              <el-avatar
                :size="32"
                :src="authStore.state.user.avatarUrl"
                class="avatar"
                style="cursor: pointer"
                @click="router.push('/profile')"
                :title="'点击查看个人资料'"
              >
                {{ authStore.state.user.fullName?.charAt(0) || 'U' }}
              </el-avatar>
              <span class="username" v-if="!isMobile">{{ authStore.state.user.fullName || authStore.state.user.username }}</span>
              <el-button size="small" @click="handleLogout" v-if="!isMobile">退出</el-button>
              <el-dropdown v-if="isMobile" @command="(cmd) => { if(cmd === 'logout') handleLogout(); if(cmd==='profile') router.push('/profile'); }">
                <span class="el-dropdown-link">
                  <el-icon><ArrowDown /></el-icon>
                </span>
                <template #dropdown>
                  <el-dropdown-menu>
                    <el-dropdown-item command="profile">个人资料</el-dropdown-item>
                    <el-dropdown-item command="logout">退出登录</el-dropdown-item>
                  </el-dropdown-menu>
                </template>
              </el-dropdown>
            </div>
          </div>
        </el-header>

        <el-main style="background-color: #f0f2f5; padding: 10px;">
          <router-view />
        </el-main>
      </el-container>
    </el-container>
  </div>
</template>

<script setup>
import { ElAside, ElAvatar, ElButton, ElContainer, ElDrawer, ElDropdown, ElDropdownItem, ElDropdownMenu, ElHeader, ElIcon, ElMain, ElMenu, ElMenuItem, ElTag } from 'element-plus'
import { computed, ref, onMounted, onUnmounted } from 'vue'
import { useRoute, useRouter } from 'vue-router'
import { useAuthStore } from '@/stores/auth'
import { Expand, ArrowDown, House, Location, Calendar, Monitor, Tickets, User, Lock, Bell, Grid } from '@element-plus/icons-vue'

const route = useRoute()
const router = useRouter()
const authStore = useAuthStore()

const drawer = ref(false)
const isMobile = ref(false)
const windowWidth = ref(window.innerWidth)

const checkMobile = () => {
  windowWidth.value = window.innerWidth
  isMobile.value = window.innerWidth < 768
  if (!isMobile.value) {
    drawer.value = false
  }
}

onMounted(() => {
  checkMobile()
  window.addEventListener('resize', checkMobile)
})

onUnmounted(() => {
  window.removeEventListener('resize', checkMobile)
})

const activeMenu = computed(() => route.path)

const pageTitle = computed(() => {
  const titles = {
    '/': '首页',
    '/room-reservation': isSystemAdmin.value ? '预约管理' : isReservationManager.value ? '预约管理' : '我的预约',
    '/room-management': '房间管理',
    '/workstations': isReservationUser.value ? '工位查看' : '工位管理',
    '/equipment': '设备与耗材',
    '/usage-records': isReservationUser.value ? '我的使用记录' : '设备使用记录',
    '/users': '用户与部门',
    '/departments': '部门管理',
    '/access-controls': '门禁管理',
    '/announcements': '公告管理',
    '/profile': '个人资料'
  }
  return titles[route.path] || '资源管理系统'
})

const isLoginPage = computed(() => route.meta.publicLayout === true)

const userRole = computed(() => authStore.state.user?.role)
const isSystemAdmin = computed(() => userRole.value === 'SYSTEM_ADMIN')
const isReservationManager = computed(() => userRole.value === 'RESERVATION_MANAGER')
const isReservationUser = computed(() => userRole.value === 'RESERVATION_USER')

const hasAccess = (path) => {
  const routeRecord = router.getRoutes().find(r => r.path === path)
  const allowedRoles = routeRecord?.meta?.roles
  const role = authStore.state.user?.role
  if (!allowedRoles) return true
  return allowedRoles.includes(role)
}

const handleLogout = async () => {
  try {
    await authStore.logout()
  } catch (error) {
    console.error('退出登录失败', error)
  } finally {
    router.push('/login')
  }
}

const getRoleText = (role) => {
  const map = {
    'SYSTEM_ADMIN': '系统管理员',
    'RESERVATION_MANAGER': '预约管理员',
    'RESERVATION_USER': '预约使用用户'
  }
  return map[role] || role
}

const getRoleTagType = (role) => {
  const map = {
    'SYSTEM_ADMIN': 'danger',
    'RESERVATION_MANAGER': 'warning',
    'RESERVATION_USER': 'success'
  }
  return map[role] || ''
}

// Menu Items Configuration to avoid duplication
const menuItems = computed(() => [
  { index: '/', title: '首页', icon: 'House', roles: null },
  { index: '/room-management', title: '房间管理', icon: 'Location', roles: ['/room-management'] },
  { index: '/workstations', title: isReservationUser.value ? '工位查看' : '工位管理', icon: 'Grid', roles: ['/workstations'] },
  { 
    index: '/room-reservation', 
    title: isSystemAdmin.value ? '预约管理' : isReservationManager.value ? '预约管理' : '我的预约', 
    icon: 'Calendar', 
    roles: ['/room-reservation'] 
  },
  { 
    index: '/equipment', 
    title: '设备与耗材',
    icon: 'Monitor', 
    roles: ['/equipment'] 
  },
  { 
    index: '/usage-records', 
    title: isReservationUser.value ? '我的使用记录' : '使用记录', 
    icon: 'Tickets', 
    roles: ['/usage-records'] 
  },
  { index: '/users', title: '用户与部门', icon: 'User', roles: ['/users'] },
  { index: '/access-controls', title: '门禁管理', icon: 'Lock', roles: ['/access-controls'] },
  { index: '/announcements', title: '公告管理', icon: 'Bell', roles: ['/announcements'] },
  { index: '/profile', title: '个人资料', icon: 'User', roles: ['/profile'] }
])

const showMenuItem = (item) => {
  if (!item.roles) return hasAccess(item.index)
  // Logic check based on item roles logic mapped to hasAccess which checks router meta
  // Since hasAccess takes path, we use item.roles[0] which is the path
  return hasAccess(item.roles[0]) && (
    // Additional Logic from original template
    (item.index === '/equipment' ? (isSystemAdmin.value || isReservationManager.value || isReservationUser.value) : true) &&
    (item.index === '/usage-records' ? (isSystemAdmin.value || isReservationManager.value || isReservationUser.value) : true) &&
    (item.index === '/users' ? isSystemAdmin.value : true) &&
    (item.index === '/access-controls' ? isSystemAdmin.value : true) &&
    (item.index === '/announcements' ? (isSystemAdmin.value || isReservationManager.value) : true)
  )
}

</script>

<style>
* {
  margin: 0;
  padding: 0;
  box-sizing: border-box;
}

#app {
  font-family: -apple-system, BlinkMacSystemFont, 'Segoe UI', Roboto, 'Helvetica Neue', Arial, sans-serif;
}

.user-info {
  display: flex;
  align-items: center;
}

.user-info .avatar {
  margin-right: 8px;
}

.user-info .username {
  margin-right: 12px;
}

.el-dropdown-link {
  cursor: pointer;
  color: #409EFF;
  display: flex;
  align-items: center;
}
</style>
