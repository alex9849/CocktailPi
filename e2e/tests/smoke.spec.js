import { test, expect, Api, uid } from './helpers.js'

/**
 * Known, pre-existing noise that is not caused by the page under test:
 *  - GET /api/system/i2cprobe answers 400 ("I2C is disabled") without I2C hardware (the page handles it).
 * (Console noise like the stylesheet request to `/undefined` from the onscreen keyboard submodule and Chrome's
 * "Permissions policy violation: unload" is not checked at all, only uncaught errors and failed API calls are.)
 */
const ALLOWED_API_FAILURES = [/\/api\/system\/i2cprobe$/]
const ALLOWED_PAGE_ERRORS = {}

test('all main routes render without uncaught errors or failed API calls', async ({ page, api }) => {
  test.setTimeout(120_000)
  const suffix = uid()
  const collectionId = Api.idOf(await api.post('/api/collection/', { name: `Smoke ${suffix}`, description: 'smoke' }))
  const pumpId = await api.createDcPump(`Smoke pump ${suffix}`, { pinNr: 23 })

  const routes = [
    // [path, a text/heading that proves the page rendered its content]
    ['/dashboard', page.locator('.quote')],
    ['/bar', page.getByRole('heading', { name: 'Ingredients owned' })],
    ['/collection/own', page.getByRole('heading', { name: 'My collections' })],
    [`/collection/${collectionId}`, page.getByRole('heading', { name: `Smoke ${suffix}` })],
    ['/user/profile', page.getByRole('heading', { name: 'My profile' })],
    ['/recipe/add', page.getByRole('heading', { name: 'Add Recipe' })],
    ['/recipe/own', page.getByRole('heading', { name: 'Public recipes' })],
    ['/recipe/public', page.getByRole('heading', { name: 'Public recipes' })],
    ['/recipe/public/category/1', page.getByRole('heading', { name: 'Public recipes' })],
    ['/recipe/ingredients', page.getByRole('heading', { name: 'Pumpable ingredients' })],
    ['/recipe/1', page.getByRole('button', { name: 'Make cocktail' })],
    ['/recipe/1/edit', page.getByRole('heading', { name: 'Edit Recipe' })],
    ['/admin/ingredient', page.getByRole('heading', { name: 'Ingredient Management' })],
    ['/admin/user', page.getByRole('heading', { name: 'User Management' })],
    ['/admin/user/create', page.getByRole('heading', { name: 'Add user' })],
    ['/admin/user/1/edit', page.getByRole('heading', { name: 'Edit user' })],
    ['/admin/pump', page.getByRole('heading', { name: 'Pump Management' })],
    ['/admin/pump/settings/reversepumping', page.getByRole('heading', { name: 'Reverse pumping' })],
    ['/admin/pump/settings/loadcell', page.getByRole('heading', { name: 'Load cell' })],
    ['/admin/pump/settings/powerlimit', page.getByRole('heading', { name: 'Power limit' })],
    [`/admin/pump/${pumpId}/edit`, page.getByText(`Pump Setup Assistant (Smoke pump ${suffix})`)],
    ['/admin/category', page.getByRole('heading', { name: 'Category Management' })],
    ['/admin/event', page.getByRole('heading', { name: 'Event Management' })],
    ['/admin/gpio', page.getByRole('heading', { name: 'GPIO Management' })],
    ['/admin/gpio/i2c', page.getByRole('heading', { name: 'I2C configuration' })],
    ['/admin/gpio/expander/new', page.getByRole('heading', { name: 'Add I2C GPIO Expander' })],
    ['/admin/system', page.getByRole('button', { name: 'Shutdown system' })],
    ['/admin/system/network', page.getByRole('heading', { name: 'Reverse proxy' })],
    ['/admin/system/recipes', page.locator('[data-test="event-mode-card"]')],
    ['/admin/system/event-mode', page.locator('[data-test="event-mode-card"]')],
    ['/admin/system/appearance', page.getByRole('combobox', { name: 'System language' })],
    ['/admin/glass', page.getByRole('heading', { name: 'Glass Management' })],
    ['/admin/system/transfer/export', page.getByRole('button', { name: 'Download export' })],
    ['/admin/transfer/export', page.getByRole('button', { name: 'Download export' })],
    ['/admin/transfer/import', page.getByRole('button', { name: 'Select import file (.zip)' })],
    ['/simple/collection', page.getByRole('heading', { name: 'Collections' })],
    [`/simple/collection/${collectionId}`, page.getByRole('heading', { name: `Collection: Smoke ${suffix}` })],
    ['/simple/recipe', page.getByRole('heading', { name: 'Recipes' })],
    ['/simple/recipe/ingredients', page.getByRole('heading', { name: 'Pumpable Ingredients' })],
    ['/simple/orderprogress', page.getByRole('heading', { name: 'No cocktail is being prepared currently!' })],
    ['/does-not-exist', page.getByText('Oops. Nothing here...')]
  ]

  let pageErrors = []
  let apiFailures = []
  page.on('pageerror', error => pageErrors.push(error.message))
  page.on('response', response => {
    const url = new URL(response.url())
    if (url.pathname.startsWith('/api/') && response.status() >= 400 &&
      !ALLOWED_API_FAILURES.some(re => re.test(url.pathname))) {
      apiFailures.push(`${response.status()} ${response.request().method()} ${url.pathname}`)
    }
  })

  try {
    for (const [path, marker] of routes) {
      await test.step(path, async () => {
        pageErrors = []
        apiFailures = []
        await page.goto(path)
        await expect.soft(marker, `content of ${path}`).toBeVisible()
        await page.waitForLoadState('networkidle')
        const allowed = ALLOWED_PAGE_ERRORS[path] || []
        expect.soft(pageErrors.filter(e => !allowed.some(re => re.test(e))), `uncaught errors on ${path}`).toEqual([])
        expect.soft(apiFailures, `failed API calls on ${path}`).toEqual([])
      })
    }
  } finally {
    await api.delete(`/api/pump/${pumpId}`)
    await api.delete(`/api/collection/${collectionId}`)
  }
})

test('the sidebar opens the group of the page after a reload, also for the single settings entry', async ({ page }) => {
  const sidebar = page.getByRole('complementary')
  await page.goto('/admin/system/network')
  await expect(sidebar.getByRole('link', { name: 'Settings' })).toHaveClass(/bg-navigation-active/)
  await expect(sidebar.getByRole('link', { name: 'Recipes', exact: true })).toBeHidden()
  await page.goto('/admin/pump/settings/loadcell')
  await expect(sidebar.getByRole('link', { name: 'Pumps', exact: true })).toBeVisible()
  await expect(sidebar.getByRole('link', { name: 'Recipes', exact: true })).toBeHidden()
})
