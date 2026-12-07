import type { SheetResponse } from "@/api/dtos";
import { Text } from "@/components/typography/Text";
import { copy } from "@/copy/pt-BR";
import { fullDate, monthName } from "@/lib/dates";
import { formatNumber } from "@/lib/numbers";
import { AreaChart } from "@/components/chart/AreaChart";
import { AttributeCard } from "./AttributeCard";

type SheetPart = { sheet: SheetResponse };

export function VigorCard({ sheet }: SheetPart) {
  const { vigor, series } = sheet;
  return (
    <AttributeCard
      title={copy.sheet.attributes.vigor}
      summary={vigor.value == null ? copy.sheet.noTier : copy.sheet.vigor.value(formatNumber(vigor.value), vigor.nights)}
      attribute={vigor}
    >
      <AreaChart label={copy.sheet.chart.label(copy.sheet.attributes.vigor)} labels={series.months.map(monthName)} values={series.vigor} />
    </AttributeCard>
  );
}

export function ForcaCard({ sheet }: SheetPart) {
  const { forca, series } = sheet;
  return (
    <AttributeCard
      title={copy.sheet.attributes.forca}
      summary={forca.tier == null ? copy.sheet.noTier : copy.sheet.forca.overall(forca.tier)}
      attribute={forca}
    >
      <ul className="flex flex-col gap-1">
        {forca.lifts.map((lift) => (
          <li key={lift.exercise}>
            <Text variant="body">
              {[
                copy.sheet.forca.lift(lift.name, lift.e1rm == null ? "-" : formatNumber(lift.e1rm)),
                lift.ratio == null ? null : copy.sheet.forca.ratio(formatNumber(lift.ratio)),
                lift.tier,
              ]
                .filter(Boolean)
                .join(" · ")}
            </Text>
          </li>
        ))}
      </ul>
      <AreaChart label={copy.sheet.chart.label(copy.sheet.attributes.forca)} labels={series.months.map(monthName)} values={series.forca} />
    </AttributeCard>
  );
}

export function ResistenciaCard({ sheet }: SheetPart) {
  const { resistencia, series } = sheet;
  const { vo2max, source, measuredOn, stale } = resistencia;
  return (
    <AttributeCard
      title={copy.sheet.attributes.resistencia}
      summary={vo2max == null ? copy.sheet.resistencia.none : copy.sheet.resistencia.vo2max(formatNumber(vo2max))}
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
      <AreaChart label={copy.sheet.chart.label(copy.sheet.attributes.resistencia)} labels={series.months.map(monthName)} values={series.resistencia} />
    </AttributeCard>
  );
}

export function SabediriaCard({ sheet }: SheetPart) {
  const { sabedoria } = sheet;
  return (
    <AttributeCard
      title={copy.sheet.attributes.sabedoria}
      summary={`${copy.sheet.sabedoria.pages(sabedoria.totalPages)} · ${copy.sheet.sabedoria.books(sabedoria.booksFinished)}`}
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
