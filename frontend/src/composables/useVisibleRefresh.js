import { onMounted, onBeforeUnmount } from 'vue'

// Only refresh visible pages; returning after a long absence refreshes immediately.
export function useVisibleRefresh(refresh, interval = 60000) {
  let lastAttempt = 0
  let running = false
  let stopped = false
  let timer
  const run = async (force = false) => {
    if (stopped || running || document.hidden || navigator.onLine === false) return
    if (!force && Date.now() - lastAttempt < interval) return
    lastAttempt = Date.now()
    running = true
    try { await refresh() }
    catch { /* The page presents its own recoverable errors. */ }
    finally { running = false }
  }
  const visible = () => run()
  const online = () => run(true)
  onMounted(() => {
    stopped = false
    run(true)
    timer = setInterval(visible, interval)
    document.addEventListener('visibilitychange', visible)
    window.addEventListener('online', online)
  })
  onBeforeUnmount(() => {
    stopped = true
    clearInterval(timer)
    document.removeEventListener('visibilitychange', visible)
    window.removeEventListener('online', online)
  })
}
