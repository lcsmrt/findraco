import { Controller, type Control, type FieldValues, type Path } from "react-hook-form";
import { Text } from "../typography/Text";

type RatingFieldProps<TValues extends FieldValues> = {
  control: Control<TValues>;
  name: Path<TValues>;
  label: string;
  /** The values to pick from, `min` to `max`. */
  max: number;
  /** The lowest value; 1 unless the scale starts at zero. */
  min?: number;
  /** The field holds the chosen digit as text (an input that is typed elsewhere too) instead of a number. */
  asText?: boolean;
  /** What the lowest and the highest value mean. */
  anchors: { min: string; max: string };
  /** Which end of the scale is the good one: its anchor is written in green, in words as well. */
  goodEnd: "min" | "max";
};

/** A row of numbered choices, with what the two ends mean written under them. */
export function RatingField<TValues extends FieldValues>({ control, name, label, max, min = 1, asText = false, anchors, goodEnd }: RatingFieldProps<TValues>) {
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
            {Array.from({ length: max - min + 1 }, (_, index) => index + min).map((value) => (
              <label key={value} className="flex-1">
                <input
                  type="radio"
                  name={field.name}
                  value={value}
                  checked={String(field.value) === String(value)}
                  onChange={() => field.onChange(asText ? String(value) : value)}
                  onBlur={field.onBlur}
                  className="peer sr-only"
                />
                <span className="pixel-border flex min-h-11 items-center justify-center bg-surface text-ink peer-checked:pixel-pressed peer-checked:bg-accent peer-checked:text-accent-foreground peer-focus-visible:outline-2 peer-focus-visible:outline-offset-4 peer-focus-visible:outline-ring">
                  <Text variant="option">
                    {String(value)}
                  </Text>
                </span>
              </label>
            ))}
          </div>
          <div className="flex justify-between">
            <Text variant="caption" className={goodEnd === "min" ? "text-good" : undefined}>
              {anchors.min}
            </Text>
            <Text variant="caption" className={goodEnd === "max" ? "text-good" : undefined}>
              {anchors.max}
            </Text>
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
