import { test, expect, uid } from './helpers.js'

// 7" touchscreen (800x480), German UI (longest button labels) - see https://github.com/alex9849/CocktailPi/issues/70
test.use({ viewport: { width: 800, height: 480 } })

test('filling level in the pump layout is readable on a 7" touchscreen', async ({ page, api }) => {
  const original = (await api.get('/api/system/settings/appearance')).body
  const german = (await api.get('/api/system/settings/appearance/language')).body.find(l => l.name === 'de')
  const suffix = uid()
  const ingredientId = await api.createIngredient(`E2E Layout ${suffix}`)
  const pumpId = await api.createDcPump(`E2E Layout Pump ${suffix}`, {
    pinNr: 19, ingredientId, fillingLevelInMl: 2000, timePerClInMs: 1000
  })
  const recipeId = await api.createRecipe(`E2E Layout ${suffix}`, ingredientId, 100)
  try {
    await api.expectOk('PUT', '/api/system/settings/appearance', { data: { ...original, language: german } })

    await page.goto(`/recipe/${recipeId}`)
    await page.getByRole('button', { name: 'Cocktail zubereiten' }).click()
    const dialog = page.getByRole('dialog').first()
    await dialog.getByText('Pumpen', { exact: true }).first().click()

    let found
    for (const candidate of await dialog.locator('input[type=number]').all()) {
      if ((await candidate.inputValue()) === '2000') {
        found = candidate
        break
      }
    }
    expect(found, 'filling level input of the test pump').toBeTruthy()
    await found.scrollIntoViewIfNeeded()
    const size = await found.evaluate(el => ({ client: el.clientWidth, scroll: el.scrollWidth }))
    // the whole value must fit into the visible input (it showed only "2" before)
    expect(size.client, `input is only ${size.client}px wide`).toBeGreaterThanOrEqual(40)
    expect(size.scroll).toBeLessThanOrEqual(size.client)
  } finally {
    await api.put('/api/system/settings/appearance', original)
    await api.delete(`/api/recipe/${recipeId}`)
    await api.delete(`/api/pump/${pumpId}`)
    await api.delete(`/api/ingredient/${ingredientId}`)
  }
})
