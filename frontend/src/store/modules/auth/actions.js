import AuthService from '@/services/auth.service.js'
import UserService from '@/services/user.service.js'

export const login = ({ commit, getters }, loginRequest) => {
  return AuthService.login(loginRequest).then(
    jwtResponse => {
      commit('loginSuccess', jwtResponse)
      return Promise.resolve(jwtResponse)
    },
    error => {
      commit('loginFailure')
      return Promise.reject(error)
    }
  )
}
export const refreshToken = ({ commit, dispatch, getters }) => {
  const authToken = getters.getAuthToken
  return AuthService.refreshToken()
    .then(jwtResponse => {
      // the session may have changed meanwhile (e.g. an invalid stored token was replaced by the default user)
      if (getters.getAuthToken === authToken) {
        commit('updateToken', jwtResponse)
      }
      return Promise.resolve(jwtResponse)
    },
    error => {
      // the token isn't valid anymore: with a default user, continue as that user
      if (getters.getAuthToken === authToken) {
        dispatch('logoutToDefaultUser')
      }
      return Promise.reject(error)
    })
}
export const logout = ({ commit }) => {
  commit('logout')
}
export const fetchDefaultUser = ({ commit }) => {
  return AuthService.getDefaultUser()
    .then(defaultUser => {
      commit('setDefaultUser', defaultUser)
      return defaultUser
    })
}
// With a default user, a client without session is that user (requests without token)
export const loginAsDefaultUser = ({ commit, dispatch }) => {
  return dispatch('fetchDefaultUser')
    .then(defaultUser => {
      if (!defaultUser.active) {
        return Promise.reject(new Error('No default user'))
      }
      return UserService.getMe()
    })
    .then(user => {
      commit('defaultUserLogin', user)
      return user
    })
}
// Ends the session. Resolves true if the client continues as the default user, false if a login is needed.
export const logoutToDefaultUser = ({ commit, dispatch }) => {
  commit('logout')
  return dispatch('loginAsDefaultUser').then(() => true, () => false)
}
export const logback = ({ commit }) => {
  commit('logback')
}

export const fetchCurrentUser = ({ commit }) => {
  return UserService.getMe()
    .then(data => {
      commit('setCurrentUser', data)
      return data
    })
}

export const updateCurrentUser = ({ dispatch }, updateRequest) => {
  return UserService.updateMe(updateRequest)
    .then(() => {
      return dispatch('fetchCurrentUser')
    })
}

export const serverAddress = ({ commit }, serverAddress) => {
  const trimmed = serverAddress.trim()
  commit('serverAddress', trimmed)
}
