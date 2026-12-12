import type { AgendaBlockResponse, DayAgendaResponse, WeekDayResponse } from "@/api/dtos";

/** Plain agenda data the stories of this folder draw from: 24-hour days and blocks with minutes. */
export const DATES = ["2026-11-29", "2026-11-30", "2026-12-01", "2026-12-02", "2026-12-03", "2026-12-04", "2026-12-05"];

/** A 24-hour day; `free` is null on a past day. */
export function agenda(blocks: AgendaBlockResponse[], plannedMinutes: number, free: number | null = Math.max(0, 1440 - plannedMinutes)): DayAgendaResponse {
  return {
    plannedMinutes,
    freeMinutes: free,
    overMinutes: Math.max(0, plannedMinutes - 1440),
    clash: blocks.some((item) => item.clash),
    blocks,
  };
}

function clock(minute: number): string {
  return `${String(Math.floor(minute / 60) % 24).padStart(2, "0")}:${String(minute % 60).padStart(2, "0")}`;
}

export function block(
  title: string,
  type: string,
  startMinute: number,
  endMinute: number,
  overrides: Partial<AgendaBlockResponse> = {},
): AgendaBlockResponse {
  return {
    seriesId: 1,
    day: "2026-12-02",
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

export function week(agendas: DayAgendaResponse[]): WeekDayResponse[] {
  return DATES.map((date, index) => ({ date, checkin: false, workouts: 0, pages: 0, folgas: [], agenda: agendas[index] }));
}
