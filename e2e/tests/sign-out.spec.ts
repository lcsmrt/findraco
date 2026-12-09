import { expect, test } from "@playwright/test";
import {
  ACCOUNT,
  DARUMA,
  expectAccountSignIn,
  expectSignedOut,
  fillSignIn,
  newContext,
  newUser,
  openSignedIn,
  signUp,
} from "./support/apps";

test("password change signs the apps out", async ({ page, browser }) => {
  const user = newUser();
  await signUp(page, user);
  await openSignedIn(page, "findraco");
  await openSignedIn(page, "daruma");

  // Another device changes the password.
  const device = await newContext(browser);
  const other = await device.newPage();
  await other.goto(`${ACCOUNT}/sign-in`);
  await fillSignIn(other, user);
  await expect(other.getByRole("heading", { name: "Your account", exact: true })).toBeVisible();
  await other.goto(`${ACCOUNT}/password`);
  await other.getByLabel("Current password", { exact: true }).fill(user.password);
  await other.getByLabel("New password", { exact: true }).fill("e2e password 2");
  await other.getByLabel("Confirm the new password", { exact: true }).fill("e2e password 2");
  await other.getByRole("button", { name: "Change password" }).click();
  await other.getByRole("button", { name: "Change password and disconnect" }).click();
  await expect(other.getByRole("heading", { name: "Password changed", exact: true })).toBeVisible();
  await device.close();

  await expectSignedOut(page.context(), "daruma");
  await expectSignedOut(page.context(), "findraco");
  await page.goto(`${DARUMA}/semana`);
  await expectAccountSignIn(page);
});

test("account sign-out ends both apps", async ({ page }) => {
  await signUp(page, newUser());
  await openSignedIn(page, "findraco");
  await openSignedIn(page, "daruma");

  await page.goto(`${ACCOUNT}/`);
  await page.getByRole("button", { name: "Sign out" }).click();
  await expect(page.getByRole("heading", { name: "You are signed out", exact: true })).toBeVisible();

  await expectSignedOut(page.context(), "findraco");
  await expectSignedOut(page.context(), "daruma");
});

test("app sign-out signs out of everything", async ({ page }) => {
  await signUp(page, newUser());
  await openSignedIn(page, "findraco");
  await openSignedIn(page, "daruma", "/conta");

  await page.getByRole("button", { name: "Sair" }).click();

  await expect(page).toHaveURL(new RegExp(`^${ACCOUNT}/signed-out`));
  await expect(page.getByRole("heading", { name: "You are signed out", exact: true })).toBeVisible();
  await expectSignedOut(page.context(), "daruma");
  await expectSignedOut(page.context(), "findraco");
  await page.goto(`${ACCOUNT}/`);
  await expectAccountSignIn(page);
});
