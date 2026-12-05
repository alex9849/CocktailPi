import { test, expect, uid, Api, Role, loginViaForm, notification, orderDialog } from './helpers.js'

const PASSWORD = 'secret123'
const order = { amountOrderedInMl: 30, ingredientGroupReplacements: [], customisations: { boost: 100, additionalIngredients: [] } }

async function tier (api, name) {
  await api.post('/api/ingredientaccess/', { name })
  return (await api.get('/api/ingredientaccess/')).body.find(t => t.name === name).id
}

async function assignedUser (api, username, role, ingredientAccessId) {
  return Api.idOf(await api.post('/api/user/', { username, password: PASSWORD, adminLevel: role, accountNonLocked: true, ingredientAccessId }))
}

async function recipeIds (client, suffix, management = false) {
  const res = await client.get(`/api/recipe/?searchName=${suffix}&forManagement=${management}`)
  return res.body.content.map(r => r.id).sort((a, b) => a - b)
}

const sorted = (...ids) => ids.sort((a, b) => a - b)

test.use({ loginAs: null })

async function login (page, username) {
  await page.goto('/login')
  await expect(page.getByLabel('Username')).toBeVisible()
  await loginViaForm(page, { username, password: PASSWORD })
  await expect(page).toHaveURL(/\/dashboard$/)
  await expect(page.getByRole('banner')).toContainText(username)
}

test('ingredient access: hierarchy, admin consumption, group selection and event menu intersection', async ({ api, request }) => {
  test.setTimeout(90_000)
  const suffix = uid()
  const users = [], recipes = [], ingredients = [], tiers = []
  let collection
  const initialOrder = (await api.get('/api/ingredientaccess/')).body.map(t => t.id)
  try {
    const low = await tier(api, `Low ${suffix}`); tiers.push(low)
    const high = await tier(api, `High ${suffix}`); tiers.push(high)
    const username = `policy${suffix}`
    const adminName = `adm${suffix}`
    users.push(await assignedUser(api, username, Role.USER, low))
    users.push(await assignedUser(api, adminName, Role.ADMIN, low))
    const user = await Api.login(request, { username, password: PASSWORD })
    const restrictedAdmin = await Api.login(request, { username: adminName, password: PASSWORD })
    const group = Api.idOf(await api.multipart('POST', '/api/ingredient/', 'ingredient', { type: 'group', name: `Group ${suffix}` }))
    ingredients.push(group)
    const allowed = await api.createIngredient(`Low ${suffix}`, { parentGroupId: group, ingredientAccessId: low }); ingredients.push(allowed)
    const restricted = await api.createIngredient(`High ${suffix}`, { parentGroupId: group, ingredientAccessId: high }); ingredients.push(restricted)
    const free = await api.createIngredient(`Free ${suffix}`); ingredients.push(free)
    const a = await api.createRecipe(`Allowed ${suffix}`, allowed); recipes.push(a)
    const r = await api.createRecipe(`Restricted ${suffix}`, restricted); recipes.push(r)
    const g = await api.createRecipe(`Group ${suffix}`, group); recipes.push(g)
    const f = await api.createRecipe(`Free ${suffix}`, free); recipes.push(f)

    expect(await recipeIds(user, suffix)).toEqual(sorted(a, g, f))
    expect(await recipeIds(restrictedAdmin, suffix)).toEqual(sorted(a, g, f))
    expect(await recipeIds(restrictedAdmin, suffix, true)).toEqual(sorted(a, r, g, f))
    expect((await restrictedAdmin.get(`/api/recipe/${r}?forManagement=true`)).status).toBe(200)
    expect((await restrictedAdmin.send('PUT', `/api/cocktail/${r}`, { data: order })).status).toBe(403)
    expect((await user.send('GET', `/api/recipe/${r}?forManagement=true`)).status).toBe(404)

    await api.put(`/api/ingredient/${allowed}/bar`)
    await api.put(`/api/ingredient/${restricted}/bar`)
    const feasibility = (await user.put(`/api/cocktail/${g}/feasibility`, order)).body
    expect(feasibility.ingredientGroupReplacements[0].selectedReplacement.id).toBe(allowed)
    const forbidden = { ...order, ingredientGroupReplacements: [{ ingredientGroupId: group, replacementId: restricted }] }
    expect((await user.send('PUT', `/api/cocktail/${g}/feasibility`, { data: forbidden })).status).toBe(403)
    expect((await user.put(`/api/cocktail/${g}/feasibility`, { ...order, ingredientGroupReplacements: [{ ingredientGroupId: group, replacementId: allowed }] })).body.ingredientGroupReplacements[0].selectedReplacement.id).toBe(allowed)

    await api.put(`/api/ingredientaccess/${high}`, { name: `Renamed ${suffix}` })
    expect((await api.get('/api/ingredientaccess/')).body.find(t => t.id === high).name).toBe(`Renamed ${suffix}`)
    expect((await api.send('PUT', '/api/ingredientaccess/order', { data: [low, low, ...initialOrder] })).status).toBe(400)
    await api.put('/api/ingredientaccess/order', [low, high, ...initialOrder])
    expect(await recipeIds(user, suffix)).toEqual(sorted(a, r, g, f))
    await api.put('/api/ingredientaccess/order', [high, low, ...initialOrder])
    expect(await recipeIds(user, suffix)).toEqual(sorted(a, g, f))
    expect((await api.send('PUT', '/api/ingredientaccess/0', { data: { name: 'Changed' } })).status).toBe(400)
    expect((await api.send('DELETE', '/api/ingredientaccess/0', { data: {} })).status).toBe(400)
    expect((await api.send('DELETE', `/api/ingredientaccess/${low}`, { data: { users: high, ingredients: low } })).status).toBe(400)
    expect((await user.get('/api/user/current')).body.ingredientAccessId).toBe(low)

    collection = Api.idOf(await api.post('/api/collection/', { name: `Event ${suffix}`, description: 'Policy test', completed: false }))
    await api.post(`/api/collection/${collection}/add`, a)
    await api.post(`/api/collection/${collection}/add`, r)
    await api.put('/api/system/settings/eventmode', collection)
    expect(await recipeIds(user, suffix)).toEqual([a])
    expect(await recipeIds(restrictedAdmin, suffix)).toEqual(sorted(a, g, f))
    expect((await user.send('GET', `/api/recipe/${f}`)).status).toBe(404)
    expect((await user.send('PUT', `/api/cocktail/${r}`, { data: order })).status).toBe(403)
  } finally {
    if (collection) {
      await api.send('PUT', '/api/system/settings/eventmode', { data: 'null', headers: { ...api.headers, 'Content-Type': 'application/json' } })
      await api.delete(`/api/collection/${collection}`)
    }
    for (const id of users) await api.delete(`/api/user/${id}`)
    for (const id of recipes) await api.delete(`/api/recipe/${id}`)
    for (const id of ingredients.reverse()) await api.delete(`/api/ingredient/${id}`)
    for (const id of tiers) await api.send('DELETE', `/api/ingredientaccess/${id}`, { data: { users: 0, ingredients: 0 } })
  }
})

