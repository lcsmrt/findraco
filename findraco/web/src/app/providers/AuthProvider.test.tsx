import { act, cleanup, screen, waitFor } from "@testing-library/react";
import { Route, Routes } from "react-router-dom";
import { afterEach, beforeEach, describe, expect, it, vi } from "vitest";
import { getCsrfToken, setCsrfToken } from "@/api/clients/csrfToken";
import { findracoApi, setSignInNavigation } from "@/api/clients/findracoApi";
import type { SessionResponse, User } from "@/api/dtos";
import { authHandlers } from "@/api/services/auth.handlers";
import { i18n } from "@/i18n/i18n";
import { PrivateRoute } from "@/app/routing/PrivateRoute";
import { recordRequests } from "@/test/recordRequests";
import { renderWithProviders } from "@/test/renderWithProviders";
import { server } from "@/test/server";
import { AuthProvider } from "./AuthProvider";
import { useAuth } from "./useAuth";

const PROFILE: User = {
  id: 1,
  name: "Ana Lima",
  email: "ana@example.com",
  timeZone: "America/Sao_Paulo",
  timeZoneMode: "AUTOMATIC",
  language: null,
};
const SESSION: SessionResponse = {
  csrfToken: "csrf-1",
  csrfHeader: "X-CSRF-TOKEN",
  accountUrl: "https://account.example",
};
const API_PATH = "/api/findraco";

let auth: ReturnType<typeof useAuth>;
const navigate = vi.fn();

function Probe() {
  auth = useAuth();
  return (
    <>
      <div data-testid="status">{auth.status}</div>
      <div data-testid="user">{auth.user?.name ?? ""}</div>
    </>
  );
}

// The session is rendered through AuthProvider, its only consumer: route guards and the probe read
// it from the context, which is how the app sees it.
function renderApp(route = "/plans?tab=members") {
  window.history.replaceState(null, "", route);
  return renderWithProviders(
    <AuthProvider>
      <Probe />
      <Routes>
        <Route path="/oauth/login" element={<div>Connector sign-in</div>} />
        <Route element={<PrivateRoute />}>
          <Route path="/plans" element={<div>Private page</div>} />
        </Route>
      </Routes>
    </AuthProvider>,
    { route },
  );
}

function status() {
  return screen.getByTestId("status").textContent;
}

function paths(requests: Request[]) {
  return requests.map((request) => `${request.method} ${new URL(request.url).pathname.replace(API_PATH, "")}`);
}

beforeEach(() => {
  localStorage.clear();
  setCsrfToken(null);
  setSignInNavigation(navigate);
});

afterEach(() => {
  cleanup();
  navigate.mockReset();
});

describe("AuthProvider start-up", () => {
  it("reads the session, keeps its CSRF token and loads the profile", async () => {
    server.use(authHandlers.session(SESSION), authHandlers.me(PROFILE));
    const requests = recordRequests();

    renderApp();

    await waitFor(() => expect(status()).toBe("authenticated"));
    expect(screen.getByTestId("user").textContent).toBe("Ana Lima");
    expect(screen.getByText("Private page")).toBeDefined();
    expect(paths(requests)).toEqual(["GET /session", "GET /user/me"]);
    expect(getCsrfToken()).toBe("csrf-1");
    expect(auth.accountUrl).toBe("https://account.example");
    expect(navigate).not.toHaveBeenCalled();
  });

  it("sends a browser with no session from a private page to sign in, to come back to it", async () => {
    server.use(authHandlers.noSession());

    renderApp("/plans?tab=members");

    await waitFor(() => expect(status()).toBe("anonymous"));
    expect(navigate).toHaveBeenCalledExactlyOnceWith("/api/findraco/sign-in?return=%2Fplans%3Ftab%3Dmembers");
    expect(screen.queryByText("Private page")).toBeNull();
  });

  it("leaves a public page alone when there is no session", async () => {
    server.use(authHandlers.noSession());

    renderApp("/oauth/login");

    await waitFor(() => expect(status()).toBe("anonymous"));
    expect(screen.getByText("Connector sign-in")).toBeDefined();
    expect(navigate).not.toHaveBeenCalled();
  });

  it("becomes unreachable when the API does not answer, and retry() reads the session again", async () => {
    server.use(authHandlers.sessionNetworkError());
    renderApp();
    await waitFor(() => expect(status()).toBe("unreachable"));
    expect(navigate).not.toHaveBeenCalled();

    server.use(authHandlers.session(SESSION), authHandlers.me(PROFILE));
    await act(async () => auth.retry());

    await waitFor(() => expect(status()).toBe("authenticated"));
  });

  it("removes what older versions kept in the browser", async () => {
    localStorage.setItem("accessToken", "old");
    localStorage.setItem("hasSession", "true");
    server.use(authHandlers.session(SESSION), authHandlers.me(PROFILE));

    renderApp();

    await waitFor(() => expect(status()).toBe("authenticated"));
    expect(localStorage.getItem("accessToken")).toBeNull();
    expect(localStorage.getItem("hasSession")).toBeNull();
  });

  it("applies the saved language", async () => {
    server.use(authHandlers.session(SESSION), authHandlers.me({ ...PROFILE, language: "pt-BR" }));

    renderApp();

    await waitFor(() => expect(status()).toBe("authenticated"));
    expect(i18n.language).toBe("pt-BR");
    await act(() => i18n.changeLanguage("en"));
  });
});

describe("AuthProvider session end", () => {
  it("sends the user to sign in again when a call finds the session gone", async () => {
    server.use(authHandlers.session(SESSION), authHandlers.me(PROFILE));
    renderApp("/plans?tab=members");
    await waitFor(() => expect(status()).toBe("authenticated"));

    server.use(authHandlers.meUnauthorized());
    await act(() => findracoApi.get("/user/me").catch(() => undefined));

    expect(navigate).toHaveBeenCalledExactlyOnceWith("/api/findraco/sign-in?return=%2Fplans%3Ftab%3Dmembers");
  });
});

describe("AuthProvider signOut", () => {
  it("clears what the session kept and posts the sign-out with the session's CSRF token", async () => {
    server.use(authHandlers.session(SESSION), authHandlers.me(PROFILE));
    renderApp();
    await waitFor(() => expect(status()).toBe("authenticated"));
    localStorage.setItem("activePlanId", "3");
    let posted: Record<string, FormDataEntryValue> | null = null;
    let action = "";
    function capture(event: SubmitEvent) {
      event.preventDefault();
      const form = event.target as HTMLFormElement;
      action = new URL(form.action).pathname;
      posted = Object.fromEntries(new FormData(form));
    }
    document.addEventListener("submit", capture);

    act(() => auth.signOut());

    document.removeEventListener("submit", capture);
    expect(action).toBe("/api/findraco/sign-out");
    expect(posted).toEqual({ _csrf: "csrf-1" });
    expect(localStorage.getItem("activePlanId")).toBeNull();
  });
});
