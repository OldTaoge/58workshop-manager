export function dateRangeError(from, to) {
  return from && to && from > to ? '开始日期不能晚于结束日期，请调整日期筛选' : ''
}

export function matchesDateRange(start, end, from, to) {
  if (dateRangeError(from, to)) return false
  const first = from ? new Date(`${from}T00:00:00`).getTime() : -Infinity
  const last = to ? new Date(`${to}T00:00:00`) : null
  if (last) last.setDate(last.getDate() + 1)
  return (!end || new Date(end).getTime() > first) && new Date(start).getTime() < (last?.getTime() ?? Infinity)
}
