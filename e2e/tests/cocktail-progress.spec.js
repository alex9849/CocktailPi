import {
  test, expect, setupOrderableRecipe, expectPumpStopped, orderDialog, progressDialog, progressToast,
  injectCocktailProgress, notification
} from './helpers.js'

/** Progress card of the full UI and the production dialog it opens. */

const ingredient = (name, amount = 20, unit = 'ml') => ({ amount, ingredient: { id: 9000 + name.length, name, unit } })
const simulated = (state, steps, extra = {}) => ({
  recipe: { id: 1, name: 'Simulated Sour', hasImage: false },
  progress: 40,
  userId: 1,
  state,
  currentIngredientsToAddManually: [],
  showLoadCellValue: false,
  loadCellValue: 0,
  steps,
  ...extra
})
const step = (state, extra) => ({ type: 'ADD_INGREDIENTS', state, automaticIngredients: [], manualIngredients: [], ...extra })

async function openPublicRecipes (page) {
  await page.goto('/recipe/public')
  await expect(page.getByRole('heading', { name: 'Public recipes' })).toBeVisible()
}

test('the card minimizes to a pill, expands when the machine waits for the user and can be closed after the end',
  async ({ page }) => {
    await openPublicRecipes(page)
    const toast = progressToast(page)
    const card = toast.getByRole('region', { name: 'Cocktail progress' })
    await injectCocktailProgress(page, simulated('RUNNING', [step('CURRENT')]))
    await toast.getByRole('button', { name: 'Minimize' }).click()
    await expect(toast.getByRole('button', { name: 'Show progress' })).toContainText('40%')
    await expect(card).toHaveCount(0)

    await injectCocktailProgress(page, simulated('MANUAL_ACTION_REQUIRED', [step('CURRENT')]))
    await expect(card).toContainText('Action needed')
    await expect(toast.getByRole('button', { name: 'Minimize' })).toHaveCount(0)

    await injectCocktailProgress(page, simulated('FINISHED', [step('DONE')], { progress: 100 }))
    await toast.getByRole('button', { name: 'Close' }).click()
    await expect(toast).toBeHidden()
    // a new order brings it back
    await injectCocktailProgress(page, simulated('RUNNING', [step('CURRENT')]))
    await expect(card).toBeVisible()
  })

test('the card disappears when the backend removes the finished cocktail', async ({ page, api }) => {
  const setup = await setupOrderableRecipe(api, 21)
  try {
    await page.goto(`/recipe/${setup.recipeId}`)
    await page.getByRole('button', { name: 'Make cocktail' }).click()
    await orderDialog(page).getByRole('button', { name: /MAKE COCKTAIL/ }).first().click()
    const toast = progressToast(page)
    await expect(toast).toContainText('Cocktail is ready', { timeout: 30_000 })
    await expect(toast).toBeHidden({ timeout: 15_000 })
  } finally {
    await setup.cleanup()
  }
})

test('the dialog continues a manual step, cancels and stays open while the user works with it', async ({ page, api }) => {
  const instruction = 'Put a glass under the outlet'
  const setup = await setupOrderableRecipe(api, 22, instruction)
  try {
    await page.goto(`/recipe/${setup.recipeId}`)
    await page.getByRole('button', { name: 'Make cocktail' }).click()
    await orderDialog(page).getByRole('button', { name: /MAKE COCKTAIL/ }).first().click()
    await progressToast(page).getByRole('button', { name: 'Show details' }).click()
    const dialog = progressDialog(page)
    const steps = dialog.locator('[data-step-index]')
    await expect(steps).toHaveCount(2)
    await expect(steps.nth(0)).toContainText(instruction)
    await expect(steps.nth(1)).toContainText(`100 ml ${setup.ingredientName}`)

    await dialog.getByRole('button', { name: 'Continue' }).click()
    await expect(dialog.locator('[data-test="cocktail-progress-steps-done"]')).toContainText('1 step completed')
    await expect(steps).toHaveCount(1)
    await expect(dialog).toContainText('Cocktail is being produced')

    await dialog.getByRole('button', { name: 'Cancel' }).click()
    await expect(dialog).toContainText('Production cancelled')
    await expectPumpStopped(api, setup.pumpId)
    // the progress disappears 5 s after the end, the dialog the user tapped in stays until closed
    await expect(progressToast(page)).toBeHidden({ timeout: 25_000 })
    await page.mouse.move(2, 450)
    await expect(dialog).toContainText('Production cancelled')
    await dialog.getByRole('button', { name: 'Close' }).last().click()
    await expect(dialog).toBeHidden()
  } finally {
    await setup.cleanup()
  }
})

