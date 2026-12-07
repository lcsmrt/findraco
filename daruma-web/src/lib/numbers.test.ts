import { describe, expect, it } from "vitest";
import { formatChange, formatNumber } from "./numbers";

describe("numbers", () => {
  it("writes decimals with a comma and at most one place", () => {
    expect(formatNumber(62.46)).toBe("62,5");
    expect(formatNumber(80)).toBe("80");
  });

  it("signs a change", () => {
    expect(formatChange(3.24)).toBe("+3,2");
    expect(formatChange(-1)).toBe("-1");
    expect(formatChange(0)).toBe("0");
  });
});
