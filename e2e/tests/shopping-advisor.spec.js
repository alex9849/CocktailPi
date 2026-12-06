import { test, expect, uid, Api, notification } from './helpers.js'

/**
 * Own dataset in one collection (the database is shared with the other specs):
 *
 *   Vodka, Cola          automated, on a pump each (not in the bar)
 *   Gin                  automated, in the bar
 *   Rum (group)          White Rum (automated), Dark Rum (automated, in the bar)
 *   Tonic, Ginger Beer   automated, not owned
 *   Lime                 manual, in the bar
 *   Mint                 manual, not owned
 *
 *   Vodka Cola  = Vodka + Cola                Gin Tonic  = Gin + Tonic + Lime
 *   Cuba Libre  = Rum + Cola + Lime           Moscow Mule = Vodka + Ginger Beer + Lime
 *   Gin Mule    = Gin + Ginger Beer + Lime    Mojito     = White Rum + Mint + Lime
 *   Rum Shot    = Rum
 */
async function createDataset (api) {
  const s = uid()
  const data = { s, ingredientIds: [], recipeIds: [], pumpIds: [] }
  const ingredient = async (name, json) => {
    const id = Api.idOf(await api.multipart('POST', '/api/ingredient/', 'ingredient', { name: `${name} ${s}`, ...json }))
    data.ingredientIds.push(id)
    return id
  }
  const automated = (name, extra = {}) => ingredient(name, {
    type: 'automated', alcoholContent: 0, bottleSize: 1000, pumpTimeMultiplier: 1, unit: 'ml', ...extra
  })
  const manual = name => ingredient(name, { type: 'manual', alcoholContent: 0, unit: 'ml' })

  const vodka = await automated('Vodka')
  const cola = await automated('Cola')
  const gin = await automated('Gin')
  const tonic = await automated('Tonic')
  const gingerBeer = await automated('Ginger Beer')
  const rum = await ingredient('Rum', { type: 'group' })
  const whiteRum = await automated('White Rum', { parentGroupId: rum })
  data.darkRum = await automated('Dark Rum', { parentGroupId: rum })
  const lime = await manual('Lime')
  const mint = await manual('Mint')
  for (const id of [gin, data.darkRum, lime]) {
    await api.put(`/api/ingredient/${id}/bar`)
  }

  const me = await api.get('/api/user/current')
  const recipe = async (name, ingredientIds) => {
    data.recipeIds.push(Api.idOf(await api.multipart('POST', '/api/recipe/', 'recipe', {
      name: `${name} ${s}`,
      ownerId: me.body.id,
      description: 'Created by the e2e tests',
      categoryIds: [],
      productionSteps: [{ type: 'addIngredients', stepIngredients: ingredientIds.map(ingredientId => ({ ingredientId, amount: 40, scale: true })) }]
    })))
  }
  await recipe('Vodka Cola', [vodka, cola])
  await recipe('Gin Tonic', [gin, tonic, lime])
  await recipe('Cuba Libre', [rum, cola, lime])
  await recipe('Moscow Mule', [vodka, gingerBeer, lime])
  await recipe('Gin Mule', [gin, gingerBeer, lime])
  await recipe('Mojito', [whiteRum, mint, lime])
  await recipe('Rum Shot', [rum])

  data.collection = Api.idOf(await api.post('/api/collection/', { name: `Calc ${s}`, description: 'e2e', completed: false }))
  for (const id of data.recipeIds) {
    await api.post(`/api/collection/${data.collection}/add`, id)
  }
  data.pumpIds.push(await api.createDcPump(`Calc Vodka ${s}`, { pinNr: 20, ingredientId: vodka, fillingLevelInMl: 700 }))
  data.pumpIds.push(await api.createDcPump(`Calc Cola ${s}`, { pinNr: 21, ingredientId: cola, fillingLevelInMl: 700 }))
  data.freePump = await api.createDcPump(`Calc Free ${s}`, { pinNr: 22 })
  data.pumpIds.push(data.freePump)
  return data
}

async function deleteDataset (api, data) {
  await api.delete(`/api/collection/${data.collection}`)
  for (const id of data.recipeIds) await api.delete(`/api/recipe/${id}`)
  for (const id of data.pumpIds) await api.delete(`/api/pump/${id}`)
  // children before their group
  for (const id of [...data.ingredientIds].reverse()) await api.delete(`/api/ingredient/${id}`)
}

