import { Platform } from 'quasar'
import { Role } from '@/models/Role.js'

export const isLoggedIn = state => state.status.history.length > 0
export const getUser = state => isLoggedIn(state) ? state.status.history[state.status.history.length - 1].user : null
export const getAuthToken = state => isLoggedIn(state) ? state.status.history[state.status.history.length - 1].authToken : null
export const getLastRoute = state => isLoggedIn(state) ? state.status.history[state.status.history.length - 1].lastRoute : null
export const getServerAddress = state => state.status.serverAddress
export const allowLogback = state => state.status.history.length > 1
export const getLogbackUser = state => allowLogback(state) ? state.status.history[state.status.history.length - 2].user : null
export const getLogbackAuthToken = state => allowLogback(state) ? state.status.history[state.status.history.length - 2].authToken : null
export const getLogbackLastRoute = state => allowLogback(state) ? state.status.history[state.status.history.length - 2].lastRoute : null
export const getFormattedServerAddress = state => {
  if (!Platform.is.cordova) {
    return ''
  }
  const address = state.status.serverAddress.toLowerCase()
  if (!/^((http:\/\/)|(https:\/\/)).+/.test(address)) {
    return 'http://' + address
  }
  return address
}
export const getAdminLevel = state => {
  if (!getUser(state)) { return 0 }
  return getUser(state).adminLevel
}

const hasRole = (state, role) => !!getUser(state) && getUser(state).adminLevel >= role
export const isUser = state => hasRole(state, Role.USER)
export const isRecipeCreator = state => hasRole(state, Role.RECIPE_CREATOR)
export const isPumpIngredientEditor = state => hasRole(state, Role.PUMP_INGREDIENT_EDITOR)
export const isAdmin = state => hasRole(state, Role.ADMIN)
export const isSuperAdmin = state => hasRole(state, Role.SUPER_ADMIN)

// A session without token is the default user: the backend treats requests without token as that user
export const isDefaultUserSession = state => isLoggedIn(state) && !getAuthToken(state)
export const getDefaultUser = state => state.status.defaultUser
