import test from 'node:test'
import assert from 'node:assert/strict'
import {
  authorizationTypes,
  sourcePeriod
} from '../src/utils/doorAuthorization.js'
test('every concurrent access source is displayed instead of collapsing a person to a temporary type', () => {
  assert.equal(
    authorizationTypes({
      authorizationSources: [
        'DEPARTMENT',
        'RESERVATION',
        'WORKSTATION',
        'PERSONAL'
      ]
    }),
    '部门 + 预约 + 工位 + 个人授权'
  )
  assert.equal(authorizationTypes({}), '来源待确认')
})
test('source periods distinguish membership, assignment, bounded booking and explicit indefinite access', () => {
  assert.equal(sourcePeriod({ type: 'DEPARTMENT' }), '部门资格有效期间')
  assert.equal(sourcePeriod({ type: 'WORKSTATION' }), '工位分配期间')
  assert.equal(
    sourcePeriod({
      type: 'RESERVATION',
      validFrom: '2026-10-26T14:00:00',
      validUntil: '2026-10-26T16:00:00'
    }),
    '2026-10-26 14:00 至 2026-10-26 16:00'
  )
  assert.equal(sourcePeriod({ type: 'PERSONAL' }), '即日起，撤销后失效')
})
