import { http, HttpResponse, type HttpHandler } from "msw";
import type { Problem, SessionResponse } from "../dtos";

export const ACCOUNT_URL = "https://account.example";

export const sessionHandlers = {
  /** A signed-in browser: the session's CSRF token and the account's origin. */
  session(csrfToken = "csrf-1"): HttpHandler {
    return http.get<never, never, SessionResponse>("*/api/daruma/session", () =>
      HttpResponse.json({ csrfToken, csrfHeader: "X-CSRF-TOKEN", accountUrl: ACCOUNT_URL }),
    );
  },
  /** No session in this browser. */
  noSession(): HttpHandler {
    return http.get<never, never, Problem>("*/api/daruma/session", () =>
      HttpResponse.json(
        { type: "urn:daruma:problem:unauthenticated", status: 401 },
        { status: 401 },
      ),
    );
  },
  /** The API cannot be reached. */
  unreachable(): HttpHandler {
    return http.get("*/api/daruma/session", () => HttpResponse.error());
  },
};
