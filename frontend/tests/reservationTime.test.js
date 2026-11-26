import test from 'node:test'
import assert from 'node:assert/strict'
import { buildScheduleSlots, overlapsReservation } from '../src/utils/reservationTime.js'

const day = new Date('2030-01-02T00:00:00')
const now = new Date('2030-01-01T12:00:00').getTime()
const booking = { status: 'PENDING', startTime: '2030-01-02T10:00:00', endTime: '2030-01-02T11:00:00' }

test('a free start cannot select a duration that overlaps the next reservation', () => {
  const slots = buildScheduleSlots(day, [booking], 60, now)
  assert.equal(slots.find(slot => slot.label === '09:00').tooShort, false)
  assert.equal(slots.find(slot => slot.label === '09:30').tooShort, true)
  assert.equal(slots.find(slot => slot.label === '10:00').busy, true)
  assert.equal(slots.find(slot => slot.label === '11:00').tooShort, false)
})

test('adjacent and cancelled bookings do not conflict, including across midnight', () => {
  assert.equal(overlapsReservation([booking], '2030-01-02T09:00:00', '2030-01-02T10:00:00'), false)
  assert.equal(overlapsReservation([{ ...booking, status: 'CANCELLED' }], booking.startTime, booking.endTime), false)
  assert.equal(overlapsReservation([{ ...booking, startTime: '2030-01-02T23:30:00', endTime: '2030-01-03T01:00:00' }], '2030-01-03T00:00:00', '2030-01-03T02:00:00'), true)
})

test('shortcut slots respect elapsed time and the preview boundary without restricting manual input', () => {
  const slots = buildScheduleSlots(day, [], 120, new Date('2030-01-02T09:15:00').getTime())
  assert.equal(slots.find(slot => slot.label === '09:00').past, true)
  assert.equal(slots.find(slot => slot.label === '09:30').past, false)
  assert.equal(slots.find(slot => slot.label === '20:00').tooShort, false)
  assert.equal(slots.find(slot => slot.label === '20:30').tooShort, true)
  assert.deepEqual(buildScheduleSlots(null, [], 60, now), [])
})
