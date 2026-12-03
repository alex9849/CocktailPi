#!/usr/bin/env node
/**
 * Regenerates the screenshots of the documentation (docs/public/img/screenshots and .../full).
 *
 * Usage (from docs/):  npm run screenshots [-- name1 name2 ...]
 *
 * Requirements:
 *  - a built server: `mvn -B -q package -DskipTests` in the repository root (backend/target/server.jar)
 *  - Playwright from the end-to-end tests: `cd e2e && npm ci && npx playwright install chromium`
 *  - optional: `npm i --no-save sharp` in docs/ for palette-compressed PNGs (otherwise plain PNGs)
 *
 * The script starts two servers with fresh databases in a temporary directory:
 *  - "demo": demo mode, like the public demo (seeded recipes, six filled pumps, reverse pumping, power limit)
 *  - "plain": no demo mode, for what the demo mode blocks (event mode, events & actions, images of collections)
 *    and for the order history (fast pumps). The WiFi screens are shown with the same mocked network state
 *    as the end-to-end tests use, because a development machine has no NetworkManager.
 *
 * Every image is taken at a device pixel ratio of 2: the "full" version keeps that resolution, the preview is
 * scaled to 1200 px width (phone screenshots: 600 px).
 */
import { spawn } from 'node:child_process'
import { createRequire } from 'node:module'
import { openSync, mkdtempSync, mkdirSync, rmSync, writeFileSync, existsSync } from 'node:fs'
import { tmpdir } from 'node:os'
import { dirname, join, resolve } from 'node:path'
import { fileURLToPath } from 'node:url'

const here = dirname(fileURLToPath(import.meta.url))
const repo = resolve(here, '../..')
const outDir = resolve(here, '../public/img/screenshots')
const jar = process.env.CP_JAR ?? join(repo, 'backend/target/server.jar')
const PORTS = { demo: Number(process.env.CP_DEMO_PORT ?? 8230), plain: Number(process.env.CP_PLAIN_PORT ?? 8232) }
// arguments: names of screenshots (without extension) to take only these; --demo / --plain: only one of the servers
const args = process.argv.slice(2)
const only = args.filter(a => !a.startsWith('--'))
const servers = { demo: !args.includes('--plain'), plain: !args.includes('--demo') }

const require = createRequire(join(repo, 'e2e/package.json'))
const { chromium } = require('playwright')
let sharp = null
try {
  sharp = (await import('sharp')).default
} catch {
  console.log('sharp not installed: PNGs are not palette-compressed')
}

const VIEWPORTS = {
  kiosk: { width: 1024, height: 600 }, // the usual 7" touchscreen of the machine
  desktop: { width: 1280, height: 744 },
  phone: { width: 390, height: 844 }
}
const PREVIEW_WIDTH = 1200

// ---------------------------------------------------------------------------------------------------------------
// servers

const running = []

async function startServer (name, args) {
  const dir = mkdtempSync(join(tmpdir(), `cocktailpi-docs-${name}-`))
  const port = PORTS[name]
  const proc = spawn('java', ['-jar', jar, `--server.port=${port}`, '--alex9849.app.isRaspberryPi=false',
    '--alex9849.app.disableUpdater=true', `--spring.datasource.url=jdbc:sqlite:${join(dir, 'docs.db')}`, ...args],
  { cwd: dir, stdio: ['ignore', openSync(join(dir, 'server.log'), 'w'), openSync(join(dir, 'server.log'), 'a')] })
  running.push({ proc, dir })
  const base = `http://localhost:${port}`
  for (let i = 0; i < 180; i++) {
    if (proc.exitCode !== null) throw new Error(`server ${name} stopped`)
    try {
      if ((await fetch(`${base}/api/system/version`)).ok) return base
    } catch {}
    await sleep(1000)
  }
  throw new Error(`server ${name} didn't start`)
}

