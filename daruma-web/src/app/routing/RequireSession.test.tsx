import { screen } from "@testing-library/react";
import { http, HttpResponse } from "msw";
import { useEffect } from "react";
import { Route, Routes, useLocation } from "react-router-dom";
import { describe, expect, it, vi } from "vitest";
import { darumaApi } from "@/api/clients/darumaApi";
import { recordRequests } from "@/test/recordRequests";
import { renderWithProviders } from "@/test/renderWithProviders";
import { server } from "@/test/server";
import type { AuthContextValue } from "../providers/useAuth";
import { PATHS } from "./paths";
import { RequireSession } from "./RequireSession";

// A screen that asks for data the moment it mounts: it shows whether the guard let it mount.
function DataScreen() {
  useEffect(() => {
    darumaApi.get("/daruma/character").catch(() => {});
  }, []);
  return <output>data screen</output>;
}

function LoginScreen() {
  return <output>{`login at ${useLocation().pathname}`}</output>;
}

function renderGuarded(auth: AuthContextValue) {
  return renderWithProviders(
    <Routes>
      <Route path={PATHS.login} element={<LoginScreen />} />
      <Route element={<RequireSession />}>
        <Route path={PATHS.character} element={<DataScreen />} />
      </Route>
    </Routes>,
    { auth, route: PATHS.character },
  );
}

function session(status: AuthContextValue["status"]): AuthContextValue {
  return { status, signIn: () => {}, signOut: async () => {}, retry: () => {} };
}

describe("RequireSession", () => {
  it("sends an anonymous visitor to sign-in without requesting data", async () => {
    const requests = recordRequests();

    renderGuarded(session("anonymous"));

    await screen.findByText(`login at ${PATHS.login}`);
    expect(screen.queryByText("data screen")).toBeNull();
    expect(requests).toHaveLength(0);
  });

  it("lets a signed-in visitor reach the screen, which then requests its data", async () => {
    server.use(http.get("*/daruma/character", () => HttpResponse.json({})));
    const requests = recordRequests();

    renderGuarded(session("authenticated"));

    await screen.findByText("data screen");
    await vi.waitFor(() => expect(requests).toHaveLength(1));
  });
});
