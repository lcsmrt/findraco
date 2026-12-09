// The CSRF token of the session, from GET /api/findraco/session. It lives only in module memory:
// the session itself is an HttpOnly cookie the page never reads.
let csrfToken: string | null = null;

/**
 * Returns the session's CSRF token, or null before the session was read.
 */
export function getCsrfToken(): string | null {
  return csrfToken;
}

/**
 * Replaces the in-memory CSRF token; pass null to discard it.
 * @param token New token, or null.
 */
export function setCsrfToken(token: string | null): void {
  csrfToken = token;
}
