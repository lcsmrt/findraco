import { Text } from "@/components/typography/Text";

type MeterProps = {
  label: string;
  /** What the bar says beside its label, already formatted by the caller. */
  caption: string;
  /** Left out, the bar is empty: the value does not exist yet. */
  value?: number | null;
  max?: number;
};

/** A pixel bar with a label and a caption: Energia, Saúde, a habit's week, an attribute's progress. */
export function Meter({ label, caption, value, max = 100 }: MeterProps) {
  return (
    <div className="flex flex-col gap-2">
      <div className="flex items-baseline justify-between gap-2">
        <Text variant="label">{label}</Text>
        <Text variant="secondary" numeric>
          {caption}
        </Text>
      </div>
      <progress
        value={value ?? 0}
        max={max}
        aria-label={label}
        className="h-3 w-full appearance-none border-2 border-border [&::-moz-progress-bar]:bg-action [&::-webkit-progress-bar]:bg-surface-sunken [&::-webkit-progress-value]:bg-action"
      />
    </div>
  );
}
