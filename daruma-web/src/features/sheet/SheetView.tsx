import type { Animal, SheetResponse } from "@/api/dtos";
import { LinkButton } from "@/components/button/LinkButton";
import { Companion } from "@/components/companion/Companion";
import { Panel } from "@/components/panel/Panel";
import { Text } from "@/components/typography/Text";
import { PATHS } from "@/app/routing/paths";
import { copy } from "@/copy/pt-BR";
import { CompanionPicker } from "./components/CompanionPicker";
import { ForcaCard, ResistenciaCard, SabediriaCard, VigorCard } from "./components/AttributePanels";
import { RecordsPanel } from "./components/RecordsPanel";

type SheetViewProps = {
  sheet: SheetResponse;
  isSaving: boolean;
  saveFailed: boolean;
  onChooseCompanion: (animal: Animal) => void;
};

export function SheetView({ sheet, isSaving, saveFailed, onChooseCompanion }: SheetViewProps) {
  return (
    <div className="flex flex-col gap-5">
      <Panel>
        <div className="flex justify-center">
          <Companion animal={sheet.profile.animal} mood="normal" />
        </div>
        {sheet.profileMissing && (
          <>
            <Text variant="label" as="p">
              {copy.sheet.profileMissing}
            </Text>
            <LinkButton to={PATHS.profile}>{copy.sheet.completeProfile}</LinkButton>
          </>
        )}
      </Panel>
      <CompanionPicker
        chosen={sheet.profile.animal}
        isSaving={isSaving}
        failed={saveFailed}
        onChoose={onChooseCompanion}
      />
      <VigorCard sheet={sheet} />
      <ForcaCard sheet={sheet} />
      <ResistenciaCard sheet={sheet} />
      <SabediriaCard sheet={sheet} />
      <RecordsPanel records={sheet.records} />
      <Panel title={copy.sheet.trainingCard.title}>
        <LinkButton to={PATHS.training}>{copy.sheet.trainingCard.open}</LinkButton>
      </Panel>
    </div>
  );
}
