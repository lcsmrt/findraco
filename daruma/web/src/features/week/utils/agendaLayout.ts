import type { AgendaBlockResponse, DayAgendaResponse } from "@/api/dtos";
import { weekdayShort } from "@/lib/dates";

/** The height of a minute on the day's timeline: a 30-minute block is as tall as a thumb target. */
const PX_PER_MINUTE = 1.5;
/** The day the agenda draws is the 24 hours from 00:00 to 24:00. */
const DAY_MINUTES = 1440;
/** A block the player can move keeps room for its "Mover" control however short it is. */
const MOVABLE_MIN_HEIGHT = 48;

/** The colour a block carries by its type or habit; classes are written out so Tailwind finds them. */
const TONES: Record<string, { bar: string; edge: string }> = {
  Trabalho: { bar: "bg-action", edge: "border-action" },
  Compromisso: { bar: "bg-accent", edge: "border-accent" },
  Estudo: { bar: "bg-habit", edge: "border-habit" },
  Lazer: { bar: "bg-bad", edge: "border-bad" },
  Treino: { bar: "bg-health", edge: "border-health" },
  Leitura: { bar: "bg-energy", edge: "border-energy" },
  Sono: { bar: "bg-sleep", edge: "border-sleep" },
};
const FALLBACK_TONE = { bar: "bg-ink-muted", edge: "border-ink-muted" };

export function blockTone(block: AgendaBlockResponse): { bar: string; edge: string } {
  return TONES[block.habit === "sleep" ? "Sono" : block.type] ?? FALLBACK_TONE;
}

type Timed = AgendaBlockResponse & { startMinute: number; endMinute: number };

function isTimed(block: AgendaBlockResponse): block is Timed {
  return !block.untimed && block.startMinute != null && block.endMinute != null;
}

/** The blocks that have a time, in the order the API gives them. */
export function timedBlocks(blocks: AgendaBlockResponse[]): AgendaBlockResponse[] {
  return blocks.filter(isTimed);
}

/** The blocks without a time: they count as planned time but have no place on the timeline. */
export function untimedBlocks(blocks: AgendaBlockResponse[]): AgendaBlockResponse[] {
  return blocks.filter((block) => !isTimed(block));
}

export type BarSegment = { block: AgendaBlockResponse; left: number; width: number };

/** Each timed block as a share of the 24-hour day, in percent. */
export function barSegments(agenda: DayAgendaResponse): BarSegment[] {
  return agenda.blocks.filter(isTimed).flatMap((block) => {
    const start = Math.max(block.startMinute, 0);
    const end = Math.min(block.endMinute, DAY_MINUTES);
    if (end <= start) return [];
    return [{ block, left: (start / DAY_MINUTES) * 100, width: ((end - start) / DAY_MINUTES) * 100 }];
  });
}

export type Placement = { top: number; height: number; leftPercent: number; widthPercent: number };

/** Where a timed block sits on the timeline: pixels from midnight, and its lane as a share of the width. */
export function placeBlock(block: AgendaBlockResponse): Placement {
  const start = block.startMinute ?? 0;
  const end = block.endMinute ?? start;
  const height = Math.max(0, end - start) * PX_PER_MINUTE;
  return {
    top: start * PX_PER_MINUTE,
    height: block.movable ? Math.max(height, MOVABLE_MIN_HEIGHT) : height,
    leftPercent: (block.lane / block.lanes) * 100,
    widthPercent: 100 / block.lanes,
  };
}

/** The full height of the timeline of a day, in pixels: 24 hours. */
export function timelineHeight(): number {
  return DAY_MINUTES * PX_PER_MINUTE;
}

export type HourMark = { label: string; top: number };

/** A mark at each whole hour of the day, from 00:00 to 24:00. */
export function hourMarks(): HourMark[] {
  return Array.from({ length: 25 }, (_, hour) => ({
    label: `${String(hour).padStart(2, "0")}:00`,
    top: hour * 60 * PX_PER_MINUTE,
  }));
}

/** "2026-12-11T22:00:00" as "sex 22:00". */
function weekdayTime(dateTime: string): string {
  const [date, time] = dateTime.split("T");
  return `${weekdayShort(date)} ${time.slice(0, 5)}`;
}

/** The whole block's start and end, for a part of it that crosses midnight; null for a block that stays on its day. */
export function wholeBlockRange(block: AgendaBlockResponse): { start: string; end: string } | null {
  if (!(block.continuesNext || block.fromPrevious) || !block.fullStart || !block.fullEnd) return null;
  return { start: weekdayTime(block.fullStart), end: weekdayTime(block.fullEnd) };
}
