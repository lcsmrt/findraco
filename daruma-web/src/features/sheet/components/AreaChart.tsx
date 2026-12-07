import { copy } from "@/copy/pt-BR";
import { monthName } from "@/lib/dates";
import { formatNumber } from "@/lib/numbers";
import { Text } from "@/components/typography/Text";

type AreaChartProps = {
  /** What the chart is about, for its accessible name. */
  name: string;
  /** Year-months, oldest first, one per value. */
  months: string[];
  /** One value per month; null where the month had none. */
  values: (number | null)[];
};

const WIDTH = 120;
const HEIGHT = 40;
const PAD = 3;

type Point = { x: number; y: number; month: string; value: number };

function pointsOf(months: string[], values: (number | null)[]): Point[] {
  const present = values.filter((value): value is number => value !== null);
  const low = Math.min(...present);
  const span = Math.max(...present) - low || 1;
  const step = (WIDTH - 2 * PAD) / Math.max(values.length - 1, 1);
  return values.flatMap((value, index) =>
    value === null
      ? []
      : [{ x: PAD + index * step, y: HEIGHT - PAD - ((value - low) / span) * (HEIGHT - 2 * PAD), month: months[index], value }],
  );
}

/** A small area chart in plain SVG: one square per month that had a value, filled down to the baseline. */
export function AreaChart({ name, months, values }: AreaChartProps) {
  const points = pointsOf(months, values);
  if (points.length === 0) return null;
  const line = points.map(({ x, y }) => `${x},${y}`).join(" ");
  const area = `${PAD},${HEIGHT - PAD} ${line} ${points[points.length - 1].x},${HEIGHT - PAD}`;
  return (
    <figure className="flex flex-col gap-1">
      <svg viewBox={`0 0 ${WIDTH} ${HEIGHT}`} role="img" aria-label={copy.sheet.chart.label(name)} className="w-full">
        <polygon points={area} className="fill-muted" />
        <polyline points={line} fill="none" strokeWidth={1.5} className="stroke-primary" />
        {points.map(({ x, y, month, value }) => (
          <rect key={month} x={x - 1.5} y={y - 1.5} width={3} height={3} className="fill-card-foreground">
            <title>{copy.sheet.chart.point(monthName(month), formatNumber(value))}</title>
          </rect>
        ))}
      </svg>
      <div className="flex justify-between">
        <Text variant="caption">{monthName(months[0])}</Text>
        <Text variant="caption">{monthName(months[months.length - 1])}</Text>
      </div>
    </figure>
  );
}
