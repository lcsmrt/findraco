import type { LiftResponse, SheetResponse } from "@/api/dtos";
import { Text } from "@/components/typography/Text";
import { copy } from "@/copy/pt-BR";
import { fullDate, monthName } from "@/lib/dates";
import { formatNumber, formatRatio } from "@/lib/numbers";
import { Sparkline } from "@/components/chart/Sparkline";
import { trimSeries } from "@/components/chart/trimSeries";
import { AttributeCard } from "./AttributeCard";

type SheetPart = { sheet: SheetResponse };

export function VigorCard({ sheet }: SheetPart) {
  const { vigor, series } = sheet;
  return (
    <AttributeCard
      title={copy.sheet.attributes.vigor}
      summary={
        vigor.value == null
          ? { after: copy.sheet.noTier }
          : {
              before: `${copy.sheet.vigor.name} `,
              hero: formatNumber(vigor.value),
              after: `${copy.sheet.vigor.outOf}${copy.sheet.vigor.nights(vigor.nights)}`,
            }
      }
      attribute={vigor}
    >
      <Sparkline name={copy.sheet.attributes.vigor} label={copy.sheet.chart.label(copy.sheet.attributes.vigor)} points={trimSeries(series.months.map(monthName), series.vigor)} format={formatNumber} />
    </AttributeCard>
  );
}

function liftSummary(lift: LiftResponse): string {
  const text = copy.sheet.forca;
  if (lift.needsShortSet) return text.lift(lift.name, text.needsShortSet);
  if (lift.setReps == null || lift.setKg == null) return text.lift(lift.name, "-");
  const kg = copy.chart.kg(formatNumber(lift.setKg));
  const source = lift.bodyweight ? text.bodyweightSet(kg, lift.setReps) : text.set(kg, lift.setReps);
  return text.lift(lift.name, lift.ratio == null ? source : text.estimatedFrom(formatRatio(lift.ratio), source));
}

export function ForcaCard({ sheet }: SheetPart) {
  const { forca, series } = sheet;
  return (
    <AttributeCard
      title={copy.sheet.attributes.forca}
      summary={{ after: forca.tier == null ? copy.sheet.noTier : copy.sheet.forca.overall(forca.tier) }}
      attribute={forca}
    >
      <ul className="flex flex-col gap-1">
        {forca.lifts.map((lift) => (
          <li key={lift.exercise}>
            <Text variant="body">
              {[liftSummary(lift), lift.tier].filter(Boolean).join(" · ")}
            </Text>
          </li>
        ))}
      </ul>
      <Sparkline name={copy.sheet.attributes.forca} label={copy.sheet.chart.label(copy.sheet.attributes.forca)} points={trimSeries(series.months.map(monthName), series.forca)} format={formatNumber} />
    </AttributeCard>
  );
}

export function ResistenciaCard({ sheet }: SheetPart) {
  const { resistencia, series } = sheet;
  const { vo2max, source, measuredOn, stale } = resistencia;
  return (
    <AttributeCard
      title={copy.sheet.attributes.resistencia}
      summary={
        vo2max == null
          ? { after: copy.sheet.resistencia.none }
          : { before: `${copy.sheet.resistencia.name} `, hero: formatNumber(vo2max), after: `\u00a0${copy.sheet.resistencia.unit}` }
      }
      attribute={resistencia}
    >
      {source && measuredOn && (
        <Text variant="secondary">
          {copy.sheet.resistencia.measured(
            copy.sheet.resistencia.sources[source as keyof typeof copy.sheet.resistencia.sources] ?? source,
            fullDate(measuredOn),
          )}
          {stale ? ` · ${copy.sheet.resistencia.stale}` : ""}
        </Text>
      )}
      <Sparkline name={copy.sheet.resistencia.name} label={copy.sheet.chart.label(copy.sheet.attributes.resistencia)} points={trimSeries(series.months.map(monthName), series.resistencia)} format={formatNumber} />
    </AttributeCard>
  );
}

export function SabediriaCard({ sheet }: SheetPart) {
  const { sabedoria } = sheet;
  return (
    <AttributeCard
      title={copy.sheet.attributes.sabedoria}
      summary={{ after: `${copy.sheet.sabedoria.pages(sabedoria.totalPages)} · ${copy.sheet.sabedoria.books(sabedoria.booksFinished)}` }}
    >
      <ul className="flex flex-col gap-1">
        {sabedoria.byArea.map((area) => (
          <li key={area.area}>
            <Text variant="body">{copy.sheet.sabedoria.area(area.name, area.pages)}</Text>
          </li>
        ))}
      </ul>
    </AttributeCard>
  );
}
