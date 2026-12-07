import type { HabitResponse } from "@/api/dtos";
import { HabitList } from "@/components/habits/HabitList";
import { Panel } from "@/components/panel/Panel";
import { copy } from "@/copy/pt-BR";

type HabitsPanelProps = {
  habits: HabitResponse[];
};

export function HabitsPanel({ habits }: HabitsPanelProps) {
  return (
    <Panel title={copy.home.habitsTitle}>
      <HabitList habits={habits} />
    </Panel>
  );
}
