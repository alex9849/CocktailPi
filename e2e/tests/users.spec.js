import { test, expect, uid, notification, loginViaForm } from './helpers.js'

test('admin creates a low privileged user who cannot see or use the administration', async ({ page, api }) => {
  const username = `e2euser${uid()}`
  const password = 'secret123'
  try {
    // --- admin creates the user
    await page.goto('/admin/user')
    await page.getByRole('link', { name: 'Create user' }).click()
    await expect(page.getByRole('heading', { name: 'Create user' })).toBeVisible()
    await page.getByRole('textbox', { name: 'Username' }).fill(username)
    await page.getByRole('textbox', { name: 'Password' }).fill(password)
    await page.getByRole('combobox', { name: 'Role' }).click()
    await page.getByRole('option', { name: 'User', exact: true }).click()
    await page.getByRole('button', { name: 'Save' }).click()
    await expect(notification(page, 'User created successfully')).toBeVisible()
    await expect(page).toHaveURL(/\/admin\/user$/)
    await expect(page.getByRole('row').filter({ hasText: username })).toContainText('User')

    // --- log out, log in as the new user
    await page.getByRole('banner').getByRole('button', { name: 'Admin' }).click()
    await page.getByRole('button', { name: 'Logout' }).click()
    await expect(page).toHaveURL(/\/login$/)
    await loginViaForm(page, { username, password })
    await expect(page).toHaveURL(/\/dashboard$/)
    await expect(page.getByRole('banner').getByRole('button', { name: username, exact: false })).toBeVisible()

    // only the entries of the "User" role are shown in the sidebar
    const sidebar = page.getByRole('complementary')
    await expect(sidebar.getByRole('link', { name: 'Dashboard' })).toBeVisible()
    await expect(sidebar.getByRole('link', { name: 'Bar' })).toBeVisible()
    await expect(sidebar.getByRole('button', { name: /ADMINISTRATION/ })).toHaveCount(0)
    for (const entry of ['Users', 'Pumps', 'GPIO', 'System', 'Glasses', 'Events', 'Transfer', 'My recipes']) {
      await expect(sidebar.getByRole('link', { name: entry, exact: true })).toHaveCount(0)
    }
    // Recipe creation is not offered either
    await page.goto('/recipe/public')
    await expect(page.getByRole('heading', { name: 'Public recipes' })).toBeVisible()
    await expect(page.getByRole('link', { name: 'Create recipe' })).toHaveCount(0)

    // Admin pages: the frontend has no role based route guard, but the backend refuses the data (403),
    // the user gets an "Access Denied" message and no admin data is shown.
    const usersResponse = page.waitForResponse(r => new URL(r.url()).pathname === '/api/user/')
    await page.goto('/admin/user')
    expect((await usersResponse).status()).toBe(403)
    await expect(notification(page, 'Access Denied')).toBeVisible()
    await expect(page.getByRole('main').getByRole('cell', { name: 'Admin', exact: true })).toHaveCount(0)
    await expect(page.getByRole('button', { name: 'Create user' })).toBeDisabled()
  } finally {
    const users = (await api.get('/api/user/')).body
    for (const user of users.filter(u => u.username.toLowerCase() === username.toLowerCase())) {
      await api.delete(`/api/user/${user.id}`)
    }
  }
})
