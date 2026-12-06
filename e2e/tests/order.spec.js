import {
  test, expect, Api, setupOrderableRecipe, expectPumpStopped, orderDialog, orderButton, progressDialog, progressToast
} from './helpers.js'

async function expectOrderable (dialog, ingredientName) {
  await expect(dialog.getByText(ingredientName).first()).toBeVisible()
  await expect(orderButton(dialog)).toBeEnabled()
}

test('order a cocktail from the recipe page, watch the progress and cancel it', async ({ page, api }) => {
  const setup = await setupOrderableRecipe(api, 17)
  try {
    await page.goto(`/recipe/${setup.recipeId}`)
    await page.getByRole('button', { name: 'Make cocktail' }).click()
    const dialog = orderDialog(page)
    await expect(dialog).toBeVisible()
    await expect(dialog.getByText(setup.recipeName)).toBeVisible()
    await expectOrderable(dialog, setup.ingredientName)

    // by default a glass is preselected; the ml toggle switches to a free amount, the order button follows it
    await expect(dialog.getByRole('combobox', { name: 'Glass' })).toBeVisible()
    await dialog.getByRole('button', { name: 'Amount to produce' }).click()
    await dialog.getByRole('spinbutton', { name: 'Amount to produce' }).fill('200')
    const makeButton = dialog.getByRole('button', { name: 'Make cocktail · 200 ml' })
    await expect(makeButton).toBeEnabled()
    await makeButton.click()

    // after ordering the production dialog opens, the progress card stays behind it
    const toast = progressToast(page)
    await expect(toast).toContainText(setup.recipeName)
    const progress = progressDialog(page)
    await expect(progress).toBeVisible()
    await expect(progress.getByText(setup.recipeName)).toBeVisible()
    // the order dialog has its own route: going back to the recipe must not close the production dialog again
    await expect(page).toHaveURL(new RegExp(`/recipe/${setup.recipeId}$`))
    await page.waitForTimeout(1000)
    await expect(progress).toBeVisible()
    await expect(progress.getByText(/^\d+%$/)).toBeVisible()
    // the backend really produces it: the pump's filling level goes down
    await expect.poll(async () => (await api.get(`/api/pump/${setup.pumpId}`)).body.fillingLevelInMl,
      { timeout: 10_000 }).toBeLessThan(2000)

    await progress.getByRole('button', { name: 'Cancel' }).click()
    await expect(progress).toContainText('Production cancelled')
    await expectPumpStopped(api, setup.pumpId)
    // ended: the card can be closed
    await progress.getByRole('button', { name: 'Close' }).last().click()
    await toast.getByRole('button', { name: 'Close' }).click()
    await expect(toast).toBeHidden()
  } finally {
    await setup.cleanup()
  }
})

test('simple view: recipe tiles render and a cocktail can be ordered and cancelled', async ({ page, api }) => {
  const setup = await setupOrderableRecipe(api, 18)
  const collectionName = `E2E Coll ${setup.suffix}`
  const collectionId = Api.idOf(await api.post('/api/collection/', { name: collectionName, description: 'e2e' }))
  await api.post(`/api/collection/${collectionId}/add`, setup.recipeId)
  try {
    // the full recipe list renders tiles
    await page.goto('/simple/recipe')
    await expect(page.getByRole('heading', { name: 'Recipes' })).toBeVisible()
    await expect(page.getByRole('main').getByText('20th Century', { exact: true })).toBeVisible()
    // scrolling down loads more tiles
    const tiles = page.getByRole('main').locator('.q-card')
    const loaded = await tiles.count()
    await page.mouse.wheel(0, 100_000)
    await expect.poll(() => tiles.count()).toBeGreaterThan(loaded)
    const listed = await tiles.count()
    const scrolled = await page.evaluate(() => window.scrollY)

    // back from another page, the list and the scroll position are still there
    await page.locator('.q-footer').getByRole('link', { name: 'Ingredients' }).click()
    await expect(page).toHaveURL(/\/simple\/recipe\/ingredients$/)
    await page.locator('.q-footer').getByRole('link', { name: 'Recipes' }).click()
    await expect.poll(() => tiles.count()).toBeGreaterThanOrEqual(listed)
    await expect.poll(() => page.evaluate(() => window.scrollY)).toBeGreaterThan(scrolled - 50)

    // a collection does not show the cached recipes, and the Collections button stays active inside it
    await page.locator('.q-footer').getByRole('link', { name: 'Collections' }).click()
    await page.getByRole('main').getByText(collectionName).click()
    await expect(page.getByRole('heading', { name: `Collection: ${collectionName}` })).toBeVisible()
    await expect(page.locator('.q-footer').getByRole('link', { name: 'Collections' })).toHaveClass(/bg-sv-navigation-active/)
    await expect(tiles).toHaveCount(1)
    await page.getByRole('main').getByText(setup.recipeName).click()

    const dialog = orderDialog(page)
    await expect(dialog).toBeVisible()
    await expectOrderable(dialog, setup.ingredientName)
    await orderButton(dialog).click()

    // simple view shows its own order progress page
    await expect(page).toHaveURL(/\/simple\/orderprogress$/)
    await expect(page.getByRole('heading', { name: setup.recipeName })).toBeVisible()
    await expect(progressToast(page)).toHaveCount(0)
    await page.getByRole('button', { name: 'Cancel order' }).click()
    await expect(page.getByRole('main')).toContainText('Production cancelled')
    await expect(page.getByRole('button', { name: 'Cancel order' })).toHaveCount(0)
    await expectPumpStopped(api, setup.pumpId)
  } finally {
    await api.delete(`/api/collection/${collectionId}`)
    await setup.cleanup()
  }
})

