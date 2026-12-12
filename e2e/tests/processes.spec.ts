import { expect, test } from "@playwright/test";
import {
  ACCOUNT,
  DARUMA,
  FINDRACO,
  callDarumaTool,
  connectClaudeToDaruma,
  expectAccountSignIn,
  fillSignIn,
  newContext,
  newUser,
  openSignedIn,
  sessionStatus,
  signUp,
} from "./support/apps";
import { stack } from "./support/stack";

test("three apps answer on their own hosts", async ({ page }) => {
  const request = page.request;
  expect(stack.running()).toEqual(
    expect.arrayContaining(["account-api", "account-web", "findraco-api", "findraco-web", "daruma-api", "daruma-web"]),
  );

  const discovery = await request.get(`${ACCOUNT}/.well-known/openid-configuration`);
  expect(discovery.status()).toBe(200);
  expect((await discovery.json()).issuer).toBe(ACCOUNT);

  for (const [origin, app] of [
    [FINDRACO, "findraco"],
    [DARUMA, "daruma"],
  ] as const) {
    expect((await request.get(`${origin}/`)).status()).toBe(200);
    expect((await request.get(`${origin}/api/${app}/session`)).status()).toBe(401);
    const metadata = await request.get(`${origin}/.well-known/oauth-protected-resource/mcp`);
    expect(metadata.status()).toBe(200);
    expect((await metadata.json()).authorization_servers).toEqual([ACCOUNT]);
  }
  // Each host serves its own API only.
  expect((await request.get(`${FINDRACO}/api/daruma/session`)).status()).toBe(404);
  expect((await request.get(`${DARUMA}/api/findraco/session`)).status()).toBe(404);
});

test("daruma serves with findraco stopped", async ({ page }) => {
  await signUp(page, newUser());
  await openSignedIn(page, "daruma");
  const token = await connectClaudeToDaruma(page);

  stack.stop("findraco-api");
  try {
    await page.goto(`${DARUMA}/semana`);
    await expect(page.getByRole("heading", { level: 1, name: "Agenda", exact: true })).toBeVisible();
    expect(await sessionStatus(page.context().request, "daruma")).toBe(200);

    const week = (await callDarumaTool(page.request, token, "ver_semana")) as { result?: { isError?: boolean } };
    expect(week.result?.isError ?? false).toBe(false);
    expect(stack.running()).not.toContain("findraco-api");
  } finally {
    stack.start("findraco-api");
  }
});

test("account signs in to daruma with findraco stopped", async ({ page, browser }) => {
  const user = newUser();
  const setup = await newContext(browser);
  await signUp(await setup.newPage(), user);
  await setup.close();

  stack.stop("findraco-api");
  try {
    await page.goto(`${DARUMA}/semana`);
    await expectAccountSignIn(page);
    await fillSignIn(page, user);

    await expect(page).toHaveURL(`${DARUMA}/semana`);
    await expect(page.getByRole("heading", { level: 1, name: "Agenda", exact: true })).toBeVisible();
  } finally {
    stack.start("findraco-api");
  }
});

test("account down keeps sessions and explains sign-in", async ({ page, browser }) => {
  await signUp(page, newUser());
  await openSignedIn(page, "daruma");

  stack.stop("account-api");
  try {
    // The app's health probe of the account is cached for 10 seconds.
    await page.waitForTimeout(11_000);

    await page.goto(`${DARUMA}/semana`);
    await expect(page.getByRole("heading", { level: 1, name: "Agenda", exact: true })).toBeVisible();
    expect(await sessionStatus(page.context().request, "daruma")).toBe(200);

    const stranger = await newContext(browser);
    const other = await stranger.newPage();
    await other.goto(`${DARUMA}/semana`);
    await expect(other).toHaveURL(new RegExp(`^${DARUMA}/api/daruma/sign-in`));
    await expect(other.getByRole("heading", { name: "Account unavailable", exact: true })).toBeVisible();
    await stranger.close();
  } finally {
    stack.start("account-api");
  }
});
