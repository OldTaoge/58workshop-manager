import test from 'node:test'
import assert from 'node:assert/strict'
import { safeRedirect, canCancelReservation } from '../src/utils/ux.js'
import { useSingleFlight } from '../src/composables/useSingleFlight.js'

test('login return target accepts a local deep link and rejects external or login loops', () => {
  assert.equal(safeRedirect('/room-reservation?roomId=7'), '/room-reservation?roomId=7')
  for (const target of ['https://example.com', '//example.com', '/\\example.com', '/login?redirect=/', '/admin-login', '/\nexample.com', null]) assert.equal(safeRedirect(target), '/')
})

test('terminal reservations cannot expose a cancel action', () => {
  for (const status of ['COMPLETED', 'CANCELLED', 'unknown', undefined]) assert.equal(canCancelReservation({ status }), false)
  assert.equal(canCancelReservation({ status: 'IN_USE' }), true)
})

test('pending action suppresses repeated writes and unlocks after failure', async () => {
  const { busy, guard } = useSingleFlight()
  let rejectRequest
  let requests = 0
  const submit = guard(() => { requests++; return new Promise((_, reject) => { rejectRequest = reject }) })
  const first = submit()
  await submit()
  assert.equal(requests, 1)
  assert.equal(busy.value, true)
  rejectRequest(new Error('offline'))
  await assert.rejects(first, /offline/)
  assert.equal(busy.value, false)
  const next = submit()
  assert.equal(requests, 2)
  rejectRequest(new Error('retry failed'))
  await assert.rejects(next)
  assert.equal(busy.value, false)
})
