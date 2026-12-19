import type { StrengthPointResponse } from "@/api/dtos";
import { Text } from "@/components/typography/Text";
import { copy } from "@/copy/pt-BR";
import { dayMonth } from "@/lib/dates";
import { chartGeometry } from "../utils/chartGeometry";

type StrengthChartProps = {
  /** What the chart shows, for its accessible name. */
  label: string;
  /** Oldest first. */
  points: StrengthPointResponse[];
};

const BOX = { width: 320, height: 120, padding: 8 };

/** Each session's estimated strength as a dot inside its error band, under the 60-day best line in steps. */
export function StrengthChart({ label, points }: StrengthChartProps) {
  const shape = chartGeometry(points, BOX);
  const text = copy.evolution.chart;
  return (
    <figure className="flex flex-col gap-1">
      <svg viewBox={`0 0 ${BOX.width} ${BOX.height}`} role="img" aria-label={label} className="h-32 w-full">
        {shape.bands.map((band, index) => (
          <rect key={`band-${points[index].day}`} x={band.x - 3} y={band.y} width={6} height={Math.max(1, band.height)} rx={3} className="fill-accent opacity-30" />
        ))}
        <path d={shape.line} fill="none" strokeWidth={2} className="stroke-accent" />
        {shape.dots.map((dot, index) => (
          <circle key={`dot-${points[index].day}`} cx={dot.x} cy={dot.y} r={4} className="fill-accent">
            <title>{text.point(dayMonth(points[index].day), points[index].estimateKg)}</title>
          </circle>
        ))}
      </svg>
      <div className="flex justify-between">
        <Text variant="caption">{dayMonth(points[0].day)}</Text>
        {points.length > 1 && <Text variant="caption">{dayMonth(points[points.length - 1].day)}</Text>}
      </div>
    </figure>
  );
}
