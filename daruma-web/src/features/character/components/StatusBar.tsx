import { Text } from "@/components/typography/Text";

type StatusBarProps = {
  label: string;
  /** What the bar shows, already formatted by the caller. */
  caption: string;
  value: number;
  max: number;
};

export function StatusBar({ label, caption, value, max }: StatusBarProps) {
  return (
    <div className="flex flex-col gap-1.5">
      <div className="flex items-baseline justify-between">
        <Text variant="label">{label}</Text>
        <Text variant="secondary" numeric>
          {caption}
        </Text>
      </div>
      <progress
        value={value}
        max={max}
        aria-label={label}
        className="h-2 w-full appearance-none overflow-hidden rounded-full [&::-moz-progress-bar]:bg-accent [&::-webkit-progress-bar]:bg-muted [&::-webkit-progress-value]:bg-accent"
      />
    </div>
  );
}