/** @param keep keep the databases and logs (after an error) */
function stopServers (keep = false) {
  for (const { proc, dir } of running) {
    proc.kill()
    if (keep) {
      console.log(`server log: ${join(dir, 'server.log')}`)
    } else {
      setTimeout(() => rmSync(dir, { recursive: true, force: true }), 2000)
    }
  }
}

const sleep = ms => new Promise(resolve => setTimeout(resolve, ms))

// ---------------------------------------------------------------------------------------------------------------
// REST

class Api {
  constructor (base) { this.base = base }

  async login (username = 'Admin', password = '123456') {
    const res = await fetch(`${this.base}/api/auth/login`, {
      method: 'POST', headers: { 'Content-Type': 'application/json' }, body: JSON.stringify({ username, password, remember: true })
    })
    if (!res.ok) throw new Error(`login ${username}: ${res.status}`)
    this.auth = await res.json()
    return this
  }

  async send (method, path, body, { multipart } = {}) {
    const headers = { Authorization: `Bearer ${this.auth.accessToken}` }
    let payload
    if (multipart) {
      payload = new FormData()
      for (const [key, value] of Object.entries(multipart)) {
        payload.append(key, value instanceof Blob ? value : new Blob([JSON.stringify(value)], { type: 'application/json' }), value.name ?? key)
      }
    } else if (body !== undefined) {
      headers['Content-Type'] = 'application/json'
      payload = JSON.stringify(body)
    }
    const res = await fetch(`${this.base}${path}`, { method, headers, body: payload })
    const text = await res.text()
    if (!res.ok) throw new Error(`${method} ${path}: ${res.status} ${text}`)
    const location = res.headers.get('location')
    const json = text && (res.headers.get('content-type') ?? '').includes('json') ? JSON.parse(text) : null
    return json ?? (location ? { id: Number(location.substring(location.lastIndexOf('/') + 1)) } : null)
  }

  get (path) { return this.send('GET', path) }
  post (path, body) { return this.send('POST', path, body) }
  put (path, body) { return this.send('PUT', path, body) }
  patch (path, body) { return this.send('PATCH', path, body) }

  async image (path) {
    const res = await fetch(`${this.base}${path}`, { headers: { Authorization: `Bearer ${this.auth.accessToken}` } })
    return new Blob([await res.arrayBuffer()], { type: 'image/jpeg' })
  }

  async ingredient (name) {
    this.ingredients ??= await this.get('/api/ingredient/')
    const ingredient = this.ingredients.find(i => i.name === name)
    if (!ingredient) throw new Error(`ingredient ${name} not found`)
    return ingredient
  }

  async recipe (name) {
    const page = await this.get(`/api/recipe/?searchName=${encodeURIComponent(name)}&page=0`)
    const recipe = (page.content ?? page).find(r => r.name === name)
    if (!recipe) throw new Error(`recipe ${name} not found`)
    return recipe
  }

  async addToBar (...names) {
    for (const name of names) {
      await this.put(`/api/ingredient/${(await this.ingredient(name)).id}/bar`)
    }
  }

  /** A collection of seeded recipes. Images (from its first recipe) only outside of the demo mode. */
  async collection (name, description, recipeNames, { image = false } = {}) {
    const { id } = await this.post('/api/collection/', { name, description, completed: false })
    const recipes = []
    for (const recipeName of recipeNames) {
      const recipe = await this.recipe(recipeName)
      recipes.push(recipe)
      await this.post(`/api/collection/${id}/add`, recipe.id)
    }
    if (image) {
      await this.send('PUT', `/api/collection/${id}`, undefined, {
        multipart: { collection: { name, description, completed: false }, image: await this.image(`/api/recipe/${recipes[0].id}/image`) }
      })
    }
    return id
  }
}

// ---------------------------------------------------------------------------------------------------------------
// browser

let browser

