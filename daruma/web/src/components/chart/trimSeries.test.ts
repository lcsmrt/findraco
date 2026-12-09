import { describe, expect, it } from "vitest";
import { trimSeries } from "./trimSeries";

describe("trimSeries", () => {
  it("drops the periods without a value", () => {
    expect(trimSeries(["jan", "fev", "mar", "abr"], [null, null, 108, 120])).toEqual([
      { label: "mar", value: 108 },
      { label: "abr", value: 120 },
    ]);
  });
});
