import type { CharacterResponse } from "@/api/dtos";
import { Text } from "@/components/typography/Text";
import { copy } from "@/copy/pt-BR";
import { focusLabel } from "../utils/nightLabels";
import { StatusBar } from "./StatusBar";

type CharacterHeaderProps = {
  character: CharacterResponse;
};

export function CharacterHeader({ character }: CharacterHeaderProps) {
  const { level, xpIntoLevel, xpForNextLevel, hp, focus, areas } = character;
  return (
    <section className="flex flex-col gap-4 rounded-xl border border-border bg-card p-4">
      <div className="flex items-end justify-between">
        <Text variant="display" numeric className="text-accent">
          {copy.character.level(level)}
        </Text>
        <Text variant="secondary">{copy.character.hp(hp)}</Text>
      </div>
      <StatusBar
        label={copy.character.xpLabel}
        caption={copy.character.xpProgress(xpIntoLevel, xpForNextLevel)}
        value={xpIntoLevel}
        max={xpForNextLevel}
      />
      <ul className="flex flex-col gap-1">
        <li>
          <Text variant="label">{focusLabel(focus, areas)}</Text>
        </li>
        {areas
          .filter((area) => !area.scored)
          .map((area) => (
            <li key={area.area} className="flex justify-between">
              <Text variant="label">{area.label}</Text>
              <Text variant="secondary">{copy.character.soon}</Text>
            </li>
          ))}
      </ul>
    </section>
  );
}
