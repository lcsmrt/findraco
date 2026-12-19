import { describe, expect, it } from "vitest";
import type { StrengthPointResponse } from "@/api/dtos";
import { chartGeometry } from "./chartGeometry";

const BOX = { width: 120, height: 60, padding: 10 };

function point(day: string, estimateKg: number, lowKg: number, highKg: number, lineKg: number): StrengthPointResponse {
  return { day, estimateKg, lowKg, highKg, lineKg, kg: 0, reps: 10 };
}

describe("chartGeometry", () => {
  it("places each band from its low to its high", () => {
    // The axis covers 30 to 50 kg over 40 px: 2 px per kg, the top at y 10.
    const shape = chartGeometry([point("2026-11-01", 40, 30, 45, 40), point("2026-11-11", 45, 40, 50, 45)], BOX);

    expect(shape.range).toEqual({ low: 30, high: 50 });
    expect(shape.bands).toEqual([
      { x: 10, y: 20, height: 30 },
      { x: 110, y: 10, height: 20 },
    ]);
    expect(shape.dots).toEqual([
      { x: 10, y: 30 },
      { x: 110, y: 20 },
    ]);
  });

  it("draws the line as steps between sessions", () => {
    // Days 0, 5 and 10: x at 10, 60 and 110.
    const shape = chartGeometry(
      [point("2026-11-01", 40, 30, 45, 40), point("2026-11-06", 35, 32, 38, 40), point("2026-11-11", 45, 40, 50, 45)],
      BOX,
    );

    expect(shape.line).toBe("M 10 30 H 60 V 30 H 110 V 20");
  });

  it("puts a single point in the middle", () => {
    const shape = chartGeometry([point("2026-11-01", 40, 40, 40, 40)], BOX);

    expect(shape.dots).toEqual([{ x: 60, y: 30 }]);
    expect(shape.bands).toEqual([{ x: 60, y: 30, height: 0 }]);
  });
});
