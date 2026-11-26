<template>
  <div class="room-management">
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
          <span style="font-weight: bold">房间管理</span>
          <el-button
            type="primary"
            @click="showAddRoomDialog"
            v-if="activeTab === 'rooms'"
          >
            <el-icon><Plus /></el-icon>
            <span>添加房间</span>
          </el-button>
        </div>
      </template>

      <el-tabs v-model="activeTab">
        <el-tab-pane label="房间列表" name="rooms">
          <el-table :data="rooms" border stripe style="width: 100%">
            <!--        <el-table-column prop="id" label="ID" width="60" />-->
            <el-table-column
              prop="roomNumber"
              label="房间编号"
              min-width="100"
            />
            <el-table-column prop="roomName" label="房间名称" min-width="120" />
            <el-table-column prop="capacity" label="容纳人数" width="100" />
            <el-table-column prop="location" label="位置" min-width="120" />
            <el-table-column prop="status" label="状态" width="100">
              <template #default="{ row }">
                <el-tag :type="getRoomStatusType(row.status)">
                  {{ getRoomStatusText(row.status) }}
                </el-tag>
              </template>
            </el-table-column>
            <el-table-column
              prop="description"
              label="描述"
              show-overflow-tooltip
              min-width="150"
            />
            <el-table-column label="操作" width="180">
              <template #default="{ row }">
                <el-button size="small" @click="handleEditRoom(row)"
                  >编辑</el-button
                >
                <el-button
                  size="small"
                  type="danger"
                  @click="handleDeleteRoom(row)"
                  >删除</el-button
                >
              </template>
            </el-table-column>
          </el-table>
        </el-tab-pane>

        <!-- 仅系统管理员显示管理员房间绑定设置 -->
        <el-tab-pane
          label="管理员房间绑定"
          name="manager-binding"
          v-if="isSystemAdmin"
        >
          <div style="margin-bottom: 20px">
            <el-alert
              title="管理员房间绑定设置"
              type="info"
              :closable="false"
              show-icon
            >
              <template #default>
                <div>
                  为预约设备管理员分配可管理的房间。一个管理员可以管理多个房间，一个房间也可以被多个管理员管理。
                </div>
              </template>
            </el-alert>
          </div>

          <!-- 统计信息 -->
          <el-row :gutter="20" style="margin-bottom: 20px">
            <el-col :xs="24" :sm="12" :md="6" style="margin-bottom: 20px">
              <el-card shadow="hover">
                <div style="text-align: center">
                  <div
                    style="font-size: 24px; font-weight: bold; color: #409eff"
                  >
                    {{ reservationManagers.length }}
                  </div>
                  <div style="color: #999; margin-top: 5px">管理员总数</div>
                </div>
              </el-card>
            </el-col>
            <el-col :xs="24" :sm="12" :md="6" style="margin-bottom: 20px">
              <el-card shadow="hover">
                <div style="text-align: center">
                  <div
                    style="font-size: 24px; font-weight: bold; color: #67c23a"
                  >
                    {{ rooms.length }}
                  </div>
                  <div style="color: #999; margin-top: 5px">房间总数</div>
                </div>
              </el-card>
            </el-col>
            <el-col :xs="24" :sm="12" :md="6" style="margin-bottom: 20px">
              <el-card shadow="hover">
                <div style="text-align: center">
                  <div
                    style="font-size: 24px; font-weight: bold; color: #e6a23c"
                  >
                    {{ totalBindings }}
                  </div>
                  <div style="color: #999; margin-top: 5px">绑定关系数</div>
                </div>
              </el-card>
            </el-col>
            <el-col :xs="24" :sm="12" :md="6" style="margin-bottom: 20px">
              <el-card shadow="hover">
                <div style="text-align: center">
                  <div
                    style="font-size: 24px; font-weight: bold; color: #f56c6c"
                  >
                    {{ roomsWithManagers }}
                  </div>
                  <div style="color: #999; margin-top: 5px">已分配房间数</div>
                </div>
              </el-card>
            </el-col>
          </el-row>

          <!-- 视图切换和搜索 -->
          <div
            style="
              margin-bottom: 20px;
              display: flex;
              justify-content: space-between;
              align-items: center;
              flex-wrap: wrap;
              gap: 10px;
            "
          >
            <el-radio-group v-model="bindingViewMode" size="default">
              <el-radio-button label="manager">按管理员查看</el-radio-button>
              <el-radio-button label="room">按房间查看</el-radio-button>
            </el-radio-group>
            <el-input
              v-model="bindingSearchKeyword"
              placeholder="搜索管理员或房间"
              style="width: 100%; max-width: 300px"
              clearable
              @clear="handleBindingSearch"
              @keyup.enter="handleBindingSearch"
            >
              <template #append>
                <el-button icon="Search" @click="handleBindingSearch" />
              </template>
            </el-input>
          </div>

          <!-- 按管理员查看 -->
          <el-table
            v-if="bindingViewMode === 'manager'"
            :data="filteredManagers"
            border
            stripe
            v-loading="managersLoading"
            style="width: 100%"
          >
            <el-table-column prop="id" label="ID" width="60" />
            <el-table-column prop="username" label="用户名" min-width="120" />
            <el-table-column prop="fullName" label="姓名" min-width="120" />
            <el-table-column label="部门" min-width="150">
              <template #default="{ row }">
                <template
                  v-if="
                    row.departments &&
                    Array.isArray(row.departments) &&
                    row.departments.length > 0
                  "
                >
                  <el-tag
                    v-for="dept in row.departments"
                    :key="dept.id || dept"
                    size="small"
                    style="margin-right: 4px; margin-bottom: 4px"
                  >
                    {{ getDepartmentName(dept) }}
                  </el-tag>
                </template>
                <template v-else>
                  {{ getDepartmentName(row.department) }}
                </template>
              </template>
            </el-table-column>
            <el-table-column prop="phone" label="联系方式" width="140" />
            <el-table-column label="已管理房间数" width="120" align="center">
              <template #default="{ row }">
                <el-tag type="primary">{{
                  getManagedRooms(row).length
                }}</el-tag>
              </template>
            </el-table-column>
            <el-table-column label="已管理房间" min-width="300">
              <template #default="{ row }">
                <el-tag
                  v-for="room in getManagedRooms(row)"
                  :key="room.id"
                  style="margin-right: 8px; margin-bottom: 4px"
                >
                  {{ room.roomName }} ({{ room.roomNumber }})
                </el-tag>
                <span
                  v-if="getManagedRooms(row).length === 0"
                  style="color: #999"
                  >暂无</span
                >
              </template>
            </el-table-column>
            <el-table-column label="操作" width="180" fixed="right">
              <template #default="{ row }">
                <el-button
                  size="small"
                  type="primary"
                  @click="handleEditManagerRooms(row)"
                >
                  设置房间
                </el-button>
                <el-button
                  size="small"
                  type="danger"
                  @click="handleClearManagerRooms(row)"
                  v-if="getManagedRooms(row).length > 0"
                >
                  清空
                </el-button>
              </template>
            </el-table-column>
          </el-table>

          <!-- 按房间查看 -->
          <el-table
            v-else
            :data="filteredRoomsForBinding"
            border
            stripe
            v-loading="roomsLoading"
            style="width: 100%"
          >
            <el-table-column prop="id" label="ID" width="60" />
            <el-table-column
              prop="roomNumber"
              label="房间编号"
              min-width="120"
            />
            <el-table-column prop="roomName" label="房间名称" min-width="150" />
            <el-table-column prop="location" label="位置" min-width="150" />
            <el-table-column prop="status" label="状态" width="100">
              <template #default="{ row }">
                <el-tag :type="getRoomStatusType(row.status)">
                  {{ getRoomStatusText(row.status) }}
                </el-tag>
              </template>
            </el-table-column>
            <el-table-column label="管理员数量" width="120" align="center">
              <template #default="{ row }">
                <el-tag type="success">{{
                  getRoomManagers(row).length
                }}</el-tag>
              </template>
            </el-table-column>
            <el-table-column label="负责管理员" min-width="300">
              <template #default="{ row }">
                <el-tag
                  v-for="manager in getRoomManagers(row)"
                  :key="manager.id"
                  style="margin-right: 8px; margin-bottom: 4px"
                >
                  {{ manager.fullName }} ({{ manager.username }})
                </el-tag>
                <span
                  v-if="getRoomManagers(row).length === 0"
                  style="color: #999"
                  >暂无</span
                >
              </template>
            </el-table-column>
            <el-table-column label="操作" width="180" fixed="right">
              <template #default="{ row }">
                <el-button
                  size="small"
                  type="primary"
                  @click="handleEditRoomManagers(row)"
                >
                  设置管理员
                </el-button>
                <el-button
                  size="small"
                  type="danger"
                  @click="handleClearRoomManagers(row)"
                  v-if="getRoomManagers(row).length > 0"
                >
                  清空
                </el-button>
              </template>
            </el-table-column>
          </el-table>
        </el-tab-pane>
      </el-tabs>
    </el-card>

    <!-- 管理员房间绑定对话框（从管理员角度） -->
    <ManagementDialog
      v-model="managerBindingDialogVisible"
      title="设置管理员房间"
      :busy="actionSaving"
      :error="managementError"
      :summary="selectedManager?.fullName || selectedManager?.username"
      :summary-detail="`已选 ${selectedRoomIds.length} 个房间`"
      description="搜索并勾选需要关联的对象，检查新增和移除数量后保存。"
      submit-label="保存设置"
      @submit="handleSaveManagerRooms"
    >
      <template #default="{ step }">
        <ResourcePicker
          v-model="selectedRoomIds"
          :options="
            rooms.map((r) => ({
              id: r.id,
              label: `${r.roomName} (${r.roomNumber})`
            }))
          "
        />
      </template>
    </ManagementDialog>

    <!-- 房间管理员绑定对话框（从房间角度） -->
    <ManagementDialog
      v-model="roomManagerBindingDialogVisible"
      title="设置房间管理员"
      :busy="actionSaving"
      :error="managementError"
      :summary="selectedRoom?.roomName"
      :summary-detail="`已选 ${selectedManagerIds.length} 位管理员`"
      description="搜索并勾选需要关联的对象，检查新增和移除数量后保存。"
      submit-label="保存设置"
      @submit="handleSaveRoomManagers"
    >
      <template #default="{ step }">
        <ResourcePicker
          v-model="selectedManagerIds"
          :options="
            reservationManagers.map((u) => ({
              id: u.id,
              label: `${u.fullName || u.username} (${u.username})`
            }))
          "
        />
      </template>
    </ManagementDialog>

    <!-- 添加/编辑房间对话框 -->
    <ManagementDialog
      v-model="roomDialogVisible"
      :title="roomForm.id ? '编辑房间' : '添加房间'"
      :busy="actionSaving"
      :error="managementError"
      :validate-step="validateRoom"
      :summary="roomForm.roomName || '未命名房间'"
      :summary-detail="
        roomForm.roomNumber
          ? `房间编号 ${roomForm.roomNumber} · 容纳 ${roomForm.capacity ?? '—'} 人`
          : '先填写编号、名称和容纳人数'
      "
      description="先填写房间基本信息，再补充位置和使用说明。"
      submit-label="保存房间"
      @submit="handleSaveRoom"
    >
      <template #default="{ step }">
        <el-form :model="roomForm" label-position="top" @submit.prevent>
          <section class="management-grid">
            <el-form-item label="房间编号" required>
              <el-input v-model="roomForm.roomNumber" placeholder="例如 101" />
            </el-form-item>
            <el-form-item label="房间名称" required>
              <el-input
                v-model="roomForm.roomName"
                placeholder="例如 创新讨论室"
              />
            </el-form-item>
            <el-form-item label="容纳人数" required>
              <el-input-number
                v-model="roomForm.capacity"
                :min="1"
                :precision="0"
              />
            </el-form-item>
            <el-form-item label="位置（选填）">
              <el-input
                v-model="roomForm.location"
                placeholder="例如 工坊一层"
              />
            </el-form-item>
            <el-form-item label="状态">
              <el-select v-model="roomForm.status">
                <el-option label="可用" value="AVAILABLE" />
                <el-option label="维护中" value="MAINTENANCE" />
                <el-option label="不可用" value="UNAVAILABLE" />
              </el-select>
            </el-form-item>
            <el-form-item label="描述（选填）" class="management-wide">
              <el-input
                v-model="roomForm.description"
                placeholder="补充用途、设施或使用注意事项"
                type="textarea"
                :rows="3"
              />
            </el-form-item>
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
  ElAlert,
  ElButton,
  ElCard,
  ElCol,
  ElDescriptions,
  ElDescriptionsItem,
  ElDialog,
  ElForm,
  ElFormItem,
  ElIcon,
  ElInput,
  ElInputNumber,
  ElOption,
  ElRadioButton,
  ElRadioGroup,
  ElRow,
  ElSelect,
  ElTabPane,
  ElTable,
  ElTableColumn,
  ElTabs,
  ElTag
} from 'element-plus'
import { useSingleFlight } from '@/composables/useSingleFlight'
const { busy: actionSaving, guard: guardAction } = useSingleFlight()
import { notifyError } from '@/utils/ux'
import ResourcePicker from '@/components/ResourcePicker.vue'
import { ref, onMounted, computed, watch } from 'vue'
import { ElMessage, ElMessageBox } from 'element-plus'
import { getRooms, createRoom, updateRoom, deleteRoom } from '@/api/rooms'
import { getUsers, assignManagedRooms } from '@/api/users'
import { useAuthStore } from '@/stores/auth'