test('the dialog closes itself when the progress disappears and nobody interacts with it', async ({ page }) => {
  await openPublicRecipes(page)
  await injectCocktailProgress(page, simulated('FINISHED', [step('DONE')]), { openDialog: true })
  await expect(progressDialog(page)).toBeVisible()
  await injectCocktailProgress(page, null)
  await expect(progressDialog(page)).toBeHidden()
})

test('the step list collapses completed and later steps', async ({ page }) => {
  const steps = ['DONE', 'DONE', 'CURRENT', 'UPCOMING', 'UPCOMING', 'UPCOMING', 'UPCOMING']
    .map((state, index) => step(state, { automaticIngredients: [ingredient('Juice ' + index)] }))
  await openPublicRecipes(page)
  await injectCocktailProgress(page, simulated('RUNNING', steps), { openDialog: true })
  const dialog = progressDialog(page)
  const rows = dialog.locator('[data-step-index]')
  const more = dialog.locator('[data-test="cocktail-progress-steps-more"]')
  await expect(dialog.locator('[data-test="cocktail-progress-steps-done"]')).toContainText('2 steps completed')
  await expect(rows).toHaveCount(3)
  await expect(rows.nth(0)).toContainText('Juice 2')
  await expect(more).toContainText('2 more steps')

  await more.getByRole('button').click()
  await dialog.locator('[data-test="cocktail-progress-steps-done"]').getByRole('button').click()
  await expect(rows).toHaveCount(7)

  // phones: only the next step after the current one
  await page.setViewportSize({ width: 390, height: 844 })
  await more.getByRole('button').click()
  await expect(more).toContainText('3 more steps')
  await expect(rows).toHaveCount(4) // 2 done (still open), current, next
})

test('the scale shows the weight while ingredients are added by hand', async ({ page }) => {
  const lime = ingredient('Lime juice', 100)
  const sugar = ingredient('Sugar syrup', 20, 'g')
  const withScale = loadCellValue => simulated('MANUAL_INGREDIENT_ADD', [step('CURRENT', { manualIngredients: [lime, sugar] })],
    { currentIngredientsToAddManually: [lime, sugar], showLoadCellValue: true, loadCellValue })
  await openPublicRecipes(page)
  await injectCocktailProgress(page, withScale(87), { openDialog: true })
  const scale = progressDialog(page).locator('[data-test="cocktail-progress-scale"]')
  await expect(scale).toContainText('87 g')
  await expect(scale).toContainText('of 120 g')
  await expect(scale.getByRole('progressbar', { name: 'Scale' })).toHaveAttribute('aria-valuenow', '0.725')
  await expect(scale).not.toContainText('too much')

  await injectCocktailProgress(page, withScale(125))
  await expect(scale).toContainText('5 g too much')
  await expect(scale.getByRole('progressbar', { name: 'Scale' })).toHaveAttribute('aria-valuenow', '1')
})

