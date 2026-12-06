import { test, expect, uid } from './helpers.js'

test('the STOMP websocket connects after login and pushes live updates', async ({ page, api }) => {
  // SockJS endpoint /websocket -> ws://host/websocket/<server>/<session>/websocket
  const socketPromise = page.waitForEvent('websocket', ws => new URL(ws.url()).pathname.startsWith('/websocket/'))
  await page.goto('/admin/pump')
  const socket = await socketPromise
  // STOMP CONNECTED frame (wrapped in a SockJS array frame)
  await socket.waitForEvent('framereceived', { predicate: f => String(f.payload).includes('CONNECTED'), timeout: 15_000 })
  await expect(page.getByRole('main').getByRole('button', { name: 'Pumps', exact: true, pressed: true })).toBeVisible()
  // no "Connection lost" banner
  await expect(page.getByText('Connection lost!')).toHaveCount(0)

  // A pump created through the REST API appears on the open page without reload, pushed via /user/topic/pump/layout
  const name = `E2E WS Pump ${uid()}`
  const layoutPush = socket.waitForEvent('framereceived', {
    predicate: f => String(f.payload).includes('/user/topic/pump/layout') && String(f.payload).includes(name),
    timeout: 15_000
  })
  const pumpId = await api.createDcPump(name, { pinNr: 24 })
  try {
    await layoutPush
    await expect(page.getByRole('main').getByText(name)).toBeVisible()
  } finally {
    await api.delete(`/api/pump/${pumpId}`)
  }
  await expect(page.getByRole('main').getByText(name)).toHaveCount(0)
  expect(socket.isClosed()).toBe(false)
})
