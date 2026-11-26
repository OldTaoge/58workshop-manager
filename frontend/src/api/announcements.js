import request from './request'

/**
 * 获取已发布的公告（用于首页显示）
 * @param {Number} limit 限制数量，默认10
 */
export function getPublishedAnnouncements(limit = 10, { silent = false } = {}) {
  return request({
    url: '/announcements/published',
    method: 'get',
    silent,
    params: { limit }
  })
}

/**
 * 获取所有公告（系统管理员管理用）
 */
export function getAllAnnouncements() {
  return request({
    url: '/announcements',
    method: 'get'
  })
}

/**
 * 根据ID获取公告详情
 * @param {Number} id 公告ID
 */
export function getAnnouncement(id) {
  return request({
    url: `/announcements/${id}`,
    method: 'get'
  })
}

/**
 * 创建公告
 * @param {Object} data 公告信息
 */
export function createAnnouncement(data) {
  return request({
    url: '/announcements',
    method: 'post',
    data
  })
}

/**
 * 更新公告
 * @param {Number} id 公告ID
 * @param {Object} data 更新的公告信息
 */
export function updateAnnouncement(id, data) {
  return request({
    url: `/announcements/${id}`,
    method: 'put',
    data
  })
}

/**
 * 删除公告
 * @param {Number} id 公告ID
 */
export function deleteAnnouncement(id) {
  return request({
    url: `/announcements/${id}`,
    method: 'delete'
  })
}

/**
 * 获取当前用户的公告列表
 */
export function getMyAnnouncements() {
  return request({
    url: '/announcements/my',
    method: 'get'
  })
}

