import type { LevelMissing, SheetResponse } from "@/api/dtos";
import { PATHS } from "@/app/routing/paths";
import { Panel } from "@/components/panel/Panel";
import { copy } from "@/copy/pt-BR";
import { AttributeRow } from "./AttributeRow";
import { ForcaDetail, ResistenciaDetail, SabediriaDetail, VigorDetail } from "./AttributeDetails";

type Empty = { text: string; to?: string };

function missingLine(missing: LevelMissing | null | undefined): Empty {
  const text = copy.sheet.empty;
  if (missing === "RULER_SET") return { text: text.rulerSet };
  if (missing === "VO2MAX") return { text: text.vo2max, to: PATHS.profile };
  return { text: text.profile, to: PATHS.profile };
}

/** The four attributes, one line each, in the order Vigor, Força, Resistência, Sabedoria. */
export function AttributesPanel({ sheet }: { sheet: SheetResponse }) {
  const { vigor, forca, resistencia, sabedoria } = sheet;
  const names = copy.sheet.attributes;
  return (
    <Panel title={copy.sheet.attributesTitle}>
      <ul className="flex flex-col">
        <AttributeRow
          title={names.vigor}
          level={vigor.level}
          empty={{ text: copy.sheet.empty.nights(vigor.nights, vigor.minNights) }}
        >
          {vigor.level && <VigorDetail sheet={sheet} level={vigor.level} />}
        </AttributeRow>
        <AttributeRow title={names.forca} level={forca.level} empty={missingLine(forca.missing)}>
          {forca.level && <ForcaDetail sheet={sheet} level={forca.level} />}
        </AttributeRow>
        <AttributeRow title={names.resistencia} level={resistencia.level} empty={missingLine(resistencia.missing)}>
          {resistencia.level && <ResistenciaDetail sheet={sheet} level={resistencia.level} />}
        </AttributeRow>
        <AttributeRow
          title={names.sabedoria}
          level={sabedoria.level}
          note={sabedoria.pagesYear === 0 ? copy.sheet.empty.firstPage : undefined}
        >
          <SabediriaDetail sheet={sheet} level={sabedoria.level} />
        </AttributeRow>
      </ul>
    </Panel>
  );
}