async function open (base, api, viewport, { login = true } = {}) {
  const context = await browser.newContext({ viewport: VIEWPORTS[viewport], deviceScaleFactor: 2, locale: 'en-US' })
  if (login) {
    const auth = { ...api.auth }
    const user = auth.user
    delete auth.user
    await context.addInitScript(({ token, user }) => {
      if (!sessionStorage.getItem('docs-auth')) {
        sessionStorage.setItem('docs-auth', '1')
        localStorage.setItem('authToken', token)
        localStorage.setItem('user', user)
      }
    }, { token: JSON.stringify(auth), user: JSON.stringify(user) })
  }
  const page = await context.newPage()
  page.base = base
  page.go = async (path) => {
    await page.goto(base + path)
    await settle(page)
  }
  return page
}

/** Waits until the network is idle, images are loaded and animations are over. */
async function settle (page, ms = 800) {
  await page.waitForLoadState('networkidle').catch(() => {})
  // lazy images below the fold never load: give up after 5 s
  await page.evaluate(async () => {
    const loaded = Promise.all([...document.images].filter(i => !i.complete)
      .map(i => new Promise(resolve => { i.onload = i.onerror = resolve })))
    await Promise.race([loaded, new Promise(resolve => setTimeout(resolve, 5000))])
  })
  await page.waitForTimeout(ms)
}

const taken = []

/**
 * Saves the page (or the clip) as full/<file> and a preview with 1200 px width.
 * @param fullFile name of the full-size file if it differs (e.g. a JPG for photos)
 */
async function shot (page, file, { fullFile, clip } = {}) {
  if (only.length && !only.includes(file.replace(/\.\w+$/, ''))) return
  // the loading bar of the page requests
  await page.addStyleTag({ content: '.q-loading-bar { display: none !important }' })
  await page.mouse.move(0, 0).catch(() => {})
  const png = await page.screenshot({ clip, animations: 'disabled', caret: 'hide' })
  const full = fullFile ?? file
  await write(join(outDir, 'full', full), png, { width: null })
  // phone screenshots aren't scaled up: their preview is 600 px wide
  const previewWidth = page.viewportSize().width < 800 ? 600 : PREVIEW_WIDTH
  await write(join(outDir, file), png, { width: previewWidth })
  taken.push(file)
  console.log('  ✓', file)
}

async function write (path, png, { width }) {
  mkdirSync(dirname(path), { recursive: true })
  const jpg = path.endsWith('.jpg')
  if (sharp) {
    let image = sharp(png)
    if (width) image = image.resize({ width })
    image = jpg ? image.jpeg({ quality: 82, mozjpeg: true }) : image.png({ palette: true, quality: 90, compressionLevel: 9, effort: 10 })
    await image.toFile(path)
    return
  }
  // without sharp: let the browser scale the image
  if (!width && !jpg) {
    writeFileSync(path, png)
    return
  }
  const page = await browser.newPage()
  const size = await page.evaluate(async (src) => {
    const img = new Image()
    img.src = src
    await img.decode()
    return { w: img.naturalWidth, h: img.naturalHeight }
  }, `data:image/png;base64,${png.toString('base64')}`)
  const w = width ?? size.w
  const h = Math.round(size.h * w / size.w)
  await page.setViewportSize({ width: w, height: h })
  await page.setContent(`<body style="margin:0"><img style="display:block;width:${w}px;height:${h}px" src="data:image/png;base64,${png.toString('base64')}"></body>`)
  writeFileSync(path, await page.screenshot(jpg ? { type: 'jpeg', quality: 82 } : {}))
  await page.close()
}

/** Waits until the app shows a production in the given state (RUNNING, MANUAL_ACTION_REQUIRED, ...) */
async function waitForProduction (page, ...states) {
  await page.waitForFunction(states => states.includes(document.querySelector('#q-app')?.__vue_app__?.config
    .globalProperties.$store.getters['cocktailProgress/getCurrentProgress']?.state), states, { timeout: 60_000 })
}

/** Order with the defaults of the recipe */
const ORDER = { ingredientGroupReplacements: [], customisations: { boost: 100, additionalIngredients: [] } }

