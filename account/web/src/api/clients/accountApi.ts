import axios, { type InternalAxiosRequestConfig } from "axios";
import type { SessionResponse } from "../dtos";

/** The header the account API reads the session's CSRF token from. */
export const CSRF_HEADER = "X-CSRF-TOKEN";

// The pages and the API share one origin (nginx in production, Vite's proxy in development), so the
// session cookie goes along on its own.
export const accountApi = axios.create({ baseURL: "/api/account" });

// Signing in, up, out or resetting a password starts a new session with a new token.
const ROTATING_PATHS = ["/sign-in", "/sign-up", "/sign-out", "/reset-password"];

let csrfToken: Promise<string> | null = null;

/** The CSRF token of this browser's session, read once from the session and kept until it rotates. */
export function sessionCsrfToken(): Promise<string> {
  csrfToken ??= accountApi
    .get<SessionResponse>("/session")
    .then(({ data }) => data.csrfToken)
    .catch((error: unknown) => {
      csrfToken = null;
      throw error;
    });
  return csrfToken;
}

/** Forgets the token, so the next state change reads the session's current one. */
export function forgetCsrfToken() {
  csrfToken = null;
}

function changesState(config: InternalAxiosRequestConfig) {
  // Axios has set the method by the time an interceptor runs.
  return !["get", "head"].includes(String(config.method).toLowerCase());
}

accountApi.interceptors.request.use(async (config) => {
  if (changesState(config)) {
    config.headers[CSRF_HEADER] = await sessionCsrfToken();
  }
  return config;
});

accountApi.interceptors.response.use(
  (response) => {
    if (ROTATING_PATHS.includes(String(response.config.url))) {
      forgetCsrfToken();
    }
    return response;
  },
  async (error: unknown) => {
    // A 403 on a state change is a token the session no longer holds (it expired, or another tab
    // signed in): read the current one and send the request once more.
    if (
      axios.isAxiosError(error) &&
      error.response?.status === 403 &&
      error.config &&
      changesState(error.config) &&
      !error.config.csrfRetried
    ) {
      forgetCsrfToken();
      return accountApi.request({ ...error.config, csrfRetried: true });
    }
    return Promise.reject(error);
  },
);
