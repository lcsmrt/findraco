import axios from "axios";
import type { AuthenticationResponse } from "../dtos";
import { getAccessToken, setAccessToken } from "./accessToken";
import { SessionExpiredError } from "./sessionExpiredError";

const SESSION_RENEWAL_LOCK = "daruma-session-renewal";
const SESSION_PATH = "/account/session/";

// In production the PWA is served by the nginx that proxies /api to the API, so a same-origin path is
// all it needs. The variable only exists for a dev setup that skips the Vite proxy.
export const darumaApi = axios.create({
  baseURL: import.meta.env.VITE_DARUMA_API_URL ?? "/api",
  withCredentials: true,
});

let onSessionExpired: (() => void) | undefined;

function isUnauthorized(error: unknown): boolean {
  return axios.isAxiosError(error) && error.response?.status === 401;
}

/**
 * Registers what to do when the session can no longer be renewed.
 * @param handler Called once per failed renewal.
 */
export function setSessionExpiredHandler(handler: () => void): void {
  onSessionExpired = handler;
}

async function requestNewAccessToken(): Promise<string> {
  const { data } = await darumaApi.post<AuthenticationResponse>(`${SESSION_PATH}daruma/refresh`);
  setAccessToken(data.token);
  return data.token;
}

// Tabs share the cookie jar: the Web Lock makes them rotate the session token one after another.
// Browsers without the API rely on the server's grace window.
function requestNewAccessTokenExclusively(): Promise<string> {
  return navigator.locks
    ? navigator.locks.request(SESSION_RENEWAL_LOCK, requestNewAccessToken)
    : requestNewAccessToken();
}

let pendingRenewal: Promise<string> | null = null;

/**
 * Exchanges the session cookie for a new access token and stores it. Concurrent callers share one
 * request; a 401 answer fires the session-expired handler once.
 * @returns The new access token.
 */
export function renewSession(): Promise<string> {
  pendingRenewal ??= requestNewAccessTokenExclusively()
    .catch((error: unknown) => {
      if (isUnauthorized(error)) {
        onSessionExpired?.();
      }
      throw error;
    })
    .finally(() => {
      pendingRenewal = null;
    });

  return pendingRenewal;
}

darumaApi.interceptors.request.use((config) => {
  // The device's zone, so the API keeps the player's "tonight" right while the zone is automatic.
  config.headers["Time-Zone"] = Intl.DateTimeFormat().resolvedOptions().timeZone;

  const accessToken = getAccessToken();
  if (accessToken) {
    config.headers.Authorization = `Bearer ${accessToken}`;
  }
  return config;
});

darumaApi.interceptors.response.use(
  (response) => response,
  async (error: unknown) => {
    if (
      !axios.isAxiosError(error) ||
      error.response?.status !== 401 ||
      !error.config ||
      error.config.sessionRetried ||
      error.config.url?.startsWith(SESSION_PATH)
    ) {
      return Promise.reject(error);
    }

    const { config } = error;

    try {
      await renewSession();
    } catch (renewalError: unknown) {
      // Expired session: the handler already ran and its screen is the only message.
      if (isUnauthorized(renewalError)) {
        return Promise.reject(new SessionExpiredError(error));
      }
      // Network failure: the caller sees the original error and stays signed in.
      return Promise.reject(error);
    }

    return darumaApi.request({ ...config, sessionRetried: true });
  },
);
