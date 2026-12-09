import { describe, expect, it } from "vitest";
import { formatDuration, nightDuration, withUnit } from "./duration";

const NBSP = " ";

describe("formatDuration", () => {
  it("writes 45 min, 1 h 35, 2 h 24 and 3 h", () => {
    expect(formatDuration(45)).toBe(`45${NBSP}min`);
    expect(formatDuration(95)).toBe(`1${NBSP}h 35`);
    expect(formatDuration(144)).toBe(`2${NBSP}h 24`);
    expect(formatDuration(180)).toBe(`3${NBSP}h`);
  });
});

describe("withUnit", () => {
  it("joins number and unit with a no-break space", () => {
    expect(withUnit("60", "kg")).toBe("60 kg");
    expect(withUnit(60, "kg").charCodeAt(2)).toBe(0xa0);
  });
});

describe("nightDuration", () => {
  it("counts a night across midnight and one inside the same day", () => {
    expect(nightDuration("23:20", "06:35")).toBe(435);
    expect(nightDuration("00:30", "07:00")).toBe(390);
  });
});
