import type { HabitCode, WeekDayResponse } from "@/api/dtos";
import { copy } from "@/copy/pt-BR";
import { formatDuration } from "@/lib/duration";
import { weekdayDay } from "@/lib/dates";

/** "✓", "✗", "–", "F" or a routine letter. */
export type Mark = string;

export type GridRow = {
  date: string;
  label: string;
  marks: { night: Mark; checkin: Mark; training: Mark; reading: Mark };
  /** What the row opens to, one line each; empty when the day holds nothing. */
  detail: string[];
};

const DONE = "✓";
const MISSED = "✗";
const NONE = "–";
const FOLGA = "F";

/** "acordou 06:25 · alvo 08:00 · 1 h 35 antes": the drift is minutes after (positive) or before the target. */
function wakeLine(night: NonNullable<WeekDayResponse["night"]>): string {
  const text = copy.week.day;
  const parts = [text.woke(night.wokeAt)];
  if (night.wakeTarget) parts.push(text.target(night.wakeTarget));
  const drift = night.wakeDriftMinutes;
  if (drift != null) {
    parts.push(drift === 0 ? text.onTime : drift > 0 ? text.after(formatDuration(drift)) : text.before(formatDuration(-drift)));
  }
  return parts.join(" · ");
}

function nightMark(day: WeekDayResponse): Mark {
  if (day.folgas.includes("sleep")) return FOLGA;
  if (day.night) return day.night.good ? DONE : MISSED;
  if (day.legacy?.result === "FIZ") return DONE;
  if (day.legacy?.result === "FALHEI") return MISSED;
  return NONE;
}

function trainingMark(day: WeekDayResponse, gameDay: string): Mark {
  if (day.folgas.includes("training")) return FOLGA;
  if (day.workouts > 0) return DONE;
  if (!day.plannedRoutine) return NONE;
  return day.date >= gameDay ? day.plannedRoutine : MISSED;
}

function readingMark(day: WeekDayResponse): Mark {
  if (day.folgas.includes("reading")) return FOLGA;
  return day.pages > 0 ? DONE : NONE;
}

function detailLines(day: WeekDayResponse): string[] {
  const text = copy.week.day;
  const legacy = day.legacy
    ? text.legacy(text.legacyResults[day.legacy.result as keyof typeof text.legacyResults] ?? day.legacy.result)
    : null;
  const lines = [
    day.plannedRoutine ? text.routine(day.plannedRoutine) : null,
    day.night ? null : day.wakeTarget ? text.wake(day.wakeTarget) : null,
    day.night ? text.night(copy.night.points(day.night.points, day.night.good)) : null,
    day.night ? wakeLine(day.night) : null,
    legacy,
    day.workouts > 0 ? text.workouts(day.workouts) : null,
    day.pages > 0 ? text.pages(day.pages) : null,
    ...day.folgas.map((habit: HabitCode) => text.folga(copy.habits.names[habit])),
  ];
  return lines.filter((line): line is string => line !== null);
}

/** One row per day of the week: what each column shows and what the row opens to. */
export function weekGrid(days: WeekDayResponse[], gameDay: string): GridRow[] {
  return days.map((day) => ({
    date: day.date,
    label: weekdayDay(day.date),
    marks: {
      night: nightMark(day),
      checkin: day.checkin ? DONE : NONE,
      training: trainingMark(day, gameDay),
      reading: readingMark(day),
    },
    detail: detailLines(day),
  }));
}
