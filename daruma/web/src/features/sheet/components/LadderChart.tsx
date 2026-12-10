import { Text } from "@/components/typography/Text";
import { copy } from "@/copy/pt-BR";
import type { SeriesView } from "../utils/seriesView";

type LadderChartProps = {
  view: SeriesView;
  /** The tier starts of the ladder (0-100): one reference line for each above 0. */
  starts: number[];
  /** How many months the series spans: the chart has one slot for each. */
  slots: number;
  /** What the chart shows, for its accessible name. */
  label: string;
};

/** A column is 0.7 of its slot wide and centred in it, so every column has the same width whatever the count. */
const COLUMN_WIDTH = 0.7;
const COLUMN_OFFSET = 0.15;

/** The series of one attribute on the fixed 0-100 ladder scale, or the words that say why it draws no columns. */
export function LadderChart({ view, starts, slots, label }: LadderChartProps) {
  if (view.kind === "none") return null;
  if (view.kind === "stable") return <Text variant="secondary">{copy.sheet.chart.stable(view.name, view.since)}</Text>;
  if (view.kind === "text") return <Text variant="secondary">{copy.sheet.chart.text(view.points)}</Text>;
  const first = view.columns[0];
  const last = view.columns[view.columns.length - 1];
  return (
    <figure className="flex flex-col gap-1">
      <svg
        viewBox={`0 0 ${slots} 100`}
        preserveAspectRatio="none"
        shapeRendering="crispEdges"
        role="img"
        aria-label={label}
        className="h-16 w-full fill-habit"
      >
        {starts
          .filter((start) => start > 0)
          .map((start) => (
            <line
              key={start}
              x1={0}
              x2={slots}
              y1={100 - start}
              y2={100 - start}
              vectorEffect="non-scaling-stroke"
              className="stroke-border"
            />
          ))}
        {view.columns.map((column) => (
          <rect
            key={column.slot}
            x={column.slot + COLUMN_OFFSET}
            y={100 - column.height}
            width={COLUMN_WIDTH}
            height={column.height}
          >
            <title>{copy.sheet.chart.column(column.month, column.name)}</title>
          </rect>
        ))}
      </svg>
      <div className="flex justify-between">
        <Text variant="caption">{first.month}</Text>
        <Text variant="caption">{last.month}</Text>
      </div>
    </figure>
  );
}
