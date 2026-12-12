import type { WeekDayResponse } from "@/api/dtos";
import { Panel } from "@/components/panel/Panel";
import { Text } from "@/components/typography/Text";
import { copy } from "@/copy/pt-BR";
import { weekdayDay } from "@/lib/dates";
import { cn } from "@/lib/mergeClasses";
import { barSegments, blockTone } from "../utils/agendaLayout";

type AgendaWeekProps = {
  days: WeekDayResponse[];
  /** ISO date of the game day: the row marked as today. */
  gameDay: string;
  /** Tapping a row opens that day. */
  onOpenDay: (date: string) => void;
};

/** The awake window as a bar, filled by the day's timed blocks. */
function WindowBar({ day }: { day: WeekDayResponse }) {
  return (
    <span aria-hidden className="relative block h-3 w-full bg-surface-sunken">
      {barSegments(day.agenda).map(({ block, left, width }) => (
        <span
          key={`${block.eventId ?? block.seriesId}-${block.startMinute}`}
          className={cn("absolute inset-y-0", blockTone(block).bar)}
          style={{ left: `${left}%`, width: `${width}%` }}
        />
      ))}
    </span>
  );
}

function DayRow({ day, isToday, onOpen }: { day: WeekDayResponse; isToday: boolean; onOpen: () => void }) {
  const { overMinutes, freeMinutes } = day.agenda;
  const over = overMinutes > 0;
  return (
    <li>
      <button
        type="button"
        aria-current={isToday ? "date" : undefined}
        onClick={onOpen}
        className="flex min-h-11 w-full flex-col gap-1 py-2 text-left text-ink focus-visible:outline-2 focus-visible:outline-ring"
      >
        <span className="flex items-baseline justify-between gap-2">
          <span className="flex items-baseline gap-2">
            <Text variant="label">{weekdayDay(day.date)}</Text>
            {isToday && <Text variant="caption">{copy.week.agenda.today}</Text>}
          </span>
          <Text variant="secondary" className={cn(over && "text-danger")}>
            {over ? copy.week.agenda.over(overMinutes) : freeMinutes != null && copy.week.agenda.free(freeMinutes)}
          </Text>
        </span>
        <WindowBar day={day} />
      </button>
    </li>
  );
}

/** One row per day, Sunday first: the awake window as a bar, and what is left of it or how much the plan passes it. */
export function AgendaWeek({ days, gameDay, onOpenDay }: AgendaWeekProps) {
  const empty = days.every((day) => day.agenda.blocks.length === 0);
  return (
    <Panel title={copy.week.agenda.title}>
      <ul className="flex flex-col">
        {days.map((day) => (
          <DayRow key={day.date} day={day} isToday={day.date === gameDay} onOpen={() => onOpenDay(day.date)} />
        ))}
      </ul>
      {empty && (
        <Text variant="secondary" as="p">
          {copy.week.agenda.empty}
        </Text>
      )}
    </Panel>
  );
}
