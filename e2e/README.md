# CocktailPi end-to-end tests

Browser tests (Playwright, Chromium) against the real application: the built backend jar serves the SPA and the
REST API, GPIO is mocked (`isRaspberryPi=false`), so pumps "run" in software.

## Run locally

```sh
# 1. build the jar (frontend + backend) once, or whenever the app changed
cd .. && mvn -B -q install -P prod -DskipTests && cd e2e

# 2. install and run
npm ci
npx playwright install --with-deps chromium   # first time only
npx playwright test
```

Playwright starts `../backend/target/server.jar` on port 8085 with a fresh SQLite database (`e2e-data.db`, deleted
before every start) and stops it afterwards. Locally an already running server on port 8085 is reused (on CI never);
start it from this folder with the `webServer.command` of `playwright.config.js` to iterate faster.

Useful options:

```sh
npx playwright test tests/order.spec.js      # one file
npx playwright test --headed                 # watch the browser
npx playwright test --ui                     # interactive mode
npx playwright show-report                   # HTML report of the last run (playwright-report/)
```

Failed tests keep a trace, a screenshot and an `error-context.md` in `test-results/`
(`npx playwright show-trace test-results/<test>/trace.zip`).

## Notes

- All tests share one backend and database, so they run serially (`workers: 1`). Tests create their own data with
  a random suffix and clean it up; system wide settings (UI language) are restored.
- Logged-in tests get the JWT via `POST /api/auth/login` and put it into `localStorage` before the app boots
  (see `tests/helpers.js`); the login form itself is covered by `auth.spec.js` and `users.spec.js`.
- Default login: `admin` / `123456`.
