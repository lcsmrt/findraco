/** The query parameters the account's pages pass along: which app asked, and where to go after. */

export const CLIENT_ID_PARAM = "client_id";
export const CONTINUE_PARAM = "continue";

/** The app or connector that sent the user here, if one is named. */
export function readClientId(params: URLSearchParams): string | null {
  const clientId = params.get(CLIENT_ID_PARAM)?.trim();
  return clientId ? clientId : null;
}

/**
 * A page of the account to come back to after signing in. Only a path on this origin is accepted:
 * `//host`, `/\host`, a scheme or an absolute URL would send the user elsewhere.
 */
export function readContinuePath(params: URLSearchParams): string | null {
  const path = params.get(CONTINUE_PARAM);
  if (!path || !path.startsWith("/") || path.startsWith("//") || path.startsWith("/\\")) {
    return null;
  }
  return path;
}

/** A link to one of the account's pages that keeps naming the app the user came from. */
export function accountLink(path: string, clientId: string | null, continuePath?: string): string {
  const params = new URLSearchParams();
  if (clientId) params.set(CLIENT_ID_PARAM, clientId);
  if (continuePath) params.set(CONTINUE_PARAM, continuePath);
  const query = params.toString();
  return query ? `${path}?${query}` : path;
}
