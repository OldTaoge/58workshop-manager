import { reactive, watch } from 'vue'
import { useRoute, useRouter } from 'vue-router'

// Known filters survive detail navigation and browser back/forward; unrelated query keys are retained.
export function useRouteFilters(defaults, { pageResets = { page: Object.keys(defaults).filter(key => key !== 'page') } } = {}) {
  const route = useRoute()
  const router = useRouter()
  const read = () => Object.fromEntries(Object.entries(defaults).map(([key, fallback]) => {
    const raw = route.query[key]
    const value = typeof raw === 'string' ? raw : null
    return [key, typeof fallback === 'number' ? Math.max(1, Math.floor(Number(value)) || fallback) : value ?? fallback]
  }))
  const filters = reactive(read())
  watch(() => route.query, () => Object.assign(filters, read()))
  watch(filters, async () => {
    for (const key of Object.keys(defaults)) if (filters[key] == null) filters[key] = defaults[key]
    const current = read()
    if (Object.keys(defaults).every(key => filters[key] === current[key])) return
    for (const [pageKey, keys] of Object.entries(pageResets)) {
      if (pageKey in defaults && keys.some(key => filters[key] !== current[key])) filters[pageKey] = 1
    }
    const query = { ...route.query }
    for (const key of Object.keys(defaults)) {
      if (filters[key] === defaults[key] || filters[key] === '') delete query[key]
      else query[key] = String(filters[key])
    }
    await router.replace({ query })
  }, { deep: true })
  return filters
}