/** Simple view: searches the recipe by name and opens its order dialog */
async function openSimpleRecipe (page, name) {
  await page.getByRole('button', { name: 'Filter' }).click()
  await page.getByLabel('Name').fill(name)
  await page.getByRole('button', { name: 'Search' }).click()
  await settle(page)
  await page.getByRole('main').getByText(name, { exact: true }).click()
  await settle(page)
}

async function cancelProduction (api) {
  await api.send('DELETE', '/api/cocktail/').catch(() => {})
  // the backend keeps the cancelled production for 5 s
  await sleep(6500)
}

// ---------------------------------------------------------------------------------------------------------------
// WiFi: the same mocked state as in e2e/tests/wifi.spec.js (the development machine has no NetworkManager)

const WIFI_TOPIC = '/user/topic/wifi'
const HOTSPOT = { ssid: 'CocktailPi-7K3D', password: 'kq4x9mzt2w', setupUrl: 'http://10.42.0.1/admin/system/network', manual: false }
const WIFI_STATUS = { available: true, wifiConnected: true, ssid: 'Living room', signal: 78, wifiIp: '192.168.1.20', lanConnected: false, lanIp: null }
const NETWORKS = [
  { ssid: 'Living room', signal: 78, secured: true, active: true },
  { ssid: 'Garden party', signal: 61, secured: true, active: false },
  { ssid: 'Guests', signal: 35, secured: false, active: false }
]
const KNOWN = [{ id: 'docs-living-room', ssid: 'Living room', active: true }]

async function mockWifi (page, state) {
  const json = (route, body) => route.fulfill({ status: 200, contentType: 'application/json', body: JSON.stringify(body) })
  await page.route('**/api/wifi/**', route => {
    const path = new URL(route.request().url()).pathname
    if (path.endsWith('/networks')) return json(route, NETWORKS)
    if (/\/(status|connect|hotspot|password)$/.test(path)) return json(route, state.status)
    return route.fulfill({ status: 200 })
  })
  const frame = (subscription, body) => `MESSAGE\ndestination:${WIFI_TOPIC}\ncontent-type:application/json\nsubscription:${subscription}\n` +
    `message-id:docs-${Math.random().toString(36).slice(2)}\n\n${JSON.stringify(body)}\u0000`
  await page.routeWebSocket(/\/websocket\/.+\/websocket$/, ws => {
    const server = ws.connectToServer()
    ws.onMessage(message => server.send(message))
    server.onMessage(message => {
      const text = String(message)
      if (!text.startsWith('a[')) return ws.send(message)
      const frames = JSON.parse(text.slice(1)).map(f => f.startsWith('MESSAGE\n') && f.includes(`\ndestination:${WIFI_TOPIC}\n`)
        ? frame(/\nsubscription:([^\n]+)/.exec(f)[1], state)
        : f)
      ws.send('a' + JSON.stringify(frames))
    })
  })
}

// ---------------------------------------------------------------------------------------------------------------
// the screenshots

