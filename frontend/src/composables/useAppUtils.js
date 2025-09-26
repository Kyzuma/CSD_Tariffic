// src/composables/useAppUtils.js
import { useRouter, useRoute } from 'vue-router'

export function useAppUtils() {
  const router = useRouter()
  const route = useRoute()

  /**
   * Safe back navigation
   * @param {string} fallback - fallback path if no history or returnTo
   */
  const safeBack = (fallback = '/') => {
    const hasHistory =
      window.history.length > 1 &&
      router.options.history?.state &&
      router.options.history.state.back != null

    if (hasHistory) {
      router.back()
    } else if (route.query.returnTo) {
      router.push(route.query.returnTo)
    } else {
      router.push(fallback)
    }
  }

  const notify = (message, type = 'info') => {
    console.log(`[${type.toUpperCase()}] ${message}`)
    // Later: show toast here
  }

  return { safeBack, notify }
}
