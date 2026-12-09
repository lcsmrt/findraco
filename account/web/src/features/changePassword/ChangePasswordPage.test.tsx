import {
  aUser,
  changePasswordFailsHandler,
  changePasswordHandler,
  clientHandler,
  sessionHandler,
} from "@/api/services/account.handlers";
import { recordRequests } from "@/test/recordRequests";
import { renderWithProviders } from "@/test/renderWithProviders";
import { server } from "@/test/server";
import { screen } from "@testing-library/react";
import userEvent from "@testing-library/user-event";
import { describe, expect, it } from "vitest";
import { ChangePasswordPage } from "./ChangePasswordPage";

async function fillAndSubmit(current = "old password") {
  const user = userEvent.setup();
  await user.type(await screen.findByLabelText("Current password"), current);
  await user.type(screen.getByLabelText("New password"), "a brand new password");
  await user.type(screen.getByLabelText("Confirm the new password"), "a brand new password");
  await user.click(screen.getByRole("button", { name: "Change password" }));
  return user;
}

describe("ChangePasswordPage", () => {
  it("warns that claude disconnects before confirming", async () => {
    server.use(clientHandler(), sessionHandler(aUser), changePasswordHandler());
    const requests = recordRequests();
    renderWithProviders(<ChangePasswordPage />, "/password?client_id=daruma");

    const user = await fillAndSubmit();

    // The warning comes first, and nothing has changed yet.
    expect((await screen.findByRole("alert")).textContent).toContain("disconnects Claude's connectors");
    expect(requests.some((request) => request.url.endsWith("/password"))).toBe(false);

    await user.click(screen.getByRole("button", { name: "Change password and disconnect" }));

    expect(await screen.findByRole("heading", { name: "Password changed" })).toBeTruthy();
    expect(screen.getByRole("link", { name: "Return to Daruma" }).getAttribute("href")).toBe(
      "https://daruma.lcsmrt.com/",
    );
    const sent = requests.find((request) => request.url.endsWith("/password"));
    expect(await sent?.json()).toEqual({ currentPassword: "old password", newPassword: "a brand new password" });
  });

  it("goes back to the form without changing anything", async () => {
    server.use(sessionHandler(aUser));
    const requests = recordRequests();
    renderWithProviders(<ChangePasswordPage />, "/password");

    const user = await fillAndSubmit();
    await user.click(await screen.findByRole("button", { name: "Go back" }));

    expect(screen.getByLabelText("Current password")).toBeTruthy();
    expect(requests.some((request) => request.url.endsWith("/password"))).toBe(false);
  });

  it("says when the current password is wrong", async () => {
    server.use(sessionHandler(aUser), changePasswordFailsHandler());
    renderWithProviders(<ChangePasswordPage />, "/password");

    const user = await fillAndSubmit("not it");
    await user.click(await screen.findByRole("button", { name: "Change password and disconnect" }));

    expect(await screen.findByText("The current password is not right.")).toBeTruthy();
  });

  it("asks a signed-out visitor to sign in first, then come back", async () => {
    server.use(clientHandler(), sessionHandler(null));
    renderWithProviders(<ChangePasswordPage />, "/password?client_id=daruma");

    expect((await screen.findByLabelText("navigated to")).textContent).toBe(
      "/sign-in?client_id=daruma&continue=%2Fpassword%3Fclient_id%3Ddaruma",
    );
  });
});
