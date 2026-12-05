import { http, HttpResponse, type HttpHandler } from "msw";
import type { AuthenticationResponse, LoginRequest, Problem } from "../dtos";

export const sessionHandlers = {
  login(token: string): HttpHandler {
    return http.post<never, LoginRequest["body"], AuthenticationResponse>("*/account/session/daruma/login", () =>
      HttpResponse.json({ token }),
    );
  },
  /** Refuses the sign-in the way the API does for a wrong e-mail or password. */
  loginRefused(status: number, problem: Problem): HttpHandler {
    return http.post<never, LoginRequest["body"], Problem>("*/account/session/daruma/login", () =>
      HttpResponse.json(problem, { status }),
    );
  },
  refresh(token: string): HttpHandler {
    return http.post<never, never, AuthenticationResponse>("*/account/session/daruma/refresh", () =>
      HttpResponse.json({ token }),
    );
  },
  refreshExpired(): HttpHandler {
    return http.post("*/account/session/daruma/refresh", () => new HttpResponse(null, { status: 401 }));
  },
  logout(): HttpHandler {
    return http.post("*/account/session/daruma/logout", () => new HttpResponse(null, { status: 204 }));
  },
};
