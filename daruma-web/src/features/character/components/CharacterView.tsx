import type { CharacterResponse, RecordableResult } from "@/api/dtos";
import { registeredResult } from "../utils/nightLabels";
import { CharacterHeader } from "./CharacterHeader";
import { OpenNights } from "./OpenNights";
import { RecordButtons } from "./RecordButtons";
import { WeekNights } from "./WeekNights";

type CharacterViewProps = {
  character: CharacterResponse;
  xpGained: number | null;
  isRecording: boolean;
  errorMessage: string | null;
  onRecord: (result: RecordableResult) => void;
};

export function CharacterView({ character, xpGained, isRecording, errorMessage, onRecord }: CharacterViewProps) {
  const registered = registeredResult(character);
  return (
    <div className="flex flex-col gap-5">
      <CharacterHeader character={character} />
      <WeekNights week={character.week} defaultNight={character.defaultNight} />
      <OpenNights openNights={character.openNights} />
      <RecordButtons
        // Remounts when the night's record changes, so the "change" mode closes once a change succeeds.
        key={`${character.defaultNight}-${registered}`}
        night={character.defaultNight}
        registered={registered}
        xpGained={xpGained}
        isRecording={isRecording}
        errorMessage={errorMessage}
        onRecord={onRecord}
      />
    </div>
  );
}
