import { test, expect, Api, ADMIN, Role, uid } from './helpers.js'

// recipe creator: may only change own collections
const USER = { username: `e2erd${uid()}`, password: 'secret123' }
const CATALOG = { username: `e2ecat${uid()}`, password: 'secret123' }
const s = {}

const add = (...ingredients) => ({
  type: 'addIngredients',
  stepIngredients: ingredients.map(([ingredientId, amount]) => ({ ingredientId, amount, scale: true }))
})
const instruction = message => ({ type: 'writtenInstruction', message })

async function createRecipe (api, name, productionSteps) {
  const me = await api.get('/api/user/current')
  return Api.idOf(await api.multipart('POST', '/api/recipe/', 'recipe', {
    name, ownerId: me.body.id, description: '', categoryIds: [], productionSteps
  }))
}

test.beforeAll(async ({ playwright }, testInfo) => {
  const request = await playwright.request.newContext({ baseURL: testInfo.project.use.baseURL })
  try {
    const api = await Api.login(request, ADMIN)
    const suffix = uid()
    s.userId = Api.idOf(await api.post('/api/user/', { ...USER, adminLevel: Role.RECIPE_CREATOR, accountNonLocked: true }))
    s.catalogId = Api.idOf(await api.post('/api/user/', { ...CATALOG, adminLevel: Role.CATALOG, accountNonLocked: true }))
    s.pumped = `E2E Pumped ${suffix}`
    s.inBar = `E2E Bar ${suffix}`
    s.missing = `E2E Missing ${suffix}`
    s.group = `E2E Group ${suffix}`
    s.pumpedId = await api.createIngredient(s.pumped)
    s.inBarId = await api.createIngredient(s.inBar)
    s.missingId = await api.createIngredient(s.missing)
    await api.put(`/api/ingredient/${s.inBarId}/bar`)
    s.pumpId = await api.createDcPump(`E2E Details Pump ${suffix}`, { pinNr: 23, ingredientId: s.pumpedId, fillingLevelInMl: 2000 })
    // a group whose only member is neither on a pump nor in the bar
    s.groupId = Api.idOf(await api.multipart('POST', '/api/ingredient/', 'ingredient', { type: 'group', name: s.group }))
    s.memberId = await api.createIngredient(`E2E Member ${suffix}`, { parentGroupId: s.groupId })

    s.ready = `E2E Ready ${suffix}`
    s.readyId = await createRecipe(api, s.ready, [add([s.pumpedId, 100])])
    s.byHand = `E2E By hand ${suffix}`
    s.byHandId = await createRecipe(api, s.byHand, [
      instruction('Rim the glass'), add([s.pumpedId, 60], [s.inBarId, 40], [s.missingId, 20]), instruction('Shake')
    ])
    s.blocked = `E2E Blocked ${suffix}`
    s.blockedId = await createRecipe(api, s.blocked, [add([s.pumpedId, 60], [s.groupId, 40])])
    s.adminCollection = `E2E A ${suffix}`
    s.adminCollectionId = Api.idOf(await api.post('/api/collection/', { name: s.adminCollection, description: '' }))
    await api.post(`/api/collection/${s.adminCollectionId}/add`, s.readyId)
  } finally {
    await request.dispose()
  }
})

test.afterAll(async ({ playwright }, testInfo) => {
  const request = await playwright.request.newContext({ baseURL: testInfo.project.use.baseURL })
  try {
    const api = await Api.login(request, ADMIN)
    for (const collection of (await api.get('/api/collection/')).body.filter(x => x.ownerId === s.userId)) {
      await api.delete(`/api/collection/${collection.id}`)
    }
    await api.delete(`/api/collection/${s.adminCollectionId}`)
    for (const id of [s.readyId, s.byHandId, s.blockedId]) {
      await api.delete(`/api/recipe/${id}`)
    }
    await api.delete(`/api/pump/${s.pumpId}`)
    await api.delete(`/api/ingredient/${s.inBarId}/bar`)
    for (const id of [s.pumpedId, s.inBarId, s.missingId, s.memberId, s.groupId]) {
      await api.delete(`/api/ingredient/${id}`)
    }
    await api.delete(`/api/user/${s.userId}`)
    await api.delete(`/api/user/${s.catalogId}`)
  } finally {
    await request.dispose()
  }
})

const status = page => page.locator('[data-test="recipe-status"]')
const row = (page, name) => page.locator('[data-test="recipe-ingredient"]').filter({ hasText: name })
const collectionsButton = page => page.locator('[data-test="recipe-collections-btn"]')
const chips = page => page.locator('[data-test="recipe-collection-chip"] .q-chip__content')
const menuItem = (page, name) => page.locator('.q-menu').locator('.q-item').filter({ hasText: name })

