import type { WeekSummaryResponse } from "@/api/dtos";
import { HabitList } from "@/components/habits/HabitList";
import { Panel } from "@/components/panel/Panel";
import { Text } from "@/components/typography/Text";
import { copy } from "@/copy/pt-BR";
import { dayMonth } from "@/lib/dates";
import { formatChange } from "@/lib/numbers";

type SummaryPanelProps = {
  summary: WeekSummaryResponse;
};

export function SummaryPanel({ summary }: SummaryPanelProps) {
  const text = copy.week.summary;
  return (
    <Panel title={summary.closed ? text.titleClosed : text.titleEnding}>
      <Text variant="secondary">{text.weekOf(dayMonth(summary.weekStart))}</Text>
      <HabitList habits={summary.habits} />
      {summary.saudeChange != null && <Text variant="body">{text.saude(formatChange(summary.saudeChange))}</Text>}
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
