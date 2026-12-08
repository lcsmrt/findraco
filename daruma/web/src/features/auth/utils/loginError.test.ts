import { AxiosError, AxiosHeaders, type AxiosResponse } from "axios";
import { describe, expect, it } from "vitest";
import { copy } from "@/copy/pt-BR";
import { loginErrorMessage } from "./loginError";

function refusedWith(status: number) {
  const response: AxiosResponse = { status, statusText: "", headers: {}, data: {}, config: { headers: new AxiosHeaders() } };
  return new AxiosError("Request failed", String(status), undefined, undefined, response);
}

describe("loginErrorMessage", () => {
  it("shows nothing when the sign-in did not fail", () => {
    expect(loginErrorMessage(null)).toBeNull();
  });

  it("tells a wrong e-mail or password from a 401 (DARUMA-04 AC 4)", () => {
    expect(loginErrorMessage(refusedWith(401))).toBe(copy.login.errors.invalidCredentials);
  });

  it("tells the player to wait after a 429", () => {
    expect(loginErrorMessage(refusedWith(429))).toBe(copy.login.errors.tooManyAttempts);
  });

  it("says the API could not be reached when there is no response (DARUMA-02 AC 6)", () => {
    expect(loginErrorMessage(new AxiosError("Network Error"))).toBe(copy.login.errors.offline);
  });

  it("falls back to a generic sentence for any other status", () => {
    expect(loginErrorMessage(refusedWith(500))).toBe(copy.login.errors.unknown);
  });
});
