import { ref } from 'vue'

export function useSingleFlight() {
  const busy = ref(false)
  const guard = action => async (...args) => {
    if (busy.value) return
    busy.value = true
    try { return await action(...args) }
    finally { busy.value = false }
  }
  return { busy, guard }
}
