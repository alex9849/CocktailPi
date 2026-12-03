export const getAppearanceSettings = (state) => state.appearance

export const getNormalColors = (state) => state.appearance.colors.normal

export const getSvColors = (state) => state.appearance.colors.simpleView

export const getIsKiosk = (state) => state.isKiosk

// The on-screen keyboard of the kiosk is active. Selects with use-input then open their options in a dialog,
// a menu would open behind the keyboard.
export const getIsKioskKeyboard = (state) => state.isKiosk && !!state.appearance.kioskKeyboard?.enable

export const getPasswordOnlyLogin = (state) => state.passwordOnlyLogin

// Set by the server (the public demo): features that act on the host or on all visitors are not available
export const isDemoMode = (state) => state.demoMode