const authStore = useAuthStore()
const userRole = computed(() => authStore.state.user?.role)
const isSystemAdmin = computed(() => userRole.value === 'SYSTEM_ADMIN')

const activeTab = ref('rooms')
const rooms = ref([])
const reservationManagers = ref([])
const roomDialogVisible = ref(false)
const managerBindingDialogVisible = ref(false)
const roomManagerBindingDialogVisible = ref(false)
const selectedManager = ref(null)
const selectedRoom = ref(null)
const selectedRoomIds = ref([])
const selectedManagerIds = ref([])
const bindingViewMode = ref('manager') // 'manager' 或 'room'
const bindingSearchKeyword = ref('')
const managersLoading = ref(false)
const roomsLoading = ref(false)

const roomForm = ref({
  id: null,
  roomNumber: '',
  roomName: '',
  capacity: 1,
  location: '',
  status: 'AVAILABLE',
  description: ''
})

const loadRooms = async () => {
  try {
    roomsLoading.value = true
    const res = await getRooms()
    // 保留managers字段，但清理其中的循环引用
    rooms.value = (res.data || []).map((room) => {
      const cleanRoom = {
        id: room.id,
        roomNumber: room.roomNumber,
        roomName: room.roomName,
        capacity: room.capacity,
        location: room.location,
        status: room.status,
        description: room.description,
        createdAt: room.createdAt,
        updatedAt: room.updatedAt
      }

      // 清理managers字段，只保留基本信息，避免循环引用
      if (room.managers && Array.isArray(room.managers)) {
        cleanRoom.managers = room.managers.map((manager) => ({
          id: manager.id,
          username: manager.username,
          fullName: manager.fullName || '',
          email: manager.email || '',
          phone: manager.phone || '',
          department: manager.department || '',
          role: manager.role,
          active: manager.active
          // 不包含managedRooms字段，避免循环引用
        }))
      } else {
        cleanRoom.managers = []
      }

      return cleanRoom
    })
  } catch (error) {
    console.error('加载房间列表失败:', error)
    notifyError(error, '加载房间列表失败')
  } finally {
    roomsLoading.value = false
  }
}

