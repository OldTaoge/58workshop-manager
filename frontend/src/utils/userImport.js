import { departmentEnabled } from './directory.js'

export const MAX_IMPORT_ROWS = 1000
export const MAX_AVATAR_BYTES = 5 * 1024 * 1024
export const MAX_ZIP_BYTES = 50 * 1024 * 1024

const SCIENTIFIC_NOTATION = /^\d+(\.\d+)?[eE][+-]?\d+$/
const EMAIL_PATTERN = /^[^\s@]+@[^\s@]+$/
const DEPT_SPLIT = /[;；、|,，]+/
const IMAGE_EXT_PATTERN = /\.(jpe?g|png|gif|webp)$/i

const ROLE_LABELS = {
  SYSTEM_ADMIN: '系统管理员',
  RESERVATION_MANAGER: '预约与使用管理员',
  RESERVATION_USER: '预约使用用户'
}

export function csvEscape(value) {
  const str = value == null ? '' : String(value)
  if (/[",\r\n]/.test(str)) {
    return `"${str.replaceAll('"', '""')}"`
  }
  return str
}

export function buildPreprovisionCsvTemplate(departments = []) {
  const sorted = [...departments].sort(
    (a, b) => (a.sortOrder || 0) - (b.sortOrder || 0) || (a.id || 0) - (b.id || 0)
  )
  const firstEnabled = sorted.find(
    (dept) => dept?.deptCode && departmentEnabled(dept, departments)
  )
  const sampleDept = firstEnabled?.deptCode || ''
  return (
    '\uFEFF学工号,姓名,部门,角色,电话,邮箱,状态\r\n' +
    `20260001,张三,${csvEscape(sampleDept)},预约使用用户,13800138000,zhangsan@ouc.edu.cn,启用\r\n`
  )
}

function decodeBytes(bytes, encoding, fatal = false) {
  const decoder = new TextDecoder(encoding, { fatal })
  return decoder.decode(bytes)
}

export function decodeCsvBuffer(input) {
  const bytes = input instanceof Uint8Array ? input : new Uint8Array(input || 0)
  if (!bytes.length) return ''

  let offset = 0
  const hasUtf8Bom =
    bytes.length >= 3 &&
    bytes[0] === 0xef &&
    bytes[1] === 0xbb &&
    bytes[2] === 0xbf
  if (hasUtf8Bom) {
    offset = 3
  }
  const payload = offset > 0 ? bytes.subarray(offset) : bytes

  let text
  if (hasUtf8Bom) {
    text = decodeBytes(payload, 'utf-8', false)
  } else {
    try {
      text = decodeBytes(payload, 'utf-8', true)
    } catch {
      try {
        text = decodeBytes(payload, 'gb18030', false)
      } catch {
        text = decodeBytes(payload, 'utf-8', false)
      }
    }
  }
  return text.startsWith('\uFEFF') ? text.slice(1) : text
}

export function cleanCsvCell(raw) {
  if (raw == null) return ''
  let s = String(raw).trim()
  if (s.length >= 3 && s.startsWith('="') && s.endsWith('"')) {
    s = s.slice(2, -1).trim()
  }
  return s
}

export function parseCsvRecords(text) {
  const records = []
  if (!text) return records

  let currentFields = []
  let field = ''
  let inQuotes = false
  let atFieldStart = true
  let currentLine = 1
  let recordStartLine = 1

  for (let i = 0; i < text.length; i++) {
    const ch = text[i]
    if (inQuotes) {
      if (ch === '"') {
        if (i + 1 < text.length && text[i + 1] === '"') {
          field += '"'
          i++
        } else {
          inQuotes = false
        }
      } else if (ch === '\r') {
        if (i + 1 < text.length && text[i + 1] === '\n') {
          i++
        }
        currentLine++
        field += '\n'
      } else if (ch === '\n') {
        currentLine++
        field += '\n'
      } else {
        field += ch
      }
    } else {
      if (atFieldStart && currentFields.length === 0 && field.length === 0) {
        recordStartLine = currentLine
      }
      if (ch === '"' && atFieldStart && field.length === 0) {
        inQuotes = true
        atFieldStart = false
      } else if (ch === ',') {
        currentFields.push(cleanCsvCell(field))
        field = ''
        atFieldStart = true
      } else if (ch === '\r' || ch === '\n') {
        if (ch === '\r' && i + 1 < text.length && text[i + 1] === '\n') {
          i++
        }
        currentLine++
        currentFields.push(cleanCsvCell(field))
        field = ''
        if (currentFields.some((cell) => cell.trim() !== '')) {
          records.push({ rowNumber: recordStartLine, fields: currentFields })
        }
        currentFields = []
        atFieldStart = true
      } else {
        atFieldStart = false
        field += ch
      }
    }
  }

  if (field.length > 0 || currentFields.length > 0) {
    currentFields.push(cleanCsvCell(field))
    if (currentFields.some((cell) => cell.trim() !== '')) {
      records.push({ rowNumber: recordStartLine, fields: currentFields })
    }
  }
  return records
}

export function extractSafeFileName(rawPath) {
  if (!rawPath || typeof rawPath !== 'string') return null
  const normalized = rawPath.replaceAll('\\', '/').trim()
  const segments = normalized.split('/')
  let last = null
  for (const segment of segments) {
    if (!segment) continue
    if (segment === '..' || segment.toUpperCase() === '__MACOSX') return null
    last = segment
  }
  if (!last || last.startsWith('.')) return null
  const lower = last.toLowerCase()
  if (lower === 'thumbs.db' || lower === 'desktop.ini') return null
  return last
}

function stripExtension(fileName) {
  const dot = fileName.lastIndexOf('.')
  return dot > 0 ? fileName.slice(0, dot) : fileName
}

export function extractZipImageNames(input) {
  const bytes = input instanceof Uint8Array ? input : new Uint8Array(input || 0)
  if (bytes.length < 22) {
    return { supported: false, fileNames: [] }
  }
  const view = new DataView(bytes.buffer, bytes.byteOffset, bytes.byteLength)
  const minOffset = Math.max(0, bytes.length - 65557)
  let eocdOffset = -1
  for (let i = bytes.length - 22; i >= minOffset; i--) {
    if (view.getUint32(i, true) === 0x06054b50) {
      const commentLen = view.getUint16(i + 20, true)
      if (i + 22 + commentLen <= bytes.length) {
        eocdOffset = i
        break
      }
    }
  }
  if (eocdOffset < 0) {
    return { supported: false, fileNames: [] }
  }

  const totalEntries = view.getUint16(eocdOffset + 10, true)
  const cdSize = view.getUint32(eocdOffset + 12, true)
  const cdOffset = view.getUint32(eocdOffset + 16, true)
  if (
    totalEntries === 0xffff ||
    cdSize === 0xffffffff ||
    cdOffset === 0xffffffff ||
    cdOffset + cdSize > bytes.length
  ) {
    return { supported: false, fileNames: [] }
  }

  const fileNames = []
  let pos = cdOffset
  for (let idx = 0; idx < totalEntries; idx++) {
    if (pos + 46 > bytes.length || view.getUint32(pos, true) !== 0x02014b50) {
      return { supported: false, fileNames: [] }
    }
    const gpFlag = view.getUint16(pos + 8, true)
    const nameLen = view.getUint16(pos + 28, true)
    const extraLen = view.getUint16(pos + 30, true)
    const commentLen = view.getUint16(pos + 32, true)
    if (pos + 46 + nameLen > bytes.length) {
      return { supported: false, fileNames: [] }
    }

    const nameBytes = bytes.subarray(pos + 46, pos + 46 + nameLen)
    const utf8Flag = (gpFlag & 0x0800) !== 0
    let rawName
    try {
      rawName = decodeBytes(nameBytes, utf8Flag ? 'utf-8' : 'gb18030', false)
    } catch {
      rawName = decodeBytes(nameBytes, 'utf-8', false)
    }

    pos += 46 + nameLen + extraLen + commentLen
    if (rawName.endsWith('/') || rawName.endsWith('\\')) continue

    const safeName = extractSafeFileName(rawName)
    if (safeName) fileNames.push(safeName)
  }

  return { supported: true, fileNames }
}

function normalizeHeader(raw) {
  return String(raw || '')
    .replaceAll('\uFEFF', '')
    .replaceAll('（必填）', '')
    .replaceAll('(必填)', '')
    .replaceAll('（选填）', '')
    .replaceAll('(选填)', '')
    .replaceAll('*', '')
    .replaceAll('＊', '')
    .replace(/[\s\u3000]+/g, '')
    .toLowerCase()
}

function mapColumns(headers) {
  const mapping = {
    oucId: -1,
    fullName: -1,
    departments: -1,
    role: -1,
    phone: -1,
    email: -1,
    active: -1,
    photo: -1
  }
  headers.forEach((raw, idx) => {
    const h = normalizeHeader(raw)
    if (
      ['学工号', '学号', '工号', 'oucid', 'ouc_id', 'studentid', 'staffid'].includes(h)
    ) {
      if (mapping.oucId < 0) mapping.oucId = idx
    } else if (
      ['姓名', '真实姓名', '用户姓名', 'fullname', 'full_name', 'name'].includes(h)
    ) {
      if (mapping.fullName < 0) mapping.fullName = idx
    } else if (
      ['部门', '所属部门', '部门名称', '部门编码', 'department', 'departments', 'dept'].includes(h)
    ) {
      if (mapping.departments < 0) mapping.departments = idx
    } else if (['角色', '系统角色', '权限角色', 'role'].includes(h)) {
      if (mapping.role < 0) mapping.role = idx
    } else if (['电话', '手机号', '手机', '联系电话', 'phone', 'mobile'].includes(h)) {
      if (mapping.phone < 0) mapping.phone = idx
    } else if (['邮箱', '电子邮箱', '联系邮箱', 'email', 'mail'].includes(h)) {
      if (mapping.email < 0) mapping.email = idx
    } else if (['状态', '启用状态', '账号状态', 'active', 'enabled', 'status'].includes(h)) {
      if (mapping.active < 0) mapping.active = idx
    } else if (['照片', '照片文件名', '头像', '人脸照片', 'photo', 'avatar', 'image'].includes(h)) {
      if (mapping.photo < 0) mapping.photo = idx
    }
  })
  return mapping
}

function normalizeDeptPath(rawPath) {
  return String(rawPath || '')
    .split('/')
    .map((segment) => segment.trim().toLowerCase())
    .filter(Boolean)
    .join('/')
}

function buildDepartmentLookup(departments = []) {
  const byId = new Map()
  for (const dept of departments) {
    if (dept?.id != null) byId.set(dept.id, dept)
  }
  const resolveFullPath = (dept) => {
    if (dept.fullPath) return dept.fullPath
    const parts = []
    const visited = new Set()
    let cursor = dept
    while (cursor && !visited.has(cursor.id)) {
      visited.add(cursor.id)
      if (cursor.deptName) parts.unshift(cursor.deptName.trim())
      const parentId = cursor.parentId ?? cursor.parentDepartment?.id ?? null
      cursor = parentId != null ? byId.get(parentId) : cursor.parentDepartment
    }
    return parts.join(' / ')
  }

  const byCode = new Map()
  const byNormalizedPath = new Map()
  const byName = new Map()
  const enabledById = new Map()

  for (const dept of departments) {
    const enabled = departmentEnabled(dept, departments)
    enabledById.set(dept.id, enabled)
    if (dept.deptCode?.trim()) {
      const key = dept.deptCode.trim().toLowerCase()
      if (!byCode.has(key)) byCode.set(key, dept)
    }
    const fullPath = resolveFullPath(dept)
    if (fullPath) {
      const pathKey = normalizeDeptPath(fullPath)
      if (!byNormalizedPath.has(pathKey)) byNormalizedPath.set(pathKey, dept)
    }
    if (dept.deptName?.trim()) {
      const nameKey = dept.deptName.trim().toLowerCase()
      if (!byName.has(nameKey)) byName.set(nameKey, [])
      byName.get(nameKey).push(dept)
    }
  }

  return { byId, byCode, byNormalizedPath, byName, enabledById }
}

function parseRoleValue(rawRole, defaultRole) {
  if (!rawRole?.trim()) return defaultRole
  switch (rawRole.trim().toLowerCase()) {
    case 'reservation_user':
    case '预约使用用户':
    case '普通用户':
      return 'RESERVATION_USER'
    case 'reservation_manager':
    case '预约与使用管理员':
    case '预约管理员':
      return 'RESERVATION_MANAGER'
    case 'system_admin':
    case '系统管理员':
      return 'SYSTEM_ADMIN'
    default:
      throw new Error(`无法识别的角色：${rawRole.trim()}`)
  }
}

function parseActiveValue(rawActive) {
  if (!rawActive?.trim()) return true
  switch (rawActive.trim().toLowerCase()) {
    case '启用':
    case '是':
    case '正常':
    case 'true':
    case '1':
    case 'yes':
      return true
    case '停用':
    case '禁用':
    case '否':
    case 'false':
    case '0':
    case 'no':
      return false
    default:
      throw new Error(`无法识别的状态：${rawActive.trim()}`)
  }
}

function buildPhotoPreviewIndex(photoFiles = [], zipInfo = null) {
  const candidates = []
  for (const file of photoFiles || []) {
    if (!file) continue
    const safeName = extractSafeFileName(file.name)
    if (!safeName) continue
    let error = null
    if (file.size === 0) {
      error = `照片文件为空：${safeName}`
    } else if (file.size > MAX_AVATAR_BYTES) {
      error = `照片大小不能超过 5MB：${safeName}`
    } else if (!IMAGE_EXT_PATTERN.test(safeName)) {
      error = `只允许上传 JPG、PNG、GIF 或 WebP 图片（${safeName}）`
    }
    candidates.push({ index: candidates.length, displayName: safeName, error })
  }

  if (zipInfo?.supported && Array.isArray(zipInfo.fileNames)) {
    for (const rawName of zipInfo.fileNames) {
      const safeName = extractSafeFileName(rawName)
      if (!safeName) continue
      const error = IMAGE_EXT_PATTERN.test(safeName)
        ? null
        : `只允许上传 JPG、PNG、GIF 或 WebP 图片（${safeName}）`
      candidates.push({ index: candidates.length, displayName: safeName, error })
    }
  }

  const byFileName = new Map()
  const byStem = new Map()
  for (const candidate of candidates) {
    const lowerName = candidate.displayName.toLowerCase()
    if (!byFileName.has(lowerName)) byFileName.set(lowerName, [])
    byFileName.get(lowerName).push(candidate)
    const stem = stripExtension(lowerName)
    if (stem) {
      if (!byStem.has(stem)) byStem.set(stem, [])
      byStem.get(stem).push(candidate)
    }
  }
  return { candidates, byFileName, byStem, touched: new Set() }
}

function resolvePreviewPhoto(photoIndex, oucId, photoRef) {
  if (!photoIndex.candidates.length && !photoRef?.trim()) {
    return { candidate: null, touched: [], error: null }
  }
  if (photoRef?.trim()) {
    const safeRef = extractSafeFileName(photoRef)
    if (!safeRef) {
      return { candidate: null, touched: [], error: `指定的照片文件名不合法：${photoRef}` }
    }
    const lowerRef = safeRef.toLowerCase()
    let matched = photoIndex.byFileName.get(lowerRef)
    if (!matched && !lowerRef.includes('.')) {
      matched = photoIndex.byStem.get(lowerRef)
    }
    if (!matched || !matched.length) {
      return { candidate: null, touched: [], error: `未找到指定的照片文件：${safeRef}` }
    }
    if (matched.length > 1) {
      return {
        candidate: null,
        touched: matched,
        error: `存在多个同名照片文件：${safeRef}，请去重后再导入`
      }
    }
    return { candidate: matched[0], touched: matched, error: matched[0].error }
  }
  if (!oucId?.trim()) {
    return { candidate: null, touched: [], error: null }
  }
  const byOucId = photoIndex.byStem.get(oucId.trim().toLowerCase())
  if (!byOucId || !byOucId.length) {
    return { candidate: null, touched: [], error: null }
  }
  if (byOucId.length > 1) {
    return {
      candidate: null,
      touched: byOucId,
      error: '该学工号对应多张同名照片，请仅保留一张'
    }
  }
  return { candidate: byOucId[0], touched: byOucId, error: byOucId[0].error }
}

export function previewBatchPreprovision({
  csvText,
  existingUsers = [],
  departments = [],
  defaultRole = 'RESERVATION_USER',
  defaultDepartmentIds = [],
  photoFiles = [],
  zipInfo = null
}) {
  const records = parseCsvRecords(csvText || '')
  const zipPreviewUnsupported = Boolean(zipInfo && zipInfo.supported === false)
  if (!records.length) {
    return {
      error: 'CSV 表头必须包含“学工号”和“姓名”列',
      totalRows: 0,
      createdCount: 0,
      skippedCount: 0,
      failedCount: 0,
      photoMatchedCount: 0,
      unmatchedPhotos: [],
      zipPreviewUnsupported,
      rows: []
    }
  }

  const columns = mapColumns(records[0].fields)
  if (columns.oucId < 0 || columns.fullName < 0) {
    return {
      error: 'CSV 表头必须包含“学工号”和“姓名”列',
      totalRows: 0,
      createdCount: 0,
      skippedCount: 0,
      failedCount: 0,
      photoMatchedCount: 0,
      unmatchedPhotos: [],
      zipPreviewUnsupported,
      rows: []
    }
  }

  const dataRows = records.slice(1)
  if (!dataRows.length) {
    return {
      error: 'CSV 文件中没有可导入的数据行',
      totalRows: 0,
      createdCount: 0,
      skippedCount: 0,
      failedCount: 0,
      photoMatchedCount: 0,
      unmatchedPhotos: [],
      zipPreviewUnsupported,
      rows: []
    }
  }
  if (dataRows.length > MAX_IMPORT_ROWS) {
    return {
      error: `单次最多导入 ${MAX_IMPORT_ROWS} 条用户记录`,
      totalRows: dataRows.length,
      createdCount: 0,
      skippedCount: 0,
      failedCount: 0,
      photoMatchedCount: 0,
      unmatchedPhotos: [],
      zipPreviewUnsupported,
      rows: []
    }
  }

  const deptLookup = buildDepartmentLookup(departments)
  for (const deptId of defaultDepartmentIds || []) {
    const dept = deptLookup.byId.get(deptId)
    if (!dept) {
      return {
        error: `默认部门不存在，ID：${deptId}`,
        totalRows: dataRows.length,
        createdCount: 0,
        skippedCount: 0,
        failedCount: 0,
        photoMatchedCount: 0,
        unmatchedPhotos: [],
        zipPreviewUnsupported,
        rows: []
      }
    }
    if (!deptLookup.enabledById.get(deptId)) {
      return {
        error: `不能默认加入已停用部门：${dept.deptName}`,
        totalRows: dataRows.length,
        createdCount: 0,
        skippedCount: 0,
        failedCount: 0,
        photoMatchedCount: 0,
        unmatchedPhotos: [],
        zipPreviewUnsupported,
        rows: []
      }
    }
  }

  const existingOucIds = new Set()
  const existingUsernames = new Set()
  for (const user of existingUsers || []) {
    if (user?.oucId?.trim()) existingOucIds.add(user.oucId.trim())
    if (user?.username?.trim()) existingUsernames.add(user.username.trim())
  }

  const photoIndex = buildPhotoPreviewIndex(photoFiles, zipInfo)
  const seenOucIds = new Map()
  const effectiveDefaultRole = defaultRole || 'RESERVATION_USER'
  const rows = []
  let createdCount = 0
  let skippedCount = 0
  let failedCount = 0
  let photoMatchedCount = 0

  for (const record of dataRows) {
    const getCell = (idx) => (idx >= 0 && idx < record.fields.length ? record.fields[idx] : '')
    const rawOucId = getCell(columns.oucId).trim()
    const rawFullName = getCell(columns.fullName).trim()
    const rawDepts = getCell(columns.departments).trim()
    const rawRole = getCell(columns.role).trim()
    const rawPhone = getCell(columns.phone).trim()
    const rawEmail = getCell(columns.email).trim()
    const rawActive = getCell(columns.active).trim()
    const rawPhoto = getCell(columns.photo).trim()

    const photoRes = resolvePreviewPhoto(photoIndex, rawOucId, rawPhoto)
    for (const c of photoRes.touched) {
      photoIndex.touched.add(c.index)
    }

    const baseRow = {
      rowNumber: record.rowNumber,
      oucId: rawOucId,
      fullName: rawFullName,
      rawDepts,
      rawRole,
      phone: rawPhone,
      email: rawEmail,
      rawActive,
      photoRef: rawPhoto,
      departmentsText: '',
      role: effectiveDefaultRole,
      roleLabel: ROLE_LABELS[effectiveDefaultRole] || effectiveDefaultRole,
      active: true,
      photoName: photoRes.candidate?.displayName || '',
      photoMatched: Boolean(photoRes.candidate && !photoRes.error)
    }

    try {
      if (rawOucId && SCIENTIFIC_NOTATION.test(rawOucId)) {
        throw new Error('学工号疑似被 Excel 转为科学计数法，请将该列设为文本格式后重新导出')
      }
      if (!rawOucId) throw new Error('请填写学工号')
      if (rawOucId.length > 50) throw new Error('学工号最多50个字符')

      if (seenOucIds.has(rawOucId)) {
        const firstRow = seenOucIds.get(rawOucId)
        skippedCount++
        rows.push({
          ...baseRow,
          status: 'SKIPPED',
          photoMatched: false,
          message: `与表格第 ${firstRow} 行学工号重复，已跳过`
        })
        continue
      }
      seenOucIds.set(rawOucId, record.rowNumber)

      if (!rawFullName) throw new Error('请填写姓名')
      if (rawFullName.length > 100) throw new Error('姓名最多100个字符')

      if (rawPhone && SCIENTIFIC_NOTATION.test(rawPhone)) {
        throw new Error('电话疑似被 Excel 转为科学计数法，请将该列设为文本格式后重新导出')
      }
      if (rawPhone.length > 20) throw new Error('电话最多20个字符')

      if (rawEmail.length > 100) throw new Error('邮箱最多100个字符')
      if (rawEmail && !EMAIL_PATTERN.test(rawEmail)) {
        throw new Error('邮箱格式无效')
      }

      const role = parseRoleValue(rawRole, effectiveDefaultRole)
      const active = parseActiveValue(rawActive)

      const resolvedDeptIds = new Set(defaultDepartmentIds || [])
      if (rawDepts) {
        const tokens = rawDepts
          .split(DEPT_SPLIT)
          .map((t) => t.trim())
          .filter(Boolean)
        for (const token of tokens) {
          const key = token.toLowerCase()
          let matched = deptLookup.byCode.get(key)
          if (!matched && token.includes('/')) {
            matched = deptLookup.byNormalizedPath.get(normalizeDeptPath(token))
          }
          if (!matched) {
            const sameName = deptLookup.byName.get(key)
            if (sameName?.length === 1) {
              matched = sameName[0]
            } else if (sameName?.length > 1) {
              throw new Error(`部门名称“${token}”存在重名，请改填部门编码或完整路径`)
            }
          }
          if (!matched) throw new Error(`部门不存在：${token}`)
          if (!deptLookup.enabledById.get(matched.id)) {
            throw new Error(`不能加入已停用部门：${matched.deptName}`)
          }
          resolvedDeptIds.add(matched.id)
        }
      }

      const deptLabels = [...resolvedDeptIds]
        .map((id) => deptLookup.byId.get(id)?.deptName)
        .filter(Boolean)

      const enriched = {
        ...baseRow,
        role,
        roleLabel: ROLE_LABELS[role] || role,
        active,
        departmentsText: deptLabels.join('、')
      }

      if (existingOucIds.has(rawOucId)) {
        skippedCount++
        rows.push({
          ...enriched,
          status: 'SKIPPED',
          photoMatched: false,
          message: '学工号已存在，已跳过'
        })
        continue
      }
      if (existingUsernames.has(rawOucId)) {
        skippedCount++
        rows.push({
          ...enriched,
          status: 'SKIPPED',
          photoMatched: false,
          message: '同名用户名已存在，已跳过'
        })
        continue
      }

      if (photoRes.error) {
        throw new Error(photoRes.error)
      }

      createdCount++
      if (enriched.photoMatched) photoMatchedCount++
      rows.push({
        ...enriched,
        status: 'CREATED',
        message: enriched.photoMatched
          ? `可导入（配对照片 ${enriched.photoName}）`
          : '可导入'
      })
    } catch (error) {
      failedCount++
      rows.push({
        ...baseRow,
        status: 'FAILED',
        photoMatched: false,
        message: error.message || '校验失败'
      })
    }
  }

  const unmatchedSet = new Set()
  for (const candidate of photoIndex.candidates) {
    if (!photoIndex.touched.has(candidate.index)) {
      unmatchedSet.add(candidate.displayName)
    }
  }

  return {
    error: '',
    totalRows: dataRows.length,
    createdCount,
    skippedCount,
    failedCount,
    photoMatchedCount,
    unmatchedPhotos: [...unmatchedSet],
    zipPreviewUnsupported,
    rows
  }
}

export function mergeResultRowsWithPreview(resultRows = [], previewRows = []) {
  const byRowNumber = new Map(previewRows.map((row) => [row.rowNumber, row]))
  return resultRows.map((row) => {
    const preview = byRowNumber.get(row.rowNumber)
    if (!preview) return row
    return {
      ...preview,
      ...row
    }
  })
}

export function buildFailedRowsCsv(rows = []) {
  const failed = rows.filter((row) => !row?.status || row.status === 'FAILED')
  const includePhotoColumn = failed.some((row) => Boolean(row?.photoRef))
  const headers = ['学工号', '姓名', '部门', '角色', '电话', '邮箱', '状态']
  if (includePhotoColumn) headers.push('照片')
  headers.push('失败原因')

  const lines = [headers.join(',')]
  for (const row of failed) {
    const cells = [
      row.oucId || '',
      row.fullName || '',
      row.rawDepts ?? row.departmentsText ?? '',
      row.rawRole ?? (row.role ? ROLE_LABELS[row.role] || row.role : ''),
      row.phone || '',
      row.email || '',
      row.rawActive ?? (row.active === false ? '停用' : '启用')
    ]
    if (includePhotoColumn) cells.push(row.photoRef || '')
    cells.push(row.message || '')
    lines.push(cells.map(csvEscape).join(','))
  }
  return `\uFEFF${lines.join('\r\n')}\r\n`
}