test('buttons that call the server show a spinner and lock conflicting actions', async ({ page }) => {
  const lime = ingredient('Lime juice', 40)
  await openPublicRecipes(page)
  await injectCocktailProgress(page, simulated('MANUAL_INGREDIENT_ADD', [step('CURRENT', { manualIngredients: [lime] })],
    { currentIngredientsToAddManually: [lime], showLoadCellValue: true }), { openDialog: true })
  const dialog = progressDialog(page)
  const tare = dialog.locator('.q-btn').filter({ hasText: 'Tare' })
  const cont = dialog.locator('.q-btn').filter({ hasText: 'Continue' })
  const cancel = dialog.locator('.q-btn').filter({ hasText: 'Cancel' })
  for (const [button, method, path, locked] of [
    [tare, 'PUT', '/api/cocktail/tare', null],
    [cont, 'POST', '/api/cocktail/continueproduction', cancel],
    [cancel, 'DELETE', '/api/cocktail/', cont]
  ]) {
    let release, answered
    const released = new Promise(resolve => { release = resolve })
    const fulfilled = new Promise(resolve => { answered = resolve })
    await page.route('**' + path, async route => {
      if (route.request().method() !== method) {
        return route.fallback()
      }
      await released
      await route.fulfill({ status: 200, body: '' })
      answered()
    })
    await button.click()
    await expect(button.locator('.q-spinner')).toBeVisible()
    if (locked) {
      await expect(locked).toBeDisabled()
    }
    release()
    // unroute only after the held request was answered, otherwise it is handled twice
    await fulfilled
    await page.unroute('**' + path)
    await expect(button.locator('.q-spinner')).toHaveCount(0)
  }
})

test('the order button loads while ordering and explains a machine that is still finishing', async ({ page, api }) => {
  const setup = await setupOrderableRecipe(api, 19)
  try {
    let release
    const released = new Promise(resolve => { release = resolve })
    // the backend answers like during its 5 s cleanup after a production
    await page.route(url => url.pathname === `/api/cocktail/${setup.recipeId}`, async route => {
      if (route.request().method() !== 'PUT') {
        return route.fallback()
      }
      await released
      await route.fulfill({
        status: 400, contentType: 'application/json', body: JSON.stringify({ message: 'A cocktail is already being fabricated!' })
      })
    })
    await page.goto(`/recipe/${setup.recipeId}`)
    await page.getByRole('button', { name: 'Make cocktail' }).click()
    const dialog = orderDialog(page)
    const order = dialog.locator('button.bg-positive').first()
    await order.click()
    await expect(order.locator('.q-spinner')).toBeVisible()
    await expect(dialog.locator('.disabled.no-pointer-events').first()).toBeVisible()
    release()
    await expect(notification(page, 'The previous cocktail is still finishing. Please try again in a few seconds.')).toBeVisible()
    await expect(notification(page, 'already being fabricated')).toHaveCount(0)
    await expect(order.locator('.q-spinner')).toHaveCount(0)
    await expect(dialog.locator('.disabled.no-pointer-events')).toHaveCount(0)
  } finally {
    await setup.cleanup()
  }
})

