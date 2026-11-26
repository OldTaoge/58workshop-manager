import request from './request'

export const getDirectorySyncStatus = () =>
  request({ url: '/door-sync/directory-status', silent: true })

export const getPersonalDoorGrants = (id) =>
  request({ url: `/access-controls/${id}/personal-grants` })
export const createPersonalDoorGrant = (id, data) =>
  request({
    url: `/access-controls/${id}/personal-grants`,
    method: 'post',
    data
  })
export const revokePersonalDoorGrant = (id, grantId) =>
  request({
    url: `/access-controls/${id}/personal-grants/${grantId}`,
    method: 'delete'
  })

/**
 * 获取所有门禁列表
 */
export function getAccessControls() {
  return request({
    url: '/access-controls',
    method: 'get'
  })
}

/**
 * 根据ID获取门禁详情
 * @param {Number} id 门禁ID
 */
export function getAccessControl(id) {
  return request({
    url: `/access-controls/${id}`,
    method: 'get'
  })
}

/**
 * 根据房间ID获取门禁列表
 * @param {Number} roomId 房间ID
 */
export function getAccessControlsByRoom(roomId) {
  return request({
    url: `/access-controls/room/${roomId}`,
    method: 'get'
  })
}

/**
 * 创建门禁
 * @param {Object} data 门禁信息
 */
export function createAccessControl(data) {
  return request({
    url: '/access-controls',
    method: 'post',
    data
  })
}

/**
 * 更新门禁信息
 * @param {Number} id 门禁ID
 * @param {Object} data 更新的门禁信息
 */
export function updateAccessControl(id, data) {
  return request({
    url: `/access-controls/${id}`,
    method: 'put',
    data
  })
}

/**
 * 删除门禁
 * @param {Number} id 门禁ID
 */
export function deleteAccessControl(id) {
  return request({
    url: `/access-controls/${id}`,
    method: 'delete'
  })
}

/**
 * 设置门禁关联的房间
 * @param {Number} id 门禁ID
 * @param {Array<Number>} roomIds 房间ID列表
 */
export function setAccessControlRooms(id, roomIds) {
  return request({
    url: `/access-controls/${id}/rooms`,
    method: 'put',
    data: roomIds
  })
}

/**
 * 设置门禁允许的部门
 * @param {Number} id 门禁ID
 * @param {Array<Number>} departmentIds 部门ID列表
 */
export function setAccessControlDepartments(id, departmentIds) {
  return request({
    url: `/access-controls/${id}/departments`,
    method: 'put',
    data: departmentIds
  })
}

/**
 * 添加门禁允许的用户
 * @param {Number} id 门禁ID
 * @param {Array<Number>} userIds 用户ID列表
 */
export function addAccessControlUsers(id, userIds) {
  return request({
    url: `/access-controls/${id}/users`,
    method: 'post',
    data: userIds
  })
}

/**
 * 移除门禁允许的用户
 * @param {Number} id 门禁ID
 * @param {Array<Number>} userIds 用户ID列表
 */
export function removeAccessControlUsers(id, userIds) {
  return request({
    url: `/access-controls/${id}/users`,
    method: 'delete',
    data: userIds
  })
}

/**
 * 获取门禁所有允许的用户（包括部门用户和临时用户）
 * @param {Number} id 门禁ID
 */
export function getAccessControlAllowedUsers(id) {
  return request({
    url: `/access-controls/${id}/allowed-users`,
    method: 'get'
  })
}

/**
 * 触发门禁同步（标记需要同步）
 * @param {Number} id 门禁ID
 */
export function triggerDoorSync(id) {
  return request({
    url: `/door-sync/trigger/${id}`,
    method: 'post'
  })
}

/**
 * 获取门禁的同步状态统计
 * @param {Number} id 门禁ID
 */
export function getDoorSyncStatus(id) {
  return request({
    url: `/door-sync/status/${id}`,
    method: 'get'
  })
}

/**
 * 获取门禁的用户同步记录列表
 * @param {Number} id 门禁ID
 */
export function getDoorSyncRecords(id) {
  return request({
    url: `/door-sync/records/${id}`,
    method: 'get'
  })
}
