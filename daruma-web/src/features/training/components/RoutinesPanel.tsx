import type { TrainingResponse } from "@/api/dtos";
import { Panel } from "@/components/panel/Panel";
import { Heading } from "@/components/typography/Heading";
import { Text } from "@/components/typography/Text";
import { copy } from "@/copy/pt-BR";

type RoutinesPanelProps = {
  routines: TrainingResponse["routines"];
};

export function RoutinesPanel({ routines }: RoutinesPanelProps) {
  if (routines.length === 0) return null;
  return (
    <Panel title={copy.training.routines.title}>
      {routines.map((routine) => (
        <div key={routine.code} className="flex flex-col gap-1">
          <Heading level={3} variant="label">
            {copy.training.routines.heading(routine.code, routine.name)}
          </Heading>
          <ul className="flex flex-col gap-0.5">
            {routine.items.map((item) => (
              <li key={item.exercise}>
                <Text variant="body">{copy.training.routines.item(item.exercise, item.targetSets, item.targetReps)}</Text>
              </li>
            ))}
          </ul>
        </div>
      ))}
    </Panel>
  );
}
