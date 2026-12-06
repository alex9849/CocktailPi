import fs from 'node:fs'
import { test, expect, uid, notification, loginViaForm, Api, ADMIN, Role } from './helpers.js'

async function chooseBackupFile (page, file) {
  const fileChooser = page.waitForEvent('filechooser')
  await page.getByRole('button', { name: 'Choose backup file' }).click()
  await (await fileChooser).setFiles(file)
}

async function ingredientNames (api) {
  return (await api.get('/api/ingredient/')).body.map(i => i.name)
}

test('only super admins get the backup tile of the transfer page', async ({ page, api, browser }) => {
  // the old address of the transfer page still works
  await page.goto('/admin/transfer')
  await expect(page).toHaveURL(/\/admin\/system\/transfer\/export$/)
  const tabs = page.locator('.q-btn-toggle').getByRole('button')
  await expect(tabs).toHaveText([/Export$/, /Import$/, /Backup$/])
  await tabs.getByText('Backup', { exact: true }).click()
  await expect(page).toHaveURL(/\/admin\/system\/transfer\/backup$/)
  await expect(page.getByText('Restore backup', { exact: true })).toBeVisible()

  const admin = { username: `e2eadmin${uid()}`, password: 'secret123' }
  await api.post('/api/user/', { ...admin, adminLevel: Role.ADMIN, accountNonLocked: true })
  const context = await browser.newContext()
  try {
    const adminPage = await context.newPage()
    await adminPage.goto('/login')
    await loginViaForm(adminPage, admin)
    await expect(adminPage).toHaveURL(/\/dashboard$/)
    await adminPage.goto('/admin/system/transfer')
    await expect(adminPage.locator('.q-btn-toggle').getByRole('button')).toHaveText([/Export$/, /Import$/])
    await adminPage.goto('/admin/system/transfer/backup')
    await expect(adminPage).toHaveURL(/\/access-denied$/)
  } finally {
    await context.close()
    const users = (await api.get('/api/user/')).body
    for (const user of users.filter(u => u.username === admin.username)) {
      await api.delete(`/api/user/${user.id}`)
    }
  }
})

test('a file that is no backup is rejected', async ({ page }) => {
  await page.goto('/admin/system/transfer/backup')
  await chooseBackupFile(page, { name: 'notes.db', mimeType: 'application/octet-stream', buffer: Buffer.from('no backup') })
  await expect(notification(page, "This file isn't a CocktailPi backup.")).toBeVisible()
  await expect(page.getByRole('dialog')).toHaveCount(0)
})

/** The app exits with 75 and is restarted by the webServer command of playwright.config.js, like systemd does. */
test('a downloaded backup is restored after a restart', async ({ page, api, request }) => {
  test.setTimeout(240_000)
  const kept = `e2e-bk-kept-${uid()}`
  const later = `e2e-bk-later-${uid()}`
  const keptId = await api.createIngredient(kept)
  await page.goto('/admin/system/transfer/backup')
  const downloadPromise = page.waitForEvent('download')
  await page.getByRole('button', { name: 'Download', exact: true }).click()
  const download = await downloadPromise
  expect(download.suggestedFilename()).toMatch(/^cocktailpi-backup-[\d-]+\.db$/)
  const file = await download.path()
  expect(fs.readFileSync(file).subarray(0, 15).toString()).toBe('SQLite format 3')

  await api.createIngredient(later)
  await api.delete(`/api/ingredient/${keptId}`)

  await chooseBackupFile(page, { name: download.suggestedFilename(), mimeType: 'application/octet-stream', buffer: fs.readFileSync(file) })
  const dialog = page.getByRole('dialog')
  await expect(dialog.getByRole('heading', { name: 'Restore backup?' })).toBeVisible()
  await expect(dialog).toContainText(/\d+ recipes? · \d+ ingredients? · \d+ pumps? · \d+ users?/)
  await expect(dialog).toContainText("Replaces all data on this machine, including users. You'll log in again.")
  await dialog.getByRole('button', { name: 'Restore' }).click()

  await expect(page.getByText('CocktailPi is restarting.')).toBeVisible()
  await expect(page.getByText('Connection lost!')).toHaveCount(0)
  await expect(page).toHaveURL(/\/login$/, { timeout: 180_000 })
  await expect(notification(page, 'Backup restored. Log in with an account from the backup.')).toBeVisible()
  await loginViaForm(page, ADMIN)
  await expect(page).toHaveURL(/\/dashboard$/)

  const restoredApi = await Api.login(request)
  const names = await ingredientNames(restoredApi)
  expect(names).toContain(kept)
  expect(names).not.toContain(later)
})
