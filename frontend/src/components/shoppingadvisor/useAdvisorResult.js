import { computed, ref, watch } from 'vue'
import { useStore } from 'vuex'
import { debounce } from 'quasar'

/**
 * Loads the result of a mode whenever its request changes (null: nothing to load) and keeps it in the store, so it's
 * shown right away when the user comes back. Only the answer to the latest request is kept.
 */
export function useAdvisorResult (name, request, fetch) {
  const store = useStore()
  const loading = ref(false)
  let latest = 0

  const load = debounce(async (id, params) => {
    try {
      const result = await fetch(params)
      if (id === latest) {
        store.commit('shoppingAdvisor/update', { results: { ...store.state.shoppingAdvisor.results, [name]: { key: JSON.stringify(params), result } } })
      }
    } catch (error) {
      // the axios interceptor shows the error
    } finally {
      if (id === latest) {
        loading.value = false
      }
    }
  }, 250)

  watch(() => JSON.stringify(request.value), (key, oldKey) => {
    latest++
    // coming back: the kept result of the same request is refreshed quietly
    loading.value = request.value !== null && (oldKey !== undefined || store.state.shoppingAdvisor.results[name]?.key !== key)
    if (request.value !== null) {
      load(latest, request.value)
    }
  }, { immediate: true })

  return { result: computed(() => store.state.shoppingAdvisor.results[name]?.result), loading }
}
