import type { AgendaBlockResponse, DayAgendaResponse } from "@/api/dtos";

/** The height of a minute on the day's timeline: a 30-minute block is as tall as a thumb target. */
const PX_PER_MINUTE = 1.5;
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
};
const FALLBACK_TONE = { bar: "bg-ink-muted", edge: "border-ink-muted" };

export function blockTone(block: AgendaBlockResponse): { bar: string; edge: string } {
  return TONES[block.type] ?? FALLBACK_TONE;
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

/** Each timed block as a share of the awake window, in percent, cut at the window's edges. */
export function barSegments(agenda: DayAgendaResponse): BarSegment[] {
  const { windowStartMinute: from, windowEndMinute: to } = agenda;
  return agenda.blocks.filter(isTimed).flatMap((block) => {
    const start = Math.max(block.startMinute, from);
    const end = Math.min(block.endMinute, to);
    if (end <= start) return [];
    return [{ block, left: ((start - from) / (to - from)) * 100, width: ((end - start) / (to - from)) * 100 }];
  });
}

export type Placement = { top: number; height: number; leftPercent: number; widthPercent: number };

/**
 * The minutes the day's timeline spans: the awake window, stretched to take in any timed block that starts before it
 * or ends after it, so no block is left off the page. Free and planned minutes still count inside the window only.
 */
export function timelineRange(agenda: DayAgendaResponse): { from: number; to: number } {
  const timed = agenda.blocks.filter(isTimed);
  return {
    from: Math.min(agenda.windowStartMinute, ...timed.map((block) => block.startMinute)),
    to: Math.max(agenda.windowEndMinute, ...timed.map((block) => block.endMinute)),
  };
}

/** Where a timed block sits on the timeline: pixels from the range's start, and its lane as a share of the width. */
export function placeBlock(block: AgendaBlockResponse, agenda: DayAgendaResponse): Placement {
  const range = timelineRange(agenda);
  const start = block.startMinute ?? range.from;
  const end = block.endMinute ?? start;
  const height = Math.max(0, end - start) * PX_PER_MINUTE;
  return {
    top: (start - range.from) * PX_PER_MINUTE,
    height: block.movable ? Math.max(height, MOVABLE_MIN_HEIGHT) : height,
    leftPercent: (block.lane / block.lanes) * 100,
    widthPercent: 100 / block.lanes,
  };
}

/** The full height of the timeline of a day, in pixels. */
export function timelineHeight(agenda: DayAgendaResponse): number {
  const range = timelineRange(agenda);
  return (range.to - range.from) * PX_PER_MINUTE;
}

export type HourMark = { label: string; top: number };

/** A mark at each whole hour inside the timeline's range, from its first hour to its last. */
export function hourMarks(agenda: DayAgendaResponse): HourMark[] {
  const range = timelineRange(agenda);
  const marks: HourMark[] = [];
  for (let minute = Math.ceil(range.from / 60) * 60; minute < range.to; minute += 60) {
    marks.push({
      label: `${String(Math.floor(minute / 60) % 24).padStart(2, "0")}:00`,
      top: (minute - range.from) * PX_PER_MINUTE,
    });
  }
  return marks;
}
