import { Controller, useWatch, type Control } from "react-hook-form";
import type { ExercisePlanResponse } from "@/api/dtos";
import { Button } from "@/components/button/Button";
import { CheckToggle } from "@/components/form/CheckToggle";
import { FormField } from "@/components/form/FormField";
import { Text } from "@/components/typography/Text";
import { copy } from "@/copy/pt-BR";
import type { WorkoutFormValues } from "../utils/workoutForm";

type SetRowProps = {
  control: Control<WorkoutFormValues>;
  /** Where the row lives in the form, such as `exercises.0.rows.1`. */
  base: `exercises.${number}.rows.${number}`;
  equipment: ExercisePlanResponse["equipment"];
  /** The routine's target reps, shown while the reps are empty. */
  repsPlaceholder?: string;
  onRemove: () => void;
};

/** One set of the workout: done, load, reps, the side mark and the way to drop it. */
export function SetRow({ control, base, equipment, repsPlaceholder, onRemove }: SetRowProps) {
  const text = copy.training.form.set;
  const unilateral = useWatch({ control, name: `${base}.unilateral` });
  const unit = equipment === "HALTER" ? text.loadPerDumbbell : text.loadAboveBase;
  const loadLabel = `${text.load} (${unilateral ? `${unit}, ${text.perSide}` : unit})`;
  return (
    <div className="flex flex-col gap-3">
      <div className="flex items-end gap-3">
        <Controller
          control={control}
          name={`${base}.done`}
          render={({ field }) => (
            <div className="flex flex-col items-center gap-1">
              <Text variant="caption">{text.done}</Text>
              <CheckToggle label={text.done} checked={field.value} onChange={field.onChange} />
            </div>
          )}
        />
        <div className="min-w-0 flex-1">
          <FormField control={control} name={`${base}.load`} label={loadLabel} inputMode="decimal" />
        </div>
        <div className="min-w-0 flex-1">
          <FormField control={control} name={`${base}.reps`} label={text.reps} inputMode="numeric" placeholder={repsPlaceholder} />
        </div>
      </div>
      <div className="flex items-center justify-between gap-3">
        <Controller
          control={control}
          name={`${base}.unilateral`}
          render={({ field }) => (
            <div className="flex items-center gap-2">
              <CheckToggle label={text.unilateral} checked={field.value} onChange={field.onChange} />
              <Text variant="label">{text.unilateral}</Text>
            </div>
          )}
        />
        <Button variant="outline" onClick={onRemove}>
          {text.remove}
        </Button>
      </div>
    </div>
  );
}
