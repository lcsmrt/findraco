import type { TrainingResponse } from "@/api/dtos";
import { Sparkline } from "@/components/chart/Sparkline";
import { trimSeries } from "@/components/chart/trimSeries";
import { Panel } from "@/components/panel/Panel";
import { Heading } from "@/components/typography/Heading";
import { copy } from "@/copy/pt-BR";
import { dayMonth } from "@/lib/dates";
import { formatNumber } from "@/lib/numbers";

type ProgressionPanelProps = {
  progression: TrainingResponse["progression"];
};

export function ProgressionPanel({ progression }: ProgressionPanelProps) {
  if (progression.length === 0) return null;
  const text = copy.training.progression;
  return (
    <Panel title={text.title}>
      {progression.map((line) => (
        <div key={`${line.exercise}-${line.machine ?? ""}-${line.gym ?? ""}-${line.unilateral}`} className="flex flex-col gap-1">
          <Heading level={3} variant="label">
            {text.heading(line.name, line.machine ?? null, line.gym ?? null, line.unilateral)}
          </Heading>
          <Sparkline
            label={text.chart(line.name)}
            points={trimSeries(
              line.points.map((point) => dayMonth(point.day)),
              line.points.map((point) => point.e1rm),
            )}
            format={(value) => copy.chart.kg(formatNumber(value))}
          />
        </div>
      ))}
    </Panel>
  );
}
