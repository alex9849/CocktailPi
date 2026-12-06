import { test, expect, uid, notification } from './helpers.js'

/** Recipe cards in the list are links to the recipe detail page. */
function recipeCard (page, name) {
  return page.getByRole('main').getByRole('link').filter({ has: page.getByText(name, { exact: true }) })
}

async function searchRecipes (page, query) {
  const search = page.getByRole('main').getByRole('textbox', { name: 'Search' })
  await search.fill(query)
  await search.press('Enter')
}

test('search recipes by name and open the detail page', async ({ page }) => {
  await page.goto('/recipe/public')
  await expect(recipeCard(page, '20th Century')).toBeVisible()

  await searchRecipes(page, 'Mojito')
  await expect(recipeCard(page, 'Mojito')).toBeVisible()
  await expect(recipeCard(page, '20th Century')).toHaveCount(0)
  // every remaining card matches the search
  const cardTexts = await page.getByRole('main').locator('a[href^="/recipe/"]:not([href="/recipe/add"])').allInnerTexts()
  expect(cardTexts.length).toBeGreaterThan(0)
  for (const text of cardTexts) {
    expect(text).toMatch(/mojito/i)
  }

  await recipeCard(page, 'Mojito').click()
  await expect(page).toHaveURL(/\/recipe\/\d+$/)
  await expect(page.getByRole('main').getByText('Mojito', { exact: true }).filter({ visible: true }).first()).toBeVisible()
  await expect(page.getByRole('button', { name: 'Make cocktail' })).toBeVisible()
  await expect(page.getByText('Ingredients').filter({ visible: true }).first()).toBeVisible()
})

test('the old address of "My recipes" opens the recipe page with the own-recipes filter', async ({ page }) => {
  await page.goto('/recipe/own')
  await expect(page).toHaveURL(/\/recipe\/public\?onlyOwn=true$/)
  await page.getByRole('main').getByText('Expert-search').click()
  await expect(page.getByRole('main').getByRole('switch', { name: 'Only my recipes' })).toBeChecked()
})

test('create, edit and delete a recipe via the UI', async ({ page, api }) => {
  const suffix = uid()
  const ingredientName = `E2E Syrup ${suffix}`
  const ingredientId = await api.createIngredient(ingredientName)
  const recipeName = `E2E Recipe ${suffix}`
  const renamed = `E2E Renamed ${suffix}`

  try {
    // --- create
    await page.goto('/recipe/public')
    await page.getByRole('link', { name: 'Create recipe' }).click()
    await expect(page.getByRole('heading', { name: 'Add Recipe' })).toBeVisible()
    await page.getByRole('textbox', { name: 'Name' }).fill(recipeName)
    await page.getByRole('textbox', { name: 'Description' }).fill('Made by Playwright')

    // the "+" button in the header of the production step list
    await page.getByRole('main').locator('.q-item').filter({ hasText: 'Production-Steps' })
      .getByRole('button').click()
    const dialog = page.getByRole('dialog').filter({ hasText: 'Add Production-Step' })
    await expect(dialog).toBeVisible()
    await dialog.getByRole('combobox', { name: 'Ingredient' }).fill(suffix)
    await page.getByRole('option', { name: ingredientName }).click()
    await dialog.getByRole('spinbutton', { name: /Amount/ }).fill('120')
    await dialog.getByRole('button', { name: 'Save' }).click()
    await expect(dialog).toBeHidden()
    await expect(page.getByRole('main').getByText(`120 ml ${ingredientName}`)).toBeVisible()

    await page.getByRole('button', { name: 'Add', exact: true }).click()
    await expect(notification(page, 'Recipe created successfully')).toBeVisible()
    await expect(page).toHaveURL(/\/recipe\/\d+$/)
    await expect(page.getByRole('main').getByText(recipeName, { exact: true }).filter({ visible: true }).first()).toBeVisible()
    await expect(page.getByRole('main').getByText(ingredientName).filter({ visible: true }).first()).toBeVisible()

    // it shows up in the recipe list
    await page.goto('/recipe/public')
    await searchRecipes(page, suffix)
    await expect(recipeCard(page, recipeName)).toBeVisible()
    await recipeCard(page, recipeName).click()

    // --- edit
    await page.getByRole('link', { name: 'Edit' }).click()
    await expect(page.getByRole('heading', { name: 'Edit Recipe' })).toBeVisible()
    await expect(page.getByRole('textbox', { name: 'Name' })).toHaveValue(recipeName)
    await page.getByRole('textbox', { name: 'Name' }).fill(renamed)
    await page.getByRole('button', { name: 'Update' }).click()
    await expect(notification(page, 'Recipe updated successfully')).toBeVisible()
    await expect(page.getByRole('main').getByText(renamed, { exact: true }).filter({ visible: true }).first()).toBeVisible()

    // --- delete (in the overflow menu)
    await page.getByRole('button', { name: 'More actions' }).click()
    await page.locator('.q-menu').getByText('Delete', { exact: true }).click()
    const confirm = page.getByRole('dialog').filter({ hasText: 'Are you sure, that you want to delete this recipe?' })
    await confirm.getByRole('button', { name: 'Delete' }).click()
    await expect(notification(page, 'Recipe deleted successfully')).toBeVisible()
    await expect(page).toHaveURL(/\/recipe\/public$/)
    await searchRecipes(page, suffix)
    await expect(page.getByText('No recipes found')).toBeVisible()
  } finally {
    const leftovers = await api.get(`/api/recipe/?searchName=${suffix}`)
    for (const recipe of leftovers.body.content) {
      await api.delete(`/api/recipe/${recipe.id}`)
    }
    await api.delete(`/api/ingredient/${ingredientId}`)
  }
})
