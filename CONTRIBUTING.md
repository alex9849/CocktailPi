# Contributing to CocktailPi

## Workflow

1. **Branch off `master`** for every change: `feature/<topic>`, `fix/<topic>` or `chore/<topic>`.
2. **Open a pull request into `master`.** The [CI workflow](.github/workflows/ci.yml) runs automatically:
   - builds frontend and backend,
   - runs all backend unit and integration tests,
   - lints the frontend,
   - runs the end-to-end tests (Playwright) against the built application.
3. **Merge** once CI is green. `master` should always be releasable.
4. **Release** from time to time: create a GitHub release with a new tag (e.g. `2.2.0`).
   The [release workflow](.github/workflows/maven-deploy.yml) builds the release, attaches `server.jar`,
   `wait-for-app.tar` and `update_linux_delta.sh` to it and pushes the Docker image. Installations pick up
   the new version through the in-app updater or the installer.

Documentation changes (`docs/`) are deployed to https://cocktailpi.org when they reach `master`.

## Running the tests locally

| What | Command |
|---|---|
| Backend tests | `mvn -pl backend test` |
| Full build incl. tests (like CI) | `mvn install -P prod` |
| Frontend lint | `cd frontend && npm run lint` |
| End-to-end tests | build first (`mvn install -P prod -DskipTests`), then `cd e2e && npm ci && npx playwright test` |

Backend tests that need the application context (`@IntegrationTest`) start the app with a fresh SQLite database
in `backend/target/` and mocked GPIOs — no Raspberry Pi needed.

When you add a REST endpoint, add it to the permission specification in
`backend/src/test/java/net/alex9849/cocktailpi/endpoints/EndpointPermissionTest.java` (the test fails otherwise).
