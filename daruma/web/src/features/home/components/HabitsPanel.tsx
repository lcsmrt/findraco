import type { HabitMaturityResponse, HabitResponse } from "@/api/dtos";
import { Notice } from "@/components/feedback/Notice";
import { HabitList } from "@/components/habits/HabitList";
import { MaturityList, type FocusControls } from "@/components/habits/MaturityList";
import { Panel } from "@/components/panel/Panel";
import { Text } from "@/components/typography/Text";
import { copy } from "@/copy/pt-BR";

type HabitsPanelProps = {
  habits: HabitResponse[];
  maturity: HabitMaturityResponse[];
  canAddFocus: boolean;
  focus: FocusControls;
};

export function HabitsPanel({ habits, maturity, canAddFocus, focus }: HabitsPanelProps) {
  return (
    <Panel title={copy.home.habitsTitle}>
      {!maturity.some((habit) => habit.focus) && (
        <Text variant="body" as="p">
          {copy.home.maturity.invite}
        </Text>
      )}
      <MaturityList maturity={maturity} canAddFocus={canAddFocus} focus={focus} />
      {focus.errorMessage && <Notice tone="error" title={focus.errorMessage} />}
      <HabitList habits={habits} />
    </Panel>
  );
}
