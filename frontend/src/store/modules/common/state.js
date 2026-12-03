export default function () {
  return {
    lastRecipeListRoute: null,
    showDonateDialog: false,
    externalLink: {
      asQrCode: false,
      destination: null,
      trigger: false
    },
    globalSettings: {
      allowReversePumping: false,
      donation: {
        donated: false,
        showDisclaimer: false,
        disclaimerDelay: 30000
      },
      projectName: 'CocktailPi',
      hideProjectLinks: false,
      hideDonationButton: false,
      disableUpdater: false,
      eventMode: null
    },
    defaultFilter: {
      enable: false,
      filter: null
    },
    // the running WiFi hotspot (null: none): pushed over the WebSocket, polled by AppHotspot without it (login page)
    hotspot: null,
    // WiFi status and saved networks (admins get them over the WebSocket, the WiFi settings fetch them otherwise)
    wifiStatus: null,
    wifiKnown: null,
    // the hotspot screen (how to join it) is open; opened from the user menu or when the hotspot starts
    hotspotInfoOpen: false
  }
}
