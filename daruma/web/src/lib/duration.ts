const NBSP = " ";

/** A number and its unit held together on one line: "60 kg" with a no-break space. */
export function withUnit(value: number | string, unit: string): string {
  return `${value}${NBSP}${unit}`;
}

/** Minutes as the player reads them: 45 → "45 min", 95 → "1 h 35", 180 → "3 h". */
export function formatDuration(minutes: number): string {
  const hours = Math.floor(minutes / 60);
  const rest = minutes % 60;
  if (hours === 0) return withUnit(rest, "min");
  if (rest === 0) return withUnit(hours, "h");
  return `${withUnit(hours, "h")} ${rest}`;
}

/** Minutes as the agenda reads them: 380 → "6h20", 60 → "1h00". */
export function formatHourMinute(minutes: number): string {
  return `${Math.floor(minutes / 60)}h${String(minutes % 60).padStart(2, "0")}`;
}

function minutesOfDay(time: string): number {
  const [hours, minutes] = time.split(":").map(Number);
  return hours * 60 + minutes;
}

/** Minutes between going to sleep and waking, "HH:mm" each; sleeping before midnight and waking after is one night. */
export function nightDuration(slept: string, woke: string): number {
  return (minutesOfDay(woke) - minutesOfDay(slept) + 1440) % 1440;
}
