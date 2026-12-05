import { Button } from "@/components/button/Button";
import { Text } from "@/components/typography/Text";
import { copy } from "@/copy/pt-BR";

type CharacterLoadFailedViewProps = {
  onRetry: () => void;
};

export function CharacterLoadFailedView({ onRetry }: CharacterLoadFailedViewProps) {
  return (
    <div className="flex flex-col gap-4">
      <Text variant="body" as="p">
        {copy.character.loadFailed}
      </Text>
      <Button onClick={onRetry}>{copy.character.retry}</Button>
    </div>
  );
}