async function chooseScope (page, name) {
  await page.locator('[data-test="scope"]').click()
  await page.getByRole('option', { name, exact: true }).click()
}

async function setSlider (page, value) {
  const slider = page.locator('[data-test="count"]')
  await slider.focus()
  await page.keyboard.press('Home')
  for (let i = 1; i < value; i++) {
    await page.keyboard.press('ArrowRight')
  }
  await expect(slider).toHaveAttribute('aria-valuenow', String(value))
}

test.describe('shopping advisor', () => {
  let data

  test.beforeAll(async ({ request }) => {
    data = await createDataset(await Api.login(request))
  })

  test.afterAll(async ({ request }) => {
    if (data) {
      await deleteDataset(await Api.login(request), data)
    }
  })

  test('purchases build on each other, can be excluded and the page is kept when coming back', async ({ page }) => {
    const s = data.s
    await page.goto('/')
    await page.getByRole('complementary').getByRole('button', { name: /"Bar"/ }).click()
    await page.getByRole('complementary').getByRole('link', { name: 'Shopping advisor' }).click()
    await chooseScope(page, `Calc ${s}`)
    await setSlider(page, 3)

    // Vodka on a pump counts as owned: Vodka Cola, Cuba Libre and Rum Shot can be made already
    const steps = page.locator('[data-test="shopping-list"] > div')
    await expect(page.locator('[data-test="summary"]')).toContainText('With these 2 ingredients you can make 3 more recipes')
    await expect(steps).toHaveCount(2)
    await expect(steps.nth(0)).toContainText(`Ginger Beer ${s}`)
    await expect(steps.nth(0).locator('[data-test="step-unlocks"]')).toHaveText('Unlocks 2 recipes')
    await expect(steps.nth(1)).toContainText(`Tonic ${s}`)
    await expect(steps.nth(1).locator('[data-test="step-unlocks"]')).toHaveText('After 1, additionally unlocks 1 recipe')

    // without ginger beer: tonic first, then white rum and mint, which only help together
    await steps.nth(0).locator('[data-test="exclude"]').click()
    await expect(page.locator('[data-test="excluded"]')).toContainText(`Ginger Beer ${s}`)
    await expect(steps.nth(0)).toContainText(`Tonic ${s}`)
    await expect(steps.nth(1)).toContainText(`White Rum ${s} + Mint ${s}`)
    await expect(steps.nth(1)).toContainText('Only helps together')
    await steps.nth(1).locator('[data-test="exclude"]').click()
    await page.locator('.q-menu .q-item').filter({ hasText: `Mint ${s}` }).click()
    await expect(steps).toHaveCount(1)
    await expect(page.locator('[data-test="excluded"] .q-chip')).toHaveCount(2)

    await steps.nth(0).getByText(`Gin Tonic ${s}`).click()
    await expect(page).toHaveURL(/\/recipe\/\d+$/)
    await page.goBack()
    await expect(page.locator('.q-field:has([data-test="scope"])')).toContainText(`Calc ${s}`)
    await expect(page.locator('[data-test="count"]')).toHaveAttribute('aria-valuenow', '3')
    await expect(page.locator('[data-test="excluded"] .q-chip')).toHaveCount(2)
    await expect(steps).toHaveCount(1)

    // re-including brings the suggestions back
    await page.locator('[data-test="excluded"] .q-chip').filter({ hasText: `Mint ${s}` }).locator('.q-chip__icon--remove').click()
    await page.locator('[data-test="excluded"] .q-chip').filter({ hasText: `Ginger Beer ${s}` }).locator('.q-chip__icon--remove').click()
    await expect(page.locator('[data-test="excluded"]')).toHaveCount(0)
    await expect(steps.nth(0)).toContainText(`Ginger Beer ${s}`)
  })

  test('adds a purchase to the bar with a spinner, lowers the count and undoes it', async ({ page }) => {
    const s = data.s
    await page.goto('/shopping-advisor')
    await chooseScope(page, `Calc ${s}`)
    await setSlider(page, 3)
    const steps = page.locator('[data-test="shopping-list"] > div')
    await expect(steps.nth(0)).toContainText(`Ginger Beer ${s}`)

    // hold the bar request: the button loads, the other card's actions are locked, the settings stay usable
    let release
    const gate = new Promise(resolve => { release = resolve })
    await page.route('**/api/ingredient/*/bar', async route => { await gate; await route.continue() })
    await steps.nth(0).locator('[data-test="add-to-bar"]').click()
    await expect(steps.nth(0).locator('[data-test="add-to-bar"] .q-spinner')).toBeVisible()
    await expect(steps.nth(1).locator('[data-test="add-to-bar"]')).toBeDisabled()
    await expect(steps.nth(1).locator('[data-test="exclude"]')).toBeDisabled()
    await expect(page.locator('[data-test="count"]')).not.toHaveAttribute('aria-disabled', 'true')
    release()

    await expect(notification(page, `Ginger Beer ${s} added to your bar`)).toBeVisible()
    await expect(page.locator('[data-test="count"]')).toHaveAttribute('aria-valuenow', '2')
    await expect(steps.nth(0)).toContainText(`Tonic ${s}`)

    await notification(page, `Ginger Beer ${s} added to your bar`).getByRole('button', { name: 'Undo' }).click()
    await expect(page.locator('[data-test="count"]')).toHaveAttribute('aria-valuenow', '3')
    await expect(steps.nth(0)).toContainText(`Ginger Beer ${s}`)
  })

  test('"Recipes" in the breadcrumb of a recipe opened from a chip leads back to the advisor', async ({ page }) => {
    const s = data.s
    await page.goto('/shopping-advisor')
    await page.locator('[data-test="mode-pumps"]').click()
    await chooseScope(page, `Calc ${s}`)
    await page.locator(`[data-test="suggestion-${data.darkRum}"]`).locator('.q-chip').filter({ hasText: `Cuba Libre ${s}` }).click()
    await expect(page).toHaveURL(/\/recipe\/\d+$/)

    // "My recipes" in the sidebar matches too
    await page.locator('.q-breadcrumbs').getByRole('link', { name: 'Recipes', exact: true }).click()
    await expect(page).toHaveURL(/\/shopping-advisor$/)
    await expect(page.locator('[data-test="mode-pumps"]')).toHaveAttribute('aria-pressed', 'true')
    await expect(page.locator('.q-field:has([data-test="scope"])')).toContainText(`Calc ${s}`)
  })

  test('connects a suggested ingredient to a free pump', async ({ page, api }) => {
    const s = data.s
    await page.goto('/shopping-advisor')
    await page.locator('[data-test="mode-pumps"]').click()
    await chooseScope(page, `Calc ${s}`)

    // only from the bar: rum (dark rum) makes Cuba Libre and Rum Shot fully automatic
    const card = page.locator(`[data-test="suggestion-${data.darkRum}"]`)
    await expect(card).toContainText(`Rum ${s}`)
    await expect(card).toContainText('From bar')
    await card.locator('[data-test="connect"]').click()
    const dialog = page.locator('[data-test="connect-dialog"]')
    await dialog.getByRole('radio', { name: `Calc Free ${s} · DC Pump` }).click()
    await dialog.getByRole('button', { name: 'Fill', exact: true }).click()
    await expect(dialog.getByLabel('Pump filling level in ml')).toHaveValue('1000')
    await page.getByRole('button', { name: 'Connect', exact: true }).click()

    await expect(dialog).toBeHidden()
    await expect(card).toBeHidden()
    const pump = await api.get(`/api/pump/${data.freePump}`)
    expect(pump.body.currentIngredient.id).toBe(data.darkRum)
    expect(pump.body.fillingLevelInMl).toBe(1000)
  })

  test('shows what selected recipes need and keeps the selection when coming back', async ({ page }) => {
    const s = data.s
    await page.goto('/shopping-advisor')
    await page.locator('[data-test="mode-analysis"]').click()
    await expect(page.locator('[data-test="analysis-empty"]')).toBeVisible()
    await page.getByLabel('Collection').click()
    await page.getByRole('option', { name: `Calc ${s}`, exact: true }).click()
    await page.getByRole('button', { name: 'Select 7 shown' }).click()

    const missing = page.locator('[data-test="missing-recipes"]')
    await expect(page.locator('[data-test="summary"]')).toContainText("4 of 7 recipes can't be made yet")
    await expect(missing).toContainText(`Mojito ${s}`)
    await expect(missing).toContainText(`Missing: White Rum ${s}, Mint ${s}`)

    await missing.getByText(`Gin Tonic ${s}`).click()
    await expect(page).toHaveURL(/\/recipe\/\d+$/)
    await page.goBack()
    await expect(page.locator('[data-test="selection-count"]')).toContainText('7 of')
    await expect(missing).toContainText(`Gin Tonic ${s}`)
  })
})
