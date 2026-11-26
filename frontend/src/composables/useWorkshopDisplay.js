import { computed, onBeforeUnmount, reactive, ref } from 'vue'
import { getRooms, getRoomSchedule } from '@/api/rooms'
import { getEquipment } from '@/api/equipment'
import { getConsumables } from '@/api/consumables'
import { getPublishedAnnouncements } from '@/api/announcements'
import { getWorkstations } from '@/api/workstations'
import { toApiDate } from '@/utils/ux'
import { workstationCounts } from '@/utils/displayDashboard'
import { useVisibleRefresh } from './useVisibleRefresh'

export function useWorkshopDisplay(clock) {
  const keys = ['rooms', 'occupancy', 'equipment', 'workstations', 'consumables', 'announcements']
  const data = reactive(Object.fromEntries(keys.map(key => [key, null])))
  const errors = reactive(Object.fromEntries(keys.map(key => [key, ''])))
  const updated = reactive(Object.fromEntries(keys.map(key => [key, null])))
  const loading = ref(false)
  const checkedAt = ref(null)
  let disposed = false
  const fresh = key => updated[key] !== null && clock.value - updated[key] < 90000
  const values = computed(() => Object.fromEntries(keys.map(key => [key, fresh(key) ? data[key] : null])))
  const problems = computed(() => keys.filter(key => errors[key] || (updated[key] !== null && !fresh(key))))
  const labels = { rooms: '房间', occupancy: '预约占用', equipment: '设备', workstations: '工位', consumables: '耗材', announcements: '公告' }
  const problemText = computed(() => problems.value.map(key => labels[key]).join('、'))
  const read = async (key, request) => {
    try {
      const result = await request()
      if (disposed) return
      if (!Array.isArray(result) && key !== 'workstations') throw new Error('数据格式错误')
      data[key] = result
      errors[key] = ''
      updated[key] = Date.now()
    } catch {
      if (disposed) return
      data[key] = null
      errors[key] = `${labels[key]}暂不可用`
    }
  }
  const refresh = async () => {
    if (disposed || loading.value) return
    clock.value = Date.now()
    loading.value = true
    const start = new Date(); start.setHours(0, 0, 0, 0)
    const end = new Date(start); end.setDate(end.getDate() + 8)
    try {
      await Promise.allSettled([
        read('rooms', async () => (await getRooms({ silent: true })).data),
        read('occupancy', async () => (await getRoomSchedule({ startTime: toApiDate(start), endTime: toApiDate(end) })).data),
        read('equipment', async () => (await getEquipment({ silent: true })).data),
        read('consumables', async () => (await getConsumables({ silent: true })).data),
        read('announcements', async () => (await getPublishedAnnouncements(10, { silent: true })).data),
        read('workstations', async () => workstationCounts(await Promise.all([
          getWorkstations({ page: 0, size: 1 }),
          ...['AVAILABLE', 'OCCUPIED', 'MAINTENANCE', 'UNAVAILABLE'].map(status => getWorkstations({ page: 0, size: 1, status }))
        ])))
      ])
      if (!disposed) { checkedAt.value = Date.now(); clock.value = Date.now() }
    } finally { if (!disposed) loading.value = false }
  }
  useVisibleRefresh(refresh, 30000)
  onBeforeUnmount(() => { disposed = true })
  return { values, loading, checkedAt, problems, problemText, refresh }
}
