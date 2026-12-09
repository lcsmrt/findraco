import { http, HttpResponse, type HttpHandler } from "msw";
import type {
  Problem,
  SessionResponse,
  UpdateLanguageRequest,
  UpdateTimeZoneRequest,
  User,
} from "../dtos";

type NoParams = Record<string, never>;

/** The API's error body before the ProblemDetail migration: the message toasts show. */

export const authHandlers = {
  session(response: SessionResponse): HttpHandler {
    return http.get<NoParams, never, SessionResponse>("*/session", () => HttpResponse.json(response));
  },
  /** No session in this browser: the API answers 401. */
  noSession(): HttpHandler {
    return http.get<NoParams, never, Problem>("*/session", () =>
      HttpResponse.json({ type: "urn:findraco:problem:unauthenticated", status: 401 }, { status: 401 }),
    );
  },
  sessionNetworkError(): HttpHandler {
    return http.get("*/session", () => HttpResponse.error());
  },
  me(user: User): HttpHandler {
    return http.get<NoParams, never, User>("*/user/me", () => HttpResponse.json(user));
  },
  /** The session ended since the page loaded (signed out elsewhere, password changed). */
  meUnauthorized(): HttpHandler {
    return http.get<NoParams, never, Problem>("*/user/me", () =>
      HttpResponse.json({ type: "urn:findraco:problem:unauthenticated", status: 401 }, { status: 401 }),
    );
  },
  updateTimeZone(user: User): HttpHandler {
    return http.patch<NoParams, UpdateTimeZoneRequest["body"], User>(
      "*/user/me/time-zone",
      () => HttpResponse.json(user),
    );
  },
  updateLanguage(user: User): HttpHandler {
    return http.patch<NoParams, UpdateLanguageRequest["body"], User>(
      "*/user/me/language",
      () => HttpResponse.json(user),
    );
  },
  /** The save is refused with a problem body, as the API answers. */
  updateLanguageFailed(): HttpHandler {
    return http.patch<NoParams, UpdateLanguageRequest["body"], Problem>("*/user/me/language", () =>
      HttpResponse.json(
        { type: "urn:findraco:problem:internal", status: 500, requestId: "req-language" },
        { status: 500 },
      ),
    );
  },
};
