import { http, HttpResponse } from "msw";
import { afterEach, beforeEach, describe, expect, it, vi } from "vitest";
import { recordRequests } from "@/test/recordRequests";
import { server } from "@/test/server";
import { setCsrfToken } from "./csrfToken";
import { darumaApi, goToSignIn, setSignInNavigation, signInUrl } from "./darumaApi";
import { SessionExpiredError } from "./sessionExpiredError";

const UNAUTHENTICATED = { type: "urn:daruma:problem:unauthenticated", status: 401 };

const navigate = vi.fn();

beforeEach(() => {
  setSignInNavigation(navigate);
  window.history.replaceState(null, "", "/semana?dia=3#noite");
  server.use(
    http.get("*/api/daruma/ping", () => HttpResponse.json({ ok: true })),
    http.post("*/api/daruma/ping", () => HttpResponse.json({ ok: true })),
    http.get("*/api/daruma/expired", () => HttpResponse.json(UNAUTHENTICATED, { status: 401 })),
    http.get("*/api/daruma/session", () => HttpResponse.json(UNAUTHENTICATED, { status: 401 })),
    http.get("*/api/daruma/broken", () => HttpResponse.json({ status: 500 }, { status: 500 })),
  );
});

afterEach(() => {
  navigate.mockReset();
});

describe("darumaApi requests", () => {
  it("goes to the API on this origin with the device time zone and no bearer token (DARUMA-02 AC 4)", async () => {
    const requests = recordRequests();

    await darumaApi.get("/daruma/ping");

    expect(requests.map((request) => new URL(request.url))).toMatchObject([
      { origin: window.location.origin, pathname: "/api/daruma/ping" },
    ]);
    expect(requests[0].headers.get("Time-Zone")).toBe(Intl.DateTimeFormat().resolvedOptions().timeZone);
    expect(requests[0].headers.get("Authorization")).toBeNull();
  });

  it("sends the session's CSRF token on a state change and never on a read", async () => {
    const requests = recordRequests();
    setCsrfToken("csrf-1");

    await darumaApi.get("/daruma/ping");
    await darumaApi.post("/daruma/ping", {});

    expect(requests.map((request) => [request.method, request.headers.get("X-CSRF-TOKEN")])).toEqual([
      ["GET", null],
      ["POST", "csrf-1"],
    ]);
  });
});

describe("darumaApi without a session", () => {
  it("sends the browser to sign in with the current page and rejects with a session-expired error", async () => {
    await expect(darumaApi.get("/daruma/expired")).rejects.toBeInstanceOf(SessionExpiredError);

    expect(navigate).toHaveBeenCalledExactlyOnceWith("/api/daruma/sign-in?return=%2Fsemana%3Fdia%3D3%23noite");
  });

  it("leaves the session probe's 401 to its caller", async () => {
    await expect(darumaApi.get("/daruma/session")).rejects.toMatchObject({ response: { status: 401 } });

    expect(navigate).not.toHaveBeenCalled();
  });

  it("passes any other failure through untouched (DARUMA-02 AC 6)", async () => {
    await expect(darumaApi.get("/daruma/broken")).rejects.toMatchObject({ response: { status: 500 } });
    await expect(
      darumaApi.get("/daruma/ping", { adapter: () => Promise.reject(new Error("offline")) }),
    ).rejects.toThrow("offline");

    expect(navigate).not.toHaveBeenCalled();
  });
});

describe("signInUrl", () => {
  it("names the page to come back to as a relative path", () => {
    expect(signInUrl("/treino?x=1")).toBe("/api/daruma/sign-in?return=%2Ftreino%3Fx%3D1");
  });

  it("goToSignIn sends the browser there from the current page", () => {
    window.history.replaceState(null, "", "/ficha");

    goToSignIn();

    expect(navigate).toHaveBeenCalledExactlyOnceWith("/api/daruma/sign-in?return=%2Fficha");
  });
});
