import { test, expect, ADMIN, Role, uid, loginViaForm, Api } from './helpers.js'

// The optional default users: requests without token are the default user of their origin (this machine or remote),
// so a browser without a stored token is logged in automatically (without password). The tests run on this machine.
// Every test configures the default user itself; afterEach always switches it off again, because all tests share
// one backend.

const PASSWORD = 'secret123'

async function createUser (api, prefix, adminLevel) {
  const username = `${prefix}${uid()}`
  const res = await api.post('/api/user/', { username, password: PASSWORD, adminLevel, accountNonLocked: true })
  return { id: Api.idOf(res), username }
}

/**
 * Saves the user unchanged except for the default user values, like the user editor does (the default user is a
 * flag of the user, like the default glass).
 * @param flags e.g. { defaultUserLocal: true }
 * @param idleTimeoutSeconds undefined: not sent (unchanged)
 */
async function saveDefaultFlag (api, userId, flags, idleTimeoutSeconds) {
  const user = (await api.get(`/api/user/${userId}`)).body
  const userDto = {
    username: user.username,
    password: 'unchanged',
    adminLevel: user.adminLevel,
    accountNonLocked: user.accountNonLocked,
    ...flags
  }
  if (idleTimeoutSeconds !== undefined) {
    userDto.defaultUserIdleTimeoutSeconds = idleTimeoutSeconds
  }
  return api.put(`/api/user/${userId}`, { updatePassword: false, userDto })
}

/** Sets the local default user. @param userId null: unmark the current one (automatic login off) */
async function setDefaultUser (api, userId, idleTimeoutSeconds) {
  if (userId !== null) {
    return saveDefaultFlag(api, userId, { defaultUserLocal: true }, idleTimeoutSeconds)
  }
  const current = (await api.get('/api/user/')).body.find(u => u.defaultUserLocal)
  // the idle timeout is a setting of the automatic login: it can be saved with any user
  const id = current ? current.id : (await api.get('/api/user/current')).body.id
  return saveDefaultFlag(api, id, { defaultUserLocal: false }, idleTimeoutSeconds)
}

const header = page => page.getByRole('banner')
const userMenuItem = (page, name) => page.locator('.q-menu').getByText(name, { exact: true })

/** "Switch User" leaves its menu open behind the login dialog: wait for the dialog, then close open menus. */
async function closeDialogAndMenus (page) {
  await expect(page.getByRole('dialog')).toHaveCount(0)
  await page.keyboard.press('Escape')
}

async function openUserMenu (page, username) {
  await closeDialogAndMenus(page)
  await header(page).getByRole('button', { name: new RegExp(username, 'i') }).click()
}

/** The JWT the browser currently uses (null: none, the password-less session of the default user). */
async function browserToken (page) {
  return page.evaluate(() => JSON.parse(localStorage.getItem('authToken')))
}

test.use({ loginAs: null })

test.afterEach(async ({ api }) => {
  await setDefaultUser(api, null, 300)
})

test('a fresh browser is the default user, also for deep links and reloads', async ({ page, api }) => {
  const guest = await createUser(api, 'guest', Role.USER)
  await setDefaultUser(api, guest.id)

  await page.goto('/recipe/public')
  await expect(page.getByRole('heading', { name: 'Public recipes' })).toBeVisible()
  await expect(header(page)).toContainText(guest.username)
  expect(await browserToken(page)).toBeNull()

  await page.reload()
  await expect(page.getByRole('heading', { name: 'Public recipes' })).toBeVisible()
  await expect(header(page)).toContainText(guest.username)

  // a page the role of the default user doesn't allow: "access denied", not the login
  await page.goto('/admin/pump')
  await expect(page).toHaveURL(/\/access-denied$/)

  // no logout and no profile without password
  await page.goto('/dashboard')
  await openUserMenu(page, guest.username)
  await expect(userMenuItem(page, 'Switch User')).toBeVisible()
  await expect(userMenuItem(page, 'Logout')).toHaveCount(0)
  await expect(userMenuItem(page, 'Profile')).toHaveCount(0)
})

test('the remote default user doesn\'t apply to this machine', async ({ page, api }) => {
  const remote = await createUser(api, 'rem', Role.CATALOG)
  await saveDefaultFlag(api, remote.id, { defaultUserRemote: true })
  try {
    await page.goto('/recipe/public')
    await expect(page).toHaveURL(/\/login/)

    const local = await createUser(api, 'loc', Role.USER)
    await setDefaultUser(api, local.id)
    await page.goto('/recipe/public')
    await expect(header(page)).toContainText(local.username)
  } finally {
    await api.delete(`/api/user/${remote.id}`) // also removes it as default user
  }
})

