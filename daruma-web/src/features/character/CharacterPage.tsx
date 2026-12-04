import { useGetCharacter, useRecordNight } from "@/api/services/useCharacterService";
import { Text } from "@/components/typography/Text";
import { copy } from "@/copy/pt-BR";
import { CharacterLoadFailedView } from "./components/CharacterLoadFailedView";
import { CharacterView } from "./components/CharacterView";
import { recordErrorMessage } from "./utils/recordError";

export function CharacterPage() {
  const { data: character, isPending, refetch } = useGetCharacter();
  const record = useRecordNight();

  if (isPending) {
    return (
      <Text variant="secondary" as="p">
        {copy.app.loading}
      </Text>
    );
  }
  if (!character) return <CharacterLoadFailedView onRetry={() => void refetch()} />;

  return (
    <CharacterView
      character={character}
      xpGained={record.data?.xpGained ?? null}
      isRecording={record.isPending}
      errorMessage={recordErrorMessage(record.error)}
      onRecord={(result) => record.mutate({ night: character.defaultNight, result })}
    />
  );
}
