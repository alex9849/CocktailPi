export const setLastRecipeListRoute = (state, lastRecipeListRoute) => {
  state.lastRecipeListRoute = lastRecipeListRoute
}

export const setGlobalSettings = (state, payload) => {
  state.globalSettings = payload
}

export const setShowDonateDialog = (state, payload) => {
  state.showDonateDialog = payload
}

export const setShowExternalLinksAsQrCode = (state, payload) => {
  state.externalLink.asQrCode = payload
}

export const openExternalLink = (state, payload) => {
  state.externalLink.destination = payload
  state.externalLink.trigger = !state.externalLink.trigger
}

export const setDefaultFilter = (state, payload) => {
  state.defaultFilter = payload
}

export const setHotspotInfoOpen = (state, payload) => {
  state.hotspotInfoOpen = payload
}

export const setHotspot = (state, payload) => {
  state.hotspot = payload
}

export const setWifiStatus = (state, payload) => {
  state.wifiStatus = payload
}

export const setWifiKnown = (state, payload) => {
  state.wifiKnown = payload
}

// a message of /user/topic/wifi: the status and the saved networks only for admins
export const setWifiUpdate = (state, { hotspot, status, known }) => {
  state.hotspot = hotspot
  if (status) {
    state.wifiStatus = status
    state.wifiKnown = known
  }
}