async function demoShots (base) {
  const api = await new Api(base).login()
  await api.put('/api/system/settings/sawdonationdisclaimer')
  // owned ingredients that aren't on a pump: CocktailPi asks for them during the production
  await api.addToBar('Lime Juice', 'Lemon Juice', 'Soda Water', 'Simple Syrup', 'Mint Leaves', 'Lime', 'Cranberry Juice', 'Tonic Water',
    'Cointreau', 'Prosecco')

  console.log('touchscreen (demo)')
  let page = await open(base, api, 'kiosk')
  await page.go('/simple/recipe')
  // filter drawer: only the recipes that can be made with the pumps and the bar
  await page.getByRole('button', { name: 'Filter' }).click()
  await page.getByText('Fabricable with owned ingredients').click()
  // clicking scrolled the drawer: show it from the top
  await page.locator('.q-drawer__content').evaluate(e => { e.scrollTop = 0 })
  await settle(page)
  await shot(page, 'sv_filter.png')
  // searching closes the drawer
  await page.getByRole('button', { name: 'Search' }).click()
  await settle(page, 1500)
  await shot(page, 'sv_recipes.png')

  await page.go('/simple/recipe/ingredients')
  await shot(page, 'sv_pumpable_ingredients.png')

  await page.go('/simple/recipe')
  await openSimpleRecipe(page, 'Screwdriver')
  await shot(page, 'order_dialog.png')
  await page.getByRole('dialog').getByText('Adjust', { exact: true }).click()
  await settle(page)
  await shot(page, 'order_customizer.png')

  // a real order: the demo pumps run in software
  await api.put(`/api/cocktail/${(await api.recipe('Screwdriver')).id}`, ORDER)
  await page.go('/simple/orderprogress')
  await waitForProduction(page, 'RUNNING')
  await sleep(3000)
  await shot(page, 'order_production.png')
  await cancelProduction(api)

  // a recipe with an ingredient from the bar: CocktailPi asks to add it by hand
  await api.put(`/api/cocktail/${(await api.recipe('Gin and Tonic')).id}`, ORDER)
  await page.go('/simple/orderprogress')
  await waitForProduction(page, 'MANUAL_INGREDIENT_ADD', 'MANUAL_ACTION_REQUIRED')
  await settle(page)
  await shot(page, 'order_production_manual_interaction.png')
  await cancelProduction(api)
  await page.close()

  console.log('admin (demo)')
  page = await open(base, api, 'desktop')
  await page.go('/recipe/public')
  await shot(page, 'recipes_desktop.png')
  const screwdriver = await api.recipe('Screwdriver')
  await page.go(`/recipe/${screwdriver.id}`)
  await shot(page, 'recipe_details.png')
  await page.getByRole('button', { name: 'Make cocktail' }).click()
  await settle(page)
  // the pumps of the order dialog: refill and pump up without the admin pages
  await page.getByRole('dialog').getByText('Pumps', { exact: true }).click()
  await settle(page)
  await shot(page, 'order_dialog_desktop.png')
  await page.go('/admin/pump')
  await shot(page, 'management_pump.png')
  const pumps = await api.get('/api/pump/')
  await page.go(`/admin/pump/${pumps.sort((a, b) => a.id - b.id)[0].id}/edit`)
  // the calibration step
  await page.getByText('Calibrate', { exact: true }).first().click()
  await settle(page)
  await shot(page, 'management_pump_setup.png')
  await page.go('/admin/pump/settings/reversepumping')
  await shot(page, 'reverse_pumping.png')
  await page.go('/admin/pump/settings/powerlimit')
  await shot(page, 'power_limit.png')
  await page.go('/admin/ingredient')
  await shot(page, 'management_ingredients.png')
  await page.go('/admin/glass')
  await shot(page, 'management_glass.png')
  await page.go('/admin/gpio')
  await shot(page, 'management_gpio.png')
  await page.go('/admin/system/appearance')
  await shot(page, 'management_system.png')
  await page.go('/bar')
  await shot(page, 'bar.png')
  await page.go('/shopping-advisor')
  await shot(page, 'shopping_advisor.png')
  await page.close()

  console.log('phone (demo)')
  page = await open(base, api, 'phone')
  await page.go('/recipe/public')
  await shot(page, 'recipes_phone.png')
  await page.go(`/recipe/${screwdriver.id}`)
  await page.getByRole('button', { name: 'Make cocktail' }).click()
  await settle(page)
  await shot(page, 'order_dialog_phone.png')
  await page.close()
}

/**
 * Puts the ingredients on fast, filled and pumped up DC pumps (for the order history). Development builds already
 * have pumps without ingredients (dev mode): they are reused, otherwise pumps are created on the local board.
 */