const showAddRoomDialog = () => {
  roomForm.value = {
    id: null,
    roomNumber: '',
    roomName: '',
    capacity: 1,
    location: '',
    status: 'AVAILABLE',
    description: ''
  }
  roomDialogVisible.value = true
}

const handleEditRoom = (row) => {
  roomForm.value = { ...row }
  roomDialogVisible.value = true
}

const handleSaveRoom = guardAction(async () => {
  managementError.value = ''
  if (
    !roomForm.value.roomNumber.trim() ||
    !roomForm.value.roomName.trim() ||
    !(roomForm.value.capacity > 0)
  ) {
    ElMessage.warning('请填写房间编号、名称和有效容量')
    return
  }
  try {
    if (roomForm.value.id) {
      await updateRoom(roomForm.value.id, roomForm.value)
      ElMessage.success('房间更新成功')
    } else {
      await createRoom(roomForm.value)
      ElMessage.success('房间创建成功')
    }
    roomDialogVisible.value = false
    loadRooms()
  } catch (error) {
    managementError.value = errorText(error, '保存失败，请稍后重试')
    notifyError(error, '操作失败')
  }
})

const handleDeleteRoom = async (row) => {
  try {
    await ElMessageBox.confirm('确定要删除此房间吗？', '提示', {
      type: 'warning'
    })
    await deleteRoom(row.id)
    ElMessage.success('删除成功')
    loadRooms()
  } catch (error) {
    if (error !== 'cancel') {
      notifyError(error, '删除失败')
    }
  }
}

