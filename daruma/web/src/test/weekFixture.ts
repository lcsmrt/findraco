import type { DayAgendaResponse, WeekDayResponse, WeekResponse } from "@/api/dtos";

const DAYS = ["2026-11-30", "2026-12-01", "2026-12-02", "2026-12-03", "2026-12-04", "2026-12-05", "2026-12-06"];

/** A day with nothing planned: the awake window 07:00 to midnight, all of it free. */
export function emptyAgenda(): DayAgendaResponse {
  return {
    windowStart: "07:00",
    windowEnd: "00:00",
    windowStartMinute: 420,
    windowEndMinute: 1440,
    plannedMinutes: 0,
    freeMinutes: 1020,
    overMinutes: 0,
    blocks: [],
  };
}

function emptyDay(date: string): WeekDayResponse {
  return { date, checkin: false, workouts: 0, pages: 0, folgas: [], agenda: emptyAgenda() };
}

/** The week of Monday 30/11/2026 as the API answers it on a Wednesday: some days done, some planned. */
export function buildWeek(overrides: Partial<WeekResponse> = {}): WeekResponse {
  const days = DAYS.map(emptyDay);
  days[0] = { ...days[0], plannedRoutine: "A", wakeTarget: "06:30", night: { points: 3, good: true, wakeDriftMinutes: 12, wokeAt: "06:42", wakeTarget: "06:30" }, checkin: true, workouts: 1 };
  days[1] = { ...days[1], wakeTarget: "06:30", legacy: { result: "FALHEI" } };
  days[2] = { ...days[2], plannedRoutine: "B", pages: 25, folgas: ["sleep"] };
  return {
    rulesVersion: 4,
    gameDay: "2026-12-02",
    start: "2026-11-30",
    current: true,
    isSunday: false,
    sundayNote: null,
    days,
    habits: [
      { habit: "sleep", label: "Sono", name: "Sono", done: 1, target: 5, good: false, folgas: 1, folgaUsed: 1, folgaEarned: 0 },
      { habit: "training", label: "Treino", name: "Treino", done: 1, target: 3, good: false, folgas: 0, folgaUsed: 0, folgaEarned: 0 },
    ],
    suggestions: ["Quinta-feira tem rotina B: treine antes das 20h."],
    summary: {
      weekStart: "2026-11-23",
      closed: true,
      habits: [{ habit: "sleep", label: "Sono", name: "Sono", done: 5, target: 5, good: true, folgas: 1, folgaUsed: 0, folgaEarned: 1 }],
      milestones: [{ habit: "sleep", label: "Sono", goodWeeks: 4 }],
      records: [],
    },
    ...overrides,
  };
}