test('the availability of the recipe and of every ingredient', async ({ page }) => {
  await page.goto(`/recipe/${s.readyId}`)
  await expect(status(page)).toHaveText('Ready')
  await expect(row(page, s.pumped)).toHaveAttribute('data-status', 'on_pump')

  await page.goto(`/recipe/${s.byHandId}`)
  await expect(status(page)).toHaveText('Add 2 by hand')
  await expect(row(page, s.inBar)).toHaveAttribute('data-status', 'by_hand')
  await expect(row(page, s.inBar)).not.toContainText('not in the bar')
  await expect(row(page, s.missing)).toHaveAttribute('data-status', 'by_hand')
  await expect(row(page, s.missing)).toContainText('Add by hand')
  await expect(row(page, s.missing)).toContainText('not in the bar')

  await page.goto(`/recipe/${s.blockedId}`)
  await expect(status(page)).toHaveText('Can\'t be made right now')
  await expect(page.getByText(`Missing: ${s.group}`)).toBeVisible()
  await expect(row(page, s.group)).toHaveAttribute('data-status', 'not_available')
})

test('every step of a multi-step recipe starts with its number', async ({ page }) => {
  await page.goto(`/recipe/${s.byHandId}`)
  await expect(page.locator('[data-test="recipe-step-divider"]')).toHaveText(['1', '2', '3'])
  await expect(page.getByText('Rim the glass')).toBeVisible()

  await page.goto(`/recipe/${s.readyId}`)
  await expect(row(page, s.pumped)).toBeVisible()
  await expect(page.locator('[data-test="recipe-step-divider"]')).toHaveCount(0)
})

test.describe('as a recipe creator', () => {
  test.use({ loginAs: USER })

  test('create a collection, remove the recipe from it; others\' collections are shown, not offered', async ({ page }) => {
    await page.goto(`/recipe/${s.readyId}`)
    await expect(chips(page)).toHaveText([s.adminCollection])
    await expect(collectionsButton(page)).toHaveText(/^\S*Save$/)

    await collectionsButton(page).click()
    await expect(page.locator('.q-menu').getByLabel('New collection')).toBeVisible()
    await expect(menuItem(page, s.adminCollection)).toHaveCount(0)
    const name = `E2E U ${uid()}`
    await page.locator('.q-menu').getByLabel('New collection').fill(name)
    await page.locator('.q-menu').getByLabel('New collection').press('Enter')
    await expect(menuItem(page, name).getByRole('checkbox')).toBeChecked()
    await expect(collectionsButton(page)).toContainText('Saved1')
    await expect(chips(page)).toHaveText([s.adminCollection, name])

    await menuItem(page, name).getByRole('checkbox').click()
    await expect(menuItem(page, name).getByRole('checkbox')).not.toBeChecked()
    await expect(chips(page)).toHaveText([s.adminCollection])
    await page.keyboard.press('Escape')

    await page.reload()
    await expect(chips(page)).toHaveText([s.adminCollection])
  })
})

test.describe('as a catalog user', () => {
  test.use({ loginAs: CATALOG })

  test('the recipe is shown without order, collection and edit actions', async ({ page }) => {
    await page.goto(`/recipe/${s.readyId}`)
    await expect(status(page)).toHaveText('Ready')
    await expect(chips(page)).toHaveText([s.adminCollection])
    await expect(page.getByRole('button', { name: 'Make cocktail' })).toHaveCount(0)
    await expect(collectionsButton(page)).toHaveCount(0)
    await expect(page.getByRole('button', { name: 'Edit' })).toHaveCount(0)

    await page.goto(`/recipe/${s.readyId}/order`)
    await expect(page).toHaveURL(/\/access-denied$/)
  })
})

test('an admin may change other users\' collections', async ({ page, request }) => {
  const user = await Api.login(request, USER)
  const name = `E2E O ${uid()}`
  const collectionId = Api.idOf(await user.post('/api/collection/', { name, description: '' }))

  await page.goto(`/recipe/${s.byHandId}`)
  await collectionsButton(page).click()
  await expect(menuItem(page, name)).toContainText(USER.username)
  await menuItem(page, name).getByRole('checkbox').click()
  await expect(chips(page)).toHaveText([name])
  // the admin's own collections are counted on the button only
  await expect(collectionsButton(page)).toHaveText(/^\S*Save$/)
  expect((await user.get(`/api/collection/?containsRecipe=${s.byHandId}`)).body.map(x => x.id)).toEqual([collectionId])
})

test('a failed delete unlocks the page again', async ({ page }) => {
  await page.route(`**/api/recipe/${s.readyId}`, route => route.request().method() === 'DELETE'
    ? route.fulfill({ status: 500, contentType: 'application/json', body: '{"message":"E2E failure"}' })
    : route.fallback())
  await page.goto(`/recipe/${s.readyId}`)
  await page.getByRole('button', { name: 'More actions' }).click()
  await page.locator('.q-menu').getByText('Delete', { exact: true }).click()
  const confirm = page.getByRole('dialog').filter({ hasText: 'Are you sure, that you want to delete this recipe?' })
  await confirm.getByRole('button', { name: 'Delete' }).click()

  await expect(page.locator('.q-notification').filter({ hasText: 'E2E failure' })).toBeVisible()
  await expect(confirm.getByRole('button', { name: 'Abort' })).toBeEnabled()
  await confirm.getByRole('button', { name: 'Abort' }).click()
  await expect(page.getByRole('button', { name: 'Make cocktail' })).toBeEnabled()
  await expect(collectionsButton(page)).toBeEnabled()
  await expect(page).toHaveURL(new RegExp(`/recipe/${s.readyId}$`))
})
