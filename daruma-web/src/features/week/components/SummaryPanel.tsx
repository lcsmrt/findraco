import type { WeekSummaryResponse } from "@/api/dtos";
import { HabitList } from "@/components/habits/HabitList";
import { Panel } from "@/components/panel/Panel";
import { Text } from "@/components/typography/Text";
import { copy } from "@/copy/pt-BR";
import { dayMonth } from "@/lib/dates";
import { saudeLine } from "../utils/saudeLine";

type SummaryPanelProps = {
  summary: WeekSummaryResponse;
  /** The week on screen is the current one and today is not Sunday: the summary is last week's. */
  isLastWeek: boolean;
};

function titleOf(summary: WeekSummaryResponse, isLastWeek: boolean): string {
  const text = copy.week.summary;
  if (isLastWeek) return text.titleLast(dayMonth(summary.weekStart));
  return summary.closed ? text.titleClosed : text.titleEnding;
}

export function SummaryPanel({ summary, isLastWeek }: SummaryPanelProps) {
  const text = copy.week.summary;
  const saude = saudeLine(summary.saudeChange, summary.saudeAfter);
  return (
    <Panel title={titleOf(summary, isLastWeek)}>
      <Text variant="secondary">{text.weekOf(dayMonth(summary.weekStart))}</Text>
      <HabitList habits={summary.habits} />
      {saude && <Text variant="body">{saude}</Text>}
      <ul className="flex flex-col gap-1">
        {summary.milestones.map((milestone) => (
          <li key={milestone.habit}>
            <Text variant="body">{text.milestone(milestone.label, milestone.goodWeeks)}</Text>
          </li>
        ))}
      </ul>
    </Panel>
  );
}
