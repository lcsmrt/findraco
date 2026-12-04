import { screen } from "@testing-library/react";
import userEvent from "@testing-library/user-event";
import { Route, Routes, useLocation } from "react-router-dom";
import { describe, expect, it } from "vitest";
import { sessionHandlers } from "@/api/services/session.handlers";
import { AuthProvider } from "@/app/providers/AuthProvider";
import { PATHS } from "@/app/routing/paths";
import { copy } from "@/copy/pt-BR";
import { recordRequests } from "@/test/recordRequests";
import { renderWithProviders } from "@/test/renderWithProviders";
import { server } from "@/test/server";
import { LoginPage } from "./LoginPage";

function LocationProbe() {
  return <output data-testid="location">{useLocation().pathname}</output>;
}

function renderApp() {
  return renderWithProviders(
    <AuthProvider>
      <LocationProbe />
      <Routes>
        <Route path={PATHS.login} element={<LoginPage />} />
        <Route path={PATHS.character} element={<output>character</output>} />
      </Routes>
    </AuthProvider>,
    { route: PATHS.login },
  );
}

async function fillAndSubmit(password: string) {
  const user = userEvent.setup();
  await user.type(screen.getByLabelText(copy.login.email), "lucas@example.com");
  await user.type(screen.getByLabelText(copy.login.password), password);
  await user.click(screen.getByRole("button", { name: copy.login.submit }));
}

describe("LoginPage", () => {
  it("signs in through the Daruma session and opens the character", async () => {
    server.use(sessionHandlers.login("token-1"));
    const requests = recordRequests();
    renderApp();

    await fillAndSubmit("segredo");

    await screen.findByText("character");
    expect(screen.getByTestId("location").textContent).toBe(PATHS.character);
    const login = requests.find((request) => request.url.endsWith("/api/account/session/daruma/login"));
    expect(await login?.json()).toEqual({ email: "lucas@example.com", password: "segredo" });
  });

  it("shows the wrong-password copy and stays on the sign-in", async () => {
    server.use(
      sessionHandlers.loginRefused(401, {
        type: "urn:findraco:problem:invalid-credentials",
        status: 401,
        detail: "Invalid e-mail or password.",
      }),
    );
    renderApp();

    await fillAndSubmit("errada");

    expect((await screen.findByRole("alert")).textContent).toBe(copy.login.errors.invalidCredentials);
    expect(screen.getByTestId("location").textContent).toBe(PATHS.login);
  });
});