const getRoomStatusType = (status) => {
  const types = {
    AVAILABLE: 'success',
    MAINTENANCE: 'warning',
    UNAVAILABLE: 'danger'
  }
  return types[status] || ''
}

const getRoomStatusText = (status) => {
  const texts = {
    AVAILABLE: '可用',
    MAINTENANCE: '维护中',
    UNAVAILABLE: '不可用'
  }
  return texts[status] || status
}

// 获取部门名称（处理部门可能是对象或字符串的情况）
const getDepartmentName = (department) => {
  if (!department) return '-'
  if (typeof department === 'string') return department
  if (typeof department === 'object') {
    return department.deptName || department.name || department.code || '-'
  }
  return '-'
}

// 加载预约设备管理员列表
const loadReservationManagers = async () => {
  if (!isSystemAdmin.value) return
  try {
    managersLoading.value = true
    const res = await getUsers()
    const allManagers = (res.data || []).filter(
      (user) => user.role === 'RESERVATION_MANAGER' && user.active
    )
    // 清理管理员数据，确保managedRooms字段是干净的
    reservationManagers.value = allManagers.map((manager) => ({
      id: manager.id,
      username: manager.username,
      fullName: manager.fullName,
      // 支持多部门：优先使用departments数组，如果没有则使用department（兼容旧数据）
      departments:
        manager.departments && Array.isArray(manager.departments)
          ? manager.departments
          : manager.department
            ? [manager.department]
            : [],
      department: manager.department, // 保留用于兼容
      phone: manager.phone,
      email: manager.email,
      active: manager.active,
      role: manager.role,
      // 清理managedRooms，只保留基本信息
      managedRooms: (manager.managedRooms || []).map((room) => ({
        id: room.id,
        roomNumber: room.roomNumber,
        roomName: room.roomName,
        location: room.location,
        status: room.status
        // 不包含managers字段，避免循环引用
      }))
    }))
  } catch (error) {
    console.error('加载管理员列表失败:', error)
    notifyError(error, '加载管理员列表失败')
  } finally {
    managersLoading.value = false
  }
}