async function setUpPumps (api, ingredientNames) {
  const existing = (await api.get('/api/pump/')).filter(p => p.type === 'dc').sort((a, b) => a.id - b.id)
  for (const [i, name] of ingredientNames.entries()) {
    const id = existing[i]?.id ?? (await api.post('/api/pump/', { type: 'dc' })).id
    const ingredient = await api.ingredient(name)
    await api.patch(`/api/pump/${id}`, {
      type: 'dc', timePerClInMs: 100, tubeCapacityInMl: 5, isPowerStateHigh: true,
      ...(existing[i] ? {} : { pin: { boardId: 1, nr: 20 + i } }),
      currentIngredientId: ingredient.id, fillingLevelInMl: 1000, isPumpedUp: true
    })
  }
}

/** Orders a recipe as the given user. Waits while another cocktail is still being made. */
async function order (admin, user, recipeName, extra = {}) {
  const id = (await admin.recipe(recipeName)).id
  for (let i = 0; ; i++) {
    try {
      return await user.put(`/api/cocktail/${id}`, { ...ORDER, ...extra })
    } catch (e) {
      if (i > 60 || !/already being fabricated|still finishing/.test(e.message)) throw e
      // the previous cocktail may wait for an ingredient added by hand
      await admin.post('/api/cocktail/continueproduction').catch(() => {})
      await sleep(2000)
    }
  }
}

