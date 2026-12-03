import { test as base, expect } from '@playwright/test'

export { Role } from '../../frontend/src/models/Role.js'

export const ADMIN = { username: 'admin', password: '123456' }

/** Short random suffix, so that tests sharing one database don't collide (ingredient names are limited to 30 chars). */
export function uid () {
  return Math.random().toString(36).slice(2, 8)
}

/** POST /api/auth/login and return the JWT response ({accessToken, tokenExpiration, tokenType, user}). */
export async function apiLogin (request, { username, password }) {
  const response = await request.post('/api/auth/login', { data: { username, password, remember: false } })
  expect(response.status(), `login of ${username}`).toBe(200)
  return response.json()
}

/**
 * Tiny REST client authenticated with a JWT (same requests as the backend's ApiClient in the Java endpoint tests).
 */
export class Api {
  constructor (request, token) {
    this.request = request
    this.headers = { Authorization: `Bearer ${token}` }
  }

  static async login (request, credentials = ADMIN) {
    const auth = await apiLogin(request, credentials)
    return new Api(request, auth.accessToken)
  }

  async send (method, path, options = {}) {
    const response = await this.request.fetch(path, { method, headers: this.headers, ...options })
    const text = await response.text()
    let body = null
    if (text && (response.headers()['content-type'] || '').includes('json')) {
      body = JSON.parse(text)
    }
    return { status: response.status(), body, location: response.headers().location }
  }

  async expectOk (method, path, options) {
    const res = await this.send(method, path, options)
    expect(res.status, `${method} ${path} -> ${JSON.stringify(res.body)}`).toBeLessThan(300)
    return res
  }

  get (path) { return this.expectOk('GET', path) }
  delete (path) { return this.send('DELETE', path) }
  post (path, data) { return this.expectOk('POST', path, { data }) }
  put (path, data) { return this.expectOk('PUT', path, { data }) }
  patch (path, data) { return this.expectOk('PATCH', path, { data }) }

  /** Multipart request with one JSON part, like the frontend sends recipes and ingredients. */
  multipart (method, path, partName, json) {
    return this.expectOk(method, path, {
      multipart: {
        [partName]: { name: 'blob', mimeType: 'application/json', buffer: Buffer.from(JSON.stringify(json)) }
      }
    })
  }

  static idOf (res) {
    if (res.body && res.body.id !== undefined) return res.body.id
    return Number(res.location.substring(res.location.lastIndexOf('/') + 1))
  }

  async createIngredient (name, extra = {}) {
    const res = await this.multipart('POST', '/api/ingredient/', 'ingredient', {
      type: 'automated', name, alcoholContent: 0, bottleSize: 1000, pumpTimeMultiplier: 1, unit: 'ml', ...extra
    })
    return Api.idOf(res)
  }

  /** Recipe that pumps `amount` ml of the ingredient, optionally after a written instruction. */
  async createRecipe (name, ingredientId, amount = 100, writtenInstruction = null) {
    const me = await this.get('/api/user/current')
    const productionSteps = [{ type: 'addIngredients', stepIngredients: [{ ingredientId, amount, scale: true }] }]
    if (writtenInstruction) {
      productionSteps.unshift({ type: 'writtenInstruction', message: writtenInstruction })
    }
    const res = await this.multipart('POST', '/api/recipe/', 'recipe', {
      name,
      ownerId: me.body.id,
      description: 'Created by the e2e tests',
      categoryIds: [],
      productionSteps
    })
    return Api.idOf(res)
  }

  /** Creates a fully configured, pumped up DC pump on the (mocked) local GPIO board. */
  async createDcPump (name, { pinNr, ingredientId = null, fillingLevelInMl = 0, timePerClInMs = 1000 }) {
    const id = Api.idOf(await this.post('/api/pump/', { type: 'dc' }))
    await this.patch(`/api/pump/${id}`, {
      type: 'dc',
      name,
      timePerClInMs,
      tubeCapacityInMl: 5,
      isPowerStateHigh: true,
      pin: { boardId: 1, nr: pinNr },
      currentIngredientId: ingredientId,
      fillingLevelInMl,
      isPumpedUp: true
    })
    return id
  }
}

/**
 * Extended `test`:
 *  - `loginAs` (option, default: admin): logs the page in by putting the JWT into localStorage before the app boots
 *    (exactly what the login form does). Set to `null` to start logged out.
 *  - Before every test the donation disclaimer is marked as seen, otherwise it pops up after 60 s.
 */
export const test = base.extend({
  loginAs: [ADMIN, { option: true }],

  api: async ({ request }, use) => {
    await use(await Api.login(request, ADMIN))
  },

  page: async ({ page, request, loginAs, api }, use) => {
    await api.send('PUT', '/api/system/settings/sawdonationdisclaimer')
    if (loginAs) {
      const auth = await apiLogin(request, loginAs)
      const user = auth.user
      delete auth.user
      // Only inject once per tab, so a logout in the UI isn't undone by the next navigation.
      await page.addInitScript(({ token, user }) => {
        if (!sessionStorage.getItem('e2e-auth-injected')) {
          sessionStorage.setItem('e2e-auth-injected', '1')
          localStorage.setItem('authToken', token)
          localStorage.setItem('user', user)
        }
      }, { token: JSON.stringify(auth), user: JSON.stringify(user) })
    }
    await use(page)
  }
})

export { expect }

// --- users and the default user (automatic login without password) ---

export const PASSWORD = 'secret123'

