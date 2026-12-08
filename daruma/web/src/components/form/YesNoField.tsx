import { Controller, type Control, type FieldValues, type Path } from "react-hook-form";
import { copy } from "@/copy/pt-BR";
import { Text } from "../typography/Text";

type YesNoFieldProps<TValues extends FieldValues> = {
  control: Control<TValues>;
  name: Path<TValues>;
  /** The question the two answers belong to. */
  label: string;
};

/** A yes/no question with two big choices. */
export function YesNoField<TValues extends FieldValues>({ control, name, label }: YesNoFieldProps<TValues>) {
  return (
    <Controller
      control={control}
      name={name}
      render={({ field, fieldState }) => (
        <fieldset className="flex flex-col gap-2">
          <Text as="legend" variant="label">
            {label}
          </Text>
          <div className="flex gap-2">
            {[true, false].map((answer) => (
              <label key={String(answer)} className="flex-1">
                <input
                  type="radio"
                  name={field.name}
                  checked={field.value === answer}
                  onChange={() => field.onChange(answer)}
                  onBlur={field.onBlur}
                  className="peer sr-only"
                />
                <span className="pixel-border flex min-h-11 items-center justify-center bg-surface text-ink peer-checked:pixel-pressed peer-checked:bg-accent peer-checked:text-accent-foreground peer-focus-visible:outline-2 peer-focus-visible:outline-offset-4 peer-focus-visible:outline-ring">
                  <Text variant="label">{answer ? copy.form.yes : copy.form.no}</Text>
                </span>
              </label>
            ))}
          </div>
          {fieldState.error?.message && (
            <Text variant="caption" className="text-danger">
              {fieldState.error.message}
            </Text>
          )}
        </fieldset>
      )}
    />
  );
}
