import axios from 'axios'

const API_PATH = 'api/system/'

class SystemService {
  getInstalledPythonLibraries () {
    return axios.get(API_PATH + 'pythonlibraries')
      .then(response => response.data)
  }

  doShutdown (isReboot = false) {
    return axios.put(API_PATH + 'shutdown', null, { params: { isReboot } })
  }

  getAudioDevices () {
    return axios.get(API_PATH + 'audiodevices')
      .then(response => response.data)
  }

  getGlobalSettings () {
    return axios.get(API_PATH + 'settings/global')
      .then(response => response.data)
  }

  setEventMode (collectionId) {
    return axios.put(API_PATH + 'settings/eventmode', JSON.stringify(collectionId),
      { headers: { 'Content-Type': 'application/json' } })
  }

  getAppearanceSettings () {
    return axios.get(API_PATH + 'settings/appearance')
      .then(response => response.data)
  }

  setAppearanceSettings (settings) {
    return axios.put(API_PATH + 'settings/appearance', settings)
      .then(response => response.data)
  }

  getLanguages (settings) {
    return axios.get(API_PATH + 'settings/appearance/language')
      .then(response => response.data)
  }

  setI2cSettings (settings) {
    const dto = {
      enable: settings.enable
    }
    if (settings.enable) {
      dto.sdaPin = {
        nr: settings.sdaPin.nr,
        boardId: settings.sdaPin.boardId
      }
      dto.sclPin = {
        nr: settings.sclPin.nr,
        boardId: settings.sclPin.boardId
      }
    }
    return axios.put(API_PATH + 'settings/i2c', dto)
  }

  getI2cSettings () {
    return axios.get(API_PATH + 'settings/i2c')
      .then(x => x.data)
  }

  setDonated (value) {
    return axios.put(API_PATH + 'settings/donated', value,
      { headers: { 'Content-Type': 'application/json' } })
  }

  setOpenedDonationDisclaimer () {
    return axios.put(API_PATH + 'settings/sawdonationdisclaimer')
  }

  getI2CProbe () {
    return axios.get(API_PATH + 'i2cprobe')
      .then(x => x.data)
  }

  getDefaultFilter () {
    return axios.get(API_PATH + 'settings/defaultfilter')
      .then(x => {
        x = x.data
        if (!x.enable) {
          x.filter = {
            fabricable: ''
          }
        }
        return x
      })
  }

  setDefaultFilter (defaultFilter) {
    return axios.put(API_PATH + 'settings/defaultfilter', defaultFilter)
      .then(x => {
        x = x.data
        if (!x.enable) {
          x.filter = {
            fabricable: ''
          }
        }
        return x
      })
  }

  getVersion () {
    return axios.get(API_PATH + 'version')
      .then(x => x.data)
  }

  downloadBackup () {
    return axios.get(API_PATH + 'backup', { responseType: 'blob' })
      .then(response => {
        const link = document.createElement('a')
        link.href = URL.createObjectURL(response.data)
        link.download = /filename="(.+)"/.exec(response.headers['content-disposition'])[1]
        link.click()
        URL.revokeObjectURL(link.href)
      })
  }

  // The file as raw body: a backup can be larger than the multipart limit
  uploadRestore (file, onProgress) {
    return axios.post(API_PATH + 'backup/restore', file, {
      headers: { 'Content-Type': 'application/octet-stream' },
      onUploadProgress: event => onProgress(event.progress * 100)
    }).then(x => x.data)
  }

  confirmRestore () {
    return axios.post(API_PATH + 'backup/restore/confirm')
  }

  getRestoreFailedAt (config) {
    return axios.get(API_PATH + 'backup/restore', config)
      .then(x => x.data || null)
  }

  // Waits until the server went down and is back
  async waitForRestart () {
    const isUp = () => axios.get(API_PATH + 'version', { timeout: 3000 }).then(() => true, () => false)
    const sleep = () => new Promise(resolve => setTimeout(resolve, 1000))
    while (await isUp()) {
      await sleep()
    }
    while (!(await isUp())) {
      await sleep()
    }
  }

  getCheckUpdate (onErrorNotify = false) {
    return axios.get(API_PATH + 'checkupdate', { onErrorNotify })
      .then(x => x.data)
  }

  performUpdate () {
    return axios.post(API_PATH + 'performupdate')
  }
}

export default new SystemService()
