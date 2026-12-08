import type { Animal } from "@/api/dtos";
import { Button } from "@/components/button/Button";
import { Panel } from "@/components/panel/Panel";
import { Text } from "@/components/typography/Text";
import { copy } from "@/copy/pt-BR";

type CompanionPickerProps = {
  chosen: Animal;
  isSaving: boolean;
  /** Set when the last save failed. */
  failed: boolean;
  onChoose: (animal: Animal) => void;
};

const ANIMALS: Animal[] = ["cat", "dog"];

export function CompanionPicker({ chosen, isSaving, failed, onChoose }: CompanionPickerProps) {
  return (
    <Panel title={copy.sheet.companion.title}>
      <div className="grid grid-cols-2 gap-2">
        {ANIMALS.map((animal) => (
          <Button
            key={animal}
            variant="outline"
            className="aria-pressed:pixel-pressed aria-pressed:bg-accent aria-pressed:text-accent-foreground"
            aria-pressed={animal === chosen}
            disabled={isSaving}
            onClick={() => onChoose(animal)}
          >
            {copy.sheet.companion[animal]}
          </Button>
        ))}
      </div>
      {failed && (
        <div role="alert">
          <Text variant="label" as="p" className="text-danger">
            {copy.sheet.companion.failed}
          </Text>
        </div>
      )}
    </Panel>
  );
}
