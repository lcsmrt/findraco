import type { HabitCode, HabitMaturityResponse } from "@/api/dtos";
import { Button } from "@/components/button/Button";
import { Text } from "@/components/typography/Text";
import { copy } from "@/copy/pt-BR";

export type FocusControls = {
  onAdd: (habit: HabitCode) => void;
  onRemove: (habit: HabitCode) => void;
  isPending: boolean;
  /** Why the last choice was refused, when it was. */
  errorMessage: string | null;
};

type MaturityListProps = {
  maturity: HabitMaturityResponse[];
  /** Whether a habit that is not in focus can be chosen now. */
  canAddFocus: boolean;
  focus: Pick<FocusControls, "onAdd" | "onRemove" | "isPending">;
};

function progressLine(habit: HabitMaturityResponse): string {
  const text = copy.home.maturity;
  if (habit.pointsToNext == null || !habit.nextStage) return text.consolidated;
  return text.remaining(habit.pointsToNext, habit.nextStage);
}

/** Each habit's stage and what is left to the next one, the foci first and marked. */
export function MaturityList({ maturity, canAddFocus, focus }: MaturityListProps) {
  const text = copy.home.maturity;
  return (
    <ul className="flex flex-col gap-2">
      {maturity.map((habit) => (
        <li key={habit.habit} className="flex items-center justify-between gap-3">
          <div className="flex flex-col">
            <Text variant="label">{habit.focus ? `${habit.name} · ${habit.stage} · ${text.focus}` : `${habit.name} · ${habit.stage}`}</Text>
            <Text variant="caption">{progressLine(habit)}</Text>
          </div>
          {habit.focus && (
            <Button variant="outline" disabled={focus.isPending} aria-label={text.removeNamed(habit.name)} onClick={() => focus.onRemove(habit.habit)}>
              {text.remove}
            </Button>
          )}
          {!habit.focus && canAddFocus && (
            <Button variant="outline" disabled={focus.isPending} aria-label={text.addNamed(habit.name)} onClick={() => focus.onAdd(habit.habit)}>
              {text.add}
            </Button>
          )}
        </li>
      ))}
    </ul>
  );
}