// 获取管理员已管理的房间（优先从manager.managedRooms获取，如果没有则从房间列表反向查找）
const getManagedRooms = (manager) => {
  if (!manager || !manager.id) return []

  // 方法1: 优先从manager.managedRooms获取
  if (
    manager.managedRooms &&
    Array.isArray(manager.managedRooms) &&
    manager.managedRooms.length > 0
  ) {
    return manager.managedRooms
  }

  // 方法2: 从房间列表反向查找（通过managers字段）
  const managedRooms = []
  rooms.value.forEach((room) => {
    if (room.managers && Array.isArray(room.managers)) {
      const isManaged = room.managers.some((m) => m.id === manager.id)
      if (isManaged) {
        managedRooms.push({
          id: room.id,
          roomNumber: room.roomNumber,
          roomName: room.roomName,
          location: room.location,
          status: room.status
        })
      }
    }
  })

  return managedRooms
}

// 获取房间的管理员（优先使用后端返回的managers字段，如果没有则反向查找）
const getRoomManagers = (room) => {
  if (!room || !room.id) return []

  // 优先使用后端返回的managers字段（如果存在且有效）
  if (
    room.managers &&
    Array.isArray(room.managers) &&
    room.managers.length > 0
  ) {
    // 清理数据，只返回基本信息，避免循环引用
    return room.managers.map((manager) => ({
      id: manager.id,
      username: manager.username,
      fullName: manager.fullName || '',
      departments:
        manager.departments && Array.isArray(manager.departments)
          ? manager.departments
          : manager.department
            ? [manager.department]
            : [],
      department: manager.department, // 保留用于兼容
      phone: manager.phone || ''
    }))
  }

  // 如果后端没有返回managers字段，则通过管理员列表反向查找
  const managers = []
  reservationManagers.value.forEach((manager) => {
    const managedRooms = getManagedRooms(manager)
    if (managedRooms.some((r) => r.id === room.id)) {
      managers.push({
        id: manager.id,
        username: manager.username,
        fullName: manager.fullName || '',
        departments:
          manager.departments ||
          (manager.department ? [manager.department] : []),
        department: manager.department, // 保留用于兼容
        phone: manager.phone || ''
      })
    }
  })
  return managers
}

