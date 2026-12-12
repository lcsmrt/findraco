import type { AgendaBlockResponse, DayAgendaResponse, WeekDayResponse, WeekResponse } from "@/api/dtos";
import { shiftDays } from "@/lib/dates";

/** The week of Sunday 29/11/2026, the Sunday-first week the API answers on Wednesday 02/12. */
export const WEEK_START = "2026-11-29";

const DAY_MINUTES = 1440;

function clock(minute: number): string {
  return `${String(Math.floor(minute / 60) % 24).padStart(2, "0")}:${String(minute % 60).padStart(2, "0")}`;
}

/** A block with a time on `day`; `overrides` change what a test needs. */
export function buildBlock(
  title: string,
  type: string,
  day: string,
  startMinute: number,
  endMinute: number,
  overrides: Partial<AgendaBlockResponse> = {},
): AgendaBlockResponse {
  return {
    seriesId: 1,
    day,
    version: 0,
    title,
    type,
    start: clock(startMinute),
    end: clock(endMinute),
    startMinute,
    endMinute,
    durationMinutes: endMinute - startMinute,
    series: true,
    untimed: false,
    done: false,
    movable: false,
    movableDays: [],
    lane: 0,
    lanes: 1,
    clash: false,
    continuesNext: false,
    fromPrevious: false,
    fullStart: null,
    fullEnd: null,
    ...overrides,
  };
}

/** A 24-hour day with `blocks`, `plannedMinutes` of it taken. */
export function buildAgenda(blocks: AgendaBlockResponse[] = [], plannedMinutes = 0): DayAgendaResponse {
  return {
    plannedMinutes,
    freeMinutes: Math.max(0, DAY_MINUTES - plannedMinutes),
    overMinutes: Math.max(0, plannedMinutes - DAY_MINUTES),
    clash: blocks.some((block) => block.clash),
    blocks,
  };
}

function emptyDay(date: string): WeekDayResponse {
  return { date, checkin: false, workouts: 0, pages: 0, folgas: [], agenda: buildAgenda() };
}

/** Seven days from `start` with nothing planned or recorded. */
export function emptyDays(start: string): WeekDayResponse[] {
  return Array.from({ length: 7 }, (_, offset) => emptyDay(shiftDays(start, offset)));
}

/** The seven days of the fixture week: Monday trained, Wednesday (today) plans Treino B, Friday does not fit. */
function weekDays(): WeekDayResponse[] {
  const days = emptyDays(WEEK_START);
  const [, monday, tuesday, wednesday, thursday, friday] = days;
  days[1] = {
    ...monday,
    plannedRoutine: "A",
    wakeTarget: "06:30",
    night: { points: 3, good: true, wakeDriftMinutes: 12, wokeAt: "06:42", wakeTarget: "06:30" },
    checkin: true,
    workouts: 1,
    pages: 12,
    agenda: buildAgenda(
      [buildBlock("Trabalho", "Trabalho", monday.date, 540, 1080), buildBlock("Treino A", "Treino", monday.date, 1110, 1180, { done: true })],
      610,
    ),
  };
  days[2] = { ...tuesday, wakeTarget: "06:30", legacy: { result: "FALHEI" } };
  const movable = { movable: true, movableDays: ["2026-12-03", "2026-12-04", "2026-12-05"], seriesId: 7 };
  days[3] = {
    ...wednesday,
    plannedRoutine: "B",
    pages: 25,
    folgas: ["sleep"],
    agenda: buildAgenda(
      [
        buildBlock("Trabalho", "Trabalho", wednesday.date, 540, 1080),
        buildBlock("Treino B", "Treino", wednesday.date, 1110, 1180, movable),
        buildBlock("Leitura", "Leitura", wednesday.date, 1320, 1350, { done: true }),
      ],
      640,
    ),
  };
  days[4] = { ...thursday, agenda: buildAgenda([buildBlock("Trabalho", "Trabalho", thursday.date, 540, 1080)], 540) };
  days[5] = {
    ...friday,
    agenda: buildAgenda(
      [
        buildBlock("Sono", "Sono", friday.date, 0, 420, { movable: false, habit: "sleep" }),
        buildBlock("Trabalho", "Trabalho", friday.date, 420, 1440),
        buildBlock("Treino A", "Treino", friday.date, 0, 0, { untimed: true, start: null, end: null, startMinute: null, endMinute: null, durationMinutes: 60 }),
      ],
      1500,
    ),
  };
  return days;
}

/** The week as the API answers it on Wednesday 02/12/2026: some days done, some planned. */
export function buildWeek(overrides: Partial<WeekResponse> = {}): WeekResponse {
  return {
    rulesVersion: 9,
    gameDay: "2026-12-02",
    start: WEEK_START,
    current: true,
    isSunday: false,
    sundayNote: null,
    days: weekDays(),
    habits: [
      { habit: "sleep", label: "Sono", name: "Sono", done: 1, target: 5, good: false, folgas: 1, folgaUsed: 1, folgaEarned: 0 },
      { habit: "training", label: "Treino", name: "Treino", done: 1, target: 3, good: false, folgas: 0, folgaUsed: 0, folgaEarned: 0 },
    ],
    suggestions: ["Quinta-feira tem rotina B: treine antes das 20h."],
    summary: {
      weekStart: "2026-11-22",
      closed: true,
      habits: [{ habit: "sleep", label: "Sono", name: "Sono", done: 5, target: 5, good: true, folgas: 1, folgaUsed: 0, folgaEarned: 1 }],
      milestones: [{ habit: "sleep", label: "Sono", goodWeeks: 4 }],
      records: [],
    },
    ...overrides,
  };
}
