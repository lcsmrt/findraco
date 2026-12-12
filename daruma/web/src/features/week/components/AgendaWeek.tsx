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

/** The 24 hours of the day as a bar, filled by the day's timed blocks. */
function DayBar({ day }: { day: WeekDayResponse }) {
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

/** What the day leaves: the free time, how far the plan passes the day, "choque" on overlapping blocks; nothing on a past day. */
function DayNote({ day }: { day: WeekDayResponse }) {
  const { overMinutes, freeMinutes, clash } = day.agenda;
  const over = overMinutes > 0;
  return (
    <span className="flex items-baseline gap-2">
      {clash && (
        <Text variant="secondary" className="text-danger">
          {copy.week.agenda.clash}
        </Text>
      )}
      {(over || freeMinutes != null) && (
        <Text variant="secondary" className={cn(over && "text-danger")}>
          {over ? copy.week.agenda.over(overMinutes) : copy.week.agenda.free(freeMinutes ?? 0)}
        </Text>
      )}
    </span>
  );
}

function DayRow({ day, isToday, onOpen }: { day: WeekDayResponse; isToday: boolean; onOpen: () => void }) {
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
          <DayNote day={day} />
        </span>
        <DayBar day={day} />
      </button>
    </li>
  );
}

/** One row per day, Sunday first: the 24 hours as a bar, what is left of the day or how much the plan passes it, and a clash. */
export function AgendaWeek({ days, gameDay, onOpenDay }: AgendaWeekProps) {
  // Sleep is on every day, so a week is empty when nothing but sleep is planned.
  const empty = days.every((day) => day.agenda.blocks.every((block) => block.type === "Sono"));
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
