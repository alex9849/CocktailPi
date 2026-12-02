import { test, expect, Api, setupOrderableRecipe, orderDialog, orderButton } from './helpers.js'

/** Orders via REST; the machine stays blocked for a few seconds after the previous order ended. */
async function order (api, recipeId, config) {
  await expect.poll(async () => (await api.send('PUT', `/api/cocktail/${recipeId}`, {
    data: { customisations: { boost: 100, additionalIngredients: [] }, ingredientGroupReplacements: [], ...config }
  })).status, { timeout: 15_000 }).toBe(202)
}

async function historyStates (api, recipeName) {
  const history = (await api.get('/api/cocktail/history')).body.content
  return history.filter(x => x.recipeName === recipeName).map(x => x.state)
}

test('order history lists finished and cancelled orders and "Repeat" pre-fills the order dialog', async ({ page, api }) => {
  const setup = await setupOrderableRecipe(api, 20)
  const glassName = `E2E Gl ${setup.suffix}`
  const glassId = Api.idOf(await api.post('/api/glass/', { name: glassName, size: 60, default: false, useForSingleIngredients: false }))
  try {
    // 30 ml without a glass: finishes after 3 s
    await order(api, setup.recipeId, { amountOrderedInMl: 30 })
    await expect.poll(() => historyStates(api, setup.recipeName), { timeout: 15_000 }).toEqual(['FINISHED'])
    // in a glass, cancelled right away
    await order(api, setup.recipeId, { amountOrderedInMl: 60, glassId })
    await api.delete('/api/cocktail/')
    await expect.poll(() => historyStates(api, setup.recipeName)).toEqual(['CANCELLED', 'FINISHED'])

    await page.goto('/history')
    await expect(page.getByRole('heading', { name: 'Order history' })).toBeVisible()
    const entries = page.getByRole('listitem').filter({ hasText: setup.recipeName })
    await expect(entries.nth(0)).toContainText(`60 ml · ${glassName}`)
    await expect(entries.nth(0)).toContainText('Cancelled')
    await expect(entries.nth(1)).toContainText('30 ml')
    await expect(entries.nth(1)).toContainText('Finished')

    const dialog = orderDialog(page)
    await entries.nth(0).getByRole('button', { name: 'Repeat' }).click()
    await expect(dialog.getByRole('combobox', { name: 'Glass' })).toHaveValue(`${glassName} (60 ml)`)
    await expect(dialog.getByRole('button', { name: 'Make cocktail · 60 ml' })).toBeEnabled()
    await dialog.getByRole('button', { name: 'Close' }).click()

    // without a glass the free amount input shows the ordered amount
    await entries.nth(1).getByRole('button', { name: 'Repeat' }).click()
    await expect(dialog.getByRole('spinbutton', { name: 'Amount to produce' })).toHaveValue('30')
    await expect(dialog.getByRole('button', { name: 'Make cocktail · 30 ml' })).toBeEnabled()
    await dialog.getByRole('button', { name: 'Close' }).click()

    // the chosen glass is sent with the order (answered here, nothing is produced)
    await page.route(url => url.pathname === `/api/cocktail/${setup.recipeId}`, route => route.fulfill({ status: 202 }))
    const ordered = page.waitForRequest(r => r.method() === 'PUT' && new URL(r.url()).pathname === `/api/cocktail/${setup.recipeId}`)
    await entries.nth(0).getByRole('button', { name: 'Repeat' }).click()
    await orderButton(dialog).click()
    expect((await ordered).postDataJSON().glassId).toBe(glassId)
    await page.unroute(url => url.pathname === `/api/cocktail/${setup.recipeId}`)

    // "Recipes" on the recipe details page leads back to the history
    await page.goto('/history')
    await entries.nth(0).getByRole('link', { name: setup.recipeName }).click()
    await page.locator('.q-breadcrumbs').getByRole('link', { name: 'Recipes', exact: true }).click()
    await expect(page).toHaveURL(/\/history$/)
  } finally {
    await setup.cleanup()
    await api.delete(`/api/glass/${glassId}`)
  }
})
