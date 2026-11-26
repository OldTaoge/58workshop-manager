<template>
  <div class="home resource-overview">
    <header class="overview-heading">
      <div>
        <p class="overview-eyebrow">58创新创业工坊 · {{ today }}</p>
        <h2>工坊资源总览</h2>
        <p class="overview-subtitle">集中查看房间、设备、工位与耗材的配置和可用情况</p>
      </div>
      <div class="heading-actions">
        <el-button class="display-entry" @click="go('/dashboard')"><el-icon><Monitor /></el-icon>大屏展示</el-button>
        <span class="updated-at" aria-live="polite">{{ loading ? '正在刷新资源状态…' : lastRefresh ? `${hasResourceErrors ? '最近检查' : '最近刷新'} ${timeOnly(lastRefresh)}${hasResourceErrors ? ' · 部分数据未更新' : ''}` : '正在读取资源…' }}</span>
        <el-button :icon="Refresh" :loading="loading" @click="loadDashboard">刷新总览</el-button>
      </div>
    </header>

    <section class="resource-cards" aria-label="四类资源总量与状态分布" :aria-busy="loading">
      <el-card v-for="resource in resourceCards" :key="resource.key" class="resource-summary" shadow="never">
        <div class="resource-title">
          <span class="resource-name"><el-icon><component :is="resource.icon" /></el-icon>{{ resource.title }}</span>
          <el-button link :aria-label="`查看${resource.title}`" @click="openResource(resource)"><el-icon><ArrowRight /></el-icon></el-button>
        </div>
        <div class="resource-total"><strong>{{ resource.total ?? '—' }}</strong><span>{{ resource.unit }}</span><span class="total-caption">资源总量</span></div>
        <div v-if="resource.total !== null && resource.total > 0" class="status-bar" role="img" :aria-label="distributionLabel(resource.segments)">
          <span v-for="segment in resource.segments.filter(s => s.count > 0)" :key="segment.label" :class="`tone-${segment.tone}`" :style="{ width: `${segment.count / resource.total * 100}%` }" />
        </div>
        <div v-else class="status-bar empty-bar" aria-hidden="true" />
        <div class="status-legend">
          <span v-for="segment in resource.segments" :key="segment.label"><i :class="`tone-${segment.tone}`" />{{ segment.label }} <b>{{ segment.count }}</b></span>
          <span v-if="resource.total === 0" class="muted">暂无资源</span>
        </div>
        <p v-if="resource.error" class="resource-error" role="status">{{ resource.error }}</p>
        <p v-else class="resource-caption">{{ resource.caption }}</p>
      </el-card>
    </section>

    <div class="overview-layout">
      <el-card ref="roomPanel" class="rooms-panel" shadow="never">
        <template #header>
          <div class="section-heading"><div><h3>房间状态看板</h3><p>一眼查看当前占用与接下来的可用时间</p></div><el-button link type="primary" @click="go('/room-reservation')">{{ isManager ? '预约管理' : '我的预约' }}<el-icon><ArrowRight /></el-icon></el-button></div>
        </template>
        <div class="room-toolbar">
          <div class="room-filters" aria-label="按房间状态筛选">
            <el-button v-for="filter in roomFilters" :key="filter.key" size="small" :type="roomFilter === filter.key ? 'primary' : ''" :aria-pressed="roomFilter === filter.key" @click="roomFilter = filter.key">{{ filter.label }} {{ filter.count }}</el-button>
          </div>
          <el-input v-model="roomKeyword" placeholder="搜索房间名称或编号" clearable aria-label="搜索房间" />
        </div>
        <el-alert v-if="errors.rooms || occupancyWarning" :title="errors.rooms || occupancyWarning" type="error" :closable="false" show-icon />
        <div v-loading="busy.rooms" class="room-board">
          <article v-for="room in displayedRooms" :key="room.id" class="room-tile" :class="`room-${room.overviewState}`">
            <div class="room-tile-heading"><h4>{{ room.roomName }}</h4><el-tag :type="roomTagType(room)" size="small">{{ roomStatusText(room) }}</el-tag></div>
            <p class="room-meta">{{ room.roomNumber || '未编号' }} · {{ room.location || '位置未填写' }} · {{ room.capacity ?? '—' }}人</p>
            <p class="room-availability">{{ roomAvailability(room) }}</p>
            <p class="room-next">{{ roomNextText(room) }}</p>
            <div class="room-actions"><el-button size="small" @click="scheduleRoom = room">查看日程</el-button><el-button size="small" type="primary" plain :disabled="room.status !== 'AVAILABLE'" @click="reserve(room)">预约房间</el-button></div>
          </article>
        </div>
        <el-empty v-if="!busy.rooms && !displayedRooms.length && !errors.rooms" :image-size="60" description="没有符合条件的房间" />
        <div v-if="filteredRooms.length > 6" class="expand-rooms"><el-button link type="primary" @click="showAllRooms = !showAllRooms">{{ showAllRooms ? '收起房间' : `展开全部 ${filteredRooms.length} 个房间` }}</el-button></div>
      </el-card>

      <aside class="overview-sidebar" aria-label="资源分布与关注项">
        <el-card shadow="never" class="attention-panel">
          <template #header><div class="section-heading"><div><h3>维护与库存关注</h3><p>需要关注的资源状态</p></div><el-icon class="attention-icon"><Warning /></el-icon></div></template>
          <div v-if="attentionItems.length" class="attention-list">
            <button v-for="item in attentionItems" :key="item.key" class="attention-item" @click="openAttention(item)"><span><i :class="`tone-${item.tone}`" />{{ item.label }}</span><span class="attention-count">{{ item.count }}{{ item.unit }}<el-icon><ArrowRight /></el-icon></span></button>
          </div>
          <p v-else class="quiet-state">{{ hasResourceErrors ? '部分资源信息未获取，暂无法确认完整状态' : loading ? '正在检查资源状态…' : '当前没有维护、故障或库存预警' }}</p>
          <div v-if="stock?.alerts.length" class="stock-alerts">
            <p class="subsection-label">库存较低的耗材</p>
            <div v-for="item in stock.alerts.slice(0, 3)" :key="item.id" class="stock-line"><span>{{ item.name }}</span><span :class="{ 'stock-empty': Number(item.availableQuantity) === 0 }">余 {{ item.availableQuantity }} {{ item.unit || '' }}</span></div>
          </div>
          <p v-if="attentionItems.length && hasResourceErrors" class="incomplete-note">部分数据未更新，以上为已获取的信息</p>
        </el-card>

        <el-card shadow="never" class="category-panel">
          <template #header><div class="section-heading"><div><h3>设备类别分布</h3><p>{{ equipment === null ? '设备信息暂未获取' : `${categories.length} 个类别 · ${equipment.length} 台设备` }}</p></div><el-button link type="primary" @click="go('/equipment', { state: 'all' })">全部设备</el-button></div></template>
          <p v-if="errors.equipment" class="resource-error">{{ errors.equipment }}</p>
          <div v-else v-loading="busy.equipment" class="category-list">
            <button v-for="category in categories" :key="category.category" class="category-row" @click="go('/equipment', { state: 'all', category: category.category })">
              <span class="category-name">{{ category.category }}<b>{{ category.total }}台</b></span>
              <span class="category-track" role="img" :aria-label="`${category.category}：可用${category.available}台，使用中${category.occupied}台，维护或损坏${category.attention}台，其他${category.other}台`"><i v-if="category.available" class="tone-available" :style="{width: `${category.available / category.total * 100}%`}" /><i v-if="category.occupied" class="tone-occupied" :style="{width: `${category.occupied / category.total * 100}%`}" /><i v-if="category.attention" class="tone-attention" :style="{width: `${category.attention / category.total * 100}%`}" /><i v-if="category.other" class="tone-muted" :style="{width: `${category.other / category.total * 100}%`}" /></span>
            </button>
            <p v-if="equipment?.length === 0" class="quiet-state">暂无设备</p>
          </div>
          <div v-if="categories.length" class="status-legend category-legend"><span><i class="tone-available" />可用</span><span><i class="tone-occupied" />使用中</span><span><i class="tone-attention" />维护/损坏</span><span><i class="tone-muted" />其他</span></div>
        </el-card>
      </aside>
    </div>

    <el-card class="announcement-panel" shadow="never">
      <template #header><div class="section-heading"><h3><el-icon><Bell /></el-icon>工坊公告</h3><el-button v-if="isManager" link type="primary" @click="go('/announcements')">管理公告</el-button></div></template>
      <el-alert v-if="errors.announcements" :title="errors.announcements" type="error" :closable="false" />
      <div v-else v-loading="busy.announcements"><p v-if="!announcements.length && !busy.announcements" class="quiet-state">暂无公告</p><el-collapse v-else><el-collapse-item v-for="item in announcements" :key="item.id" :name="item.id"><template #title><el-tag v-if="item.priority === 'HIGH'" type="danger" size="small">重要</el-tag><span class="announcement-title">{{ item.title }}</span><small>{{ formatDateTime(item.publishTime) }}</small></template><p class="announcement-content">{{ item.content }}</p></el-collapse-item></el-collapse></div>
    </el-card>
    <el-dialog :model-value="!!scheduleRoom" :title="`${scheduleRoom?.roomName || ''} · 预约日程`" width="800px" @close="scheduleRoom = null"><RoomSchedule v-if="scheduleRoom" :room-id="scheduleRoom.id" @select="slot => reserve(scheduleRoom, slot)" /></el-dialog>
  </div>
