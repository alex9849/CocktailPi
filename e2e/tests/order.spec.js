import { test, expect, Api, uid } from './helpers.js'

/**
 * REST setup for an orderable cocktail: a pumped up DC pump on the (mocked) local board with an ingredient that has
 * enough liquid, and a recipe that only uses that ingredient. GPIO is mocked, so the pump "runs" in software.
 * 1000 ms per cl -> a 200 ml cocktail takes 20 s, plenty of time to watch the progress and cancel it.
 */
async function setupOrderableRecipe (api, pinNr) {
  const suffix = uid()
  const ingredientName = `E2E Juice ${suffix}`
  const ingredientId = await api.createIngredient(ingredientName)
  const pumpId = await api.createDcPump(`E2E Order Pump ${suffix}`, {
    pinNr, ingredientId, fillingLevelInMl: 2000, timePerClInMs: 1000
  })
  const recipeName = `E2E Order ${suffix}`
  const recipeId = await api.createRecipe(recipeName, ingredientId, 100)
  const cleanup = async () => {
    await api.send('PUT', '/api/pump/stop')
    await api.delete(`/api/cocktail/`)
    await api.delete(`/api/recipe/${recipeId}`)
    await api.delete(`/api/pump/${pumpId}`)
    await api.delete(`/api/ingredient/${ingredientId}`)
  }
  return { suffix, ingredientName, recipeName, recipeId, pumpId, cleanup }
}

/** Production really stopped: the pump's filling level no longer changes. */
async function expectPumpStopped (api, pumpId) {
  const level = async () => (await api.get(`/api/pump/${pumpId}`)).body.fillingLevelInMl
  await expect.poll(async () => {
    const before = await level()
    await new Promise(resolve => setTimeout(resolve, 1500))
    return (await level()) === before
  }, { timeout: 20_000, message: 'pump keeps running after the order was cancelled' }).toBe(true)
}

/** The order dialog (q-dialog, maximized). */
function orderDialog (page) {
  return page.getByRole('dialog').filter({ hasText: 'Order Cocktail' })
}

async function expectOrderable (dialog, ingredientName) {
  await expect(dialog.getByText('The following ingredients will be consumed:')).toBeVisible()
  await expect(dialog.getByText(ingredientName).first()).toBeVisible()
  await expect(dialog.getByText(/Can't make cocktail|Machine occupied/)).toHaveCount(0)
  await expect(dialog.getByRole('button', { name: /MAKE COCKTAIL/ }).first()).toBeEnabled()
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

    // change the amount: by default a glass is preselected; the round swap button (no accessible name) next to the
    // glass selector switches to a free amount input. The order button follows the amount.
    await expect(dialog.getByRole('combobox', { name: 'Glass' })).toBeVisible()
    await dialog.locator('.q-btn--round.q-btn--outline').click()
    const amount = dialog.getByRole('spinbutton', { name: 'Amount to produce' })
    await amount.fill('200')
    const makeButton = dialog.getByRole('button', { name: 'MAKE COCKTAIL (200 ml)' }).first()
    await expect(makeButton).toBeEnabled()
    await makeButton.click()

    // after ordering the progress dialog opens
    const progress = page.getByRole('dialog').filter({ hasText: 'Currently fabricated cocktail' })
    await expect(progress).toBeVisible()
    await expect(progress.getByText(setup.recipeName)).toBeVisible()
    await expect(progress.getByText(/^\d+%$/)).toBeVisible()
    // the backend really produces it: the pump's filling level goes down
    await expect.poll(async () => (await api.get(`/api/pump/${setup.pumpId}`)).body.fillingLevelInMl,
      { timeout: 10_000 }).toBeLessThan(2000)

    // cancel (the red stop button of the progress card)
    await progress.locator('.q-btn.bg-red').click()
    await expect(progress.getByText('Cancelled!')).toBeVisible()
    await expectPumpStopped(api, setup.pumpId)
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
    await expect(page.getByRole('navigation', { name: 'Pagination' }).first()).toBeVisible()

    // navigate collections -> collection -> recipe tile
    await page.goto('/simple/collection')
    await page.getByRole('main').getByText(collectionName).click()
    await expect(page.getByRole('heading', { name: `Collection: ${collectionName}` })).toBeVisible()
    await page.getByRole('main').getByText(setup.recipeName).click()

    const dialog = orderDialog(page)
    await expect(dialog).toBeVisible()
    await expectOrderable(dialog, setup.ingredientName)
    await dialog.getByRole('button', { name: /MAKE COCKTAIL/ }).first().click()

    // simple view shows its own order progress page
    await expect(page).toHaveURL(/\/simple\/orderprogress$/)
    await expect(page.getByRole('heading', { name: 'Current order' })).toBeVisible()
    await expect(page.getByRole('main').getByText(setup.recipeName)).toBeVisible()
    const cancelButton = page.getByRole('button', { name: 'Cancel order' })
    await cancelButton.click()
    // state CANCELLED disables the button; a few seconds later the progress is removed completely
    await expect(cancelButton.and(page.locator('[disabled]'))
      .or(page.getByRole('heading', { name: 'No cocktail is being prepared currently!' }))).toBeVisible()
    await expectPumpStopped(api, setup.pumpId)
  } finally {
    await api.delete(`/api/collection/${collectionId}`)
    await setup.cleanup()
  }
})
