import request from './request'

export function getWorkstations(params = {}) {
  return request({
    url: '/workstations',
    method: 'get',
    silent: true,
    params
  })
}

export function createWorkstation(data) {
  return request({
    url: '/workstations',
    method: 'post',
    silent: true,
    data
  })
}

export function updateWorkstation(id, data) {
  return request({
    url: `/workstations/${id}`,
    method: 'put',
    silent: true,
    data
  })
}

export function deleteWorkstation(id) {
  return request({
    url: `/workstations/${id}`,
    method: 'delete'
  })
}

export function assignWorkstation(id, userId) {
  return request({
    url: `/workstations/${id}/assign`,
    method: 'post',
    data: { userId }
  })
}

export function releaseWorkstation(id) {
  return request({
    url: `/workstations/${id}/release`,
    method: 'post'
  })
}
