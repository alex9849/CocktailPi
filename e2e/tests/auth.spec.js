import { test, expect, ADMIN, loginViaForm } from './helpers.js'

test.use({ loginAs: null })

test('login with valid credentials opens the dashboard, logout returns to the login page', async ({ page }) => {
  await page.goto('/')
  await expect(page).toHaveURL(/\/login/)
  await loginViaForm(page, ADMIN)

  await expect(page).toHaveURL(/\/dashboard$/)
  await expect(page.getByRole('complementary').getByRole('link', { name: 'Recipes', exact: true })).toBeVisible()
  const userMenu = page.getByRole('banner').getByRole('button', { name: 'Admin' })
  await expect(userMenu).toBeVisible()

  await userMenu.click()
  await page.getByRole('button', { name: 'Logout' }).click()
  await expect(page).toHaveURL(/\/login$/)
  await expect(page.getByRole('button', { name: 'Login' })).toBeVisible()

  // The session is really gone: protected pages redirect back to the login
  await page.goto('/bar')
  await expect(page).toHaveURL(/\/login\?redirectTo=\/bar/)
})

test('login with a wrong password shows an error', async ({ page }) => {
  await page.goto('/login')
  await loginViaForm(page, { username: ADMIN.username, password: 'wrong-password' })
  await expect(page.getByText('Username or password wrong!')).toBeVisible()
  await expect(page).toHaveURL(/\/login/)
})