async function plainShots (base) {
  const api = await new Api(base).login()
  await api.put('/api/system/settings/sawdonationdisclaimer')
  // a few users, like on a real machine
  const users = {}
  for (const [username, adminLevel] of [['Anna', 1], ['Ben', 2], ['Chris', 3], ['Kiosk', 1], ['Menu', 0]]) {
    await api.post('/api/user/', { username, password: 'docs-password', adminLevel, accountNonLocked: true })
    users[username] = await new Api(base).login(username, 'docs-password')
  }
  const kiosk = (await api.get('/api/user/')).find(u => u.username === 'Kiosk')
  await api.put(`/api/user/${kiosk.id}`, {
    updatePassword: false,
    userDto: { username: 'Kiosk', password: 'unchanged', adminLevel: 1, accountNonLocked: true, defaultUserLocal: true, defaultUserIdleTimeoutSeconds: 300 }
  })
  // fast pumps for the order history
  await setUpPumps(api, ['Absolut Vodka', 'Tanqueray Imported London', 'Orange Juice', 'Cranberry Juice'])
  await api.addToBar('Tonic Water', 'Lime Juice', 'Cointreau', 'Soda Water', 'Lime')

  await api.collection('Summer party', 'Fresh and fruity drinks for warm evenings',
    ['Aloha Screwdriver', 'Bay Breeze', 'Cape Codder', 'Screwdriver', 'Sex on the Beach'], { image: true })
  await api.collection('Gin classics', 'Everything with gin', ['Gin and Tonic', 'Gimlet', 'Gin Fizz', 'Negroni', 'White Lady'], { image: true })
  await api.collection('Alcohol-free', 'For drivers and kids', ['Afterglow', 'Shirley Temple', 'Virgin Mojito'], { image: true })

  console.log('order history (plain)')
  await order(api, users.Anna, 'Screwdriver')
  await order(api, users.Ben, 'Cape Codder', { customisations: { boost: 130, additionalIngredients: [] } })
  await order(api, users.Chris, 'Screwdriver', { amountOrderedInMl: 200 })
  await order(api, users.Anna, 'Cape Codder')
  // let the last one finish as well
  for (let i = 0; i < 10; i++) {
    await api.post('/api/cocktail/continueproduction').catch(() => {})
    await sleep(2000)
  }

  let page = await open(base, api, 'desktop')
  await page.go('/history')
  await shot(page, 'order_history.png')
  await page.go('/history/statistics')
  await shot(page, 'order_statistics.png')

  // user editor of the kiosk user: role and autologin
  await page.go(`/admin/user/${kiosk.id}/edit`)
  await shot(page, 'user_editor.png')
  await page.go('/admin/user')
  await shot(page, 'management_user.png')

  // events & actions
  await api.send('POST', '/api/eventaction/', undefined, {
    multipart: {
      eventAction: { type: 'execPy', trigger: 'COCKTAIL_PRODUCTION_FINISHED', executionGroups: ['LED'], comment: 'Blink the LED strip' },
      file: new File(['print("Cheers!")\n'], 'blink_leds.py', { type: 'text/x-python' })
    }
  })
  await api.send('POST', '/api/eventaction/', undefined, {
    multipart: {
      eventAction: { type: 'callUrl', trigger: 'COCKTAIL_PRODUCTION_STARTED', executionGroups: [], comment: 'Notify the home automation', requestMethod: 'POST', url: 'http://homeautomation.local/api/cocktail-started' }
    }
  })
  await page.go('/admin/event')
  await shot(page, 'events.png')
  await page.go('/admin/transfer/backup')
  await shot(page, 'backup.png')
  await page.go('/admin/transfer/export')
  await shot(page, 'export.png')

  // WiFi: mocked network state (see above)
  await page.close()
  page = await open(base, api, 'desktop')
  await mockWifi(page, { hotspot: null, status: WIFI_STATUS, known: KNOWN })
  await page.go('/admin/system/network')
  await page.locator('[data-test="wifi-scan"]').click().catch(() => {})
  await settle(page)
  await page.evaluate(() => window.scrollTo(0, 0))
  await settle(page, 500)
  await shot(page, 'wifi_settings.png')
  await page.close()

  console.log('touchscreen (plain)')
  // the kiosk: no network yet, CocktailPi opened its hotspot
  page = await open(base, api, 'kiosk', { login: false })
  await mockWifi(page, { hotspot: HOTSPOT, status: { ...WIFI_STATUS, wifiConnected: false, ssid: null, signal: null, wifiIp: null }, known: [] })
  await page.go('/simple/recipe')
  await page.locator('[data-test="hotspot-dialog"]').waitFor()
  await settle(page)
  await shot(page, 'hotspot.png')
  await page.close()

  page = await open(base, api, 'kiosk')
  await page.go('/simple/collection')
  await shot(page, 'sv_collections.png')
  await page.close()

  // event mode: the "Summer party" collection is the menu
  const summer = (await api.get('/api/collection/')).find(c => c.name === 'Summer party')
  page = await open(base, api, 'desktop')
  await page.go('/admin/system/recipes')
  const card = page.locator('[data-test="event-mode-card"]')
  await card.locator('[data-test="event-mode-toggle"]').click()
  await card.locator('[data-test="event-mode-collection"]').click()
  await page.getByRole('option', { name: summer.name }).click()
  await card.locator('[data-test="event-mode-save"]').click()
  // until the notification is gone
  await settle(page, 6000)
  await shot(page, 'event_mode.png')
  await page.close()
  page = await open(base, users.Anna, 'kiosk')
  await page.go('/simple/recipe')
  await shot(page, 'sv_event_mode.png')
  await page.close()
  await api.send('PUT', '/api/system/settings/eventmode', null)

  page = await open(base, api, 'desktop', { login: false })
  await page.go('/login')
  await shot(page, 'desktop_login.png', { fullFile: 'desktop_login.jpg' })
  await page.close()
}

async function main () {
  browser = await chromium.launch()
  try {
    const [demo, plain] = await Promise.all([
      servers.demo && startServer('demo', ['--alex9849.app.demoMode=true']),
      servers.plain && startServer('plain', ['--alex9849.app.demoMode=false'])
    ])
    if (demo) await demoShots(demo)
    if (plain) await plainShots(plain)
  } catch (e) {
    await browser.close()
    stopServers(true)
    throw e
  }
  await browser.close()
  stopServers()
  console.log(`${taken.length} screenshots written to ${outDir}`)
}

process.on('SIGINT', () => { stopServers(); process.exit(1) })
await main()
