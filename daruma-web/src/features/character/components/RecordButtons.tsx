import { useState } from "react";
import type { RecordableResult } from "@/api/dtos";
import { Button } from "@/components/button/Button";
import { Text } from "@/components/typography/Text";
import { copy } from "@/copy/pt-BR";
import { dayMonth } from "../utils/nightLabels";

type RecordButtonsProps = {
  /** The night a tap records, as the API names it. */
  night: string;
  /** What that night already says; null when it has no fact. */
  registered: RecordableResult | null;
  /** The XP the last record earned, shown beside the confirmation. */
  xpGained: number | null;
  isRecording: boolean;
  errorMessage: string | null;
  onRecord: (result: RecordableResult) => void;
};

const RESULTS: RecordableResult[] = ["FIZ", "FALHEI", "FOLGA"];

export function RecordButtons({ night, registered, xpGained, isRecording, errorMessage, onRecord }: RecordButtonsProps) {
  const [changing, setChanging] = useState(false);
  const date = dayMonth(night);
  const showButtons = registered === null || changing;

  return (
    <section className="flex flex-col gap-3">
      {registered ? (
        <div role="status" className="flex items-center justify-between gap-2">
          <Text variant="label">{copy.character.record.registered(date, copy.character.states[registered])}</Text>
          {xpGained ? (
            <Text variant="label" numeric className="text-accent">
              {copy.character.record.xpGained(xpGained)}
            </Text>
          ) : null}
        </div>
      ) : (
        <Text variant="label">{copy.character.record.question(date)}</Text>
      )}
      {registered && !changing && (
        <Button variant="outline" onClick={() => setChanging(true)}>
          {copy.character.record.change}
        </Button>
      )}
      {showButtons && (
        <div className="grid grid-cols-3 gap-2">
          {RESULTS.map((result) => (
            <Button
              key={result}
              variant={result === "FIZ" ? "primary" : "outline"}
              disabled={isRecording}
              onClick={() => onRecord(result)}
            >
              {copy.character.states[result]}
            </Button>
          ))}
        </div>
      )}
      {errorMessage && (
        <div role="alert">
          <Text variant="label" as="p" className="text-destructive">
            {errorMessage}
          </Text>
        </div>
      )}
    </section>
  );
}