test.describe('the order dialog fixes problems in place', () => {
  let setup

  test.beforeEach(async ({ api }) => {
    setup = await setupOrderableRecipe(api, 24)
  })

  test.afterEach(async () => {
    await setup.cleanup()
  })

  async function openDialog (page, recipeId) {
    await page.goto(`/recipe/${recipeId}`)
    await page.getByRole('button', { name: 'Make cocktail' }).click()
    return orderDialog(page)
  }

  test('an ingredient group gets a member chosen, then the cocktail is orderable', async ({ page, api }) => {
    const group = `E2E Group ${setup.suffix}`
    const groupId = Api.idOf(await api.multipart('POST', '/api/ingredient/', 'ingredient', { type: 'group', name: group }))
    const memberId = await api.createIngredient(`E2E Member ${setup.suffix}`, { parentGroupId: groupId })
    // neither on a pump nor in the bar: the backend does not choose it by itself
    const recipeId = await api.createRecipe(`E2E Group order ${setup.suffix}`, groupId, 50)
    try {
      const dialog = await openDialog(page, recipeId)
      await expect(dialog.getByText('Choose the marked ingredient')).toBeVisible()
      await expect(orderButton(dialog)).toBeDisabled()
      await dialog.getByLabel(`Choose ${group}`).click()
      await page.getByRole('option', { name: `E2E Member ${setup.suffix}` }).click()
      await expect(dialog.getByText('Choose the marked ingredient')).toHaveCount(0)
      await expect(dialog.getByRole('button', { name: `Change ${group}` })).toBeVisible()
      await expect(orderButton(dialog)).toBeEnabled()
    } finally {
      await api.delete(`/api/recipe/${recipeId}`)
      await api.delete(`/api/ingredient/${memberId}`)
      await api.delete(`/api/ingredient/${groupId}`)
    }
  })

  test('an empty pump is refilled from the ingredient row', async ({ page, api }) => {
    await api.patch(`/api/pump/${setup.pumpId}`, { type: 'dc', fillingLevelInMl: 10 })
    const dialog = await openDialog(page, setup.recipeId)
    await expect(dialog.getByText('Not enough liquid left in a pump')).toBeVisible()
    await expect(dialog.getByText(/ml missing/)).toBeVisible()
    await dialog.getByRole('button', { name: 'Refill' }).click()
    await expect(dialog.getByText('Not enough liquid left in a pump')).toHaveCount(0)
    await expect(orderButton(dialog)).toBeEnabled()
    // refilled to the bottle size of the ingredient
    expect((await api.get(`/api/pump/${setup.pumpId}`)).body.fillingLevelInMl).toBe(1000)
  })

  test('an extra amount is added on top of the ordered amount', async ({ page }) => {
    const dialog = await openDialog(page, setup.recipeId)
    await dialog.getByRole('button', { name: 'Amount to produce' }).click()
    await dialog.getByRole('spinbutton', { name: 'Amount to produce' }).fill('100')
    await expect(orderButton(dialog)).toHaveText(/Make cocktail · 100 ml/)
    await dialog.getByText('Adjust').click()
    await dialog.getByRole('button', { name: `+10 ml ${setup.ingredientName}` }).click()
    await expect(orderButton(dialog)).toHaveText(/Make cocktail · 110 ml/)
    await expect(dialog.getByText(`+10 ml ${setup.ingredientName}`)).toBeVisible()
  })
})
