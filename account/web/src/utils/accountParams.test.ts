import { describe, expect, it } from "vitest";
import { accountLink, readClientId, readContinuePath } from "./accountParams";

describe("accountParams", () => {
  it("reads the app that sent the user, and nothing from a blank one", () => {
    expect(readClientId(new URLSearchParams("client_id=daruma"))).toBe("daruma");
    expect(readClientId(new URLSearchParams("client_id=%20"))).toBeNull();
    expect(readClientId(new URLSearchParams(""))).toBeNull();
  });

  it("accepts only a path on this origin to continue to", () => {
    expect(readContinuePath(new URLSearchParams("continue=/password"))).toBe("/password");
    for (const unsafe of ["//evil.example", "/\\evil.example", "https://evil.example", "password", ""]) {
      expect(readContinuePath(new URLSearchParams({ continue: unsafe }))).toBeNull();
    }
  });

  it("keeps naming the app in links between the account's pages", () => {
    expect(accountLink("/sign-up", "daruma")).toBe("/sign-up?client_id=daruma");
    expect(accountLink("/sign-in", null, "/password")).toBe("/sign-in?continue=%2Fpassword");
    expect(accountLink("/forgot-password", null)).toBe("/forgot-password");
  });
});
