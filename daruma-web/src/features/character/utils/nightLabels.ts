import type { AreaResponse, CharacterResponse, OpenNightResponse, RecordableResult } from "@/api/dtos";

const WEEKDAYS = ["dom", "seg", "ter", "qua", "qui", "sex", "sáb"];

// The API names a night by its calendar date, so every label is read from that text. Going through a
// `Date` in the device's zone would shift the date for a player abroad.
function parts(isoDate: string) {
  const [year, month, day] = isoDate.split("-");
  return { year, month, day };
}

/** "2026-12-02" as "02/12". */
export function dayMonth(isoDate: string): string {
  const { month, day } = parts(isoDate);
  return `${day}/${month}`;
}

/** "2026-12-11" as "sex 11". */
export function weekdayDay(isoDate: string): string {
  const { year, month, day } = parts(isoDate);
  const weekday = new Date(Date.UTC(Number(year), Number(month) - 1, Number(day))).getUTCDay();
  return `${WEEKDAYS[weekday]} ${day}`;
}

/** "2026-12-14T23:59:00-03:00" as "seg 14/12 23h59", the wall clock the API computed it on. */
export function deadlineLabel(deadline: string): string {
  const match = /^(\d{4}-\d{2}-\d{2})T(\d{2}):(\d{2})/.exec(deadline);
  if (!match) return deadline;
  const [, date, hour, minute] = match;
  const [weekday] = weekdayDay(date).split(" ");
  return `${weekday} ${dayMonth(date)} ${hour}h${minute}`;
}

/** The habit in focus with the label of its area: "sono · Corpo". */
export function focusLabel(focus: CharacterResponse["focus"], areas: AreaResponse[]): string {
  const label = areas.find((area) => area.area === focus.area)?.label ?? focus.area;
  return `${focus.habit} · ${label}`;
}

/** What the default night already says, or null when it has no fact (a removed folga counts as none). */
export function registeredResult(character: CharacterResponse): RecordableResult | null {
  const result = character.defaultNightResult;
  return result == null || result === "REMOVIDA" ? null : result;
}

export type OpenNightGroup = {
  /** The nights, "sex 11, sáb 12". */
  nights: string;
  /** The deadline they share, "seg 14/12 23h59". */
  deadline: string;
};

/**
 * Groups the open nights by deadline: on the Monday a week closes, the week before and the current one
 * are both open, each with its own deadline, and one line must not state the wrong one.
 */
export function openNightGroups(openNights: OpenNightResponse[]): OpenNightGroup[] {
  const byDeadline = new Map<string, string[]>();
  for (const { night, deadline } of openNights) {
    byDeadline.set(deadline, [...(byDeadline.get(deadline) ?? []), weekdayDay(night)]);
  }
  return [...byDeadline].map(([deadline, nights]) => ({ nights: nights.join(", "), deadline: deadlineLabel(deadline) }));
}
