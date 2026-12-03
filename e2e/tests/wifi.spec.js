import { test, expect, notification, Role, createUser, setDefaultUser } from './helpers.js'

// WiFi settings and the hotspot screen. The test backend has no NetworkManager (the feature reports "not available"),
// so everything beyond that runs against mocked data: the actions and the scan over HTTP (/api/wifi/**), the state
// that logged-in clients get pushed (/user/topic/wifi) by rewriting the STOMP frames of the real WebSocket.

const HOTSPOT = {
  ssid: 'CocktailPi-97E3',
  password: 'abcd2345ef',
  setupUrl: 'http://10.42.0.1/admin/system/network',
  manual: false
}

function status (overrides = {}) {
  return {
    available: true,
    wifiConnected: true,
    ssid: 'Home',
    signal: 80,
    wifiIp: '192.168.1.20',
    lanConnected: true,
    lanIp: '192.168.1.21',
    ...overrides
  }
}

const NETWORKS = [
  { ssid: 'Home', signal: 80, secured: true, active: true },
  { ssid: 'Neighbour', signal: 55, secured: true, active: false },
  { ssid: 'Cafe', signal: 30, secured: false, active: false }
]

const KNOWN = [{ id: 'uuid-home', ssid: 'Home', active: true }]

/** What an admin gets over the WebSocket (others get status and known as null) */
function update ({ hotspot = null, statusBody = status(), known = KNOWN } = {}) {
  return { hotspot, status: statusBody, known }
}

/** Mocks the WiFi API. @return the requests the page sent (method + path + body) */
async function mockWifi (page, { statusBody = status(), networks = NETWORKS, known = KNOWN, hotspot = null } = {}) {
  const requests = []
  const json = (route, body) => route.fulfill({ status: 200, contentType: 'application/json', body: JSON.stringify(body) })
  await page.route('**/api/wifi/**', async route => {
    const request = route.request()
    const path = new URL(request.url()).pathname
    requests.push({ method: request.method(), path, body: request.postDataJSON?.() ?? null })
    if (path.endsWith('/hotspot') && request.method() === 'GET') {
      return hotspot ? json(route, hotspot) : route.fulfill({ status: 204 })
    }
    if (path.endsWith('/status') || path.endsWith('/connect') || path.endsWith('/hotspot') || path.endsWith('/password')) {
      return json(route, statusBody)
    }
    if (path.endsWith('/networks')) {
      return json(route, networks)
    }
    if (path.endsWith('/known')) {
      return json(route, known)
    }
    return route.fulfill({ status: 200 })
  })
  return requests
}

const WIFI_TOPIC = '/user/topic/wifi'

function wifiFrame (subscription, body) {
  return `MESSAGE\ndestination:${WIFI_TOPIC}\ncontent-type:application/json\nsubscription:${subscription}\n` +
    `message-id:e2e-${Math.random().toString(36).slice(2)}\n\n${JSON.stringify(body)}\u0000`
}

/**
 * Passes the app's WebSocket (SockJS: ws://host/websocket/<server>/<session>/websocket) through to the backend, but
 * replaces what the backend sends on /user/topic/wifi with `initial`. push() sends a new state, like the backend
 * does when something changes.
 */
async function mockWifiSocket (page, initial) {
  let current = initial
  const clients = []
  await page.routeWebSocket(/\/websocket\/.+\/websocket$/, ws => {
    const client = { ws, subscription: null }
    clients.push(client)
    const server = ws.connectToServer()
    ws.onMessage(message => {
      // SockJS client frames: a JSON array of STOMP frames
      for (const frame of JSON.parse(String(message))) {
        const subscribe = /^SUBSCRIBE\n/.test(frame) && frame.includes(`\ndestination:${WIFI_TOPIC}\n`) && /\nid:([^\n]+)/.exec(frame)
        if (subscribe) {
          client.subscription = subscribe[1]
        }
      }
      server.send(message)
    })
    ws.onClose(() => clients.splice(clients.indexOf(client), 1))
    server.onMessage(message => {
      const text = String(message)
      if (!text.startsWith('a[')) {
        ws.send(message)
        return
      }
      // SockJS server frames: 'a' + a JSON array of STOMP frames
      const frames = JSON.parse(text.slice(1)).map(frame => frame.startsWith('MESSAGE\n') && frame.includes(`\ndestination:${WIFI_TOPIC}\n`)
        ? wifiFrame(/\nsubscription:([^\n]+)/.exec(frame)[1], current)
        : frame)
      ws.send('a' + JSON.stringify(frames))
    })
  })
  return {
    push (next) {
      current = next
      for (const { ws, subscription } of clients) {
        if (subscription) {
          ws.send('a' + JSON.stringify([wifiFrame(subscription, next)]))
        }
      }
    }
  }
}

