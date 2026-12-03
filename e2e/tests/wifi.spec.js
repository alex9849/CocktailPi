import { test, expect, notification } from './helpers.js'

// WiFi settings and the hotspot screen. The test backend has no NetworkManager (the feature reports "not available"),
// so everything beyond that runs against mocked /api/wifi responses.

const HOTSPOT = {
  ssid: 'CocktailPi-97E3',
  password: 'abcd2345ef',
  setupUrl: 'http://10.42.0.1/admin/system/network',
  manual: false,
  canManage: true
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

test('without NetworkManager the WiFi settings are not available', async ({ page }) => {
  await page.goto('/admin/system/network')
  const card = page.locator('[data-test="wifi-card"]')
  await expect(card.locator('[data-test="wifi-not-available"]')).toContainText('not available')
  await expect(card.locator('[data-test="wifi-scan"]')).toHaveCount(0)
  await expect(page.locator('[data-test="hotspot-dialog"]')).toHaveCount(0)
})

test('an admin sees the status, the networks in range and connects to one', async ({ page }) => {
  const requests = await mockWifi(page)
  await page.goto('/admin/system/network')
  const card = page.locator('[data-test="wifi-card"]')
  await expect(card.locator('[data-test="wifi-status-wifi"]')).toContainText('Connected to Home')
  await expect(card.locator('[data-test="wifi-status-lan"]')).toContainText('192.168.1.21')
  await expect(card.locator('[data-test="wifi-status-hotspot"]')).toContainText('Off')
  const networks = card.locator('[data-test="wifi-network"]')
  await expect(networks).toHaveText([/Home\s*Connected/, 'Neighbour', 'Cafe'])
  await expect(card.locator('[data-test="wifi-known-network"]')).toHaveText([/Home/])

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
  await page.goto('/admin/system/network')
  const card = page.locator('[data-test="wifi-card"]')
  await card.locator('[data-test="wifi-forget"]').click()
  await page.getByRole('button', { name: 'Forget' }).click()
  await expect(notification(page, 'Network forgotten')).toBeVisible()
  expect(requests.some(r => r.method === 'DELETE' && r.path.endsWith('/known/uuid-home'))).toBe(true)

  await card.locator('[data-test="wifi-hotspot-start"]').click()
  await expect(notification(page, 'Hotspot started')).toBeVisible()
  expect(requests.some(r => r.method === 'PUT' && r.path.endsWith('/hotspot'))).toBe(true)
})

test('an admin gives the hotspot a new password after a confirmation', async ({ page }) => {
  const requests = await mockWifi(page)
  await page.goto('/admin/system/network')
  await page.locator('[data-test="wifi-hotspot-password"]').click()
  await expect(page.getByText('have to join it again with the new password')).toBeVisible()
  await page.getByRole('button', { name: 'New password' }).last().click()
  await expect(notification(page, 'The hotspot has a new password')).toBeVisible()
  expect(requests.some(r => r.method === 'DELETE' && r.path.endsWith('/hotspot/password'))).toBe(true)
})

test('while the hotspot runs, the screen shows how to join it and where to set up the WiFi', async ({ page }) => {
  await mockWifi(page, { hotspot: HOTSPOT, statusBody: status({ wifiConnected: false, ssid: null }) })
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

test.describe('not logged in', () => {
  test.use({ loginAs: null })

  test('the login page shows the hotspot, without the WiFi settings', async ({ page }) => {
    await mockWifi(page, { hotspot: { ...HOTSPOT, canManage: false } })
    await page.goto('/login')
    const dialog = page.locator('[data-test="hotspot-dialog"]')
    await expect(dialog.locator('[data-test="hotspot-ssid"]')).toHaveText('CocktailPi-97E3')
    await expect(dialog.locator('[data-test="hotspot-change-wifi"]')).toHaveCount(0)
  })
})

test('the hotspot screen disappears when the hotspot is stopped', async ({ page }) => {
  let hotspot = { ...HOTSPOT, manual: true }
  await page.route('**/api/wifi/hotspot', route => hotspot
    ? route.fulfill({ status: 200, contentType: 'application/json', body: JSON.stringify(hotspot) })
    : route.fulfill({ status: 204 }))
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
  hotspot = null
  await page.locator('.q-header').getByRole('button', { name: 'admin' }).click()
  await expect(page.locator('[data-test="hotspot-menu-item"]')).toHaveCount(0, { timeout: 15_000 })
})
