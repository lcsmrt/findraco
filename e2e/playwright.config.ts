import { defineConfig, devices } from "@playwright/test";

/**
 * The cross-app flows, against the whole system (stack/compose.yml): account, findraco and Daruma on their own hosts
 * behind TLS, in Chromium and WebKit. The browsers run in the stack's playwright container and the tests here connect
 * to them, so every host name resolves on the stack's network. global-setup.ts starts the stack (E2E_REUSE_STACK=1
 * keeps a running one) and global-teardown.ts stops it (E2E_KEEP_STACK=1 leaves it up).
 *
 * The tests stop and start containers, so they run one at a time. A `-g` that selects nothing fails the run.
 */
export default defineConfig({
  testDir: "./tests",
  fullyParallel: false,
  workers: 1,
  retries: 0,
  timeout: 90_000,
  expect: { timeout: 15_000 },
  forbidOnly: !!process.env.CI,
  reporter: "list",
  globalSetup: "./global-setup.ts",
  globalTeardown: "./global-teardown.ts",
  use: {
    connectOptions: { wsEndpoint: process.env.E2E_BROWSER_SERVER ?? "ws://127.0.0.1:3333/" },
    // The stack's certificate comes from its own throwaway CA.
    ignoreHTTPSErrors: true,
    locale: "en-US",
    trace: "retain-on-failure",
  },
  projects: [
    { name: "chromium", use: { ...devices["Desktop Chrome"] } },
    { name: "webkit", use: { ...devices["iPhone 15"], browserName: "webkit" } },
  ],
});
