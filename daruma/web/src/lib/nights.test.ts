import { describe, expect, it } from "vitest";
import { nightPoints } from "./nights";

describe("nightPoints", () => {
  it("writes 2/3 · boa and 1/3 · abaixo da meta", () => {
    expect(nightPoints(2, true)).toBe("2/3 · boa");
    expect(nightPoints(1, false)).toBe("1/3 · abaixo da meta");
  });
});
