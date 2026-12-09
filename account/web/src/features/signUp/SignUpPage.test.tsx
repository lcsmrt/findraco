import { clientHandler, sessionHandler, signUpHandler } from "@/api/services/account.handlers";
import { server } from "@/test/server";
import { renderWithProviders } from "@/test/renderWithProviders";
import { screen } from "@testing-library/react";
import userEvent from "@testing-library/user-event";
import { describe, expect, it } from "vitest";
import { SignUpPage } from "./SignUpPage";

describe("SignUpPage", () => {
  it("names the calling app and returns to it once the account exists", async () => {
    const user = userEvent.setup();
    server.use(clientHandler(), sessionHandler(), signUpHandler({ next: null }));
    renderWithProviders(<SignUpPage />, "/sign-up?client_id=daruma");

    expect(await screen.findByText("to continue to Daruma")).toBeTruthy();
    await user.type(screen.getByLabelText("Name"), "Ana");
    await user.type(screen.getByLabelText("E-mail"), "ana@example.com");
    await user.type(screen.getByLabelText("Password"), "a good password");
    await user.click(screen.getByRole("button", { name: "Create account" }));

    // No authorization request was pending: back to the app's home.
    const back = await screen.findByRole("link", { name: "Return to Daruma" });
    expect(back.getAttribute("href")).toBe("https://daruma.lcsmrt.com/");
  });
});
