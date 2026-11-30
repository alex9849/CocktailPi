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
export const refreshToken = ({ commit }) => {
  return AuthService.refreshToken()
    .then(jwtResponse => {
      commit('updateToken', jwtResponse)
      return Promise.resolve(jwtResponse)
    },
    error => {
      commit('onTokenInvalid')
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
