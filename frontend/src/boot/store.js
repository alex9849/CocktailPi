import { defineBoot } from '#q-app'
import { store } from '../store/index.js'

// Quasar CLI (app-vite v3) does not integrate Vuex (only Pinia in src/stores), so the store is installed manually
export default defineBoot(({ app }) => {
  app.use(store)
})
