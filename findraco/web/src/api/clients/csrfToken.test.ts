import { afterEach, describe, expect, it } from "vitest";
import { getCsrfToken, setCsrfToken } from "./csrfToken";

afterEach(() => setCsrfToken(null));

describe("csrfToken", () => {
  it("keeps the session's token in memory until it is discarded", () => {
    expect(getCsrfToken()).toBeNull();

    setCsrfToken("csrf-1");
    expect(getCsrfToken()).toBe("csrf-1");

    setCsrfToken(null);
    expect(getCsrfToken()).toBeNull();
  });
});
