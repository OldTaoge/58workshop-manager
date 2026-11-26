import request from './request'

export function getReservations() {
  return request({
    url: '/reservations',
    method: 'get',
    silent: true
  })
}

export function getReservationById(id) {
  return request({
    url: `/reservations/${id}`,
    method: 'get'
  })
}

export function getReservationsByRoom(roomId) {
  return request({
    url: `/reservations/room/${roomId}`,
    method: 'get'
  })
}

export function createReservation(data) {
  return request({
    url: '/reservations',
    method: 'post',
    data,
    silent: true
  })
}

export function updateReservation(id, data) {
  return request({
    url: `/reservations/${id}`,
    method: 'put',
    data
  })
}

export function deleteReservation(id) {
  return request({
    url: `/reservations/${id}`,
    method: 'delete'
  })
}

export function cancelReservation(id) {
  return request({
    url: `/reservations/${id}/cancel`,
    method: 'put'
  })
}

export function confirmReservation(id) {
  return request({
    url: `/reservations/${id}/confirm`,
    method: 'put'
  })
}

export function rejectReservation(id, reason) {
  return request({ url: `/reservations/${id}/reject`, method: 'put', params: { reason } })
}

export function leaveReservation(id) {
  return request({ url: `/reservations/${id}/leave`, method: 'put' })
}