// 计算总绑定关系数
const totalBindings = computed(() => {
  let count = 0
  reservationManagers.value.forEach((manager) => {
    count += getManagedRooms(manager).length
  })
  return count
})

// 计算已分配管理员的房间数
const roomsWithManagers = computed(() => {
  return rooms.value.filter((room) => getRoomManagers(room).length > 0).length
})

// 过滤管理员列表（用于搜索）
const filteredManagers = computed(() => {
  if (!bindingSearchKeyword.value) {
    return reservationManagers.value
  }
  const keyword = bindingSearchKeyword.value.toLowerCase()
  return reservationManagers.value.filter((manager) => {
    // 处理多个部门
    const deptNames =
      manager.departments && manager.departments.length > 0
        ? manager.departments.map((dept) =>
            getDepartmentName(dept).toLowerCase()
          )
        : [getDepartmentName(manager.department).toLowerCase()]
    const matchesDept = deptNames.some((name) => name.includes(keyword))

    return (
      manager.username?.toLowerCase().includes(keyword) ||
      manager.fullName?.toLowerCase().includes(keyword) ||
      matchesDept ||
      getManagedRooms(manager).some(
        (room) =>
          room.roomName?.toLowerCase().includes(keyword) ||
          room.roomNumber?.toLowerCase().includes(keyword)
      )
    )
  })
})

// 过滤房间列表（用于搜索）
const filteredRoomsForBinding = computed(() => {
  if (!bindingSearchKeyword.value) {
    return rooms.value
  }
  const keyword = bindingSearchKeyword.value.toLowerCase()
  return rooms.value.filter((room) => {
    const roomManagers = getRoomManagers(room)
    return (
      room.roomName?.toLowerCase().includes(keyword) ||
      room.roomNumber?.toLowerCase().includes(keyword) ||
      room.location?.toLowerCase().includes(keyword) ||
      roomManagers.some(
        (manager) =>
          manager.username?.toLowerCase().includes(keyword) ||
          manager.fullName?.toLowerCase().includes(keyword)
      )
    )
  })
})

// 搜索处理
const handleBindingSearch = () => {
  // 搜索逻辑已在computed中实现
}

// 编辑管理员的房间绑定
const handleEditManagerRooms = (manager) => {
  selectedManager.value = manager

  // 获取当前已管理的房间ID列表
  // 优先从manager.managedRooms获取，如果没有则从房间列表反向查找
  let managedRoomIds = []

  // 方法1: 从manager.managedRooms获取
  const managedRooms = getManagedRooms(manager)
  if (managedRooms && managedRooms.length > 0) {
    managedRoomIds = managedRooms.map((room) => room.id)
  } else {
    // 方法2: 从房间列表反向查找（通过managers字段）
    managedRoomIds = rooms.value
      .filter((room) => {
        if (!room.managers || !Array.isArray(room.managers)) return false
        return room.managers.some((m) => m.id === manager.id)
      })
      .map((room) => room.id)
  }

  selectedRoomIds.value = managedRoomIds
  managerBindingDialogVisible.value = true
}