/** Production page of the simple view (kiosk). */
test.describe('simple view progress page', () => {
  test.use({ viewport: { width: 800, height: 480 } })

  const lime = ingredient('Lime juice', 30)
  const syrup = ingredient('Sugar syrup', 20, 'g')
  const sour = (states, state = 'RUNNING', extra = {}) => simulated(state, [
    step(states[0], { type: 'WRITTEN_INSTRUCTION', message: 'Put ice into the glass' }),
    step(states[1], { automaticIngredients: [ingredient('Vodka', 40)] }),
    step(states[2], { manualIngredients: [lime, syrup] })
  ], extra)
  const addByHand = loadCellValue => sour(['DONE', 'DONE', 'CURRENT'], 'MANUAL_INGREDIENT_ADD',
    { currentIngredientsToAddManually: [lime, syrup], showLoadCellValue: true, loadCellValue })

  async function openWith (page, progress) {
    await page.goto('/simple/orderprogress')
    await injectCocktailProgress(page, progress)
    return page.getByRole('main')
  }

  test('lists the steps and shows the current one with the scale', async ({ page }) => {
    const main = await openWith(page, sour(['DONE', 'CURRENT', 'UPCOMING']))
    const rows = main.locator('[data-step-index]')
    await expect(rows).toHaveCount(3)
    await expect(rows.nth(1)).toHaveClass(/bg-sv-cocktailprogress/)
    await expect(main).toContainText('Added automatically')
    await expect(main.getByRole('button', { name: 'Continue' })).toHaveCount(0)

    await injectCocktailProgress(page, addByHand(32))
    await expect(rows.nth(2)).toHaveClass(/bg-warning/)
    const scale = main.locator('[data-test="simple-progress-scale"]')
    await expect(scale).toContainText('32 g')
    await expect(scale).toContainText('of 50 g')
    await expect(scale.getByRole('progressbar', { name: 'Scale' })).toHaveAttribute('aria-valuenow', '0.64')
    await injectCocktailProgress(page, addByHand(61))
    await expect(scale).toContainText('11 g too much')
  })

  test('continue and cancel show a spinner and lock each other', async ({ page }) => {
    const main = await openWith(page, addByHand(0))
    const cont = main.locator('.q-btn').filter({ hasText: 'Continue' })
    const cancel = main.locator('.q-btn').filter({ hasText: 'Cancel order' })
    for (const [button, method, path, locked] of [
      [cont, 'POST', '/api/cocktail/continueproduction', cancel],
      [cancel, 'DELETE', '/api/cocktail/', cont]
    ]) {
      let release, answered
      const released = new Promise(resolve => { release = resolve })
      const fulfilled = new Promise(resolve => { answered = resolve })
      await page.route('**' + path, async route => {
        if (route.request().method() !== method) {
          return route.fallback()
        }
        await released
        await route.fulfill({ status: 200, body: '' })
        answered()
      })
      await button.click()
      await expect(button.locator('.q-spinner')).toBeVisible()
      await expect(locked).toBeDisabled()
      release()
      // unroute only after the held request was answered, otherwise it is handled twice
      await fulfilled
      await page.unroute('**' + path)
      await expect(button.locator('.q-spinner')).toHaveCount(0)
    }
  })

  test('a single step stands alone, a long list keeps the current step in view', async ({ page }) => {
    const main = await openWith(page, simulated('RUNNING', [step('CURRENT', { automaticIngredients: [ingredient('Rum', 40)] })]))
    await expect(main).toContainText('40 ml Rum')
    await expect(main.locator('[data-step-index]')).toHaveCount(0)

    const steps = Array.from({ length: 12 }, (_, index) =>
      step(index < 9 ? 'DONE' : index === 9 ? 'CURRENT' : 'UPCOMING', { automaticIngredients: [ingredient('Juice ' + index)] }))
    await injectCocktailProgress(page, simulated('RUNNING', steps))
    await expect(main.locator('[data-step-index="9"]')).toBeInViewport({ ratio: 1 })
    await expect(main.locator('[data-step-index="0"]')).not.toBeInViewport()
  })

  test('keeps the result after the backend removed the progress until the user leaves', async ({ page }) => {
    const main = await openWith(page, sour(['DONE', 'DONE', 'DONE'], 'FINISHED', { progress: 100 }))
    await expect(main).toContainText('Cocktail is ready')
    await injectCocktailProgress(page, null)
    await expect(main).toContainText('Cocktail is ready')
    await expect(main.getByRole('heading', { name: 'Simulated Sour' })).toBeVisible()

    await main.getByRole('button', { name: 'Back' }).click()
    await expect(page).toHaveURL(/\/simple\/recipe$/)
    await page.goto('/simple/orderprogress')
    await expect(page.getByRole('heading', { name: 'No cocktail is being prepared currently!' })).toBeVisible()
  })
})
