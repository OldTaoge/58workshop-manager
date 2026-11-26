import { computed, watch } from 'vue'

// Clamp after loading as well as after navigation, including unchanged empty results.
export function usePagedList(items, filters, loading, pageKey = 'page', size = 20) {
  watch([() => items.value.length, () => filters[pageKey], loading], ([count, page, busy]) => {
    if (busy) return
    const last = Math.max(1, Math.ceil(count / size))
    const valid = Math.min(last, Math.max(1, Math.floor(Number(page)) || 1))
    if (page !== valid) filters[pageKey] = valid
  })
  return computed(() => items.value.slice((filters[pageKey] - 1) * size, filters[pageKey] * size))
}
