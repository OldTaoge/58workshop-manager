import request from './request'

export const getOwnProfile = () => request({ url: '/users/me/profile', silent: true })
export const updateOwnProfile = data => request({ url: '/users/me/profile', method: 'put', data, silent: true })

export function getUsers() {
  return request({
    url: '/users',
    method: 'get',
    silent: true
  })
}

export function searchUsers(fullName) {
  return request({
    url: '/users/search',
    method: 'get',
    params: { fullName }
  })
}

export function createUser(data) {
  return request({
    url: '/users',
    method: 'post',
    data
  })
}

export function preprovisionOidcUser(data) {
  return request({
    url: '/users/preprovision-oidc',
    method: 'post',
    data
  })
}

export function uploadUserAvatar(id, file) {
  const formData = new FormData()
  formData.append('file', file)
  return request({
    url: `/users/${id}/avatar`,
    method: 'post',
    data: formData,
    headers: { 'Content-Type': 'multipart/form-data' },
    silent: true
  })
}

export function updateUser(id, data) {
  return request({
    url: `/users/${id}`,
    method: 'put',
    data
  })
}

export function deleteUser(id) {
  return request({
    url: `/users/${id}`,
    method: 'delete'
  })
}

export const getUserDeletionCheck = id => request({ url: `/users/${id}/deletion-check`, silent: true })

export function updateUserStatus(id, active) {
  return request({
    url: `/users/${id}/status`,
    method: 'put',
    params: { active }
  })
}

export function assignManagedRooms(userId, roomIds) {
  return request({
    url: `/users/${userId}/managed-rooms`,
    method: 'put',
    data: roomIds
  })
}

export function assignManagedEquipment(userId, equipmentIds) {
  return request({
    url: `/users/${userId}/managed-equipment`,
    method: 'put',
    data: equipmentIds
  })
}

