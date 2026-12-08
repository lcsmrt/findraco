import type { Control, FieldValues, Path } from "react-hook-form";
import { FormField } from "./FormField";

type TimeFieldProps<TValues extends FieldValues> = {
  control: Control<TValues>;
  name: Path<TValues>;
  label: string;
  disabled?: boolean;
};

/** A labelled hour and minute picker, looking like a FormField. */
export function TimeField<TValues extends FieldValues>({ control, name, label, disabled }: TimeFieldProps<TValues>) {
  return <FormField control={control} name={name} label={label} type="time" disabled={disabled} />;
}
