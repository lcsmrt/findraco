import type { WeekResponse } from "@/api/dtos";
import { HabitList } from "@/components/habits/HabitList";
import { Panel } from "@/components/panel/Panel";
import { Text } from "@/components/typography/Text";
import { copy } from "@/copy/pt-BR";
import { AgendaWeek } from "./components/AgendaWeek";
import { DialogBox } from "./components/DialogBox";
import { SummaryPanel } from "./components/SummaryPanel";
import { WeekNav } from "./components/WeekNav";

type WeekViewProps = {
  week: WeekResponse;
  /** Tapping a day row opens that day. */
  onOpenDay: (date: string) => void;
  /** The Daruma's answer to the last move, until the player closes it. */
  reply?: string | null;
  onCloseReply: () => void;
};

/** The week's last day: the week's summary leads and the note says the next week starts tomorrow. */
export function WeekView({ week, onOpenDay, reply, onCloseReply }: WeekViewProps) {
  const { summary, isSunday, sundayNote, current } = week;
  const summaryPanel = summary && <SummaryPanel summary={summary} isLastWeek={current && !isSunday} />;
  return (
    <div className="flex flex-col gap-6">
      {reply && <DialogBox message={reply} onClose={onCloseReply} />}
      <WeekNav start={week.start} />
      {isSunday && summaryPanel}
      {isSunday && sundayNote && (
        <Panel>
          <Text variant="label" as="p">
            {sundayNote}
          </Text>
        </Panel>
      )}
      <AgendaWeek days={week.days} gameDay={week.gameDay} onOpenDay={onOpenDay} />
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
