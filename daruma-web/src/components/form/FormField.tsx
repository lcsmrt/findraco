import { Controller, type Control, type FieldValues, type Path } from "react-hook-form";
import { Text } from "../typography/Text";
import { FIELD_CLASS } from "./fieldClassName";

type FormFieldProps<TValues extends FieldValues> = {
  control: Control<TValues>;
  name: Path<TValues>;
  label: string;
  type?: "text" | "email" | "password" | "date" | "time";
  autoComplete?: string;
  /** The keypad a phone opens: "decimal" for a number typed with a comma. */
  inputMode?: "text" | "numeric" | "decimal";
  placeholder?: string;
  disabled?: boolean;
};

export function FormField<TValues extends FieldValues>({
  control,
  name,
  label,
  type = "text",
  autoComplete,
  inputMode,
  placeholder,
  disabled,
}: FormFieldProps<TValues>) {
  return (
    <Controller
      control={control}
      name={name}
      render={({ field, fieldState }) => (
        <label className="flex flex-col gap-2">
          <Text variant="label">{label}</Text>
          <input
            {...field}
            type={type}
            autoComplete={autoComplete}
            inputMode={inputMode}
            placeholder={placeholder}
            disabled={disabled}
            aria-invalid={fieldState.invalid}
            className={FIELD_CLASS}
          />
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
