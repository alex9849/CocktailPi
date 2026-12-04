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
    // the running WiFi hotspot (null: none): pushed over the WebSocket to every logged-in session
    hotspot: null,
    // WiFi status and saved networks: over the WebSocket, only for sessions that may change the WiFi (null otherwise)
    wifiStatus: null,
    wifiKnown: null,
    // the hotspot screen (how to join it) is open; opened from the user menu or when the hotspot starts
    hotspotInfoOpen: false,
    // the queued orders, oldest first: pushed over the WebSocket
    orderQueue: [],
    // the ids of the orders queued in this browser
    ownQueueEntryIds: JSON.parse(localStorage.getItem('ownQueueEntryIds') || '[]')
  }
}
