import { screen } from "@testing-library/react";
import { describe, expect, it } from "vitest";
import { getCsrfToken } from "@/api/clients/csrfToken";
import { ACCOUNT_URL, sessionHandlers } from "@/api/services/session.handlers";
import { renderWithProviders } from "@/test/renderWithProviders";
import { server } from "@/test/server";
import { AuthProvider } from "./AuthProvider";
import { useAuth } from "./useAuth";

function SessionProbe() {
  const { status, accountUrl } = useAuth();
  return <output>{`${status} ${accountUrl ?? "-"}`}</output>;
}

function renderSession() {
  return renderWithProviders(
    <AuthProvider>
      <SessionProbe />
    </AuthProvider>,
  );
}

describe("AuthProvider", () => {
  it("opens the session the account signed the browser in to, with its CSRF token and the account's origin", async () => {
    server.use(sessionHandlers.session("csrf-7"));

    renderSession();

    await screen.findByText(`authenticated ${ACCOUNT_URL}`);
    expect(getCsrfToken()).toBe("csrf-7");
  });

  it("is anonymous when the browser has no session", async () => {
    server.use(sessionHandlers.noSession());

    renderSession();

    await screen.findByText("anonymous -");
    expect(getCsrfToken()).toBeNull();
  });

  it("is unreachable when the API cannot be reached", async () => {
    server.use(sessionHandlers.unreachable());

    renderSession();

    await screen.findByText("unreachable -");
  });
});
