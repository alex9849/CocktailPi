import { test, expect, uid, Api, Role, loginViaForm, notification } from './helpers.js'

const PASSWORD = 'secret123'

const levelsUrl = '/api/ingredientrestrictionlevel/'

test('restriction levels are managed on the ingredient page and assigned in the user and ingredient editors', async ({ page, api }) => {
  const suffix = uid()
  const levelName = `Level ${suffix}`
  const ingredient = `E2E juice ${suffix}`
  const username = `restricted${suffix}`
  try {
    await page.goto('/admin/ingredient')
    const tables = page.getByRole('main').getByRole('table')
    const levelRow = tables.last().getByRole('row').filter({ hasText: levelName })
    await page.getByRole('button', { name: 'Create level', exact: true }).click()
    const create = page.getByRole('dialog').filter({ hasText: 'Create level' })
    await create.getByRole('textbox', { name: 'Name' }).fill(levelName)
    await create.getByRole('button', { name: 'Save' }).click()
    await expect(notification(page, 'Level created successfully')).toBeVisible()
    await expect(levelRow).toBeVisible()
    await expect(tables.last().getByRole('row').nth(1)).toContainText('Unrestricted')

    await page.getByRole('button', { name: 'Create ingredient' }).click()
    const editor = page.getByRole('dialog').filter({ hasText: 'Create ingredient' })
    await expect(editor.getByText('Everyone', { exact: true })).toBeVisible()
    await editor.getByRole('textbox', { name: 'Name' }).fill(ingredient)
    await editor.getByRole('spinbutton', { name: 'Bottle size' }).fill('700')
    await editor.getByRole('combobox', { name: 'Restriction level' }).click()
    await page.getByRole('option', { name: levelName }).click()
    await editor.getByRole('button', { name: 'Save' }).click()
    await expect(notification(page, 'Ingredient created successfully')).toBeVisible()
    await page.getByRole('main').getByPlaceholder('Search').last().fill(ingredient)
    await expect(tables.nth(1).getByRole('row').filter({ hasText: ingredient })).toContainText(levelName)

    await page.goto('/admin/user')
    await page.getByRole('link', { name: 'Create user' }).click()
    await expect(page.getByRole('heading', { name: 'Create user' })).toBeVisible()
    await expect(page.getByText('Unrestricted', { exact: true })).toBeVisible()
    await page.getByRole('textbox', { name: 'Username' }).fill(username)
    await page.getByRole('textbox', { name: 'Password' }).fill(PASSWORD)
    await page.getByRole('combobox', { name: 'Role' }).click()
    await page.getByRole('option', { name: 'User', exact: true }).click()
    await page.getByRole('combobox', { name: 'Restriction level' }).click()
    await page.getByRole('option', { name: levelName }).click()
    await page.getByRole('button', { name: 'Save' }).click()
    await expect(notification(page, 'User created successfully')).toBeVisible()
    await expect(page.getByRole('row').filter({ hasText: username })).toContainText(levelName)

    // deleting the level moves its user and ingredient to the chosen level
    await page.goto('/admin/ingredient')
    await levelRow.getByRole('button').last().click()
    const remove = page.getByRole('dialog').filter({ hasText: `Delete ${levelName}?` })
    await remove.getByRole('combobox', { name: 'Move users and ingredients to' }).click()
    await page.getByRole('option', { name: 'Unrestricted' }).click()
    await remove.getByRole('button', { name: 'Delete' }).click()
    await expect(notification(page, 'Level deleted successfully')).toBeVisible()
    await expect(levelRow).toHaveCount(0)
    expect((await api.get('/api/user/')).body.find(u => u.username === username).restrictionLevelId).toBeNull()
  } finally {
    for (const user of (await api.get('/api/user/')).body.filter(u => u.username === username)) {
      await api.delete(`/api/user/${user.id}`)
    }
    for (const found of (await api.get(`/api/ingredient/?autocomplete=${encodeURIComponent(ingredient)}`)).body) {
      await api.delete(`/api/ingredient/${found.id}`)
    }
    for (const level of (await api.get(levelsUrl)).body.filter(l => l.name === levelName)) {
      await api.delete(levelsUrl + level.id)
    }
  }
})

test.describe('a restricted user', () => {
  test.use({ loginAs: null })

  test('does not see recipes with ingredients of the levels above', async ({ page, api }) => {
    const suffix = uid()
    const username = `restricted${suffix}`
    const levelIds = []
    const ingredientIds = []
    const recipeIds = []
    let userId
    try {
      for (const name of [`Adults ${suffix}`, `Kids ${suffix}`]) {
        levelIds.push(Api.idOf(await api.post(levelsUrl, { name })))
      }
      ingredientIds.push(await api.createIngredient(`E2E rum ${suffix}`, { restrictionLevelId: levelIds[0] }))
      ingredientIds.push(await api.createIngredient(`E2E juice ${suffix}`))
      recipeIds.push(await api.createRecipe(`E2E Grog ${suffix}`, ingredientIds[0]))
      recipeIds.push(await api.createRecipe(`E2E Punch ${suffix}`, ingredientIds[1]))
      userId = Api.idOf(await api.post('/api/user/', {
        username, password: PASSWORD, adminLevel: Role.USER, accountNonLocked: true, restrictionLevelId: levelIds[1]
      }))

      await page.goto('/login')
      await loginViaForm(page, { username, password: PASSWORD })
      await expect(page).toHaveURL(/\/dashboard$/)
      await page.goto('/recipe/public')
      const search = page.getByRole('main').getByRole('textbox', { name: 'Search' })
      await search.fill(suffix)
      await search.press('Enter')
      await expect(page.getByRole('main').getByText(`E2E Punch ${suffix}`, { exact: true })).toBeVisible()
      await expect(page.getByRole('main').getByText(`E2E Grog ${suffix}`, { exact: true })).toHaveCount(0)
    } finally {
      if (userId) await api.delete(`/api/user/${userId}`)
      for (const id of recipeIds) await api.delete(`/api/recipe/${id}`)
      for (const id of ingredientIds) await api.delete(`/api/ingredient/${id}`)
      for (const id of levelIds) await api.delete(levelsUrl + id)
    }
  })
})
