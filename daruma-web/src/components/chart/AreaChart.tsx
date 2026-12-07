import { copy } from "@/copy/pt-BR";
import { formatNumber } from "@/lib/numbers";
import { Text } from "@/components/typography/Text";

type AreaChartProps = {
  /** What the chart shows, for its accessible name. */
  label: string;
  /** What each value is called, oldest first, one per value: a month, a day. */
  labels: string[];
  /** One value per month; null where the month had none. */
  values: (number | null)[];
};

const WIDTH = 120;
const HEIGHT = 40;
const PAD = 3;

type Point = { x: number; y: number; label: string; value: number };

function pointsOf(labels: string[], values: (number | null)[]): Point[] {
  const present = values.filter((value): value is number => value !== null);
  const low = Math.min(...present);
  const span = Math.max(...present) - low || 1;
  const step = (WIDTH - 2 * PAD) / Math.max(values.length - 1, 1);
  return values.flatMap((value, index) =>
    value === null
      ? []
      : [{ x: PAD + index * step, y: HEIGHT - PAD - ((value - low) / span) * (HEIGHT - 2 * PAD), label: labels[index], value }],
  );
}

/** A small area chart in plain SVG: one square per month that had a value, filled down to the baseline. */
export function AreaChart({ label, labels, values }: AreaChartProps) {
  const points = pointsOf(labels, values);
  if (points.length === 0) return null;
  const line = points.map(({ x, y }) => `${x},${y}`).join(" ");
  const area = `${PAD},${HEIGHT - PAD} ${line} ${points[points.length - 1].x},${HEIGHT - PAD}`;
  return (
    <figure className="flex flex-col gap-1">
      <svg viewBox={`0 0 ${WIDTH} ${HEIGHT}`} role="img" aria-label={label} className="w-full">
        <polygon points={area} className="fill-muted" />
        <polyline points={line} fill="none" strokeWidth={1.5} className="stroke-primary" />
        {points.map(({ x, y, label: pointLabel, value }) => (
          <rect key={pointLabel + x} x={x - 1.5} y={y - 1.5} width={3} height={3} className="fill-card-foreground">
            <title>{copy.chart.point(pointLabel, formatNumber(value))}</title>
          </rect>
        ))}
      </svg>
      <div className="flex justify-between">
        <Text variant="caption">{labels[0]}</Text>
        <Text variant="caption">{labels[labels.length - 1]}</Text>
      </div>
    </figure>
  );
}