// 保存管理员的房间绑定
const handleSaveManagerRooms = guardAction(async () => {
  managementError.value = ''
  if (!selectedManager.value) return

  try {
    const res = await assignManagedRooms(
      selectedManager.value.id,
      selectedRoomIds.value
    )
    ElMessage.success('房间绑定设置成功')
    managerBindingDialogVisible.value = false

    // 更新当前管理员对象的managedRooms字段（如果后端返回了的话）
    if (res.data && res.data.managedRooms) {
      const managerIndex = reservationManagers.value.findIndex(
        (m) => m.id === selectedManager.value.id
      )
      if (managerIndex !== -1) {
        reservationManagers.value[managerIndex].managedRooms =
          res.data.managedRooms
      }
    } else {
      // 如果后端没有返回managedRooms，重新加载管理员列表和房间列表
      await loadReservationManagers()
      await loadRooms()
    }
  } catch (error) {
    managementError.value = errorText(error, '保存失败，请稍后重试')
    notifyError(
      error,
      '保存失败：' +
        (error.response?.data?.message || error.message || '未知错误')
    )
  }
})

// 从管理员移除房间
const handleRemoveRoomFromManager = async (manager, room) => {
  try {
    const currentRoomIds = getManagedRooms(manager).map((r) => r.id)
    const newRoomIds = currentRoomIds.filter((id) => id !== room.id)
    await assignManagedRooms(manager.id, newRoomIds)
    ElMessage.success('已移除房间')
    await loadReservationManagers()
    await loadRooms()
  } catch (error) {
    notifyError(error, '操作失败')
  }
}

// 清空管理员的所有房间
const handleClearManagerRooms = async (manager) => {
  try {
    await ElMessageBox.confirm(
      `确定要清空管理员"${manager.fullName}"的所有房间绑定吗？`,
      '提示',
      { type: 'warning' }
    )
    await assignManagedRooms(manager.id, [])
    ElMessage.success('已清空所有房间绑定')
    await loadReservationManagers()
    await loadRooms()
  } catch (error) {
    if (error !== 'cancel') {
      notifyError(error, '操作失败')
    }
  }
}

// 编辑房间的管理员
const handleEditRoomManagers = (room) => {
  // 创建一个干净的房间对象，避免循环引用
  selectedRoom.value = {
    id: room.id,
    roomNumber: room.roomNumber,
    roomName: room.roomName,
    location: room.location,
    status: room.status
  }
  // 获取当前管理该房间的管理员ID列表
  selectedManagerIds.value = getRoomManagers(room).map((manager) => manager.id)
  roomManagerBindingDialogVisible.value = true
}

