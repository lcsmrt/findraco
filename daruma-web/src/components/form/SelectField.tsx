import { Controller, type Control, type FieldValues, type Path } from "react-hook-form";
import { Text } from "../typography/Text";

type SelectOption = { value: string; label: string };

type SelectFieldProps<TValues extends FieldValues> = {
  control: Control<TValues>;
  name: Path<TValues>;
  label: string;
  options: SelectOption[];
};

/** A labelled choice among a few options, looking like a FormField. */
export function SelectField<TValues extends FieldValues>({ control, name, label, options }: SelectFieldProps<TValues>) {
  return (
    <Controller
      control={control}
      name={name}
      render={({ field, fieldState }) => (
        <label className="flex flex-col gap-1.5">
          <Text variant="label">{label}</Text>
          <select
            {...field}
            aria-invalid={fieldState.invalid}
            className="pixel-border min-h-11 bg-card px-3 text-card-foreground focus-visible:outline-2 focus-visible:outline-ring aria-invalid:outline-2 aria-invalid:outline-destructive"
          >
            {options.map((option) => (
              <option key={option.value} value={option.value}>
                {option.label}
              </option>
            ))}
          </select>
          {fieldState.error?.message && (
            <Text variant="caption" className="text-destructive">
              {fieldState.error.message}
            </Text>
          )}
        </label>
      )}
    />
  );
}
