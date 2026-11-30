export function createLatestRequest() {
  let version = 0
  return {
    next: () => ++version,
    current: (token) => token === version,
    invalidate: () => ++version
  }
}

export function buildDepartmentTree(departments, excludedId = null) {
  const nodes = new Map(
    departments.map((dept) => [dept.id, { ...dept, childDepartments: [] }])
  )
  const roots = []
  for (const node of nodes.values()) {
    const parentId = node.parentId ?? node.parentDepartment?.id ?? null
    if (nodes.has(parentId)) nodes.get(parentId).childDepartments.push(node)
    else roots.push(node)
  }
  const visit = (items) =>
    items
      .filter((node) => node.id !== excludedId)
      .sort((a, b) => (a.sortOrder || 0) - (b.sortOrder || 0) || a.id - b.id)
      .map((node) => ({
        ...node,
        childDepartments: visit(node.childDepartments)
      }))
  return visit(roots)
}

export function departmentEnabled(department, departments) {
  if (!department) return false
  const byId = new Map(departments.map((dept) => [dept.id, dept]))
  const visited = new Set()
  let current = department
  while (current) {
    if (!current.active || visited.has(current.id)) return false
    visited.add(current.id)
    current = byId.get(current.parentId ?? current.parentDepartment?.id)
  }
  return true
}

export const localAccount = (user) =>
  !user?.authProvider || user.authProvider.toUpperCase() === 'LOCAL'
export const pendingOidcAccount = (user) =>
  user?.authProvider?.toUpperCase() === 'OIDC_PENDING'
export function accountSourcePresentation(user) {
  if (localAccount(user)) return { text: '本地账号', type: 'info' }
  if (pendingOidcAccount(user))
    return { text: '统一认证（待激活）', type: 'warning' }
  return { text: '统一认证', type: 'primary' }
}
export const departmentLabel = (department) =>
  `${department.fullPath || department.deptName}${department.active ? '' : '（已停用）'}`
export function descendantCount(tree, id) {
  for (const node of tree) {
    if (node.id === id)
      return node.childDepartments.reduce(
        (sum, child) => sum + 1 + descendantCount([child], child.id),
        0
      )
    const count = descendantCount(node.childDepartments, id)
    if (count !== null) return count
  }
  return null
}

export function syncPresentation(device) {
  if (!device.active)
    return {
      text: device.needSync ? '设备停用，等待启用后同步' : '设备已停用',
      type: 'info'
    }
  if (device.authorizationDirty)
    return { text: '等待生成同步任务', type: 'warning' }
  if (device.failed > 0)
    return { text: `同步失败 ${device.failed} 项`, type: 'danger' }
  if (
    device.needSync ||
    device.pending > 0 ||
    device.syncing > 0 ||
    device.removed > 0
  )
    return { text: '同步中', type: 'warning' }
  if (!device.lastSyncTime) return { text: '尚未同步', type: 'info' }
  return { text: '已同步', type: 'success' }
}
