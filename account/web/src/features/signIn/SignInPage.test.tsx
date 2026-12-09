import { server } from "@/test/server";
import { recordRequests } from "@/test/recordRequests";
import { renderWithProviders } from "@/test/renderWithProviders";
import {
  CSRF_TOKEN,
  clientHandler,
  sessionHandler,
  signInFailsHandler,
  signInHandler,
} from "@/api/services/account.handlers";
import { screen } from "@testing-library/react";
import userEvent from "@testing-library/user-event";
import { describe, expect, it } from "vitest";
import { SignInPage } from "./SignInPage";

const NEXT = "http://localhost/oauth2/authorize?client_id=daruma&state=s";

async function signIn(email = "ana@example.com", password = "my password") {
  const user = userEvent.setup();
  await user.type(screen.getByLabelText("E-mail"), email);
  await user.type(screen.getByLabelText("Password"), password);
  await user.click(screen.getByRole("button", { name: "Sign in" }));
}

describe("SignInPage", () => {
  it("names the calling app", async () => {
    server.use(clientHandler(), sessionHandler(), signInHandler({ next: NEXT }));
    const requests = recordRequests();
    renderWithProviders(<SignInPage />, "/sign-in?client_id=daruma");

    expect(await screen.findByText("to continue to Daruma")).toBeTruthy();
    await signIn();

    // Signed in, the page returns to the app: on to the authorization request it was on.
    const back = await screen.findByRole("link", { name: "Return to Daruma" });
    expect(back.getAttribute("href")).toBe(NEXT);
    const sent = requests.find((request) => request.url.endsWith("/sign-in"));
    expect(sent?.headers.get("X-CSRF-TOKEN")).toBe(CSRF_TOKEN);
    expect(await sent?.json()).toEqual({ email: "ana@example.com", password: "my password" });
  });

  it("shows the same message for any wrong credentials", async () => {
    server.use(sessionHandler(), signInFailsHandler("invalid-credentials"));
    renderWithProviders(<SignInPage />, "/sign-in");

    await signIn();

    expect((await screen.findByRole("alert")).textContent).toBe("Wrong e-mail or password.");
    expect(screen.getByRole("heading", { name: "Sign in" })).toBeTruthy();
  });

  it("goes to the account page when no app asked", async () => {
    server.use(sessionHandler(), signInHandler({ next: null }));
    renderWithProviders(<SignInPage />, "/sign-in");

    await signIn();

    expect((await screen.findByLabelText("navigated to")).textContent).toBe("/");
  });

  it("keeps naming the app on the way to creating an account", async () => {
    server.use(clientHandler());
    renderWithProviders(<SignInPage />, "/sign-in?client_id=daruma");

    const createAccount = await screen.findByRole("link", { name: "Create an account" });
    expect(createAccount.getAttribute("href")).toBe("/sign-up?client_id=daruma");
  });
});
