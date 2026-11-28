import { test as base, expect } from '@playwright/test'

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

  async createRecipe (name, ingredientId, amount = 100) {
    const me = await this.get('/api/user/current')
    const res = await this.multipart('POST', '/api/recipe/', 'recipe', {
      name,
      ownerId: me.body.id,
      description: 'Created by the e2e tests',
      categoryIds: [],
      productionSteps: [{ type: 'addIngredients', stepIngredients: [{ ingredientId, amount, scale: true }] }]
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
