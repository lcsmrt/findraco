import type { ReactNode } from "react";
import type { LadderResponse, LevelResponse, LiftResponse, SeriesPoint, SheetResponse } from "@/api/dtos";
import { Text } from "@/components/typography/Text";
import { copy } from "@/copy/pt-BR";
import { fullDate } from "@/lib/dates";
import { formatNumber, formatRatio } from "@/lib/numbers";
import { seriesView } from "../utils/seriesView";
import { LadderChart } from "./LadderChart";
import { LadderList } from "./LadderList";

type DetailProps = { sheet: SheetResponse; level: LevelResponse };

type FrameProps = DetailProps & {
  name: string;
  why: string;
  points: (SeriesPoint | null)[];
  children?: ReactNode;
};

/** What every open line holds, in order: the ladder, why the player is there, what is next, the last twelve months. */
function Frame({ sheet, level, name, why, points, children }: FrameProps) {
  const ladder: LadderResponse = sheet.ladder;
  const { months } = sheet.series;
  return (
    <>
      <LadderList ladder={ladder} level={level} />
      <Text variant="body">{why}</Text>
      {children}
      <LadderChart
        view={seriesView(months, points)}
        starts={ladder.starts}
        slots={months.length}
        label={copy.sheet.chart.label(name)}
      />
    </>
  );
}

function percentAbove(level: LevelResponse): number {
  return Math.min(99, Math.floor(level.position));
}

/** "70 kg × 5", or for a bodyweight lift "peso do corpo + 5 kg × 8" ("peso do corpo × 8" with nothing added). */
function loadText(kg: number, reps: number, bodyweight: boolean): string {
  const text = copy.sheet.forca;
  if (!bodyweight) return text.set(copy.chart.kg(formatNumber(kg)), reps);
  return kg === 0 ? text.bodyweightBare(reps) : text.bodyweightSet(copy.chart.kg(formatNumber(kg)), reps);
}

function liftSource(lift: LiftResponse): string {
  const text = copy.sheet.forca;
  if (lift.needsShortSet) return text.needsShortSet;
  if (lift.setReps == null || lift.setKg == null) return "-";
  const source = loadText(lift.setKg, lift.setReps, lift.bodyweight);
  return lift.ratio == null ? source : text.estimatedFrom(formatRatio(lift.ratio), source);
}

function nextLoad(lift: LiftResponse): string | null {
  const next = lift.level?.next;
  if (next == null || lift.nextKg == null || lift.setReps == null) return null;
  return copy.sheet.next(loadText(lift.nextKg, lift.setReps, lift.bodyweight), next);
}

function LiftItem({ lift }: { lift: LiftResponse }) {
  const next = nextLoad(lift);
  return (
    <li className="flex flex-col">
      <Text variant="body">{[lift.name, lift.level?.name, liftSource(lift)].filter(Boolean).join(" · ")}</Text>
      {next && <Text variant="secondary">{next}</Text>}
    </li>
  );
}

export function ForcaDetail({ sheet, level }: DetailProps) {
  return (
    <Frame
      sheet={sheet}
      level={level}
      name={copy.sheet.attributes.forca}
      why={copy.sheet.why.forca(percentAbove(level))}
      points={sheet.series.forca}
    >
      {sheet.forca.measuredCount > 0 && (
        <Text variant="secondary" as="p">
          {copy.sheet.forca.mean(sheet.forca.measuredCount, sheet.forca.rulerLiftCount)}
        </Text>
      )}
      <ul className="flex flex-col gap-2">
        {sheet.forca.lifts.map((lift) => (
          <LiftItem key={lift.exercise} lift={lift} />
        ))}
        {sheet.forca.unmeasured.map((lift) => (
          <li key={lift.exercise}>
            <Text variant="body">{copy.sheet.forca.unmeasured(lift.name)}</Text>
          </li>
        ))}
      </ul>
    </Frame>
  );
}

function vo2maxText(value: number): string {
  return `${copy.sheet.resistencia.name} ${formatNumber(value)}`;
}

export function ResistenciaDetail({ sheet, level }: DetailProps) {
  const { vo2max, source, measuredOn, stale, nextVo2max } = sheet.resistencia;
  const text = copy.sheet.resistencia;
  const measured =
    vo2max != null && source && measuredOn
      ? [
          `${vo2maxText(vo2max)} ${text.unit}`,
          text.measured(text.sources[source as keyof typeof text.sources] ?? source, fullDate(measuredOn)),
          stale ? text.stale : null,
        ]
          .filter(Boolean)
          .join(" · ")
      : null;
  return (
    <Frame
      sheet={sheet}
      level={level}
      name={copy.sheet.attributes.resistencia}
      why={copy.sheet.why.resistencia(percentAbove(level))}
      points={sheet.series.resistencia}
    >
      {measured && <Text variant="secondary">{measured}</Text>}
      {nextVo2max != null && level.next && <Text variant="secondary">{copy.sheet.next(vo2maxText(nextVo2max), level.next)}</Text>}
    </Frame>
  );
}

export function VigorDetail({ sheet, level }: DetailProps) {
  const { value, nights, nextValue } = sheet.vigor;
  return (
    <Frame
      sheet={sheet}
      level={level}
      name={copy.sheet.attributes.vigor}
      why={copy.sheet.why.vigor(formatNumber(value ?? level.position), nights)}
      points={sheet.series.vigor}
    >
      {nextValue != null && level.next && (
        <Text variant="secondary">{copy.sheet.next(`${copy.sheet.attributes.vigor} ${formatNumber(nextValue)}`, level.next)}</Text>
      )}
    </Frame>
  );
}

export function SabediriaDetail({ sheet, level }: DetailProps) {
  const { pagesYear, booksFinished, nextPages, byArea } = sheet.sabedoria;
  return (
    <Frame
      sheet={sheet}
      level={level}
      name={copy.sheet.attributes.sabedoria}
      why={copy.sheet.why.sabedoria(pagesYear, booksFinished)}
      points={sheet.series.sabedoria}
    >
      {nextPages != null && level.next && (
        <Text variant="secondary">{copy.sheet.next(copy.sheet.sabedoria.pagesYear(nextPages), level.next)}</Text>
      )}
      {byArea.length > 0 && (
        <>
          <Text variant="label">{copy.sheet.sabedoria.byAreaTitle}</Text>
          <ul className="flex flex-col gap-1">
            {byArea.map((area) => (
              <li key={area.area}>
                <Text variant="body">{copy.sheet.sabedoria.area(area.name, area.pages)}</Text>
              </li>
            ))}
          </ul>
        </>
      )}
    </Frame>
  );
}
