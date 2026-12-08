import { Text } from "@/components/typography/Text";
import { copy } from "@/copy/pt-BR";
import type { SparkPoint } from "./trimSeries";

type SparklineProps = {
  /** What the chart shows, for its accessible name. */
  label: string;
  /** Oldest first, without empty periods (`trimSeries`). */
  points: SparkPoint[];
  /** A value with its unit: "120 kg". */
  format: (value: number) => string;
  /** What the ends belong to, written before them: "Vigor 50 → 52". */
  name?: string;
};

const HEIGHT = 48;

/** A column of the chart: the axis starts a tenth of the span under the lowest value, so the first one is still visible. */
function heights(values: number[]): number[] {
  const low = Math.min(...values);
  const high = Math.max(...values);
  const floor = high === low ? low - 1 : low - (high - low) * 0.1;
  return values.map((value) => ((value - floor) / (high - floor)) * HEIGHT);
}

/** A stepped pixel chart, one column per period, with the first and the last value written at its ends. */
export function Sparkline({ label, points, format, name }: SparklineProps) {
  if (points.length === 0) return null;
  const first = points[0];
  const last = points[points.length - 1];
  if (points.length < 2) {
    return (
      <Text variant="body" numeric>
        {name ? `${name} ` : ""}
        {format(last.value)}
      </Text>
    );
  }
  const columns = heights(points.map((point) => point.value));
  return (
    <figure className="flex flex-col gap-1">
      <Text variant="label" as="figcaption" numeric>
        {name ? `${name} ` : ""}
        {copy.chart.range(format(first.value), format(last.value))}
      </Text>
      <svg
        viewBox={`0 0 ${points.length} ${HEIGHT}`}
        preserveAspectRatio="none"
        shapeRendering="crispEdges"
        role="img"
        aria-label={label}
        className="h-12 w-full fill-habit"
      >
        {points.map((point, index) => (
          <rect key={`${point.label}-${index}`} x={index} y={HEIGHT - columns[index]} width={1} height={columns[index]}>
            <title>{copy.chart.point(point.label, format(point.value))}</title>
          </rect>
        ))}
      </svg>
      <div className="flex justify-between">
        <Text variant="caption">{first.label}</Text>
        <Text variant="caption">{last.label}</Text>
      </div>
    </figure>
  );
}
