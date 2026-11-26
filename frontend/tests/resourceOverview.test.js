import test from 'node:test'
import assert from 'node:assert/strict'
import { buildRoomOverview, consumableOverview, equipmentCategories } from '../src/utils/resourceOverview.js'

const room = { id: 1, roomName: '讨论室', status: 'AVAILABLE' }
const now = new Date('2030-01-01T10:00:00').getTime()

test('unavailable occupancy does not imply free rooms', () => {
  const result = buildRoomOverview([room, { id: 2, status: 'MAINTENANCE' }], null, now)
  assert.deepEqual(result.map(item => item.overviewState), ['unknown', 'offline'])
})

test('continuous bookings extend occupied time across adjacent and overlapping slots', () => {
  const result = buildRoomOverview([room], [
    { roomId: '1', startTime: '2030-01-01T09:00:00', endTime: '2030-01-01T11:00:00', status: 'IN_USE' },
    { roomId: 1, startTime: '2030-01-01T11:00:00', endTime: '2030-01-01T12:00:00', status: 'PENDING' },
    { roomId: 1, startTime: '2030-01-01T11:30:00', endTime: '2030-01-01T13:00:00', status: 'CONFIRMED' },
    { roomId: 1, startTime: '2030-01-01T14:00:00', endTime: '2030-01-01T15:00:00', status: 'CONFIRMED' }
  ], now)[0]
  assert.equal(result.overviewState, 'occupied')
  assert.equal(result.blockedUntil, new Date('2030-01-01T13:00:00').getTime())
})

test('expired and cancelled reservations do not block a room or become its next booking', () => {
  const result = buildRoomOverview([room], [
    { roomId: 1, startTime: '2030-01-01T08:00:00', endTime: '2030-01-01T10:00:00', status: 'IN_USE' },
    { roomId: 1, startTime: '2030-01-01T09:00:00', endTime: '2030-01-01T12:00:00', status: 'CANCELLED' },
    { roomId: 1, startTime: '2030-01-01T11:00:00', endTime: '2030-01-01T12:00:00', status: 'PENDING' }
  ], now)[0]
  assert.equal(result.overviewState, 'available')
  assert.equal(result.next.startTime, '2030-01-01T11:00:00')
})

test('consumables count varieties instead of adding quantities across different units', () => {
  const result = consumableOverview([
    { id: 1, unit: '盒', availableQuantity: 5, warningStock: 5 },
    { id: 2, unit: '根', availableQuantity: 100, warningStock: 10 },
    { id: 3, unit: '个', availableQuantity: 0, warningStock: 0 },
    { id: 4, unit: '个', availableQuantity: null }
  ])
  assert.equal(result.total, 4)
  assert.deepEqual([result.stocked, result.low, result.empty, result.unknown], [1, 1, 1, 1])
  assert.deepEqual(result.alerts.map(item => item.id), [3, 1])
  assert.equal(consumableOverview(null), null)
})

test('equipment category counts retain retired and unclassified equipment', () => {
  const result = equipmentCategories([{ category: '电子', status: 'AVAILABLE' }, { category: '电子', status: 'RETIRED' }, { category: '', status: 'DAMAGED' }])
  assert.equal(result[0].total, 2)
  assert.equal(result[0].other, 1)
  assert.equal(result[1].category, '未分类')
  assert.equal(result[1].attention, 1)
})
