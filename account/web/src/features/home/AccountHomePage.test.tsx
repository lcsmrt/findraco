import { aUser, sessionHandler, signOutHandler } from "@/api/services/account.handlers";
import { recordRequests } from "@/test/recordRequests";
import { renderWithProviders } from "@/test/renderWithProviders";
import { server } from "@/test/server";
import { screen } from "@testing-library/react";
import userEvent from "@testing-library/user-event";
import { describe, expect, it } from "vitest";
import { AccountHomePage } from "./AccountHomePage";

describe("AccountHomePage", () => {
  it("signs out of everything on this device and shows the signed-out page", async () => {
    const user = userEvent.setup();
    server.use(sessionHandler(aUser), signOutHandler());
    const requests = recordRequests();
    renderWithProviders(<AccountHomePage />, "/");

    await user.click(await screen.findByRole("button", { name: "Sign out" }));

    expect((await screen.findByLabelText("navigated to")).textContent).toBe("/signed-out");
    expect(requests.some((request) => request.method === "POST" && request.url.endsWith("/sign-out"))).toBe(true);
  });

  it("asks a signed-out visitor to sign in", async () => {
    server.use(sessionHandler(null));
    renderWithProviders(<AccountHomePage />, "/");

    expect((await screen.findByLabelText("navigated to")).textContent).toBe("/sign-in?continue=%2F");
  });
});
