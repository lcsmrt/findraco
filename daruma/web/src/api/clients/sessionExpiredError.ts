/**
 * Rejection of a request made without a live session. The browser is already on its way to sign in, so callers show
 * no other error.
 */
export class SessionExpiredError extends Error {
  /** The request's own error, the 401. */
  readonly original: unknown;

  constructor(original: unknown) {
    super("The session has ended.");
    this.name = "SessionExpiredError";
    this.original = original;
  }
}
