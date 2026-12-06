import { test, expect, uid, notification, loginViaForm, Api, Role } from './helpers.js'

// Event mode: an admin picks a collection, which becomes the whole recipe inventory for everyone below admin.

const PASSWORD = 'secret123'
let cleanup

test.afterEach(async ({ api }) => {
  await api.send('PUT', '/api/system/settings/eventmode', { data: 'null', headers: { ...api.headers, 'Content-Type': 'application/json' } })
  await cleanup?.()
})

test('an admin enables the event mode, a user only sees the menu and no collections', async ({ page, api }) => {
  const suffix = uid()
  const ingredientId = await api.createIngredient(`E2E Tonic ${suffix}`)
  const menuRecipe = `E2E Menu ${suffix}`
  const menuId = await api.createRecipe(menuRecipe, ingredientId)
  const collectionName = `E2E Evening ${suffix}`
  const collectionId = Api.idOf(await api.post('/api/collection/', { name: collectionName, description: 'x', completed: false }))
  await api.post(`/api/collection/${collectionId}/add`, menuId)
  const username = `evt${suffix}`
  const userId = Api.idOf(await api.post('/api/user/', { username, password: PASSWORD, adminLevel: Role.USER, accountNonLocked: true }))
  cleanup = async () => {
    await api.delete(`/api/user/${userId}`)
    await api.delete(`/api/collection/${collectionId}`)
    await api.delete(`/api/recipe/${menuId}`)
    await api.delete(`/api/ingredient/${ingredientId}`)
  }

  // the admin enables it in the system settings and keeps seeing everything, with a hint in the header
  await page.goto('/admin/system/event-mode')
  const card = page.locator('[data-test="event-mode-card"]')
  await card.locator('[data-test="event-mode-toggle"]').click()
  await card.locator('[data-test="event-mode-collection"]').click()
  await page.getByRole('option', { name: collectionName }).click()
  await card.locator('[data-test="event-mode-save"]').click()
  await expect(notification(page, 'Settings updated!')).toBeVisible()
  await expect(page.locator('[data-test="event-mode-chip"]')).toContainText(collectionName)
  await page.goto('/recipe/public')
  await expect(page.getByRole('main').getByText('20th Century', { exact: true })).toBeVisible()
  // the hint leads back to the event mode settings
  await page.locator('[data-test="event-mode-chip"]').click()
  await expect(page).toHaveURL(/\/admin\/system\/event-mode$/)
  await expect(card).toBeVisible()

  // a user only sees the menu
  await page.evaluate(() => localStorage.clear())
  await page.goto('/login')
  await loginViaForm(page, { username, password: PASSWORD })
  await expect(page).toHaveURL(/\/dashboard$/)
  await page.goto('/recipe/public')
  await expect(page.getByRole('main').getByText(menuRecipe, { exact: true })).toBeVisible()
  await expect(page.getByRole('main').getByText('20th Century', { exact: true })).toHaveCount(0)
  await expect(page.locator('[data-test="event-mode-chip"]')).toHaveCount(0)
  // no collections and no single ingredients: not in the menu and their pages redirect
  const sidebar = page.locator('.q-drawer')
  await expect(sidebar.getByText('Recipes', { exact: true })).toBeVisible()
  await expect(sidebar.getByText('Collections', { exact: true })).toHaveCount(0)
  await expect(sidebar.getByText('Single ingredients', { exact: true })).toHaveCount(0)
  await page.goto('/collection/own')
  await expect(page).toHaveURL(/\/recipe\/public$/)
  await page.goto(`/recipe/${menuId}`)
  await expect(page.getByRole('button', { name: 'Make cocktail' })).toBeVisible()
  await expect(page.locator('[data-test="recipe-collection-chip"]')).toHaveCount(0)

  // the simple view only shows the menu as well
  await page.goto('/simple/collection')
  await expect(page).toHaveURL(/\/simple\/recipe$/)
  await expect(page.getByText(menuRecipe, { exact: true })).toBeVisible()
  await expect(page.getByText('20th Century', { exact: true })).toHaveCount(0)
  // only the recipes are left: no navigation buttons in the footer
  await expect(page.locator('.q-footer').getByRole('link')).toHaveCount(0)
})

test('an admin starts and stops the event mode on the collection page', async ({ page, api }) => {
  const collectionName = `E2E Menu ${uid()}`
  const collectionId = Api.idOf(await api.post('/api/collection/', { name: collectionName, description: 'x', completed: false }))
  cleanup = () => api.delete(`/api/collection/${collectionId}`)

  await page.goto(`/collection/${collectionId}`)
  await page.locator('[data-test="collection-event-mode-btn"]').click()
  await expect(notification(page, 'Settings updated!')).toBeVisible()
  await expect(page.locator('[data-test="event-mode-chip"]')).toContainText(collectionName)
  await expect(page.locator('[data-test="collection-event-mode-btn"]')).toHaveText(/Stop event mode/)

  await page.locator('[data-test="collection-event-mode-btn"]').click()
  await expect(page.locator('[data-test="event-mode-chip"]')).toHaveCount(0)
  await expect(page.locator('[data-test="collection-event-mode-btn"]')).toHaveText(/Use as event menu/)
})
