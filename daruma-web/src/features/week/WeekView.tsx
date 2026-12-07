import type { WeekResponse } from "@/api/dtos";
import { HabitList } from "@/components/habits/HabitList";
import { Panel } from "@/components/panel/Panel";
import { Text } from "@/components/typography/Text";
import { copy } from "@/copy/pt-BR";
import { AgendaPanel } from "./components/AgendaPanel";
import { SummaryPanel } from "./components/SummaryPanel";
import { WeekNav } from "./components/WeekNav";

type WeekViewProps = {
  week: WeekResponse;
};

export function WeekView({ week }: WeekViewProps) {
  const { summary, isSunday, sundayNote, current } = week;
  const summaryPanel = summary && <SummaryPanel summary={summary} isLastWeek={current && !isSunday} />;
  return (
    <div className="flex flex-col gap-6">
      <WeekNav start={week.start} />
      {isSunday && summaryPanel}
      {isSunday && sundayNote && (
        <Panel>
          <Text variant="label" as="p">
            {sundayNote}
          </Text>
        </Panel>
      )}
      <AgendaPanel days={week.days} gameDay={week.gameDay} />
      {current && (
        <Panel title={copy.week.habits.title}>
          <HabitList habits={week.habits} />
        </Panel>
      )}
      {week.suggestions.length > 0 && (
        <Panel title={copy.week.suggestions.title}>
          <ul className="flex flex-col gap-1">
            {week.suggestions.map((suggestion) => (
              <li key={suggestion}>
                <Text variant="body">{suggestion}</Text>
              </li>
            ))}
          </ul>
        </Panel>
      )}
      {!isSunday && summaryPanel}
    </div>
  );
}
