import { test, expect, setupOrderableRecipe } from './helpers.js'

test('statistics show the dispensed amounts and the most ordered recipes of the selected range', async ({ page, api }) => {
  const setup = await setupOrderableRecipe(api, 21)
  try {
    await expect.poll(async () => (await api.send('PUT', `/api/cocktail/${setup.recipeId}`, {
      data: { amountOrderedInMl: 30, customisations: { boost: 100, additionalIngredients: [] }, ingredientGroupReplacements: [] }
    })).status, { timeout: 15_000 }).toBe(202)
    await expect.poll(async () => (await api.get('/api/cocktail/history')).body.content
      .some(x => x.recipeName === setup.recipeName && x.state === 'FINISHED'), { timeout: 15_000 }).toBe(true)

    // a tab of the order history
    await page.goto('/history')
    await page.getByRole('button', { name: 'Statistics' }).click()
    await expect(page).toHaveURL(/\/history\/statistics/)
    await page.getByRole('button', { name: '30 days' }).click()
    await expect(page.getByRole('listitem').filter({ hasText: setup.ingredientName })).toContainText('30 ml')
    const recipe = page.getByRole('listitem').filter({ hasText: setup.recipeName })
    await expect(recipe).toContainText('1×')

    // the selected range survives a visit of the recipe
    await recipe.getByRole('link').click()
    await expect(page.getByRole('button', { name: 'Make cocktail' })).toBeVisible()
    await page.goBack()
    await expect(page).toHaveURL(/days=30/)
    // "Recipes" on the recipe details page leads back to the statistics, too
    await recipe.getByRole('link').click()
    await page.locator('.q-breadcrumbs').getByRole('link', { name: 'Recipes', exact: true }).click()
    await expect(page).toHaveURL(/\/history\/statistics\?days=30/)
    await expect(page.getByRole('button', { name: '30 days' })).toHaveClass(/bg-primary/)
  } finally {
    await setup.cleanup()
  }
})
