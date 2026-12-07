import type { HabitResponse } from "@/api/dtos";
import { Meter } from "@/components/meter/Meter";
import { Text } from "@/components/typography/Text";
import { copy } from "@/copy/pt-BR";

type HabitListProps = {
  habits: HabitResponse[];
};

/** Each habit's week against its target, with the folgas it holds. */
export function HabitList({ habits }: HabitListProps) {
  return (
    <>
      {habits.map((habit) => (
        <div key={habit.habit} className="flex flex-col gap-1">
          <Meter
            label={habit.name}
            caption={copy.habits.progress(habit.done, habit.target)}
            value={habit.done}
            max={habit.target}
            tone="habit"
          />
          <Text variant="caption">
            {[
              habit.good ? copy.habits.good : null,
              habit.folgas != null && habit.folgas > 0 ? copy.habits.folgasKept(habit.folgas) : null,
              habit.folgas == null && habit.folgaUsed > 0 ? copy.habits.folgasUsed(habit.folgaUsed) : null,
              habit.folgaEarned > 0 ? copy.habits.folgaEarned : null,
            ]
              .filter(Boolean)
              .join(" · ")}
          </Text>
        </div>
      ))}
    </>
  );
}
