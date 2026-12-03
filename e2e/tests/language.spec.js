import { test, expect, notification } from './helpers.js'

test('switch the UI language to German and back', async ({ page, api }) => {
  // The language is a system wide setting -> always restore it, later tests expect English.
  const original = (await api.get('/api/system/settings/appearance')).body
  try {
    await page.goto('/admin/system/appearance')
    const appearanceForm = page.locator('form').filter({ has: page.getByRole('combobox', { name: 'System language' }) })
    await appearanceForm.getByRole('combobox', { name: 'System language' }).click()
    await page.getByRole('option', { name: /^German/ }).click()
    await appearanceForm.getByRole('button', { name: 'Save' }).click()

    // German labels everywhere: notification, page heading, sidebar
    await expect(notification(page, 'Einstellungen aktualisiert!').or(notification(page, 'Settings updated!'))).toBeVisible()
    await expect(page.getByRole('heading', { name: 'System-Verwaltung' })).toBeVisible()
    const sidebar = page.getByRole('complementary')
    await expect(sidebar.getByRole('link', { name: 'Meine Rezepte' })).toBeVisible()
    await expect(sidebar.getByRole('button', { name: /VERWALTUNG/ })).toBeVisible()
    expect((await api.get('/api/system/settings/appearance')).body.language.name).toBe('de')

    // ...and it survives a reload
    await page.reload()
    await expect(page.getByRole('heading', { name: 'System-Verwaltung' })).toBeVisible()

    // switch back via the UI
    const form = page.locator('form').filter({ has: page.getByRole('combobox', { name: 'Systemsprache' }) })
    await form.getByRole('combobox', { name: 'Systemsprache' }).click()
    await page.getByRole('option', { name: /^English/ }).click()
    await form.getByRole('button', { name: 'Speichern' }).click()
    await expect(page.getByRole('heading', { name: 'System Management' })).toBeVisible()
    await expect(sidebar.getByRole('link', { name: 'My recipes' })).toBeVisible()
  } finally {
    await api.put('/api/system/settings/appearance', original)
  }
})
