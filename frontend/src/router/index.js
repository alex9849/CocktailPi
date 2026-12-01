import { defineRouter } from '#q-app'
import { createRouter, createMemoryHistory, createWebHistory, createWebHashHistory } from 'vue-router'
import routes from './routes.js'
import { store } from '../store/index.js'

// Quasar CLI (app-vite v3) does not pass the Vuex store to the router, so it is imported directly
export default defineRouter(function (/* { ssrContext } */) {
  const createHistory = import.meta.env.QUASAR_SERVER
    ? createMemoryHistory
    : import.meta.env.QUASAR_VUE_ROUTER_MODE === 'history' ? createWebHistory : createWebHashHistory

  const Router = createRouter({
    scrollBehavior (to, from, savedPosition) {
      if (savedPosition) {
        return savedPosition
      }
      if (to.hash) {
        return { el: to.hash }
      }
      return { left: 0, top: 0 }
    },
    routes,

    // Leave this as is and make changes in quasar.conf.js instead!
    // quasar.conf.js -> build -> vueRouterMode
    // quasar.conf.js -> build -> publicPath
    history: createHistory(import.meta.env.QUASAR_VUE_ROUTER_BASE)
  })

  // Role-based access: routes declare the required admin level in meta.reqLevel (see routes.js).
  // Not logged in users are redirected to the login by the beforeEnter guard of the logged-in layout.
  Router.beforeEach(async (to) => {
    const reqLevel = Math.max(0, ...to.matched.map(record => record.meta?.reqLevel ?? 0))
    if (reqLevel > 0 && store.getters['auth/isLoggedIn'] && store.getters['auth/getAdminLevel'] < reqLevel) {
      return { name: 'accessdenied' }
    }
    if (to.meta.eventModeRedirect && store.getters['auth/isLoggedIn'] && !store.getters['auth/isAdmin']) {
      // the global settings may not be loaded yet (first navigation)
      await store.dispatch('common/fetchGlobalSettings')
      if (store.getters['common/isEventModeRestricted']) {
        return { name: to.meta.eventModeRedirect }
      }
    }
    return true
  })

  Router.afterEach((to) => {
    store.commit('auth/setLastRoute', to)
  })

  return Router
})
