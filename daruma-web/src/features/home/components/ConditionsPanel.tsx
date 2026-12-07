import type { ConditionResponse } from "@/api/dtos";
import { Panel } from "@/components/panel/Panel";
import { Text } from "@/components/typography/Text";
import { copy } from "@/copy/pt-BR";
import { dayMonth } from "@/lib/dates";

type ConditionsPanelProps = {
  conditions: ConditionResponse[];
};

export function ConditionsPanel({ conditions }: ConditionsPanelProps) {
  if (conditions.length === 0) return null;
  return (
    <Panel title={copy.home.conditions.title}>
      <ul className="flex flex-col gap-3">
        {conditions.map((condition) => (
          <li key={`${condition.code}-${condition.muscleGroup ?? ""}`} className="flex flex-col gap-0.5">
            <Text variant="label">
              {condition.endsOn
                ? `${condition.name} · ${copy.home.conditions.until(dayMonth(condition.endsOn))}`
                : condition.name}
            </Text>
            <Text variant="secondary" as="p">
              {condition.effect}
            </Text>
            <Text variant="secondary" as="p">
              {copy.home.conditions.exit(condition.exit)}
            </Text>
          </li>
        ))}
      </ul>
    </Panel>
  );
}
