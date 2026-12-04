import {
  test, expect, Role, apiLogin, createUser, PASSWORD, setupOrderableRecipe, notification, orderDialog, orderButton,
  progressDialog
} from './helpers.js'

const queueDialog = page => page.getByRole('dialog').filter({ hasText: 'Order queue' })

test('a guest queues a cocktail on the phone, it is made at the machine', async ({ page, api, browser, request }) => {
  const setup = await setupOrderableRecipe(api, 27)
  const guest = await createUser(api, 'cat', Role.CATALOG)
  // the phone: a catalog user (can't order) on a small screen
  const auth = await apiLogin(request, { username: guest.username, password: PASSWORD })
  const phoneContext = await browser.newContext({ viewport: { width: 390, height: 844 }, locale: 'en-US' })
  await phoneContext.addInitScript(({ token, user }) => {
    localStorage.setItem('authToken', token)
    localStorage.setItem('user', user)
  }, { token: JSON.stringify({ ...auth, user: undefined }), user: JSON.stringify(auth.user) })
  const phone = await phoneContext.newPage()
  try {
    await phone.goto(`/recipe/${setup.recipeId}`)
    await phone.getByRole('button', { name: 'Add to queue' }).click()
    const dialog = orderDialog(phone)
    await expect(dialog.getByText(setup.ingredientName).first()).toBeVisible()
    await expect(orderButton(dialog)).toHaveCount(0)
    await dialog.getByRole('button', { name: 'Amount to produce' }).click()
    await dialog.getByRole('spinbutton', { name: 'Amount to produce' }).fill('120')
    await dialog.getByRole('button', { name: 'Add to queue' }).click()
    // the name is prefilled with the username, many guests share it
    const nameField = phone.getByLabel('Your name')
    await expect(nameField).toHaveValue(guest.username)
    await nameField.fill('Anna')
    await phone.getByRole('dialog').filter({ hasText: 'Your name' }).getByRole('button', { name: 'Add to queue' }).click()
    await expect(notification(phone, /Queued as #\d+/)).toBeVisible()
    await expect(dialog).toBeHidden()

    await phone.getByRole('button', { name: 'Queue', exact: true }).click()
    await expect(queueDialog(phone).getByText('Anna')).toBeVisible()

    // the machine: picks the order, the dialog is prefilled
    await page.goto('/dashboard')
    await page.getByRole('banner').getByRole('button', { name: 'Queue', exact: true }).click()
    await queueDialog(page).getByText('Anna').click()
    // titled with the number and name of the order
    const machineDialog = page.getByRole('dialog').filter({ hasText: /#\d+ Anna/ }).filter({ has: orderButton(page) })
    await expect(orderButton(machineDialog)).toHaveText(/Make cocktail · 120 ml/)
    await expect(machineDialog.getByRole('button', { name: 'Add to queue' })).toHaveCount(0)
    await orderButton(machineDialog).click()
    await expect(progressDialog(page)).toBeVisible()

    // it left the queue, also on the phone
    await expect(queueDialog(phone).getByText('Anna')).toHaveCount(0)
    await expect(queueDialog(phone).getByText('No orders in the queue.')).toBeVisible()
  } finally {
    await phoneContext.close()
    await setup.cleanup()
    await api.delete(`/api/user/${guest.id}`)
  }
})