// 保存房间的管理员绑定
const handleSaveRoomManagers = guardAction(async () => {
  managementError.value = ''
  if (!selectedRoom.value || !selectedRoom.value.id) return

  try {
    // 获取当前管理该房间的管理员ID列表（通过反向查找）
    const currentManagerIds = getRoomManagers(selectedRoom.value).map(
      (m) => m.id
    )
    const toAdd = selectedManagerIds.value.filter(
      (id) => !currentManagerIds.includes(id)
    )
    const toRemove = currentManagerIds.filter(
      (id) => !selectedManagerIds.value.includes(id)
    )

    // 批量更新
    const promises = []
    const roomId = selectedRoom.value.id

    // 为需要添加的管理员添加房间
    for (const managerId of toAdd) {
      const manager = reservationManagers.value.find((m) => m.id === managerId)
      if (manager) {
        const currentRoomIds = getManagedRooms(manager).map((r) => r.id)
        if (!currentRoomIds.includes(roomId)) {
          promises.push(
            assignManagedRooms(managerId, [...currentRoomIds, roomId])
          )
        }
      }
    }

    // 为需要移除的管理员移除房间
    for (const managerId of toRemove) {
      const manager = reservationManagers.value.find((m) => m.id === managerId)
      if (manager) {
        const currentRoomIds = getManagedRooms(manager).map((r) => r.id)
        const newRoomIds = currentRoomIds.filter((id) => id !== roomId)
        promises.push(assignManagedRooms(managerId, newRoomIds))
      }
    }

    if (promises.length > 0) {
      const outcomes = await Promise.allSettled(promises)
      await Promise.all([loadReservationManagers(), loadRooms()])
      if (outcomes.some((result) => result.status === 'rejected'))
        throw new Error('部分绑定保存失败，已刷新当前关系，请检查后重试')
    }
    ElMessage.success('管理员绑定设置成功')
    roomManagerBindingDialogVisible.value = false
    // 重新加载数据
    await loadReservationManagers()
    await loadRooms()
  } catch (error) {
    managementError.value = errorText(error, '保存失败，请稍后重试')
    console.error('保存失败:', error)
    notifyError(
      error,
      '保存失败：' +
        (error.response?.data?.message || error.message || '未知错误')
    )
  }
})

// 从房间移除管理员
const handleRemoveManagerFromRoom = async (room, manager) => {
  try {
    // 找到完整的管理员对象
    const fullManager = reservationManagers.value.find(
      (m) => m.id === manager.id
    )
    if (!fullManager) {
      ElMessage.error('管理员不存在')
      return
    }
    const currentRoomIds = getManagedRooms(fullManager).map((r) => r.id)
    const newRoomIds = currentRoomIds.filter((id) => id !== room.id)
    await assignManagedRooms(fullManager.id, newRoomIds)
    ElMessage.success('已移除管理员')
    await loadReservationManagers()
    await loadRooms()
  } catch (error) {
    console.error('移除失败:', error)
    notifyError(
      error,
      '操作失败：' +
        (error.response?.data?.message || error.message || '未知错误')
    )
  }
}

// 清空房间的所有管理员
const handleClearRoomManagers = async (room) => {
  try {
    await ElMessageBox.confirm(
      `确定要清空房间"${room.roomName}"的所有管理员绑定吗？`,
      '提示',
      { type: 'warning' }
    )
    const managers = getRoomManagers(room)
    const promises = managers.map((managerInfo) => {
      // 找到完整的管理员对象
      const fullManager = reservationManagers.value.find(
        (m) => m.id === managerInfo.id
      )
      if (!fullManager) return Promise.resolve()
      const currentRoomIds = getManagedRooms(fullManager).map((r) => r.id)
      const newRoomIds = currentRoomIds.filter((id) => id !== room.id)
      return assignManagedRooms(fullManager.id, newRoomIds)
    })
    const outcomes = await Promise.allSettled(promises)
    await Promise.all([loadReservationManagers(), loadRooms()])
    if (outcomes.some((result) => result.status === 'rejected'))
      throw new Error('部分绑定保存失败，已刷新当前关系，请检查后重试')
    ElMessage.success('已清空所有管理员绑定')
    await loadReservationManagers()
    await loadRooms()
  } catch (error) {
    if (error !== 'cancel') {
      console.error('清空失败:', error)
      notifyError(
        error,
        '操作失败：' +
          (error.response?.data?.message || error.message || '未知错误')
      )
    }
  }
}

const validateRoom = () => {
  if (!roomForm.value.roomNumber?.trim()) return '请填写房间编号'
  if (!roomForm.value.roomName?.trim()) return '请填写房间名称'
  if (!Number.isInteger(roomForm.value.capacity) || roomForm.value.capacity < 1)
    return '容纳人数必须为大于零的整数'
  return true
}
watch(
  () => [
    roomDialogVisible.value,
    managerBindingDialogVisible.value,
    roomManagerBindingDialogVisible.value
  ],
  () => {
    managementError.value = ''
  }
)

onMounted(() => {
  loadRooms()
  if (isSystemAdmin.value) {
    loadReservationManagers()
  }
})
</script>

<style scoped>
.room-management {
  padding: 20px;
}
</style>
