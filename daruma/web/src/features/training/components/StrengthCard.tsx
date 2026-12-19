import type { EvolutionLineResponse, EvolutionViewResponse } from "@/api/dtos";
import { Panel } from "@/components/panel/Panel";
import { Heading } from "@/components/typography/Heading";
import { Text } from "@/components/typography/Text";
import { copy } from "@/copy/pt-BR";
import { dayMonth } from "@/lib/dates";
import { formatChange, formatNumber } from "@/lib/numbers";
import { sourceSetText, viewOf } from "../utils/evolutionText";
import type { RepFilterValue } from "./RepFilter";
import { StrengthChart } from "./StrengthChart";

type StrengthCardProps = {
  line: EvolutionLineResponse;
  filter: RepFilterValue;
};

type StatProps = { value: string; label: string };

function Stat({ value, label }: StatProps) {
  return (
    <div className="flex flex-col">
      <Text variant="body" numeric>
        {value}
      </Text>
      <Text variant="caption">{label}</Text>
    </div>
  );
}

function Headline({ line, view }: { line: EvolutionLineResponse; view: EvolutionViewResponse }) {
  const text = copy.evolution.headline;
  const headline = view.headline;
  if (!headline) return null;
  if (view.stale) {
    return (
      <Text variant="secondary" as="p">
        {text.stale(formatNumber(headline.estimateKg), dayMonth(headline.day))}
      </Text>
    );
  }
  const first = view.points[0];
  return (
    <div className="flex flex-wrap gap-4">
      <Stat
        value={text.estimate(formatNumber(headline.estimateKg))}
        label={text.estimateLabel(sourceSetText(headline.kg, line.bodyweight), headline.reps, dayMonth(headline.day))}
      />
      {view.changeKg != null && first && <Stat value={text.change(formatChange(view.changeKg))} label={text.changeLabel(dayMonth(first.day))} />}
      <Stat value={text.margin(headline.marginPercent)} label={text.marginLabel} />
    </div>
  );
}

/** One line of Evolução: its força estimada with change and margin, the chart, and what the filter left out. */
export function StrengthCard({ line, filter }: StrengthCardProps) {
  const text = copy.evolution;
  const view = viewOf(line, filter);
  const name = text.heading(line.name, line.machine ?? null, line.gym ?? null, line.unilateral);
  const bodyweightKg = view.headline?.bodyweightKg;
  return (
    <Panel>
      <div className="flex flex-wrap items-center gap-2">
        <Heading level={3} variant="label">
          {name}
        </Heading>
        {line.rulerLift && (
          <Text variant="caption" className="pixel-border bg-accent px-2 text-accent-foreground">
            {text.rulerTag}
          </Text>
        )}
      </div>
      {line.bodyweightMissing ? (
        <Text variant="secondary" as="p">
          {text.bodyweightMissing}
        </Text>
      ) : view.points.length === 0 ? (
        <Text variant="secondary" as="p">
          {text.onlyAbove}
        </Text>
      ) : (
        <>
          <Headline line={line} view={view} />
          <StrengthChart label={text.chart.label(name)} points={view.points} />
          {filter === "upToTen" && view.hiddenSets > 0 && (
            <Text variant="caption" as="p">
              {text.hidden(view.hiddenSets)}
            </Text>
          )}
          {line.bodyweight && bodyweightKg != null && view.headline && (
            <details>
              <summary>
                <Text variant="label">{text.howEstimated.summary}</Text>
              </summary>
              <Text variant="secondary" as="p">
                {text.howEstimated.text(formatNumber(bodyweightKg), dayMonth(view.headline.day))}
              </Text>
            </details>
          )}
        </>
      )}
    </Panel>
  );
}
