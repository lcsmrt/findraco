import { CSRF_TOKEN, sessionHandler } from "@/api/services/account.handlers";
import { recordRequests } from "@/test/recordRequests";
import { server } from "@/test/server";
import { http, HttpResponse } from "msw";
import { describe, expect, it } from "vitest";
import { accountApi, sessionCsrfToken } from "./accountApi";

const API = "*/api/account";

function sessionWith(tokens: string[]) {
  let call = 0;
  return http.get(`${API}/session`, () =>
    HttpResponse.json({ csrfToken: tokens[Math.min(call++, tokens.length - 1)], user: null }),
  );
}

describe("accountApi", () => {
  it("sends the session's CSRF token with every state change, read once", async () => {
    server.use(sessionHandler(), http.post(`${API}/password`, () => new HttpResponse(null, { status: 204 })));
    const requests = recordRequests();

    await accountApi.post("/password", {});
    await accountApi.post("/password", {});
    await accountApi.get("/session");

    const posts = requests.filter((request) => request.method === "POST");
    expect(posts.map((request) => request.headers.get("X-CSRF-TOKEN"))).toEqual([CSRF_TOKEN, CSRF_TOKEN]);
    const gets = requests.filter((request) => request.method === "GET");
    // One read for the token, one the test asked for; the GET itself carries no token.
    expect(gets).toHaveLength(2);
    expect(gets[1].headers.get("X-CSRF-TOKEN")).toBeNull();
  });

  it("reads a new token after signing in, which rotates it", async () => {
    server.use(
      sessionWith(["before", "after"]),
      http.post(`${API}/sign-in`, () => HttpResponse.json({ next: null })),
      http.post(`${API}/password`, () => new HttpResponse(null, { status: 204 })),
    );
    const requests = recordRequests();

    await accountApi.post("/sign-in", {});
    await accountApi.post("/password", {});

    const posts = requests.filter((request) => request.method === "POST");
    expect(posts.map((request) => request.headers.get("X-CSRF-TOKEN"))).toEqual(["before", "after"]);
  });

  it("retries a refused token once with the session's current one", async () => {
    let attempts = 0;
    server.use(
      sessionWith(["stale", "current"]),
      http.post(`${API}/password`, ({ request }) => {
        attempts++;
        return request.headers.get("X-CSRF-TOKEN") === "current"
          ? new HttpResponse(null, { status: 204 })
          : new HttpResponse(null, { status: 403 });
      }),
    );

    const response = await accountApi.post("/password", {});

    expect(response.status).toBe(204);
    expect(attempts).toBe(2);
  });

  it("gives up after the one retry", async () => {
    let attempts = 0;
    server.use(
      sessionHandler(),
      http.post(`${API}/password`, () => {
        attempts++;
        return new HttpResponse(null, { status: 403 });
      }),
    );

    await expect(accountApi.post("/password", {})).rejects.toMatchObject({ response: { status: 403 } });
    expect(attempts).toBe(2);
  });

  it("asks the session again after a failed read", async () => {
    let calls = 0;
    server.use(
      http.get(`${API}/session`, () => {
        calls++;
        return calls === 1 ? HttpResponse.error() : HttpResponse.json({ csrfToken: "late", user: null });
      }),
    );

    await expect(sessionCsrfToken()).rejects.toBeTruthy();
    await expect(sessionCsrfToken()).resolves.toBe("late");
  });

  it("passes other errors through untouched", async () => {
    server.use(http.get(`${API}/me`, () => new HttpResponse(null, { status: 401 })));

    await expect(accountApi.get("/me")).rejects.toMatchObject({ response: { status: 401 } });
  });
});
