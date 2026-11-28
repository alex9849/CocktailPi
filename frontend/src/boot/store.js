import { defineBoot } from '#q-app/wrappers'
import { store } from '../store/index.js'

// Quasar CLI (app-webpack v4) no longer integrates Vuex, so the store is installed manually
export default defineBoot(({ app }) => {
  app.use(store)
})
