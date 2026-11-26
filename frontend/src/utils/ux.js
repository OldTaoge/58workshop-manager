import { ElMessage } from 'element-plus'

export function errorText(error, fallback = '操作失败，请稍后重试') {
  return error?.response?.data?.message || error?.message || fallback
}

export function notifyError(error, fallback) {
  if (error === 'cancel' || error === 'close' || error?.notified) return
  ElMessage.error(errorText(error, fallback))
  if (error && typeof error === 'object') error.notified = true
}

export function toApiDate(date) {
  if (!date || Number.isNaN(new Date(date).getTime())) return null
  const d = new Date(date)
  const pad = n => String(n).padStart(2, '0')
  return `${d.getFullYear()}-${pad(d.getMonth() + 1)}-${pad(d.getDate())}T${pad(d.getHours())}:${pad(d.getMinutes())}:${pad(d.getSeconds())}`
}

export function formatDateTime(value) {
  if (!value) return '—'
  const date = new Date(value)
  if (Number.isNaN(date.getTime())) return '—'
  return date.toLocaleString('zh-CN', { hour12: false, year: 'numeric', month: '2-digit', day: '2-digit', hour: '2-digit', minute: '2-digit' })
}

export const canCancelReservation = row => ['PENDING', 'CONFIRMED', 'IN_USE'].includes(row?.status)
export const reservationStatus = status => ({ PENDING: '待确认', CONFIRMED: '待开始', IN_USE: '使用中', CANCELLED: '已取消', COMPLETED: '已完成', EXPIRED: '已过期', REJECTED: '已驳回' }[status] || status)
export const reservationType = status => ({ PENDING: 'warning', CONFIRMED: 'info', IN_USE: 'primary', CANCELLED: 'info', COMPLETED: 'success', EXPIRED: 'info', REJECTED: 'danger' }[status] || 'info')

export function safeRedirect(value) {
  return typeof value === 'string' && value.startsWith('/') && !value.startsWith('//') && !/[\\\r\n]/.test(value)
    && !/^\/(login|admin-login)(?:[/?#]|$)/.test(value) ? value : '/'
}
