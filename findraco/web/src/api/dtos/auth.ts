/** GET /api/findraco/session: the signed-in session's CSRF token and where the account lives. */
export type SessionResponse = {
  csrfToken: string;
  csrfHeader: string;
  /** The account's origin, for what it owns (the password). */
  accountUrl: string;
}
