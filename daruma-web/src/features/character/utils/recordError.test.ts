import { AxiosError, AxiosHeaders } from "axios";
import { describe, expect, it } from "vitest";
import { SessionExpiredError } from "@/api/clients/sessionExpiredError";
import { copy } from "@/copy/pt-BR";
import { recordErrorMessage } from "./recordError";

function refusedWith(status: number, data: unknown) {
  return new AxiosError("Request failed", String(status), undefined, undefined, {
    status,
    statusText: "",
    headers: {},
    data,
    config: { headers: new AxiosHeaders() },
  });
}

describe("recordErrorMessage", () => {
  it("shows nothing when the record did not fail", () => {
    expect(recordErrorMessage(null)).toBeNull();
  });

  it("says nothing was recorded when the API was not reached (DARUMA-02 AC 6)", () => {
    expect(recordErrorMessage(new AxiosError("Network Error"))).toBe("Sem conexão — nada foi registrado.");
  });

  it("shows the rule's own text from a Daruma refusal (DARUMA-01 AC 3)", () => {
    const problem = { type: "urn:daruma:problem:night-not-started", status: 422, detail: "Essa noite ainda não começou." };

    expect(recordErrorMessage(refusedWith(422, problem))).toBe("Essa noite ainda não começou.");
  });

  it("falls back to a generic line for any other answer", () => {
    expect(recordErrorMessage(refusedWith(500, { type: "urn:daruma:problem:internal", status: 500, detail: "Unexpected error." }))).toBe(
      copy.character.errors.unknown,
    );
  });

  it("shows nothing when the session expired, because the sign-in screen took over", () => {
    expect(recordErrorMessage(new SessionExpiredError(new Error("401")))).toBeNull();
  });
});
