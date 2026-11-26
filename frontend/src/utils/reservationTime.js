const stamp = value => value == null ? NaN : new Date(value).getTime()

export function overlapsReservation(records, start, end) {
  const from = stamp(start), to = stamp(end)
  if (!Number.isFinite(from) || !Number.isFinite(to) || to <= from) return false
  return records.some(record => ['PENDING', 'CONFIRMED', 'IN_USE'].includes(record.status)
    && stamp(record.startTime) < to && stamp(record.endTime) > from)
}

export function buildScheduleSlots(day, records, durationMinutes = 30, now = Date.now()) {
  if (!Number.isFinite(stamp(day))) return []
  const limit = new Date(day); limit.setHours(22, 0, 0, 0)
  const duration = Number.isFinite(durationMinutes) && durationMinutes > 0 ? durationMinutes : 30
  return Array.from({ length: 28 }, (_, index) => {
    const start = new Date(day); start.setHours(8 + Math.floor(index / 2), (index % 2) * 30, 0, 0)
    const end = new Date(start.getTime() + duration * 60000)
    const halfHourEnd = new Date(start.getTime() + 30 * 60000)
    const busy = overlapsReservation(records, start, halfHourEnd)
    const past = start.getTime() <= now
    const tooShort = !busy && (end > limit || overlapsReservation(records, start, end))
    return { start, end, busy, past, tooShort,
      label: `${String(start.getHours()).padStart(2, '0')}:${String(start.getMinutes()).padStart(2, '0')}` }
  })
}
