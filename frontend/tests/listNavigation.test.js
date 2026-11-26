import test from 'node:test'
import assert from 'node:assert/strict'
import { createRenderer, nextTick, reactive, ref } from 'vue'
import { createMemoryHistory, createRouter } from 'vue-router'
import { usePagedList } from '../src/composables/usePagedList.js'
import { useRouteFilters } from '../src/composables/useRouteFilters.js'
import { useVisibleRefresh } from '../src/composables/useVisibleRefresh.js'
import { dateRangeError, matchesDateRange } from '../src/utils/listFilters.js'
import { consumableStockState, consumableOverview } from '../src/utils/resourceOverview.js'

const renderer = createRenderer({
  createComment: () => ({}), insert() {}, remove() {}, parentNode() {}, nextSibling() {}
})
function mountHook(setup, plugins = []) {
  let result
  const app = renderer.createApp({ setup() { result = setup(); return () => null } })
  plugins.forEach(plugin => app.use(plugin))
  app.mount({})
  return { result, unmount: () => app.unmount() }
}
const flush = async () => { await nextTick(); await new Promise(setImmediate); await nextTick() }

test('a route page change is clamped even when result count stays unchanged', async () => {
  const items = ref([1, 2, 3]), filters = reactive({ page: 1 }), loading = ref(false)
  const hook = mountHook(() => usePagedList(items, filters, loading))
  filters.page = 99
  await nextTick()
  assert.equal(filters.page, 1)
  assert.deepEqual(hook.result.value, [1, 2, 3])
  hook.unmount()
})

test('loading retains requested page and empty completion restores page one', async () => {
  const items = ref([]), filters = reactive({ page: 3 }), loading = ref(false)
  const hook = mountHook(() => usePagedList(items, filters, loading))
  loading.value = true
  await nextTick()
  assert.equal(filters.page, 3)
  loading.value = false
  await nextTick()
  assert.equal(filters.page, 1)
  loading.value = true; filters.page = 3
  await nextTick()
  items.value = Array.from({ length: 45 }, (_, i) => i + 1)
  loading.value = false
  await nextTick()
  assert.deepEqual(hook.result.value, [41, 42, 43, 44, 45])
  hook.unmount()
})

test('two resource tabs preserve independent searches and pages in the URL', async () => {
  const router = createRouter({ history: createMemoryHistory(), routes: [{ path: '/', component: {} }] })
  await router.push('/?page=2&stockPage=3&stock=low&unrelated=keep')
  const hook = mountHook(() => useRouteFilters({ keyword: '', page: 1, stock: 'all', stockKeyword: '', stockPage: 1 }, {
    pageResets: { page: ['keyword'], stockPage: ['stock', 'stockKeyword'] }
  }), [router])
  const filters = hook.result
  filters.stockKeyword = '焊锡'
  await flush()
  assert.equal(filters.page, 2)
  assert.equal(filters.stockPage, 1)
  assert.equal(router.currentRoute.value.query.unrelated, 'keep')
  assert.equal(router.currentRoute.value.query.stockKeyword, '焊锡')
  await router.push('/?page=3&stockPage=2&stock=empty')
  await flush()
  assert.equal(filters.page, 3)
  assert.equal(filters.stockPage, 2)
  assert.equal(filters.stock, 'empty')
  assert.equal(filters.stockKeyword, '')
  filters.keyword = '设备'
  await flush()
  assert.equal(filters.page, 1)
  assert.equal(filters.stockPage, 2)
  hook.unmount()
})

test('date filters reject reversed ranges and include overlapping overnight or ongoing use', () => {
  assert.match(dateRangeError('2030-03-02', '2030-03-01'), /开始日期/)
  assert.equal(dateRangeError('', '2030-03-01'), '')
  assert.equal(matchesDateRange('2030-02-28T23:00:00', '2030-03-01T01:00:00', '2030-03-01', '2030-03-01'), true)
  assert.equal(matchesDateRange('2030-02-28T23:00:00', '2030-03-01T00:00:00', '2030-03-01', ''), false)
  assert.equal(matchesDateRange('2030-03-02T00:00:00', null, '', '2030-03-01'), false)
  assert.equal(matchesDateRange('2030-02-28T23:00:00', null, '2030-03-01', ''), true)
  assert.equal(matchesDateRange('2030-03-01T09:00:00', null, '2030-03-02', '2030-03-01'), false)
})

test('overview and inventory filters distinguish zero, low stock and unknown quantities', () => {
  const rows = [
    { availableQuantity: 0, warningStock: 0 },
    { availableQuantity: 5, warningStock: 5 },
    { availableQuantity: 6, warningStock: 5 },
    { availableQuantity: null }, { availableQuantity: '' },
    { availableQuantity: -1 }, { availableQuantity: 'invalid' }
  ]
  assert.deepEqual(rows.map(consumableStockState), ['empty', 'low', 'stocked', 'unknown', 'unknown', 'unknown', 'unknown'])
  const overview = consumableOverview(rows)
  assert.deepEqual([overview.empty, overview.low, overview.stocked, overview.unknown], [1, 1, 1, 4])
})

test('resource refresh pauses when hidden or offline, resumes once and stops after leaving', async t => {
  const saved = Object.fromEntries(['document', 'window', 'navigator'].map(key => [key, Object.getOwnPropertyDescriptor(globalThis, key)]))
  const doc = new EventTarget(), win = new EventTarget()
  doc.hidden = false
  const nav = { onLine: true }
  for (const [key, value] of Object.entries({ document: doc, window: win, navigator: nav })) Object.defineProperty(globalThis, key, { value, configurable: true })
  t.after(() => {
    for (const [key, descriptor] of Object.entries(saved)) {
      if (descriptor) Object.defineProperty(globalThis, key, descriptor)
      else delete globalThis[key]
    }
  })
  t.mock.timers.enable({ apis: ['Date', 'setInterval'], now: 200000 })
  let requests = 0, release
  const hook = mountHook(() => useVisibleRefresh(() => { requests++; return new Promise(resolve => { release = resolve }) }))
  t.after(hook.unmount)
  assert.equal(requests, 1)
  t.mock.timers.tick(60000)
  win.dispatchEvent(new Event('online'))
  assert.equal(requests, 1, 'slow refresh must not overlap')
  release(); await flush()
  doc.hidden = true
  t.mock.timers.tick(60000)
  assert.equal(requests, 1)
  doc.hidden = false
  doc.dispatchEvent(new Event('visibilitychange'))
  assert.equal(requests, 2)
  release(); await flush()
  nav.onLine = false
  t.mock.timers.tick(60000)
  assert.equal(requests, 2)
  nav.onLine = true
  win.dispatchEvent(new Event('online'))
  assert.equal(requests, 3)
  release(); await flush()
  hook.unmount()
  t.mock.timers.tick(60000)
  doc.dispatchEvent(new Event('visibilitychange'))
  win.dispatchEvent(new Event('online'))
  assert.equal(requests, 3)
})
