import { test, expect, uid, notification } from './helpers.js'

test('add a DC pump with the setup assistant and delete it again', async ({ page, api }) => {
  const name = `E2E Pump ${uid()}`
  let pumpId = null
  try {
    await page.goto('/admin/pump')
    await expect(page.getByRole('main').getByRole('button', { name: 'Pumps', exact: true, pressed: true })).toBeVisible()
    await page.getByRole('button', { name: 'Add' }).click()
    const typeDialog = page.getByRole('dialog').filter({ hasText: 'What type of pump do you want to add?' })
    await typeDialog.getByText('DC Pump').click()

    // the new pump is created right away and the assistant opens
    await expect(page).toHaveURL(/\/admin\/pump\/\d+\/edit$/)
    pumpId = Number(page.url().match(/pump\/(\d+)\/edit/)[1])
    await expect(page.getByText(/Pump Setup Assistant/)).toBeVisible()

    // Every step of the q-stepper is a group named after the step. Fields are saved automatically (debounced).
    // Step 1: name
    const handleStep = page.getByRole('group', { name: 'Handle' })
    await expect(handleStep.getByText('How should your pump be called?')).toBeVisible()
    await handleStep.getByRole('textbox', { name: 'Pump identifier' }).fill(name)
    await expect(page.getByText(`Pump Setup Assistant (${name})`)).toBeVisible()
    await handleStep.getByRole('button', { name: 'Continue' }).click()

    // Step 2: hardware pins on the (mocked) local board
    const pinsStep = page.getByRole('group', { name: 'Hardware pins' })
    await expect(pinsStep.getByText('Select the pins that control the pump')).toBeVisible()
    await pinsStep.getByRole('combobox', { name: 'Board' }).click()
    await page.getByRole('option', { name: 'Local board' }).click()
    await pinsStep.getByRole('combobox', { name: 'Control Pin' }).click()
    // the pin options are custom menu items (no "option" role)
    await page.locator('.q-menu').getByText('BCM26', { exact: true }).click()
    await expect(pinsStep.getByRole('combobox', { name: 'Control Pin' })).toHaveValue('BCM26')
    await pinsStep.getByRole('combobox', { name: 'Power state' }).click()
    await page.getByRole('option', { name: 'High' }).click()
    await expect(pinsStep.getByRole('button', { name: 'Continue' })).toBeEnabled()
    await pinsStep.getByRole('button', { name: 'Continue' }).click()

    // Step 3: calibration
    const calibrationStep = page.getByRole('group', { name: 'Calibrate' })
    await expect(calibrationStep.getByText('Calibrate your pump')).toBeVisible()
    await calibrationStep.getByRole('spinbutton', { name: 'Time per cl in ms' }).fill('1500')
    await calibrationStep.getByRole('spinbutton', { name: 'Tube capacity (in ml)' }).fill('7')
    await expect.poll(async () => {
      const pump = (await api.get(`/api/pump/${pumpId}`)).body
      return [pump.timePerClInMs, pump.tubeCapacityInMl]
    }).toEqual([1500, 7])
    await calibrationStep.getByRole('button', { name: 'Continue' }).click()

    // Step 4: state (optional)
    const stateStep = page.getByRole('group', { name: 'State' })
    await expect(stateStep.getByText('Pump state', { exact: true })).toBeVisible()
    await stateStep.getByRole('button', { name: 'Finish' }).click()

    // back on the pump management page, the card of the new pump is shown
    await expect(page).toHaveURL(/\/admin\/pump$/)
    const card = page.getByRole('main').locator('.q-card').filter({ hasText: name })
    await expect(card).toBeVisible()
    await expect(card).toContainText('DC Pump')

    const pump = (await api.get(`/api/pump/${pumpId}`)).body
    expect(pump).toMatchObject({ name, type: 'dc', timePerClInMs: 1500, tubeCapacityInMl: 7, isPowerStateHigh: true })
    expect(pump.pin.boardId).toBe(1)

    // --- delete it via the assistant
    await page.goto(`/admin/pump/${pumpId}/edit`)
    await page.getByRole('button', { name: 'Delete Pump' }).click()
    await page.getByRole('dialog').filter({ hasText: `Delete ${name}?` }).getByRole('button', { name: 'Delete' }).click()
    await expect(notification(page, `${name} deleted!`)).toBeVisible()
    await expect(page).toHaveURL(/\/admin\/pump$/)
    await expect(page.getByRole('main').getByText(name)).toHaveCount(0)
    expect((await api.send('GET', `/api/pump/${pumpId}`)).status).toBe(404)
    pumpId = null
  } finally {
    if (pumpId) await api.delete(`/api/pump/${pumpId}`)
  }
})
