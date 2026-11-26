import request from './request'

export const getDepartmentDeletionCheck = id => request({ url: `/departments/${id}/deletion-check`, silent: true })

/**
 * 获取所有部门列表
 */
export function getDepartments() {
  return request({
    url: '/departments',
    method: 'get'
  })
}

/**
 * 获取部门树形结构
 */
export function getDepartmentTree() {
  return request({
    url: '/departments/tree',
    method: 'get'
  })
}

/**
 * 根据ID获取部门详情
 * @param {Number} id 部门ID
 */
export function getDepartment(id) {
  return request({
    url: `/departments/${id}`,
    method: 'get'
  })
}

/**
 * 获取部门的子部门
 * @param {Number} parentId 父部门ID
 */
export function getChildDepartments(parentId) {
  return request({
    url: `/departments/${parentId}/children`,
    method: 'get'
  })
}

/**
 * 获取部门下的用户
 * @param {Number} id 部门ID
 */
export function getDepartmentUsers(id) {
  return request({
    url: `/departments/${id}/users`,
    method: 'get'
  })
}

/**
 * 获取部门统计信息
 * @param {Number} id 部门ID
 */
export function getDepartmentStatistics(id) {
  return request({
    url: `/departments/${id}/statistics`,
    method: 'get'
  })
}

/**
 * 搜索部门
 * @param {String} keyword 搜索关键词
 */
export function searchDepartments(keyword) {
  return request({
    url: '/departments/search',
    method: 'get',
    params: { keyword }
  })
}

/**
 * 创建新部门
 * @param {Object} data 部门信息
 */
export function createDepartment(data) {
  return request({
    url: '/departments',
    method: 'post',
    data
  })
}

/**
 * 更新部门信息
 * @param {Number} id 部门ID
 * @param {Object} data 更新的部门信息
 */
export function updateDepartment(id, data) {
  return request({
    url: `/departments/${id}`,
    method: 'put',
    data
  })
}

/**
 * 更新部门状态
 * @param {Number} id 部门ID
 * @param {Boolean} active 状态
 */
export function updateDepartmentStatus(id, active) {
  return request({
    url: `/departments/${id}/status`,
    method: 'put',
    params: { active }
  })
}

/**
 * 设置部门负责人
 * @param {Number} id 部门ID
 * @param {Number} managerId 负责人ID
 */
export function setDepartmentManager(id, managerId) {
  return request({
    url: `/departments/${id}/manager`,
    method: 'put',
    params: { managerId }
  })
}

/**
 * 移动用户到部门
 * @param {Number} departmentId 部门ID
 * @param {Number} userId 用户ID
 */
export function moveUserToDepartment(departmentId, userId) {
  return request({
    url: `/departments/${departmentId}/users/${userId}`,
    method: 'put'
  })
}

/**
 * 批量移动用户到部门
 * @param {Number} departmentId 部门ID
 * @param {Array<Number>} userIds 用户ID列表
 */
export function moveUsersToDepartment(departmentId, userIds) {
  return request({
    url: `/departments/${departmentId}/users/batch`,
    method: 'put',
    data: userIds
  })
}

/**
 * 从部门批量移除用户
 * @param {Number} departmentId 部门ID
 * @param {Array<Number>} userIds 用户ID列表
 */
export function removeUsersFromDepartment(departmentId, userIds) {
  return request({
    url: `/departments/${departmentId}/users/batch`,
    method: 'delete',
    data: userIds
  })
}

/**
 * 删除部门
 * @param {Number} id 部门ID
 */
export function deleteDepartment(id) {
  return request({
    url: `/departments/${id}`,
    method: 'delete'
  })
}