</template>

<script setup>
import { ElAlert, ElButton, ElCard, ElCollapse, ElCollapseItem, ElDialog, ElEmpty, ElIcon, ElInput, ElTag } from 'element-plus'
import { ArrowRight, Bell, Box, Grid, House, Monitor, Refresh, Warning } from '@element-plus/icons-vue'
import { computed, onBeforeUnmount, reactive, ref, watch } from 'vue'
import { useVisibleRefresh } from '@/composables/useVisibleRefresh'
import { useRouter } from 'vue-router'
import { useAuthStore } from '@/stores/auth'
import { getEquipment } from '@/api/equipment'
import { getConsumables } from '@/api/consumables'
import { getRooms, getRoomOccupancy, getRoomSchedule } from '@/api/rooms'
import { getPublishedAnnouncements } from '@/api/announcements'
import { getWorkstations } from '@/api/workstations'
import { buildRoomOverview, equipmentCategories, consumableOverview } from '@/utils/resourceOverview'
import RoomSchedule from '@/components/RoomSchedule.vue'
import { errorText, formatDateTime, toApiDate } from '@/utils/ux'

const router = useRouter()
const auth = useAuthStore()
const isManager = computed(() => ['SYSTEM_ADMIN', 'RESERVATION_MANAGER'].includes(auth.state.user?.role))
const clock = ref(Date.now())
const today = computed(() => new Date(clock.value).toLocaleDateString('zh-CN', { month: 'long', day: 'numeric', weekday: 'long' }))
const lastRefresh = ref(null)
const loading = ref(false)
const busy = reactive({ rooms: false, equipment: false, workstations: false, consumables: false, announcements: false })
const errors = reactive({ rooms: '', occupancy: '', equipment: '', workstations: '', consumables: '', announcements: '' })
const rooms = ref(null)
const occupancy = ref(null)
const occupancyUpdatedAt = ref(null)
const occupancyStale = computed(() => occupancyUpdatedAt.value !== null && clock.value - occupancyUpdatedAt.value >= 120000)
const occupancyWarning = computed(() => errors.occupancy || (occupancyStale.value ? '占用信息已过期，请刷新后确认空闲时段' : ''))
const currentOccupancy = computed(() => occupancyStale.value ? null : occupancy.value)
const equipment = ref(null)
const workstations = ref(null)
const consumables = ref(null)
const announcements = ref([])
const roomKeyword = ref('')
const roomFilter = ref('all')
const showAllRooms = ref(false)
const roomPanel = ref()
const scheduleRoom = ref(null)
const clockTimer = setInterval(() => { clock.value = Date.now() }, 30000)
onBeforeUnmount(() => clearInterval(clockTimer))
watch([roomKeyword, roomFilter], () => { showAllRooms.value = false })

