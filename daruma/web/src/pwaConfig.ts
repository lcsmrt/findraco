/**
 * The navigations the service worker never answers with the shell: the API (its sign-in, session and sign-out routes
 * too), the account's callback (/login/oauth2/) and back-channel logout (/logout/), the MCP endpoint and the discovery
 * documents. An installed app must reach the server on each of them, or the sign-in loops on index.html.
 */
export const NAVIGATE_FALLBACK_DENYLIST: RegExp[] = [
  /^\/api\//,
  /^\/login\/oauth2\//,
  /^\/logout\//,
  /^\/oauth2\//,
  /^\/mcp/,
  /^\/\.well-known\//,
];
