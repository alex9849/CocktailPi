import AuthService from 'src/services/auth.service.js'
import UserService from 'src/services/user.service.js'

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