const go = (path, query = {}) => router.push({ path, query })
const timeOnly = value => new Date(value).toLocaleTimeString('zh-CN', { hour12: false, hour: '2-digit', minute: '2-digit', second: '2-digit' })
const shortTime = value => {
  const date = new Date(value)
  const sameDay = date.toDateString() === new Date(clock.value).toDateString()
  const time = date.toLocaleTimeString('zh-CN', { hour12: false, hour: '2-digit', minute: '2-digit' })
  return `${sameDay ? '今日' : `${date.getMonth() + 1}/${date.getDate()}`} ${time}`
}
const reserve = (room, slot) => {
  if (room.status !== 'AVAILABLE') return
  scheduleRoom.value = null
  go('/room-reservation', { roomId: room.id, ...(slot ? { start: toApiDate(slot.startTime), end: toApiDate(slot.endTime) } : {}) })
}
const allRoomRows = computed(() => buildRoomOverview(rooms.value, currentOccupancy.value, clock.value))
const roomCounts = computed(() => allRoomRows.value.reduce((result, room) => { result[room.overviewState]++; return result }, { available: 0, occupied: 0, offline: 0, unknown: 0 }))
const roomFilters = computed(() => [
  { key: 'all', label: '全部', count: rooms.value?.length ?? '—' },
  { key: 'available', label: '空闲', count: rooms.value === null || currentOccupancy.value === null ? '—' : roomCounts.value.available },
  { key: 'occupied', label: '占用', count: rooms.value === null || currentOccupancy.value === null ? '—' : roomCounts.value.occupied },
  { key: 'offline', label: '维护/停用', count: rooms.value === null ? '—' : roomCounts.value.offline }
])
const filteredRooms = computed(() => allRoomRows.value.filter(room => (roomFilter.value === 'all' || room.overviewState === roomFilter.value) && `${room.roomName} ${room.roomNumber} ${room.location || ''}`.toLowerCase().includes(roomKeyword.value.trim().toLowerCase())))
const displayedRooms = computed(() => showAllRooms.value ? filteredRooms.value : filteredRooms.value.slice(0, 6))
const roomTagType = room => ({ available: 'success', occupied: 'primary', offline: 'warning', unknown: 'info' }[room.overviewState])
const roomStatusText = room => room.overviewState === 'offline' ? (room.status === 'MAINTENANCE' ? '维护中' : '不可预约') : room.overviewState === 'occupied' ? (room.current.status === 'PENDING' ? '待确认占用' : '使用中') : room.overviewState === 'unknown' ? '占用未知' : '当前空闲'
const roomAvailability = room => {
  if (room.overviewState === 'unknown') return '占用信息暂未获取'
  if (room.overviewState === 'offline') return '暂停开放预约'
  if (room.overviewState === 'occupied') return `占用至 ${shortTime(room.blockedUntil)}`
  return room.next ? `空闲至 ${shortTime(room.next.startTime)}` : '近期暂无预约占用'
}
const roomNextText = room => {
  if (room.overviewState === 'unknown') return '请刷新后查看日程'
  if (room.overviewState === 'offline') return '可查看日程或联系管理员'
  if (room.overviewState === 'occupied') return '查看日程，选择后续空闲时段'
  return room.next ? `下一占用：${shortTime(room.next.startTime)}—${shortTime(room.next.endTime)}` : '选择合适的时间发起预约'
}
const categories = computed(() => equipmentCategories(equipment.value))
const stock = computed(() => consumableOverview(consumables.value))
const equipmentCount = status => equipment.value?.filter(item => item.status === status).length ?? 0
const segment = (label, count, tone) => ({ label, count, tone })
const roomSegments = computed(() => [segment('空闲', roomCounts.value.available, 'available'), segment('占用', roomCounts.value.occupied, 'occupied'), segment('维护/停用', roomCounts.value.offline, 'attention'), segment('未知', roomCounts.value.unknown, 'muted')].filter(item => item.count > 0))
const equipmentSegments = computed(() => {
  if (equipment.value === null) return []
  const known = ['AVAILABLE', 'IN_USE', 'MAINTENANCE', 'DAMAGED']
  return [segment('可用', equipmentCount('AVAILABLE'), 'available'), segment('使用中', equipmentCount('IN_USE'), 'occupied'), segment('维护', equipmentCount('MAINTENANCE'), 'attention'), segment('损坏', equipmentCount('DAMAGED'), 'fault'), segment('报废/其他', equipment.value.filter(item => !known.includes(item.status)).length, 'muted')].filter(item => item.count > 0)
})
const workstationSegments = computed(() => workstations.value === null ? [] : [segment('可用', workstations.value.AVAILABLE, 'available'), segment('已占用', workstations.value.OCCUPIED, 'occupied'), segment('维护/停用', workstations.value.MAINTENANCE + workstations.value.UNAVAILABLE, 'attention'), segment('其他', workstations.value.other, 'muted')].filter(item => item.count > 0))
const stockSegments = computed(() => stock.value === null ? [] : [segment('库存正常', stock.value.stocked, 'available'), segment('库存偏低', stock.value.low, 'attention'), segment('已缺货', stock.value.empty, 'fault'), segment('数量未知', stock.value.unknown, 'muted')].filter(item => item.count > 0))
const resourceCards = computed(() => [
  { key: 'rooms', title: '房间', icon: House, total: rooms.value?.length ?? null, unit: '间', segments: roomSegments.value, error: errors.rooms || occupancyWarning.value, caption: '当前占用每分钟自动刷新', path: '/room-reservation' },
  { key: 'equipment', title: '设备', icon: Monitor, total: equipment.value?.length ?? null, unit: '台', segments: equipmentSegments.value, error: errors.equipment, caption: '含可用、使用中、维护及报废设备', path: '/equipment', query: { state: 'all' } },
  { key: 'workstations', title: '工位', icon: Grid, total: workstations.value?.total ?? null, unit: '个', segments: workstationSegments.value, error: errors.workstations, caption: '长期分配与可用工位整体分布', path: '/workstations' },
  { key: 'consumables', title: '耗材', icon: Box, total: stock.value?.total ?? null, unit: '种', segments: stockSegments.value, error: errors.consumables, caption: '按品种统计，各单位库存分别查看', path: '/equipment', query: { tab: 'consumables' } }
])
const distributionLabel = segments => segments.map(item => `${item.label}${item.count}`).join('，')
const hasResourceErrors = computed(() => occupancyStale.value || ['rooms', 'occupancy', 'equipment', 'workstations', 'consumables'].some(key => errors[key]))
const attentionItems = computed(() => {
  const items = []
  if (roomCounts.value.offline) items.push({ key: 'rooms', label: '房间维护或停用', count: roomCounts.value.offline, unit: '间', tone: 'attention' })
  for (const [status, label, tone] of [['DAMAGED', '设备损坏', 'fault'], ['MAINTENANCE', '设备维护中', 'attention']]) {
    const count = equipmentCount(status)
    if (count) items.push({ key: status, label, count, unit: '台', tone, path: '/equipment', query: { state: status } })
  }
  for (const [status, label] of [['MAINTENANCE', '工位维护中'], ['UNAVAILABLE', '工位不可用']]) {
    const count = workstations.value?.[status]
    if (count) items.push({ key: status + '-workstations', label, count, unit: '个', tone: 'attention', path: '/workstations', query: { status } })
  }
  if (stock.value?.empty) items.push({ key: 'empty', label: '耗材已缺货', count: stock.value.empty, unit: '种', tone: 'fault', path: '/equipment', query: { tab: 'consumables', stock: 'empty' } })
  if (stock.value?.low) items.push({ key: 'low', label: '耗材库存偏低', count: stock.value.low, unit: '种', tone: 'attention', path: '/equipment', query: { tab: 'consumables', stock: 'low' } })
  return items
})
const openAttention = item => {
  if (item.key === 'rooms') { roomKeyword.value = ''; roomFilter.value = 'offline'; roomPanel.value?.$el?.scrollIntoView({ block: 'start' }) }
  else go(item.path, item.query)
}
const openResource = resource => {
  if (resource.key === 'rooms') { roomKeyword.value = ''; roomFilter.value = 'all'; roomPanel.value?.$el?.scrollIntoView({ block: 'start' }) }
  else go(resource.path, resource.query)
}

