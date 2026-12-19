import type { StrengthPointResponse } from "@/api/dtos";

export type ChartBox = { width: number; height: number; padding: number };

export type ChartShape = {
  /** One rectangle per point, from its high estimate (top) to its low one. */
  bands: { x: number; y: number; height: number }[];
  dots: { x: number; y: number }[];
  /** The 60-day best line as steps: flat until the next session, then up or down to its value. */
  line: string;
  /** The lowest and highest kg the vertical axis covers. */
  range: { low: number; high: number };
};

const DAY_MS = 86_400_000;

function dayNumber(isoDate: string): number {
  return Date.parse(`${isoDate}T00:00:00Z`) / DAY_MS;
}

/** Places the points of a strength chart: x by date, y by kg over the span of every band. */
export function chartGeometry(points: StrengthPointResponse[], box: ChartBox): ChartShape {
  if (points.length === 0) return { bands: [], dots: [], line: "", range: { low: 0, high: 0 } };
  const low = Math.min(...points.map((point) => point.lowKg));
  const high = Math.max(...points.map((point) => point.highKg));
  const span = high - low;
  const first = dayNumber(points[0].day);
  const days = dayNumber(points[points.length - 1].day) - first;
  const inner = { width: box.width - 2 * box.padding, height: box.height - 2 * box.padding };
  function x(day: string): number {
    return box.padding + (days === 0 ? inner.width / 2 : ((dayNumber(day) - first) / days) * inner.width);
  }
  function y(kg: number): number {
    return box.padding + (span === 0 ? inner.height / 2 : ((high - kg) / span) * inner.height);
  }
  const steps = points.map((point, index) => (index === 0 ? `M ${x(point.day)} ${y(point.lineKg)}` : `H ${x(point.day)} V ${y(point.lineKg)}`));
  return {
    bands: points.map((point) => ({ x: x(point.day), y: y(point.highKg), height: y(point.lowKg) - y(point.highKg) })),
    dots: points.map((point) => ({ x: x(point.day), y: y(point.estimateKg) })),
    line: steps.join(" "),
    range: { low, high },
  };
}
