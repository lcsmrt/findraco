import type { HabitResponse } from "@/api/dtos";
import { Meter } from "@/components/meter/Meter";
import { Panel } from "@/components/panel/Panel";
import { Text } from "@/components/typography/Text";
import { copy } from "@/copy/pt-BR";

type HabitsPanelProps = {
  habits: HabitResponse[];
};

export function HabitsPanel({ habits }: HabitsPanelProps) {
  return (
    <Panel title={copy.home.habits.title}>
      {habits.map((habit) => (
        <div key={habit.habit} className="flex flex-col gap-1">
          <Meter
            label={habit.label}
            caption={copy.home.habits.progress(habit.done, habit.target)}
            value={habit.done}
            max={habit.target}
          />
          <Text variant="caption">
            {[
              habit.good ? copy.home.habits.good : null,
              habit.folgas > 0 ? copy.home.habits.folgas(habit.folgas) : null,
              habit.folgaEarned > 0 ? copy.home.habits.folgaEarned : null,
            ]
              .filter(Boolean)
              .join(" · ")}
          </Text>
        </div>
      ))}
    </Panel>
  );
}
