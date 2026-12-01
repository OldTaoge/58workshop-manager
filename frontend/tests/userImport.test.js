import test from 'node:test'
import assert from 'node:assert/strict'
import {
  buildPreprovisionCsvTemplate,
  decodeCsvBuffer,
  parseCsvRecords,
  extractZipImageNames,
  previewBatchPreprovision,
  mergeResultRowsWithPreview,
  buildFailedRowsCsv
} from '../src/utils/userImport.js'

const departments = [
  { id: 1, deptCode: 'ROOT', deptName: '总工坊', parentId: null, active: true, fullPath: '总工坊' },
  { id: 2, deptCode: 'DEV', deptName: '研发组', parentId: 1, active: true, fullPath: '总工坊 / 研发组' },
  { id: 3, deptCode: 'OLD', deptName: '旧部门', parentId: 1, active: false, fullPath: '总工坊 / 旧部门' }
]

function buildStoredZipBuffer(entries) {
  const localParts = []
  const cdParts = []
  let offset = 0

  for (const { nameBytes, utf8 = true, data = new Uint8Array(0) } of entries) {
    const flag = utf8 ? 0x0800 : 0x0000
    const localHeader = new Uint8Array(30 + nameBytes.length + data.length)
    const lv = new DataView(localHeader.buffer)
    lv.setUint32(0, 0x04034b50, true)
    lv.setUint16(4, 20, true)
    lv.setUint16(6, flag, true)
    lv.setUint16(26, nameBytes.length, true)
    localHeader.set(nameBytes, 30)
    localHeader.set(data, 30 + nameBytes.length)
    localParts.push(localHeader)

    const cdHeader = new Uint8Array(46 + nameBytes.length)
    const cv = new DataView(cdHeader.buffer)
    cv.setUint32(0, 0x02014b50, true)
    cv.setUint16(4, 20, true)
    cv.setUint16(6, 20, true)
    cv.setUint16(8, flag, true)
    cv.setUint16(28, nameBytes.length, true)
    cv.setUint32(42, offset, true)
    cdHeader.set(nameBytes, 46)
    cdParts.push(cdHeader)

    offset += localHeader.length
  }

  const cdSize = cdParts.reduce((sum, part) => sum + part.length, 0)
  const eocd = new Uint8Array(22)
  const ev = new DataView(eocd.buffer)
  ev.setUint32(0, 0x06054b50, true)
  ev.setUint16(8, entries.length, true)
  ev.setUint16(10, entries.length, true)
  ev.setUint32(12, cdSize, true)
  ev.setUint32(16, offset, true)

  const out = new Uint8Array(offset + cdSize + eocd.length)
  let pos = 0
  for (const part of localParts) {
    out.set(part, pos)
    pos += part.length
  }
  for (const part of cdParts) {
    out.set(part, pos)
    pos += part.length
  }
  out.set(eocd, pos)
  return out
}

test('decodeCsvBuffer handles UTF-8 BOM and GB18030 encoded Chinese text', () => {
  const utf8WithBom = Buffer.concat([
    Buffer.from([0xef, 0xbb, 0xbf]),
    Buffer.from('学工号,姓名\r\n20260001,张三\r\n', 'utf8')
  ])
  assert.equal(decodeCsvBuffer(utf8WithBom), '学工号,姓名\r\n20260001,张三\r\n')

  // GB18030 bytes for: 学工号,姓名\r\n20260099,陈晓明\r\n
  // 学(D1 A7) 工(B9 A4) 号(BA C5) 姓(D0 D5) 名(C3 FB) 陈(B3 C2) 晓(CF FE) 明(C3 F7)
  const gbBytes = Uint8Array.from([
    0xd1, 0xa7, 0xb9, 0xa4, 0xba, 0xc5, 0x2c, 0xd0, 0xd5, 0xc3, 0xfb, 0x0d, 0x0a,
    0x32, 0x30, 0x32, 0x36, 0x30, 0x30, 0x39, 0x39, 0x2c, 0xb3, 0xc2, 0xcf, 0xfe, 0xc3, 0xf7, 0x0d, 0x0a
  ])
  assert.equal(decodeCsvBuffer(gbBytes), '学工号,姓名\r\n20260099,陈晓明\r\n')
})

