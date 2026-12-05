import { test, expect, uid, notification } from './helpers.js'

test('create an ingredient in the admin UI, add it to the bar and remove it again', async ({ page, api }) => {
  const name = `E2E Rum ${uid()}`
  try {
    // --- create the ingredient
    await page.goto('/admin/ingredient')
    await page.getByRole('button', { name: 'Create ingredient' }).click()
    const dialog = page.getByRole('dialog').filter({ hasText: 'Create ingredient' })
    await expect(dialog).toBeVisible()
    await expect(dialog.getByRole('combobox', { name: 'Ingredient Access' })).toBeVisible()
    await expect(dialog.getByText('Unrestricted', { exact: true })).toBeVisible()
    await dialog.getByRole('textbox', { name: 'Name' }).fill(name)
    await dialog.getByRole('spinbutton', { name: 'Alcohol content' }).fill('40')
    await dialog.getByRole('spinbutton', { name: 'Bottle size' }).fill('700')
    await dialog.getByRole('button', { name: 'Save' }).click()
    await expect(notification(page, 'Ingredient created successfully')).toBeVisible()
    await expect(dialog).toBeHidden()

    // it is listed in the ingredient table
    const ingredientTable = page.locator('[data-test="ingredients-table"]')
    await ingredientTable.getByPlaceholder('Search').fill(name)
    await expect(ingredientTable.getByRole('row').filter({ hasText: name })).toContainText('Unrestricted')

    // --- add it to the bar
    await page.getByRole('complementary').getByRole('link', { name: 'Bar' }).click()
    await expect(page.getByRole('heading', { name: 'Ingredients owned' })).toBeVisible()
    await page.getByRole('button', { name: 'Add ingredient' }).click()
    const addDialog = page.getByRole('dialog').filter({ hasText: 'Add Ingredient' })
    await addDialog.getByRole('combobox', { name: 'Ingredient' }).fill(name)
    await page.getByRole('option', { name }).click()
    await addDialog.getByRole('button', { name: 'Save' }).click()
    await expect(notification(page, 'Ingredient added successfully')).toBeVisible()

    const barRow = page.getByRole('main').getByRole('row').filter({ hasText: name })
    await expect(barRow).toBeVisible()
    await expect(barRow).toContainText('40%')

    // --- remove it from the bar
    await barRow.getByRole('button').click()
    await expect(notification(page, 'Ingredient removed successfully')).toBeVisible()
    await expect(barRow).toHaveCount(0)
    const inBar = await api.get('/api/ingredient/?inBar=true')
    expect(inBar.body.map(i => i.name)).not.toContain(name)
  } finally {
    const found = await api.get(`/api/ingredient/?autocomplete=${encodeURIComponent(name)}`)
    for (const ingredient of found.body) {
      await api.delete(`/api/ingredient/${ingredient.id}`)
    }
  }
})
