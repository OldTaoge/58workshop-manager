const occupying = new Set(['PENDING', 'CONFIRMED', 'IN_USE', 'COMPLETED'])

export function dayWindow(now = Date.now()) {
  const start = new Date(now); start.setHours(0, 0, 0, 0)
  const end = new Date(start); end.setDate(end.getDate() + 1)
  return { start: start.getTime(), end: end.getTime() }
}

// Merge before drawing so concurrent/adjacent records do not double-count room time.
export function roomDayTimeline(roomId, occupancy, now = Date.now()) {
  if (!Array.isArray(occupancy)) return null
  const { start, end } = dayWindow(now)
  const intervals = occupancy
    .filter(item => Number(item.roomId) === Number(roomId) && occupying.has(item.status))
    .map(item => [Math.max(start, new Date(item.startTime).getTime()), Math.min(end, new Date(item.endTime).getTime())])
    .filter(([from, to]) => Number.isFinite(from) && Number.isFinite(to) && from < to)
    .sort((a, b) => a[0] - b[0])
  const merged = []
  for (const [from, to] of intervals) {
    const previous = merged.at(-1)
    if (previous && from <= previous[1]) previous[1] = Math.max(previous[1], to)
    else merged.push([from, to])
  }
  return merged.map(([from, to]) => ({ start: from, end: to, left: (from - start) / (end - start) * 100, width: (to - from) / (end - start) * 100 }))
}

export function workstationCounts(responses) {
  const statuses = ['AVAILABLE', 'OCCUPIED', 'MAINTENANCE', 'UNAVAILABLE']
  const counts = responses.map(result => result.data?.totalElements)
  if (counts.length !== 5 || counts.some(value => !Number.isInteger(value) || value < 0) || counts.slice(1).reduce((sum, n) => sum + n, 0) > counts[0]) throw new Error('工位统计暂不可用')
  return { total: counts[0], ...Object.fromEntries(statuses.map((state, i) => [state, counts[i + 1]])), other: counts[0] - counts.slice(1).reduce((sum, n) => sum + n, 0) }
}

export function stateDistribution(items, definitions) {
  if (!Array.isArray(items)) return null
  const known = new Set(definitions.map(item => item.key))
  return [...definitions.map(item => ({ ...item, count: items.filter(row => row.status === item.key).length })),
    { key: 'OTHER', label: '其他', tone: 'muted', count: items.filter(row => !known.has(row.status)).length }]
}

export function displayPage(items, index, size) {
  const pages = Math.max(1, Math.ceil(items.length / size))
  const page = ((index % pages) + pages) % pages
  return { items: items.slice(page * size, (page + 1) * size), page, pages }
}
