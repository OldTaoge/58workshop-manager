import { createRouter, createWebHistory } from 'vue-router'
import { useAuthStore } from '@/stores/auth'
import { safeRedirect } from '@/utils/ux'

const routes = [
  {
    path: '/dashboard',
    name: 'DisplayDashboard',
    component: () => import('../views/DisplayDashboard.vue'),
    meta: { displayLayout: true, roles: ['SYSTEM_ADMIN', 'RESERVATION_MANAGER', 'RESERVATION_USER'] }
  },
  {
    path: '/',
    name: 'Home',
    component: () => import('../views/Home.vue'),
    meta: { roles: ['SYSTEM_ADMIN', 'RESERVATION_MANAGER', 'RESERVATION_USER'] }
  },
  {
    path: '/login',
    name: 'Login',
    component: () => import('../views/Login.vue'),
    meta: { publicLayout: true }
  },
  {
    path: '/admin-login',
    name: 'AdminLogin',
    component: () => import('../views/Login.vue'),
    meta: { adminLogin: true, publicLayout: true }
  },
  {
    path: '/room-reservation',
    name: 'RoomReservation',
    component: () => import('../views/RoomReservation.vue'),
    meta: { roles: ['SYSTEM_ADMIN', 'RESERVATION_MANAGER', 'RESERVATION_USER'] }
  },
  {
    path: '/room-management',
    name: 'RoomManagement',
    component: () => import('../views/RoomManagement.vue'),
    meta: { roles: ['SYSTEM_ADMIN', 'RESERVATION_MANAGER'] }
  },
  {
    path: '/workstations',
    name: 'WorkstationManagement',
    component: () => import('../views/WorkstationManagement.vue'),
    meta: { roles: ['SYSTEM_ADMIN', 'RESERVATION_MANAGER', 'RESERVATION_USER'] }
  },
  {
    path: '/equipment',
    name: 'Equipment',
    component: () => import('../views/Equipment.vue'),
    meta: { roles: ['SYSTEM_ADMIN', 'RESERVATION_MANAGER', 'RESERVATION_USER'] }
  },
  {
    path: '/usage-records',
    name: 'UsageRecords',
    component: () => import('../views/UsageRecords.vue'),
    meta: { roles: ['SYSTEM_ADMIN', 'RESERVATION_MANAGER', 'RESERVATION_USER'] }
  },
  {
    path: '/users',
    name: 'UserManagement',
    component: () => import('../views/UserManagement.vue'),
    meta: { roles: ['SYSTEM_ADMIN'] }
  },
  {
    path: '/profile',
    name: 'Profile',
    component: () => import('../views/Profile.vue'),
    meta: { roles: ['SYSTEM_ADMIN', 'RESERVATION_MANAGER', 'RESERVATION_USER'] }
  },
  {
    path: '/departments',
    redirect: '/users?tab=departments',
    meta: { roles: ['SYSTEM_ADMIN'] }
  },
  {
    path: '/access-controls',
    name: 'AccessControl',
    component: () => import('../views/AccessControl.vue'),
    meta: { roles: ['SYSTEM_ADMIN'] }
  },
  {
    path: '/announcements',
    name: 'AnnouncementManagement',
    component: () => import('../views/AnnouncementManagement.vue'),
    meta: { roles: ['SYSTEM_ADMIN', 'RESERVATION_MANAGER'] }
  }
]

const router = createRouter({
  history: createWebHistory(),
  routes
})

const ROLE_DEFAULT_ROUTE = {
  SYSTEM_ADMIN: '/users',
  RESERVATION_MANAGER: '/room-reservation',
  RESERVATION_USER: '/room-reservation'
}

const getDefaultRoute = (role) => ROLE_DEFAULT_ROUTE[role] || '/'

router.beforeEach(async (to, from, next) => {
  const auth = useAuthStore()

  if (to.path !== '/login' && to.path !== '/admin-login' && !auth.state.initialized) {
    await auth.loadCurrentUser()
  }

  if (to.path === '/login' || to.path === '/admin-login') {
    if (auth.isAuthenticated.value) {
      return next('/')
    }
    return next()
  }

  if (!auth.isAuthenticated.value) {
    return next({
      path: '/login',
      query: { redirect: to.fullPath }
    })
  }

  if (to.path === '/') {
    const pending = sessionStorage.getItem('loginRedirect')
    if (pending) {
      sessionStorage.removeItem('loginRedirect')
      const target = safeRedirect(pending)
      if (target !== '/') return next(target)
    }
  }

  const allowedRoles = to.meta?.roles
  const userRole = auth.state.user?.role
  if (allowedRoles && userRole && !allowedRoles.includes(userRole)) {
    return next(getDefaultRoute(userRole))
  }

  return next()
})

export default router
