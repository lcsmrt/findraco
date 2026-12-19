import { describe, expect, it } from "vitest";
import { buildEvolutionLine } from "@/test/trainingFixture";
import { sourceSetText, viewOf } from "./evolutionText";

describe("evolutionText", () => {
  it("writes the source set as told", () => {
    expect(sourceSetText(32.5, false)).toBe("32,5 kg");
    expect(sourceSetText(5, true)).toBe("corpo + 5 kg");
    expect(sourceSetText(0, true)).toBe("peso do corpo");
  });

  it("picks the view of the filter", () => {
    const line = buildEvolutionLine({ all: { points: [], headline: null, stale: false, changeKg: null, hiddenSets: 0 } });

    expect(viewOf(line, "upToTen")).toBe(line.upToTen);
    expect(viewOf(line, "all")).toBe(line.all);
  });
});
