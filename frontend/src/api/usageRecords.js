import request from './request'

export function getUsageRecords() {
  return request({
    url: '/usage-records',
    method: 'get',
    silent: true
  })
}

export function getUsageRecordById(id) {
  return request({
    url: `/usage-records/${id}`,
    method: 'get'
  })
}

export function getUsageRecordsByEquipment(equipmentId) {
  return request({
    url: `/usage-records/equipment/${equipmentId}`,
    method: 'get'
  })
}

export function createUsageRecord(data) {
  return request({
    url: '/usage-records',
    method: 'post',
    data,
    silent: true
  })
}

export function updateUsageRecord(id, data) {
  return request({
    url: `/usage-records/${id}`,
    method: 'put',
    data
  })
}

export function deleteUsageRecord(id) {
  return request({
    url: `/usage-records/${id}`,
    method: 'delete'
  })
}

export function completeUsageRecord(id, usageNotes, issues) {
  return request({
    url: `/usage-records/${id}/complete`,
    method: 'put',
    silent: true,
    params: { usageNotes, issues }
  })
}
