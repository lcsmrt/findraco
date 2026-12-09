import { http, HttpResponse } from "msw";
import { afterEach, beforeEach, describe, expect, it, vi } from "vitest";
import { recordRequests } from "@/test/recordRequests";
import { server } from "@/test/server";
import { setCsrfToken } from "./csrfToken";
import { findracoApi, goToSignIn, setSignInNavigation, signInUrl } from "./findracoApi";
import { SessionExpiredError } from "./sessionExpiredError";

const API_PATH = "/api/findraco";
const UNAUTHENTICATED = { type: "urn:findraco:problem:unauthenticated", status: 401 };

const navigate = vi.fn();

function routes() {
  return [
    http.get(`*${API_PATH}/plan`, () => HttpResponse.json([])),
    http.post(`*${API_PATH}/plan`, () => HttpResponse.json({ id: 1 }, { status: 201 })),
    http.get(`*${API_PATH}/user/me`, () => HttpResponse.json(UNAUTHENTICATED, { status: 401 })),
    http.get(`*${API_PATH}/session`, () => HttpResponse.json(UNAUTHENTICATED, { status: 401 })),
    http.get(`*${API_PATH}/broken`, () => HttpResponse.json({ status: 500 }, { status: 500 })),
  ];
}

beforeEach(() => {
  setSignInNavigation(navigate);
  window.history.replaceState(null, "", "/transactions?plan=3#new");
  server.use(...routes());
});

afterEach(() => {
  setCsrfToken(null);
  navigate.mockReset();
});

describe("findracoApi requests", () => {
  it("goes to the API on this origin with the device's zone", async () => {
    const requests = recordRequests();

    await findracoApi.get("/plan");

    const zone = Intl.DateTimeFormat().resolvedOptions().timeZone;
    expect(requests.map((request) => new URL(request.url))).toMatchObject([
      { origin: window.location.origin, pathname: `${API_PATH}/plan` },
    ]);
    expect(requests[0].headers.get("Time-Zone")).toBe(zone);
    expect(requests[0].headers.get("Authorization")).toBeNull();
  });

  it("sends the session's CSRF token on a state change and never on a read", async () => {
    const requests = recordRequests();
    setCsrfToken("csrf-1");

    await findracoApi.get("/plan");
    await findracoApi.post("/plan", { name: "Trips" });

    expect(requests.map((request) => [request.method, request.headers.get("X-CSRF-TOKEN")])).toEqual([
      ["GET", null],
      ["POST", "csrf-1"],
    ]);
  });

  it("sends no CSRF header before the session was read", async () => {
    const requests = recordRequests();

    await findracoApi.post("/plan", { name: "Trips" });

    expect(requests[0].headers.get("X-CSRF-TOKEN")).toBeNull();
  });
});

describe("findracoApi without a session", () => {
  it("sends the browser to sign in with the current page and rejects with a session-expired error", async () => {
    const failure = findracoApi.get("/user/me");

    await expect(failure).rejects.toBeInstanceOf(SessionExpiredError);
    expect(navigate).toHaveBeenCalledExactlyOnceWith(
      "/api/findraco/sign-in?return=%2Ftransactions%3Fplan%3D3%23new",
    );
  });

  it("leaves the session probe's 401 to its caller", async () => {
    const failure = findracoApi.get("/session");

    await expect(failure).rejects.toMatchObject({ response: { status: 401 } });
    expect(navigate).not.toHaveBeenCalled();
  });

  it("passes any other failure through untouched", async () => {
    await expect(findracoApi.get("/broken")).rejects.toMatchObject({ response: { status: 500 } });
    await expect(findracoApi.get("/broken", { adapter: () => Promise.reject(new Error("offline")) }))
      .rejects.toThrow("offline");
    expect(navigate).not.toHaveBeenCalled();
  });
});

describe("signInUrl", () => {
  it("names the page to come back to as a relative path", () => {
    expect(signInUrl("/plans?tab=members")).toBe("/api/findraco/sign-in?return=%2Fplans%3Ftab%3Dmembers");
  });

  it("goToSignIn sends the browser there from the current page", () => {
    window.history.replaceState(null, "", "/overview");

    goToSignIn();

    expect(navigate).toHaveBeenCalledExactlyOnceWith("/api/findraco/sign-in?return=%2Foverview");
  });
});
