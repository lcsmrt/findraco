import type { TrainingResponse } from "@/api/dtos";
import { AreaChart } from "@/components/chart/AreaChart";
import { Panel } from "@/components/panel/Panel";
import { Heading } from "@/components/typography/Heading";
import { copy } from "@/copy/pt-BR";
import { dayMonth } from "@/lib/dates";

type ProgressionPanelProps = {
  progression: TrainingResponse["progression"];
};

export function ProgressionPanel({ progression }: ProgressionPanelProps) {
  if (progression.length === 0) return null;
  const text = copy.training.progression;
  return (
    <Panel title={text.title}>
      {progression.map((line) => (
        <div key={`${line.exercise}-${line.gym ?? ""}`} className="flex flex-col gap-1">
          <Heading level={3} variant="label">
            {text.heading(line.name, line.gym ?? null)}
          </Heading>
          <AreaChart
            label={text.chart(line.name)}
            labels={line.points.map((point) => dayMonth(point.day))}
            values={line.points.map((point) => point.e1rm)}
          />
        </div>
      ))}
    </Panel>
  );
}
