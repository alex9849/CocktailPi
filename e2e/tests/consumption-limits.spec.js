import { test, expect, uid, Api, Role, setupOrderableRecipe } from './helpers.js'

test('admin saves a liquid consumption limit in the existing user editor', async ({ page, api }) => {
  const suffix = uid()
  const username = 'limit' + suffix
  const name = 'E2E soda ' + suffix
  const ingredientId = await api.createIngredient(name)
  try {
    await page.goto('/admin/user')
    await page.getByRole('link', { name: 'Create user' }).click()
    await page.getByRole('textbox', { name: 'Username' }).fill(username)
    await page.getByRole('textbox', { name: 'Password' }).fill('secret123')
    await page.getByRole('combobox', { name: 'Role' }).click()
    await page.getByRole('option', { name: 'User', exact: true }).click()
    await expect(page.getByText('Consumption limits', { exact: true })).toBeVisible()
    await page.getByRole('button', { name: 'Add limit' }).click()
    await page.getByRole('combobox', { name: 'Ingredient or group' }).fill(name)
    await page.getByRole('option', { name, exact: true }).click()
    await page.getByRole('spinbutton', { name: 'Amount' }).fill('354')
    await page.getByRole('button', { name: 'Save' }).click()
    await expect(page).toHaveURL(/\/admin\/user$/)
    const saved = (await api.get('/api/user/')).body.find(u => u.username === username)
    expect(saved.consumptionLimits).toEqual([{ ingredientId, period: 'DAILY', amountMl: 354 }])
  } finally {
    for (const user of (await api.get('/api/user/')).body.filter(u => u.username === username)) {
      await api.delete('/api/user/' + user.id)
    }
    await api.delete('/api/ingredient/' + ingredientId)
  }
})

test('the order endpoint rejects a recipe exceeding the authenticated user allowance', async ({ api, request }) => {
  const setup = await setupOrderableRecipe(api, 17)
  let userId
  try {
    const ingredient = (await api.get('/api/ingredient/?autocomplete=' + encodeURIComponent(setup.ingredientName))).body
      .find(i => i.name === setup.ingredientName)
    const username = 'quota' + uid()
    const password = 'secret123'
    userId = Api.idOf(await api.post('/api/user/', {
      username, password, adminLevel: Role.USER, accountNonLocked: true,
      consumptionLimits: [{ ingredientId: ingredient.id, period: 'DAILY', amountMl: 50 }]
    }))
    const user = await Api.login(request, { username, password })
    const response = await user.send('PUT', '/api/cocktail/' + setup.recipeId, {
      data: {
        amountOrderedInMl: 100, ingredientGroupReplacements: [],
        customisations: { boost: 100, additionalIngredients: [] }
      }
    })
    expect(response.status).toBe(400)
    expect(response.body.message).toContain('Consumption limit reached')
    expect((await api.get('/api/pump/' + setup.pumpId)).body.fillingLevelInMl).toBe(2000)
  } finally {
    if (userId) await api.delete('/api/user/' + userId)
    await setup.cleanup()
  }
})
