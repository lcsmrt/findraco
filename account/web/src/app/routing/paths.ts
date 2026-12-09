/** The account's pages. The sign-in, consent and signed-out paths are also named by the API's redirects. */
export const PATHS = {
  home: "/",
  signIn: "/sign-in",
  signUp: "/sign-up",
  forgotPassword: "/forgot-password",
  resetPassword: "/reset-password",
  changePassword: "/password",
  signedOut: "/signed-out",
  consent: "/consent",
} as const;
