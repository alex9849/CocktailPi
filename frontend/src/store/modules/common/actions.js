import SystemService from '@/services/system.service.js'
import WifiService from '@/services/wifi.service.js'

export const fetchGlobalSettings = ({ commit }) => {
  return SystemService.getGlobalSettings().then(
    globalSettings => {
      commit('setGlobalSettings', globalSettings)
      return Promise.resolve(globalSettings)
    }
  )
}

export const fetchDefaultFilter = ({ commit }) => {
  return SystemService.getDefaultFilter().then(
    x => {
      commit('setDefaultFilter', x)
      return Promise.resolve(x)
    }
  )
}

export const fetchHotspot = ({ commit }) => {
  return WifiService.getHotspot().then(hotspot => commit('setHotspot', hotspot))
}
