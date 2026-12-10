import { monthName } from "@/lib/dates";

/** A month's position on the ladder and the level name it falls in; the API sends null for a month without data. */
export type SeriesPoint = { position: number; name: string };

type MonthName = { month: string; name: string };

export type SeriesColumn = MonthName & {
  /** The month's index among all the months of the series, so a column keeps its place whatever the count. */
  slot: number;
  /** The position, 0 to 100. */
  height: number;
};

export type SeriesView =
  | { kind: "none" }
  | { kind: "stable"; name: string; since: string }
  | { kind: "text"; points: MonthName[] }
  | { kind: "chart"; columns: SeriesColumn[] };

/**
 * What the chart area of an attribute shows: nothing, "stable in X since <month>", the months as text, or the
 * columns. A chart needs three months with a value: two points draw a trend that is not there.
 */
export function seriesView(months: string[], points: (SeriesPoint | null)[]): SeriesView {
  const present = months.flatMap((month, slot) => {
    const point = points[slot];
    return point ? [{ slot, month: monthName(month), point }] : [];
  });
  if (present.length === 0) return { kind: "none" };
  const first = present[0];
  if (present.length >= 2 && present.every((entry) => entry.point.name === first.point.name)) {
    return { kind: "stable", name: first.point.name, since: first.month };
  }
  if (present.length < 3) {
    return { kind: "text", points: present.map((entry) => ({ month: entry.month, name: entry.point.name })) };
  }
  return {
    kind: "chart",
    columns: present.map((entry) => ({
      slot: entry.slot,
      height: entry.point.position,
      month: entry.month,
      name: entry.point.name,
    })),
  };
}
