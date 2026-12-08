import type { CheckinResponse, SleepRecordedResponse } from "@/api/dtos";
import { copy } from "@/copy/pt-BR";
import { dayMonth } from "./dates";
import { formatDuration } from "./duration";
import { nightPoints } from "./nights";

/** What a record answers with, as Início shows it: a title and, when there is more to say, a second line. */
export type RecordedNotice = { title: string; detail?: string };

/** What a form leaves on the router when it sends the player back to Início: the notice to show. */
export type RecordedNoticeState = { recorded: RecordedNotice };

export function recordedNoticeState(recorded: RecordedNotice): RecordedNoticeState {
  return { recorded };
}

function isNotice(value: unknown): value is RecordedNotice {
  if (typeof value !== "object" || value === null || !("title" in value) || typeof value.title !== "string") return false;
  return !("detail" in value) || value.detail === undefined || typeof value.detail === "string";
}

/** The notice a form left for Início, or null when the screen was opened any other way. */
export function recordedNoticeOf(state: unknown): RecordedNotice | null {
  if (typeof state !== "object" || state === null || !("recorded" in state)) return null;
  return isNotice(state.recorded) ? state.recorded : null;
}

/** The night's answer: its points and the week it counts in, then what it did to Energia. */
export function nightNotice(answer: SleepRecordedResponse): RecordedNotice {
  const { night, points, good, sleepWeek, energiaBefore, energiaAfter, shortfallMinutes } = answer;
  const week = sleepWeek ? copy.notice.night.week(dayMonth(sleepWeek.weekStart), sleepWeek.done, sleepWeek.target) : "";
  const title = `${copy.notice.night.title(dayMonth(night), nightPoints(points.total, good))}${week}`;
  if (energiaBefore == null || energiaAfter == null) return { title };
  const shortfall = shortfallMinutes > 0 ? copy.notice.night.shortfall(formatDuration(shortfallMinutes)) : copy.notice.night.complete;
  return { title, detail: copy.notice.night.energia(energiaBefore, energiaAfter, shortfall) };
}

/** The check-in's answer: the Fadiga and Estresse it leaves. */
export function checkinNotice(answer: CheckinResponse): RecordedNotice {
  const parts = [
    answer.fadiga == null ? null : copy.notice.checkin.fadiga(answer.fadiga),
    answer.estresse == null ? null : copy.notice.checkin.estresse(answer.estresse),
  ].filter((part) => part !== null);
  return { title: [copy.notice.checkin.title, ...parts].join(" · ") };
}