const loadRoomSummary = async () => {
  busy.rooms = true; errors.rooms = ''; errors.occupancy = ''
  const start = new Date()
  const end = new Date(start); end.setDate(end.getDate() + 7)
  const [roomResult, occupancyResult] = await Promise.allSettled([getRooms({ silent: true }), getRoomSchedule({ startTime: toApiDate(start), endTime: toApiDate(end) })])
  if (roomResult.status === 'fulfilled') rooms.value = roomResult.value.data || []
  else { rooms.value = null; errors.rooms = '房间信息暂不可用，请刷新重试' }
  if (occupancyResult.status === 'fulfilled') { occupancy.value = occupancyResult.value.data || []; occupancyUpdatedAt.value = Date.now() }
  else { occupancy.value = null; errors.occupancy = '占用信息暂不可用，不能据此判断空闲' }
  busy.rooms = false
}
const loadEquipment = async () => {
  busy.equipment = true; errors.equipment = ''
  try { equipment.value = (await getEquipment({ silent: true })).data || [] }
  catch { equipment.value = null; errors.equipment = '设备信息暂不可用，请刷新重试' }
  finally { busy.equipment = false }
}
const loadWorkstations = async () => {
  busy.workstations = true; errors.workstations = ''
  try {
    const statuses = ['AVAILABLE', 'OCCUPIED', 'MAINTENANCE', 'UNAVAILABLE']
    const results = await Promise.all([getWorkstations({ page: 0, size: 1 }), ...statuses.map(status => getWorkstations({ page: 0, size: 1, status }))])
    const counts = results.map(result => result.data?.totalElements)
    if (counts.some(count => !Number.isInteger(count) || count < 0) || counts.slice(1).reduce((sum, count) => sum + count, 0) > counts[0]) throw new Error('工位状态统计不完整')
    workstations.value = { total: counts[0], ...Object.fromEntries(statuses.map((status, index) => [status, counts[index + 1]])), other: counts[0] - counts.slice(1).reduce((sum, count) => sum + count, 0) }
  } catch { workstations.value = null; errors.workstations = '工位统计暂不可用，请刷新重试' }
  finally { busy.workstations = false }
}
const loadConsumables = async () => {
  busy.consumables = true; errors.consumables = ''
  try { consumables.value = (await getConsumables({ silent: true })).data || [] }
  catch { consumables.value = null; errors.consumables = '耗材库存暂不可用，请刷新重试' }
  finally { busy.consumables = false }
}
const loadAnnouncements = async () => {
  busy.announcements = true; errors.announcements = ''
  try { announcements.value = (await getPublishedAnnouncements(5, { silent: true })).data || [] }
  catch (error) { errors.announcements = errorText(error, '公告加载失败') }
  finally { busy.announcements = false }
}
const loadDashboard = async () => {
  if (loading.value) return
  clock.value = Date.now()
  loading.value = true
  try { await Promise.allSettled([loadRoomSummary(), loadEquipment(), loadWorkstations(), loadConsumables(), loadAnnouncements()]); clock.value = Date.now(); lastRefresh.value = Date.now() }
  finally { loading.value = false }
}
useVisibleRefresh(loadDashboard)
</script>