/** Resolves when the app has got the WiFi state over the WebSocket */
function wifiStateReceived (page) {
  return page.waitForEvent('websocket', ws => new URL(ws.url()).pathname.startsWith('/websocket/'))
    .then(ws => ws.waitForEvent('framereceived', { predicate: f => String(f.payload).includes(WIFI_TOPIC), timeout: 15_000 }))
}

test('without NetworkManager the WiFi settings are not available', async ({ page }) => {
  // the real backend pushes its state (not available, no hotspot) when the app subscribes
  const received = wifiStateReceived(page)
  await page.goto('/admin/system/network')
  const frame = await received
  expect(String(frame.payload)).toContain('\\"available\\":false')
  const card = page.locator('[data-test="wifi-card"]')
  await expect(card.locator('[data-test="wifi-not-available"]')).toContainText('not available')
  await expect(card.locator('[data-test="wifi-scan"]')).toHaveCount(0)
  await expect(page.locator('[data-test="hotspot-dialog"]')).toHaveCount(0)
})

test('an admin sees the status, the networks in range and connects to one', async ({ page }) => {
  const requests = await mockWifi(page)
  const socket = await mockWifiSocket(page, update())
  await page.goto('/admin/system/network')
  const card = page.locator('[data-test="wifi-card"]')
  await expect(card.locator('[data-test="wifi-status-wifi"]')).toContainText('Connected to Home')
  await expect(card.locator('[data-test="wifi-status-lan"]')).toContainText('192.168.1.21')
  await expect(card.locator('[data-test="wifi-status-hotspot"]')).toContainText('Off')
  const networks = card.locator('[data-test="wifi-network"]')
  await expect(networks).toHaveText([/Home\s*Connected/, 'Neighbour', 'Cafe'])
  await expect(card.locator('[data-test="wifi-known-network"]')).toHaveText([/Home/])

  // changes made elsewhere arrive over the WebSocket: no request, the networks in range keep the last scan
  const requestCount = requests.length
  socket.push(update({
    statusBody: status({ wifiConnected: false, ssid: null, signal: null, wifiIp: null }),
    known: [...KNOWN, { id: 'uuid-cafe', ssid: 'Cafe', active: false }]
  }))
  await expect(card.locator('[data-test="wifi-status-wifi"]')).toContainText('Not connected')
  await expect(networks).toHaveText([/Home\s*Saved/, 'Neighbour', /Cafe\s*Saved/])
  await expect(card.locator('[data-test="wifi-known-network"]')).toHaveText([/Home/, /Cafe/])
  expect(requests).toHaveLength(requestCount)
  socket.push(update())
  await expect(networks).toHaveText([/Home\s*Connected/, 'Neighbour', 'Cafe'])

  // a protected network asks for its password (8 - 63 characters)
  await networks.filter({ hasText: 'Neighbour' }).click()
  const dialog = page.locator('[data-test="wifi-connect-dialog"]')
  await expect(dialog).toContainText('Connect to Neighbour')
  await dialog.getByLabel('Password').fill('short')
  await dialog.locator('[data-test="wifi-connect"]').click()
  await expect(dialog).toContainText('8 to 63 characters')
  expect(requests.filter(r => r.path.endsWith('/connect'))).toHaveLength(0)
  await dialog.getByLabel('Password').fill('secret-password')
  await dialog.locator('[data-test="wifi-connect"]').click()
  await expect(notification(page, 'Connected to Neighbour')).toBeVisible()
  await expect(dialog).toHaveCount(0)
  expect(requests.find(r => r.path.endsWith('/connect')).body).toEqual({ ssid: 'Neighbour', password: 'secret-password' })

  // an open network: no password
  await networks.filter({ hasText: 'Cafe' }).click()
  await expect(dialog).toContainText('not protected by a password')
  await dialog.locator('[data-test="wifi-connect"]').click()
  await expect(dialog).toHaveCount(0)
  expect(requests.filter(r => r.path.endsWith('/connect')).at(-1).body).toEqual({ ssid: 'Cafe', password: null })
})

