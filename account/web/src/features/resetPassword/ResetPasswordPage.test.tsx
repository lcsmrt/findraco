import {
  clientHandler,
  resetPasswordHandler,
  sessionHandler,
  validateResetTokenHandler,
} from "@/api/services/account.handlers";
import { recordRequests } from "@/test/recordRequests";
import { renderWithProviders } from "@/test/renderWithProviders";
import { server } from "@/test/server";
import { screen } from "@testing-library/react";
import userEvent from "@testing-library/user-event";
import { describe, expect, it } from "vitest";
import { ResetPasswordPage } from "./ResetPasswordPage";

describe("ResetPasswordPage", () => {
  it("ends with return to the app", async () => {
    const user = userEvent.setup();
    server.use(clientHandler(), sessionHandler(), validateResetTokenHandler(true), resetPasswordHandler());
    const requests = recordRequests();
    renderWithProviders(<ResetPasswordPage />, "/reset-password?token=the-token&client_id=daruma");

    await user.type(await screen.findByLabelText("New password"), "a brand new password");
    await user.type(screen.getByLabelText("Confirm the new password"), "a brand new password");
    await user.click(screen.getByRole("button", { name: "Change password" }));

    expect(await screen.findByRole("heading", { name: "Password changed" })).toBeTruthy();
    const back = screen.getByRole("link", { name: "Return to Daruma" });
    expect(back.getAttribute("href")).toBe("https://daruma.lcsmrt.com/");
    const sent = requests.find((request) => request.url.endsWith("/reset-password"));
    expect(await sent?.json()).toEqual({ token: "the-token", password: "a brand new password" });
  });

  it("sends an expired link to ask for a new one", async () => {
    server.use(validateResetTokenHandler(false));
    renderWithProviders(<ResetPasswordPage />, "/reset-password?token=old");

    const askAgain = await screen.findByRole("link", { name: "Ask for a new link" });
    expect(askAgain.getAttribute("href")).toBe("/forgot-password");
  });
});
