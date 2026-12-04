import { Controller, type Control, type FieldValues, type Path } from "react-hook-form";
import { Text } from "../typography/Text";

type FormFieldProps<TValues extends FieldValues> = {
  control: Control<TValues>;
  name: Path<TValues>;
  label: string;
  type?: "text" | "email" | "password";
  autoComplete?: string;
  placeholder?: string;
};

export function FormField<TValues extends FieldValues>({
  control,
  name,
  label,
  type = "text",
  autoComplete,
  placeholder,
}: FormFieldProps<TValues>) {
  return (
    <Controller
      control={control}
      name={name}
      render={({ field, fieldState }) => (
        <label className="flex flex-col gap-1.5">
          <Text variant="label">{label}</Text>
          <input
            {...field}
            type={type}
            autoComplete={autoComplete}
            placeholder={placeholder}
            aria-invalid={fieldState.invalid}
            className="min-h-11 rounded-lg border border-border bg-card px-3 text-card-foreground focus-visible:outline-2 focus-visible:outline-ring aria-invalid:border-destructive"
          />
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
