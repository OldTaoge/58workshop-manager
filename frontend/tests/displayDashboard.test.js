import test from 'node:test'
import assert from 'node:assert/strict'
import { dayWindow, displayPage, roomDayTimeline, stateDistribution, workstationCounts } from '../src/utils/displayDashboard.js'

const now = new Date('2030-03-01T10:00:00').getTime()
const booking = (startTime, endTime, status = 'CONFIRMED', roomId = 1) => ({ roomId, startTime, endTime, status })

test('display timeline merges overlap and clips cross-midnight reservations to the displayed day', () => {
  const result = roomDayTimeline(1, [
    booking('2030-02-28T23:00:00', '2030-03-01T02:00:00'),
    booking('2030-03-01T01:00:00', '2030-03-01T03:00:00', 'PENDING'),
    booking('2030-03-01T03:00:00', '2030-03-01T06:00:00', 'IN_USE'),
    booking('2030-03-01T18:00:00', '2030-03-02T01:00:00')
  ], now)
  assert.equal(result.length, 2)
  assert.deepEqual(result.map(item => [item.left, item.width]), [[0, 25], [75, 25]])
  assert.equal(result[1].end, dayWindow(now).end)
})

test('failed occupancy stays unknown while invalid, cancelled and other-room records are excluded but completed history remains visible', () => {
  assert.equal(roomDayTimeline(1, null, now), null)
  assert.deepEqual(roomDayTimeline(1, [
    booking('2030-03-01T10:00:00', '2030-03-01T11:00:00', 'CANCELLED'),
    booking('2030-03-01T10:00:00', '2030-03-01T11:00:00', 'COMPLETED'),
    booking('2030-03-01T10:00:00', '2030-03-01T11:00:00', 'CONFIRMED', 2),
    booking('invalid', '2030-03-01T11:00:00'),
    booking('2030-03-02T10:00:00', '2030-03-02T11:00:00')
  ], now), [{ start: new Date('2030-03-01T10:00:00').getTime(), end: new Date('2030-03-01T11:00:00').getTime(), left: 41.66666666666667, width: 4.166666666666666 }])
})

test('room rotation stays valid when the number of rooms shrinks or all resources are empty', () => {
  const rooms = Array.from({ length: 10 }, (_, i) => i + 1)
  assert.deepEqual(displayPage(rooms, 1, 6), { items: [7, 8, 9, 10], page: 1, pages: 2 })
  assert.deepEqual(displayPage(rooms.slice(0, 3), 3, 6), { items: [1, 2, 3], page: 0, pages: 1 })
  assert.deepEqual(displayPage([], 99, 6), { items: [], page: 0, pages: 1 })
  assert.equal(displayPage(rooms, -1, 6).page, 1)
})

test('equipment distribution accounts for retired and unfamiliar statuses without inventing availability', () => {
  const definitions = [{ key: 'AVAILABLE', label: '可用', tone: 'mint' }, { key: 'RETIRED', label: '已报废', tone: 'muted' }]
  assert.equal(stateDistribution(null, definitions), null)
  const result = stateDistribution([{ status: 'AVAILABLE' }, { status: 'RETIRED' }, { status: 'NEW_STATE' }], definitions)
  assert.deepEqual(result.map(item => [item.key, item.count]), [['AVAILABLE', 1], ['RETIRED', 1], ['OTHER', 1]])
})

test('workstation totals reject partial or inconsistent data and keep maintenance separate from available', () => {
  const response = values => values.map(totalElements => ({ data: { totalElements } }))
  assert.deepEqual(workstationCounts(response([10, 2, 4, 1, 2])), { total: 10, AVAILABLE: 2, OCCUPIED: 4, MAINTENANCE: 1, UNAVAILABLE: 2, other: 1 })
  assert.throws(() => workstationCounts(response([10, 8, 4, 0, 0])))
  assert.throws(() => workstationCounts(response([10, null, 4, 0, 0])))
  assert.throws(() => workstationCounts(response([10, 2, 4])))
})
