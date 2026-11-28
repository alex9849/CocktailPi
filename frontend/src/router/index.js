import { defineRouter } from '#q-app/wrappers'
import { createRouter, createMemoryHistory, createWebHistory, createWebHashHistory } from 'vue-router'
import routes from './routes.js'
import { store } from '../store/index.js'

// Quasar CLI (app-webpack v4) no longer passes the Vuex store to the router, so it is imported directly
export default defineRouter(function (/* { ssrContext } */) {
  const createHistory = process.env.SERVER
    ? createMemoryHistory
    : process.env.VUE_ROUTER_MODE === 'history' ? createWebHistory : createWebHashHistory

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
    history: createHistory(process.env.MODE === 'ssr' ? void 0 : process.env.VUE_ROUTER_BASE)
  })

  // Role-based access: routes declare the required admin level in meta.reqLevel (see routes.js).
  // Not logged in users are redirected to the login by the beforeEnter guard of the logged-in layout.
  Router.beforeEach((to) => {
    const reqLevel = Math.max(0, ...to.matched.map(record => record.meta?.reqLevel ?? 0))
    if (reqLevel > 0 && store.getters['auth/isLoggedIn'] && store.getters['auth/getAdminLevel'] < reqLevel) {
      return { name: 'accessdenied' }
    }
    return true
  })

  Router.afterEach((to) => {
    store.commit('auth/setLastRoute', to)
  })

  return Router
})
