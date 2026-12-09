import { darumaApi } from "../clients/darumaApi";
import type { SessionResponse } from "../dtos";

const SIGN_OUT_PATH = "/api/daruma/sign-out";

/**
 * Reads the browser's session: its CSRF token and the account's origin. Answers 401 when there is no session.
 * @returns The session.
 */
export async function getSession(): Promise<SessionResponse> {
  const { data } = await darumaApi.get<SessionResponse>("/daruma/session");
  return data;
}

/**
 * Signs out of everything in this browser: the API ends Daruma's session and sends the browser to the account's
 * sign-out, which ends the account session and every app session opened from it, then shows the account's signed-out
 * page. A form post, so the browser follows those redirects as a navigation.
 * @param csrfToken The session's CSRF token.
 */
export function signOut(csrfToken: string): void {
  const form = document.createElement("form");
  form.method = "POST";
  form.action = SIGN_OUT_PATH;
  const token = document.createElement("input");
  token.type = "hidden";
  token.name = "_csrf";
  token.value = csrfToken;
  form.append(token);
  document.body.append(form);
  form.requestSubmit();
}
