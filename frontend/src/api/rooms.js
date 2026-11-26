import request from './request'

export function getRoomOccupancy(params) {
  return request({ url: '/rooms/occupancy', params, silent: true })
}

export function getRoomSchedule(params) {
  return request({ url: '/rooms/schedule', params, silent: true })
}

export function getRooms({ silent = false } = {}) {
  return request({
    url: '/rooms',
    method: 'get',
    silent
  })
}

export function getRoomById(id) {
  return request({
    url: `/rooms/${id}`,
    method: 'get'
  })
}

export function createRoom(data) {
  return request({
    url: '/rooms',
    method: 'post',
    data
  })
}

export function updateRoom(id, data) {
  return request({
    url: `/rooms/${id}`,
    method: 'put',
    data
  })
}

export function deleteRoom(id) {
  return request({
    url: `/rooms/${id}`,
    method: 'delete'
  })
}

export function searchRooms(keyword) {
  return request({
    url: '/rooms/search',
    method: 'get',
    params: { keyword }
  })
}
