import request from './request'

export function getEquipment({ silent = false } = {}) {
  return request({
    url: '/equipment',
    method: 'get',
    silent
  })
}

export function getEquipmentById(id) {
  return request({
    url: `/equipment/${id}`,
    method: 'get'
  })
}

export function createEquipment(data) {
  return request({
    url: '/equipment',
    method: 'post',
    data
  })
}

export function updateEquipment(id, data) {
  return request({
    url: `/equipment/${id}`,
    method: 'put',
    data
  })
}

export function deleteEquipment(id) {
  return request({
    url: `/equipment/${id}`,
    method: 'delete'
  })
}

export function updateEquipmentStatus(id, status) {
  return request({
    url: `/equipment/${id}/status`,
    method: 'put',
    params: { status }
  })
}

export function searchEquipment(keyword) {
  return request({
    url: '/equipment/search',
    method: 'get',
    params: { keyword }
  })
}
