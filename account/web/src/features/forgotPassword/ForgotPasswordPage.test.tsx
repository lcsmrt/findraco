import { forgotPasswordHandler, sessionHandler } from "@/api/services/account.handlers";
import { recordRequests } from "@/test/recordRequests";
import { renderWithProviders } from "@/test/renderWithProviders";
import { server } from "@/test/server";
import { screen } from "@testing-library/react";
import userEvent from "@testing-library/user-event";
import { describe, expect, it } from "vitest";
import { ForgotPasswordPage } from "./ForgotPasswordPage";

describe("ForgotPasswordPage", () => {
  it("asks for the link in the page's language, naming the app the user came from", async () => {
    const user = userEvent.setup();
    server.use(sessionHandler(), forgotPasswordHandler());
    const requests = recordRequests();
    renderWithProviders(<ForgotPasswordPage />, "/forgot-password?client_id=daruma");

    await user.type(screen.getByLabelText("E-mail"), "ana@example.com");
    await user.click(screen.getByRole("button", { name: "Send link" }));

    expect(await screen.findByRole("heading", { name: "Check your e-mail" })).toBeTruthy();
    const sent = requests.find((request) => request.url.endsWith("/forgot-password"));
    expect(await sent?.json()).toEqual({ email: "ana@example.com", language: "en", clientId: "daruma" });
  });
});