test('parseCsvRecords handles RFC 4180 quotes, embedded newlines, formula wrappers, and line numbers', () => {
  const raw =
    '学工号,姓名,部门\r\n' +
    '="20260001","张""三","总工坊 / 研发组"\r\n' +
    '\r\n' +
    '20260002,"李\n四",DEV\r\n'
  const records = parseCsvRecords(raw)
  assert.equal(records.length, 3)
  assert.deepEqual(records[0], { rowNumber: 1, fields: ['学工号', '姓名', '部门'] })
  assert.deepEqual(records[1], { rowNumber: 2, fields: ['20260001', '张"三', '总工坊 / 研发组'] })
  assert.deepEqual(records[2], { rowNumber: 4, fields: ['20260002', '李\n四', 'DEV'] })
})

test('extractZipImageNames decodes UTF-8 and GB18030 entries and skips system metadata', () => {
  // GB18030 path: 照片(D5 D5 C6 AC)/20260002.png
  const gbPath = Uint8Array.from([
    0xd5, 0xd5, 0xc6, 0xac, 0x2f,
    0x32, 0x30, 0x32, 0x36, 0x30, 0x30, 0x30, 0x32, 0x2e, 0x70, 0x6e, 0x67
  ])
  const zipBuf = buildStoredZipBuffer([
    { nameBytes: Buffer.from('faces/', 'utf8'), utf8: true },
    { nameBytes: Buffer.from('__MACOSX/._20260001.jpg', 'utf8'), utf8: true },
    { nameBytes: Buffer.from('faces/.DS_Store', 'utf8'), utf8: true },
    { nameBytes: Buffer.from('faces/20260001.jpg', 'utf8'), utf8: true },
    { nameBytes: gbPath, utf8: false }
  ])
  const parsed = extractZipImageNames(zipBuf)
  assert.equal(parsed.supported, true)
  assert.deepEqual(parsed.fileNames, ['20260001.jpg', '20260002.png'])
})

test('previewBatchPreprovision and buildFailedRowsCsv support round-trip re-import', () => {
  const template = buildPreprovisionCsvTemplate(departments)
  assert.ok(template.startsWith('\uFEFF学工号,姓名,部门,角色,电话,邮箱,状态'))
  assert.ok(template.includes('ROOT'))

  const csvText =
    '学工号,姓名,部门,角色,电话,邮箱,状态\r\n' +
    '20260001,老用户,DEV,预约使用用户,13800000001,old@example.com,启用\r\n' +
    '20260002,新同学,总工坊 / 研发组,,13800000002,new@example.com,启用\r\n' +
    '20260002,表格重复,DEV,,,dup@example.com,启用\r\n' +
    '20260003,邮箱有误,DEV,预约与使用管理员,13800000003,bad-email,启用\r\n' +
    '20260004,重图同学,DEV,,,multi@example.com,启用\r\n'

  const preview = previewBatchPreprovision({
    csvText,
    existingUsers: [{ id: 1, oucId: '20260001', username: '20260001' }],
    departments,
    defaultRole: 'RESERVATION_USER',
    defaultDepartmentIds: [1],
    photoFiles: [
      { name: '20260002.jpg', size: 1024 },
      { name: '20260004.jpg', size: 1024 },
      { name: 'orphan.png', size: 1024 }
    ],
    zipInfo: { supported: true, fileNames: ['20260004.png'] }
  })

  assert.equal(preview.error, '')
  assert.equal(preview.totalRows, 5)
  assert.equal(preview.createdCount, 1)
  assert.equal(preview.skippedCount, 2)
  assert.equal(preview.failedCount, 2)
  assert.equal(preview.photoMatchedCount, 1)
  assert.deepEqual(preview.unmatchedPhotos, ['orphan.png'])
  assert.equal(preview.rows[1].photoName, '20260002.jpg')
  assert.equal(preview.rows[3].status, 'FAILED')
  assert.equal(preview.rows[4].status, 'FAILED')
  assert.ok(preview.rows[4].message.includes('多张同名照片'))

  const merged = mergeResultRowsWithPreview(
    [
      { rowNumber: 5, oucId: '20260003', fullName: '邮箱有误', status: 'FAILED', photoUploaded: false, message: '邮箱格式无效' }
    ],
    preview.rows
  )
  const failedCsv = buildFailedRowsCsv(merged)
  assert.ok(failedCsv.startsWith('\uFEFF'))
  assert.ok(failedCsv.includes('失败原因'))
  assert.ok(failedCsv.includes('预约与使用管理员'))

  const fixedCsv = failedCsv.replace('bad-email', 'fixed@example.com')
  const retryPreview = previewBatchPreprovision({
    csvText: decodeCsvBuffer(Buffer.from(fixedCsv, 'utf8')),
    existingUsers: [],
    departments
  })
  assert.equal(retryPreview.error, '')
  assert.equal(retryPreview.createdCount, 1)
  assert.equal(retryPreview.rows[0].role, 'RESERVATION_MANAGER')
})
