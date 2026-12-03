import axios from 'axios'

const API_PATH = 'api/wifi/'

class WifiService {
  getStatus () {
    return axios.get(API_PATH + 'status')
      .then(response => response.data)
  }

  // scans first (takes a few seconds)
  getNetworks () {
    return axios.get(API_PATH + 'networks')
      .then(response => response.data)
  }

  getKnownNetworks () {
    return axios.get(API_PATH + 'known')
      .then(response => response.data)
  }

  forget (id) {
    return axios.delete(API_PATH + 'known/' + encodeURIComponent(id))
  }

  // password: null for open networks and known networks (their stored password)
  connect (ssid, password) {
    return axios.post(API_PATH + 'connect', { ssid, password })
      .then(response => response.data)
  }

  setHotspot (active) {
    return axios({ method: active ? 'put' : 'delete', url: API_PATH + 'hotspot' })
      .then(response => response.data)
  }

  resetHotspotPassword () {
    return axios.delete(API_PATH + 'hotspot/password')
      .then(response => response.data)
  }

  // public; null: no hotspot. Polled by every client, so errors aren't notified.
  getHotspot () {
    return axios.get(API_PATH + 'hotspot', { onErrorNotify: false })
      .then(response => response.data || null)
  }
}

export default new WifiService()
