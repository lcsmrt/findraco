import { describe, expect, it } from "vitest";
import { NAVIGATE_FALLBACK_DENYLIST } from "./pwaConfig";

function servedByTheWorker(path: string): boolean {
  return !NAVIGATE_FALLBACK_DENYLIST.some((pattern) => pattern.test(path));
}

describe("pwaConfig", () => {
  it("auth paths bypass the service worker", () => {
    const authPaths = [
      "/api/daruma/sign-in?return=%2Fsemana",
      "/api/daruma/session",
      "/api/daruma/sign-out",
      "/login/oauth2/code/account?code=abc&state=xyz",
      "/logout/connect/back-channel/account",
      "/oauth2/authorize",
      "/mcp",
      "/.well-known/oauth-protected-resource/mcp",
    ];

    expect(authPaths.filter(servedByTheWorker)).toEqual([]);
  });

  it("the app's own screens still open from the shell", () => {
    expect(["/", "/semana", "/treino/registrar", "/conta", "/login"].every(servedByTheWorker)).toBe(true);
  });
});
