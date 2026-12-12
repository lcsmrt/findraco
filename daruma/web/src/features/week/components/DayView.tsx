import { useState } from "react";
import type { AgendaBlockResponse, WeekDayResponse } from "@/api/dtos";
import { Button } from "@/components/button/Button";
import { Icon } from "@/components/icon/Icon";
import { Panel } from "@/components/panel/Panel";
import { Heading } from "@/components/typography/Heading";
import { Text } from "@/components/typography/Text";
import { copy } from "@/copy/pt-BR";
import { weekdayDayMonth } from "@/lib/dates";
import { cn } from "@/lib/mergeClasses";
import { blockTone, hourMarks, placeBlock, timedBlocks, timelineHeight, untimedBlocks, wholeBlockRange } from "../utils/agendaLayout";
import { dayRecords } from "../utils/dayRecords";

type DayViewProps = {
  day: WeekDayResponse;
  onBack: () => void;
  /** "Mover" on a block that can be moved. */
  onMove: (block: AgendaBlockResponse) => void;
};

/** A block that overlaps another one is outlined in the danger colour. */
const CLASH_OUTLINE = "outline-2 -outline-offset-2 outline-danger";

function blockKey(block: AgendaBlockResponse): string {
  return `${block.eventId ?? `s${block.seriesId}`}-${block.day}-${block.startMinute ?? "x"}`;
}

/** The title and times of a block; a part that crosses midnight says so and, tapped, shows the whole block. */
function BlockText({ block }: { block: AgendaBlockResponse }) {
  const text = copy.week.dayView;
  const [open, setOpen] = useState(false);
  const whole = wholeBlockRange(block);
  const content = (
    <>
      <span className="flex items-center gap-1">
        <Text variant="label" className="truncate">
          {block.title}
        </Text>
        {block.done && (
          <span className="text-good">
            <Icon name="check" label={text.done} />
          </span>
        )}
      </span>
      {block.start && block.end && <Text variant="caption">{text.range(block.start, block.end)}</Text>}
      {block.continuesNext && <Text variant="caption">{text.continuesTomorrow}</Text>}
      {block.fromPrevious && <Text variant="caption">{text.cameFromYesterday}</Text>}
      {open && whole && <Text variant="caption">{text.whole(whole.start, whole.end)}</Text>}
    </>
  );
  if (!whole) return <span className="flex min-w-0 flex-col">{content}</span>;
  return (
    <button
      type="button"
      aria-expanded={open}
      onClick={() => setOpen((value) => !value)}
      className="flex min-w-0 flex-col text-left focus-visible:outline-2 focus-visible:outline-ring"
    >
      {content}
    </button>
  );
}

/** A block's name, its times, whether it was done and "Mover" while it can move. */
function BlockCard({ block, onMove }: { block: AgendaBlockResponse; onMove: DayViewProps["onMove"] }) {
  const text = copy.week.dayView;
  return (
    <div className="flex h-full items-center justify-between gap-2 overflow-hidden px-2">
      <BlockText block={block} />
      {block.movable && (
        <button
          type="button"
          aria-label={text.moveBlock(block.title)}
          onClick={() => onMove(block)}
          className="flex min-h-11 shrink-0 items-center px-2 text-ink underline focus-visible:outline-2 focus-visible:outline-ring"
        >
          <Text variant="secondary">{text.move}</Text>
        </button>
      )}
    </div>
  );
}

function Timeline({ day, onMove }: { day: WeekDayResponse; onMove: DayViewProps["onMove"] }) {
  const { agenda } = day;
  return (
    <div className="relative" style={{ height: timelineHeight() }}>
      {hourMarks().map((mark) => (
        <span key={mark.label} aria-hidden className="absolute inset-x-0 border-t border-surface-sunken" style={{ top: mark.top }}>
          <Text variant="caption">{mark.label}</Text>
        </span>
      ))}
      <ol aria-label={copy.week.dayView.timeline} className="absolute inset-y-0 left-12 right-0">
        {timedBlocks(agenda.blocks).map((block) => {
          const place = placeBlock(block);
          return (
            <li
              key={blockKey(block)}
              className={cn("absolute border-l-4 bg-surface-sunken", blockTone(block).edge, block.clash && CLASH_OUTLINE)}
              data-clash={block.clash || undefined}
              style={{ top: place.top, height: place.height, left: `${place.leftPercent}%`, width: `${place.widthPercent}%` }}
            >
              <BlockCard block={block} onMove={onMove} />
            </li>
          );
        })}
      </ol>
    </div>
  );
}

/** Blocks with no time: they take part of the day but have no place on the timeline. */
function UntimedStrip({ blocks, onMove }: { blocks: AgendaBlockResponse[]; onMove: DayViewProps["onMove"] }) {
  return (
    <div className="flex flex-col gap-2">
      <Heading level={3} variant="label">
        {copy.week.dayView.untimed}
      </Heading>
      <ul className="flex flex-col gap-2">
        {blocks.map((block) => (
          <li key={blockKey(block)} className={cn("min-h-11 border-l-4 bg-surface-sunken", blockTone(block).edge)}>
            <BlockCard block={block} onMove={onMove} />
          </li>
        ))}
      </ul>
    </div>
  );
}

function Records({ day }: { day: WeekDayResponse }) {
  const lines = dayRecords(day);
  return (
    <Panel title={copy.week.dayView.records}>
      <ul className="flex flex-col gap-1">
        {(lines.length > 0 ? lines : [copy.week.dayView.nothingRecorded]).map((line) => (
          <li key={line}>
            <Text variant="body">{line}</Text>
          </li>
        ))}
      </ul>
    </Panel>
  );
}

/** One day alone: what it takes and leaves, its blocks on a timeline of the 24 hours, and what was recorded in it. */
export function DayView({ day, onBack, onMove }: DayViewProps) {
  const { agenda } = day;
  const untimed = untimedBlocks(agenda.blocks);
  const over = agenda.overMinutes > 0;
  return (
    <div className="flex flex-col gap-4">
      <Button variant="outline" onClick={onBack} className="self-start">
        {copy.week.dayView.back}
      </Button>
      <Panel title={weekdayDayMonth(day.date)}>
        <div className="flex flex-wrap gap-x-4">
          <Text variant="label">{copy.week.dayView.planned(agenda.plannedMinutes)}</Text>
          <Text variant="label" className={cn(over && "text-danger")}>
            {over ? copy.week.agenda.over(agenda.overMinutes) : agenda.freeMinutes != null && copy.week.agenda.free(agenda.freeMinutes)}
          </Text>
        </div>
        {untimed.length > 0 && <UntimedStrip blocks={untimed} onMove={onMove} />}
        <Timeline day={day} onMove={onMove} />
      </Panel>
      <Records day={day} />
    </div>
  );
}
