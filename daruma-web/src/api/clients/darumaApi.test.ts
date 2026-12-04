import { http, HttpResponse } from "msw";
import { afterEach, describe, expect, it, vi } from "vitest";
import { server } from "@/test/server";
import { recordRequests } from "@/test/recordRequests";
import { sessionHandlers } from "../services/session.handlers";
import { setAccessToken } from "./accessToken";
import { darumaApi, setSessionExpiredHandler } from "./darumaApi";
import { SessionExpiredError } from "./sessionExpiredError";

function ping() {
  return darumaApi.get<{ ok: boolean }>("/daruma/ping");
}

/** Answers 401 to any token but `valid`, so a test shows which token a request carried. */
function pingAcceptingOnly(valid: string) {
  return http.get("*/daruma/ping", ({ request }) =>
    request.headers.get("Authorization") === `Bearer ${valid}`
      ? HttpResponse.json({ ok: true })
      : new HttpResponse(null, { status: 401 }),
  );
}

afterEach(() => {
  setSessionExpiredHandler(() => {});
});

describe("darumaApi", () => {
  it("renews the session on a 401 and retries the request once with the new token (DARUMA-04 AC 4)", async () => {
    setAccessToken("stale");
    server.use(pingAcceptingOnly("fresh"), sessionHandlers.refresh("fresh"));
    const requests = recordRequests();

    const { data } = await ping();

    expect(data).toEqual({ ok: true });
    expect(requests.map((request) => `${request.method} ${new URL(request.url).pathname}`)).toEqual([
      "GET /api/daruma/ping",
      "POST /api/account/session/daruma/refresh",
      "GET /api/daruma/ping",
    ]);
    expect(requests[2].headers.get("Authorization")).toBe("Bearer fresh");
  });

  it("sends the device time zone on every request (DARUMA-02 AC 4)", async () => {
    server.use(http.get("*/daruma/ping", () => HttpResponse.json({ ok: true })));
    const requests = recordRequests();

    await ping();

    expect(requests[0].headers.get("Time-Zone")).toBe(Intl.DateTimeFormat().resolvedOptions().timeZone);
  });

  it("ends the session once when the renewal is refused and rejects with SessionExpiredError (DARUMA-04 AC 4)", async () => {
    const expired = vi.fn();
    setSessionExpiredHandler(expired);
    server.use(pingAcceptingOnly("fresh"), sessionHandlers.refreshExpired());

    await expect(ping()).rejects.toBeInstanceOf(SessionExpiredError);

    expect(expired).toHaveBeenCalledTimes(1);
  });

  it("retries only once when the renewed token is refused too (DARUMA-04 AC 4)", async () => {
    server.use(pingAcceptingOnly("never"), sessionHandlers.refresh("fresh"));
    const requests = recordRequests();

    await expect(ping()).rejects.toMatchObject({ response: { status: 401 } });

    expect(requests.filter((request) => request.url.endsWith("/refresh"))).toHaveLength(1);
    expect(requests.filter((request) => request.url.endsWith("/ping"))).toHaveLength(2);
  });

  it("keeps the session and shows the original error when the renewal cannot reach the API (DARUMA-02 AC 6)", async () => {
    const expired = vi.fn();
    setSessionExpiredHandler(expired);
    server.use(pingAcceptingOnly("fresh"), http.post("*/account/session/daruma/refresh", () => HttpResponse.error()));

    await expect(ping()).rejects.toMatchObject({ response: { status: 401 } });

    expect(expired).not.toHaveBeenCalled();
  });
});
