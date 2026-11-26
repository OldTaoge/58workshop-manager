const labels = {
  DEPARTMENT: '部门',
  WORKSTATION: '工位',
  RESERVATION: '预约',
  PERSONAL: '个人授权'
}
export function authorizationTypes(person) {
  return (
    (person.authorizationSources || [])
      .map((type) => labels[type] || type)
      .join(' + ') || '来源待确认'
  )
}
export const authorizationTime = (value) =>
  value ? String(value).replace('T', ' ').slice(0, 16) : ''
export function sourcePeriod(source) {
  if (source.type === 'DEPARTMENT') return '部门资格有效期间'
  if (source.type === 'WORKSTATION') return '工位分配期间'
  const start = authorizationTime(source.validFrom) || '即日起'
  return source.validUntil
    ? `${start} 至 ${authorizationTime(source.validUntil)}`
    : `${start}，撤销后失效`
}
