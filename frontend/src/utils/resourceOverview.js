const activeReservationStates = new Set(['PENDING', 'CONFIRMED', 'IN_USE', 'COMPLETED'])

// Occupancy is shared, anonymous data. A failed read must never imply an empty room.
export function buildRoomOverview(rooms, occupancy, now = Date.now()) {
  if (!Array.isArray(rooms)) return []
  const timestamp = new Date(now).getTime()
  return rooms.map(room => {
    if (room.status !== 'AVAILABLE') {
      return { ...room, overviewState: 'offline', current: null, next: null, blockedUntil: null }
    }
    if (!Array.isArray(occupancy)) {
      return { ...room, overviewState: 'unknown', current: null, next: null, blockedUntil: null }
    }
    const intervals = occupancy
      .filter(record => Number(record.roomId) === Number(room.id) && activeReservationStates.has(record.status))
      .map(record => ({ ...record, start: new Date(record.startTime).getTime(), end: new Date(record.endTime).getTime() }))
      .filter(record => Number.isFinite(record.start) && Number.isFinite(record.end) && record.start < record.end && record.end > timestamp)
      .sort((a, b) => a.start - b.start)
    const current = intervals.find(record => record.start <= timestamp)
    let blockedUntil = current?.end ?? null
    if (current) {
      for (const record of intervals) {
        if (record.start <= blockedUntil && record.end > blockedUntil) blockedUntil = record.end
      }
    }
    return { ...room, overviewState: current ? 'occupied' : 'available', current,
      blockedUntil, next: intervals.find(record => record.start > timestamp) || null }
  })
}

export function equipmentCategories(equipment) {
  if (!Array.isArray(equipment)) return []
  const groups = new Map()
  for (const item of equipment) {
    const category = item.category?.trim() || '未分类'
    if (!groups.has(category)) groups.set(category, { category, total: 0, available: 0, occupied: 0, attention: 0, other: 0 })
    const group = groups.get(category)
    group.total++
    if (item.status === 'AVAILABLE') group.available++
    else if (item.status === 'IN_USE') group.occupied++
    else if (['MAINTENANCE', 'DAMAGED'].includes(item.status)) group.attention++
    else group.other++
  }
  return [...groups.values()].sort((a, b) => b.total - a.total || a.category.localeCompare(b.category, 'zh-CN'))
}

export function consumableOverview(items) {
  if (!Array.isArray(items)) return null
  const result = { total: items.length, stocked: 0, low: 0, empty: 0, unknown: 0, alerts: [] }
  for (const item of items) {
    const state = consumableStockState(item)
    if (state === 'unknown') {
      result.unknown++
      continue
    }
    if (state === 'empty') { result.empty++; result.alerts.push(item) }
    else if (state === 'low') { result.low++; result.alerts.push(item) }
    else result.stocked++
  }
  result.alerts.sort((a, b) => Number(a.availableQuantity) - Number(b.availableQuantity))
  return result
}

export function consumableStockState(item) {
  const quantity = item?.availableQuantity
  if (quantity == null || quantity === '' || !Number.isFinite(Number(quantity)) || Number(quantity) < 0) return 'unknown'
  if (Number(quantity) === 0) return 'empty'
  return Number(quantity) <= Math.max(0, Number(item.warningStock) || 0) ? 'low' : 'stocked'
}

export const consumableStockLabel = state => ({ stocked: '库存正常', low: '库存偏低', empty: '已缺货', unknown: '数量未知' }[state])
export const consumableStockType = state => ({ stocked: 'success', low: 'warning', empty: 'danger', unknown: 'info' }[state])
