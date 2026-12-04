import { test, expect, Api, Role, apiLogin, createUser, PASSWORD, setupOrderableRecipe } from './helpers.js'

/** Replaces the login of the tab and opens the dashboard */
async function openDashboardAs (page, request, credentials) {
  const auth = await apiLogin(request, credentials)
  const user = auth.user
  delete auth.user
  await page.evaluate(([token, user]) => {
    localStorage.setItem('authToken', token)
    localStorage.setItem('user', user)
  }, [JSON.stringify(auth), JSON.stringify(user)])
  await page.goto('/dashboard')
  await expect(page.getByRole('heading', { name: 'Ready to make' })).toBeVisible()
}

test('the dashboard shows each role the blocks it can act on', async ({ page, api, request }) => {
  const setup = await setupOrderableRecipe(api, 22)
  const catalog = await createUser(api, 'e2edbc', Role.CATALOG)
  const user = await createUser(api, 'e2edbu', Role.USER)
  try {
    const userApi = await Api.login(request, { username: user.username, password: PASSWORD })
    await expect.poll(async () => (await userApi.send('PUT', `/api/cocktail/${setup.recipeId}`, {
      data: { amountOrderedInMl: 40, customisations: { boost: 100, additionalIngredients: [] }, ingredientGroupReplacements: [] }
    })).status, { timeout: 15_000 }).toBe(202)
    await expect.poll(async () => (await userApi.get(`/api/cocktail/history?userId=${user.id}`)).body.content
      .some(x => x.state === 'FINISHED'), { timeout: 15_000 }).toBe(true)
    await api.patch(`/api/pump/${setup.pumpId}`, { type: 'dc', fillingLevelInMl: 50 })
    const pumpNotice = page.getByRole('listitem').filter({ hasText: `${setup.ingredientName}: only 50 ml left` })
      .filter({ hasText: `E2E Order Pump ${setup.suffix}` })

    await page.goto('/')
    await openDashboardAs(page, request, { username: catalog.username, password: PASSWORD })
    await expect(page.getByRole('link', { name: setup.recipeName })).toBeVisible()
    await expect(page.getByRole('heading', { name: 'Order again' })).toHaveCount(0)
    await expect(page.getByRole('heading', { name: 'Machine' })).toHaveCount(0)

    await openDashboardAs(page, request, { username: user.username, password: PASSWORD })
    const lastOrder = page.getByRole('listitem').filter({ hasText: '40 ml' })
    await expect(lastOrder).toContainText(setup.recipeName)
    await expect(lastOrder.getByRole('button', { name: 'Repeat' })).toBeVisible()
    await expect(page.getByRole('heading', { name: 'Machine' })).toHaveCount(0)
    await expect(page.getByText(/^Today:/)).toHaveCount(0)

    await openDashboardAs(page, request, { username: 'admin', password: '123456' })
    await expect(page.getByText(/^Today: \d+ cocktails? made · \d+ ml dispensed$/)).toBeVisible()
    await pumpNotice.getByRole('button', { name: 'Refill' }).click()
    await expect(pumpNotice).toHaveCount(0)
    expect((await api.get(`/api/pump/${setup.pumpId}`)).body.fillingLevelInMl).toBe(1000)
  } finally {
    await setup.cleanup()
    await api.delete(`/api/user/${catalog.id}`)
    await api.delete(`/api/user/${user.id}`)
  }
})
