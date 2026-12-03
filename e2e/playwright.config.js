import { defineConfig, devices } from '@playwright/test'

// E2E_PORT allows several checkouts (e.g. git worktrees) to run the suite at the same time.
const PORT = Number(process.env.E2E_PORT ?? 8085)
const BASE_URL = `http://localhost:${PORT}`

export default defineConfig({
  testDir: './tests',
  // One backend with one SQLite database is shared by all tests -> run them one after another.
  fullyParallel: false,
  workers: 1,
  forbidOnly: !!process.env.CI,
  retries: process.env.CI ? 1 : 0,
  timeout: 60_000,
  expect: { timeout: 10_000 },
  reporter: [['list'], ['html', { open: 'never' }]],
  use: {
    baseURL: BASE_URL,
    viewport: { width: 1280, height: 900 },
    locale: 'en-US',
    trace: 'retain-on-failure',
    screenshot: 'only-on-failure',
    actionTimeout: 15_000,
    navigationTimeout: 30_000
  },
  projects: [
    { name: 'chromium', use: { ...devices['Desktop Chrome'], viewport: { width: 1280, height: 900 } } }
  ],
  webServer: {
    // Fresh database for every run. The CLI args override the values of the "prod" Maven profile
    // (port 80, isRaspberryPi=true) so that GPIO is mocked, no updater/demo mode is active and the WiFi
    // settings never touch the NetworkManager of the host.
    // Restarted after a backup restore (exit code 75), like systemd does on the Pi.
    command: `rm -f e2e-data.db* && while java -jar ../backend/target/server.jar --server.port=${PORT} ` +
      '--alex9849.app.isRaspberryPi=false --alex9849.app.demoMode=false --alex9849.app.disableUpdater=true ' +
      '--alex9849.app.wifi.enabled=false ' +
      '--spring.datasource.url=jdbc:sqlite:e2e-data.db; [ $? -eq 75 ]; do :; done',
    url: `${BASE_URL}/api/system/version`,
    timeout: 180_000,
    reuseExistingServer: !process.env.CI,
    stdout: 'ignore',
    stderr: 'pipe'
  }
})
