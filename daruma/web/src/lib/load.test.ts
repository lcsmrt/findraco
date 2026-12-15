import { describe, expect, it } from "vitest";
import { formatLoad } from "./load";

describe("formatLoad", () => {
  it("writes a plain load in kg", () => {
    expect(formatLoad(62.5, false)).toBe("62,5\u00a0kg");
  });

  it("writes a bodyweight load as what was added to the body", () => {
    expect(formatLoad(5, true)).toBe("+5\u00a0kg");
    expect(formatLoad(0, true)).toBe("peso do corpo");
  });
});
