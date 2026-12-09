/** The wire shapes of the account API (account/api/openapi.json). */

export type User = {
  id: number;
  email: string;
  name: string;
};

export type SessionResponse = {
  csrfToken: string;
  user: User | null;
};

export type SignInResponse = {
  /** The authorization request the browser was on its way to; absent when it came to the account directly. */
  next?: string | null;
};

export type ClientResponse = {
  name: string;
  redirectHost: string;
  /** The app's home, for a first-party app; a connector has none. */
  homeUri?: string | null;
};

export type SignInRequest = { email: string; password: string };
export type SignUpRequest = { name: string; email: string; password: string };
export type ForgotPasswordRequest = { email: string; language: string; clientId?: string };
export type ResetPasswordRequest = { token: string; password: string };
export type ChangePasswordRequest = { currentPassword: string; newPassword: string };
export type PasswordResetTokenValidationResponse = { valid: boolean };

export type ProblemType =
  | "malformed-request"
  | "unsupported-request"
  | "validation-failed"
  | "unauthenticated"
  | "forbidden"
  | "not-found"
  | "rate-limited"
  | "internal"
  | "invalid-credentials"
  | "reset-token-invalid"
  | "email-taken"
  | "current-password-wrong";
