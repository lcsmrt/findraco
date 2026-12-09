/**
 * Rejection of a request whose session ended. The browser is already on its way to the
 * account's sign-in, so callers should not show an error.
 */
export class SessionExpiredError extends Error {
  /** The request's own error, the 401 that told the session ended. */
  readonly original: unknown;

  constructor(original: unknown) {
    super("The session ended.");
    this.name = "SessionExpiredError";
    this.original = original;
  }
}