test('an admin forgets a saved network and starts the hotspot', async ({ page }) => {
  const requests = await mockWifi(page)
  const socket = await mockWifiSocket(page, update())
  await page.goto('/admin/system/network')
  const card = page.locator('[data-test="wifi-card"]')
  await card.locator('[data-test="wifi-forget"]').click()
  await page.getByRole('button', { name: 'Forget' }).click()
  await expect(notification(page, 'Network forgotten')).toBeVisible()
  expect(requests.some(r => r.method === 'DELETE' && r.path.endsWith('/known/uuid-home'))).toBe(true)

  await card.locator('[data-test="wifi-hotspot-start"]').click()
  await expect(notification(page, 'Hotspot started')).toBeVisible()
  expect(requests.some(r => r.method === 'PUT' && r.path.endsWith('/hotspot'))).toBe(true)
  // the backend pushes the running hotspot to all clients
  socket.push(update({ hotspot: { ...HOTSPOT, manual: true }, known: [] }))
  await expect(card.locator('[data-test="wifi-status-hotspot"]')).toContainText('Active: CocktailPi-97E3')
  await expect(card.locator('[data-test="wifi-hotspot-stop"]')).toBeVisible()
  // started here: its screen opens right away
  await expect(page.locator('[data-test="hotspot-dialog"]')).toBeVisible()
})

test('an admin gives the hotspot a new password after a confirmation', async ({ page }) => {
  const requests = await mockWifi(page)
  await mockWifiSocket(page, update())
  await page.goto('/admin/system/network')
  await page.locator('[data-test="wifi-hotspot-password"]').click()
  await expect(page.getByText('have to join it again with the new password')).toBeVisible()
  await page.getByRole('button', { name: 'New password' }).last().click()
  await expect(notification(page, 'The hotspot has a new password')).toBeVisible()
  expect(requests.some(r => r.method === 'DELETE' && r.path.endsWith('/hotspot/password'))).toBe(true)
})

test('while the hotspot runs, the screen shows how to join it and where to set up the WiFi', async ({ page }) => {
  await mockWifi(page, { hotspot: HOTSPOT, statusBody: status({ wifiConnected: false, ssid: null }) })
  await mockWifiSocket(page, update({ hotspot: HOTSPOT, statusBody: status({ wifiConnected: false, ssid: null }) }))
  await page.goto('/dashboard')
  // started automatically: opens by itself
  const dialog = page.locator('[data-test="hotspot-dialog"]')
  await expect(dialog.locator('[data-test="hotspot-ssid"]')).toHaveText('CocktailPi-97E3')
  await expect(dialog.locator('[data-test="hotspot-password"]')).toHaveText('abcd2345ef')
  await expect(dialog.locator('[data-test="hotspot-qr-wifi"] svg')).toBeVisible()
  await expect(dialog.locator('[data-test="hotspot-qr-setup"] svg')).toBeVisible()
  await expect(dialog).toContainText('10.42.0.1/admin/system/network')

  // an admin goes to the network settings
  await dialog.locator('[data-test="hotspot-change-wifi"]').click()
  await expect(page).toHaveURL(/\/admin\/system\/network$/)
  await expect(dialog).toHaveCount(0)
  await expect(page.locator('[data-test="wifi-status-hotspot"]')).toContainText('Active: CocktailPi-97E3')

  // the user menu opens it again
  await page.locator('.q-header').getByRole('button', { name: 'admin' }).click()
  await page.locator('[data-test="hotspot-menu-item"]').click()
  await expect(dialog).toBeVisible()
})

