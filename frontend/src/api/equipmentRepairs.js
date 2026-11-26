import request from './request'

export const getRepairTickets = (params = {}) => request({ url: '/equipment-repairs', method: 'get', params, silent: true })
export const updateRepairTicket = (id, data) => request({ url: `/equipment-repairs/${id}`, method: 'put', params: data })
export const reportRepair = (equipmentId, issue, usageId) => request({ url: '/equipment-repairs', method: 'post', params: { equipmentId, issue, usageId } })
