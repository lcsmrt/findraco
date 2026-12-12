import type { HabitCode, WeekDayResponse } from "@/api/dtos";
import { copy } from "@/copy/pt-BR";
import { formatDuration } from "@/lib/duration";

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

/** What the day already holds, one line each: its night, check-in, workouts, pages and folgas. Empty when nothing was recorded. */
export function dayRecords(day: WeekDayResponse): string[] {
  const text = copy.week.day;
  const legacy = day.legacy
    ? text.legacy(text.legacyResults[day.legacy.result as keyof typeof text.legacyResults] ?? day.legacy.result)
    : null;
  const lines = [
    day.night ? null : day.wakeTarget ? text.wake(day.wakeTarget) : null,
    day.night ? text.night(copy.night.points(day.night.points, day.night.good)) : null,
    day.night ? wakeLine(day.night) : null,
    legacy,
    day.checkin ? text.checkin : null,
    day.workouts > 0 ? text.workouts(day.workouts) : null,
    day.pages > 0 ? text.pages(day.pages) : null,
    ...day.folgas.map((habit: HabitCode) => text.folga(copy.habits.names[habit])),
  ];
  return lines.filter((line): line is string => line !== null);
}