test('the hotspot screen disappears when the hotspot is stopped, without polling', async ({ page }) => {
  // the HTTP endpoint keeps reporting the hotspot: the app must follow the WebSocket
  const requests = await mockWifi(page, { hotspot: { ...HOTSPOT, manual: true } })
  const socket = await mockWifiSocket(page, update({ hotspot: { ...HOTSPOT, manual: true } }))
  await page.goto('/dashboard')
  // started on another client: nothing in the way, only an entry in the user menu
  await expect(page.locator('[data-test="hotspot-dialog"]')).toHaveCount(0)
  await page.locator('.q-header').getByRole('button', { name: 'admin' }).click()
  // it leads to CocktailPi itself, not to the WiFi setup
  await page.locator('[data-test="hotspot-menu-item"]').click()
  const dialog = page.locator('[data-test="hotspot-dialog"]')
  await expect(dialog).toContainText('2. Open CocktailPi')
  await expect(dialog.locator('[data-test="hotspot-qr-setup"] svg')).toBeVisible()
  await expect(dialog).not.toContainText('/admin/system/network')
  await expect(dialog).toContainText('10.42.0.1')
  await dialog.getByRole('button', { name: 'Close' }).click()
  socket.push(update())
  await page.locator('.q-header').getByRole('button', { name: 'admin' }).click()
  await expect(page.locator('[data-test="hotspot-menu-item"]')).toHaveCount(0)
  await page.keyboard.press('Escape')
  // no polling while the WebSocket is connected (it would bring the hotspot back)
  const hotspotPolls = requests.filter(r => r.path.endsWith('/hotspot')).length
  await page.waitForTimeout(11_000)
  expect(requests.filter(r => r.path.endsWith('/hotspot'))).toHaveLength(hotspotPolls)
  await page.locator('.q-header').getByRole('button', { name: 'admin' }).click()
  await expect(page.locator('[data-test="hotspot-menu-item"]')).toHaveCount(0)
})

test.describe('not logged in', () => {
  test.use({ loginAs: null })

  test('the login page polls the hotspot, without the WiFi settings and without the loading bar', async ({ page }) => {
    let hotspot = HOTSPOT
    const polls = []
    await page.route('**/api/wifi/hotspot', route => {
      polls.push(Date.now())
      return hotspot
        ? route.fulfill({ status: 200, contentType: 'application/json', body: JSON.stringify(hotspot) })
        : route.fulfill({ status: 204 })
    })
    await page.goto('/login')
    const dialog = page.locator('[data-test="hotspot-dialog"]')
    await expect(dialog.locator('[data-test="hotspot-ssid"]')).toHaveText('CocktailPi-97E3')
    await expect(dialog.locator('[data-test="hotspot-change-wifi"]')).toHaveCount(0)

    // the next poll doesn't show the red loading bar (it is shown with opacity 1)
    await page.waitForLoadState('networkidle')
    await page.evaluate(() => {
      window.e2eAjaxBarShown = false
      const bar = document.querySelector('.q-loading-bar')
      new MutationObserver(() => {
        if (bar.style.opacity === '1') {
          window.e2eAjaxBarShown = true
        }
      }).observe(bar, { attributes: true })
    })
    hotspot = null
    const before = polls.length
    await expect(dialog).toHaveCount(0, { timeout: 15_000 })
    expect(polls.length).toBeGreaterThan(before)
    await page.waitForTimeout(500)
    expect(await page.evaluate(() => window.e2eAjaxBarShown)).toBe(false)
  })
})

test.describe('the autologin session at the machine', () => {
  test.use({ loginAs: null })

  test('sets up the WiFi from the hotspot screen in a dialog', async ({ page, api }) => {
    const guest = await createUser(api, 'wifi', Role.USER)
    try {
      await setDefaultUser(api, guest.id)
      const requests = await mockWifi(page, { hotspot: HOTSPOT, statusBody: status({ wifiConnected: false, ssid: null }) })
      // no admin: the WebSocket brings the hotspot only
      await mockWifiSocket(page, { hotspot: HOTSPOT, status: null, known: null })
      // the page runs on the machine itself (localhost)
      await page.goto('/dashboard')
      const dialog = page.locator('[data-test="hotspot-dialog"]')
      await dialog.locator('[data-test="hotspot-change-wifi"]').click()
      const wifiDialog = page.locator('[data-test="hotspot-wifi-dialog"]')
      await expect(wifiDialog.locator('[data-test="wifi-status-hotspot"]')).toContainText('Active: CocktailPi-97E3')
      await expect(wifiDialog.locator('[data-test="wifi-known-network"]')).toHaveText([/Home/])
      // fetched once
      expect(requests.filter(r => r.path.endsWith('/status'))).toHaveLength(1)
      expect(requests.filter(r => r.path.endsWith('/known'))).toHaveLength(1)
    } finally {
      await setDefaultUser(api, null, 300)
      await api.delete(`/api/user/${guest.id}`)
    }
  })
})
