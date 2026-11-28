import SystemService from '@/services/system.service.js'

export const fetchAppearanceSettings = ({ commit }) => {
  return SystemService.getAppearanceSettings().then(
    x => {
      commit('setAppearanceSettings', x)
      return Promise.resolve(x)
    }
  )
}
