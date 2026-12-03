export default function () {
  return {
    isKiosk: false,
    passwordOnlyLogin: false,
    demoMode: false,
    appearance: {
      language: 'en_US',
      recipePageSize: 12,
      kioskKeyboard: {
        enable: false,
        language: 'english'
      },
      colors: {
        normal: {
          header: '#85452b',
          headerText: '#000000',
          sidebar: '#bf947b',
          sidebarText: '#000000',
          background: '#ffffff',
          backgroundText: '#000000',
          btnPrimary: '#85452b',
          btnPrimaryText: '#000000',
          btnNavigation: '#bf947b',
          btnNavigationActive: '#fddfb1',
          btnNavigationText: '#000000',
          cardPrimary: '#f3f3f3',
          cardPrimaryText: '#000000',
          cardSecondary: '#fdfdfe',
          cardSecondaryText: '#000000'
        },
        simpleView: {
          header: '#1a237e',
          headerText: '#000000',
          sidebar: '#616161',
          sidebarText: '#000000',
          btnPrimary: '#616161',
          btnPrimaryText: '#000000',
          btnNavigation: '#616161',
          btnNavigationActive: '#b968c7',
          btnNavigationText: '#000000',
          cocktailProgress: '#1b5e20'
        }
      }
    }
  }
}
