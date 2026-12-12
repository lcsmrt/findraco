import { describe, expect, it } from "vitest";
import type { WeekDayResponse } from "@/api/dtos";
import { emptyAgenda } from "@/test/weekFixture";
import { weekGrid } from "./weekGrid";

const GAME_DAY = "2026-12-02";

function day(date: string, overrides: Partial<WeekDayResponse> = {}): WeekDayResponse {
  return { date, checkin: false, workouts: 0, pages: 0, folgas: [], agenda: emptyAgenda(), ...overrides };
}

describe("weekGrid", () => {
  it("marks each column as decided", () => {
    const rows = weekGrid(
      [
        day("2026-11-30", { night: { points: 3, good: true, wokeAt: "06:42" }, checkin: true, workouts: 1, plannedRoutine: "A", pages: 10 }),
        day("2026-12-01", { night: { points: 1, good: false, wokeAt: "09:00" }, plannedRoutine: "B" }),
        day("2026-12-02", { plannedRoutine: "C" }),
        day("2026-12-03", { plannedRoutine: "A" }),
        day("2026-12-04", { folgas: ["sleep", "training", "reading"] }),
        day("2026-12-05"),
      ],
      GAME_DAY,
    );

    expect(rows.map((row) => row.marks)).toEqual([
      { night: "✓", checkin: "✓", training: "✓", reading: "✓" },
      { night: "✗", checkin: "–", training: "✗", reading: "–" },
      { night: "–", checkin: "–", training: "C", reading: "–" },
      { night: "–", checkin: "–", training: "A", reading: "–" },
      { night: "F", checkin: "–", training: "F", reading: "F" },
      { night: "–", checkin: "–", training: "–", reading: "–" },
    ]);
  });

  it("writes the wake line against the target of the day the player woke", () => {
    const [row] = weekGrid(
      [day("2026-11-30", { night: { points: 3, good: true, wokeAt: "06:25", wakeTarget: "08:00", wakeDriftMinutes: -95 } })],
      GAME_DAY,
    );

    expect(row.detail).toEqual(["noite: 3/3 · boa", "acordou 06:25 · alvo 08:00 · 1\u00a0h 35 antes"]);
  });

  it("writes after and on-time wake lines and the day's plan", () => {
    const rows = weekGrid(
      [
        day("2026-11-30", { night: { points: 2, good: false, wokeAt: "08:15", wakeTarget: "08:00", wakeDriftMinutes: 15 } }),
        day("2026-12-01", { night: { points: 3, good: true, wokeAt: "08:00", wakeTarget: "08:00", wakeDriftMinutes: 0 } }),
        day("2026-12-03", { plannedRoutine: "B", wakeTarget: "06:30", pages: 25, folgas: ["sleep"] }),
        day("2026-12-04"),
      ],
      GAME_DAY,
    );

    expect(rows[0].detail).toEqual(["noite: 2/3 · abaixo da meta", "acordou 08:15 · alvo 08:00 · 15\u00a0min depois"]);
    expect(rows[1].detail[1]).toBe("acordou 08:00 · alvo 08:00 · no horário");
    expect(rows[2].detail).toEqual(["rotina B", "acordar 06:30", "25 páginas", "folga de sono"]);
    expect(rows[3].detail).toEqual([]);
  });
});
