import { createHash, randomBytes, randomUUID } from "node:crypto";
import { expect, type APIRequestContext, type Browser, type BrowserContext, type Page } from "@playwright/test";

export const ACCOUNT = "https://account.apps.test";
export const FINDRACO = "https://findraco.apps.test";
export const DARUMA = "https://daruma.apps.test";

export type App = "findraco" | "daruma";

export const ORIGIN: Record<App, string> = { findraco: FINDRACO, daruma: DARUMA };

export const PASSWORD = "e2e password 1";

export type User = { name: string; email: string; password: string };

/** Another browser (another device): its own cookies, the suite's TLS and language settings. */
export function newContext(browser: Browser): Promise<BrowserContext> {
  return browser.newContext({ ignoreHTTPSErrors: true, locale: "en-US" });
}

/** A user no other test touches. */
export function newUser(): User {
  return { name: "E2E User", email: `e2e-${randomUUID()}@example.com`, password: PASSWORD };
}

/** Creates the account at the account's sign-up page; the browser ends signed in at the account. */
export async function signUp(page: Page, user: User): Promise<void> {
  await page.goto(`${ACCOUNT}/sign-up`);
  await page.getByLabel("Name", { exact: true }).fill(user.name);
  await page.getByLabel("E-mail", { exact: true }).fill(user.email);
  await page.getByLabel("Password", { exact: true }).fill(user.password);
  await page.getByRole("button", { name: "Create account" }).click();
  await expect(page.getByRole("heading", { name: "Your account", exact: true })).toBeVisible();
}

/** Fills the account's sign-in form the browser is on. */
export async function fillSignIn(page: Page, user: User): Promise<void> {
  await expect(page.getByRole("heading", { name: "Sign in", exact: true })).toBeVisible();
  await page.getByLabel("E-mail", { exact: true }).fill(user.email);
  await page.getByLabel("Password", { exact: true }).fill(user.password);
  await page.getByRole("button", { name: "Sign in" }).click();
}

/** The page is the account's sign-in form. */
export async function expectAccountSignIn(page: Page): Promise<void> {
  await expect(page).toHaveURL(new RegExp(`^${ACCOUNT}/sign-in`));
  await expect(page.getByRole("heading", { name: "Sign in", exact: true })).toBeVisible();
}

/** The status of the app's session probe for this browser: 200 signed in, 401 not. */
export async function sessionStatus(request: APIRequestContext, app: App): Promise<number> {
  return (await request.get(`${ORIGIN[app]}/api/${app}/session`)).status();
}

/** Waits until the app's session of this browser has ended (a back-channel logout or a refused refresh). */
export async function expectSignedOut(context: BrowserContext, app: App): Promise<void> {
  await expect.poll(() => sessionStatus(context.request, app), { timeout: 20_000 }).toBe(401);
}

/** Opens the app with the account session live: the browser comes back signed in, no form shown. */
export async function openSignedIn(page: Page, app: App, path = app === "daruma" ? "/semana" : "/overview") {
  await page.goto(`${ORIGIN[app]}${path}`);
  // The web loads, finds no app session, goes through the account and comes back to the same address.
  await expect.poll(() => sessionStatus(page.context().request, app), { timeout: 20_000 }).toBe(200);
  await expect(page).toHaveURL(new RegExp(`^${ORIGIN[app]}${path}(\\?.*)?$`));
  await page.waitForLoadState("networkidle");
}

/** The connector's access token for Daruma's MCP endpoint, approved at the account by the signed-in user. */
export async function connectClaudeToDaruma(page: Page): Promise<string> {
  const verifier = randomBytes(32).toString("base64url");
  const challenge = createHash("sha256").update(verifier).digest("base64url");
  const clientId = "https://claude.test/client.json";
  const redirectUri = "https://claude.test/callback";
  const resource = `${DARUMA}/mcp`;
  const authorize = new URL(`${ACCOUNT}/oauth2/authorize`);
  authorize.search = new URLSearchParams({
    response_type: "code",
    client_id: clientId,
    redirect_uri: redirectUri,
    scope: "daruma.read daruma.write",
    resource,
    state: "e2e",
    code_challenge: challenge,
    code_challenge_method: "S256",
  }).toString();

  await page.goto(authorize.toString());
  await page.getByRole("button", { name: "Allow" }).click();
  await page.waitForURL(/^https:\/\/claude\.test\/callback\?/);
  const code = new URL(page.url()).searchParams.get("code");
  expect(code).toBeTruthy();

  const token = await page.request.post(`${ACCOUNT}/oauth2/token`, {
    form: {
      grant_type: "authorization_code",
      code: code ?? "",
      redirect_uri: redirectUri,
      client_id: clientId,
      code_verifier: verifier,
      resource,
    },
  });
  expect(token.status()).toBe(200);
  return (await token.json()).access_token as string;
}

/** Calls a Daruma tool over MCP's Streamable HTTP as Claude does: initialize, then tools/call. */
export async function callDarumaTool(request: APIRequestContext, token: string, tool: string): Promise<unknown> {
  const headers = {
    Authorization: `Bearer ${token}`,
    Accept: "application/json, text/event-stream",
    "Content-Type": "application/json",
  };
  const initialize = await request.post(`${DARUMA}/mcp`, {
    headers,
    data: {
      jsonrpc: "2.0",
      id: 1,
      method: "initialize",
      params: { protocolVersion: "2025-06-18", capabilities: {}, clientInfo: { name: "e2e", version: "1" } },
    },
  });
  expect(initialize.status()).toBe(200);
  const session = initialize.headers()["mcp-session-id"];
  const withSession = session ? { ...headers, "Mcp-Session-Id": session } : headers;
  await request.post(`${DARUMA}/mcp`, {
    headers: withSession,
    data: { jsonrpc: "2.0", method: "notifications/initialized" },
  });
  const call = await request.post(`${DARUMA}/mcp`, {
    headers: withSession,
    data: { jsonrpc: "2.0", id: 2, method: "tools/call", params: { name: tool, arguments: {} } },
  });
  expect(call.status()).toBe(200);
  const text = await call.text();
  const data = text.split("\n").find((line) => line.startsWith("data:"));
  return JSON.parse(data ? data.slice(5) : text);
}
