import { fireEvent, screen } from "@testing-library/react";
import { http, HttpResponse } from "msw";
import { useEffect } from "react";
import { Route, Routes } from "react-router-dom";
import { afterEach, beforeEach, describe, expect, it, vi } from "vitest";
import { darumaApi, setSignInNavigation } from "@/api/clients/darumaApi";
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

function renderGuarded(auth: AuthContextValue) {
  return renderWithProviders(
    <Routes>
      <Route element={<RequireSession />}>
        <Route path={PATHS.week} element={<DataScreen />} />
      </Route>
    </Routes>,
    { auth, route: `${PATHS.week}?dia=2` },
  );
}

function session(status: AuthContextValue["status"], retry = vi.fn()): AuthContextValue {
  return { status, accountUrl: "https://account.example", signOut: () => {}, retry };
}

const navigate = vi.fn();

beforeEach(() => {
  setSignInNavigation(navigate);
});

afterEach(() => {
  navigate.mockReset();
});

describe("RequireSession", () => {
  it("sends an anonymous visitor to sign in at the account, to come back to the page, without requesting data", async () => {
    const requests = recordRequests();

    renderGuarded(session("anonymous"));

    await vi.waitFor(() =>
      expect(navigate).toHaveBeenCalledExactlyOnceWith("/api/daruma/sign-in?return=%2Fsemana%3Fdia%3D2"),
    );
    expect(screen.queryByText("data screen")).toBeNull();
    expect(requests).toHaveLength(0);
  });

  it("lets a signed-in visitor reach the screen, which then requests its data", async () => {
    server.use(http.get("*/daruma/character", () => HttpResponse.json({})));
    const requests = recordRequests();

    renderGuarded(session("authenticated"));

    await screen.findByText("data screen");
    await vi.waitFor(() => expect(requests).toHaveLength(1));
    expect(navigate).not.toHaveBeenCalled();
  });

  it("offers a retry when the API could not be reached", () => {
    const retry = vi.fn();
    renderGuarded(session("unreachable", retry));

    fireEvent.click(screen.getByRole("button", { name: "Tentar de novo" }));

    expect(retry).toHaveBeenCalledTimes(1);
    expect(screen.queryByText("data screen")).toBeNull();
  });
});
