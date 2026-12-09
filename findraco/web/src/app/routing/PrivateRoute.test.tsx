import { cleanup, fireEvent, screen } from "@testing-library/react";
import { Route, Routes } from "react-router-dom";
import { afterEach, beforeEach, describe, expect, it, vi } from "vitest";
import { setSignInNavigation } from "@/api/clients/findracoApi";
import type { AuthContextValue, AuthStatus } from "@/app/providers/useAuth";
import { renderWithProviders } from "@/test/renderWithProviders";
import { PrivateRoute } from "./PrivateRoute";

function authValue(status: AuthStatus, retry: () => void): AuthContextValue {
  return {
    user: null,
    setUser: vi.fn(),
    status,
    accountUrl: "https://account.example",
    signOut: vi.fn(),
    retry,
  };
}

function renderRoute(status: AuthStatus, retry = vi.fn()) {
  return renderWithProviders(
    <Routes>
      <Route element={<PrivateRoute />}>
        <Route path="/plans" element={<div>Private page</div>} />
      </Route>
    </Routes>,
    { route: "/plans?tab=members", auth: authValue(status, retry) },
  );
}

const navigate = vi.fn();

beforeEach(() => {
  setSignInNavigation(navigate);
});

afterEach(() => {
  cleanup();
  navigate.mockReset();
});

describe("PrivateRoute", () => {
  it("renders a full-page spinner and not the private page while loading", () => {
    renderRoute("loading");

    expect(screen.getByRole("status", { name: "Loading" })).toBeTruthy();
    expect(screen.queryByText("Private page")).toBeNull();
  });

  it("renders the unreachable message and retries from its button", () => {
    const retry = vi.fn();
    renderRoute("unreachable", retry);

    expect(screen.getByText("Can't reach findraco.")).toBeTruthy();
    expect(screen.queryByText("Private page")).toBeNull();
    fireEvent.click(screen.getByRole("button", { name: "Retry" }));
    expect(retry).toHaveBeenCalledTimes(1);
  });

  it("sends an anonymous user to sign in at the account, to come back to the path and query", () => {
    renderRoute("anonymous");

    expect(navigate).toHaveBeenCalledExactlyOnceWith("/api/findraco/sign-in?return=%2Fplans%3Ftab%3Dmembers");
    expect(screen.queryByText("Private page")).toBeNull();
  });

  it("renders the private page when authenticated", () => {
    renderRoute("authenticated");

    expect(screen.getByText("Private page")).toBeTruthy();
    expect(navigate).not.toHaveBeenCalled();
  });
});