test('ingredient access: a saved order cannot bypass a later restriction', async ({ page, api, request }) => {
  test.setTimeout(90_000)
  const suffix = uid()
  const username = `repeat${suffix}`
  const recipeName = `Repeat ${suffix}`
  let low, high, userId, ingredientId, pumpId, recipeId
  try {
    low = await tier(api, `Repeat low ${suffix}`)
    high = await tier(api, `Repeat high ${suffix}`)
    userId = await assignedUser(api, username, Role.USER, 0)
    const user = await Api.login(request, { username, password: PASSWORD })
    ingredientId = await api.createIngredient(`Repeat ${suffix}`, { ingredientAccessId: high })
    pumpId = await api.createDcPump(`Repeat ${suffix}`, { pinNr: 20, ingredientId, fillingLevelInMl: 2000, timePerClInMs: 1000 })
    recipeId = await api.createRecipe(recipeName, ingredientId)
    await expect.poll(async () => (await user.send('PUT', `/api/cocktail/${recipeId}`, { data: order })).status, { timeout: 15_000 }).toBe(202)
    let historyEntry
    await expect.poll(async () => {
      historyEntry = (await user.get('/api/cocktail/history')).body.content.find(e => e.recipeName === recipeName)
      return historyEntry?.state
    }, { timeout: 15_000 }).toBe('FINISHED')
    await api.put(`/api/user/${userId}`, { updatePassword: false, userDto: { username, password: PASSWORD, adminLevel: Role.USER, accountNonLocked: true, ingredientAccessId: low } })
    expect((await user.get('/api/user/current')).body.ingredientAccessId).toBe(low)
    expect((await user.send('PUT', `/api/cocktail/${recipeId}/feasibility`, { data: order })).status).toBe(403)
    await login(page, username)
    await page.goto('/history')
    const entry = page.getByRole('listitem').filter({ hasText: recipeName })
    await expect(entry).toBeVisible()
    await entry.getByRole('button', { name: 'Repeat' }).click()
    await expect(notification(page, 'This order is no longer available.')).toBeVisible()
    await expect(orderDialog(page)).toHaveCount(0)
  } finally {
    if (pumpId) {
      await api.send('PUT', '/api/pump/stop')
      await api.delete('/api/cocktail/')
    }
    if (userId) await api.delete(`/api/user/${userId}`)
    if (recipeId) await api.delete(`/api/recipe/${recipeId}`)
    if (pumpId) await api.delete(`/api/pump/${pumpId}`)
    if (ingredientId) await api.delete(`/api/ingredient/${ingredientId}`)
    for (const id of [low, high].filter(Boolean)) await api.send('DELETE', `/api/ingredientaccess/${id}`, { data: { users: 0, ingredients: 0 } })
  }
})
