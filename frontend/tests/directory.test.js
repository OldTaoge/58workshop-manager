import test from 'node:test'
import assert from 'node:assert/strict'
import {
  buildDepartmentTree,
  departmentEnabled,
  createLatestRequest,
  descendantCount,
  localAccount,
  pendingOidcAccount,
  accountSourcePresentation,
  departmentLabel,
  syncPresentation
} from '../src/utils/directory.js'

const departments = [
  { id: 1, deptName: 'Root', parentId: null, active: true, sortOrder: 2 },
  { id: 2, deptName: 'Child', parentId: 1, active: true },
  { id: 3, deptName: 'Leaf', parentId: 2, active: true },
  {
    id: 4,
    deptName: 'Another root',
    parentId: null,
    active: true,
    sortOrder: 1
  }
]
test('flat directory builds a three-level tree without dropping parent ids or mutating the directory', () => {
  const before = structuredClone(departments)
  const tree = buildDepartmentTree(departments)
  assert.deepEqual(
    tree.map((node) => node.id),
    [4, 1]
  )
  assert.equal(tree[1].childDepartments[0].childDepartments[0].parentId, 2)
  assert.deepEqual(departments, before)
})
test('parent choices exclude the edited department and all its descendants', () => {
  const tree = buildDepartmentTree(departments, 2)
  assert.deepEqual(tree[1].childDepartments, [])
  assert.equal(descendantCount(buildDepartmentTree(departments), 1), 2)
  assert.equal(descendantCount(tree, 4), 0)
})
test('disabled ancestors make a descendant unavailable and cyclic input is rejected', () => {
  const disabled = departments.map((dept) => ({
    ...dept,
    active: dept.id !== 1
  }))
  assert.equal(departmentEnabled(disabled[2], disabled), false)
  assert.equal(departmentEnabled(departments[2], departments), true)
  assert.equal(departmentEnabled(null, departments), false)
  const cycle = [
    { id: 1, parentId: 2, active: true },
    { id: 2, parentId: 1, active: true }
  ]
  assert.equal(departmentEnabled(cycle[0], cycle), false)
})
test('late requests cannot replace a newer selection, including after unmount', async () => {
  const latest = createLatestRequest()
  let displayed = null
  let resolveA, resolveB
  const a = new Promise((resolve) => {
    resolveA = resolve
  })
  const b = new Promise((resolve) => {
    resolveB = resolve
  })
  const load = async (promise) => {
    const token = latest.next()
    const result = await promise
    if (latest.current(token)) displayed = result
  }
  const first = load(a),
    second = load(b)
  resolveB('B')
  await second
  resolveA('A')
  await first
  assert.equal(displayed, 'B')
  const token = latest.next()
  latest.invalidate()
  assert.equal(latest.current(token), false)
})
test('directory distinguishes account source and full department path', () => {
  assert.equal(localAccount({ authProvider: null }), true)
  assert.equal(localAccount({ authProvider: 'LOCAL' }), true)
  assert.equal(localAccount({ authProvider: 'OIDC_PENDING' }), false)
  assert.equal(localAccount({ authProvider: 'oidc' }), false)
  assert.equal(pendingOidcAccount({ authProvider: 'OIDC_PENDING' }), true)
  assert.equal(pendingOidcAccount({ authProvider: 'oidc' }), false)
  assert.deepEqual(accountSourcePresentation({ authProvider: 'LOCAL' }), {
    text: '本地账号',
    type: 'info'
  })
  assert.deepEqual(
    accountSourcePresentation({ authProvider: 'OIDC_PENDING' }),
    {
      text: '统一认证（待激活）',
      type: 'warning'
    }
  )
  assert.deepEqual(accountSourcePresentation({ authProvider: 'oidc' }), {
    text: '统一认证',
    type: 'primary'
  })
  assert.equal(
    departmentLabel({
      deptName: 'Leaf',
      fullPath: 'Root / Child / Leaf',
      active: false
    }),
    'Root / Child / Leaf（已停用）'
  )
})
test('door status distinguishes persisted intent, failure, progress and uninitialized state', () => {
  assert.equal(
    syncPresentation({ active: true, authorizationDirty: true }).text,
    '等待生成同步任务'
  )
  assert.equal(syncPresentation({ active: true, failed: 1 }).type, 'danger')
  assert.equal(
    syncPresentation({ active: true, needSync: true }).text,
    '同步中'
  )
  assert.equal(
    syncPresentation({ active: false, needSync: true }).text,
    '设备停用，等待启用后同步'
  )
  assert.equal(syncPresentation({ active: true }).text, '尚未同步')
  assert.equal(
    syncPresentation({ active: true, lastSyncTime: '2030-01-01' }).text,
    '已同步'
  )
})
