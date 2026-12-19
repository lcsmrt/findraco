import { describe, expect, it } from "vitest";
import { buildEvolutionLine } from "@/test/trainingFixture";
import { latestRecordDay, sourceSetText, viewOf } from "./evolutionText";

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

  it("finds the newest record day", () => {
    expect(
      latestRecordDay([
        { reps: 6, kg: 32.5, day: "2026-12-05" },
        { reps: 8, kg: 30, day: "2026-12-11" },
        { reps: 10, kg: 30, day: "2026-11-28" },
      ]),
    ).toBe("2026-12-11");
  });
});