/** A user with a random name and the password PASSWORD */
export async function createUser (api, prefix, adminLevel) {
  const username = `${prefix}${uid()}`
  const res = await api.post('/api/user/', { username, password: PASSWORD, adminLevel, accountNonLocked: true })
  return { id: Api.idOf(res), username }
}

/**
 * Saves the user unchanged except for the default user values, like the user editor does (the default user is a
 * flag of the user, like the default glass).
 * @param flags e.g. { defaultUserLocal: true }
 * @param idleTimeoutSeconds undefined: not sent (unchanged)
 */
export async function saveDefaultFlag (api, userId, flags, idleTimeoutSeconds) {
  const user = (await api.get(`/api/user/${userId}`)).body
  const userDto = {
    username: user.username,
    password: 'unchanged',
    adminLevel: user.adminLevel,
    accountNonLocked: user.accountNonLocked,
    ...flags
  }
  if (idleTimeoutSeconds !== undefined) {
    userDto.defaultUserIdleTimeoutSeconds = idleTimeoutSeconds
  }
  return api.put(`/api/user/${userId}`, { updatePassword: false, userDto })
}

/** Sets the local default user. @param userId null: unmark the current one (automatic login off) */
export async function setDefaultUser (api, userId, idleTimeoutSeconds) {
  if (userId !== null) {
    return saveDefaultFlag(api, userId, { defaultUserLocal: true }, idleTimeoutSeconds)
  }
  const current = (await api.get('/api/user/')).body.find(u => u.defaultUserLocal)
  // the idle timeout is a setting of the automatic login: it can be saved with any user
  const id = current ? current.id : (await api.get('/api/user/current')).body.id
  return saveDefaultFlag(api, id, { defaultUserLocal: false }, idleTimeoutSeconds)
}

/** Fills the login form and submits it. */
export async function loginViaForm (page, { username, password }) {
  await page.getByLabel('Username').fill(username)
  await page.getByLabel('Password').fill(password)
  await page.getByRole('button', { name: 'Login' }).click()
}

/** Quasar notification (toast) with the given text. */
export function notification (page, text) {
  return page.locator('.q-notification').filter({ hasText: text })
}

/**
 * REST setup for an orderable cocktail: a pumped up DC pump on the (mocked) local board with an ingredient that has
 * enough liquid, and a recipe that only uses that ingredient. GPIO is mocked, so the pump "runs" in software.
 * 1000 ms per cl -> a 200 ml cocktail takes 20 s, plenty of time to watch the progress and cancel it.
 */
export async function setupOrderableRecipe (api, pinNr, writtenInstruction = null) {
  const suffix = uid()
  const ingredientName = `E2E Juice ${suffix}`
  const ingredientId = await api.createIngredient(ingredientName)
  const pumpId = await api.createDcPump(`E2E Order Pump ${suffix}`, {
    pinNr, ingredientId, fillingLevelInMl: 2000, timePerClInMs: 1000
  })
  const recipeName = `E2E Order ${suffix}`
  const recipeId = await api.createRecipe(recipeName, ingredientId, 100, writtenInstruction)
  const cleanup = async () => {
    await api.send('PUT', '/api/pump/stop')
    await api.delete('/api/cocktail/')
    await api.delete(`/api/recipe/${recipeId}`)
    await api.delete(`/api/pump/${pumpId}`)
    await api.delete(`/api/ingredient/${ingredientId}`)
  }
  return { suffix, ingredientName, recipeName, recipeId, pumpId, cleanup }
}

/** Production really stopped: the pump's filling level no longer changes. */
export async function expectPumpStopped (api, pumpId) {
  const level = async () => (await api.get(`/api/pump/${pumpId}`)).body.fillingLevelInMl
  await expect.poll(async () => {
    const before = await level()
    await new Promise(resolve => setTimeout(resolve, 1500))
    return (await level()) === before
  }, { timeout: 20_000, message: 'pump keeps running after the order was cancelled' }).toBe(true)
}

/** The order dialog (q-dialog, maximized). */
export function orderDialog (page) {
  return page.getByRole('dialog').filter({ hasText: 'Order Cocktail' })
}

/** The order button of the order dialog: "Make cocktail · 120 ml". */
export function orderButton (dialog) {
  return dialog.getByRole('button', { name: /^Make cocktail · / })
}

/** The floating progress card of the full UI and the production dialog it opens. */
export function progressToast (page) {
  return page.locator('[data-test="cocktail-progress-toast"]')
}

export function progressDialog (page) {
  return page.locator('[data-test="cocktail-progress-dialog"]')
}

/**
 * Puts a cocktail progress (or null) into the store of the running app, as if the backend had pushed it via websocket.
 * For states the test backend can't produce (load cell, errors, long recipes).
 */
export async function injectCocktailProgress (page, progress, { openDialog = false } = {}) {
  // after connecting, the backend sends the current state ("no cocktail") which must not overwrite the injected one
  await page.waitForFunction(() => document.querySelector('#q-app')?.__vue_app__?.config.globalProperties.$store
    .getters['websocket/isConnected'])
  await page.waitForTimeout(1000)
  await page.evaluate(({ progress, openDialog }) => {
    const store = document.querySelector('#q-app').__vue_app__.config.globalProperties.$store
    store.commit('cocktailProgress/setCocktailProgress', progress)
    if (openDialog) {
      store.commit('cocktailProgress/setShowProgressDialog', true)
    }
  }, { progress, openDialog })
}