test('switch user logs in with password, logback and logout return to the default user', async ({ page, api }) => {
  const guest = await createUser(api, 'guest', Role.USER)
  await setDefaultUser(api, guest.id)

  await page.goto('/dashboard')
  await openUserMenu(page, guest.username)
  await userMenuItem(page, 'Switch User').click()
  await loginViaForm(page, ADMIN)
  await expect(header(page)).toContainText(/admin/i)
  expect(await browserToken(page)).not.toBeNull()

  await openUserMenu(page, 'admin')
  await userMenuItem(page, 'Logback').click()
  await expect(header(page)).toContainText(guest.username)
  expect(await browserToken(page)).toBeNull()

  // after a reload the history is gone: "Logout" returns to the default user as well
  await openUserMenu(page, guest.username)
  await userMenuItem(page, 'Switch User').click()
  await loginViaForm(page, ADMIN)
  await expect(header(page)).toContainText(/admin/i)
  await page.reload()
  await openUserMenu(page, 'admin')
  await userMenuItem(page, 'Logout').click()
  await expect(page).toHaveURL(/\/dashboard$/)
  await expect(header(page)).toContainText(guest.username)
})

test('an invalid stored token continues as the default user', async ({ page, api }) => {
  const guest = await createUser(api, 'guest', Role.USER)
  await setDefaultUser(api, guest.id)
  await page.goto('/login')
  await page.evaluate(() => {
    localStorage.setItem('authToken', JSON.stringify({
      accessToken: 'invalid', tokenType: 'Bearer', tokenExpiration: new Date(Date.now() + 3600000)
    }))
    localStorage.setItem('user', JSON.stringify({ id: -1, username: 'nobody', adminLevel: 0 }))
  })
  await page.goto('/dashboard')
  await expect(header(page)).toContainText(guest.username)
  expect(await browserToken(page)).toBeNull()
})

test('a password session returns to the default user after the idle time', async ({ page, api }) => {
  const guest = await createUser(api, 'guest', Role.USER)
  await setDefaultUser(api, guest.id, 120)
  await page.clock.install()
  await page.goto('/dashboard')
  await openUserMenu(page, guest.username)
  await userMenuItem(page, 'Switch User').click()
  await loginViaForm(page, ADMIN)
  await expect(header(page)).toContainText(/admin/i)

  // activity resets the timer
  await page.clock.fastForward(100_000)
  await page.mouse.click(5, 300)
  await page.clock.fastForward(100_000)
  await expect(header(page)).toContainText(/admin/i)

  await page.clock.fastForward(25_000)
  await expect(header(page)).toContainText(guest.username)
  expect(await browserToken(page)).toBeNull()
})

test('switching off the own default user ends the session without password', async ({ page, api }) => {
  const admin = await createUser(api, 'adm', Role.ADMIN)
  await setDefaultUser(api, admin.id)
  await page.goto(`/admin/user/${admin.id}/edit`)
  await expect(page.getByLabel('Username')).toHaveValue(admin.username)
  await page.getByRole('checkbox', { name: 'Default user (this device)' }).click()
  await page.getByRole('button', { name: 'Save' }).click()
  await expect(page).toHaveURL(/\/login$/)
})

test.describe('user management', () => {
  test.use({ loginAs: ADMIN })

  const checkbox = page => page.getByRole('checkbox', { name: 'Default user (this device)' })
  const editUser = (page, user) => page.goto(`/admin/user/${user.id}/edit`)
  const row = (page, user) => page.getByRole('row').filter({ hasText: user.username })
  const marked = '[data-test="default-user-marked"]'

  async function save (page) {
    await page.getByRole('button', { name: 'Save' }).click()
    await expect(page).toHaveURL(/\/admin\/user$/)
  }

  test('the default user is marked in the user editor like the default glass', async ({ page, api }) => {
    const guest = await createUser(api, 'guest', Role.USER)
    const other = await createUser(api, 'oth', Role.USER)

    await editUser(page, guest)
    await checkbox(page).click()
    await page.getByRole('combobox', { name: /Back to/ }).click()
    await page.getByRole('option', { name: '10 min' }).click()
    await save(page)
    await expect(row(page, guest).locator(marked)).toBeVisible()
    const status = (await api.get('/api/auth/defaultuser')).body
    expect(status.username).toBe(guest.username)
    expect(status.idleTimeoutSeconds).toBe(600)

    // marking another user replaces it
    await editUser(page, other)
    await checkbox(page).click()
    await save(page)
    await expect(row(page, other).locator(marked)).toBeVisible()
    await expect(page.locator(marked)).toHaveCount(1)

    // unchecking turns the automatic login off
    await editUser(page, other)
    await checkbox(page).click()
    await save(page)
    await expect(page.locator(marked)).toHaveCount(0)
    expect((await api.get('/api/auth/defaultuser')).body.active).toBe(false)
  })
})
