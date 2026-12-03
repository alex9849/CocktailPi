import { test, expect, uid, notification, Api } from './helpers.js'

// The public demo: the login page shows the demo login and the backend rejects settings (covered by DemoModeTest),
// which the UI shows as the usual error toast. The test backend doesn't run in demo mode, so the public flag and the
// rejection are mocked.

async function mockDemoMode (page) {
  await page.route(url => url.pathname === '/api/system/settings/appearance', async route => {
    if (route.request().method() !== 'GET') {
      return route.fallback()
    }
    const response = await route.fetch()
    await route.fulfill({ response, json: { ...(await response.json()), demoMode: true } })
  })
}

test.describe('logged out', () => {
  test.use({ loginAs: null })

  test('the login page shows the demo login, and it works', async ({ page }) => {
    await mockDemoMode(page)
    await page.goto('/login')
    await expect(page.locator('[data-test="demo-login-hint"]')).toHaveText('Demo login: Admin / 123456')

    await page.getByLabel('Username').fill('Admin')
    await page.getByLabel('Password').fill('123456')
    await page.getByRole('button', { name: 'Login' }).click()
    await expect(page).toHaveURL(/\/dashboard$/)
  })
})

test('a rejected setting shows the error of the backend', async ({ page, api }) => {
  await mockDemoMode(page)
  const collectionName = `E2E Demo ${uid()}`
  const collectionId = Api.idOf(await api.post('/api/collection/', { name: collectionName, description: 'x', completed: false }))
  await page.route(url => url.pathname === '/api/system/settings/eventmode', route =>
    route.fulfill({ status: 400, json: { message: 'Event mode isn\'t available in demo-mode!' } }))
  try {
    await page.goto('/admin/system/recipes')
    const card = page.locator('[data-test="event-mode-card"]')
    await card.locator('[data-test="event-mode-toggle"]').click()
    await card.locator('[data-test="event-mode-collection"]').click()
    await page.getByRole('option', { name: collectionName }).click()
    await card.locator('[data-test="event-mode-save"]').click()
    await expect(notification(page, 'Event mode isn\'t available in demo-mode!')).toBeVisible()
  } finally {
    await api.delete(`/api/collection/${collectionId}`)
  }
})
