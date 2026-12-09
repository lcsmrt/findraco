import axios from "axios";
import { getCsrfToken } from "./csrfToken";
import { SessionExpiredError } from "./sessionExpiredError";

const API_PATH = "/api/findraco";
const SIGN_IN_PATH = `${API_PATH}/sign-in`;
/** The session probe: its 401 means "not signed in yet", which the session provider handles itself. */
const SESSION_URL = "/session";
const CSRF_HEADER = "X-CSRF-TOKEN";
const SAFE_METHODS = ["get", "head", "options"];

// The SPA and the API share one origin (nginx in production, Vite's proxy in development), so the
// session cookie rides along with every request and there is no CORS.
export const findracoApi = axios.create({ baseURL: API_PATH });

/**
 * The API's sign-in route, which sends the browser to the account and back to `returnPath`.
 * @param returnPath A path of this app, with its query and hash.
 */
export function signInUrl(returnPath: string): string {
  return `${SIGN_IN_PATH}?return=${encodeURIComponent(returnPath)}`;
}

function assignLocation(url: string): void {
  window.location.assign(url);
}

let navigateToSignIn: (url: string) => void = assignLocation;

/**
 * Replaces how the browser is sent to the sign-in route; the app keeps the default, a full-page
 * navigation, and tests record the address instead.
 * @param handler Receives the sign-in address.
 */
export function setSignInNavigation(handler: (url: string) => void): void {
  navigateToSignIn = handler;
}

/**
 * Leaves the app for the account's sign-in, to come back to `returnPath`.
 * @param returnPath The page to come back to; the one the browser is on when omitted.
 */
export function goToSignIn(returnPath?: string): void {
  const { pathname, search, hash } = window.location;
  navigateToSignIn(signInUrl(returnPath ?? `${pathname}${search}${hash}`));
}

findracoApi.interceptors.request.use((config) => {
  // The device's zone, so the API keeps the user's "today" right while the zone is automatic.
  config.headers["Time-Zone"] = Intl.DateTimeFormat().resolvedOptions().timeZone;

  const csrfToken = getCsrfToken();
  if (csrfToken && !SAFE_METHODS.includes((config.method ?? "get").toLowerCase())) {
    config.headers[CSRF_HEADER] = csrfToken;
  }

  return config;
});

findracoApi.interceptors.response.use(
  (response) => response,
  (error: unknown) => {
    if (
      !axios.isAxiosError(error) ||
      error.response?.status !== 401 ||
      error.config?.url === SESSION_URL
    ) {
      return Promise.reject(error);
    }
    // The session ended (signed out elsewhere, password changed): sign in again and come back here.
    goToSignIn();
    return Promise.reject(new SessionExpiredError(error));
  },
);
