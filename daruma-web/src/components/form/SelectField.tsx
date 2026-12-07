import { Controller, type Control, type FieldValues, type Path } from "react-hook-form";
import { Icon } from "../icon/Icon";
import { Text } from "../typography/Text";
import { FIELD_CLASS } from "./fieldClassName";

type SelectOption = { value: string; label: string };

type SelectFieldProps<TValues extends FieldValues> = {
  control: Control<TValues>;
  name: Path<TValues>;
  label: string;
  options: SelectOption[];
  disabled?: boolean;
};

/** A labelled choice among a few options, looking like a FormField, with a pixel chevron instead of the native arrow. */
export function SelectField<TValues extends FieldValues>({ control, name, label, options, disabled }: SelectFieldProps<TValues>) {
  return (
    <Controller
      control={control}
      name={name}
      render={({ field, fieldState }) => (
        <label className="flex flex-col gap-2">
          <Text variant="label">{label}</Text>
          <span className="relative flex">
            <select {...field} disabled={disabled} aria-invalid={fieldState.invalid} className={`${FIELD_CLASS} appearance-none pr-6`}>
              {options.map((option) => (
                <option key={option.value} value={option.value}>
                  {option.label}
                </option>
              ))}
            </select>
            <span className="pointer-events-none absolute inset-y-0 right-2 flex items-center text-ink">
              <Icon name="chevron-down" />
            </span>
          </span>
          {fieldState.error?.message && (
            <Text variant="caption" className="text-danger">
              {fieldState.error.message}
            </Text>
          )}
        </label>
      )}
    />
  );
}
