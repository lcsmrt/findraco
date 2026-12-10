import type { LadderResponse, LevelResponse } from "@/api/dtos";
import { Text } from "@/components/typography/Text";
import { copy } from "@/copy/pt-BR";

type LadderListProps = { ladder: LadderResponse; level: LevelResponse };

/** The eight tiers, lowest first, with the player's tier and division marked as the current step. */
export function LadderList({ ladder, level }: LadderListProps) {
  return (
    <ol aria-label={copy.sheet.ladderLabel} className="flex flex-col gap-1">
      {ladder.tiers.map((tier) =>
        tier === level.tier ? (
          <li key={tier} aria-current="step">
            <Text variant="label" className="text-accent">
              {level.name}
            </Text>
          </li>
        ) : (
          <li key={tier}>
            <Text variant="secondary">{tier}</Text>
          </li>
        ),
      )}
    </ol>
  );
}