<style scoped>
.resource-overview { --available: #57b77b; --occupied: #528fee; --attention: #e7aa48; --fault: #e57070; --unknown: #c1c8d1; padding: 20px; color: #303b4b; }
.overview-heading { display: flex; align-items: center; justify-content: space-between; gap: 20px; margin-bottom: 24px; }
.overview-eyebrow { font-size: 12px; color: #7d8897; margin: 0 0 7px; }
.overview-heading h2 { font-size: 25px; font-weight: 600; letter-spacing: .5px; margin: 0; }
.overview-subtitle { font-size: 13px; color: #7d8897; margin: 8px 0 0; }
.heading-actions { display: flex; gap: 14px; align-items: center; flex-wrap: wrap; justify-content: flex-end; }
.updated-at { color: #8b95a3; font-size: 12px; }
.resource-cards { display: grid; grid-template-columns: repeat(4, minmax(0, 1fr)); gap: 16px; margin-bottom: 22px; }
.resource-summary { border-radius: 10px; border-color: #e5eaf0; }
.resource-title { display: flex; align-items: center; justify-content: space-between; }
.resource-name { display: inline-flex; gap: 9px; align-items: center; color: #66758a; font-size: 14px; }
.resource-name .el-icon { font-size: 19px; color: #73869e; }
.resource-total { display: flex; align-items: baseline; gap: 6px; margin: 15px 0 18px; }
.resource-total strong { color: #263448; font-size: 34px; font-weight: 600; line-height: 1; font-variant-numeric: tabular-nums; }
.resource-total > span { color: #8a95a4; font-size: 13px; }
.resource-total .total-caption { margin-left: auto; font-size: 11px; }
.status-bar, .category-track { display: flex; height: 8px; border-radius: 4px; overflow: hidden; background: #f0f2f5; }
.status-bar > span, .category-track > i { display: block; height: 100%; flex-shrink: 0; }
.empty-bar { background: #eef1f5; }
.tone-available { background: var(--available); }
.tone-occupied { background: var(--occupied); }
.tone-attention { background: var(--attention); }
.tone-fault { background: var(--fault); }
.tone-muted { background: var(--unknown); }
.status-legend { display: flex; flex-wrap: wrap; gap: 7px 12px; margin-top: 12px; min-height: 18px; }
.status-legend > span { font-size: 12px; color: #788597; display: inline-flex; align-items: center; gap: 5px; }
.status-legend i, .attention-item i { width: 7px; height: 7px; border-radius: 50%; display: inline-block; flex-shrink: 0; }
.status-legend b { font-weight: 500; color: #485970; }
.resource-caption, .resource-error { font-size: 11px; line-height: 1.6; margin: 12px 0 0; }
.resource-caption { color: #99a2af; }
.resource-error { color: #c45b5b; }
.muted { color: #99a2af; }
.overview-layout { display: grid; grid-template-columns: minmax(0, 1.95fr) minmax(300px, 1fr); align-items: start; gap: 20px; }
.overview-layout > .el-card, .overview-sidebar > .el-card, .announcement-panel { border-radius: 10px; border-color: #e5eaf0; }
.overview-sidebar { display: grid; gap: 20px; min-width: 0; }
.section-heading { display: flex; align-items: center; justify-content: space-between; gap: 12px; }
.section-heading h3 { font-size: 15px; font-weight: 600; margin: 0; display: flex; align-items: center; gap: 8px; }
.section-heading p { font-size: 12px; color: #99a2af; margin: 5px 0 0; }
.section-heading .el-button { flex-shrink: 0; }
.section-heading .el-button .el-icon { margin-left: 3px; }
.room-toolbar { display: flex; align-items: center; flex-wrap: wrap; gap: 12px; margin-bottom: 18px; }
.room-filters { display: flex; gap: 6px; flex-wrap: wrap; }
.room-filters .el-button { margin: 0; }
.room-toolbar .el-input { width: 190px; margin-left: auto; }
.room-board { display: grid; grid-template-columns: repeat(2, minmax(0, 1fr)); gap: 14px; }
.room-tile { min-width: 0; border: 1px solid #e6ebf0; border-top: 3px solid var(--unknown); border-radius: 7px; padding: 16px; background: #fff; }
.room-available { border-top-color: var(--available); }
.room-occupied { border-top-color: var(--occupied); }
.room-offline { border-top-color: var(--attention); background: #fdfcf9; }
.room-tile-heading { display: flex; align-items: flex-start; justify-content: space-between; gap: 10px; }
.room-tile h4 { font-size: 15px; line-height: 1.5; font-weight: 600; margin: 0; overflow-wrap: anywhere; }
.room-tile-heading .el-tag { flex-shrink: 0; }
.room-meta { color: #909aa8; font-size: 12px; margin: 9px 0 20px; overflow-wrap: anywhere; }
.room-availability { font-size: 16px; color: #43546a; font-weight: 500; margin: 0 0 5px; }
.room-next { color: #99a2af; font-size: 11px; min-height: 32px; line-height: 1.5; margin: 0; }
.room-actions { display: flex; align-items: center; gap: 8px; margin-top: 12px; }
.room-actions .el-button { margin: 0; }
.expand-rooms { text-align: center; padding-top: 16px; }
.attention-icon { color: var(--attention); font-size: 20px; }
.attention-list { display: grid; gap: 2px; }
.attention-item { width: 100%; display: flex; justify-content: space-between; align-items: center; gap: 12px; border: 0; padding: 11px 0; background: transparent; cursor: pointer; color: #5e6d80; font: inherit; font-size: 13px; text-align: left; }
.attention-item > span { display: flex; align-items: center; gap: 8px; }
.attention-count { color: #34465d; white-space: nowrap; font-variant-numeric: tabular-nums; }
.attention-count .el-icon { color: #a8b0bc; }
.stock-alerts { border-top: 1px solid #edf0f4; padding-top: 13px; margin-top: 8px; }
.subsection-label { font-size: 11px; color: #99a2af; margin: 0 0 8px; }
.stock-line { display: flex; align-items: center; justify-content: space-between; gap: 10px; padding: 6px 0; color: #718095; font-size: 12px; }
.stock-line > span:first-child { overflow-wrap: anywhere; }
.stock-line > span:last-child { flex-shrink: 0; }
.stock-empty { color: #d16f6f; }
.incomplete-note { font-size: 11px; color: #a78550; margin-top: 12px; }
.quiet-state { color: #99a2af; font-size: 13px; padding: 5px 0; margin: 0; }
.category-list { display: grid; gap: 16px; }
.category-row { display: grid; width: 100%; gap: 8px; border: 0; padding: 0; text-align: left; background: transparent; cursor: pointer; font: inherit; }
.category-name { display: flex; justify-content: space-between; align-items: center; gap: 8px; font-size: 12px; color: #66758a; }
.category-name b { font-weight: 500; color: #43546a; }
.category-track { height: 6px; }
.category-legend { padding-top: 10px; border-top: 1px solid #edf0f4; margin-top: 16px; gap: 6px 10px; }
.category-legend > span { font-size: 11px; }
.announcement-panel { margin-top: 22px; }
.announcement-title { flex: 1; min-width: 0; text-align: left; padding: 0 12px; overflow-wrap: anywhere; }
.announcement-content { white-space: pre-wrap; line-height: 1.7; }
@media (max-width: 1200px) { .resource-cards { grid-template-columns: repeat(2, minmax(0, 1fr)); } .overview-layout { grid-template-columns: minmax(0, 1fr); } .overview-sidebar { grid-template-columns: repeat(2, minmax(0, 1fr)); } }
@media (max-width: 767px) { .overview-heading { align-items: flex-start; flex-direction: column; gap: 14px; margin: 8px 0 18px; } .overview-heading h2 { font-size: 23px; } .heading-actions { width: 100%; justify-content: space-between; gap: 8px; } .resource-cards { gap: 10px; margin-bottom: 16px; } .resource-total { flex-wrap: wrap; margin: 14px 0; } .resource-total strong { font-size: 29px; } .resource-total .total-caption { display: none; } .status-legend { gap: 6px 8px; } .resource-caption { display: none; } .resource-error { font-size: 12px; } .overview-layout { gap: 16px; } .overview-sidebar { grid-template-columns: 1fr; gap: 16px; } .section-heading { align-items: flex-start; } .section-heading h3 { font-size: 15px; } .section-heading p { line-height: 1.5; } .room-toolbar .el-input { width: 100%; } .room-board { grid-template-columns: 1fr; } .room-tile { padding: 14px; } .room-next { min-height: 0; } .room-meta { margin-bottom: 15px; } .room-actions .el-button { min-height: 36px; } .attention-item { min-height: 44px; } .announcement-panel { margin-top: 16px; } }
@media (max-width: 359px) { .resource-cards { grid-template-columns: 1fr; } }
</style>
