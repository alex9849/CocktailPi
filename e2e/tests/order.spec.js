import {
  test, expect, Api, setupOrderableRecipe, expectPumpStopped, orderDialog, progressDialog, progressToast
} from './helpers.js'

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

    // after ordering the progress card slides in, clicking it opens the production dialog
    const toast = progressToast(page)
    await expect(toast).toContainText(setup.recipeName)
    await toast.getByRole('button', { name: 'Show details' }).click()
    const progress = progressDialog(page)
    await expect(progress).toBeVisible()
    await expect(progress.getByText(setup.recipeName)).toBeVisible()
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
