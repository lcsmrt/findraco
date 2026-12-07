import type { WeekDayResponse } from "@/api/dtos";
import { Panel } from "@/components/panel/Panel";
import { Heading } from "@/components/typography/Heading";
import { Text } from "@/components/typography/Text";
import { copy } from "@/copy/pt-BR";
import { weekdayDay } from "@/lib/dates";

type AgendaPanelProps = {
  days: WeekDayResponse[];
};

/** What each day holds: planned and done, as the API sent it. */
function dayParts(day: WeekDayResponse): string[] {
  const text = copy.week.day;
  const legacy = day.legacy
    ? text.legacy(text.legacyResults[day.legacy.result as keyof typeof text.legacyResults] ?? day.legacy.result)
    : null;
  const night = day.night
    ? [text.night(day.night.points), day.night.wakeDriftMinutes == null ? null : text.drift(day.night.wakeDriftMinutes)]
    : [];
  return [
    day.plannedRoutine ? text.routine(day.plannedRoutine) : null,
    day.wakeTarget ? text.wake(day.wakeTarget) : null,
    ...night,
    legacy,
    day.checkin ? text.checkin : null,
    day.workouts > 0 ? text.workouts(day.workouts) : null,
    day.pages > 0 ? text.pages(day.pages) : null,
    ...day.folgas.map((habit) => text.folga(copy.habits.names[habit])),
  ].filter((part): part is string => part !== null);
}

export function AgendaPanel({ days }: AgendaPanelProps) {
  return (
    <Panel title={copy.week.agenda.title}>
      <ul className="flex flex-col gap-3">
        {days.map((day) => {
          const parts = dayParts(day);
          return (
            <li key={day.date} className="flex flex-col gap-0.5">
              <Heading level={3} variant="label">
                {weekdayDay(day.date)}
              </Heading>
              <Text variant="secondary">{parts.length > 0 ? parts.join(" · ") : copy.week.day.nothing}</Text>
            </li>
          );
        })}
      </ul>
    </Panel>
  );
}
