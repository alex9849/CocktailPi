export const getLastRecipeListRoute = state => state.lastRecipeListRoute
export const isAllowReversePumping = state => state.globalSettings.allowReversePumping
export const getDonationSettings = state => state.globalSettings.donation
export const isHideProjectLinks = state => state.globalSettings.hideProjectLinks
export const isHideDonationButton = state => state.globalSettings.hideDonationButton
export const isDisableUpdater = state => state.globalSettings.disableUpdater
export const getProjectName = state => state.globalSettings.projectName
export const getEventMode = state => state.globalSettings.eventMode
// Admins are exempt from the event mode
export const isEventModeRestricted = (state, getters, rootState, rootGetters) => !!state.globalSettings.eventMode && !rootGetters['auth/isAdmin']
export const isShowDonateDialog = state => state.showDonateDialog
export const showExternalLinksAsQrCode = state => state.externalLink.asQrCode
export const getExternalLink = state => state.externalLink.destination
export const getTrigger = state => state.externalLink.trigger
export const getDefaultFilter = state => state.defaultFilter
export const getHotspot = state => state.hotspot
export const getWifiStatus = state => state.wifiStatus
export const getWifiKnown = state => state.wifiKnown
// The page is opened on the machine itself (its touchscreen)
const LOOPBACK_HOST = /^(localhost|127(\.\d{1,3}){3}|\[::1\])$/i
// Who may change the WiFi, as the backend checks it (WifiService.mayManage): admins, and while the hotspot runs the
// autologin session on the machine itself
export const canManageWifi = (state, getters, rootState, rootGetters) => rootGetters['auth/isAdmin'] ||
  (!!state.hotspot && rootGetters['auth/isDefaultUserSession'] && LOOPBACK_HOST.test(location.hostname))
export const isHotspotInfoOpen = state => state.hotspotInfoOpen
