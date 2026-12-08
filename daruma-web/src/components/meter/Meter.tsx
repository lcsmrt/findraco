import { Text } from "@/components/typography/Text";

/** What the bar measures decides its colour; a habit that reached its target turns good. */
const FILL_CLASS = {
  energy: "[&::-moz-progress-bar]:bg-energy [&::-webkit-progress-value]:bg-energy",
  health: "[&::-moz-progress-bar]:bg-health [&::-webkit-progress-value]:bg-health",
  habit: "[&::-moz-progress-bar]:bg-habit [&::-webkit-progress-value]:bg-habit",
  bad: "[&::-moz-progress-bar]:bg-bad [&::-webkit-progress-value]:bg-bad",
  good: "[&::-moz-progress-bar]:bg-good [&::-webkit-progress-value]:bg-good",
} as const;

type MeterProps = {
  label: string;
  /** What the bar says beside its label, already formatted by the caller. */
  caption: string;
  /** Left out, the bar is empty: the value does not exist yet. */
  value?: number | null;
  max?: number;
  /** Energia, Saúde, a habit or an attribute's progress, or a number that is bad when high (Fadiga, Estresse). */
  tone: "energy" | "health" | "habit" | "bad";
};

/** A pixel bar with a label and a caption: Energia, Saúde, a habit's week, an attribute's progress. */
export function Meter({ label, caption, value, max = 100, tone }: MeterProps) {
  const reachedTarget = tone === "habit" && value != null && value >= max;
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
        className={`h-3 w-full appearance-none border-2 border-border [&::-webkit-progress-bar]:bg-surface-sunken ${FILL_CLASS[reachedTarget ? "good" : tone]}`}
      />
    </div>
  );
}
