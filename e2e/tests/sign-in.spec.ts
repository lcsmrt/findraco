import { expect, test } from "@playwright/test";
import {
  ACCOUNT,
  DARUMA,
  FINDRACO,
  ORIGIN,
  expectAccountSignIn,
  fillSignIn,
  newContext,
  newUser,
  sessionStatus,
  signUp,
  type App,
} from "./support/apps";

const APPS: App[] = ["findraco", "daruma"];

test("no session redirects to the account", async ({ page }) => {
  const request = page.request;
  for (const app of APPS) {
    const origin = ORIGIN[app];
    expect((await request.get(`${origin}/api/${app}/session`)).status()).toBe(401);

    const signIn = await request.get(`${origin}/api/${app}/sign-in?return=%2Fsomewhere`, { maxRedirects: 0 });
    expect(signIn.status()).toBe(302);
    const authorize = new URL(signIn.headers()["location"]);
    expect(`${authorize.origin}${authorize.pathname}`).toBe(`${ACCOUNT}/oauth2/authorize`);
    expect(Object.fromEntries(authorize.searchParams)).toMatchObject({
      response_type: "code",
      client_id: app,
      redirect_uri: `${origin}/login/oauth2/code/account`,
      code_challenge_method: "S256",
    });
    expect(authorize.searchParams.get("code_challenge")).toMatch(/^[\w-]{43}$/);
    expect(authorize.searchParams.get("state")).toBeTruthy();
    expect(authorize.searchParams.get("nonce")).toBeTruthy();

    // The web, with no session, sends the browser through that route to the account's sign-in form.
    await page.goto(`${origin}/`);
    await expectAccountSignIn(page);
  }
});

test("sign-in returns to the starting page", async ({ page, browser }) => {
  const user = newUser();
  const setup = await newContext(browser);
  await signUp(await setup.newPage(), user);
  await setup.close();

  await page.goto(`${DARUMA}/semana`);
  await expectAccountSignIn(page);
  await expect(page.getByText("to continue to Daruma")).toBeVisible();
  await fillSignIn(page, user);

  await expect(page).toHaveURL(`${DARUMA}/semana`);
  await expect(page.getByRole("heading", { level: 1, name: "Agenda", exact: true })).toBeVisible();
  expect(await sessionStatus(page.context().request, "daruma")).toBe(200);
});

test("second app signs in silently", async ({ page }) => {
  const user = newUser();
  await signUp(page, user);
  // A fresh browser session at the account: the first app shows the form, the second one none. Wait for the account
  // page's own requests first, or one of them sets the session cookie again after it was cleared.
  await page.waitForLoadState("networkidle");
  await page.context().clearCookies({ domain: "account.apps.test" });

  await page.goto(`${FINDRACO}/overview`);
  await fillSignIn(page, user);
  await expect(page).toHaveURL(`${FINDRACO}/overview`);

  const visited: string[] = [];
  page.on("framenavigated", (frame) => {
    if (frame === page.mainFrame()) visited.push(frame.url());
  });
  await page.goto(`${DARUMA}/semana`);

  await expect(page).toHaveURL(`${DARUMA}/semana`);
  await expect(page.getByRole("heading", { level: 1, name: "Agenda", exact: true })).toBeVisible();
  expect(visited.filter((url) => url.startsWith(`${ACCOUNT}/sign-in`))).toEqual([]);
  expect(await sessionStatus(page.context().request, "daruma")).toBe(200);
});

test("cancelled sign-in opens no session", async ({ page }) => {
  await page.goto(`${DARUMA}/semana`);
  await expectAccountSignIn(page);

  // The user gives up: back to Daruma without signing in.
  await page.goBack();

  await expectAccountSignIn(page);
  expect(await sessionStatus(page.context().request, "daruma")).toBe(401);
  expect(await sessionStatus(page.context().request, "findraco")).toBe(401);
});
