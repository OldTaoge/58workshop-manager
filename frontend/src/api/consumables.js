import request from './request'
export const getOwnConsumableRecords = () => request({ url: '/consumables/my-records', silent: true })

export function getConsumables({ silent = false } = {}) {
  return request({
    url: '/consumables',
    method: 'get',
    silent
  })
}

export function getConsumable(id) {
  return request({
    url: `/consumables/${id}`,
    method: 'get'
  })
}

export function createConsumable(data) {
  return request({
    url: '/consumables',
    method: 'post',
    data
  })
}

export function updateConsumable(id, data) {
  return request({
    url: `/consumables/${id}`,
    method: 'put',
    data
  })
}

export function deleteConsumable(id) {
  return request({
    url: `/consumables/${id}`,
    method: 'delete'
  })
}

export function borrowConsumable(id, data) {
  return request({
    url: `/consumables/${id}/borrow`,
    method: 'post',
    data
  })
}

export function returnConsumable(recordId, quantity = 0) {
  return request({
    url: `/consumables/records/${recordId}/return`,
    method: 'post',
    params: quantity > 0 ? { quantity } : undefined
  })
}

export function getConsumableRecords(id) {
  return request({
    url: `/consumables/${id}/records`,
    method: 'get'
  })
}

